package com.chronosmed.app.core.sync

import com.chronosmed.app.core.database.dao.TrackingDao
import com.chronosmed.app.core.database.entity.MedicationLogEntity
import com.chronosmed.app.core.database.entity.SyncStatus
import com.chronosmed.app.core.network.util.safeApiCall
import com.chronosmed.app.features.tracking.data.mapper.toUploadRequestDto
import com.chronosmed.app.features.tracking.data.remote.api.TrackingRemoteApiService
import java.io.File
import java.net.URI
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody

data class SyncBatchResult(
    val syncedCount: Int,
    val failedCount: Int
) {
    val hasFailures: Boolean get() = failedCount > 0
}

@Singleton
class PendingSyncProcessor @Inject constructor(
    private val trackingDao: TrackingDao,
    private val trackingApiService: TrackingRemoteApiService,
    private val json: Json
) {
    suspend fun syncAllPending(): SyncBatchResult {
        var syncedCount = 0
        var failedCount = 0

        val pendingMeasurements = trackingDao.getPendingMeasurements(SyncStatus.PENDING_UPLOAD.name)
        for (measurement in pendingMeasurements) {
            val result = safeApiCall(json) {
                trackingApiService.uploadMeasurement(measurement.toUploadRequestDto())
            }
            if (result.isSuccess) {
                trackingDao.updateMeasurementSyncStatus(measurement.id, SyncStatus.SYNCED.name)
                syncedCount++
            } else {
                failedCount++
            }
        }

        val pendingLogs = trackingDao.getPendingMedicationLogs(SyncStatus.PENDING_UPLOAD.name)
        for (log in pendingLogs) {
            val photoPart = buildPhotoPart(log)
            if (photoPart == null) {
                failedCount++
                continue
            }
            val textMediaType = "text/plain".toMediaType()
            val result = safeApiCall(json) {
                trackingApiService.uploadMedicationLog(
                    clientLogId = log.id.toRequestBody(textMediaType),
                    medicationName = log.medicationName.toRequestBody(textMediaType),
                    dosage = log.dosage.toRequestBody(textMediaType),
                    note = log.note.toRequestBody(textMediaType),
                    takenAtEpochMs = log.takenAtEpochMs.toString().toRequestBody(textMediaType),
                    photo = photoPart
                )
            }
            if (result.isSuccess) {
                trackingDao.updateMedicationLogSyncStatus(log.id, SyncStatus.SYNCED.name)
                syncedCount++
            } else {
                failedCount++
            }
        }

        return SyncBatchResult(syncedCount = syncedCount, failedCount = failedCount)
    }

    private fun buildPhotoPart(log: MedicationLogEntity): MultipartBody.Part? {
        val file = resolveFile(log.photoUri) ?: return null
        if (!file.exists() || !file.isFile) return null
        val requestBody = file.asRequestBody("image/jpeg".toMediaType())
        return MultipartBody.Part.createFormData("photo", file.name, requestBody)
    }

    private fun resolveFile(rawUri: String): File? = runCatching {
        if (rawUri.startsWith("file:")) {
            File(URI(rawUri))
        } else {
            File(rawUri)
        }
    }.getOrNull()
}
