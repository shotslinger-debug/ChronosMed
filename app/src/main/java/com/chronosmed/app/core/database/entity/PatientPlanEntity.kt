package com.chronosmed.app.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patient_plan")
data class PatientPlanEntity(
    @PrimaryKey val id: String,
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
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)
