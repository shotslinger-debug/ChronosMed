package com.chronosmed.app.features.tracking.data.remote.api

import com.chronosmed.app.features.tracking.data.remote.dto.MeasurementUploadRequestDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface TrackingRemoteApiService {

    @POST("api/measurements")
    suspend fun uploadMeasurement(
        @Body request: MeasurementUploadRequestDto
    ): Response<Unit>

    @Multipart
    @POST("api/medications/logs")
    suspend fun uploadMedicationLog(
        @Part("clientLogId") clientLogId: RequestBody,
        @Part("medicationName") medicationName: RequestBody,
        @Part("dosage") dosage: RequestBody,
        @Part("note") note: RequestBody,
        @Part("takenAtEpochMs") takenAtEpochMs: RequestBody,
        @Part photo: MultipartBody.Part
    ): Response<Unit>
}
