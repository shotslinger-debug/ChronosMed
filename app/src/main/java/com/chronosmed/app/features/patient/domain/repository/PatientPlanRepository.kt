package com.chronosmed.app.features.patient.domain.repository

import com.chronosmed.app.features.patient.domain.model.PatientPlan
import kotlinx.coroutines.flow.Flow

interface PatientPlanRepository {
    fun observePatientPlan(): Flow<PatientPlan?>
    suspend fun refreshPatientPlan(): Result<Unit>
}
