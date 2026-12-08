package com.zaicila.shrimpstudy.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PrivacyScreen(stop: () -> Unit, clear: () -> Unit) {
    var confirm by remember { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Privacy by Design", style = MaterialTheme.typography.headlineMedium)
        StudyCard("Local data") { Text("Accelerometer, proximity and battery readings are processed on-device. DataStore saves settings and the latest 500 timestamped events in private app storage. No network access is requested. Cloud backup is disabled.") }
        StudyCard("Permissions") {
            Text("POST_NOTIFICATIONS: show monitoring and Pomodoro alerts. FOREGROUND_SERVICE and FOREGROUND_SERVICE_SPECIAL_USE: continue user-started study monitoring when the app is not visible. WAKE_LOCK: keep the CPU available during monitoring for up to two hours. Sensors and battery state need no runtime permission.")
        }
        Button(onClick = stop) { Text("Stop monitoring") }
        OutlinedButton(onClick = { confirm = true }) { Text("Delete saved history") }
    }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text("Delete history?") },
        text = { Text("Saved events will be removed. Monitoring can create new events.") },
        confirmButton = { TextButton(onClick = { clear(); confirm = false }) { Text("Delete") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } })
}