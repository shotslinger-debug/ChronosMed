package com.chronosmed.app.core.hardware.biometric.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chronosmed.app.core.hardware.biometric.domain.repository.BiometricPreferencesRepository
import com.chronosmed.app.core.hardware.biometric.domain.repository.BiometricUnlockState
import com.chronosmed.app.core.session.domain.model.UserSession
import com.chronosmed.app.core.session.domain.repository.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BiometricUiState(
    val unlockState: BiometricUnlockState = BiometricUnlockState(),
    val statusMessage: String? = null
)

@HiltViewModel
class BiometricViewModel @Inject constructor(
    private val biometricPreferences: BiometricPreferencesRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(BiometricUiState())
    val uiState: StateFlow<BiometricUiState> = _uiState.asStateFlow()

    init {
        biometricPreferences.biometricStateFlow
            .onEach { unlock ->
                _uiState.update { it.copy(unlockState = unlock) }
            }
            .launchIn(viewModelScope)
    }

    fun setBiometricEnabled(enabled: Boolean, activeSession: UserSession?) {
        viewModelScope.launch {
            if (enabled && activeSession != null) {
                biometricPreferences.enableBiometric(activeSession)
                _uiState.update { it.copy(statusMessage = "Inicio con huella activado.") }
            } else {
                biometricPreferences.disableBiometric()
                _uiState.update { it.copy(statusMessage = "Inicio con huella desactivado.") }
            }
        }
    }

    fun restoreBiometricSession(onError: (String) -> Unit = {}) {
        viewModelScope.launch {
            val saved = biometricPreferences.getSavedBiometricSession()
            if (saved != null) {
                sessionManager.saveSession(saved)
            } else {
                onError("No hay una sesión biométrica guardada. Inicia sesión con tu contraseña.")
            }
        }
    }

    fun reportError(message: String) {
        _uiState.update { it.copy(statusMessage = message) }
    }
}
