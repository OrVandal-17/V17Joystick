# Android Client

This directory outlines the Android client that sends joystick state to the Linux host server.

## Recommended approach
- **Platform:** Android (Kotlin).
- **Networking:** WebSocket to `ws://<linux-ip>:8765`.
- **UI:** On-screen joystick + buttons (custom `View` or Compose).

## Project layout
This repo now includes a starter Android app under `android/app` with a Compose UI and a minimal WebSocket sender.

### Run it
1. Open the `android` folder in Android Studio.
2. Sync Gradle.
3. Update the default host IP in `MainActivity`.
4. Run on a device connected to the same network as the Linux host.

## Data model
Send the same JSON format as the Linux server expects:
```json
{
  "axes": { "lx": 0.0, "ly": 0.0, "rx": 0.0, "ry": 0.0, "lt": 0.0, "rt": 0.0 },
  "buttons": { "a": false, "b": false, "x": false, "y": false, "lb": false, "rb": false }
}
```

## Minimal Kotlin WebSocket sender (OkHttp)
```kotlin
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject

class JoystickSocket(
    host: String,
    port: Int = 8765
) {
    private val client = OkHttpClient()
    private val request = Request.Builder()
        .url("ws://$host:$port")
        .build()
    private val socket: WebSocket = client.newWebSocket(request, object : WebSocketListener() {})

    fun sendState(
        lx: Float,
        ly: Float,
        rx: Float,
        ry: Float,
        lt: Float,
        rt: Float,
        buttons: Map<String, Boolean>
    ) {
        val axes = JSONObject(
            mapOf(
                "lx" to lx, "ly" to ly, "rx" to rx, "ry" to ry, "lt" to lt, "rt" to rt
            )
        )
        val payload = JSONObject(
            mapOf(
                "axes" to axes,
                "buttons" to JSONObject(buttons)
            )
        )
        socket.send(payload.toString())
    }
}
```

## Compose UI starter
The starter UI includes a basic connection form and a button that toggles the `A` button state.

## Suggested next steps
1. Create a new Android Studio project (Compose or Views).
2. Add the WebSocket dependency (OkHttp).
3. Build a joystick UI and map its state to the JSON payload.
4. Connect to the Linux host server and verify input events.
