package com.zaicila.shrimpstudy.viewModel

import android.app.Application
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.*
import com.zaicila.shrimpstudy.data.*
import com.zaicila.shrimpstudy.model.*
import com.zaicila.shrimpstudy.service.StudyMonitoringService
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class StudyViewModel(application: Application) : AndroidViewModel(application) {
    private val store = StudyStore(application)
    val uiState = LiveStudy.state.asStateFlow()
    val settings = store.settings.stateIn(viewModelScope, SharingStarted.Eagerly, UserSettings())
    val history = store.history.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    fun save(s: UserSettings) {
        viewModelScope.launch { store.save(s) }
    }
    fun clearHistory() {
        viewModelScope.launch { store.clear() }
    }
    fun start() {
        val app = getApplication<Application>(); ContextCompat.startForegroundService(
            app,
            Intent(app, StudyMonitoringService::class.java)
        )
    }
    fun stop() {
        val app = getApplication<Application>(); app.stopService(
            Intent(
                app,
                StudyMonitoringService::class.java
            )
        )
    }
}