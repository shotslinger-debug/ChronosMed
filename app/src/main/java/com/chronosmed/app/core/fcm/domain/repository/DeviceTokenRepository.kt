package com.chronosmed.app.core.fcm.domain.repository

interface DeviceTokenRepository {
    suspend fun registerToken(token: String): Result<Unit>
    suspend fun unregisterToken(token: String): Result<Unit>
}
