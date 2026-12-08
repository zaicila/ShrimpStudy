package com.zaicila.shrimpstudy.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zaicila.shrimpstudy.model.UserSettings

@Composable
fun ContextLogScreen(history: List<String>, settings: UserSettings) {
    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Context Logic", style = MaterialTheme.typography.headlineMedium) }
        item {
            StudyCard("How it works") {
                Text(
                    "The accelerometer detects whether the phone is " +
                            "${settings.orientationLabel} and stationary. " +
                            "The proximity sensor provides additional " +
                            "confidence in the detected study context (if toggle is on face down). " +
                            "Face-up detection takes 5 seconds. Face-down detection takes 5 seconds when proximity is near, otherwise 10 seconds. Charging is allowed only if enabled in Settings."
                )
            }
        }
        item {
            Text(
                "Saved history",
                style = MaterialTheme.typography.titleLarge
            ); if (history.isEmpty()) Text("No events yet.")
        }
        items(history) { event ->
            Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface) {
                Text(event, Modifier.fillMaxWidth().padding(14.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}