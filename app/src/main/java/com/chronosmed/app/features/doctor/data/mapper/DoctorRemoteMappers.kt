package com.chronosmed.app.features.doctor.data.mapper

import com.chronosmed.app.core.database.entity.MeasurementEntity
import com.chronosmed.app.core.database.entity.PatientRecordEntity
import com.chronosmed.app.core.database.entity.SyncStatus
import com.chronosmed.app.features.doctor.data.remote.dto.DoctorMedicationLogDto
import com.chronosmed.app.features.doctor.data.remote.dto.MeasurementEntryDto
import com.chronosmed.app.features.doctor.data.remote.dto.PatientRecordDto
import com.chronosmed.app.features.doctor.data.remote.dto.PatientRecordRequestDto
import com.chronosmed.app.features.doctor.domain.model.DoctorMedicationLog

fun PatientRecordDto.toEntity(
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
    syncStatus = SyncStatus.SYNCED.name,
    updatedAtEpochMs = updatedAtEpochMs
)

fun PatientRecordEntity.toRequestDto(): PatientRecordRequestDto = PatientRecordRequestDto(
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
    recipePhotoData = recipePhotoData
)

fun DoctorMedicationLogDto.toDomain(): DoctorMedicationLog = DoctorMedicationLog(
    id = id,
    medicationName = medicationName,
    dosage = dosage,
    note = note,
    photoPath = photoPath,
    takenAtEpochMs = takenAtEpochMs
)

fun MeasurementEntryDto.toEntity(
    patientId: String,
    isCurrentPeriod: Boolean,
    createdAtEpochMs: Long
): MeasurementEntity = MeasurementEntity(
    id = id,
    patientId = patientId,
    value = value,
    unit = unit,
    timestampLabel = timestampLabel,
    note = note,
    isCurrentPeriod = isCurrentPeriod,
    syncStatus = SyncStatus.SYNCED.name,
    createdAtEpochMs = createdAtEpochMs
)
