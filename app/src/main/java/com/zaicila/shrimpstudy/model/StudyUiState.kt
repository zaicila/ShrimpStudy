package com.zaicila.shrimpstudy.model

data class UserSettings(
    val dark: Boolean = false, val pomodoro: Boolean = false,
    val focus: Int = 25, val rest: Int = 5, val allowCharging: Boolean = false,
    val reverseZ: Boolean = false
) {
    val orientationLabel: String
        get() = if (reverseZ) "face up" else "face down"
}
data class StudyUiState(
    val x: Float = 0f, val y: Float = 0f, val z: Float = 0f,
    val near: Boolean? = null, val battery: Int = -1, val charging: Boolean = false,
    val isFaceDown: Boolean = false, val isStationary: Boolean = false,
    val isStudying: Boolean = false, val monitoring: Boolean = false,
    val sensorAvailable: Boolean = true, val proximityAvailable: Boolean = true,
    val sessionSeconds: Long = 0, val remaining: Long = 1500,
    val onBreak: Boolean = false, val completed: Int = 0
)