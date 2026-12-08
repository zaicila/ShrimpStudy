package com.zaicila.shrimpstudy.ui.components

import androidx.compose.foundation.layout.*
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
    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge)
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
            Text(
                "ShrimpStudy",
                style = MaterialTheme.typography.headlineMedium
            )
            Button(onClick = if (s.monitoring) stop else start) {
                Text(
                    if (s.monitoring) "Stop monitoring"
                    else "Start monitoring"
                )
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
            style = MaterialTheme.typography.headlineLarge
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
                style = MaterialTheme.typography.headlineLarge
            )
            Text(
                if (s.onBreak && s.monitoring) {
                    "Break"
                } else {
                    "Focus — ${settings.orientationLabel} to run"
                }
            )
            Text("Completed: ${s.completed}")
        }
    }
}
@Composable
private fun Sensors(
    s: StudyUiState,
    settings: UserSettings
) {
    StudyCard("Live context sensors") {
        Text("Accelerometer (m/s²)")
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