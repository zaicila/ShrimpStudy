package com.zaicila.shrimpstudy.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.zaicila.shrimpstudy.model.*
import kotlinx.coroutines.flow.*
import org.json.JSONArray

private val Context.studyStore by preferencesDataStore("shrimp_study")

class StudyStore(context: Context) {
    private val store = context.applicationContext.studyStore
    private val dark = booleanPreferencesKey("dark")
    private val pomodoro = booleanPreferencesKey("pomodoro")
    private val focus = intPreferencesKey("focus")
    private val rest = intPreferencesKey("rest")
    private val charging = booleanPreferencesKey("charging")
    private val reverse = booleanPreferencesKey("reverse_z")
    private val historyKey = stringPreferencesKey("history")
    val settings = store.data.map {
        UserSettings(
            it[dark] ?: false, it[pomodoro] ?: false,
            it[focus] ?: 25, it[rest] ?: 5, it[charging] ?: false, it[reverse] ?: false
        )
    }
    val history = store.data.map { p ->
        val a = JSONArray(p[historyKey] ?: "[]")
        List(a.length()) { a.getString(it) }
    }
    suspend fun save(s: UserSettings) {
        store.edit { p ->
            p[dark] = s.dark; p[pomodoro] = s.pomodoro; p[focus] = s.focus; p[rest] = s.rest
            p[charging] = s.allowCharging; p[reverse] = s.reverseZ
        }
    }
    suspend fun log(message: String) {
        store.edit { p ->
            val old = JSONArray(p[historyKey] ?: "[]")
            val next = JSONArray().put(
                java.text.DateFormat.getDateTimeInstance()
                    .format(java.util.Date()) + " — " + message
            )
            for (i in 0 until minOf(old.length(), 499)) next.put(old.getString(i))
            p[historyKey] = next.toString()
        }
    }

    suspend fun clear() {
        store.edit { it.remove(historyKey) }
    }
}

object LiveStudy {
    val state = MutableStateFlow(StudyUiState())
}