package com.zaicila.shrimpstudy.model

data class StudyUiState(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f,
    val isFaceDown: Boolean = false,
    val isStationary: Boolean = false,
    val isStudying: Boolean = false,
    val sensorAvailable: Boolean = true
)