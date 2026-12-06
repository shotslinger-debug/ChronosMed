package com.chronosmed.app.core.fcm.domain.usecase

import com.chronosmed.app.core.fcm.domain.repository.DeviceTokenRepository
import javax.inject.Inject

class UnregisterDeviceTokenUseCase @Inject constructor(
    private val repository: DeviceTokenRepository
) {
    suspend operator fun invoke(token: String): Result<Unit> {
        val cleanToken = token.trim()
        if (cleanToken.isBlank()) {
            return Result.success(Unit)
        }
        return repository.unregisterToken(cleanToken)
    }
}
