package com.chronosmed.app.features.patient.data.remote.api

import com.chronosmed.app.features.patient.data.remote.dto.PatientRecordResponseDto
import com.chronosmed.app.features.patient.data.remote.dto.RespondShareRequestDto
import com.chronosmed.app.features.patient.data.remote.dto.RespondShareResponseDto
import com.chronosmed.app.features.patient.data.remote.dto.ShareRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface PatientPlanApiService {
    @GET("api/patients/my-record")
    suspend fun getMyRecord(): Response<PatientRecordResponseDto>

    @GET("api/patients/my-share-requests")
    suspend fun getMyShareRequests(): Response<List<ShareRequestDto>>

    @POST("api/patients/my-share-requests/{shareId}/respond")
    suspend fun respondShareRequest(
        @Path("shareId") shareId: String,
        @Body body: RespondShareRequestDto
    ): Response<RespondShareResponseDto>
}
