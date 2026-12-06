package com.chronosmed.app.features.auth.domain.usecase

import com.chronosmed.app.core.session.domain.model.UserSession
import com.chronosmed.app.features.auth.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveSessionUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<UserSession?> = authRepository.observeSession()
}
