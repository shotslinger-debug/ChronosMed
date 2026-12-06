package com.chronosmed.app.features.auth.data.remote.api

import com.chronosmed.app.features.auth.data.remote.dto.AuthResponseDto
import com.chronosmed.app.features.auth.data.remote.dto.DeviceTokenRequestDto
import com.chronosmed.app.features.auth.data.remote.dto.LoginRequestDto
import com.chronosmed.app.features.auth.data.remote.dto.RegisterRequestDto
import com.chronosmed.app.features.auth.data.remote.dto.UserProfileDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.POST

interface AuthApiService {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<AuthResponseDto>

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequestDto): Response<AuthResponseDto>

    @GET("api/users/me")
    suspend fun getCurrentUser(): Response<UserProfileDto>

    @POST("api/devices")
    suspend fun registerDevice(@Body request: DeviceTokenRequestDto): Response<Unit>

    @HTTP(method = "DELETE", path = "api/devices", hasBody = true)
    suspend fun unregisterDevice(@Body request: DeviceTokenRequestDto): Response<Unit>
}
