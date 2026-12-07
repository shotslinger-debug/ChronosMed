package com.chronosmed.app.features.doctor.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chronosmed.app.core.hardware.camera.domain.usecase.CaptureMedicationPhotoUseCase
import com.chronosmed.app.core.hardware.camera.presentation.encodePhotoUriToDataUrl
import com.chronosmed.app.core.hardware.haptics.domain.usecase.TriggerHapticPulseUseCase
import com.chronosmed.app.core.hardware.lightsensor.domain.usecase.ObserveAmbientLightUseCase
import com.chronosmed.app.core.settings.domain.model.ThemeMode
import com.chronosmed.app.core.settings.domain.usecase.ObserveThemePreferenceUseCase
import com.chronosmed.app.core.settings.domain.usecase.UpdateThemePreferenceUseCase
import com.chronosmed.app.features.doctor.domain.model.PatientRecord
import com.chronosmed.app.features.doctor.domain.usecase.CalculateClinicalTrendUseCase
import com.chronosmed.app.features.doctor.domain.usecase.GetPatientEvolutionUseCase
import com.chronosmed.app.features.doctor.domain.usecase.GetPatientMedicationLogsUseCase
import com.chronosmed.app.features.doctor.domain.usecase.GetPatientRecipeHistoryUseCase
import com.chronosmed.app.features.doctor.domain.usecase.ObserveDoctorPatientsUseCase
import com.chronosmed.app.features.doctor.domain.usecase.SaveMedicalRecordUseCase
import com.chronosmed.app.features.doctor.domain.usecase.ShareMedicalRecordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class DoctorViewModel @Inject constructor(
    private val observePatients: ObserveDoctorPatientsUseCase,
    private val saveMedicalRecord: SaveMedicalRecordUseCase,
    private val getPatientEvolution: GetPatientEvolutionUseCase,
    private val getPatientMedicationLogs: GetPatientMedicationLogsUseCase,
    private val getPatientRecipeHistory: GetPatientRecipeHistoryUseCase,
    private val calculateTrend: CalculateClinicalTrendUseCase,
    private val observeThemePreference: ObserveThemePreferenceUseCase,
    private val updateThemePreference: UpdateThemePreferenceUseCase,
    private val observeAmbientLight: ObserveAmbientLightUseCase,
    private val triggerHapticPulse: TriggerHapticPulseUseCase,
    private val captureRecipePhoto: CaptureMedicationPhotoUseCase,
    private val shareMedicalRecord: ShareMedicalRecordUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DoctorUiState())
    val uiState: StateFlow<DoctorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observePatients().collect { list ->
                val currentSelected = _uiState.value.selectedPatient ?: list.firstOrNull()
                _uiState.update { it.copy(patients = list, selectedPatient = currentSelected) }
                if (currentSelected != null && _uiState.value.currentMeasurements.isEmpty()) {
                    loadEvolution(currentSelected)
                }
            }
        }
        viewModelScope.launch {
            observeThemePreference().collect { mode ->
                _uiState.update { it.copy(themeMode = mode) }
            }
        }
        viewModelScope.launch {
            observeAmbientLight().collect { lux ->
                _uiState.update { it.copy(ambientLux = lux) }
            }
        }
    }

    fun selectTab(tab: DoctorTab) {
        _uiState.update { it.copy(activeTab = tab, isEditingRecord = false) }
    }

    fun openEvolution(patient: PatientRecord) {
        _uiState.update { it.copy(selectedPatient = patient, activeTab = DoctorTab.EVOLUTION) }
        loadEvolution(patient)
    }

    private fun loadEvolution(patient: PatientRecord) {
        viewModelScope.launch {
            val (current, previous) = getPatientEvolution(patient.id)
            val logs = getPatientMedicationLogs(patient.id)
            val recipes = getPatientRecipeHistory(patient.id)
            val trend = calculateTrend(current, previous)
            _uiState.update {
                it.copy(
                    currentMeasurements = current,
                    medicationLogs = logs,
                    recipeHistory = recipes,
                    trend = trend
                )
            }
        }
    }

    fun startNewRecord() {
        _uiState.update {
            it.copy(
                isEditingRecord = true,
                formError = null,
                editingRecord = PatientRecord(
                    id = "p_${System.currentTimeMillis()}",
                    patientName = "",
                    patientEmail = "",
                    condition = "",
                    targetRange = "70–130 mg/dL",
                    medicationPlan = "",
                    trackGlucose = true,
                    trackBloodPressure = false,
                    latestValueLabel = "Sin mediciones aún"
                )
            )
        }
    }

    fun startEditRecord(patient: PatientRecord) {
        _uiState.update {
            it.copy(
                isEditingRecord = true,
                formError = null,
                editingRecord = patient
            )
        }
    }

    fun cancelEdit() {
        captureRecipePhoto.release()
        _uiState.update {
            it.copy(
                isEditingRecord = false,
                editingRecord = null,
                formError = null,
                isRecipeCameraOpen = false,
                isCapturingRecipePhoto = false,
                recipePhotoUri = null
            )
        }
    }

    fun openRecipeCamera() {
        _uiState.update { it.copy(isRecipeCameraOpen = true, formError = null) }
    }

    fun closeRecipeCamera() {
        captureRecipePhoto.release()
        _uiState.update { it.copy(isRecipeCameraOpen = false, isCapturingRecipePhoto = false) }
    }

    fun captureRecipePhoto() {
        if (_uiState.value.isCapturingRecipePhoto) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCapturingRecipePhoto = true, formError = null) }
            captureRecipePhoto.invoke()
                .onSuccess { uri ->
                    captureRecipePhoto.release()
                    triggerHapticPulse(35L)
                    _uiState.update {
                        it.copy(
                            isCapturingRecipePhoto = false,
                            isRecipeCameraOpen = false,
                            recipePhotoUri = uri
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isCapturingRecipePhoto = false,
                            formError = error.message ?: "No se pudo capturar la receta."
                        )
                    }
                }
        }
    }

    fun saveRecord(record: PatientRecord) {
        viewModelScope.launch {
            val capturedUri = _uiState.value.recipePhotoUri
            val finalRecipeData = if (!capturedUri.isNullOrBlank()) {
                withContext(Dispatchers.IO) {
                    encodePhotoUriToDataUrl(capturedUri) ?: capturedUri
                }
            } else {
                record.recipePhotoData
            }
            val recordToSave = record.copy(recipePhotoData = finalRecipeData)
            val result = saveMedicalRecord(recordToSave)
            result.onSuccess {
                captureRecipePhoto.release()
                triggerHapticPulse(50L)
                val shouldReload = _uiState.value.selectedPatient?.id == recordToSave.id
                _uiState.update {
                    it.copy(
                        isEditingRecord = false,
                        editingRecord = null,
                        formError = null,
                        isRecipeCameraOpen = false,
                        recipePhotoUri = null
                    )
                }
                if (shouldReload) {
                    loadEvolution(recordToSave)
                }
            }.onFailure { err ->
                _uiState.update { it.copy(formError = err.message ?: "Error al guardar") }
            }
        }
    }

    override fun onCleared() {
        captureRecipePhoto.release()
        super.onCleared()
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            updateThemePreference(mode)
            triggerHapticPulse(30L)
        }
    }

    fun openShareDialog(patient: PatientRecord) {
        _uiState.update {
            it.copy(
                shareTargetPatient = patient,
                shareDoctorEmailInput = "",
                isSharingRecord = false,
                shareErrorMessage = null,
                shareFeedbackMessage = null
            )
        }
    }

    fun dismissShareDialog() {
        _uiState.update {
            it.copy(
                shareTargetPatient = null,
                shareDoctorEmailInput = "",
                isSharingRecord = false,
                shareErrorMessage = null
            )
        }
    }

    fun updateShareDoctorEmail(email: String) {
        _uiState.update { it.copy(shareDoctorEmailInput = email, shareErrorMessage = null) }
    }

    fun submitShareRecord() {
        val patient = _uiState.value.shareTargetPatient ?: return
        val email = _uiState.value.shareDoctorEmailInput
        if (_uiState.value.isSharingRecord) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSharingRecord = true, shareErrorMessage = null) }
            shareMedicalRecord(patient.id, email)
                .onSuccess { msg ->
                    triggerHapticPulse(40L)
                    _uiState.update {
                        it.copy(
                            isSharingRecord = false,
                            shareTargetPatient = null,
                            shareDoctorEmailInput = "",
                            shareFeedbackMessage = msg,
                            shareErrorMessage = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSharingRecord = false,
                            shareErrorMessage = err.message ?: "No se pudo enviar la solicitud."
                        )
                    }
                }
        }
    }
}
