package com.chronosmed.app.features.contact.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ContactRootScreen(
    contactEmail: String = "soporte@chronosmed.app",
    contactPhone: String = "+529611234567",
    onBack: (() -> Unit)? = null,
    viewModel: ContactViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ContactScreen(
        state = state,
        onSubjectChange = viewModel::updateSubject,
        onMessageChange = viewModel::updateMessage,
        onSendClick = viewModel::sendMessage,
        onEmailClick = {
            if (!SafeContactIntents.openEmail(context, contactEmail)) {
                viewModel.reportIntentUnavailable("correo electrónico")
            } else {
                viewModel.clearIntentWarning()
            }
        },
        onPhoneClick = {
            if (!SafeContactIntents.openPhone(context, contactPhone)) {
                viewModel.reportIntentUnavailable("teléfono")
            } else {
                viewModel.clearIntentWarning()
            }
        },
        onWhatsAppClick = {
            if (!SafeContactIntents.openWhatsApp(context, contactPhone)) {
                viewModel.reportIntentUnavailable("WhatsApp")
            } else {
                viewModel.clearIntentWarning()
            }
        },
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactScreen(
    state: ContactUiState,
    onSubjectChange: (String) -> Unit,
    onMessageChange: (String) -> Unit,
    onSendClick: () -> Unit,
    onEmailClick: () -> Unit,
    onPhoneClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ChronosMed · Contáctame") },
                navigationIcon = {
                    if (onBack != null) {
                        TextButton(onClick = onBack) {
                            Text(
                                text = "Volver",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            state.successMessage?.let { success ->
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = success,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            state.errorMessage?.let { error ->
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        OutlinedButton(onClick = onSendClick, enabled = !state.isSending) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            state.intentWarning?.let { warning ->
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = warning,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Enviar mensaje directo",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    OutlinedTextField(
                        value = state.subject,
                        onValueChange = onSubjectChange,
                        label = { Text("Asunto") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = state.message,
                        onValueChange = onMessageChange,
                        label = { Text("Mensaje") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = onSendClick,
                        enabled = !state.isSending,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (state.isSending) {
                            CircularProgressIndicator()
                        } else {
                            Text("Enviar mensaje")
                        }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Canales rápidos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedButton(onClick = onEmailClick, modifier = Modifier.fillMaxWidth()) {
                        Text("Enviar correo")
                    }
                    OutlinedButton(onClick = onPhoneClick, modifier = Modifier.fillMaxWidth()) {
                        Text("Llamar por teléfono")
                    }
                    OutlinedButton(onClick = onWhatsAppClick, modifier = Modifier.fillMaxWidth()) {
                        Text("Escribir por WhatsApp")
                    }
                }
            }
        }
    }
}
