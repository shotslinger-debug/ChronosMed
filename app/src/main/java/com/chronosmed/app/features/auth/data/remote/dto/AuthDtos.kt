package com.chronosmed.app.features.auth.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequestDto(
    val fullName: String,
    val email: String,
    val password: String,
    val role: String
)

@Serializable
data class UserProfileDto(
    val id: String,
    val fullName: String,
    val email: String,
    val role: String
)

@Serializable
data class AuthResponseDto(
    val token: String,
    val user: UserProfileDto
)

@Serializable
data class DeviceTokenRequestDto(
    val fcmToken: String,
    val platform: String = "ANDROID"
)
