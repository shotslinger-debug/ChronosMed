package com.chronosmed.app.features.doctor.presentation

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chronosmed.app.core.hardware.camera.data.datasource.CameraDataSource
import com.chronosmed.app.core.hardware.camera.presentation.CapturedPhotoPreview
import com.chronosmed.app.core.hardware.camera.presentation.MedicationCameraPreviewSection
import com.chronosmed.app.core.settings.domain.model.ThemeMode
import com.chronosmed.app.features.doctor.domain.model.DoctorMedicationLog
import com.chronosmed.app.features.doctor.domain.model.PatientRecord
import com.chronosmed.app.features.doctor.domain.model.TrendDirection
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorRootScreen(
    state: DoctorUiState,
    onSelectTab: (DoctorTab) -> Unit,
    onOpenEvolution: (PatientRecord) -> Unit,
    onStartNewRecord: () -> Unit,
    onStartEditRecord: (PatientRecord) -> Unit,
    onCancelEdit: () -> Unit,
    onSaveRecord: (PatientRecord) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    biometricAvailable: Boolean = false,
    biometricEnabled: Boolean = false,
    onToggleBiometric: (Boolean) -> Unit = {},
    onOpenContact: (() -> Unit)? = null,
    onLogout: (() -> Unit)? = null,
    cameraDataSource: CameraDataSource? = null,
    onOpenRecipeCamera: (() -> Unit)? = null,
    onCloseRecipeCamera: (() -> Unit)? = null,
    onCaptureRecipePhoto: (() -> Unit)? = null,
    onOpenShareDialog: ((PatientRecord) -> Unit)? = null,
    onDismissShareDialog: (() -> Unit)? = null,
    onShareDoctorEmailChange: ((String) -> Unit)? = null,
    onSubmitShareRecord: (() -> Unit)? = null
) {
    BackHandler(enabled = state.isEditingRecord || state.activeTab != DoctorTab.PATIENTS) {
        if (state.isEditingRecord) {
            onCancelEdit()
        } else {
            onSelectTab(DoctorTab.PATIENTS)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ChronosMed · Panel Doctor") },
                actions = {
                    if (onOpenContact != null) {
                        TextButton(onClick = onOpenContact) {
                            Text(
                                text = "Contacto",
                                color = MaterialTheme.colorScheme.onSecondary
                            )
                        }
                    }
                    if (onLogout != null) {
                        TextButton(onClick = onLogout) {
                            Text(
                                text = "Salir",
                                color = MaterialTheme.colorScheme.onSecondary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    titleContentColor = MaterialTheme.colorScheme.onSecondary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = state.activeTab == DoctorTab.PATIENTS,
                    onClick = { onSelectTab(DoctorTab.PATIENTS) },
                    icon = { Text("🩺") },
                    label = { Text("Pacientes") }
                )
                NavigationBarItem(
                    selected = state.activeTab == DoctorTab.EVOLUTION,
                    onClick = { onSelectTab(DoctorTab.EVOLUTION) },
                    icon = { Text("📋") },
                    label = { Text("Expediente") }
                )
                NavigationBarItem(
                    selected = state.activeTab == DoctorTab.SETTINGS,
                    onClick = { onSelectTab(DoctorTab.SETTINGS) },
                    icon = { Text("⚙️") },
                    label = { Text("Ajustes") }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (state.isEditingRecord && state.editingRecord != null) {
                RecordEditorForm(
                    initial = state.editingRecord,
                    error = state.formError,
                    cameraDataSource = cameraDataSource,
                    isRecipeCameraOpen = state.isRecipeCameraOpen,
                    isCapturingRecipePhoto = state.isCapturingRecipePhoto,
                    recipePhotoUri = state.recipePhotoUri,
                    onOpenRecipeCamera = onOpenRecipeCamera,
                    onCloseRecipeCamera = onCloseRecipeCamera,
                    onCaptureRecipePhoto = onCaptureRecipePhoto,
                    onCancel = onCancelEdit,
                    onSave = onSaveRecord
                )
            } else {
                when (state.activeTab) {
                    DoctorTab.PATIENTS -> PatientsListSection(
                        patients = state.patients,
                        shareFeedbackMessage = state.shareFeedbackMessage,
                        onNewRecord = onStartNewRecord,
                        onEdit = onStartEditRecord,
                        onOpenEvolution = onOpenEvolution,
                        onShare = onOpenShareDialog
                    )
                    DoctorTab.EVOLUTION -> PatientRecordDetailSection(
                        state = state,
                        onEdit = onStartEditRecord
                    )
                    DoctorTab.SETTINGS -> DoctorSettingsSection(
                        themeMode = state.themeMode,
                        patientsCount = state.patients.size,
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

    val sharePatient = state.shareTargetPatient
    if (sharePatient != null && onDismissShareDialog != null && onShareDoctorEmailChange != null && onSubmitShareRecord != null) {
        AlertDialog(
            onDismissRequest = onDismissShareDialog,
            title = { Text("Compartir expediente") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Ingresa el correo del médico con quien deseas compartir el expediente de ${sharePatient.patientName}. El acceso se activará solo cuando el paciente lo acepte.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = state.shareDoctorEmailInput,
                        onValueChange = onShareDoctorEmailChange,
                        label = { Text("Correo del otro médico") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    state.shareErrorMessage?.let { err ->
                        Text(
                            text = err,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onSubmitShareRecord,
                    enabled = !state.isSharingRecord
                ) {
                    Text(if (state.isSharingRecord) "Enviando..." else "Enviar solicitud")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissShareDialog) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun PatientsListSection(
    patients: List<PatientRecord>,
    shareFeedbackMessage: String?,
    onNewRecord: () -> Unit,
    onEdit: (PatientRecord) -> Unit,
    onOpenEvolution: (PatientRecord) -> Unit,
    onShare: ((PatientRecord) -> Unit)? = null
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredPatients = remember(patients, searchQuery) {
        val q = searchQuery.trim()
        if (q.isBlank()) {
            patients
        } else {
            patients.filter { p ->
                p.patientName.contains(q, ignoreCase = true) ||
                    p.patientEmail.contains(q, ignoreCase = true) ||
                    p.condition.contains(q, ignoreCase = true)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Button(
            onClick = onNewRecord,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Nuevo Expediente Enlazado")
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Buscar paciente (nombre, correo o padecimiento)") },
            singleLine = true,
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    TextButton(onClick = { searchQuery = "" }) {
                        Text("Limpiar")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        shareFeedbackMessage?.let { msg ->
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        if (filteredPatients.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Text(
                    text = if (searchQuery.isBlank()) {
                        "Aún no tienes pacientes registrados. Crea un expediente nuevo o espera a que un paciente apruebe compartir el suyo contigo."
                    } else {
                        "No se encontraron pacientes que coincidan con \"$searchQuery\"."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filteredPatients, key = { it.id }) { patient ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = patient.patientName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = patient.condition,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = "${patient.latestValueLabel} · Meta: ${patient.targetRange}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onEdit(patient) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Editar Control")
                                }
                                Button(
                                    onClick = { onOpenEvolution(patient) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Ver Expediente")
                                }
                            }
                            if (onShare != null) {
                                TextButton(
                                    onClick = { onShare(patient) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Compartir expediente con otro médico")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecordEditorForm(
    initial: PatientRecord,
    error: String?,
    cameraDataSource: CameraDataSource?,
    isRecipeCameraOpen: Boolean,
    isCapturingRecipePhoto: Boolean,
    recipePhotoUri: String?,
    onOpenRecipeCamera: (() -> Unit)?,
    onCloseRecipeCamera: (() -> Unit)?,
    onCaptureRecipePhoto: (() -> Unit)?,
    onCancel: () -> Unit,
    onSave: (PatientRecord) -> Unit
) {
    var name by remember(initial.id) { mutableStateOf(initial.patientName) }
    var email by remember(initial.id) { mutableStateOf(initial.patientEmail) }
    var condition by remember(initial.id) { mutableStateOf(initial.condition) }
    var target by remember(initial.id) { mutableStateOf(initial.targetRange) }
    var medItems by remember(initial.id) {
        mutableStateOf(
            initial.medicationPlan
                .split(',', ';', '\n')
                .map { it.trim() }
                .filter { it.isNotBlank() }
        )
    }
    var medNameInput by remember(initial.id) { mutableStateOf("") }
    var medStrengthInput by remember(initial.id) { mutableStateOf("") }
    var medDoseInput by remember(initial.id) { mutableStateOf("") }
    var medIntervalHours by remember(initial.id) { mutableStateOf("12") }
    var medNotesInput by remember(initial.id) { mutableStateOf("") }
    var trackGlucose by remember(initial.id) { mutableStateOf(initial.trackGlucose) }
    var trackBloodPressure by remember(initial.id) { mutableStateOf(initial.trackBloodPressure) }
    var trackHeartRate by remember(initial.id) { mutableStateOf(initial.trackHeartRate) }
    var trackSpo2 by remember(initial.id) { mutableStateOf(initial.trackSpo2) }
    var trackWeight by remember(initial.id) { mutableStateOf(initial.trackWeight) }
    var nextAppointmentEpochMs by remember(initial.id) { mutableStateOf(initial.nextAppointmentEpochMs) }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Expediente y Control Médico",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre del paciente") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Correo del paciente enlazado") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = condition,
            onValueChange = { condition = it },
            label = { Text("Enfermedad crónica") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = target,
            onValueChange = { target = it },
            label = { Text("Meta clínica") },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "Plan de medicación",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = medNameInput,
                    onValueChange = { medNameInput = it },
                    label = { Text("Medicamento (ej. Metformina)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = medStrengthInput,
                        onValueChange = { medStrengthInput = it },
                        label = { Text("Gramaje (ej. 850 mg)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = medDoseInput,
                        onValueChange = { medDoseInput = it },
                        label = { Text("Dosis (ej. 1 tab)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text("Frecuencia:", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("8", "12", "24").forEach { hours ->
                        FilterChip(
                            selected = medIntervalHours == hours,
                            onClick = { medIntervalHours = hours },
                            label = { Text("Cada ${hours}h") }
                        )
                    }
                }
                OutlinedTextField(
                    value = medIntervalHours,
                    onValueChange = { value ->
                        if (value.all { it.isDigit() } && value.length <= 2) {
                            medIntervalHours = value
                        }
                    },
                    label = { Text("Cada cuántas horas (personalizado)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = medNotesInput,
                    onValueChange = { medNotesInput = it },
                    label = { Text("Indicaciones (ej. Después de comer)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        val nameClean = medNameInput.trim()
                        if (nameClean.isNotBlank()) {
                            val parts = buildList {
                                add(nameClean)
                                medStrengthInput.trim().takeIf { it.isNotBlank() }?.let { add(it) }
                                medDoseInput.trim().takeIf { it.isNotBlank() }?.let { add(it) }
                                val hrs = medIntervalHours.trim().ifBlank { "8" }
                                add("Cada ${hrs}h")
                                medNotesInput.trim().takeIf { it.isNotBlank() }?.let { add("($it)") }
                            }
                            medItems = medItems + parts.joinToString(" · ")
                            medNameInput = ""
                            medStrengthInput = ""
                            medDoseInput = ""
                            medNotesInput = ""
                        }
                    },
                    enabled = medNameInput.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ Agregar medicamento al plan")
                }
            }
        }
        medItems.forEachIndexed { index, itemText ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = itemText,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = {
                        medItems = medItems.filterIndexed { i, _ -> i != index }
                    }) {
                        Text("Quitar")
                    }
                }
            }
        }
        Text(
            text = "Próxima cita médica",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = nextAppointmentEpochMs?.let {
                        "Cita programada: ${formatDoctorDateTime(it)}"
                    } ?: "Sin cita programada (se notificará 24h y 2h antes al paciente)",
                    style = MaterialTheme.typography.bodySmall
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val cal = Calendar.getInstance().apply {
                                nextAppointmentEpochMs?.let { timeInMillis = it }
                            }
                            DatePickerDialog(
                                context,
                                { _, year, month, day ->
                                    TimePickerDialog(
                                        context,
                                        { _, hour, minute ->
                                            val chosen = Calendar.getInstance().apply {
                                                set(year, month, day, hour, minute, 0)
                                                set(Calendar.MILLISECOND, 0)
                                            }
                                            nextAppointmentEpochMs = chosen.timeInMillis
                                        },
                                        cal.get(Calendar.HOUR_OF_DAY),
                                        cal.get(Calendar.MINUTE),
                                        true
                                    ).show()
                                },
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH),
                                cal.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (nextAppointmentEpochMs == null) "Programar cita" else "Cambiar fecha/hora")
                    }
                    if (nextAppointmentEpochMs != null) {
                        TextButton(onClick = { nextAppointmentEpochMs = null }) {
                            Text("Quitar")
                        }
                    }
                }
            }
        }
        Text(
            text = "Mediciones habilitadas para el paciente",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            FilterChip(
                selected = trackGlucose,
                onClick = { trackGlucose = !trackGlucose },
                label = { Text(if (trackGlucose) "✓ Glucosa" else "Glucosa") }
            )
            FilterChip(
                selected = trackBloodPressure,
                onClick = { trackBloodPressure = !trackBloodPressure },
                label = { Text(if (trackBloodPressure) "✓ Presión arterial" else "Presión arterial") }
            )
            FilterChip(
                selected = trackHeartRate,
                onClick = { trackHeartRate = !trackHeartRate },
                label = { Text(if (trackHeartRate) "✓ Frec. cardíaca" else "Frec. cardíaca") }
            )
            FilterChip(
                selected = trackSpo2,
                onClick = { trackSpo2 = !trackSpo2 },
                label = { Text(if (trackSpo2) "✓ SpO₂ (%)" else "SpO₂ (%)") }
            )
            FilterChip(
                selected = trackWeight,
                onClick = { trackWeight = !trackWeight },
                label = { Text(if (trackWeight) "✓ Peso (kg)" else "Peso (kg)") }
            )
        }
        if (cameraDataSource != null && onOpenRecipeCamera != null && onCloseRecipeCamera != null && onCaptureRecipePhoto != null) {
            if (isRecipeCameraOpen) {
                MedicationCameraPreviewSection(
                    cameraDataSource = cameraDataSource,
                    isCapturing = isCapturingRecipePhoto,
                    onCaptureClick = onCaptureRecipePhoto,
                    onCancelClick = onCloseRecipeCamera
                )
            } else {
                OutlinedButton(
                    onClick = onOpenRecipeCamera,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (recipePhotoUri == null) {
                            "Adjuntar foto de receta médica"
                        } else {
                            "Receta adjunta · Volver a fotografiar"
                        }
                    )
                }
            }
            if (recipePhotoUri != null) {
                CapturedPhotoPreview(
                    photoUri = recipePhotoUri,
                    contentDescription = "Vista previa de la receta médica"
                )
                Text(
                    text = "Receta capturada lista en el expediente.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        if (error != null) {
            Text(text = error, color = MaterialTheme.colorScheme.error)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                Text("Cancelar")
            }
            Button(
                onClick = {
                    val pendingDraft = medNameInput.trim().takeIf { it.isNotBlank() }?.let { nameClean ->
                        buildList {
                            add(nameClean)
                            medStrengthInput.trim().takeIf { it.isNotBlank() }?.let { add(it) }
                            medDoseInput.trim().takeIf { it.isNotBlank() }?.let { add(it) }
                            add("Cada ${medIntervalHours.trim().ifBlank { "8" }}h")
                            medNotesInput.trim().takeIf { it.isNotBlank() }?.let { add("($it)") }
                        }.joinToString(" · ")
                    }
                    val finalPlan = (medItems + listOfNotNull(pendingDraft)).joinToString("; ")
                    onSave(
                        initial.copy(
                            patientName = name.trim(),
                            patientEmail = email.trim(),
                            condition = condition.trim(),
                            targetRange = target.trim(),
                            medicationPlan = finalPlan,
                            trackGlucose = trackGlucose,
                            trackBloodPressure = trackBloodPressure,
                            trackHeartRate = trackHeartRate,
                            trackSpo2 = trackSpo2,
                            trackWeight = trackWeight,
                            nextAppointmentEpochMs = nextAppointmentEpochMs
                        )
                    )
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Guardar Control")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PatientRecordDetailSection(
    state: DoctorUiState,
    onEdit: (PatientRecord) -> Unit
) {
    val patient = state.selectedPatient
    if (patient == null) {
        Text("Selecciona un paciente en la pestaña Pacientes para consultar su expediente.")
        return
    }
    val trend = state.trend
    val medList = patient.medicationPlan
        .split(',', ';', '\n')
        .map { it.trim() }
        .filter { it.isNotBlank() }
    val enabledLabels = buildList {
        if (patient.trackGlucose) add("Glucosa")
        if (patient.trackBloodPressure) add("Presión arterial")
        if (patient.trackHeartRate) add("Frec. cardíaca")
        if (patient.trackSpo2) add("SpO₂")
        if (patient.trackWeight) add("Peso")
    }
    var selectedPeriodFilter by remember(patient.id) { mutableStateOf("WEEK") }
    var selectedMedicationFilter by remember(patient.id) { mutableStateOf("ALL") }
    var selectedChartMetricFilter by remember(patient.id) { mutableStateOf("GENERAL") }

    val availableChartMetrics = remember(state.currentMeasurements) {
        state.currentMeasurements
            .map { measurementTypeLabelFromUnit(it.unit) }
            .distinct()
    }
    val filteredMeasurements = remember(state.currentMeasurements, selectedChartMetricFilter) {
        if (selectedChartMetricFilter == "GENERAL") {
            state.currentMeasurements
        } else {
            state.currentMeasurements.filter {
                measurementTypeLabelFromUnit(it.unit) == selectedChartMetricFilter
            }
        }
    }
    val filteredChartMean = remember(filteredMeasurements, selectedChartMetricFilter, trend) {
        if (selectedChartMetricFilter == "GENERAL") {
            trend?.currentMean
        } else if (filteredMeasurements.isNotEmpty()) {
            filteredMeasurements.map { it.value }.average()
        } else {
            null
        }
    }

    val availableMedFilters = remember(state.medicationLogs) {
        state.medicationLogs.map { it.medicationName }.distinct().sorted()
    }
    val nowMs = System.currentTimeMillis()
    val filteredLogs = remember(state.medicationLogs, selectedPeriodFilter, selectedMedicationFilter) {
        val periodCutoff = when (selectedPeriodFilter) {
            "TODAY" -> nowMs - 24L * 60 * 60 * 1000L
            "WEEK" -> nowMs - 7L * 24 * 60 * 60 * 1000L
            else -> 0L
        }
        state.medicationLogs.filter { log ->
            val matchesPeriod = log.takenAtEpochMs >= periodCutoff
            val matchesMed = selectedMedicationFilter == "ALL" ||
                log.medicationName.equals(selectedMedicationFilter, ignoreCase = true)
            matchesPeriod && matchesMed
        }
    }
    val groupedLogs = remember(filteredLogs, selectedPeriodFilter) {
        filteredLogs.groupBy { log ->
            if (selectedPeriodFilter == "ALL") {
                formatDoctorWeekLabel(log.takenAtEpochMs)
            } else {
                formatDoctorDayLabel(log.takenAtEpochMs)
            }
        }
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = patient.patientName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${patient.condition} · ${patient.patientEmail}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(onClick = { onEdit(patient) }) {
                    Text("Editar")
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Resumen clínico", fontWeight = FontWeight.Bold)
                    Text("Meta clínica: ${patient.targetRange}", style = MaterialTheme.typography.bodyMedium)
                    Text("Último registro: ${patient.latestValueLabel}", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "Próxima cita: ${patient.nextAppointmentEpochMs?.let { formatDoctorDateTime(it) } ?: "Sin cita programada"}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Mediciones habilitadas:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (enabledLabels.isEmpty()) {
                        Text("Ninguna medición habilitada", style = MaterialTheme.typography.bodySmall)
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            enabledLabels.forEach { label ->
                                FilterChip(
                                    selected = true,
                                    onClick = {},
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Plan de medicación activo", fontWeight = FontWeight.Bold)
                    if (medList.isEmpty()) {
                        Text("Sin medicamentos registrados", style = MaterialTheme.typography.bodySmall)
                    } else {
                        medList.forEach { med ->
                            Text("• $med", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
        if (trend != null) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Media Actual", style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = String.format(Locale.US, "%.1f", trend.currentMean),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Previo: ${trend.previousMean?.let { String.format(Locale.US, "%.1f", it) } ?: "--"}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Tendencia", style = MaterialTheme.typography.labelMedium)
                            val label = when (trend.direction) {
                                TrendDirection.IMPROVED -> "Mejoró"
                                TrendDirection.STABLE -> "Estable"
                                TrendDirection.INCREASED -> "Subió"
                                TrendDirection.NO_DATA -> "Sin datos"
                            }
                            val pct = trend.deltaPercent?.let {
                                String.format(Locale.US, "%+.1f%%", it)
                            } ?: "--"
                            Text(
                                text = "$pct $label",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (selectedChartMetricFilter == "GENERAL") {
                            "Evolución histórica · General"
                        } else {
                            "Evolución histórica · $selectedChartMetricFilter"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (availableChartMetrics.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = selectedChartMetricFilter == "GENERAL",
                                onClick = { selectedChartMetricFilter = "GENERAL" },
                                label = { Text("General") }
                            )
                            availableChartMetrics.forEach { metricLabel ->
                                FilterChip(
                                    selected = selectedChartMetricFilter == metricLabel,
                                    onClick = { selectedChartMetricFilter = metricLabel },
                                    label = { Text(metricLabel) }
                                )
                            }
                        }
                    }
                    EvolutionLineChart(
                        entries = filteredMeasurements,
                        meanValue = filteredChartMean
                    )
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Tomas de medicación registradas", fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedPeriodFilter == "TODAY",
                            onClick = { selectedPeriodFilter = "TODAY" },
                            label = { Text("Hoy") }
                        )
                        FilterChip(
                            selected = selectedPeriodFilter == "WEEK",
                            onClick = { selectedPeriodFilter = "WEEK" },
                            label = { Text("Por días (7d)") }
                        )
                        FilterChip(
                            selected = selectedPeriodFilter == "ALL",
                            onClick = { selectedPeriodFilter = "ALL" },
                            label = { Text("Por semanas") }
                        )
                    }
                    if (availableMedFilters.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = selectedMedicationFilter == "ALL",
                                onClick = { selectedMedicationFilter = "ALL" },
                                label = { Text("Todos los medicamentos") }
                            )
                            availableMedFilters.forEach { medName ->
                                FilterChip(
                                    selected = selectedMedicationFilter == medName,
                                    onClick = { selectedMedicationFilter = medName },
                                    label = { Text(medName) }
                                )
                            }
                        }
                    }
                    if (groupedLogs.isEmpty()) {
                        Text(
                            text = "No hay tomas registradas en este filtro.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        groupedLogs.forEach { (groupLabel, logs) ->
                            Text(
                                text = groupLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            logs.forEach { log ->
                                MedicationLogSummaryRow(log = log)
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Historial de recetas médicas (${state.recipeHistory.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (state.recipeHistory.isEmpty()) {
                        Text(
                            text = "Aún no se han adjuntado recetas para este paciente.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "Ordenadas de la más reciente a la más antigua. Toca una receta para ampliarla.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        state.recipeHistory.forEachIndexed { index, recipe ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val badge = if (index == 0) " · Más reciente (vigente)" else ""
                                Text(
                                    text = "${formatDoctorDateTime(recipe.createdAtEpochMs)}$badge",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (index == 0) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (recipe.medicationSummary.isNotBlank()) {
                                    Text(
                                        text = recipe.medicationSummary,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                CapturedPhotoPreview(
                                    photoUri = recipe.photoData,
                                    contentDescription = "Receta del ${formatDoctorDateTime(recipe.createdAtEpochMs)}",
                                    allowFullscreenOnClick = true
                                )
                            }
                        }
                    }
                }
            }
        }
        if (filteredMeasurements.isNotEmpty()) {
            item {
                Text(
                    text = if (selectedChartMetricFilter == "GENERAL") {
                        "Historial de mediciones (General)"
                    } else {
                        "Historial de mediciones · $selectedChartMetricFilter"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        items(filteredMeasurements, key = { it.id }) { m ->
            val measurementLabel = measurementTypeLabelFromUnit(m.unit)
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = measurementLabel,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = m.timestampLabel,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                        if (m.note.isNotBlank()) {
                            Text(m.note, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Text(
                        text = "${m.value} ${m.unit}",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun MedicationLogSummaryRow(log: DoctorMedicationLog) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            text = "${log.medicationName} ${log.dosage}".trim(),
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = buildString {
                append(formatDoctorDateTime(log.takenAtEpochMs))
                if (log.note.isNotBlank()) {
                    append(" · ${log.note}")
                }
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun measurementTypeLabelFromUnit(unit: String): String = when (unit.trim().lowercase()) {
    "mg/dl" -> "Glucosa"
    "mmhg" -> "Presión arterial"
    "lpm", "bpm" -> "Frecuencia cardíaca"
    "%" -> "Saturación SpO₂"
    "kg" -> "Peso corporal"
    else -> "Medición clínica"
}

private fun formatDoctorDateTime(epochMs: Long): String =
    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(epochMs))

private fun formatDoctorDayLabel(epochMs: Long): String =
    SimpleDateFormat("EEEE dd/MM/yyyy", Locale("es", "MX")).format(Date(epochMs))

private fun formatDoctorWeekLabel(epochMs: Long): String {
    val cal = Calendar.getInstance().apply { timeInMillis = epochMs }
    return "Semana ${cal.get(Calendar.WEEK_OF_YEAR)} · ${cal.get(Calendar.YEAR)}"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DoctorSettingsSection(
    themeMode: ThemeMode,
    patientsCount: Int,
    onSetThemeMode: (ThemeMode) -> Unit,
    biometricAvailable: Boolean,
    biometricEnabled: Boolean,
    onToggleBiometric: (Boolean) -> Unit,
    onOpenContact: (() -> Unit)?,
    onLogout: (() -> Unit)?
) {
    var doctorDisplayName by remember { mutableStateOf("") }
    var clinicSpecialty by remember { mutableStateOf("") }
    var profileSaved by remember { mutableStateOf(false) }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text(
                text = "Ajustes del médico",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Datos del médico", fontWeight = FontWeight.Bold)
                    Text(
                        text = "Corrige o actualiza tu nombre visible y especialidad de consulta.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = doctorDisplayName,
                        onValueChange = {
                            doctorDisplayName = it
                            profileSaved = false
                        },
                        label = { Text("Nombre completo") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = clinicSpecialty,
                        onValueChange = {
                            clinicSpecialty = it
                            profileSaved = false
                        },
                        label = { Text("Especialidad o consultorio") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { profileSaved = doctorDisplayName.isNotBlank() },
                        enabled = doctorDisplayName.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Guardar datos del médico")
                    }
                    if (profileSaved) {
                        Text(
                            text = "Datos actualizados para tu sesión actual.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Apariencia", fontWeight = FontWeight.Bold)
                    Text(
                        text = "Elige el tema visual más cómodo para tu jornada.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = themeMode == ThemeMode.SYSTEM,
                            onClick = { onSetThemeMode(ThemeMode.SYSTEM) },
                            label = { Text("Automático") }
                        )
                        FilterChip(
                            selected = themeMode == ThemeMode.LIGHT,
                            onClick = { onSetThemeMode(ThemeMode.LIGHT) },
                            label = { Text("Claro") }
                        )
                        FilterChip(
                            selected = themeMode == ThemeMode.DARK,
                            onClick = { onSetThemeMode(ThemeMode.DARK) },
                            label = { Text("Oscuro") }
                        )
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Inicio de sesión con huella", fontWeight = FontWeight.Bold)
                        Text(
                            text = if (biometricAvailable) {
                                "Habilita el acceso rápido con huella digital desde la pantalla de inicio."
                            } else {
                                "Configura una huella en los ajustes del teléfono para usar esta opción."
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
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Resumen y cuenta", fontWeight = FontWeight.Bold)
                    Text(
                        text = "Pacientes en seguimiento: $patientsCount",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (onOpenContact != null) {
                        OutlinedButton(
                            onClick = onOpenContact,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Enviar mensaje de soporte o contacto")
                        }
                    }
                    if (onLogout != null) {
                        Button(
                            onClick = onLogout,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cerrar sesión")
                        }
                    }
                }
            }
        }
    }
}
