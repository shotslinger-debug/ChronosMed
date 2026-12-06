package com.chronosmed.app.features.tracking.domain.model

import com.chronosmed.app.core.database.entity.SyncStatus

data class MedicationLog(
    val id: String,
    val medicationName: String,
    val dosage: String,
    val photoUri: String,
    val note: String,
    val takenAtEpochMs: Long,
    val syncStatus: SyncStatus
)
