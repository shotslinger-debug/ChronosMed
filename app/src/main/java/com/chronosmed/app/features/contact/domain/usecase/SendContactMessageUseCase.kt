package com.chronosmed.app.features.contact.domain.usecase

import com.chronosmed.app.features.contact.domain.repository.ContactRepository
import javax.inject.Inject

class SendContactMessageUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    suspend operator fun invoke(subject: String, message: String): Result<Unit> {
        val cleanSubject = subject.trim()
        val cleanMessage = message.trim()
        if (cleanSubject.length < 3) {
            return Result.failure(
                IllegalArgumentException("El asunto debe tener al menos 3 caracteres.")
            )
        }
        if (cleanMessage.length < 5) {
            return Result.failure(
                IllegalArgumentException("El mensaje debe tener al menos 5 caracteres.")
            )
        }
        return repository.sendMessage(subject = cleanSubject, message = cleanMessage)
    }
}
