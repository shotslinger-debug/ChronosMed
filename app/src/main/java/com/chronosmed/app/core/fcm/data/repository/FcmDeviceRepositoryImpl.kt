package com.chronosmed.app.core.fcm.data.repository

import com.chronosmed.app.core.fcm.data.remote.api.DeviceTokenApiService
import com.chronosmed.app.core.fcm.data.remote.dto.RegisterDeviceRequestDto
import com.chronosmed.app.core.fcm.domain.repository.DeviceTokenRepository
import com.chronosmed.app.core.network.util.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json

@Singleton
class FcmDeviceRepositoryImpl @Inject constructor(
    private val apiService: DeviceTokenApiService,
    private val json: Json
) : DeviceTokenRepository {

    override suspend fun registerToken(token: String): Result<Unit> =
        safeApiCall(json) {
            apiService.registerDevice(RegisterDeviceRequestDto(fcmToken = token))
        }

    override suspend fun unregisterToken(token: String): Result<Unit> =
        safeApiCall(json) {
            apiService.unregisterDevice(fcmToken = token)
        }
}
