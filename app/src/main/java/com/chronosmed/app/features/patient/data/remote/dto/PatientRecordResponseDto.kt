package com.chronosmed.app.features.patient.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class PatientRecordResponseDto(
    val id: String,
    val patientName: String,
    val condition: String,
    val targetRange: String,
    val medicationPlan: String,
    val medicationName: String = "",
    val dosage: String = "",
    val scheduleLabel: String = "",
    val trackGlucose: Boolean = true,
    val trackBloodPressure: Boolean = true,
    val trackHeartRate: Boolean = false,
    val trackSpo2: Boolean = false,
    val trackWeight: Boolean = false,
    val nextAppointmentEpochMs: Long? = null,
    val recipePhotoData: String? = null,
    val doctorName: String = "",
    val doctorSpecialty: String = "Medicina General",
    val doctorPhone: String = "",
    val doctorEmail: String = ""
)

@Serializable
data class ShareRequestDto(
    val id: String,
    val patientRecordId: String,
    val ownerDoctorName: String,
    val targetDoctorName: String,
    val targetDoctorEmail: String,
    val status: String = "PENDING",
    val createdAtEpochMs: Long = 0L
)

@Serializable
data class RespondShareRequestDto(
    val accept: Boolean
)

@Serializable
data class RespondShareResponseDto(
    val ok: Boolean = true,
    val id: String = "",
    val status: String = ""
)
