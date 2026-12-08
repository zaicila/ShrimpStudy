package com.zaicila.shrimpstudy.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun PrivacyScreen() {
    Text("ShrimpStudy uses accelerometer data to " +
        "detect phone movement and orientation. " +
        "Sensor data is processed locally.")
}