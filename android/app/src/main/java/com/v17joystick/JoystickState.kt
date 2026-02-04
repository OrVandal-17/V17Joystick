package com.v17joystick

data class JoystickState(
    val lx: Float = 0f,
    val ly: Float = 0f,
    val rx: Float = 0f,
    val ry: Float = 0f,
    val lt: Float = 0f,
    val rt: Float = 0f,
    val buttons: Map<String, Boolean> = emptyMap()
)
