package com.chronosmed.app.features.patient.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chronosmed.app.core.hardware.camera.domain.usecase.CaptureMedicationPhotoUseCase
import com.chronosmed.app.core.hardware.haptics.domain.usecase.TriggerHapticPulseUseCase
import com.chronosmed.app.core.hardware.lightsensor.domain.usecase.ObserveAmbientLightUseCase
import com.chronosmed.app.features.patient.domain.model.PatientPlan
import com.chronosmed.app.features.patient.domain.usecase.ObservePatientPlanUseCase
import com.chronosmed.app.features.tracking.domain.model.MeasurementReading
import com.chronosmed.app.features.tracking.domain.model.MeasurementType
import com.chronosmed.app.features.tracking.domain.model.MedicationLog
import com.chronosmed.app.features.tracking.domain.usecase.LogMedicationWithPhotoUseCase
import com.chronosmed.app.features.tracking.domain.usecase.ObserveMedicationLogsUseCase
import com.chronosmed.app.features.tracking.domain.usecase.ObserveTrackingMeasurementsUseCase
import com.chronosmed.app.features.tracking.domain.usecase.SaveMeasurementUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class PatientTrackingViewModel @Inject constructor(
    private val observePatientPlanUseCase: ObservePatientPlanUseCase,
    private val observeTrackingMeasurementsUseCase: ObserveTrackingMeasurementsUseCase,
    private val observeMedicationLogsUseCase: ObserveMedicationLogsUseCase,
    private val saveMeasurementUseCase: SaveMeasurementUseCase,
    private val logMedicationWithPhotoUseCase: LogMedicationWithPhotoUseCase,
    private val captureMedicationPhotoUseCase: CaptureMedicationPhotoUseCase,
    private val observeAmbientLightUseCase: ObserveAmbientLightUseCase,
    private val triggerHapticPulseUseCase: TriggerHapticPulseUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PatientTrackingUiState())
    val uiState: StateFlow<PatientTrackingUiState> = _uiState.asStateFlow()

    init {
        observePlan()
        observeMeasurements()
        observeMedicationLogs()
        observeAmbientLight()
        refreshPlan()
    }

    private fun observePlan() {
        observePatientPlanUseCase()
            .onEach { plan ->
                _uiState.update { state ->
                    val schedules = buildMedicationSchedules(plan, state.medicationLogs)
                    val selectedMed = state.selectedMedicationName.takeIf { current ->
                        schedules.any { it.name == current }
                    } ?: schedules.firstOrNull()?.name.orEmpty()
                    val enabledTypes = buildList {
                        if (plan?.trackGlucose != false) add(MeasurementType.GLUCOSE)
                        if (plan?.trackBloodPressure != false) add(MeasurementType.BLOOD_PRESSURE)
                        if (plan?.trackHeartRate == true) add(MeasurementType.HEART_RATE)
                        if (plan?.trackSpo2 == true) add(MeasurementType.SPO2)
                        if (plan?.trackWeight == true) add(MeasurementType.WEIGHT)
                    }
                    val resolvedType = if (state.selectedMeasurementType in enabledTypes) {
                        state.selectedMeasurementType
                    } else {
                        enabledTypes.firstOrNull() ?: state.selectedMeasurementType
                    }
                    state.copy(
                        isLoadingPlan = false,
                        plan = plan,
                        planError = if (plan != null) null else state.planError,
                        medicationSchedules = schedules,
                        selectedMedicationName = selectedMed,
                        selectedMeasurementType = resolvedType
                    )
                }
            }
            .catch { error ->
                _uiState.update {
                    it.copy(
                        isLoadingPlan = false,
                        planError = error.message ?: "No se pudo leer el plan médico."
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun observeMeasurements() {
        observeTrackingMeasurementsUseCase()
            .onEach { list -> _uiState.update { it.copy(measurements = list) } }
            .launchIn(viewModelScope)
    }

    private fun observeMedicationLogs() {
        observeMedicationLogsUseCase()
            .onEach { logs ->
                _uiState.update { state ->
                    val schedules = buildMedicationSchedules(state.plan, logs)
                    state.copy(
                        medicationLogs = logs,
                        medicationSchedules = schedules
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun observeAmbientLight() {
        observeAmbientLightUseCase()
            .onEach { lux ->
                _uiState.update {
                    it.copy(
                        ambientLux = lux,
                        isLowLight = lux < LOW_LIGHT_THRESHOLD_LUX
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun refreshPlan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingPlan = it.plan == null, planError = null) }
            val result = observePatientPlanUseCase.refresh()
            val shareResult = observePatientPlanUseCase.getPendingShareRequests()
            if (result.isFailure) {
                val errorMessage = result.exceptionOrNull()?.message
                    ?: "No se pudo actualizar el plan médico."
                _uiState.update { state ->
                    state.copy(
                        isLoadingPlan = false,
                        planError = if (state.plan == null) errorMessage else null,
                        shareRequests = shareResult.getOrDefault(state.shareRequests)
                    )
                }
            } else {
                _uiState.update { state ->
                    state.copy(
                        isLoadingPlan = false,
                        planError = null,
                        shareRequests = shareResult.getOrDefault(state.shareRequests)
                    )
                }
            }
        }
    }

    fun respondToShareRequest(shareId: String, accept: Boolean) {
        if (_uiState.value.isRespondingShare) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRespondingShare = true, shareFeedbackMessage = null) }
            observePatientPlanUseCase.respondToShareRequest(shareId, accept)
                .onSuccess {
                    triggerHapticPulseUseCase()
                    _uiState.update { state ->
                        state.copy(
                            isRespondingShare = false,
                            shareRequests = state.shareRequests.filterNot { it.id == shareId },
                            shareFeedbackMessage = if (accept) {
                                "Permiso concedido: el médico ya puede consultar tu expediente."
                            } else {
                                "Solicitud rechazada. Tu expediente permanece privado."
                            }
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isRespondingShare = false,
                            shareFeedbackMessage = error.message ?: "No se pudo responder la solicitud."
                        )
                    }
                }
        }
    }

    fun selectMedication(name: String) {
        _uiState.update {
            it.copy(
                selectedMedicationName = name,
                formError = null,
                confirmationMessage = null
            )
        }
    }

    fun selectMeasurementType(type: MeasurementType) {
        _uiState.update {
            it.copy(
                selectedMeasurementType = type,
                formError = null,
                confirmationMessage = null
            )
        }
    }

    fun updateGlucoseInput(value: String) {
        _uiState.update { it.copy(glucoseInput = value, formError = null, confirmationMessage = null) }
    }

    fun updateSystolicInput(value: String) {
        _uiState.update { it.copy(systolicInput = value, formError = null, confirmationMessage = null) }
    }

    fun updateDiastolicInput(value: String) {
        _uiState.update { it.copy(diastolicInput = value, formError = null, confirmationMessage = null) }
    }

    fun updateHeartRateInput(value: String) {
        _uiState.update { it.copy(heartRateInput = value, formError = null, confirmationMessage = null) }
    }

    fun updateSpo2Input(value: String) {
        _uiState.update { it.copy(spo2Input = value, formError = null, confirmationMessage = null) }
    }

    fun updateWeightInput(value: String) {
        _uiState.update { it.copy(weightInput = value, formError = null, confirmationMessage = null) }
    }

    fun updateMeasurementNote(value: String) {
        _uiState.update { it.copy(measurementNote = value) }
    }

    fun updateMedicationNote(value: String) {
        _uiState.update { it.copy(medicationNote = value) }
    }

    fun openCamera() {
        _uiState.update { it.copy(isCameraOpen = true, formError = null, confirmationMessage = null) }
    }

    fun closeCamera() {
        captureMedicationPhotoUseCase.release()
        _uiState.update { it.copy(isCameraOpen = false, isCapturingPhoto = false) }
    }

    fun captureMedicationPhoto() {
        if (_uiState.value.isCapturingPhoto) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCapturingPhoto = true, formError = null) }
            captureMedicationPhotoUseCase()
                .onSuccess { uri ->
                    captureMedicationPhotoUseCase.release()
                    _uiState.update {
                        it.copy(
                            isCapturingPhoto = false,
                            isCameraOpen = false,
                            capturedPhotoUri = uri
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isCapturingPhoto = false,
                            formError = error.message ?: "No se pudo capturar la fotografía."
                        )
                    }
                }
        }
    }

    fun saveMedicationLog() {
        val state = _uiState.value
        val plan = state.plan
        val medName = state.selectedMedicationName.ifBlank {
            plan?.medicationName?.ifBlank { plan.medicationPlan } ?: ""
        }
        val dosage = plan?.dosage ?: ""
        val photoUri = state.capturedPhotoUri.orEmpty()

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, formError = null, confirmationMessage = null) }
            logMedicationWithPhotoUseCase(
                medicationName = medName,
                dosage = dosage,
                photoUri = photoUri,
                note = state.medicationNote
            ).onSuccess {
                triggerHapticPulseUseCase()
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        capturedPhotoUri = null,
                        medicationNote = "",
                        confirmationMessage = "Toma guardada en cola offline."
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        formError = error.message ?: "No se pudo guardar la toma."
                    )
                }
            }
        }
    }

    fun saveMeasurement() {
        val state = _uiState.value
        val reading = when (state.selectedMeasurementType) {
            MeasurementType.GLUCOSE -> {
                val value = state.glucoseInput.trim().toDoubleOrNull()
                if (value == null) {
                    _uiState.update { it.copy(formError = "Ingresa un valor numérico de glucosa.") }
                    return
                }
                MeasurementReading.Glucose(value)
            }
            MeasurementType.BLOOD_PRESSURE -> {
                val sys = state.systolicInput.trim().toIntOrNull()
                val dia = state.diastolicInput.trim().toIntOrNull()
                if (sys == null || dia == null) {
                    _uiState.update {
                        it.copy(formError = "Ingresa valores numéricos para sistólica y diastólica.")
                    }
                    return
                }
                MeasurementReading.BloodPressure(sys, dia)
            }
            MeasurementType.HEART_RATE -> {
                val bpm = state.heartRateInput.trim().toIntOrNull()
                if (bpm == null) {
                    _uiState.update { it.copy(formError = "Ingresa un valor numérico de frecuencia cardíaca.") }
                    return
                }
                MeasurementReading.HeartRate(bpm)
            }
            MeasurementType.SPO2 -> {
                val spo2 = state.spo2Input.trim().toIntOrNull()
                if (spo2 == null) {
                    _uiState.update { it.copy(formError = "Ingresa un valor numérico de SpO₂.") }
                    return
                }
                MeasurementReading.Spo2(spo2)
            }
            MeasurementType.WEIGHT -> {
                val kg = state.weightInput.trim().toDoubleOrNull()
                if (kg == null) {
                    _uiState.update { it.copy(formError = "Ingresa un valor numérico de peso.") }
                    return
                }
                MeasurementReading.Weight(kg)
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, formError = null, confirmationMessage = null) }
            saveMeasurementUseCase(reading = reading, note = state.measurementNote)
                .onSuccess {
                    triggerHapticPulseUseCase()
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            glucoseInput = "",
                            systolicInput = "",
                            diastolicInput = "",
                            heartRateInput = "",
                            spo2Input = "",
                            weightInput = "",
                            measurementNote = "",
                            confirmationMessage = "Medición guardada en cola offline."
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            formError = error.message ?: "No se pudo guardar la medición."
                        )
                    }
                }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(formError = null, confirmationMessage = null) }
    }

    override fun onCleared() {
        captureMedicationPhotoUseCase.release()
        super.onCleared()
    }

    private fun buildMedicationSchedules(
        plan: PatientPlan?,
        logs: List<MedicationLog>
    ): List<MedicationScheduleItem> {
        if (plan == null) return emptyList()
        val rawItems = plan.medicationPlan
            .split(',', ';', '\n')
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .ifEmpty {
                listOf(plan.medicationName.ifBlank { "Medicación indicada" })
            }

        return rawItems.map { item ->
            val intervalHours = extractIntervalHours(item, plan.scheduleLabel)
            val matchingLogs = logs.filter { log ->
                log.medicationName.equals(item, ignoreCase = true) ||
                    item.contains(log.medicationName, ignoreCase = true)
            }
            val firstTaken = matchingLogs.minOfOrNull { it.takenAtEpochMs }
            val lastTaken = matchingLogs.maxOfOrNull { it.takenAtEpochMs }
            val nextDue = lastTaken?.plus(intervalHours * MILLIS_PER_HOUR)
            MedicationScheduleItem(
                name = item,
                intervalHours = intervalHours,
                firstTakenEpochMs = firstTaken,
                lastTakenEpochMs = lastTaken,
                nextDueEpochMs = nextDue
            )
        }
    }

    private fun extractIntervalHours(itemText: String, fallbackSchedule: String): Int {
        val match = INTERVAL_REGEX.find(itemText) ?: INTERVAL_REGEX.find(fallbackSchedule)
        return match?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceIn(1, 72)
            ?: DEFAULT_INTERVAL_HOURS
    }

    companion object {
        const val LOW_LIGHT_THRESHOLD_LUX = 15f
        private const val DEFAULT_INTERVAL_HOURS = 8
        private const val MILLIS_PER_HOUR = 3_600_000L
        private val INTERVAL_REGEX =
            Regex("""(?:cada\s*)?(\d{1,2})\s*(?:h|hr|hrs|hora|horas)\b""", RegexOption.IGNORE_CASE)
    }
}
