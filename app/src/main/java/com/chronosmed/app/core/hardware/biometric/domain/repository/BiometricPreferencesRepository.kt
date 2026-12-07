package com.chronosmed.app.core.hardware.biometric.domain.repository

import com.chronosmed.app.core.session.domain.model.UserSession
import kotlinx.coroutines.flow.Flow

data class BiometricUnlockState(
    val isEnabled: Boolean = false,
    val savedEmail: String? = null,
    val hasSavedSession: Boolean = false
)

interface BiometricPreferencesRepository {
    val biometricStateFlow: Flow<BiometricUnlockState>
    suspend fun enableBiometric(session: UserSession)
    suspend fun disableBiometric()
    suspend fun getSavedBiometricSession(): UserSession?
}
