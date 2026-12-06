package com.chronosmed.app.features.tracking.data.repository

import android.content.Context
import com.chronosmed.app.core.database.dao.TrackingDao
import com.chronosmed.app.core.sync.PendingSyncWorker
import com.chronosmed.app.features.tracking.data.mapper.toDomain
import com.chronosmed.app.features.tracking.data.mapper.toEntity
import com.chronosmed.app.features.tracking.domain.model.MedicationLog
import com.chronosmed.app.features.tracking.domain.model.TrackingMeasurement
import com.chronosmed.app.features.tracking.domain.repository.TrackingRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class RoomTrackingRepositoryImpl @Inject constructor(
    private val trackingDao: TrackingDao,
    @param:ApplicationContext private val appContext: Context
) : TrackingRepository {

    override fun observeMeasurements(): Flow<List<TrackingMeasurement>> =
        trackingDao.observeMeasurements().map { list -> list.map { it.toDomain() } }

    override suspend fun saveMeasurement(measurement: TrackingMeasurement) {
        trackingDao.upsertMeasurement(measurement.toEntity())
        PendingSyncWorker.enqueue(appContext)
    }

    override fun observeMedicationLogs(): Flow<List<MedicationLog>> =
        trackingDao.observeMedicationLogs().map { list -> list.map { it.toDomain() } }

    override suspend fun saveMedicationLog(log: MedicationLog) {
        trackingDao.upsertMedicationLog(log.toEntity())
        PendingSyncWorker.enqueue(appContext)
    }
}
