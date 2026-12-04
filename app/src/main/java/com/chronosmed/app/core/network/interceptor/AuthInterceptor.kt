package com.chronosmed.app.core.network.interceptor

import com.chronosmed.app.core.session.domain.repository.SessionManager
import java.net.HttpURLConnection
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

@Singleton
class AuthInterceptor @Inject constructor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val encodedPath = originalRequest.url.encodedPath
        val isPublicAuthEndpoint = PUBLIC_AUTH_SUFFIXES.any { suffix ->
            encodedPath.endsWith(suffix, ignoreCase = true)
        }

        val outgoingRequest = if (
            !isPublicAuthEndpoint &&
            originalRequest.header(HEADER_AUTHORIZATION) == null
        ) {
            val token = runBlocking { sessionManager.getAccessToken() }
            if (!token.isNullOrBlank()) {
                originalRequest.newBuilder()
                    .header(HEADER_AUTHORIZATION, "$BEARER_PREFIX$token")
                    .build()
            } else {
                originalRequest
            }
        } else {
            originalRequest
        }

        val response = chain.proceed(outgoingRequest)

        if (!isPublicAuthEndpoint && response.code == HttpURLConnection.HTTP_UNAUTHORIZED) {
            runBlocking { sessionManager.clearSession() }
        }

        return response
    }

    private companion object {
        const val HEADER_AUTHORIZATION = "Authorization"
        const val BEARER_PREFIX = "Bearer "
        val PUBLIC_AUTH_SUFFIXES = listOf(
            "/api/auth/login",
            "/api/auth/register"
        )
    }
}
