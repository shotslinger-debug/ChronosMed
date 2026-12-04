package com.chronosmed.app.core.session.domain.repository

import com.chronosmed.app.core.session.domain.model.UserSession
import kotlinx.coroutines.flow.Flow

interface SessionManager {
    val sessionFlow: Flow<UserSession?>
    suspend fun getAccessToken(): String?
    suspend fun saveSession(session: UserSession)
    suspend fun clearSession()
}
