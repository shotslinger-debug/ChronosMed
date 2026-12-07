package com.chronosmed.app.features.patient.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chronosmed.app.core.fcm.AppointmentReminderWorker
import com.chronosmed.app.core.fcm.presentation.NotificationPermissionEffect
import com.chronosmed.app.core.hardware.camera.data.datasource.CameraDataSource
import com.chronosmed.app.core.hardware.camera.presentation.CapturedPhotoPreview
import com.chronosmed.app.core.hardware.camera.presentation.MedicationCameraPreviewSection
import com.chronosmed.app.core.settings.domain.model.ThemeMode
import com.chronosmed.app.features.patient.domain.model.PatientPlan
import com.chronosmed.app.features.patient.domain.model.ShareRequest
import com.chronosmed.app.features.tracking.domain.model.MeasurementReading
import com.chronosmed.app.features.tracking.domain.model.MeasurementType
import com.chronosmed.app.features.tracking.domain.model.MedicationLog
import com.chronosmed.app.features.tracking.domain.model.TrackingMeasurement
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class PatientTab(val label: String, val badge: String) {
    HOME("Inicio", "I"),
    LOG("Bitácora", "B"),
    SETTINGS("Ajustes", "A")
}

@Composable
fun PatientTrackingRootScreen(
    cameraDataSource: CameraDataSource,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onSetThemeMode: (ThemeMode) -> Unit = {},
    biometricAvailable: Boolean = false,
    biometricEnabled: Boolean = false,
    onToggleBiometric: (Boolean) -> Unit = {},
    patientName: String? = null,
    patientEmail: String? = null,
    onOpenContact: (() -> Unit)? = null,
    onLogout: (() -> Unit)? = null,
    viewModel: PatientTrackingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    NotificationPermissionEffect()

    LaunchedEffect(state.plan?.id, state.plan?.nextAppointmentEpochMs) {
        val currentPlan = state.plan ?: return@LaunchedEffect
        AppointmentReminderWorker.scheduleReminders(
            context = context,
            planId = currentPlan.id,
            doctorName = currentPlan.doctorName,
            appointmentEpochMs = currentPlan.nextAppointmentEpochMs
        )
    }

    PatientTrackingScreen(
        state = state,
        cameraDataSource = cameraDataSource,
        themeMode = themeMode,
        onSetThemeMode = onSetThemeMode,
        biometricAvailable = biometricAvailable,
        biometricEnabled = biometricEnabled,
        onToggleBiometric = onToggleBiometric,
        patientName = patientName,
        patientEmail = patientEmail,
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
        onHeartRateInputChange = viewModel::updateHeartRateInput,
        onSpo2InputChange = viewModel::updateSpo2Input,
        onWeightInputChange = viewModel::updateWeightInput,
        onMeasurementNoteChange = viewModel::updateMeasurementNote,
        onSaveMeasurement = viewModel::saveMeasurement,
        onRespondShareRequest = viewModel::respondToShareRequest,
        onOpenContact = onOpenContact,
        onLogout = onLogout
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientTrackingScreen(
    state: PatientTrackingUiState,
    cameraDataSource: CameraDataSource,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onSetThemeMode: (ThemeMode) -> Unit = {},
    biometricAvailable: Boolean = false,
    biometricEnabled: Boolean = false,
    onToggleBiometric: (Boolean) -> Unit = {},
    patientName: String? = null,
    patientEmail: String? = null,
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
    onHeartRateInputChange: (String) -> Unit,
    onSpo2InputChange: (String) -> Unit,
    onWeightInputChange: (String) -> Unit,
    onMeasurementNoteChange: (String) -> Unit,
    onSaveMeasurement: () -> Unit,
    onRespondShareRequest: (String, Boolean) -> Unit = { _, _ -> },
    onOpenContact: (() -> Unit)? = null,
    onLogout: (() -> Unit)? = null
) {
    var selectedTab by rememberSaveable { mutableStateOf(PatientTab.HOME) }

    BackHandler(enabled = selectedTab != PatientTab.HOME) {
        selectedTab = PatientTab.HOME
    }

    val topTitle = when (selectedTab) {
        PatientTab.HOME -> "ChronosMed · Inicio"
        PatientTab.LOG -> "ChronosMed · Bitácora"
        PatientTab.SETTINGS -> "ChronosMed · Configuración"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(topTitle) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                PatientTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {
                            Text(
                                text = tab.badge,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (selectedTab) {
                PatientTab.HOME -> {
                    state.shareFeedbackMessage?.let { msg ->
                        item {
                            FeedbackBanner(message = msg, isError = false)
                        }
                    }
                    if (state.shareRequests.isNotEmpty()) {
                        items(state.shareRequests, key = { "share_${it.id}" }) { req ->
                            ShareConsentCard(
                                request = req,
                                isBusy = state.isRespondingShare,
                                onAccept = { onRespondShareRequest(req.id, true) },
                                onReject = { onRespondShareRequest(req.id, false) }
                            )
                        }
                    }
                    item {
                        PatientPlanSection(
                            isLoading = state.isLoadingPlan,
                            plan = state.plan,
                            schedules = state.medicationSchedules,
                            error = state.planError,
                            onRetry = onRetryPlan
                        )
                    }
                    item {
                        PatientHomeSummaryCard(
                            measurementsCount = state.measurements.size,
                            medicationLogsCount = state.medicationLogs.size,
                            onGoToLog = { selectedTab = PatientTab.LOG },
                            onRefreshPlan = onRetryPlan
                        )
                    }
                }

                PatientTab.LOG -> {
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
                            onHeartRateChange = onHeartRateInputChange,
                            onSpo2Change = onSpo2InputChange,
                            onWeightChange = onWeightInputChange,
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

                PatientTab.SETTINGS -> {
                    item {
                        PatientSettingsSection(
                            patientName = patientName ?: state.plan?.patientName,
                            patientEmail = patientEmail,
                            themeMode = themeMode,
                            onSetThemeMode = onSetThemeMode,
                            biometricAvailable = biometricAvailable,
                            biometricEnabled = biometricEnabled,
                            onToggleBiometric = onToggleBiometric,
                            onOpenContact = onOpenContact,
                            onLogout = onLogout
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShareConsentCard(
    request: ShareRequest,
    isBusy: Boolean,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Solicitud para compartir expediente",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text = "${request.ownerDoctorName} solicita tu autorización para compartir tu expediente clínico con ${request.targetDoctorName} (${request.targetDoctorEmail}).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onReject,
                    enabled = !isBusy,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Rechazar")
                }
                Button(
                    onClick = onAccept,
                    enabled = !isBusy,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Aceptar")
                }
            }
        }
    }
}

@Composable
private fun PatientHomeSummaryCard(
    measurementsCount: Int,
    medicationLogsCount: Int,
    onGoToLog: () -> Unit,
    onRefreshPlan: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Resumen de tu seguimiento",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Tomas registradas en dispositivo: $medicationLogsCount · Mediciones guardadas: $measurementsCount",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onGoToLog,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Ir a Bitácora")
                }
                OutlinedButton(
                    onClick = onRefreshPlan,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Sincronizar plan")
                }
            }
        }
    }
}

@Composable
private fun PatientSettingsSection(
    patientName: String?,
    patientEmail: String?,
    themeMode: ThemeMode,
    onSetThemeMode: (ThemeMode) -> Unit,
    biometricAvailable: Boolean,
    biometricEnabled: Boolean,
    onToggleBiometric: (Boolean) -> Unit,
    onOpenContact: (() -> Unit)?,
    onLogout: (() -> Unit)?
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (!patientName.isNullOrBlank() || !patientEmail.isNullOrBlank()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Perfil del paciente",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (!patientName.isNullOrBlank()) {
                        Text(
                            text = patientName,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (!patientEmail.isNullOrBlank()) {
                        Text(
                            text = patientEmail,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Apariencia",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Elige el tema visual para tus lecturas diurnas o nocturnas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = themeMode == ThemeMode.SYSTEM,
                        onClick = { onSetThemeMode(ThemeMode.SYSTEM) },
                        label = { Text("Sistema") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = themeMode == ThemeMode.LIGHT,
                        onClick = { onSetThemeMode(ThemeMode.LIGHT) },
                        label = { Text("Claro") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = themeMode == ThemeMode.DARK,
                        onClick = { onSetThemeMode(ThemeMode.DARK) },
                        label = { Text("Nocturno") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Inicio de sesión con huella",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (biometricAvailable) {
                            "Usa tu huella digital para entrar más rápido la próxima vez."
                        } else {
                            "Configura una huella en los ajustes de Android para activar esta opción."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = biometricEnabled,
                    onCheckedChange = onToggleBiometric,
                    enabled = biometricAvailable
                )
            }
        }

        if (onOpenContact != null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Soporte y contacto",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Envía una consulta o comunícate por correo, teléfono o WhatsApp.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = onOpenContact,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Abrir Contáctame")
                    }
                }
            }
        }

        if (onLogout != null) {
            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Cerrar sesión")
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
            var showDoctorProfileDialog by remember { mutableStateOf(false) }

            if (showDoctorProfileDialog) {
                AlertDialog(
                    onDismissRequest = { showDoctorProfileDialog = false },
                    title = { Text("Perfil del médico") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = plan.doctorName.ifBlank { "Médico asignado" },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Especialidad: ${plan.doctorSpecialty.ifBlank { "Medicina General" }}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (plan.doctorEmail.isNotBlank()) {
                                Text(
                                    text = "Correo: ${plan.doctorEmail}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (plan.doctorPhone.isNotBlank()) {
                                Text(
                                    text = "Teléfono: ${plan.doctorPhone}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showDoctorProfileDialog = false }) {
                            Text("Cerrar")
                        }
                    }
                )
            }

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
                    if (plan.doctorName.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Médico: ${plan.doctorName}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        text = plan.doctorSpecialty.ifBlank { "Medicina General" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                TextButton(onClick = { showDoctorProfileDialog = true }) {
                                    Text("Ver perfil")
                                }
                            }
                        }
                    }
                    Text("Padecimiento: ${plan.condition}")
                    Text("Rango objetivo: ${plan.targetRange}")
                    plan.nextAppointmentEpochMs?.let { apptMs ->
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Próxima cita: ${formatEpoch(apptMs)} (recordatorios 24h y 2h antes)",
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    if (schedules.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Medicamentos y horarios",
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            schedules.forEach { item ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = item.name,
                                            fontWeight = FontWeight.SemiBold,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = if (item.nextDueEpochMs != null) {
                                                "Frecuencia: cada ${item.intervalHours} h · Próxima toma: ${formatEpoch(item.nextDueEpochMs)}"
                                            } else {
                                                "Frecuencia: cada ${item.intervalHours} h · Inicia al registrar tu primera toma"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Text("Medicación: ${plan.medicationPlan}")
                    }
                    val recipePhoto = plan.recipePhotoData?.takeIf { it.isNotBlank() }
                    if (recipePhoto != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Receta médica vigente (respaldo)",
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Toca la imagen para verla en pantalla completa.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        CapturedPhotoPreview(
                            photoUri = recipePhoto,
                            contentDescription = "Receta médica vigente",
                            allowFullscreenOnClick = true
                        )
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

@OptIn(ExperimentalLayoutApi::class)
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
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    state.medicationSchedules.forEach { item ->
                        FilterChip(
                            selected = state.selectedMedicationName == item.name,
                            onClick = { onSelectMedication(item.name) },
                            label = { Text("${item.name} (${item.intervalHours}h)") }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MeasurementFormCard(
    state: PatientTrackingUiState,
    onSelectType: (MeasurementType) -> Unit,
    onGlucoseChange: (String) -> Unit,
    onSystolicChange: (String) -> Unit,
    onDiastolicChange: (String) -> Unit,
    onHeartRateChange: (String) -> Unit,
    onSpo2Change: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit
) {
    val enabledTypes = buildList {
        if (state.plan?.trackGlucose != false) add(MeasurementType.GLUCOSE)
        if (state.plan?.trackBloodPressure != false) add(MeasurementType.BLOOD_PRESSURE)
        if (state.plan?.trackHeartRate == true) add(MeasurementType.HEART_RATE)
        if (state.plan?.trackSpo2 == true) add(MeasurementType.SPO2)
        if (state.plan?.trackWeight == true) add(MeasurementType.WEIGHT)
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Registrar medición clínica",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            if (enabledTypes.isEmpty()) {
                Text(
                    text = "Tu médico no habilitó mediciones clínicas para este plan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                if (enabledTypes.size > 1) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        enabledTypes.forEach { type ->
                            val chipLabel = when (type) {
                                MeasurementType.GLUCOSE -> "Glucosa (mg/dL)"
                                MeasurementType.BLOOD_PRESSURE -> "Presión arterial"
                                MeasurementType.HEART_RATE -> "Frec. cardíaca (lpm)"
                                MeasurementType.SPO2 -> "SpO₂ (%)"
                                MeasurementType.WEIGHT -> "Peso (kg)"
                            }
                            FilterChip(
                                selected = state.selectedMeasurementType == type,
                                onClick = { onSelectType(type) },
                                label = { Text(chipLabel) }
                            )
                        }
                    }
                }

                val effectiveType = if (state.selectedMeasurementType in enabledTypes) {
                    state.selectedMeasurementType
                } else {
                    enabledTypes.first()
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
                    MeasurementType.HEART_RATE -> {
                        OutlinedTextField(
                            value = state.heartRateInput,
                            onValueChange = onHeartRateChange,
                            label = { Text("Frecuencia cardíaca (lpm)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                    MeasurementType.SPO2 -> {
                        OutlinedTextField(
                            value = state.spo2Input,
                            onValueChange = onSpo2Change,
                            label = { Text("Saturación de oxígeno SpO₂ (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                    MeasurementType.WEIGHT -> {
                        OutlinedTextField(
                            value = state.weightInput,
                            onValueChange = onWeightChange,
                            label = { Text("Peso corporal (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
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
        is MeasurementReading.HeartRate -> "Frecuencia cardíaca: ${reading.bpm} lpm"
        is MeasurementReading.Spo2 -> "Saturación SpO₂: ${reading.percentage}%"
        is MeasurementReading.Weight -> "Peso: ${reading.kg} kg"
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
