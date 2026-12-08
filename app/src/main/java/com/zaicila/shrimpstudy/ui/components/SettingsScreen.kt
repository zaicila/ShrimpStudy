package com.zaicila.shrimpstudy.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zaicila.shrimpstudy.model.UserSettings

@Composable
fun Toggle(label: String, checked: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f)); Switch(checked = checked, onCheckedChange = change)
    }
}
@Composable
fun SettingsScreen(s: UserSettings, save: (UserSettings) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        StudyCard("Appearance") { Toggle("Dark mode", s.dark) { save(s.copy(dark = it)) } }
        StudyCard("Study detection") {
            Toggle(
                "Allow study while charging",
                s.allowCharging
            ) { save(s.copy(allowCharging = it)) }
            Toggle("Keep phone face up", s.reverseZ) { save(s.copy(reverseZ = it)) }
        }
        StudyCard("Pomodoro") {
            Toggle("Enable Pomodoro", s.pomodoro) { save(s.copy(pomodoro = it)) }
            Duration("Focus minutes", s.focus, 1, 60) { save(s.copy(focus = it)) }
            Duration("Break minutes", s.rest, 1, 30) { save(s.copy(rest = it)) }
            Text("Set both to 1 minute for a quick demo. Changing duration resets the current interval.")
        }
    }
}
@Composable
private fun Duration(label: String, value: Int, min: Int, max: Int, change: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("$label: $value", Modifier.weight(1f))
        OutlinedButton(onClick = { change(value - 1) }, enabled = value > min) { Text("−") }
        OutlinedButton(onClick = { change(value + 1) }, enabled = value < max) { Text("+") }
    }
    if (value != 1) TextButton(onClick = { change(1) }) { Text("Set to 1 minute") }
}