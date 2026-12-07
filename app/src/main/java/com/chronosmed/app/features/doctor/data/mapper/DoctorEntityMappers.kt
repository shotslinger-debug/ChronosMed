package com.chronosmed.app.features.doctor.data.mapper

import com.chronosmed.app.core.database.entity.MeasurementEntity
import com.chronosmed.app.core.database.entity.PatientRecordEntity
import com.chronosmed.app.core.database.entity.SyncStatus
import com.chronosmed.app.features.doctor.domain.model.MeasurementEntry
import com.chronosmed.app.features.doctor.domain.model.PatientRecord

fun PatientRecordEntity.toDomain(): PatientRecord = PatientRecord(
    id = id,
    patientName = patientName,
    patientEmail = patientEmail,
    condition = condition,
    targetRange = targetRange,
    medicationPlan = medicationPlan,
    trackGlucose = trackGlucose,
    trackBloodPressure = trackBloodPressure,
    trackHeartRate = trackHeartRate,
    trackSpo2 = trackSpo2,
    trackWeight = trackWeight,
    nextAppointmentEpochMs = nextAppointmentEpochMs,
    recipePhotoData = recipePhotoData,
    latestValueLabel = latestValueLabel
)

fun PatientRecord.toEntity(
    syncStatus: SyncStatus = SyncStatus.PENDING_UPLOAD,
    updatedAtEpochMs: Long = System.currentTimeMillis()
): PatientRecordEntity = PatientRecordEntity(
    id = id,
    patientName = patientName,
    patientEmail = patientEmail,
    condition = condition,
    targetRange = targetRange,
    medicationPlan = medicationPlan,
    trackGlucose = trackGlucose,
    trackBloodPressure = trackBloodPressure,
    trackHeartRate = trackHeartRate,
    trackSpo2 = trackSpo2,
    trackWeight = trackWeight,
    nextAppointmentEpochMs = nextAppointmentEpochMs,
    recipePhotoData = recipePhotoData,
    latestValueLabel = latestValueLabel,
    syncStatus = syncStatus.name,
    updatedAtEpochMs = updatedAtEpochMs
)

fun MeasurementEntity.toDomain(): MeasurementEntry = MeasurementEntry(
    id = id,
    value = value,
    unit = unit,
    timestampLabel = timestampLabel,
    note = note
)

fun MeasurementEntry.toEntity(
    patientId: String,
    isCurrentPeriod: Boolean,
    syncStatus: SyncStatus = SyncStatus.SYNCED,
    createdAtEpochMs: Long = System.currentTimeMillis()
): MeasurementEntity = MeasurementEntity(
    id = id,
    patientId = patientId,
    value = value,
    unit = unit,
    timestampLabel = timestampLabel,
    note = note,
    isCurrentPeriod = isCurrentPeriod,
    syncStatus = syncStatus.name,
    createdAtEpochMs = createdAtEpochMs
)
