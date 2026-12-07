package com.chronosmed.app.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.chronosmed.app.core.database.entity.PatientPlanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PatientPlanDao {

    @Query("SELECT * FROM patient_plan ORDER BY updatedAtEpochMs DESC LIMIT 1")
    fun observePatientPlan(): Flow<PatientPlanEntity?>

    @Query("SELECT * FROM patient_plan ORDER BY updatedAtEpochMs DESC LIMIT 1")
    suspend fun getPatientPlan(): PatientPlanEntity?

    @Upsert
    suspend fun upsertPatientPlan(plan: PatientPlanEntity)

    @Query("DELETE FROM patient_plan")
    suspend fun clearPatientPlan()
}
