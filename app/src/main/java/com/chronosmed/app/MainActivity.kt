package com.chronosmed.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chronosmed.app.core.hardware.camera.data.datasource.CameraDataSource
import com.chronosmed.app.core.session.domain.model.UserRole
import com.chronosmed.app.features.auth.presentation.AuthRootScreen
import com.chronosmed.app.features.auth.presentation.AuthViewModel
import com.chronosmed.app.features.doctor.presentation.DoctorRootScreen
import com.chronosmed.app.features.doctor.presentation.DoctorViewModel
import com.chronosmed.app.features.patient.presentation.PatientTrackingRootScreen
import com.chronosmed.app.ui.theme.ChronosMedTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var cameraDataSource: CameraDataSource

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val authViewModel: AuthViewModel = hiltViewModel()
            val authState by authViewModel.uiState.collectAsStateWithLifecycle()

            ChronosMedTheme(themeMode = authState.themeMode) {
                when {
                    authState.isCheckingSession -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    authState.activeSession == null -> {
                        AuthRootScreen(
                            state = authState,
                            onFullNameChange = authViewModel::onFullNameChange,
                            onEmailChange = authViewModel::onEmailChange,
                            onPasswordChange = authViewModel::onPasswordChange,
                            onRoleSelected = authViewModel::onRoleSelected,
                            onToggleMode = authViewModel::toggleAuthMode,
                            onSubmit = authViewModel::submit
                        )
                    }

                    authState.activeSession?.role == UserRole.DOCTOR -> {
                        val doctorViewModel: DoctorViewModel = hiltViewModel()
                        val doctorState by doctorViewModel.uiState.collectAsStateWithLifecycle()
                        DoctorRootScreen(
                            state = doctorState,
                            onSelectTab = doctorViewModel::selectTab,
                            onOpenEvolution = doctorViewModel::openEvolution,
                            onStartNewRecord = doctorViewModel::startNewRecord,
                            onStartEditRecord = doctorViewModel::startEditRecord,
                            onCancelEdit = doctorViewModel::cancelEdit,
                            onSaveRecord = doctorViewModel::saveRecord,
                            onSetThemeMode = doctorViewModel::setThemeMode
                        )
                    }

                    else -> {
                        PatientTrackingRootScreen(cameraDataSource = cameraDataSource)
                    }
                }
            }
        }
    }
}
