package com.chronosmed.app.features.patient.data.repository

import com.chronosmed.app.core.database.dao.PatientPlanDao
import com.chronosmed.app.core.database.entity.PatientPlanEntity
import com.chronosmed.app.features.patient.data.remote.api.PatientPlanApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class OfflineFirstPatientPlanRepositoryTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var fakeDao: FakePatientPlanDao
    private lateinit var repository: OfflineFirstPatientPlanRepositoryImpl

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
            .create(PatientPlanApiService::class.java)
        fakeDao = FakePatientPlanDao()
        repository = OfflineFirstPatientPlanRepositoryImpl(fakeDao, apiService, json)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun refreshPatientPlan_updatesRoomAndEmitsFlow_whenApiSucceeds() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    {
                      "id": "rec-1",
                      "patientName": "María López",
                      "condition": "Diabetes Tipo 2",
                      "targetRange": "70-130 mg/dL",
                      "medicationPlan": "Metformina 850 mg",
                      "medicationName": "Metformina",
                      "dosage": "850 mg",
                      "scheduleLabel": "Cada 12 horas",
                      "trackGlucose": true,
                      "trackBloodPressure": false,
                      "doctorName": "Dr. Ángel",
                      "doctorPhone": "+529611234567",
                      "doctorEmail": "angel@chronosmed.app"
                    }
                    """.trimIndent()
                )
        )

        val result = repository.refreshPatientPlan()

        assertTrue(result.isSuccess)
        val emitted = repository.observePatientPlan().first()
        assertNotNull(emitted)
        assertEquals("María López", emitted?.patientName)
        assertEquals("Metformina", emitted?.medicationName)
        assertEquals("/api/patients/my-record", mockWebServer.takeRequest().path)
    }

    @Test
    fun refreshPatientPlan_preservesCachedPlan_whenNetworkFails() = runTest {
        fakeDao.upsertPatientPlan(
            PatientPlanEntity(
                id = "rec-cached",
                patientName = "María López",
                condition = "Diabetes Tipo 2",
                targetRange = "70-130 mg/dL",
                medicationPlan = "Metformina 850 mg",
                medicationName = "Metformina",
                dosage = "850 mg",
                scheduleLabel = "Cada 12 horas",
                trackGlucose = true,
                trackBloodPressure = false,
                doctorName = "Dr. Ángel",
                doctorPhone = "+529611234567",
                doctorEmail = "angel@chronosmed.app",
                updatedAtEpochMs = 1_700_000_000_000L
            )
        )
        mockWebServer.shutdown()

        val result = repository.refreshPatientPlan()

        assertTrue(result.isFailure)
        val cached = repository.observePatientPlan().first()
        assertNotNull(cached)
        assertEquals("rec-cached", cached?.id)
        assertEquals("Metformina", cached?.medicationName)
    }

    private class FakePatientPlanDao : PatientPlanDao {
        private val flow = MutableStateFlow<PatientPlanEntity?>(null)

        override fun observePatientPlan(): Flow<PatientPlanEntity?> = flow

        override suspend fun getPatientPlan(): PatientPlanEntity? = flow.value

        override suspend fun upsertPatientPlan(plan: PatientPlanEntity) {
            flow.value = plan
        }

        override suspend fun clearPatientPlan() {
            flow.value = null
        }
    }
}
