package com.chronosmed.app.features.contact.data.repository

import com.chronosmed.app.core.network.util.safeApiCall
import com.chronosmed.app.features.contact.data.remote.api.ContactApiService
import com.chronosmed.app.features.contact.data.remote.dto.ContactRequestDto
import com.chronosmed.app.features.contact.domain.repository.ContactRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json

@Singleton
class RemoteContactRepositoryImpl @Inject constructor(
    private val apiService: ContactApiService,
    private val json: Json
) : ContactRepository {

    override suspend fun sendMessage(subject: String, message: String): Result<Unit> =
        safeApiCall(json) {
            apiService.sendContactMessage(
                ContactRequestDto(subject = subject, message = message)
            )
        }
}
