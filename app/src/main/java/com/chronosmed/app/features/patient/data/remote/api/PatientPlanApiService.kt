package com.chronosmed.app.features.patient.data.remote.api

import com.chronosmed.app.features.patient.data.remote.dto.PatientRecordResponseDto
import retrofit2.Response
import retrofit2.http.GET

interface PatientPlanApiService {
    @GET("api/patients/my-record")
    suspend fun getMyRecord(): Response<PatientRecordResponseDto>
}
