package com.chronosmed.app.features.tracking.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class MedicationLogRequestDto(
    val clientLogId: String,
    val medicationName: String,
    val dosage: String,
    val photoEvidenceRef: String,
    val note: String,
    val takenAtEpochMs: Long
)
