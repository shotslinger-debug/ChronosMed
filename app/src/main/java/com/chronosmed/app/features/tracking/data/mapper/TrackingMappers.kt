package com.chronosmed.app.features.tracking.data.mapper

import com.chronosmed.app.core.database.entity.SyncStatus
import com.chronosmed.app.core.database.entity.TrackingMeasurementEntity
import com.chronosmed.app.features.tracking.domain.model.MeasurementReading
import com.chronosmed.app.features.tracking.domain.model.MeasurementType
import com.chronosmed.app.features.tracking.domain.model.TrackingMeasurement

fun TrackingMeasurement.toEntity(): TrackingMeasurementEntity = when (reading) {
    is MeasurementReading.Glucose -> TrackingMeasurementEntity(
        id = id,
        measurementType = MeasurementType.GLUCOSE.name,
        glucoseMgDl = reading.mgDl,
        systolicMmHg = null,
        diastolicMmHg = null,
        note = note,
        recordedAtEpochMs = recordedAtEpochMs,
        syncStatus = syncStatus.name
    )
    is MeasurementReading.BloodPressure -> TrackingMeasurementEntity(
        id = id,
        measurementType = MeasurementType.BLOOD_PRESSURE.name,
        glucoseMgDl = null,
        systolicMmHg = reading.systolicMmHg,
        diastolicMmHg = reading.diastolicMmHg,
        note = note,
        recordedAtEpochMs = recordedAtEpochMs,
        syncStatus = syncStatus.name
    )
}

fun TrackingMeasurementEntity.toDomain(): TrackingMeasurement {
    val reading = when (measurementType) {
        MeasurementType.BLOOD_PRESSURE.name -> MeasurementReading.BloodPressure(
            systolicMmHg = systolicMmHg ?: 0,
            diastolicMmHg = diastolicMmHg ?: 0
        )
        else -> MeasurementReading.Glucose(mgDl = glucoseMgDl ?: 0.0)
    }
    return TrackingMeasurement(
        id = id,
        reading = reading,
        note = note,
        recordedAtEpochMs = recordedAtEpochMs,
        syncStatus = runCatching { SyncStatus.valueOf(syncStatus) }.getOrDefault(SyncStatus.PENDING_UPLOAD)
    )
}
