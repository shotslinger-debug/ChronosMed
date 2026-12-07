package com.chronosmed.app.features.doctor.data.repository

import android.content.Context
import com.chronosmed.app.core.database.dao.DoctorDao
import com.chronosmed.app.core.database.entity.RecipeHistoryEntity
import com.chronosmed.app.core.database.entity.SyncStatus
import com.chronosmed.app.core.network.util.safeApiCall
import com.chronosmed.app.core.sync.PendingSyncWorker
import com.chronosmed.app.features.doctor.data.mapper.toDomain
import com.chronosmed.app.features.doctor.data.mapper.toEntity
import com.chronosmed.app.features.doctor.data.mapper.toRequestDto
import com.chronosmed.app.features.doctor.data.remote.api.DoctorApiService
import com.chronosmed.app.features.doctor.data.remote.dto.ShareRecordRequestDto
import com.chronosmed.app.features.doctor.domain.model.DoctorMedicationLog
import com.chronosmed.app.features.doctor.domain.model.DoctorRecipeEntry
import com.chronosmed.app.features.doctor.domain.model.MeasurementEntry
import com.chronosmed.app.features.doctor.domain.model.PatientRecord
import com.chronosmed.app.features.doctor.domain.repository.DoctorRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.serialization.json.Json

@Singleton
class RoomDoctorRepositoryImpl @Inject constructor(
    private val doctorDao: DoctorDao,
    private val doctorApiService: DoctorApiService,
    private val json: Json,
    @param:ApplicationContext private val appContext: Context
) : DoctorRepository {

    private val cachedMedicationLogs = mutableMapOf<String, List<DoctorMedicationLog>>()

    override fun observePatients(): Flow<List<PatientRecord>> =
        doctorDao.observePatients()
            .onStart {
                refreshPatientsFromRemote()
            }
            .map { entities -> entities.map { it.toDomain() } }

    override suspend fun savePatientRecord(record: PatientRecord) {
        val pendingEntity = record.toEntity(syncStatus = SyncStatus.PENDING_UPLOAD)
        doctorDao.upsertPatient(pendingEntity)

        val photoData = record.recipePhotoData?.takeIf { it.isNotBlank() }
        if (photoData != null) {
            val existingLatest = doctorDao.getRecipeHistoryForPatient(record.id).firstOrNull()?.photoData
            if (existingLatest != photoData) {
                doctorDao.upsertRecipeHistory(
                    RecipeHistoryEntity(
                        id = "rx_${record.id}_${System.currentTimeMillis()}",
                        patientId = record.id,
                        photoData = photoData,
                        medicationSummary = record.medicationPlan,
                        createdAtEpochMs = System.currentTimeMillis()
                    )
                )
            }
        }

        val request = pendingEntity.toRequestDto()
        val remoteSaved = safeApiCall(json) {
            doctorApiService.updatePatientRecord(record.id, request)
        }.isSuccess || safeApiCall(json) {
            doctorApiService.createPatientRecord(request)
        }.isSuccess

        if (remoteSaved) {
            doctorDao.updatePatientSyncStatus(record.id, SyncStatus.SYNCED.name)
        } else {
            PendingSyncWorker.enqueue(appContext)
        }
    }

    override suspend fun getPatientEvolution(
        patientId: String
    ): Pair<List<MeasurementEntry>, List<MeasurementEntry>> {
        refreshEvolutionFromRemote(patientId)
        val current = doctorDao.getMeasurementsForPatient(patientId, isCurrentPeriod = true)
            .map { it.toDomain() }
        val previous = doctorDao.getMeasurementsForPatient(patientId, isCurrentPeriod = false)
            .map { it.toDomain() }
        return current to previous
    }

    override suspend fun getPatientMedicationLogs(patientId: String): List<DoctorMedicationLog> =
        cachedMedicationLogs[patientId].orEmpty()

    override suspend fun getPatientRecipeHistory(patientId: String): List<DoctorRecipeEntry> {
        return doctorDao.getRecipeHistoryForPatient(patientId)
            .sortedByDescending { it.createdAtEpochMs }
            .distinctBy { it.photoData }
            .map { entity ->
                DoctorRecipeEntry(
                    id = entity.id,
                    photoData = entity.photoData,
                    medicationSummary = entity.medicationSummary,
                    createdAtEpochMs = entity.createdAtEpochMs
                )
            }
    }

    override suspend fun sharePatientRecord(
        patientId: String,
        targetDoctorEmail: String
    ): Result<String> =
        safeApiCall(json) {
            doctorApiService.sharePatientRecord(
                patientId = patientId,
                request = ShareRecordRequestDto(targetDoctorEmail = targetDoctorEmail)
            )
        }.map { response ->
            response.message.ifBlank {
                "Solicitud enviada. El médico solo verá el expediente cuando el paciente la acepte."
            }
        }

    private suspend fun refreshPatientsFromRemote() {
        safeApiCall(json) { doctorApiService.getPatientRecords() }
            .onSuccess { remoteList ->
                doctorDao.deletePatientsBySyncStatus(SyncStatus.SYNCED.name)
                if (remoteList.isNotEmpty()) {
                    doctorDao.upsertPatients(remoteList.map { it.toEntity() })
                }
            }
    }

    private suspend fun refreshEvolutionFromRemote(patientId: String) {
        safeApiCall(json) { doctorApiService.getPatientEvolution(patientId) }
            .onSuccess { response ->
                cachedMedicationLogs[patientId] = response.medicationLogs.map { it.toDomain() }
                if (response.recipes.isNotEmpty()) {
                    doctorDao.upsertRecipeHistoryList(
                        response.recipes.map { dto ->
                            RecipeHistoryEntity(
                                id = dto.id,
                                patientId = patientId,
                                photoData = dto.photoData,
                                medicationSummary = dto.medicationSummary,
                                createdAtEpochMs = dto.createdAtEpochMs
                            )
                        }
                    )
                }
                val baseTime = System.currentTimeMillis()
                val mappedCurrent = response.current.mapIndexed { idx, dto ->
                    dto.toEntity(
                        patientId = patientId,
                        isCurrentPeriod = true,
                        createdAtEpochMs = baseTime + idx
                    )
                }
                val mappedPrevious = response.previous.mapIndexed { idx, dto ->
                    dto.toEntity(
                        patientId = patientId,
                        isCurrentPeriod = false,
                        createdAtEpochMs = baseTime - 10_000L + idx
                    )
                }
                val combined = mappedCurrent + mappedPrevious
                if (combined.isNotEmpty()) {
                    doctorDao.upsertMeasurements(combined)
                }
            }
    }
}
