package com.chronosmed.app.features.contact.presentation

import androidx.compose.runtime.Immutable

@Immutable
data class ContactUiState(
    val subject: String = "",
    val message: String = "",
    val isSending: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null,
    val intentWarning: String? = null
)
