package com.chronosmed.app.features.contact.domain.repository

interface ContactRepository {
    suspend fun sendMessage(subject: String, message: String): Result<Unit>
}
