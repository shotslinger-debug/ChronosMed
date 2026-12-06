package com.chronosmed.app.features.contact.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ContactRequestDto(
    val subject: String,
    val message: String
)
