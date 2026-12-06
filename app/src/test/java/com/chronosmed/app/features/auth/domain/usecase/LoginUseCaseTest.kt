package com.chronosmed.app.features.auth.domain.usecase

import com.chronosmed.app.core.session.domain.model.UserRole
import com.chronosmed.app.core.session.domain.model.UserSession
import com.chronosmed.app.features.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginUseCaseTest {

    @Test
    fun `rejects invalid email before calling repository`() = runTest {
        val fakeRepo = FakeAuthRepository()
        val useCase = LoginUseCase(fakeRepo)

        val result = useCase(email = "correo-invalido", password = "password123")

        assertTrue(result.isFailure)
        assertEquals(0, fakeRepo.loginCalls)
    }

    @Test
    fun `rejects password shorter than 8 characters`() = runTest {
        val fakeRepo = FakeAuthRepository()
        val useCase = LoginUseCase(fakeRepo)

        val result = useCase(email = "doc@chronosmed.mx", password = "1234567")

        assertTrue(result.isFailure)
        assertEquals(0, fakeRepo.loginCalls)
    }

    @Test
    fun `delegates trimmed email to repository on valid credentials`() = runTest {
        val fakeRepo = FakeAuthRepository()
        val useCase = LoginUseCase(fakeRepo)

        val result = useCase(email = "  dra.elena@chronosmed.mx  ", password = "securePassword")

        assertTrue(result.isSuccess)
        assertEquals(1, fakeRepo.loginCalls)
        assertEquals("dra.elena@chronosmed.mx", fakeRepo.lastLoginEmail)
        assertEquals(UserRole.DOCTOR, result.getOrNull()?.role)
    }

    private class FakeAuthRepository : AuthRepository {
        private val session = MutableStateFlow<UserSession?>(null)
        var loginCalls: Int = 0
            private set
        var lastLoginEmail: String? = null
            private set

        override fun observeSession(): Flow<UserSession?> = session

        override suspend fun login(email: String, password: String): Result<UserSession> {
            loginCalls++
            lastLoginEmail = email
            val user = UserSession("doc-1", "Dra. Elena", email, UserRole.DOCTOR, "jwt-token")
            session.value = user
            return Result.success(user)
        }

        override suspend fun register(
            fullName: String,
            email: String,
            password: String,
            role: UserRole
        ): Result<UserSession> = Result.failure(UnsupportedOperationException())

        override suspend fun logout(fcmToken: String?): Result<Unit> {
            session.value = null
            return Result.success(Unit)
        }

        override suspend fun registerDeviceToken(fcmToken: String): Result<Unit> = Result.success(Unit)
    }
}
