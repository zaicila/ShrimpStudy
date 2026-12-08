package com.zaicila.shrimpstudy.viewModel

import com.zaicila.shrimpstudy.model.*
import kotlin.math.abs

class StudyEngine {
    private var candidateSince: Long? = null
    private var last: Long? = null
    private var total = 0L
    private var remaining = 1500000L
    private var onBreak = false
    private var completed = 0
    private var wasStudying = false
    private var previousSettings: UserSettings? = null
    private var contextDetected = false
    fun tick(raw: StudyUiState, settings: UserSettings, now: Long): StudyUiState {
        val old = previousSettings
        if (old == null || old.pomodoro != settings.pomodoro || old.focus != settings.focus || old.rest != settings.rest) {
            remaining = settings.focus * 60000L; onBreak = false
        }
        previousSettings = settings
        val dt = (now - (last ?: now)).coerceAtLeast(0L).coerceAtMost(2000L)
        last = now
        val down = if (settings.reverseZ) raw.z > 8f else raw.z < -8f
        val candidate = raw.sensorAvailable &&
                down &&
                raw.isStationary &&
                (!raw.charging || settings.allowCharging)
        val detectionDelay = if (
            settings.reverseZ ||
            (raw.proximityAvailable && raw.near == true)
        ) {
            5000L
        } else {
            10000L
        }
        if (candidate) {
            if (candidateSince == null) {
                candidateSince = now
            }
        } else {
            candidateSince = null
        }
        val detected = candidate && (
                contextDetected ||
                        (candidateSince?.let {
                            now - it >= detectionDelay
                        } ?: false)
                )
        contextDetected = detected
        val studying = detected && !(settings.pomodoro && onBreak)
        if (studying && wasStudying) total += dt
        if (settings.pomodoro && ((studying && wasStudying) || onBreak)) {
            remaining -= dt
            if (remaining <= 0) {
                if (!onBreak) completed++
                onBreak = !onBreak
                remaining = (if (onBreak) settings.rest else settings.focus) * 60000L
            }
        }
        wasStudying = detected && !(settings.pomodoro && onBreak)
        return raw.copy(
            isFaceDown = down,
            isStudying = detected && !(settings.pomodoro && onBreak),
            sessionSeconds = total / 1000,
            remaining = (remaining + 999) / 1000,
            onBreak = onBreak,
            completed = completed
        )
    }
}