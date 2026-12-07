package com.chronosmed.app.features.patient.data.mapper

import com.chronosmed.app.core.database.entity.PatientPlanEntity
import com.chronosmed.app.features.patient.data.remote.dto.PatientRecordResponseDto
import com.chronosmed.app.features.patient.domain.model.PatientPlan

fun PatientRecordResponseDto.toEntity(
    updatedAtEpochMs: Long = System.currentTimeMillis()
): PatientPlanEntity = PatientPlanEntity(
    id = id,
    patientName = patientName,
    condition = condition,
    targetRange = targetRange,
    medicationPlan = medicationPlan,
    medicationName = medicationName.ifBlank { medicationPlan },
    dosage = dosage,
    scheduleLabel = scheduleLabel,
    trackGlucose = trackGlucose,
    trackBloodPressure = trackBloodPressure,
    trackHeartRate = trackHeartRate,
    trackSpo2 = trackSpo2,
    trackWeight = trackWeight,
    nextAppointmentEpochMs = nextAppointmentEpochMs,
    recipePhotoData = recipePhotoData,
    doctorName = doctorName,
    doctorSpecialty = doctorSpecialty,
    doctorPhone = doctorPhone,
    doctorEmail = doctorEmail,
    updatedAtEpochMs = updatedAtEpochMs
)

fun PatientPlanEntity.toDomain(): PatientPlan = PatientPlan(
    id = id,
    patientName = patientName,
    condition = condition,
    targetRange = targetRange,
    medicationPlan = medicationPlan,
    medicationName = medicationName,
    dosage = dosage,
    scheduleLabel = scheduleLabel,
    trackGlucose = trackGlucose,
    trackBloodPressure = trackBloodPressure,
    trackHeartRate = trackHeartRate,
    trackSpo2 = trackSpo2,
    trackWeight = trackWeight,
    nextAppointmentEpochMs = nextAppointmentEpochMs,
    recipePhotoData = recipePhotoData,
    doctorName = doctorName,
    doctorSpecialty = doctorSpecialty,
    doctorPhone = doctorPhone,
    doctorEmail = doctorEmail,
    updatedAtEpochMs = updatedAtEpochMs
)
