package com.chronosmed.app.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medication_logs")
data class MedicationLogEntity(
    @PrimaryKey val id: String,
    val medicationName: String,
    val dosage: String,
    val photoUri: String,
    val note: String,
    val takenAtEpochMs: Long,
    val syncStatus: String = SyncStatus.PENDING_UPLOAD.name
)
