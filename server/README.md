# Linux Host Server

This server listens for controller state over WebSockets and exposes a virtual gamepad using Linux `uinput`.

## Requirements
- Linux kernel with `uinput` enabled.
- Python 3.10+

## Install
```bash
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
```

## Run
```bash
python server.py --host 0.0.0.0 --port 8765
```

## Quick test (Python client)
Open a second terminal and run:
```bash
python - <<'PY'
import asyncio
import json
import websockets

async def main():
    uri = "ws://localhost:8765"
    async with websockets.connect(uri) as ws:
        payload = {
            "axes": {"lx": 0.5, "ly": -0.5, "rx": 0.0, "ry": 0.0, "lt": 0.0, "rt": 1.0},
            "buttons": {"a": True, "b": False, "x": False, "y": False, "lb": False, "rb": False},
        }
        await ws.send(json.dumps(payload))
        await asyncio.sleep(0.1)

asyncio.run(main())
PY
```

If the server is running with `uinput` permissions, you should see a new virtual gamepad device (for example via `cat /proc/bus/input/devices`) and the button/axis events will be emitted when the script runs.

## Message format
```json
{
  "axes": { "lx": 0.0, "ly": 0.0, "rx": 0.0, "ry": 0.0, "lt": 0.0, "rt": 0.0 },
  "buttons": { "a": false, "b": false, "x": false, "y": false, "lb": false, "rb": false }
}
```
