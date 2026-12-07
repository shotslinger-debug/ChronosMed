package com.chronosmed.app.features.doctor.data.remote.api

import com.chronosmed.app.features.doctor.data.remote.dto.PatientEvolutionResponseDto
import com.chronosmed.app.features.doctor.data.remote.dto.PatientRecordDto
import com.chronosmed.app.features.doctor.data.remote.dto.PatientRecordRequestDto
import com.chronosmed.app.features.doctor.data.remote.dto.ShareRecordRequestDto
import com.chronosmed.app.features.doctor.data.remote.dto.ShareRecordResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface DoctorApiService {

    @GET("api/patients/records")
    suspend fun getPatientRecords(): Response<List<PatientRecordDto>>

    @POST("api/patients/records")
    suspend fun createPatientRecord(
        @Body request: PatientRecordRequestDto
    ): Response<PatientRecordDto>

    @PUT("api/patients/records/{id}")
    suspend fun updatePatientRecord(
        @Path("id") patientId: String,
        @Body request: PatientRecordRequestDto
    ): Response<PatientRecordDto>

    @GET("api/patients/{id}/evolution")
    suspend fun getPatientEvolution(
        @Path("id") patientId: String
    ): Response<PatientEvolutionResponseDto>

    @POST("api/patients/records/{id}/share")
    suspend fun sharePatientRecord(
        @Path("id") patientId: String,
        @Body request: ShareRecordRequestDto
    ): Response<ShareRecordResponseDto>
}
