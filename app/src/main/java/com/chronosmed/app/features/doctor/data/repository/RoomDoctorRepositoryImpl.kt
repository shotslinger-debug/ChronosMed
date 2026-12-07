package com.chronosmed.app.features.doctor.data.repository

import android.content.Context
import com.chronosmed.app.core.database.dao.DoctorDao
import com.chronosmed.app.core.database.entity.MeasurementEntity
import com.chronosmed.app.core.database.entity.PatientRecordEntity
import com.chronosmed.app.core.database.entity.RecipeHistoryEntity
import com.chronosmed.app.core.database.entity.SyncStatus
import com.chronosmed.app.core.network.util.safeApiCall
import com.chronosmed.app.core.sync.PendingSyncWorker
import com.chronosmed.app.features.doctor.data.mapper.toDomain
import com.chronosmed.app.features.doctor.data.mapper.toEntity
import com.chronosmed.app.features.doctor.data.mapper.toRequestDto
import com.chronosmed.app.features.doctor.data.remote.api.DoctorApiService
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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

@Singleton
class RoomDoctorRepositoryImpl @Inject constructor(
    private val doctorDao: DoctorDao,
    private val doctorApiService: DoctorApiService,
    private val json: Json,
    @param:ApplicationContext private val appContext: Context
) : DoctorRepository {

    private val seedMutex = Mutex()
    private var seeded = false
    private val cachedMedicationLogs = mutableMapOf<String, List<DoctorMedicationLog>>()

    override fun observePatients(): Flow<List<PatientRecord>> =
        doctorDao.observePatients()
            .onStart {
                ensureSeeded()
                refreshPatientsFromRemote()
            }
            .map { entities -> entities.map { it.toDomain() } }

    override suspend fun savePatientRecord(record: PatientRecord) {
        ensureSeeded()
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
        ensureSeeded()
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
        ensureSeeded()
        return doctorDao.getRecipeHistoryForPatient(patientId).map { entity ->
            DoctorRecipeEntry(
                id = entity.id,
                photoData = entity.photoData,
                medicationSummary = entity.medicationSummary,
                createdAtEpochMs = entity.createdAtEpochMs
            )
        }
    }

    private suspend fun refreshPatientsFromRemote() {
        safeApiCall(json) { doctorApiService.getPatientRecords() }
            .onSuccess { remoteList ->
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

    private suspend fun ensureSeeded() {
        if (seeded) return
        seedMutex.withLock {
            if (seeded) return
            if (doctorDao.countPatients() == 0) {
                doctorDao.upsertPatients(initialPatients())
                doctorDao.upsertMeasurements(initialMeasurements())
            }
            seeded = true
        }
    }

    private fun initialPatients(): List<PatientRecordEntity> = listOf(
        PatientRecordEntity(
            id = "p1",
            patientName = "Carlos Mendoza Ruiz",
            patientEmail = "carlos.mendoza@correo.mx",
            condition = "Diabetes Tipo 2 + Hipertensión",
            targetRange = "70–130 mg/dL",
            medicationPlan = "Metformina 850 mg (08:00 y 20:00) · Losartán 50 mg (09:00)",
            trackGlucose = true,
            trackBloodPressure = true,
            latestValueLabel = "Última glucosa: 138 mg/dL",
            syncStatus = SyncStatus.SYNCED.name
        ),
        PatientRecordEntity(
            id = "p2",
            patientName = "María Elena Torres",
            patientEmail = "maria.torres@correo.mx",
            condition = "Hipotensión Ortostática",
            targetRange = "100–120 / 65–80 mmHg",
            medicationPlan = "Hidratación + Control matutino de presión arterial",
            trackGlucose = false,
            trackBloodPressure = true,
            latestValueLabel = "Última presión: 108/70 mmHg",
            syncStatus = SyncStatus.SYNCED.name
        )
    )

    private fun initialMeasurements(): List<MeasurementEntity> = listOf(
        MeasurementEntity("c1", "p1", 122.0, "mg/dL", "26 Nov · 08:05", "Ayunas", true, SyncStatus.SYNCED.name, 1001L),
        MeasurementEntity("c2", "p1", 126.0, "mg/dL", "27 Nov · 08:12", "Ayunas", true, SyncStatus.SYNCED.name, 1002L),
        MeasurementEntity("c3", "p1", 124.0, "mg/dL", "28 Nov · 08:00", "Ayunas", true, SyncStatus.SYNCED.name, 1003L),
        MeasurementEntity("c4", "p1", 134.0, "mg/dL", "29 Nov · 08:15", "Ayunas", true, SyncStatus.SYNCED.name, 1004L),
        MeasurementEntity("c5", "p1", 130.0, "mg/dL", "30 Nov · 08:08", "Ayunas", true, SyncStatus.SYNCED.name, 1005L),
        MeasurementEntity("c6", "p1", 142.0, "mg/dL", "01 Dic · 08:20", "Cena tarde", true, SyncStatus.SYNCED.name, 1006L),
        MeasurementEntity("c7", "p1", 146.0, "mg/dL", "02 Dic · 08:04", "Ayunas", true, SyncStatus.SYNCED.name, 1007L),
        MeasurementEntity("pr1", "p1", 121.0, "mg/dL", "19 Nov", "Ayunas", false, SyncStatus.SYNCED.name, 901L),
        MeasurementEntity("pr2", "p1", 124.0, "mg/dL", "21 Nov", "Ayunas", false, SyncStatus.SYNCED.name, 902L),
        MeasurementEntity("pr3", "p1", 123.0, "mg/dL", "23 Nov", "Ayunas", false, SyncStatus.SYNCED.name, 903L),
        MeasurementEntity("pr4", "p1", 126.0, "mg/dL", "25 Nov", "Ayunas", false, SyncStatus.SYNCED.name, 904L),
        MeasurementEntity("m1", "p2", 102.0, "mmHg", "26 Nov · 08:00", "Sin mareos", true, SyncStatus.SYNCED.name, 2001L),
        MeasurementEntity("m2", "p2", 104.0, "mmHg", "27 Nov · 08:10", "En reposo", true, SyncStatus.SYNCED.name, 2002L),
        MeasurementEntity("m3", "p2", 106.0, "mmHg", "28 Nov · 08:05", "Estable", true, SyncStatus.SYNCED.name, 2003L),
        MeasurementEntity("m4", "p2", 105.0, "mmHg", "29 Nov · 08:15", "Estable", true, SyncStatus.SYNCED.name, 2004L),
        MeasurementEntity("m5", "p2", 108.0, "mmHg", "30 Nov · 08:00", "Buena respuesta", true, SyncStatus.SYNCED.name, 2005L),
        MeasurementEntity("m6", "p2", 110.0, "mmHg", "01 Dic · 08:05", "Sin síntomas", true, SyncStatus.SYNCED.name, 2006L),
        MeasurementEntity("m7", "p2", 108.0, "mmHg", "02 Dic · 08:02", "Control matutino", true, SyncStatus.SYNCED.name, 2007L),
        MeasurementEntity("pm1", "p2", 94.0, "mmHg", "19 Nov", "Mareo leve", false, SyncStatus.SYNCED.name, 1901L),
        MeasurementEntity("pm2", "p2", 96.0, "mmHg", "21 Nov", "Reposo", false, SyncStatus.SYNCED.name, 1902L),
        MeasurementEntity("pm3", "p2", 95.0, "mmHg", "23 Nov", "Estable", false, SyncStatus.SYNCED.name, 1903L)
    )
}
