package com.chronosmed.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chronosmed.app.core.fcm.FcmDeepLinkParser
import com.chronosmed.app.core.fcm.FcmDeepLinkTarget
import com.chronosmed.app.core.fcm.presentation.NotificationPermissionEffect
import com.chronosmed.app.core.hardware.biometric.presentation.BiometricPromptHelper
import com.chronosmed.app.core.hardware.biometric.presentation.BiometricViewModel
import com.chronosmed.app.core.hardware.camera.data.datasource.CameraDataSource
import com.chronosmed.app.core.navigation.AppNavHost
import com.chronosmed.app.core.settings.presentation.ThemePreferenceViewModel
import com.chronosmed.app.features.auth.presentation.AuthRootScreen
import com.chronosmed.app.features.auth.presentation.AuthViewModel
import com.chronosmed.app.ui.theme.ChronosMedTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var cameraDataSource: CameraDataSource

    private var pendingDeepLink by mutableStateOf<FcmDeepLinkTarget?>(null)
    private var cachedFcmToken by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingDeepLink = FcmDeepLinkParser.fromIntent(intent)
        enableEdgeToEdge()
        setContent {
            val authViewModel: AuthViewModel = hiltViewModel()
            val themePreferenceViewModel: ThemePreferenceViewModel = hiltViewModel()
            val biometricViewModel: BiometricViewModel = hiltViewModel()
            val authState by authViewModel.uiState.collectAsStateWithLifecycle()
            val biometricState by biometricViewModel.uiState.collectAsStateWithLifecycle()
            val biometricAvailable = remember { BiometricPromptHelper.canAuthenticate(this@MainActivity) }

            LaunchedEffect(authState.activeSession?.userId) {
                if (authState.activeSession != null) {
                    fetchFcmTokenSafely { token ->
                        cachedFcmToken = token
                        authViewModel.registerDeviceToken(token)
                    }
                }
            }

            ChronosMedTheme(themeMode = authState.themeMode) {
                if (authState.isCheckingSession) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    if (authState.activeSession != null) {
                        NotificationPermissionEffect()
                    }
                    AppNavHost(
                        session = authState.activeSession,
                        cameraDataSource = cameraDataSource,
                        themeMode = authState.themeMode,
                        onSetThemeMode = themePreferenceViewModel::setThemeMode,
                        biometricAvailable = biometricAvailable,
                        biometricEnabled = biometricState.unlockState.isEnabled,
                        onToggleBiometric = { enabled ->
                            if (enabled && biometricAvailable) {
                                BiometricPromptHelper.authenticate(
                                    activity = this@MainActivity,
                                    title = "Activar inicio con huella",
                                    subtitle = "Confirma tu huella para habilitar el acceso rápido en ChronosMed",
                                    onSuccess = {
                                        biometricViewModel.setBiometricEnabled(
                                            enabled = true,
                                            activeSession = authState.activeSession
                                        )
                                    },
                                    onError = { err -> biometricViewModel.reportError(err) }
                                )
                            } else {
                                biometricViewModel.setBiometricEnabled(
                                    enabled = false,
                                    activeSession = authState.activeSession
                                )
                            }
                        },
                        deepLinkTarget = pendingDeepLink,
                        onDeepLinkConsumed = { pendingDeepLink = null },
                        onLogout = { authViewModel.logout(cachedFcmToken) },
                        authContent = {
                            AuthRootScreen(
                                state = authState,
                                onFullNameChange = authViewModel::onFullNameChange,
                                onEmailChange = authViewModel::onEmailChange,
                                onPasswordChange = authViewModel::onPasswordChange,
                                onRoleSelected = authViewModel::onRoleSelected,
                                onToggleMode = authViewModel::toggleAuthMode,
                                onSubmit = authViewModel::submit,
                                showBiometricLogin = biometricAvailable &&
                                    biometricState.unlockState.hasSavedSession,
                                biometricSavedEmail = biometricState.unlockState.savedEmail,
                                biometricErrorMessage = biometricState.statusMessage,
                                onBiometricLoginClick = {
                                    BiometricPromptHelper.authenticate(
                                        activity = this@MainActivity,
                                        onSuccess = {
                                            biometricViewModel.restoreBiometricSession(
                                                onError = { err -> biometricViewModel.reportError(err) }
                                            )
                                        },
                                        onError = { err -> biometricViewModel.reportError(err) }
                                    )
                                }
                            )
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingDeepLink = FcmDeepLinkParser.fromIntent(intent)
    }

    private fun fetchFcmTokenSafely(onToken: (String) -> Unit) {
        runCatching {
            if (FirebaseApp.getApps(this).isEmpty()) return
            FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                if (!token.isNullOrBlank()) {
                    onToken(token)
                }
            }
        }
    }
}
