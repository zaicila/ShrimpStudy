package com.zaicila.shrimpstudy.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zaicila.shrimpstudy.model.StudyUiState

@Composable
fun DashboardScreen(state: StudyUiState) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "ShrimpStudy Dashboard",
            style = MaterialTheme.typography.headlineMedium
        )
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Current Study Status")
                Text(
                    text = when {
                        !state.sensorAvailable -> "Accelerometer unavailable"
                        state.isStudying -> "Study Mode Active"
                        else -> "Not Studying"
                    },
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Live Accelerometer Data",
                    style = MaterialTheme.typography.titleMedium
                )
                Text("X: %.2f".format(state.x))
                Text("Y: %.2f".format(state.x))
                Text("Z: %.2f".format(state.z))
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Detected Context")
                Text("Face Down: ${state.isFaceDown}")
                Text("Stationary: ${state.isStationary}")
            }
        }
    }
}