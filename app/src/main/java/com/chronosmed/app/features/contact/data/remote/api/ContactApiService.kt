package com.chronosmed.app.features.contact.data.remote.api

import com.chronosmed.app.features.contact.data.remote.dto.ContactRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ContactApiService {
    @POST("api/contact")
    suspend fun sendContactMessage(@Body request: ContactRequestDto): Response<Unit>
}
