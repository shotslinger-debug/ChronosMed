package com.chronosmed.app.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.chronosmed.app.core.database.entity.MeasurementEntity
import com.chronosmed.app.core.database.entity.PatientRecordEntity
import com.chronosmed.app.core.database.entity.RecipeHistoryEntity
import com.chronosmed.app.core.database.entity.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface DoctorDao {

    @Query("SELECT * FROM patient_records ORDER BY patientName ASC")
    fun observePatients(): Flow<List<PatientRecordEntity>>

    @Query("SELECT COUNT(*) FROM patient_records")
    suspend fun countPatients(): Int

    @Upsert
    suspend fun upsertPatient(patient: PatientRecordEntity)

    @Upsert
    suspend fun upsertPatients(patients: List<PatientRecordEntity>)

    @Query("SELECT * FROM patient_records WHERE syncStatus = :status")
    suspend fun getPatientsBySyncStatus(
        status: String = SyncStatus.PENDING_UPLOAD.name
    ): List<PatientRecordEntity>

    @Query("UPDATE patient_records SET syncStatus = :status WHERE id = :patientId")
    suspend fun updatePatientSyncStatus(
        patientId: String,
        status: String = SyncStatus.SYNCED.name
    )

    @Query(
        "SELECT * FROM measurements " +
            "WHERE patientId = :patientId AND isCurrentPeriod = :isCurrentPeriod " +
            "ORDER BY createdAtEpochMs ASC"
    )
    suspend fun getMeasurementsForPatient(
        patientId: String,
        isCurrentPeriod: Boolean
    ): List<MeasurementEntity>

    @Upsert
    suspend fun upsertMeasurements(measurements: List<MeasurementEntity>)

    @Query("SELECT * FROM measurements WHERE syncStatus = :status ORDER BY createdAtEpochMs ASC")
    suspend fun getMeasurementsBySyncStatus(
        status: String = SyncStatus.PENDING_UPLOAD.name
    ): List<MeasurementEntity>

    @Query("UPDATE measurements SET syncStatus = :status WHERE id = :measurementId")
    suspend fun updateMeasurementSyncStatus(
        measurementId: String,
        status: String = SyncStatus.SYNCED.name
    )

    @Query("SELECT * FROM recipe_history WHERE patientId = :patientId ORDER BY createdAtEpochMs DESC")
    suspend fun getRecipeHistoryForPatient(patientId: String): List<RecipeHistoryEntity>

    @Upsert
    suspend fun upsertRecipeHistory(entry: RecipeHistoryEntity)

    @Upsert
    suspend fun upsertRecipeHistoryList(entries: List<RecipeHistoryEntity>)

    @Query("DELETE FROM patient_records WHERE syncStatus = :status")
    suspend fun deletePatientsBySyncStatus(
        status: String = SyncStatus.SYNCED.name
    )

    @Query("DELETE FROM patient_records")
    suspend fun clearAllPatients()

    @Query("DELETE FROM measurements")
    suspend fun clearAllMeasurements()

    @Query("DELETE FROM recipe_history")
    suspend fun clearAllRecipes()
}
