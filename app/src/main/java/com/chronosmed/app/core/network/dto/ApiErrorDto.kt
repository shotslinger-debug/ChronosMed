package com.chronosmed.app.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class ApiErrorDto(
    val message: String,
    val code: String? = null
)
