package com.chronosmed.app.features.patient.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chronosmed.app.core.fcm.presentation.NotificationPermissionEffect
import com.chronosmed.app.core.hardware.camera.data.datasource.CameraDataSource
import com.chronosmed.app.core.hardware.camera.presentation.CapturedPhotoPreview
import com.chronosmed.app.core.hardware.camera.presentation.MedicationCameraPreviewSection
import com.chronosmed.app.features.patient.domain.model.PatientPlan
import com.chronosmed.app.features.tracking.domain.model.MeasurementReading
import com.chronosmed.app.features.tracking.domain.model.MeasurementType
import com.chronosmed.app.features.tracking.domain.model.MedicationLog
import com.chronosmed.app.features.tracking.domain.model.TrackingMeasurement
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PatientTrackingRootScreen(
    cameraDataSource: CameraDataSource,
    onOpenContact: (() -> Unit)? = null,
    onLogout: (() -> Unit)? = null,
    viewModel: PatientTrackingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    NotificationPermissionEffect()

    PatientTrackingScreen(
        state = state,
        cameraDataSource = cameraDataSource,
        onRetryPlan = viewModel::refreshPlan,
        onOpenCamera = viewModel::openCamera,
        onCloseCamera = viewModel::closeCamera,
        onCapturePhoto = viewModel::captureMedicationPhoto,
        onSelectMedication = viewModel::selectMedication,
        onMedicationNoteChange = viewModel::updateMedicationNote,
        onSaveMedicationLog = viewModel::saveMedicationLog,
        onSelectMeasurementType = viewModel::selectMeasurementType,
        onGlucoseInputChange = viewModel::updateGlucoseInput,
        onSystolicInputChange = viewModel::updateSystolicInput,
        onDiastolicInputChange = viewModel::updateDiastolicInput,
        onMeasurementNoteChange = viewModel::updateMeasurementNote,
        onSaveMeasurement = viewModel::saveMeasurement,
        onOpenContact = onOpenContact,
        onLogout = onLogout
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientTrackingScreen(
    state: PatientTrackingUiState,
    cameraDataSource: CameraDataSource,
    onRetryPlan: () -> Unit,
    onOpenCamera: () -> Unit,
    onCloseCamera: () -> Unit,
    onCapturePhoto: () -> Unit,
    onSelectMedication: (String) -> Unit,
    onMedicationNoteChange: (String) -> Unit,
    onSaveMedicationLog: () -> Unit,
    onSelectMeasurementType: (MeasurementType) -> Unit,
    onGlucoseInputChange: (String) -> Unit,
    onSystolicInputChange: (String) -> Unit,
    onDiastolicInputChange: (String) -> Unit,
    onMeasurementNoteChange: (String) -> Unit,
    onSaveMeasurement: () -> Unit,
    onOpenContact: (() -> Unit)? = null,
    onLogout: (() -> Unit)? = null
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ChronosMed · Mi Bitácora") },
                actions = {
                    if (onOpenContact != null) {
                        TextButton(onClick = onOpenContact) {
                            Text(
                                text = "Contacto",
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                    if (onLogout != null) {
                        TextButton(onClick = onLogout) {
                            Text(
                                text = "Salir",
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                PatientPlanSection(
                    isLoading = state.isLoadingPlan,
                    plan = state.plan,
                    schedules = state.medicationSchedules,
                    error = state.planError,
                    onRetry = onRetryPlan
                )
            }

            if (state.isLowLight) {
                item {
                    LowLightWarningBanner(ambientLux = state.ambientLux)
                }
            }

            state.confirmationMessage?.let { message ->
                item {
                    FeedbackBanner(
                        message = message,
                        isError = false
                    )
                }
            }

            state.formError?.let { error ->
                item {
                    FeedbackBanner(
                        message = error,
                        isError = true
                    )
                }
            }

            item {
                MedicationCaptureCard(
                    state = state,
                    cameraDataSource = cameraDataSource,
                    onSelectMedication = onSelectMedication,
                    onOpenCamera = onOpenCamera,
                    onCloseCamera = onCloseCamera,
                    onCapturePhoto = onCapturePhoto,
                    onNoteChange = onMedicationNoteChange,
                    onSave = onSaveMedicationLog
                )
            }

            item {
                MeasurementFormCard(
                    state = state,
                    onSelectType = onSelectMeasurementType,
                    onGlucoseChange = onGlucoseInputChange,
                    onSystolicChange = onSystolicInputChange,
                    onDiastolicChange = onDiastolicInputChange,
                    onNoteChange = onMeasurementNoteChange,
                    onSave = onSaveMeasurement
                )
            }

            item {
                Text(
                    text = "Historial en dispositivo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (state.medicationLogs.isEmpty() && state.measurements.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Aún no has registrado tomas ni mediciones hoy.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(state.medicationLogs, key = { "med_${it.id}" }) { log ->
                    MedicationLogItem(log = log)
                }
                items(state.measurements, key = { "meas_${it.id}" }) { measurement ->
                    MeasurementHistoryItem(measurement = measurement)
                }
            }
        }
    }
}

@Composable
private fun PatientPlanSection(
    isLoading: Boolean,
    plan: PatientPlan?,
    schedules: List<MedicationScheduleItem>,
    error: String?,
    onRetry: () -> Unit
) {
    when {
        isLoading -> {
            Card(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
        error != null && plan == null -> {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(onClick = onRetry) {
                        Text("Reintentar")
                    }
                }
            }
        }
        plan == null -> {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Sin plan médico asignado",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Cuando tu médico configure tu expediente aparecerá aquí incluso sin conexión.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedButton(onClick = onRetry) {
                        Text("Actualizar plan")
                    }
                }
            }
        }
        else -> {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Plan de ${plan.patientName}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Padecimiento: ${plan.condition}")
                    Text("Rango objetivo: ${plan.targetRange}")
                    if (schedules.isNotEmpty()) {
                        Text(
                            text = "Medicamentos y horarios:",
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.labelLarge
                        )
                        schedules.forEach { item ->
                            val scheduleStatus = if (item.nextDueEpochMs != null) {
                                "Cada ${item.intervalHours} h · Próxima: ${formatEpoch(item.nextDueEpochMs)}"
                            } else {
                                "Cada ${item.intervalHours} h · El conteo inicia con tu primera toma"
                            }
                            Text(
                                text = "• ${item.name} ($scheduleStatus)",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    } else {
                        Text("Medicación: ${plan.medicationPlan}")
                    }
                }
            }
        }
    }
}

@Composable
private fun LowLightWarningBanner(ambientLux: Float?) {
    Surface(
        color = MaterialTheme.colorScheme.tertiaryContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Iluminación insuficiente (${ambientLux?.toInt() ?: 0} lx). Acércate a una zona con mejor luz antes de tomar la foto.",
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
private fun FeedbackBanner(
    message: String,
    isError: Boolean
) {
    Surface(
        color = if (isError) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            color = if (isError) {
                MaterialTheme.colorScheme.onErrorContainer
            } else {
                MaterialTheme.colorScheme.onSecondaryContainer
            },
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
private fun MedicationCaptureCard(
    state: PatientTrackingUiState,
    cameraDataSource: CameraDataSource,
    onSelectMedication: (String) -> Unit,
    onOpenCamera: () -> Unit,
    onCloseCamera: () -> Unit,
    onCapturePhoto: () -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Registrar toma de medicación",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            if (state.medicationSchedules.isNotEmpty()) {
                Text(
                    text = "Selecciona el medicamento:",
                    style = MaterialTheme.typography.labelMedium
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.medicationSchedules.forEach { item ->
                        FilterChip(
                            selected = state.selectedMedicationName == item.name,
                            onClick = { onSelectMedication(item.name) },
                            label = { Text("${item.name} · cada ${item.intervalHours} h") }
                        )
                    }
                }
            }

            if (state.isCameraOpen) {
                MedicationCameraPreviewSection(
                    cameraDataSource = cameraDataSource,
                    isCapturing = state.isCapturingPhoto,
                    onCaptureClick = onCapturePhoto,
                    onCancelClick = onCloseCamera
                )
            } else {
                OutlinedButton(
                    onClick = onOpenCamera,
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (state.capturedPhotoUri == null) {
                            "Capturar evidencia con cámara"
                        } else {
                            "Volver a tomar fotografía"
                        }
                    )
                }
            }

            state.capturedPhotoUri?.let { uri ->
                CapturedPhotoPreview(
                    photoUri = uri,
                    contentDescription = "Vista previa de evidencia de medicación"
                )
                Text(
                    text = "Fotografía capturada lista para guardar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            OutlinedTextField(
                value = state.medicationNote,
                onValueChange = onNoteChange,
                label = { Text("Observación opcional") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = onSave,
                enabled = !state.isSaving && state.plan != null && state.capturedPhotoUri != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.isSaving) "Guardando..." else "Guardar toma")
            }
        }
    }
}

@Composable
private fun MeasurementFormCard(
    state: PatientTrackingUiState,
    onSelectType: (MeasurementType) -> Unit,
    onGlucoseChange: (String) -> Unit,
    onSystolicChange: (String) -> Unit,
    onDiastolicChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit
) {
    val allowGlucose = state.plan?.trackGlucose ?: true
    val allowBloodPressure = state.plan?.trackBloodPressure ?: true

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Registrar medición clínica",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            if (!allowGlucose && !allowBloodPressure) {
                Text(
                    text = "Tu médico no habilitó mediciones clínicas para este plan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                if (allowGlucose && allowBloodPressure) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = state.selectedMeasurementType == MeasurementType.GLUCOSE,
                            onClick = { onSelectType(MeasurementType.GLUCOSE) },
                            label = { Text("Glucosa (mg/dL)") }
                        )
                        FilterChip(
                            selected = state.selectedMeasurementType == MeasurementType.BLOOD_PRESSURE,
                            onClick = { onSelectType(MeasurementType.BLOOD_PRESSURE) },
                            label = { Text("Presión arterial") }
                        )
                    }
                }

                val effectiveType = when {
                    allowGlucose && !allowBloodPressure -> MeasurementType.GLUCOSE
                    !allowGlucose && allowBloodPressure -> MeasurementType.BLOOD_PRESSURE
                    else -> state.selectedMeasurementType
                }

                when (effectiveType) {
                    MeasurementType.GLUCOSE -> {
                        OutlinedTextField(
                            value = state.glucoseInput,
                            onValueChange = onGlucoseChange,
                            label = { Text("Glucosa (mg/dL)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                    MeasurementType.BLOOD_PRESSURE -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = state.systolicInput,
                                onValueChange = onSystolicChange,
                                label = { Text("Sistólica") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = state.diastolicInput,
                                onValueChange = onDiastolicChange,
                                label = { Text("Diastólica") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = state.measurementNote,
                    onValueChange = onNoteChange,
                    label = { Text("Nota opcional") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Button(
                    onClick = onSave,
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (state.isSaving) "Guardando..." else "Guardar medición")
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
        }
    }
}

@Composable
private fun MedicationLogItem(log: MedicationLog) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "Toma: ${log.medicationName} ${log.dosage}".trim(),
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Estado: ${log.syncStatus.name} · ${formatEpoch(log.takenAtEpochMs)}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun MeasurementHistoryItem(measurement: TrackingMeasurement) {
    val label = when (val reading = measurement.reading) {
        is MeasurementReading.Glucose -> "Glucosa: ${reading.mgDl} mg/dL"
        is MeasurementReading.BloodPressure ->
            "Presión: ${reading.systolicMmHg}/${reading.diastolicMmHg} mmHg"
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = label, fontWeight = FontWeight.SemiBold)
            Text(
                text = "Estado: ${measurement.syncStatus.name} · ${formatEpoch(measurement.recordedAtEpochMs)}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

private fun formatEpoch(epochMs: Long): String {
    val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return formatter.format(Date(epochMs))
}
