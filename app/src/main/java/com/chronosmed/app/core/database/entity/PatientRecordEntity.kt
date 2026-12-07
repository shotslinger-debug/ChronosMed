package com.chronosmed.app.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patient_records")
data class PatientRecordEntity(
    @PrimaryKey val id: String,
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
    val latestValueLabel: String,
    val syncStatus: String = SyncStatus.SYNCED.name,
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)
