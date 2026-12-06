package com.chronosmed.app.core.fcm.data.remote.api

import com.chronosmed.app.core.fcm.data.remote.dto.RegisterDeviceRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.Query

interface DeviceTokenApiService {
    @POST("api/devices")
    suspend fun registerDevice(@Body request: RegisterDeviceRequestDto): Response<Unit>

    @DELETE("api/devices")
    suspend fun unregisterDevice(@Query("fcmToken") fcmToken: String): Response<Unit>
}
