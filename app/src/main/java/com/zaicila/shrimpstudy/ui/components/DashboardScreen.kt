package com.zaicila.shrimpstudy.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zaicila.shrimpstudy.model.*

fun clock(seconds: Long): String =
    "%02d:%02d:%02d".format(
        seconds / 3600,
        seconds / 60 % 60,
        seconds % 60
    )

@Composable
fun StudyCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            content()
        }
    }
}
@Composable
fun DashboardScreen(
    s: StudyUiState,
    settings: UserSettings,
    save: (UserSettings) -> Unit,
    start: () -> Unit,
    stop: () -> Unit
) {
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        val wide = maxWidth >= 600.dp || maxWidth > maxHeight
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🦐", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("ShrimpStudy", style = MaterialTheme.typography.headlineMedium)
                    Text("Shrimply focus.   ", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.medium) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (s.monitoring) "●  Monitoring active" else "○  Monitoring off", Modifier.weight(1f), color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.SemiBold)
                }
            }
            if (s.monitoring) {
                OutlinedButton(onClick = stop, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Stop monitoring") }
            } else {
                Button(onClick = start, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Start monitoring") }
            }
            if (wide) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Timers(s, settings, save)
                    }

                    Column(Modifier.weight(1f)) {
                        // CHANGED: Pass settings to Sensors
                        Sensors(s, settings)
                    }
                }
            } else {
                Timers(s, settings, save)
                Sensors(s, settings)
            }
        }
    }
}
@Composable
private fun Timers(
    s: StudyUiState,
    settings: UserSettings,
    save: (UserSettings) -> Unit
) {
    StudyCard("Study session") {
        Text(
            clock(s.sessionSeconds),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            when {
                !s.monitoring -> "Monitoring stopped"
                s.isStudying -> "Study Mode Active"
                s.onBreak -> "Scheduled break"
                else -> "Waiting for study context"
            }
        )
    }
    StudyCard("Pomodoro") {
        Toggle("Enable Pomodoro", settings.pomodoro) {
            save(settings.copy(pomodoro = it))
        }
        if (settings.pomodoro) {
            Text(
                clock(
                    if (s.monitoring) s.remaining
                    else settings.focus * 60L
                ),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                if (s.onBreak && s.monitoring) {
                    "Break"
                } else {
                    "Focus — ${settings.orientationLabel} to run"
                }
            )
            val duration = (if (s.onBreak && s.monitoring) settings.rest else settings.focus) * 60f
            val remaining = if (s.monitoring) s.remaining.toFloat() else duration
            LinearProgressIndicator(
                progress = { (1f - remaining / duration.coerceAtLeast(1f)).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp)
            )
            Text("Completed focus intervals: ${s.completed}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
@Composable
private fun Sensors(
    s: StudyUiState,
    settings: UserSettings
) {
    StudyCard("Live context sensors") {
        Text("ACCELEROMETER · m/s²", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            "X: %.2f  Y: %.2f  Z: %.2f".format(
                s.x, s.y, s.z
            )
        )
        val orientation = settings.orientationLabel.replaceFirstChar {
            it.uppercase()
        }
        Text(
            "$orientation: ${s.isFaceDown} · Still: ${s.isStationary}"
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text(
            "Proximity: ${
                when {
                    settings.reverseZ -> "Not required"
                    !s.proximityAvailable -> "Unavailable"
                    s.near == null -> "Waiting"
                    s.near == true -> "Near"
                    else -> "Far"
                }
            }"
        )
        Text(
            "Battery: ${
                if (s.battery < 0) "Unknown"
                else "${s.battery}%"
            } · ${
                if (s.charging) "Plugged in"
                else "Unplugged"
            }"
        )
        if (!s.sensorAvailable) {
            Text("Accelerometer unavailable")
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text(
            if (settings.reverseZ ||
                (s.proximityAvailable && s.near == true)
            ) {
                "Place the phone ${settings.orientationLabel} " +
                        "and keep it still for 5 seconds."
            } else {
                "Place the phone ${settings.orientationLabel} " +
                        "and keep it still for 10 seconds."
            }
        )
    }
}