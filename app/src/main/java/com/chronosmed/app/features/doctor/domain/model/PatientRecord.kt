package com.chronosmed.app.features.doctor.domain.model

data class PatientRecord(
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
    val latestValueLabel: String
)

data class DoctorRecipeEntry(
    val id: String,
    val photoData: String,
    val medicationSummary: String,
    val createdAtEpochMs: Long
)

data class DoctorMedicationLog(
    val id: String,
    val medicationName: String,
    val dosage: String,
    val note: String,
    val photoPath: String,
    val takenAtEpochMs: Long
)

data class MeasurementEntry(
    val id: String,
    val value: Double,
    val unit: String,
    val timestampLabel: String,
    val note: String
)

enum class TrendDirection {
    IMPROVED,
    STABLE,
    INCREASED,
    NO_DATA
}

data class ClinicalTrend(
    val currentMean: Double,
    val previousMean: Double?,
    val deltaValue: Double?,
    val deltaPercent: Double?,
    val direction: TrendDirection
)
