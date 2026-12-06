package com.chronosmed.app.core.fcm.domain.usecase

import com.chronosmed.app.core.fcm.domain.repository.DeviceTokenRepository
import javax.inject.Inject

class RegisterDeviceTokenUseCase @Inject constructor(
    private val repository: DeviceTokenRepository
) {
    suspend operator fun invoke(token: String): Result<Unit> {
        val cleanToken = token.trim()
        if (cleanToken.isBlank()) {
            return Result.failure(IllegalArgumentException("Token FCM vacío."))
        }
        return repository.registerToken(cleanToken)
    }
}
