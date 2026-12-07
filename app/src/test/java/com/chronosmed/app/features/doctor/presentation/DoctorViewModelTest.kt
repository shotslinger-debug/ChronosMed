package com.chronosmed.app.features.doctor.presentation

import com.chronosmed.app.core.hardware.camera.domain.repository.CameraRepository
import com.chronosmed.app.core.hardware.camera.domain.usecase.CaptureMedicationPhotoUseCase
import com.chronosmed.app.core.hardware.haptics.domain.repository.HapticRepository
import com.chronosmed.app.core.hardware.haptics.domain.usecase.TriggerHapticPulseUseCase
import com.chronosmed.app.core.hardware.lightsensor.domain.repository.LightSensorRepository
import com.chronosmed.app.core.hardware.lightsensor.domain.usecase.ObserveAmbientLightUseCase
import com.chronosmed.app.core.settings.domain.model.ThemeMode
import com.chronosmed.app.core.settings.domain.repository.ThemeRepository
import com.chronosmed.app.core.settings.domain.usecase.ObserveThemePreferenceUseCase
import com.chronosmed.app.core.settings.domain.usecase.UpdateThemePreferenceUseCase
import com.chronosmed.app.features.doctor.domain.model.MeasurementEntry
import com.chronosmed.app.features.doctor.domain.model.PatientRecord
import com.chronosmed.app.features.doctor.domain.model.TrendDirection
import com.chronosmed.app.features.doctor.domain.repository.DoctorRepository
import com.chronosmed.app.features.doctor.domain.usecase.CalculateClinicalTrendUseCase
import com.chronosmed.app.features.doctor.domain.usecase.GetPatientEvolutionUseCase
import com.chronosmed.app.features.doctor.domain.usecase.GetPatientMedicationLogsUseCase
import com.chronosmed.app.features.doctor.domain.usecase.GetPatientRecipeHistoryUseCase
import com.chronosmed.app.features.doctor.domain.usecase.ObserveDoctorPatientsUseCase
import com.chronosmed.app.features.doctor.domain.usecase.SaveMedicalRecordUseCase
import com.chronosmed.app.features.doctor.domain.usecase.ShareMedicalRecordUseCase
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DoctorViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var doctorRepository: FakeDoctorRepository
    private lateinit var themeRepository: FakeThemeRepository
    private lateinit var lightSensorRepository: FakeLightSensorRepository
    private lateinit var hapticRepository: FakeHapticRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        doctorRepository = FakeDoctorRepository()
        themeRepository = FakeThemeRepository()
        lightSensorRepository = FakeLightSensorRepository()
        hapticRepository = FakeHapticRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): DoctorViewModel = DoctorViewModel(
        observePatients = ObserveDoctorPatientsUseCase(doctorRepository),
        saveMedicalRecord = SaveMedicalRecordUseCase(doctorRepository),
        getPatientEvolution = GetPatientEvolutionUseCase(doctorRepository),
        getPatientMedicationLogs = GetPatientMedicationLogsUseCase(doctorRepository),
        getPatientRecipeHistory = GetPatientRecipeHistoryUseCase(doctorRepository),
        calculateTrend = CalculateClinicalTrendUseCase(),
        observeThemePreference = ObserveThemePreferenceUseCase(themeRepository),
        updateThemePreference = UpdateThemePreferenceUseCase(themeRepository),
        observeAmbientLight = ObserveAmbientLightUseCase(lightSensorRepository),
        triggerHapticPulse = TriggerHapticPulseUseCase(hapticRepository),
        captureRecipePhoto = CaptureMedicationPhotoUseCase(FakeCameraRepository()),
        shareMedicalRecord = ShareMedicalRecordUseCase(doctorRepository)
    )

    @Test
    fun openEvolution_loadsCurrentAndPreviousMeasurementsAndCalculatesImprovedTrend() = runTest {
        val patient = samplePatient("p-1")
        doctorRepository.patientsFlow.value = listOf(patient)
        doctorRepository.evolutionByPatient["p-1"] = listOf(
            measurement("m-1", 105.0),
            measurement("m-2", 115.0)
        ) to listOf(
            measurement("m-0", 150.0)
        )

        val viewModel = createViewModel()
        viewModel.openEvolution(patient)

        val state = viewModel.uiState.value
        assertEquals(DoctorTab.EVOLUTION, state.activeTab)
        assertEquals(2, state.currentMeasurements.size)
        assertNotNull(state.trend)
        assertEquals(110.0, state.trend?.currentMean ?: 0.0, 0.01)
        assertEquals(150.0, state.trend?.previousMean ?: 0.0, 0.01)
        assertEquals(TrendDirection.IMPROVED, state.trend?.direction)
    }

    @Test
    fun openEvolution_returnsNoDataTrendWhenMeasurementsAreEmpty() = runTest {
        val patient = samplePatient("p-empty")
        doctorRepository.patientsFlow.value = listOf(patient)
        doctorRepository.evolutionByPatient["p-empty"] = emptyList<MeasurementEntry>() to emptyList()

        val viewModel = createViewModel()
        viewModel.openEvolution(patient)

        val state = viewModel.uiState.value
        assertTrue(state.currentMeasurements.isEmpty())
        assertEquals(TrendDirection.NO_DATA, state.trend?.direction)
    }

    @Test
    fun saveRecord_validatesAndTriggersHapticsOnSuccess() = runTest {
        val viewModel = createViewModel()

        val invalid = samplePatient("p-bad").copy(patientName = "")
        viewModel.saveRecord(invalid)
        assertNotNull(viewModel.uiState.value.formError)
        assertEquals(0, hapticRepository.pulseCount)

        val valid = samplePatient("p-ok")
        viewModel.saveRecord(valid)
        assertNull(viewModel.uiState.value.formError)
        assertEquals(1, hapticRepository.pulseCount)
        assertEquals(1, doctorRepository.patientsFlow.value.size)
    }

    private fun samplePatient(id: String) = PatientRecord(
        id = id,
        patientName = "Juan Pérez",
        patientEmail = "juan@chronosmed.app",
        condition = "Diabetes Tipo 2",
        targetRange = "70-130 mg/dL",
        medicationPlan = "Metformina 850 mg",
        trackGlucose = true,
        trackBloodPressure = false,
        latestValueLabel = "110 mg/dL"
    )

    private fun measurement(id: String, value: Double) = MeasurementEntry(
        id = id,
        value = value,
        unit = "mg/dL",
        timestampLabel = "Hoy 08:00",
        note = ""
    )

    private class FakeDoctorRepository : DoctorRepository {
        val patientsFlow = MutableStateFlow<List<PatientRecord>>(emptyList())
        val evolutionByPatient = mutableMapOf<String, Pair<List<MeasurementEntry>, List<MeasurementEntry>>>()

        override fun observePatients(): Flow<List<PatientRecord>> = patientsFlow

        override suspend fun savePatientRecord(record: PatientRecord) {
            patientsFlow.value = patientsFlow.value.filterNot { it.id == record.id } + record
        }

        override suspend fun getPatientEvolution(
            patientId: String
        ): Pair<List<MeasurementEntry>, List<MeasurementEntry>> =
            evolutionByPatient[patientId] ?: (emptyList<MeasurementEntry>() to emptyList())
    }

    private class FakeThemeRepository : ThemeRepository {
        private val modeFlow = MutableStateFlow(ThemeMode.SYSTEM)
        override fun observeThemeMode(): Flow<ThemeMode> = modeFlow
        override suspend fun setThemeMode(mode: ThemeMode) {
            modeFlow.value = mode
        }
    }

    private class FakeLightSensorRepository : LightSensorRepository {
        override fun observeLux(): Flow<Float> = MutableStateFlow(100f)
    }

    private class FakeHapticRepository : HapticRepository {
        var pulseCount = 0
        override suspend fun pulseConfirmation(durationMs: Long) {
            pulseCount++
        }
    }

    private class FakeCameraRepository : CameraRepository {
        override suspend fun captureMedicationPhoto(): Result<String> =
            Result.success("file:///recipe.jpg")
        override fun releaseCamera() = Unit
    }
}
