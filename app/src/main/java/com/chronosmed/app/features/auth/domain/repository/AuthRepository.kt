package com.chronosmed.app.features.auth.domain.repository

import com.chronosmed.app.core.session.domain.model.UserRole
import com.chronosmed.app.core.session.domain.model.UserSession
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observeSession(): Flow<UserSession?>
    suspend fun login(email: String, password: String): Result<UserSession>
    suspend fun register(
        fullName: String,
        email: String,
        password: String,
        role: UserRole
    ): Result<UserSession>
    suspend fun logout(fcmToken: String? = null): Result<Unit>
    suspend fun registerDeviceToken(fcmToken: String): Result<Unit>
}
