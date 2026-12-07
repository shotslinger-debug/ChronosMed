package com.chronosmed.app.features.doctor.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class PatientRecordDto(
    val id: String,
    val patientName: String,
    val patientEmail: String,
    val condition: String,
    val targetRange: String,
    val medicationPlan: String,
    val trackGlucose: Boolean,
    val trackBloodPressure: Boolean,
    val trackHeartRate: Boolean = false,
    val trackSpo2: Boolean = false,
    val trackWeight: Boolean = false,
    val nextAppointmentEpochMs: Long? = null,
    val recipePhotoData: String? = null,
    val latestValueLabel: String = "Sin mediciones recientes"
)

@Serializable
data class PatientRecordRequestDto(
    val id: String,
    val patientName: String,
    val patientEmail: String,
    val condition: String,
    val targetRange: String,
    val medicationPlan: String,
    val trackGlucose: Boolean,
    val trackBloodPressure: Boolean,
    val trackHeartRate: Boolean = false,
    val trackSpo2: Boolean = false,
    val trackWeight: Boolean = false,
    val nextAppointmentEpochMs: Long? = null,
    val recipePhotoData: String? = null
)

@Serializable
data class MeasurementEntryDto(
    val id: String,
    val value: Double,
    val unit: String,
    val timestampLabel: String,
    val note: String = ""
)

@Serializable
data class DoctorMedicationLogDto(
    val id: String,
    val medicationName: String,
    val dosage: String = "",
    val note: String = "",
    val photoPath: String = "",
    val takenAtEpochMs: Long = 0L
)

@Serializable
data class DoctorRecipeDto(
    val id: String,
    val photoData: String,
    val medicationSummary: String = "",
    val createdAtEpochMs: Long = 0L
)

@Serializable
data class PatientEvolutionResponseDto(
    val current: List<MeasurementEntryDto> = emptyList(),
    val previous: List<MeasurementEntryDto> = emptyList(),
    val medicationLogs: List<DoctorMedicationLogDto> = emptyList(),
    val recipes: List<DoctorRecipeDto> = emptyList()
)

@Serializable
data class ShareRecordRequestDto(
    val targetDoctorEmail: String
)

@Serializable
data class ShareRecordResponseDto(
    val ok: Boolean = true,
    val id: String = "",
    val status: String = "PENDING",
    val message: String = ""
)
