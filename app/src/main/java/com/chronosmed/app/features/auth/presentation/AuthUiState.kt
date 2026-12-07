package com.chronosmed.app.features.auth.presentation

import com.chronosmed.app.core.session.domain.model.UserRole
import com.chronosmed.app.core.session.domain.model.UserSession
import com.chronosmed.app.core.settings.domain.model.ThemeMode

data class AuthUiState(
    val activeSession: UserSession? = null,
    val isCheckingSession: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val isRegisterMode: Boolean = false,
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val selectedRole: UserRole = UserRole.DOCTOR,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)
