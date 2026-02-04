# V17Joystick

This repo is a starter plan for an Android app that connects to a Linux PC and acts as a game joystick.

## Goal
Build a mobile app that sends joystick inputs to a Linux host, where a lightweight server translates them into a virtual gamepad device.

## Proposed Architecture
```
Mobile App (Flutter)  -->  WebSocket/UDP  -->  Linux Host (Python/Node)
                                             |
                                             -> /dev/uinput virtual gamepad
```

### Mobile App (client)
- **Framework:** Android (Kotlin or Flutter Android target).
- **Inputs:** On-screen joystick, buttons, triggers, and optional gyroscope.
- **Networking:** WebSocket (reliable) or UDP (low-latency).
- **Packets:** Small JSON or binary messages with axis/button state.

### Linux Host (server)
- **Runtime:** Python (with `evdev`) or Node.js (with `uinput` bindings).
- **Virtual gamepad:** Linux `uinput` device to expose a standard gamepad.
- **Service:** Listens on LAN, translates packets into gamepad events.

## Milestone Plan
1. **Protocol design**
   - Define message schema for axes + buttons.
2. **Linux server**
   - Create a virtual gamepad via `uinput`.
   - Accept input packets, map to gamepad events.
3. **Mobile client UI**
   - On-screen joystick + buttons.
   - Connect to server via IP/port.
4. **Latency tuning**
   - Optimize packet rate, add deadzones, smoothing.
5. **Extras**
   - Vibration feedback, gyro aiming, profiles.

## Suggested Message Schema (JSON)
```json
{
  "axes": { "lx": 0.0, "ly": 0.0, "rx": 0.0, "ry": 0.0, "lt": 0.0, "rt": 0.0 },
  "buttons": { "a": false, "b": false, "x": false, "y": false, "lb": false, "rb": false }
}
```

## Next Steps
- Confirm Android implementation choice (Kotlin vs. Flutter Android).
- Decide protocol (WebSocket vs. UDP).
- Implement the Linux server first so you can test with a desktop client.

## Linux Host Server
- See `server/README.md` for setup and usage instructions.

## Android Client
- See `android/README.md` for a starter Android client plan and WebSocket example.
