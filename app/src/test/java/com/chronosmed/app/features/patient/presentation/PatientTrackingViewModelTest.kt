package com.chronosmed.app.features.patient.presentation

import com.chronosmed.app.core.database.entity.SyncStatus
import com.chronosmed.app.core.hardware.camera.domain.repository.CameraRepository
import com.chronosmed.app.core.hardware.camera.domain.usecase.CaptureMedicationPhotoUseCase
import com.chronosmed.app.core.hardware.haptics.domain.repository.HapticRepository
import com.chronosmed.app.core.hardware.haptics.domain.usecase.TriggerHapticPulseUseCase
import com.chronosmed.app.core.hardware.lightsensor.domain.repository.LightSensorRepository
import com.chronosmed.app.core.hardware.lightsensor.domain.usecase.ObserveAmbientLightUseCase
import com.chronosmed.app.features.patient.domain.model.PatientPlan
import com.chronosmed.app.features.patient.domain.repository.PatientPlanRepository
import com.chronosmed.app.features.patient.domain.usecase.ObservePatientPlanUseCase
import com.chronosmed.app.features.tracking.domain.model.MeasurementReading
import com.chronosmed.app.features.tracking.domain.model.MeasurementType
import com.chronosmed.app.features.tracking.domain.model.MedicationLog
import com.chronosmed.app.features.tracking.domain.model.TrackingMeasurement
import com.chronosmed.app.features.tracking.domain.repository.TrackingRepository
import com.chronosmed.app.features.tracking.domain.usecase.LogMedicationWithPhotoUseCase
import com.chronosmed.app.features.tracking.domain.usecase.ObserveMedicationLogsUseCase
import com.chronosmed.app.features.tracking.domain.usecase.ObserveTrackingMeasurementsUseCase
import com.chronosmed.app.features.tracking.domain.usecase.SaveMeasurementUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PatientTrackingViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var planRepository: FakePatientPlanRepository
    private lateinit var trackingRepository: FakeTrackingRepository
    private lateinit var cameraRepository: FakeCameraRepository
    private lateinit var lightSensorRepository: FakeLightSensorRepository
    private lateinit var hapticRepository: FakeHapticRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        planRepository = FakePatientPlanRepository()
        trackingRepository = FakeTrackingRepository()
        cameraRepository = FakeCameraRepository()
        lightSensorRepository = FakeLightSensorRepository()
        hapticRepository = FakeHapticRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): PatientTrackingViewModel = PatientTrackingViewModel(
        observePatientPlanUseCase = ObservePatientPlanUseCase(planRepository),
        observeTrackingMeasurementsUseCase = ObserveTrackingMeasurementsUseCase(trackingRepository),
        observeMedicationLogsUseCase = ObserveMedicationLogsUseCase(trackingRepository),
        saveMeasurementUseCase = SaveMeasurementUseCase(trackingRepository) { 1_765_000_000_000L },
        logMedicationWithPhotoUseCase = LogMedicationWithPhotoUseCase(trackingRepository) {
            1_765_000_000_000L
        },
        captureMedicationPhotoUseCase = CaptureMedicationPhotoUseCase(cameraRepository),
        observeAmbientLightUseCase = ObserveAmbientLightUseCase(lightSensorRepository),
        triggerHapticPulseUseCase = TriggerHapticPulseUseCase(hapticRepository)
    )

    @Test
    fun init_loadsPlanSuccessfully() = runTest {
        planRepository.nextRefreshResult = Result.success(Unit)
        planRepository.planFlow.value = samplePlan()

        val viewModel = createViewModel()
        val state = viewModel.uiState.value

        assertFalse(state.isLoadingPlan)
        assertNotNull(state.plan)
        assertEquals("María López", state.plan?.patientName)
        assertNull(state.planError)
    }

    @Test
    fun init_handlesEmptyPlanWithoutError() = runTest {
        planRepository.nextRefreshResult = Result.success(Unit)
        planRepository.planFlow.value = null

        val viewModel = createViewModel()
        val state = viewModel.uiState.value

        assertFalse(state.isLoadingPlan)
        assertNull(state.plan)
        assertNull(state.planError)
    }

    @Test
    fun refreshPlan_showsErrorAndRecoversOnRetry() = runTest {
        planRepository.nextRefreshResult = Result.failure(IllegalStateException("Sin red"))

        val viewModel = createViewModel()
        assertEquals("Sin red", viewModel.uiState.value.planError)

        planRepository.nextRefreshResult = Result.success(Unit)
        planRepository.planFlow.value = samplePlan()
        viewModel.refreshPlan()

        assertNull(viewModel.uiState.value.planError)
        assertEquals("María López", viewModel.uiState.value.plan?.patientName)
    }

    @Test
    fun saveMeasurement_validatesAndSavesOfflineWithHapticFeedback() = runTest {
        planRepository.planFlow.value = samplePlan()
        val viewModel = createViewModel()

        viewModel.updateGlucoseInput("abc")
        viewModel.saveMeasurement()
        assertNotNull(viewModel.uiState.value.formError)
        assertEquals(0, hapticRepository.pulseCount)

        viewModel.updateGlucoseInput("110")
        viewModel.updateMeasurementNote("Ayunas")
        viewModel.saveMeasurement()

        val state = viewModel.uiState.value
        assertNull(state.formError)
        assertEquals("Medición guardada en cola offline.", state.confirmationMessage)
        assertEquals(1, hapticRepository.pulseCount)
        assertEquals(1, state.measurements.size)
        assertEquals(MeasurementReading.Glucose(110.0), state.measurements.first().reading)
        assertEquals(SyncStatus.PENDING_UPLOAD, state.measurements.first().syncStatus)

        viewModel.selectMeasurementType(MeasurementType.BLOOD_PRESSURE)
        viewModel.updateSystolicInput("80")
        viewModel.updateDiastolicInput("90")
        viewModel.saveMeasurement()
        assertNotNull(viewModel.uiState.value.formError)
    }

    @Test
    fun saveMedicationLog_capturesPhotoSavesOfflineAndTriggersHaptics() = runTest {
        planRepository.planFlow.value = samplePlan()
        cameraRepository.nextCaptureResult = Result.success("file:///med_1.jpg")
        val viewModel = createViewModel()

        viewModel.openCamera()
        assertTrue(viewModel.uiState.value.isCameraOpen)

        viewModel.captureMedicationPhoto()
        assertFalse(viewModel.uiState.value.isCameraOpen)
        assertEquals("file:///med_1.jpg", viewModel.uiState.value.capturedPhotoUri)

        viewModel.updateMedicationNote("Con desayuno")
        viewModel.saveMedicationLog()

        val state = viewModel.uiState.value
        assertEquals("Toma guardada en cola offline.", state.confirmationMessage)
        assertNull(state.capturedPhotoUri)
        assertEquals(1, hapticRepository.pulseCount)
        assertEquals(1, state.medicationLogs.size)
        assertEquals("Metformina 850 mg", state.medicationLogs.first().medicationName)
        assertEquals(1, state.medicationSchedules.size)
        assertEquals(1_765_000_000_000L, state.medicationSchedules.first().firstTakenEpochMs)
        assertEquals(
            1_765_000_000_000L + 12 * 3_600_000L,
            state.medicationSchedules.first().nextDueEpochMs
        )
    }

    @Test
    fun ambientLight_flagsLowLightWhenBelowThreshold() = runTest {
        val viewModel = createViewModel()
        lightSensorRepository.luxFlow.value = 5f
        assertTrue(viewModel.uiState.value.isLowLight)

        lightSensorRepository.luxFlow.value = 80f
        assertFalse(viewModel.uiState.value.isLowLight)
    }

    private fun samplePlan() = PatientPlan(
        id = "plan-1",
        patientName = "María López",
        condition = "Diabetes Tipo 2",
        targetRange = "70-130 mg/dL",
        medicationPlan = "Metformina 850 mg",
        medicationName = "Metformina",
        dosage = "850 mg",
        scheduleLabel = "Cada 12 horas",
        trackGlucose = true,
        trackBloodPressure = true,
        doctorName = "Dr. Ángel",
        doctorPhone = "+529611234567",
        doctorEmail = "angel@chronosmed.app",
        updatedAtEpochMs = 1_765_000_000_000L
    )

    private class FakePatientPlanRepository : PatientPlanRepository {
        val planFlow = MutableStateFlow<PatientPlan?>(null)
        var nextRefreshResult: Result<Unit> = Result.success(Unit)

        override fun observePatientPlan(): Flow<PatientPlan?> = planFlow

        override suspend fun refreshPatientPlan(): Result<Unit> = nextRefreshResult
    }

    private class FakeTrackingRepository : TrackingRepository {
        private val measurements = MutableStateFlow<List<TrackingMeasurement>>(emptyList())
        private val logs = MutableStateFlow<List<MedicationLog>>(emptyList())

        override fun observeMeasurements(): Flow<List<TrackingMeasurement>> = measurements

        override suspend fun saveMeasurement(measurement: TrackingMeasurement) {
            measurements.value = listOf(measurement) + measurements.value
        }

        override fun observeMedicationLogs(): Flow<List<MedicationLog>> = logs

        override suspend fun saveMedicationLog(log: MedicationLog) {
            logs.value = listOf(log) + logs.value
        }
    }

    private class FakeCameraRepository : CameraRepository {
        var nextCaptureResult: Result<String> = Result.success("file:///photo.jpg")

        override suspend fun captureMedicationPhoto(): Result<String> = nextCaptureResult

        override fun releaseCamera() = Unit
    }

    private class FakeLightSensorRepository : LightSensorRepository {
        val luxFlow = MutableStateFlow(100f)
        override fun observeLux(): Flow<Float> = luxFlow
    }

    private class FakeHapticRepository : HapticRepository {
        var pulseCount = 0
        override suspend fun pulseConfirmation(durationMs: Long) {
            pulseCount++
        }
    }
}
