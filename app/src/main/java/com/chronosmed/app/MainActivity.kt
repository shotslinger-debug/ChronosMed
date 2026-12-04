package com.chronosmed.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chronosmed.app.features.doctor.presentation.DoctorRootScreen
import com.chronosmed.app.features.doctor.presentation.DoctorViewModel
import com.chronosmed.app.ui.theme.ChronosMedTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: DoctorViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            ChronosMedTheme(themeMode = state.themeMode) {
                DoctorRootScreen(
                    state = state,
                    onSelectTab = viewModel::selectTab,
                    onOpenEvolution = viewModel::openEvolution,
                    onStartNewRecord = viewModel::startNewRecord,
                    onStartEditRecord = viewModel::startEditRecord,
                    onCancelEdit = viewModel::cancelEdit,
                    onSaveRecord = viewModel::saveRecord,
                    onSetThemeMode = viewModel::setThemeMode
                )
            }
        }
    }
}
