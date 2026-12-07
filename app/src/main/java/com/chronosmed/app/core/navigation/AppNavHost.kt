package com.chronosmed.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.chronosmed.app.core.fcm.FcmDeepLinkTarget
import com.chronosmed.app.core.hardware.camera.data.datasource.CameraDataSource
import com.chronosmed.app.core.session.domain.model.UserRole
import com.chronosmed.app.core.session.domain.model.UserSession
import com.chronosmed.app.core.settings.domain.model.ThemeMode
import com.chronosmed.app.features.contact.presentation.ContactRootScreen
import com.chronosmed.app.features.doctor.presentation.DoctorRootScreen
import com.chronosmed.app.features.doctor.presentation.DoctorTab
import com.chronosmed.app.features.doctor.presentation.DoctorViewModel
import com.chronosmed.app.features.patient.presentation.PatientTrackingRootScreen

@Composable
fun AppNavHost(
    session: UserSession?,
    cameraDataSource: CameraDataSource,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onSetThemeMode: (ThemeMode) -> Unit = {},
    biometricAvailable: Boolean = false,
    biometricEnabled: Boolean = false,
    onToggleBiometric: (Boolean) -> Unit = {},
    deepLinkTarget: FcmDeepLinkTarget? = null,
    onDeepLinkConsumed: () -> Unit = {},
    onLogout: (() -> Unit)? = null,
    authContent: @Composable (onAuthenticated: (UserSession) -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val startDestination = when (session?.role) {
        UserRole.DOCTOR -> AppDestination.DOCTOR
        UserRole.PACIENTE -> AppDestination.PATIENT
        null -> AppDestination.AUTH
    }

    LaunchedEffect(session) {
        if (session == null) {
            navController.navigate(AppDestination.AUTH) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(session, deepLinkTarget) {
        if (session == null || deepLinkTarget == null) return@LaunchedEffect
        when (deepLinkTarget) {
            FcmDeepLinkTarget.PatientPlan -> {
                if (session.role == UserRole.PACIENTE) {
                    navController.navigate(AppDestination.PATIENT) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
            is FcmDeepLinkTarget.DoctorEvolution -> {
                if (session.role == UserRole.DOCTOR) {
                    navController.navigate(
                        AppDestination.doctorEvolutionRoute(deepLinkTarget.patientId)
                    ) {
                        launchSingleTop = true
                    }
                }
            }
        }
        onDeepLinkConsumed()
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(AppDestination.AUTH) {
            authContent { authenticatedSession ->
                val targetRoute = when (authenticatedSession.role) {
                    UserRole.DOCTOR -> AppDestination.DOCTOR
                    UserRole.PACIENTE -> AppDestination.PATIENT
                }
                navController.navigate(targetRoute) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }

        composable(AppDestination.DOCTOR) {
            val doctorViewModel: DoctorViewModel = hiltViewModel()
            val doctorState by doctorViewModel.uiState.collectAsStateWithLifecycle()

            DoctorRootScreen(
                state = doctorState,
                onSelectTab = doctorViewModel::selectTab,
                onOpenEvolution = doctorViewModel::openEvolution,
                onStartNewRecord = doctorViewModel::startNewRecord,
                onStartEditRecord = doctorViewModel::startEditRecord,
                onCancelEdit = doctorViewModel::cancelEdit,
                onSaveRecord = doctorViewModel::saveRecord,
                onSetThemeMode = doctorViewModel::setThemeMode,
                biometricAvailable = biometricAvailable,
                biometricEnabled = biometricEnabled,
                onToggleBiometric = onToggleBiometric,
                onOpenContact = { navController.navigate(AppDestination.CONTACT) },
                onLogout = onLogout,
                cameraDataSource = cameraDataSource,
                onOpenRecipeCamera = doctorViewModel::openRecipeCamera,
                onCloseRecipeCamera = doctorViewModel::closeRecipeCamera,
                onCaptureRecipePhoto = doctorViewModel::captureRecipePhoto,
                onOpenShareDialog = doctorViewModel::openShareDialog,
                onDismissShareDialog = doctorViewModel::dismissShareDialog,
                onShareDoctorEmailChange = doctorViewModel::updateShareDoctorEmail,
                onSubmitShareRecord = doctorViewModel::submitShareRecord
            )
        }

        composable(
            route = AppDestination.DOCTOR_EVOLUTION,
            arguments = listOf(
                navArgument(AppDestination.DOCTOR_EVOLUTION_ARG) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val patientId = backStackEntry.arguments?.getString(AppDestination.DOCTOR_EVOLUTION_ARG)
            val doctorViewModel: DoctorViewModel = hiltViewModel()
            val doctorState by doctorViewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(patientId, doctorState.patients) {
                val targetPatient = patientId?.let { id ->
                    doctorState.patients.firstOrNull { it.id == id }
                }
                if (targetPatient != null) {
                    doctorViewModel.openEvolution(targetPatient)
                } else {
                    doctorViewModel.selectTab(DoctorTab.EVOLUTION)
                }
            }

            DoctorRootScreen(
                state = doctorState,
                onSelectTab = doctorViewModel::selectTab,
                onOpenEvolution = doctorViewModel::openEvolution,
                onStartNewRecord = doctorViewModel::startNewRecord,
                onStartEditRecord = doctorViewModel::startEditRecord,
                onCancelEdit = doctorViewModel::cancelEdit,
                onSaveRecord = doctorViewModel::saveRecord,
                onSetThemeMode = doctorViewModel::setThemeMode,
                biometricAvailable = biometricAvailable,
                biometricEnabled = biometricEnabled,
                onToggleBiometric = onToggleBiometric,
                onOpenContact = { navController.navigate(AppDestination.CONTACT) },
                onLogout = onLogout,
                cameraDataSource = cameraDataSource,
                onOpenRecipeCamera = doctorViewModel::openRecipeCamera,
                onCloseRecipeCamera = doctorViewModel::closeRecipeCamera,
                onCaptureRecipePhoto = doctorViewModel::captureRecipePhoto,
                onOpenShareDialog = doctorViewModel::openShareDialog,
                onDismissShareDialog = doctorViewModel::dismissShareDialog,
                onShareDoctorEmailChange = doctorViewModel::updateShareDoctorEmail,
                onSubmitShareRecord = doctorViewModel::submitShareRecord
            )
        }

        composable(AppDestination.PATIENT) {
            PatientTrackingRootScreen(
                cameraDataSource = cameraDataSource,
                themeMode = themeMode,
                onSetThemeMode = onSetThemeMode,
                biometricAvailable = biometricAvailable,
                biometricEnabled = biometricEnabled,
                onToggleBiometric = onToggleBiometric,
                patientName = session?.fullName,
                patientEmail = session?.email,
                onOpenContact = { navController.navigate(AppDestination.CONTACT) },
                onLogout = onLogout
            )
        }

        composable(AppDestination.CONTACT) {
            ContactRootScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
