package com.chronosmed.app.features.tracking.domain.model

import com.chronosmed.app.core.database.entity.SyncStatus

enum class MeasurementType {
    GLUCOSE,
    BLOOD_PRESSURE,
    HEART_RATE,
    SPO2,
    WEIGHT
}

sealed interface MeasurementReading {
    data class Glucose(val mgDl: Double) : MeasurementReading
    data class BloodPressure(
        val systolicMmHg: Int,
        val diastolicMmHg: Int
    ) : MeasurementReading
    data class HeartRate(val bpm: Int) : MeasurementReading
    data class Spo2(val percentage: Int) : MeasurementReading
    data class Weight(val kg: Double) : MeasurementReading
}

data class TrackingMeasurement(
    val id: String,
    val reading: MeasurementReading,
    val note: String,
    val recordedAtEpochMs: Long,
    val syncStatus: SyncStatus
)
