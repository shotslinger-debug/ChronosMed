package com.chronosmed.app.features.patient.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class ShareRequest(
    val id: String,
    val patientRecordId: String,
    val ownerDoctorName: String,
    val targetDoctorName: String,
    val targetDoctorEmail: String,
    val status: String,
    val createdAtEpochMs: Long
)
