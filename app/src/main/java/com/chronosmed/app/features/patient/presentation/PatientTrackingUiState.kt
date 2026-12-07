package com.chronosmed.app.features.patient.presentation

import androidx.compose.runtime.Immutable
import com.chronosmed.app.features.patient.domain.model.PatientPlan
import com.chronosmed.app.features.patient.domain.model.ShareRequest
import com.chronosmed.app.features.tracking.domain.model.MeasurementType
import com.chronosmed.app.features.tracking.domain.model.MedicationLog
import com.chronosmed.app.features.tracking.domain.model.TrackingMeasurement

@Immutable
data class MedicationScheduleItem(
    val name: String,
    val intervalHours: Int,
    val firstTakenEpochMs: Long?,
    val lastTakenEpochMs: Long?,
    val nextDueEpochMs: Long?
)

@Immutable
data class PatientTrackingUiState(
    val isLoadingPlan: Boolean = true,
    val plan: PatientPlan? = null,
    val planError: String? = null,
    val medicationSchedules: List<MedicationScheduleItem> = emptyList(),
    val selectedMedicationName: String = "",
    val measurements: List<TrackingMeasurement> = emptyList(),
    val medicationLogs: List<MedicationLog> = emptyList(),
    val ambientLux: Float? = null,
    val isLowLight: Boolean = false,
    val isCameraOpen: Boolean = false,
    val isCapturingPhoto: Boolean = false,
    val capturedPhotoUri: String? = null,
    val selectedMeasurementType: MeasurementType = MeasurementType.GLUCOSE,
    val glucoseInput: String = "",
    val systolicInput: String = "",
    val diastolicInput: String = "",
    val heartRateInput: String = "",
    val spo2Input: String = "",
    val weightInput: String = "",
    val measurementNote: String = "",
    val medicationNote: String = "",
    val isSaving: Boolean = false,
    val formError: String? = null,
    val confirmationMessage: String? = null,
    val shareRequests: List<ShareRequest> = emptyList(),
    val isRespondingShare: Boolean = false,
    val shareFeedbackMessage: String? = null
)
