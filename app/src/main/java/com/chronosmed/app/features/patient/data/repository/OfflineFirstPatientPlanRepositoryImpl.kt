package com.chronosmed.app.features.patient.data.repository

import com.chronosmed.app.core.database.dao.PatientPlanDao
import com.chronosmed.app.core.network.util.safeApiCall
import com.chronosmed.app.features.patient.data.mapper.toDomain
import com.chronosmed.app.features.patient.data.mapper.toEntity
import com.chronosmed.app.features.patient.data.remote.api.PatientPlanApiService
import com.chronosmed.app.features.patient.domain.model.PatientPlan
import com.chronosmed.app.features.patient.domain.repository.PatientPlanRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

@Singleton
class OfflineFirstPatientPlanRepositoryImpl @Inject constructor(
    private val patientPlanDao: PatientPlanDao,
    private val apiService: PatientPlanApiService,
    private val json: Json
) : PatientPlanRepository {

    override fun observePatientPlan(): Flow<PatientPlan?> =
        patientPlanDao.observePatientPlan().map { entity -> entity?.toDomain() }

    override suspend fun refreshPatientPlan(): Result<Unit> =
        safeApiCall(json) { apiService.getMyRecord() }
            .map { dto ->
                patientPlanDao.upsertPatientPlan(dto.toEntity())
            }
}
