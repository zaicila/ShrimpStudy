package com.zaicila.shrimpstudy.viewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zaicila.shrimpstudy.data.AccelerometerRepository
import com.zaicila.shrimpstudy.model.StudyUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs

class StudyViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AccelerometerRepository(application)
    private val _uiState = MutableStateFlow(
        StudyUiState(sensorAvailable = repository.isAvailable)
    )
    val uiState = _uiState.asStateFlow()
    private var previousX = 0f
    private var previousY = 0f
    private var previousZ = 0f
    private var hasPreviousReading = false
    init {
        viewModelScope.launch {
            repository.readings().collect { reading ->
                val movement = if (hasPreviousReading) {
                    abs(reading.x - previousX) +
                            abs(reading.y - previousY) +
                            abs((reading.z - previousZ))
                } else {
                    Float.MAX_VALUE
                }
                val faceDown = reading.z < -8f
                val stationary = movement < 0.3f
                _uiState.value = StudyUiState(
                    x = reading.x,
                    y = reading.y,
                    z = reading.z,
                    isFaceDown = faceDown,
                    isStationary = stationary,
                    isStudying = faceDown && stationary,
                    sensorAvailable = repository.isAvailable
                )
                previousX = reading.x
                previousY = reading.y
                previousZ = reading.z
                hasPreviousReading = true
            }
        }
    }
}