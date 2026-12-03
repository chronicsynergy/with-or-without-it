package com.chronicsynergy.withorwithoutit.data

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import java.io.IOException
import java.net.URL
import javax.net.ssl.HttpsURLConnection

sealed interface SimValidationResult {
    data object Valid : SimValidationResult
    data class InvalidKey(val message: String) : SimValidationResult
    data class NetworkError(val message: String) : SimValidationResult
}

interface GeminiKeyValidator {
    suspend fun validateKey(apiKey: String): SimValidationResult
}

class HttpsGeminiKeyValidator(
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val endpointUrl: String = GEMINI_MODELS_ENDPOINT,
) : GeminiKeyValidator {

    private val lenientJson = Json { ignoreUnknownKeys = true }

    override suspend fun validateKey(apiKey: String): SimValidationResult = withContext(ioDispatcher) {
        val trimmed = apiKey.trim()
        if (trimmed.isEmpty()) {
            return@withContext SimValidationResult.InvalidKey("ENTER SIM KEY BEFORE VALIDATING")
        }

        var connection: HttpsURLConnection? = null
        try {
            val url = URL(endpointUrl)
            connection = (url.openConnection() as HttpsURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                useCaches = false
                setRequestProperty("x-goog-api-key", trimmed)
                setRequestProperty("Accept", "application/json")
            }

            val code = connection.responseCode
            when (code) {
                in 200..299 -> {
                    val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val root = lenientJson.parseToJsonElement(body).jsonObject
                    val models = root["models"]?.jsonArray
                    if (models != null) {
                        SimValidationResult.Valid
                    } else {
                        SimValidationResult.InvalidKey("UNEXPECTED CLOUD RESPONSE")
                    }
                }
                400, 401, 403 -> {
                    SimValidationResult.InvalidKey("SIM KEY REJECTED BY NETWORK (HTTP $code)")
                }
                else -> {
                    SimValidationResult.NetworkError("CLOUD GATEWAY UNAVAILABLE (HTTP $code)")
                }
            }
        } catch (_: IOException) {
            SimValidationResult.NetworkError("NETWORK UNREACHABLE — CHECK CONNECTION")
        } catch (_: Exception) {
            SimValidationResult.InvalidKey("SIM KEY VALIDATION FAILED")
        } finally {
            connection?.disconnect()
        }
    }

    companion object {
        const val GEMINI_MODELS_ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models?pageSize=1"
        private const val TIMEOUT_MS = 10_000
    }
}
