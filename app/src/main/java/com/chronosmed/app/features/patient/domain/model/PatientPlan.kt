package com.chronosmed.app.features.patient.domain.model

data class PatientPlan(
    val id: String,
    val patientName: String,
    val condition: String,
    val targetRange: String,
    val medicationPlan: String,
    val medicationName: String,
    val dosage: String,
    val scheduleLabel: String,
    val trackGlucose: Boolean,
    val trackBloodPressure: Boolean,
    val trackHeartRate: Boolean = false,
    val trackSpo2: Boolean = false,
    val trackWeight: Boolean = false,
    val nextAppointmentEpochMs: Long? = null,
    val recipePhotoData: String? = null,
    val doctorName: String,
    val doctorSpecialty: String = "Medicina General",
    val doctorPhone: String,
    val doctorEmail: String,
    val updatedAtEpochMs: Long
)
