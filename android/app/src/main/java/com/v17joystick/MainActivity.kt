package com.v17joystick

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                JoystickScreen()
            }
        }
    }
}

@Composable
private fun JoystickScreen() {
    var host by remember { mutableStateOf("192.168.1.10") }
    var status by remember { mutableStateOf("Disconnected") }
    val socketState: MutableState<JoystickSocket?> = remember { mutableStateOf(null) }
    val buttonState = remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(text = "V17 Joystick", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = host,
            onValueChange = { host = it },
            label = { Text("Linux host IP") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = {
                socketState.value = JoystickSocket(host)
                status = "Connected to $host"
            }) {
                Text("Connect")
            }
            Button(onClick = {
                socketState.value = null
                status = "Disconnected"
            }) {
                Text("Disconnect")
            }
        }

        Text(text = status, color = Color.Gray)

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Left Stick")
                Spacer(modifier = Modifier.height(12.dp))
                JoystickPlaceholder()
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Buttons")
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = {
                    buttonState.value = !buttonState.value
                    socketState.value?.sendState(
                        JoystickState(
                            buttons = mapOf("a" to buttonState.value)
                        )
                    )
                }) {
                    Text(if (buttonState.value) "A: ON" else "A: OFF")
                }
            }
        }
    }
}

@Composable
private fun JoystickPlaceholder() {
    Spacer(
        modifier = Modifier
            .width(140.dp)
            .height(140.dp)
            .background(color = Color(0xFF2D2D2D), shape = CircleShape)
    )
}
