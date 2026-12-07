package com.chronosmed.app.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tracking_measurements")
data class TrackingMeasurementEntity(
    @PrimaryKey val id: String,
    val measurementType: String,
    val glucoseMgDl: Double?,
    val systolicMmHg: Int?,
    val diastolicMmHg: Int?,
    val heartRateBpm: Int? = null,
    val spo2Percent: Int? = null,
    val weightKg: Double? = null,
    val note: String,
    val recordedAtEpochMs: Long,
    val syncStatus: String = SyncStatus.PENDING_UPLOAD.name
)
