package com.chronosmed.app.core.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.chronosmed.app.core.database.dao.DoctorDao
import com.chronosmed.app.core.database.entity.SyncStatus
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class PendingSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val doctorDao: DoctorDao
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return runCatching {
            val pendingPatients = doctorDao.getPatientsBySyncStatus(SyncStatus.PENDING_UPLOAD.name)
            val pendingMeasurements = doctorDao.getMeasurementsBySyncStatus(SyncStatus.PENDING_UPLOAD.name)
            if (pendingPatients.isEmpty() && pendingMeasurements.isEmpty()) {
                return Result.success()
            }
            // La sincronización remota contra la API HTTPS se conecta en la etapa de DoctorApiService.
            Result.success()
        }.getOrElse {
            Result.retry()
        }
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "chronosmed_pending_sync"

        fun enqueue(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = OneTimeWorkRequestBuilder<PendingSyncWorker>()
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                UNIQUE_WORK_NAME,
                ExistingWorkPolicy.KEEP,
                request
            )
        }
    }
}
