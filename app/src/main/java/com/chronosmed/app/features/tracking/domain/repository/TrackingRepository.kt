package com.chronosmed.app.features.tracking.domain.repository

import com.chronosmed.app.features.tracking.domain.model.MedicationLog
import com.chronosmed.app.features.tracking.domain.model.TrackingMeasurement
import kotlinx.coroutines.flow.Flow

interface TrackingRepository {
    fun observeMeasurements(): Flow<List<TrackingMeasurement>>
    suspend fun saveMeasurement(measurement: TrackingMeasurement)
    fun observeMedicationLogs(): Flow<List<MedicationLog>>
    suspend fun saveMedicationLog(log: MedicationLog)
}
