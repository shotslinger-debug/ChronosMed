package com.chronosmed.app.features.tracking.data.mapper

import com.chronosmed.app.core.database.entity.MedicationLogEntity
import com.chronosmed.app.core.database.entity.SyncStatus
import com.chronosmed.app.core.database.entity.TrackingMeasurementEntity
import com.chronosmed.app.features.tracking.data.remote.dto.MeasurementUploadRequestDto
import com.chronosmed.app.features.tracking.data.remote.dto.MedicationLogRequestDto
import com.chronosmed.app.features.tracking.domain.model.MeasurementReading
import com.chronosmed.app.features.tracking.domain.model.MeasurementType
import com.chronosmed.app.features.tracking.domain.model.MedicationLog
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
    is MeasurementReading.HeartRate -> TrackingMeasurementEntity(
        id = id,
        measurementType = MeasurementType.HEART_RATE.name,
        glucoseMgDl = null,
        systolicMmHg = null,
        diastolicMmHg = null,
        heartRateBpm = reading.bpm,
        note = note,
        recordedAtEpochMs = recordedAtEpochMs,
        syncStatus = syncStatus.name
    )
    is MeasurementReading.Spo2 -> TrackingMeasurementEntity(
        id = id,
        measurementType = MeasurementType.SPO2.name,
        glucoseMgDl = null,
        systolicMmHg = null,
        diastolicMmHg = null,
        spo2Percent = reading.percentage,
        note = note,
        recordedAtEpochMs = recordedAtEpochMs,
        syncStatus = syncStatus.name
    )
    is MeasurementReading.Weight -> TrackingMeasurementEntity(
        id = id,
        measurementType = MeasurementType.WEIGHT.name,
        glucoseMgDl = null,
        systolicMmHg = null,
        diastolicMmHg = null,
        weightKg = reading.kg,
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
        MeasurementType.HEART_RATE.name -> MeasurementReading.HeartRate(bpm = heartRateBpm ?: 0)
        MeasurementType.SPO2.name -> MeasurementReading.Spo2(percentage = spo2Percent ?: 0)
        MeasurementType.WEIGHT.name -> MeasurementReading.Weight(kg = weightKg ?: 0.0)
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

fun MedicationLog.toEntity(): MedicationLogEntity = MedicationLogEntity(
    id = id,
    medicationName = medicationName,
    dosage = dosage,
    photoUri = photoUri,
    note = note,
    takenAtEpochMs = takenAtEpochMs,
    syncStatus = syncStatus.name
)

fun MedicationLogEntity.toDomain(): MedicationLog = MedicationLog(
    id = id,
    medicationName = medicationName,
    dosage = dosage,
    photoUri = photoUri,
    note = note,
    takenAtEpochMs = takenAtEpochMs,
    syncStatus = runCatching { SyncStatus.valueOf(syncStatus) }.getOrDefault(SyncStatus.PENDING_UPLOAD)
)

fun MedicationLog.toRequestDto(): MedicationLogRequestDto = MedicationLogRequestDto(
    clientLogId = id,
    medicationName = medicationName,
    dosage = dosage,
    photoEvidenceRef = photoUri,
    note = note,
    takenAtEpochMs = takenAtEpochMs
)

fun TrackingMeasurementEntity.toUploadRequestDto(): MeasurementUploadRequestDto =
    MeasurementUploadRequestDto(
        clientMeasurementId = id,
        measurementType = measurementType,
        glucoseMgDl = glucoseMgDl,
        systolicMmHg = systolicMmHg,
        diastolicMmHg = diastolicMmHg,
        heartRateBpm = heartRateBpm,
        spo2Percent = spo2Percent,
        weightKg = weightKg,
        note = note,
        recordedAtEpochMs = recordedAtEpochMs
    )
