package com.chronosmed.app.core.network.util

import com.chronosmed.app.core.network.dto.ApiErrorDto
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.Response

sealed class ApiFailureException(
    override val message: String,
    val httpCode: Int? = null
) : Exception(message) {
    class Unauthorized(message: String) : ApiFailureException(message, 401)
    class Forbidden(message: String) : ApiFailureException(message, 403)
    class HttpError(code: Int, message: String) : ApiFailureException(message, code)
    class NetworkOffline(message: String) : ApiFailureException(message, null)
}

suspend fun <T> safeApiCall(
    json: Json,
    call: suspend () -> Response<T>
): Result<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                Result.success(body)
            } else {
                @Suppress("UNCHECKED_CAST")
                Result.success(Unit as T)
            }
        } else {
            val parsedMessage = response.errorBody()?.string()
                ?.takeIf { it.isNotBlank() }
                ?.let { raw ->
                    runCatching { json.decodeFromString<ApiErrorDto>(raw).message }.getOrNull()
                }
            val code = response.code()
            val error = when (code) {
                401 -> ApiFailureException.Unauthorized(
                    parsedMessage ?: "Tu sesión expiró. Inicia sesión nuevamente."
                )
                403 -> ApiFailureException.Forbidden(
                    parsedMessage ?: "No tienes permisos para realizar esta operación."
                )
                else -> ApiFailureException.HttpError(
                    code = code,
                    message = parsedMessage ?: "Error del servidor (HTTP $code)."
                )
            }
            Result.failure(error)
        }
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (io: IOException) {
        Result.failure(
            ApiFailureException.NetworkOffline(
                "Sin conexión con el servidor. Verifica tus datos o red Wi-Fi."
            )
        )
    } catch (unexpected: Exception) {
        Result.failure(
            ApiFailureException.HttpError(
                code = -1,
                message = unexpected.message ?: "Ocurrió un error inesperado de red."
            )
        )
    }
}
