package com.chronosmed.app.features.patient.domain.usecase

import com.chronosmed.app.features.patient.domain.model.PatientPlan
import com.chronosmed.app.features.patient.domain.repository.PatientPlanRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObservePatientPlanUseCase @Inject constructor(
    private val repository: PatientPlanRepository
) {
    operator fun invoke(): Flow<PatientPlan?> = repository.observePatientPlan()

    suspend fun refresh(): Result<Unit> = repository.refreshPatientPlan()
}
