package com.chronosmed.app.features.auth.presentation

import com.chronosmed.app.core.network.util.ApiFailureException
import com.chronosmed.app.core.session.domain.model.UserRole
import com.chronosmed.app.core.session.domain.model.UserSession
import com.chronosmed.app.core.settings.domain.model.ThemeMode
import com.chronosmed.app.core.settings.domain.repository.ThemeRepository
import com.chronosmed.app.core.settings.domain.usecase.ObserveThemePreferenceUseCase
import com.chronosmed.app.features.auth.domain.repository.AuthRepository
import com.chronosmed.app.features.auth.domain.usecase.LoginUseCase
import com.chronosmed.app.features.auth.domain.usecase.LogoutUseCase
import com.chronosmed.app.features.auth.domain.usecase.ObserveSessionUseCase
import com.chronosmed.app.features.auth.domain.usecase.RegisterAuthDeviceTokenUseCase
import com.chronosmed.app.features.auth.domain.usecase.RegisterUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var authRepository: FakeAuthRepository
    private lateinit var themeRepository: FakeThemeRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        authRepository = FakeAuthRepository()
        themeRepository = FakeThemeRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): AuthViewModel = AuthViewModel(
        observeSessionUseCase = ObserveSessionUseCase(authRepository),
        observeThemePreferenceUseCase = ObserveThemePreferenceUseCase(themeRepository),
        loginUseCase = LoginUseCase(authRepository),
        registerUseCase = RegisterUseCase(authRepository),
        logoutUseCase = LogoutUseCase(authRepository),
        registerAuthDeviceTokenUseCase = RegisterAuthDeviceTokenUseCase(authRepository)
    )

    @Test
    fun init_restoresPersistedSession() = runTest {
        val savedSession = UserSession(
            userId = "u-1",
            fullName = "Dr. Ángel",
            email = "angel@chronosmed.app",
            role = UserRole.DOCTOR,
            accessToken = "jwt-123"
        )
        authRepository.sessionFlow.value = savedSession

        val viewModel = createViewModel()
        val state = viewModel.uiState.value

        assertFalse(state.isCheckingSession)
        assertEquals(savedSession, state.activeSession)
    }

    @Test
    fun submit_showsValidationErrorWhenFieldsAreEmpty() = runTest {
        val viewModel = createViewModel()

        viewModel.onEmailChange("")
        viewModel.onPasswordChange("")
        viewModel.submit()

        val state = viewModel.uiState.value
        assertFalse(state.isSubmitting)
        assertNotNull(state.errorMessage)
        assertNull(state.activeSession)
    }

    @Test
    fun submit_showsUnauthorizedErrorOn401() = runTest {
        authRepository.nextLoginResult = Result.failure(
            ApiFailureException.Unauthorized("Credenciales inválidas.")
        )
        val viewModel = createViewModel()

        viewModel.onEmailChange("paciente@chronosmed.app")
        viewModel.onPasswordChange("wrongpass1")
        viewModel.submit()

        val state = viewModel.uiState.value
        assertFalse(state.isSubmitting)
        assertEquals("Credenciales inválidas.", state.errorMessage)
        assertNull(state.activeSession)
    }

    @Test
    fun submit_logsInSuccessfullyAndPersistsRoleSession() = runTest {
        val pacienteSession = UserSession(
            userId = "u-2",
            fullName = "María López",
            email = "maria@chronosmed.app",
            role = UserRole.PACIENTE,
            accessToken = "jwt-paciente"
        )
        authRepository.nextLoginResult = Result.success(pacienteSession)
        val viewModel = createViewModel()

        viewModel.onEmailChange("maria@chronosmed.app")
        viewModel.onPasswordChange("secret1234")
        viewModel.submit()

        val state = viewModel.uiState.value
        assertFalse(state.isSubmitting)
        assertNull(state.errorMessage)
        assertEquals("", state.password)
        assertEquals(UserRole.PACIENTE, state.activeSession?.role)
    }

    @Test
    fun toggleAuthMode_registersUserWithSelectedRoleAndLogsOutCleanly() = runTest {
        val doctorSession = UserSession(
            userId = "u-3",
            fullName = "Dr. Emmanuel",
            email = "emmanuel@chronosmed.app",
            role = UserRole.DOCTOR,
            accessToken = "jwt-doc"
        )
        authRepository.nextRegisterResult = Result.success(doctorSession)
        val viewModel = createViewModel()

        viewModel.toggleAuthMode()
        assertTrue(viewModel.uiState.value.isRegisterMode)

        viewModel.onFullNameChange("Dr. Emmanuel")
        viewModel.onEmailChange("emmanuel@chronosmed.app")
        viewModel.onPasswordChange("secret1234")
        viewModel.onRoleSelected(UserRole.DOCTOR)
        viewModel.submit()

        assertEquals(UserRole.DOCTOR, viewModel.uiState.value.activeSession?.role)

        viewModel.registerDeviceToken("fcm-abc")
        assertEquals("fcm-abc", authRepository.lastRegisteredToken)

        viewModel.logout("fcm-abc")
        assertEquals("fcm-abc", authRepository.lastLogoutToken)
        assertNull(viewModel.uiState.value.activeSession)
    }

    private class FakeAuthRepository : AuthRepository {
        val sessionFlow = MutableStateFlow<UserSession?>(null)
        var nextLoginResult: Result<UserSession> = Result.failure(IllegalStateException("Unset"))
        var nextRegisterResult: Result<UserSession> = Result.failure(IllegalStateException("Unset"))
        var lastRegisteredToken: String? = null
        var lastLogoutToken: String? = null

        override fun observeSession(): Flow<UserSession?> = sessionFlow

        override suspend fun login(email: String, password: String): Result<UserSession> {
            return nextLoginResult.onSuccess { sessionFlow.value = it }
        }

        override suspend fun register(
            fullName: String,
            email: String,
            password: String,
            role: UserRole
        ): Result<UserSession> {
            return nextRegisterResult.onSuccess { sessionFlow.value = it }
        }

        override suspend fun logout(fcmToken: String?): Result<Unit> {
            lastLogoutToken = fcmToken
            sessionFlow.value = null
            return Result.success(Unit)
        }

        override suspend fun registerDeviceToken(fcmToken: String): Result<Unit> {
            lastRegisteredToken = fcmToken
            return Result.success(Unit)
        }
    }

    private class FakeThemeRepository : ThemeRepository {
        private val flow = MutableStateFlow(ThemeMode.SYSTEM)
        override fun observeThemeMode(): Flow<ThemeMode> = flow
        override suspend fun setThemeMode(mode: ThemeMode) {
            flow.value = mode
        }
    }
}
