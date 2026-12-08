package com.zaicila.shrimpstudy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaicila.shrimpstudy.viewModel.StudyViewModel
import com.zaicila.shrimpstudy.ui.components.ContextLogScreen
import com.zaicila.shrimpstudy.ui.components.DashboardScreen
import com.zaicila.shrimpstudy.ui.components.PrivacyScreen
import com.zaicila.shrimpstudy.ui.components.SettingsScreen
import com.zaicila.shrimpstudy.ui.theme.*

class MainActivity : ComponentActivity() {
    private val viewModel: StudyViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var isDarkMode by rememberSaveable {
                mutableStateOf(false)
            }
            ShrimpStudyTheme(darkTheme = isDarkMode) {
                ShrimpStudyApp(
                    viewModel = viewModel,
                    isDarkMode = isDarkMode,
                    onDarkModeChange = {isDarkMode = it}
                )
            }
        }
    }
}

@Composable
fun ShrimpStudyApp(
    viewModel: StudyViewModel,
    isDarkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit
) {
    var selectedScreen by rememberSaveable {
        mutableStateOf("Dashboard")
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val screens = listOf(
        "Dashboard",
        "Context Log",
        "Privacy",
        "Settings"
    )
    Scaffold(
        bottomBar = {
            NavigationBar {
                screens.forEach { screen ->
                    NavigationBarItem(
                        selected = selectedScreen == screen,
                        onClick = {
                            selectedScreen = screen
                        },
                        icon = {
                            Text(
                                when(screen) {
                                    "Dashboard" -> "⌂"
                                    "Context Log" -> "≡"
                                    "Privacy" -> "●"
                                    else -> "⚙"
                                }
                            )
                        },
                        label = {
                            Text(screen)
                        }
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier.padding(padding)
        ) {
            when (selectedScreen) {
                "Dashboard" -> DashboardScreen(state)
                "Context Log" -> ContextLogScreen()
                "Privacy" -> PrivacyScreen()
                "Settings" -> SettingsScreen(
                    isDarkMode = isDarkMode,
                    onDarkModeChange = onDarkModeChange
                )
            }
        }
    }
}