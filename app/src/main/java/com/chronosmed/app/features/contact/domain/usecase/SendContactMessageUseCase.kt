package com.chronosmed.app.features.contact.domain.usecase

import com.chronosmed.app.features.contact.domain.repository.ContactRepository
import javax.inject.Inject

class SendContactMessageUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    suspend operator fun invoke(subject: String, message: String): Result<Unit> {
        val cleanSubject = subject.trim()
        val cleanMessage = message.trim()
        if (cleanSubject.isBlank()) {
            return Result.failure(IllegalArgumentException("El asunto es obligatorio."))
        }
        if (cleanMessage.isBlank()) {
            return Result.failure(IllegalArgumentException("El mensaje no puede estar vacío."))
        }
        return repository.sendMessage(subject = cleanSubject, message = cleanMessage)
    }
}
