package com.chronosmed.app.features.doctor.presentation

import com.chronosmed.app.core.settings.domain.model.ThemeMode
import com.chronosmed.app.features.doctor.domain.model.ClinicalTrend
import com.chronosmed.app.features.doctor.domain.model.DoctorMedicationLog
import com.chronosmed.app.features.doctor.domain.model.DoctorRecipeEntry
import com.chronosmed.app.features.doctor.domain.model.MeasurementEntry
import com.chronosmed.app.features.doctor.domain.model.PatientRecord

enum class DoctorTab {
    PATIENTS,
    EVOLUTION,
    SETTINGS
}

data class DoctorUiState(
    val activeTab: DoctorTab = DoctorTab.PATIENTS,
    val patients: List<PatientRecord> = emptyList(),
    val selectedPatient: PatientRecord? = null,
    val currentMeasurements: List<MeasurementEntry> = emptyList(),
    val medicationLogs: List<DoctorMedicationLog> = emptyList(),
    val recipeHistory: List<DoctorRecipeEntry> = emptyList(),
    val trend: ClinicalTrend? = null,
    val isEditingRecord: Boolean = false,
    val editingRecord: PatientRecord? = null,
    val formError: String? = null,
    val isRecipeCameraOpen: Boolean = false,
    val isCapturingRecipePhoto: Boolean = false,
    val recipePhotoUri: String? = null,
    val shareTargetPatient: PatientRecord? = null,
    val shareDoctorEmailInput: String = "",
    val isSharingRecord: Boolean = false,
    val shareFeedbackMessage: String? = null,
    val shareErrorMessage: String? = null,
    val ambientLux: Float? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM
)
