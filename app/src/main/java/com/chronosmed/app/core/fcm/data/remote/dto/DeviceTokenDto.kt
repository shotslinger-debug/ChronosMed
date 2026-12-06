package com.chronosmed.app.core.fcm.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class RegisterDeviceRequestDto(
    val fcmToken: String,
    val platform: String = "ANDROID"
)
