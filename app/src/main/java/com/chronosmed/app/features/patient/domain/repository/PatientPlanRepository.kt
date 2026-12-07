package com.chronosmed.app.features.patient.domain.repository

import com.chronosmed.app.features.patient.domain.model.PatientPlan
import com.chronosmed.app.features.patient.domain.model.ShareRequest
import kotlinx.coroutines.flow.Flow

interface PatientPlanRepository {
    fun observePatientPlan(): Flow<PatientPlan?>
    suspend fun refreshPatientPlan(): Result<Unit>
    suspend fun getPendingShareRequests(): Result<List<ShareRequest>> = Result.success(emptyList())
    suspend fun respondToShareRequest(shareId: String, accept: Boolean): Result<Unit> = Result.success(Unit)
}
