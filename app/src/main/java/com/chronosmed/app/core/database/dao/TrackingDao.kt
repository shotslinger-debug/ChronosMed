package com.chronosmed.app.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.chronosmed.app.core.database.entity.MedicationLogEntity
import com.chronosmed.app.core.database.entity.SyncStatus
import com.chronosmed.app.core.database.entity.TrackingMeasurementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackingDao {

    @Query("SELECT * FROM tracking_measurements ORDER BY recordedAtEpochMs DESC")
    fun observeMeasurements(): Flow<List<TrackingMeasurementEntity>>

    @Query(
        "SELECT * FROM tracking_measurements " +
            "WHERE syncStatus = :status ORDER BY recordedAtEpochMs ASC"
    )
    suspend fun getPendingMeasurements(
        status: String = SyncStatus.PENDING_UPLOAD.name
    ): List<TrackingMeasurementEntity>

    @Upsert
    suspend fun upsertMeasurement(entity: TrackingMeasurementEntity)

    @Query("UPDATE tracking_measurements SET syncStatus = :status WHERE id = :id")
    suspend fun updateMeasurementSyncStatus(
        id: String,
        status: String = SyncStatus.SYNCED.name
    )

    @Query("SELECT * FROM medication_logs ORDER BY takenAtEpochMs DESC")
    fun observeMedicationLogs(): Flow<List<MedicationLogEntity>>

    @Query(
        "SELECT * FROM medication_logs " +
            "WHERE syncStatus = :status ORDER BY takenAtEpochMs ASC"
    )
    suspend fun getPendingMedicationLogs(
        status: String = SyncStatus.PENDING_UPLOAD.name
    ): List<MedicationLogEntity>

    @Upsert
    suspend fun upsertMedicationLog(entity: MedicationLogEntity)

    @Query("UPDATE medication_logs SET syncStatus = :status WHERE id = :id")
    suspend fun updateMedicationLogSyncStatus(
        id: String,
        status: String = SyncStatus.SYNCED.name
    )

    @Query("DELETE FROM tracking_measurements")
    suspend fun clearMeasurements()

    @Query("DELETE FROM medication_logs")
    suspend fun clearMedicationLogs()
}
