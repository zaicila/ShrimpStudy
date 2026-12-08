package com.zaicila.shrimpstudy

import android.os.Bundle
import android.Manifest
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zaicila.shrimpstudy.viewModel.StudyViewModel
import com.zaicila.shrimpstudy.ui.components.*
import com.zaicila.shrimpstudy.ui.theme.ShrimpStudyTheme

class MainActivity : ComponentActivity() {
    private val vm: StudyViewModel by viewModels()
    private val permission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { vm.start() }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val settings by vm.settings.collectAsStateWithLifecycle()
            val state by vm.uiState.collectAsStateWithLifecycle()
            val history by vm.history.collectAsStateWithLifecycle()
            var tab by rememberSaveable { mutableStateOf(0) }
            ShrimpStudyTheme(darkTheme = settings.dark) {
                Scaffold(bottomBar = {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        listOf(
                            "Dashboard",
                            "Context Logic",
                            "Privacy",
                            "Settings"
                        ).forEachIndexed { i, label ->
                            NavigationBarItem(
                                selected = tab == i,
                                onClick = { tab = i },
                                icon = { Text(listOf("⌂", "≡", "◇", "⚙")[i], style = MaterialTheme.typography.titleLarge) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                label = { Text(label) })
                        }
                    }
                }) { padding ->
                    Box(Modifier
                        .fillMaxSize()
                        .padding(padding)) {
                        when (tab) {
                            0 -> DashboardScreen(
                                state,
                                settings,
                                vm::save,
                                {
                                    if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED) vm.start() else permission.launch(
                                        Manifest.permission.POST_NOTIFICATIONS
                                    )
                                },
                                vm::stop
                            )
                            1 -> ContextLogScreen(history, settings)
                            2 -> PrivacyScreen(vm::stop, vm::clearHistory)
                            3 -> SettingsScreen(settings, vm::save)
                        }
                    }
                }
            }
        }
    }
}