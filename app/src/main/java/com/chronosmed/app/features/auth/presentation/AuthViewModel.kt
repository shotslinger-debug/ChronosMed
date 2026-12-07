package com.chronosmed.app.features.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chronosmed.app.core.session.domain.model.UserRole
import com.chronosmed.app.core.settings.domain.usecase.ObserveThemePreferenceUseCase
import com.chronosmed.app.features.auth.domain.usecase.LoginUseCase
import com.chronosmed.app.features.auth.domain.usecase.LogoutUseCase
import com.chronosmed.app.features.auth.domain.usecase.ObserveSessionUseCase
import com.chronosmed.app.features.auth.domain.usecase.RegisterAuthDeviceTokenUseCase
import com.chronosmed.app.features.auth.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val observeSessionUseCase: ObserveSessionUseCase,
    private val observeThemePreferenceUseCase: ObserveThemePreferenceUseCase,
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val registerAuthDeviceTokenUseCase: RegisterAuthDeviceTokenUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        observeSessionUseCase()
            .onEach { session ->
                _uiState.update {
                    it.copy(
                        activeSession = session,
                        isCheckingSession = false
                    )
                }
            }
            .launchIn(viewModelScope)

        observeThemePreferenceUseCase()
            .onEach { mode ->
                _uiState.update { it.copy(themeMode = mode) }
            }
            .launchIn(viewModelScope)
    }

    fun onFullNameChange(value: String) {
        _uiState.update { it.copy(fullName = value, errorMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun onRoleSelected(role: UserRole) {
        _uiState.update { it.copy(selectedRole = role, errorMessage = null) }
    }

    fun toggleAuthMode() {
        _uiState.update {
            it.copy(
                isRegisterMode = !it.isRegisterMode,
                errorMessage = null
            )
        }
    }

    fun submit() {
        val current = _uiState.value
        if (current.isSubmitting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = if (current.isRegisterMode) {
                registerUseCase(
                    fullName = current.fullName,
                    email = current.email,
                    password = current.password,
                    role = current.selectedRole
                )
            } else {
                loginUseCase(
                    email = current.email,
                    password = current.password
                )
            }

            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        password = "",
                        errorMessage = null
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = error.message ?: "No se pudo completar la autenticación."
                    )
                }
            }
        }
    }

    fun logout(fcmToken: String? = null) {
        viewModelScope.launch {
            logoutUseCase(fcmToken)
        }
    }

    fun registerDeviceToken(fcmToken: String) {
        if (fcmToken.isBlank()) return
        viewModelScope.launch {
            registerAuthDeviceTokenUseCase(fcmToken)
        }
    }
}
