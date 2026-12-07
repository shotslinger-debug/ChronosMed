package com.chronosmed.app.core.sync

import com.chronosmed.app.core.database.dao.TrackingDao
import com.chronosmed.app.core.database.entity.MedicationLogEntity
import com.chronosmed.app.core.database.entity.SyncStatus
import com.chronosmed.app.core.database.entity.TrackingMeasurementEntity
import com.chronosmed.app.features.tracking.data.remote.api.TrackingRemoteApiService
import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class PendingSyncProcessorTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var fakeDao: FakeTrackingDao
    private lateinit var processor: PendingSyncProcessor
    private lateinit var tempPhoto: File

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        explicitNulls = false
    }

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
        val apiService = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(TrackingRemoteApiService::class.java)
        fakeDao = FakeTrackingDao()
        processor = PendingSyncProcessor(fakeDao, apiService, json)
        tempPhoto = File.createTempFile("chronos_med_test_", ".jpg").apply {
            writeBytes(byteArrayOf(0x01, 0x02, 0x03))
        }
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
        tempPhoto.delete()
    }

    @Test
    fun syncAllPending_marksSyncedOnlySuccessfulRecordsAndSkipsOnNextRun() = runTest {
        fakeDao.upsertMeasurement(
            TrackingMeasurementEntity(
                id = "m-1",
                measurementType = "GLUCOSE",
                glucoseMgDl = 105.0,
                systolicMmHg = null,
                diastolicMmHg = null,
                note = "Ayunas",
                recordedAtEpochMs = 1_765_000_000_000L,
                syncStatus = SyncStatus.PENDING_UPLOAD.name
            )
        )
        fakeDao.upsertMedicationLog(
            MedicationLogEntity(
                id = "log-1",
                medicationName = "Metformina",
                dosage = "850 mg",
                photoUri = tempPhoto.toURI().toString(),
                note = "Con agua",
                takenAtEpochMs = 1_765_000_050_000L,
                syncStatus = SyncStatus.PENDING_UPLOAD.name
            )
        )

        mockWebServer.enqueue(MockResponse().setResponseCode(201))
        mockWebServer.enqueue(MockResponse().setResponseCode(500))

        val firstRun = processor.syncAllPending()
        assertEquals(1, firstRun.syncedCount)
        assertEquals(1, firstRun.failedCount)
        assertTrue(firstRun.hasFailures)
        assertEquals(SyncStatus.SYNCED.name, fakeDao.measurementsById["m-1"]?.syncStatus)
        assertEquals(SyncStatus.PENDING_UPLOAD.name, fakeDao.logsById["log-1"]?.syncStatus)

        mockWebServer.enqueue(MockResponse().setResponseCode(201))
        val secondRun = processor.syncAllPending()
        assertEquals(1, secondRun.syncedCount)
        assertEquals(0, secondRun.failedCount)
        assertFalse(secondRun.hasFailures)
        assertEquals(SyncStatus.SYNCED.name, fakeDao.logsById["log-1"]?.syncStatus)

        // Third run: nothing pending left, zero new HTTP requests
        val thirdRun = processor.syncAllPending()
        assertEquals(0, thirdRun.syncedCount)
        assertEquals(0, thirdRun.failedCount)
        assertEquals(3, mockWebServer.requestCount)
    }

    private class FakeTrackingDao : TrackingDao {
        val measurementsById = linkedMapOf<String, TrackingMeasurementEntity>()
        val logsById = linkedMapOf<String, MedicationLogEntity>()

        override fun observeMeasurements(): Flow<List<TrackingMeasurementEntity>> =
            MutableStateFlow(measurementsById.values.toList())

        override suspend fun getPendingMeasurements(status: String): List<TrackingMeasurementEntity> =
            measurementsById.values.filter { it.syncStatus == status }

        override suspend fun upsertMeasurement(entity: TrackingMeasurementEntity) {
            measurementsById[entity.id] = entity
        }

        override suspend fun updateMeasurementSyncStatus(id: String, status: String) {
            measurementsById[id]?.let { measurementsById[id] = it.copy(syncStatus = status) }
        }

        override fun observeMedicationLogs(): Flow<List<MedicationLogEntity>> =
            MutableStateFlow(logsById.values.toList())

        override suspend fun getPendingMedicationLogs(status: String): List<MedicationLogEntity> =
            logsById.values.filter { it.syncStatus == status }

        override suspend fun upsertMedicationLog(entity: MedicationLogEntity) {
            logsById[entity.id] = entity
        }

        override suspend fun updateMedicationLogSyncStatus(id: String, status: String) {
            logsById[id]?.let { logsById[id] = it.copy(syncStatus = status) }
        }

        override suspend fun clearMeasurements() {
            measurementsById.clear()
        }

        override suspend fun clearMedicationLogs() {
            logsById.clear()
        }
    }
}
