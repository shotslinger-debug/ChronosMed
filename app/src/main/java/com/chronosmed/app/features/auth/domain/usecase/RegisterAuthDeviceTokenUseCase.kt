package com.chronosmed.app.features.auth.domain.usecase

import com.chronosmed.app.features.auth.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterAuthDeviceTokenUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(fcmToken: String): Result<Unit> =
        authRepository.registerDeviceToken(fcmToken)
}
