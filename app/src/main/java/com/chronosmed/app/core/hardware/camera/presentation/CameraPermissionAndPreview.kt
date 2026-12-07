package com.chronosmed.app.core.hardware.camera.presentation

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.chronosmed.app.core.hardware.camera.data.datasource.CameraDataSource

@Composable
fun MedicationCameraPreviewSection(
    cameraDataSource: CameraDataSource,
    isCapturing: Boolean,
    onCaptureClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val activity = remember(context) { context.findActivity() }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionRequestedOnce by remember { mutableStateOf(false) }
    var isPermanentlyDenied by remember { mutableStateOf(false) }
    var cameraBindError by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionRequestedOnce = true
        hasPermission = granted
        if (!granted) {
            val shouldShowRationale = activity?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.CAMERA)
            } ?: false
            isPermanentlyDenied = !shouldShowRationale
        } else {
            isPermanentlyDenied = false
        }
    }

    LaunchedEffect(hasPermission, permissionRequestedOnce) {
        if (!hasPermission && !permissionRequestedOnce) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (!hasPermission) {
        Card(modifier = modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Permiso de cámara requerido",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = if (isPermanentlyDenied) {
                        "El permiso de cámara fue rechazado permanentemente. Habilítalo en Ajustes de la aplicación para tomar evidencia."
                    } else if (permissionRequestedOnce) {
                        "Necesitamos acceso a la cámara para fotografiar tu medicación."
                    } else {
                        "Otorga permiso de cámara para capturar la evidencia fotográfica de tu toma."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                if (isPermanentlyDenied) {
                    Button(
                        onClick = {
                            val intent = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            )
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Abrir Ajustes")
                    }
                } else {
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Conceder permiso de cámara")
                    }
                }
                OutlinedButton(
                    onClick = onCancelClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancelar")
                }
            }
        }
        return
    }

    val previewView = remember(context) { PreviewView(context) }

    DisposableEffect(lifecycleOwner, previewView) {
        cameraDataSource.bindToLifecycle(
            lifecycleOwner = lifecycleOwner,
            previewView = previewView,
            onError = { cameraBindError = it.message ?: "Error al inicializar la cámara." }
        )
        onDispose {
            cameraDataSource.release()
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
        )
        cameraBindError?.let { errorMsg ->
            Text(
                text = errorMsg,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
        Button(
            onClick = onCaptureClick,
            enabled = !isCapturing,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isCapturing) "Capturando..." else "Tomar foto de evidencia")
        }
        OutlinedButton(
            onClick = onCancelClick,
            enabled = !isCapturing,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cerrar cámara")
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
