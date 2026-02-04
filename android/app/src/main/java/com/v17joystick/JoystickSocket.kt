package com.v17joystick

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
    private val socket: WebSocket

    init {
        val request = Request.Builder()
            .url("ws://$host:$port")
            .build()
        socket = client.newWebSocket(request, object : WebSocketListener() {})
    }

    fun sendState(state: JoystickState) {
        val axes = JSONObject(
            mapOf(
                "lx" to state.lx,
                "ly" to state.ly,
                "rx" to state.rx,
                "ry" to state.ry,
                "lt" to state.lt,
                "rt" to state.rt
            )
        )
        val payload = JSONObject(
            mapOf(
                "axes" to axes,
                "buttons" to JSONObject(state.buttons)
            )
        )
        socket.send(payload.toString())
    }
}
