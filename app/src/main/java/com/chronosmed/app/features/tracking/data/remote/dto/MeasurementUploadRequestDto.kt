package com.chronosmed.app.features.tracking.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class MeasurementUploadRequestDto(
    val clientMeasurementId: String,
    val measurementType: String,
    val glucoseMgDl: Double? = null,
    val systolicMmHg: Int? = null,
    val diastolicMmHg: Int? = null,
    val heartRateBpm: Int? = null,
    val spo2Percent: Int? = null,
    val weightKg: Double? = null,
    val note: String,
    val recordedAtEpochMs: Long
)
