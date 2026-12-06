package com.chronosmed.app.core.fcm.data.repository

import com.chronosmed.app.core.fcm.data.remote.api.DeviceTokenApiService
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

class FcmDeviceRepositoryTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var repository: FcmDeviceRepositoryImpl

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
            .create(DeviceTokenApiService::class.java)
        repository = FcmDeviceRepositoryImpl(apiService, json)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun registerAndUnregisterToken_hitDevicesEndpoint() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(200))
        mockWebServer.enqueue(MockResponse().setResponseCode(200))

        val registerResult = repository.registerToken("fcm-token-123")
        val unregisterResult = repository.unregisterToken("fcm-token-123")

        assertTrue(registerResult.isSuccess)
        assertTrue(unregisterResult.isSuccess)

        val firstRequest = mockWebServer.takeRequest()
        assertEquals("POST", firstRequest.method)
        assertEquals("/api/devices", firstRequest.path)
        assertTrue(firstRequest.body.readUtf8().contains("fcm-token-123"))

        val secondRequest = mockWebServer.takeRequest()
        assertEquals("DELETE", secondRequest.method)
        assertEquals("/api/devices?fcmToken=fcm-token-123", secondRequest.path)
    }
}
