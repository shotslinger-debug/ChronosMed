package com.chronosmed.app.features.auth.domain.usecase

import com.chronosmed.app.core.session.domain.model.UserRole
import com.chronosmed.app.core.session.domain.model.UserSession
import com.chronosmed.app.features.auth.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        fullName: String,
        email: String,
        password: String,
        role: UserRole
    ): Result<UserSession> {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim()
        if (cleanName.length < MIN_NAME_LENGTH) {
            return Result.failure(IllegalArgumentException("Ingresa tu nombre completo."))
        }
        if (!EMAIL_REGEX.matches(cleanEmail)) {
            return Result.failure(IllegalArgumentException("Ingresa un correo electrónico válido."))
        }
        if (password.length < MIN_PASSWORD_LENGTH) {
            return Result.failure(
                IllegalArgumentException("La contraseña debe tener al menos $MIN_PASSWORD_LENGTH caracteres.")
            )
        }
        return authRepository.register(cleanName, cleanEmail, password, role)
    }

    private companion object {
        const val MIN_NAME_LENGTH = 3
        const val MIN_PASSWORD_LENGTH = 8
        val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
