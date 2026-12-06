package com.chronosmed.app.features.contact.domain.usecase

import com.chronosmed.app.features.contact.data.remote.api.ContactApiService
import com.chronosmed.app.features.contact.data.repository.RemoteContactRepositoryImpl
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class SendContactMessageUseCaseTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var useCase: SendContactMessageUseCase

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        explicitNulls = false
    }

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
        val apiService = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ContactApiService::class.java)
        val repository = RemoteContactRepositoryImpl(apiService, json)
        useCase = SendContactMessageUseCase(repository)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun invoke_failsValidationWhenSubjectOrMessageIsBlank() = runTest {
        assertTrue(useCase("", "Hola").isFailure)
        assertTrue(useCase("Consulta", "   ").isFailure)
        assertEquals(0, mockWebServer.requestCount)
    }

    @Test
    fun invoke_sendsTrimmedMessageToApiContactAndSucceeds() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(201))

        val result = useCase("  Duda dosis  ", "  ¿Puedo tomarla después?  ")

        assertTrue(result.isSuccess)
        val request = mockWebServer.takeRequest()
        assertEquals("/api/contact", request.path)
        assertEquals("POST", request.method)
        assertTrue(request.body.readUtf8().contains("Duda dosis"))
    }
}
