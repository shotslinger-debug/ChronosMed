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

class RegisterUseCaseTest {

    @Test
    fun `rejects blank full name`() = runTest {
        val fakeRepo = FakeAuthRepository()
        val useCase = RegisterUseCase(fakeRepo)

        val result = useCase(
            fullName = "  ",
            email = "paciente@chronosmed.mx",
            password = "password123",
            role = UserRole.PACIENTE
        )

        assertTrue(result.isFailure)
        assertEquals(0, fakeRepo.registerCalls)
    }

    @Test
    fun `registers user with trimmed fields and selected role`() = runTest {
        val fakeRepo = FakeAuthRepository()
        val useCase = RegisterUseCase(fakeRepo)

        val result = useCase(
            fullName = "  Roberto Méndez  ",
            email = "  roberto@chronosmed.mx ",
            password = "password123",
            role = UserRole.PACIENTE
        )

        assertTrue(result.isSuccess)
        assertEquals(1, fakeRepo.registerCalls)
        assertEquals("Roberto Méndez", result.getOrNull()?.fullName)
        assertEquals(UserRole.PACIENTE, result.getOrNull()?.role)
    }

    private class FakeAuthRepository : AuthRepository {
        private val session = MutableStateFlow<UserSession?>(null)
        var registerCalls: Int = 0
            private set

        override fun observeSession(): Flow<UserSession?> = session

        override suspend fun login(email: String, password: String): Result<UserSession> =
            Result.failure(UnsupportedOperationException())

        override suspend fun register(
            fullName: String,
            email: String,
            password: String,
            role: UserRole
        ): Result<UserSession> {
            registerCalls++
            val user = UserSession("usr-2", fullName, email, role, "jwt-register")
            session.value = user
            return Result.success(user)
        }

        override suspend fun logout(fcmToken: String?): Result<Unit> = Result.success(Unit)

        override suspend fun registerDeviceToken(fcmToken: String): Result<Unit> = Result.success(Unit)
    }
}
