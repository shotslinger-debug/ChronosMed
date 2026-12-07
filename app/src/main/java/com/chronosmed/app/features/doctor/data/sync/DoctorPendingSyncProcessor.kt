package com.chronosmed.app.features.doctor.data.sync

import com.chronosmed.app.core.database.dao.DoctorDao
import com.chronosmed.app.core.database.entity.SyncStatus
import com.chronosmed.app.core.network.util.safeApiCall
import com.chronosmed.app.core.sync.SyncBatchResult
import com.chronosmed.app.features.doctor.data.mapper.toRequestDto
import com.chronosmed.app.features.doctor.data.remote.api.DoctorApiService
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json

@Singleton
class DoctorPendingSyncProcessor @Inject constructor(
    private val doctorDao: DoctorDao,
    private val doctorApiService: DoctorApiService,
    private val json: Json
) {
    suspend fun syncPendingPatientRecords(): SyncBatchResult {
        var syncedCount = 0
        var failedCount = 0

        val pendingPatients = doctorDao.getPatientsBySyncStatus(SyncStatus.PENDING_UPLOAD.name)
        for (patient in pendingPatients) {
            val request = patient.toRequestDto()
            val updateResult = safeApiCall(json) {
                doctorApiService.updatePatientRecord(patient.id, request)
            }
            val finalResult = if (updateResult.isSuccess) {
                updateResult
            } else {
                safeApiCall(json) { doctorApiService.createPatientRecord(request) }
            }

            if (finalResult.isSuccess) {
                doctorDao.updatePatientSyncStatus(patient.id, SyncStatus.SYNCED.name)
                syncedCount++
            } else {
                failedCount++
            }
        }

        return SyncBatchResult(syncedCount = syncedCount, failedCount = failedCount)
    }
}
