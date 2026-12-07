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
    val trackBloodPressure: Boolean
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
data class PatientEvolutionResponseDto(
    val current: List<MeasurementEntryDto> = emptyList(),
    val previous: List<MeasurementEntryDto> = emptyList()
)
