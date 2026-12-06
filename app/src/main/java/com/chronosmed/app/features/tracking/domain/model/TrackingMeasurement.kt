package com.chronosmed.app.features.tracking.domain.model

import com.chronosmed.app.core.database.entity.SyncStatus

enum class MeasurementType {
    GLUCOSE,
    BLOOD_PRESSURE
}

sealed interface MeasurementReading {
    data class Glucose(val mgDl: Double) : MeasurementReading
    data class BloodPressure(
        val systolicMmHg: Int,
        val diastolicMmHg: Int
    ) : MeasurementReading
}

data class TrackingMeasurement(
    val id: String,
    val reading: MeasurementReading,
    val note: String,
    val recordedAtEpochMs: Long,
    val syncStatus: SyncStatus
)
