import argparse
import asyncio
import json
from dataclasses import dataclass

from evdev import AbsInfo, UInput, ecodes
import websockets


@dataclass
class AxisRange:
    min_value: int
    max_value: int

    def clamp(self, value: float) -> int:
        scaled = int((value + 1.0) * (self.max_value - self.min_value) / 2.0 + self.min_value)
        return max(self.min_value, min(self.max_value, scaled))


AXIS_RANGES = {
    "lx": AxisRange(-32768, 32767),
    "ly": AxisRange(-32768, 32767),
    "rx": AxisRange(-32768, 32767),
    "ry": AxisRange(-32768, 32767),
    "lt": AxisRange(0, 255),
    "rt": AxisRange(0, 255),
}

AXIS_CODES = {
    "lx": ecodes.ABS_X,
    "ly": ecodes.ABS_Y,
    "rx": ecodes.ABS_RX,
    "ry": ecodes.ABS_RY,
    "lt": ecodes.ABS_Z,
    "rt": ecodes.ABS_RZ,
}

BUTTON_CODES = {
    "a": ecodes.BTN_SOUTH,
    "b": ecodes.BTN_EAST,
    "x": ecodes.BTN_WEST,
    "y": ecodes.BTN_NORTH,
    "lb": ecodes.BTN_TL,
    "rb": ecodes.BTN_TR,
    "back": ecodes.BTN_SELECT,
    "start": ecodes.BTN_START,
    "ls": ecodes.BTN_THUMBL,
    "rs": ecodes.BTN_THUMBR,
}


def build_uinput() -> UInput:
    absinfo = {
        code: AbsInfo(
            value=0,
            min=AXIS_RANGES[name].min_value,
            max=AXIS_RANGES[name].max_value,
            fuzz=0,
            flat=0,
            resolution=0,
        )
        for name, code in AXIS_CODES.items()
    }
    capabilities = {
        ecodes.EV_ABS: absinfo,
        ecodes.EV_KEY: list(BUTTON_CODES.values()),
    }
    return UInput(capabilities, name="V17 Virtual Gamepad")


def normalize_axis(name: str, value: float) -> int:
    axis_range = AXIS_RANGES[name]
    return axis_range.clamp(value)


async def handle_client(websocket: websockets.WebSocketServerProtocol, uinput: UInput) -> None:
    async for message in websocket:
        payload = json.loads(message)
        axes = payload.get("axes", {})
        buttons = payload.get("buttons", {})

        for name, code in AXIS_CODES.items():
            if name not in axes:
                continue
            axis_value = normalize_axis(name, float(axes[name]))
            uinput.write(ecodes.EV_ABS, code, axis_value)

        for name, code in BUTTON_CODES.items():
            if name not in buttons:
                continue
            button_value = 1 if buttons[name] else 0
            uinput.write(ecodes.EV_KEY, code, button_value)

        uinput.syn()


async def run_server(host: str, port: int) -> None:
    uinput = build_uinput()
    async with websockets.serve(lambda ws: handle_client(ws, uinput), host, port):
        await asyncio.Future()


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="V17 virtual gamepad server")
    parser.add_argument("--host", default="0.0.0.0")
    parser.add_argument("--port", type=int, default=8765)
    return parser.parse_args()


def main() -> None:
    args = parse_args()
    asyncio.run(run_server(args.host, args.port))


if __name__ == "__main__":
    main()
