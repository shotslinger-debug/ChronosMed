package com.chronosmed.app.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "measurements",
    indices = [Index(value = ["patientId", "isCurrentPeriod"])]
)
data class MeasurementEntity(
    @PrimaryKey val id: String,
    val patientId: String,
    val value: Double,
    val unit: String,
    val timestampLabel: String,
    val note: String,
    val isCurrentPeriod: Boolean,
    val syncStatus: String = SyncStatus.SYNCED.name,
    val createdAtEpochMs: Long = System.currentTimeMillis()
)
