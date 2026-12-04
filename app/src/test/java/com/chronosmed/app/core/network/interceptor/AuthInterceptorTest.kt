package com.chronosmed.app.core.network.interceptor

import com.chronosmed.app.core.network.util.ApiFailureException
import com.chronosmed.app.core.network.util.safeApiCall
import com.chronosmed.app.core.session.domain.model.UserRole
import com.chronosmed.app.core.session.domain.model.UserSession
import com.chronosmed.app.core.session.domain.repository.SessionManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class AuthInterceptorTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var fakeSessionManager: FakeSessionManager
    private lateinit var okHttpClient: OkHttpClient

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
        fakeSessionManager = FakeSessionManager()
        okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(fakeSessionManager))
            .build()
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `attaches Bearer token header on protected endpoints when session exists`() = runTest {
        fakeSessionManager.saveSession(sampleDoctorSession(token = "jwt-doctor-token-123"))
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody("""{"ok":true}"""))

        val request = Request.Builder()
            .url(mockWebServer.url("/api/patients/records"))
            .get()
            .build()

        okHttpClient.newCall(request).execute().use { response ->
            assertEquals(200, response.code)
        }

        val recorded = mockWebServer.takeRequest()
        assertEquals("Bearer jwt-doctor-token-123", recorded.getHeader("Authorization"))
    }

    @Test
    fun `omits Authorization header and preserves session on public login endpoint`() = runTest {
        fakeSessionManager.saveSession(sampleDoctorSession(token = "existing-jwt"))
        mockWebServer.enqueue(MockResponse().setResponseCode(401).setBody("""{"message":"Credenciales invalidas"}"""))

        val request = Request.Builder()
            .url(mockWebServer.url("/api/auth/login"))
            .get()
            .build()

        okHttpClient.newCall(request).execute().use { response ->
            assertEquals(401, response.code)
        }

        val recorded = mockWebServer.takeRequest()
        assertNull(recorded.getHeader("Authorization"))
        assertEquals("existing-jwt", fakeSessionManager.getAccessToken())
    }

    @Test
    fun `clears stored session automatically when protected endpoint returns HTTP 401`() = runTest {
        fakeSessionManager.saveSession(sampleDoctorSession(token = "expired-jwt"))
        mockWebServer.enqueue(MockResponse().setResponseCode(401).setBody("""{"message":"Token expirado"}"""))

        val request = Request.Builder()
            .url(mockWebServer.url("/api/users/me"))
            .get()
            .build()

        okHttpClient.newCall(request).execute().use { response ->
            assertEquals(401, response.code)
        }

        assertNull(fakeSessionManager.getAccessToken())
        assertEquals(1, fakeSessionManager.clearCalls)
    }

    @Test
    fun `safeApiCall parses serialized ApiErrorDto on HTTP 403 Forbidden`() = runTest {
        val json = Json { ignoreUnknownKeys = true }
        val errorJson = """{"message":"Acceso exclusivo para rol DOCTOR","code":"ROLE_FORBIDDEN"}"""

        val result = safeApiCall(json) {
            Response.error<String>(
                403,
                errorJson.toResponseBody("application/json".toMediaType())
            )
        }

        assertTrue(result.isFailure)
        val exception = result.exceptionOrNull()
        assertTrue(exception is ApiFailureException.Forbidden)
        assertEquals("Acceso exclusivo para rol DOCTOR", exception?.message)
    }

    private fun sampleDoctorSession(token: String) = UserSession(
        userId = "doc-01",
        fullName = "Dr. Angel Tovilla",
        email = "doctor@chronosmed.com",
        role = UserRole.DOCTOR,
        accessToken = token
    )

    private class FakeSessionManager : SessionManager {
        private val state = MutableStateFlow<UserSession?>(null)
        var clearCalls: Int = 0
            private set

        override val sessionFlow: Flow<UserSession?> = state

        override suspend fun getAccessToken(): String? = state.value?.accessToken

        override suspend fun saveSession(session: UserSession) {
            state.value = session
        }

        override suspend fun clearSession() {
            clearCalls++
            state.value = null
        }
    }
}
