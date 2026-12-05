/**
 * Firebase BoM `35.2.0` (`firebase-ai:18.2.0`, `firebase-appcheck-playintegrity:20.1.0`,
 * `firebase-appcheck-debug:20.1.0`, `firebase-firestore:27.2.0`, `firebase-config:24.0.1`)
 * runtime bootstrap, `SysMirrorAiGateway`, `SysMirrorRemoteConfigSource`, write-only `ai_reports`
 * `SysMirrorReportSink`, and `65% / 20% / 15%` selective-amnesia context slicer (`ENG-M3`, `INV-04`).
 *
 * Attribution:
 * - Google Firebase Android SDK (`com.google.firebase:firebase-bom:35.2.0` — `firebase-ai:18.2.0`,
 *   `firebase-appcheck-playintegrity:20.1.0`, `firebase-appcheck-debug:20.1.0`,
 *   `firebase-firestore:27.2.0`, `firebase-config:24.0.1`):
 *   Copyright (C) Google LLC, Apache License 2.0
 *   (`https://github.com/firebase/firebase-android-sdk`).
 * - JetBrains Kotlinx Coroutines (`1.11.0`) & Serialization (`1.13.0`):
 *   Copyright (C) JetBrains s.r.o., Apache License 2.0.
 */
@file:OptIn(com.google.firebase.ai.type.PublicPreviewAPI::class)

package com.chronicsynergy.withorwithoutit.terminal

import android.content.Context
import com.chronicsynergy.withorwithoutit.BuildConfig
import com.chronicsynergy.withorwithoutit.data.NetworkStatusProvider
import com.google.android.gms.tasks.Task
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.firestore.firestore
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.IOException
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.random.Random

/**
 * Installs Firebase App Check (`DebugAppCheckProviderFactory` for debug builds;
 * `PlayIntegrityAppCheckProviderFactory` for release builds) only when a default `FirebaseApp` is
 * present (i.e. `app/google-services.json` was supplied at build time).
 */
object FirebaseRuntimeBootstrap {
    fun isFirebaseConfigured(context: Context): Boolean = runCatching {
        FirebaseApp.getApps(context.applicationContext).isNotEmpty()
    }.getOrDefault(false)

    fun installAppCheckIfConfigured(
        context: Context,
        isDebugBuild: Boolean,
    ): Boolean {
        val appContext = context.applicationContext
        if (!isFirebaseConfigured(appContext)) return false
        return runCatching {
            val providerFactory = if (isDebugBuild) {
                DebugAppCheckProviderFactory.getInstance()
            } else {
                PlayIntegrityAppCheckProviderFactory.getInstance()
            }
            Firebase.appCheck.installAppCheckProviderFactory(providerFactory)
            true
        }.getOrDefault(false)
    }
}

private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { cont ->
    addOnCompleteListener { completed ->
        if (!cont.isActive) return@addOnCompleteListener
        val exception = completed.exception
        if (exception != null) {
            cont.resumeWithException(exception)
        } else if (completed.isCanceled) {
            cont.cancel()
        } else {
            cont.resume(completed.result)
        }
    }
}

data class TerminalTurn(
    val userInput: String,
    val modelReply: String,
)

enum class ContextAmnesiaMode {
    Nominal,
    FollowUpDrop,
    TotalBlank,
}

data class SelectiveAmnesiaSlice(
    val mode: ContextAmnesiaMode,
    val turns: List<TerminalTurn>,
)

/**
 * Slices up to `10` RAM turns using injectable [Random]:
 * - `65%` `[0.00, 0.65)`: Nominal (`4..8` most recent turns)
 * - `20%` `[0.65, 0.85)`: Follow-Up Drop (drops latest `1..2` turns when `>= 2` turns exist)
 * - `15%` `[0.85, 1.00)`: Total Blank (`0` turns)
 */
fun sliceSelectiveAmnesiaHistory(
    ramHistory: List<TerminalTurn>,
    random: Random = Random.Default,
): SelectiveAmnesiaSlice {
    val roll = random.nextDouble()
    return when {
        roll < 0.65 -> {
            val windowSize = random.nextInt(from = 4, until = 9)
            SelectiveAmnesiaSlice(
                mode = ContextAmnesiaMode.Nominal,
                turns = ramHistory.takeLast(windowSize),
            )
        }

        roll < 0.85 -> {
            val sliced = if (ramHistory.size >= 2) {
                val maxDrop = minOf(2, ramHistory.size - 1)
                val dropCount = random.nextInt(from = 1, until = 3).coerceAtMost(maxDrop)
                ramHistory.dropLast(dropCount)
            } else {
                ramHistory
            }
            SelectiveAmnesiaSlice(
                mode = ContextAmnesiaMode.FollowUpDrop,
                turns = sliced,
            )
        }

        else -> {
            SelectiveAmnesiaSlice(
                mode = ContextAmnesiaMode.TotalBlank,
                turns = emptyList(),
            )
        }
    }
}

fun formatTurnsForDotpromptHistory(turns: List<TerminalTurn>): String {
    if (turns.isEmpty()) return ""
    return turns.joinToString(separator = "\n") { turn ->
        "operator: ${turn.userInput}\nsys: ${turn.modelReply}"
    }
}

data class SysMirrorPromptRequest(
    val templateId: String,
    val inputs: Map<String, String>,
    val isRootMode: Boolean = false,
    val customApiKey: String? = null,
    val rootSystemPrompt: String? = null,
) {
    val osTelemetryJson: String
        get() = inputs[KEY_OS_TELEMETRY].orEmpty()

    val historyText: String
        get() = inputs[KEY_HISTORY].orEmpty()

    val userInput: String
        get() = inputs[KEY_USER_INPUT].orEmpty()

    companion object {
        const val KEY_OS_TELEMETRY: String = "os_telemetry"
        const val KEY_HISTORY: String = "history"
        const val KEY_USER_INPUT: String = "user_input"
    }
}

sealed interface SysMirrorGatewayResult {
    val templateId: String
    data class Success(val replyText: String, override val templateId: String) : SysMirrorGatewayResult
    data class Unavailable(val fallbackText: String, override val templateId: String) : SysMirrorGatewayResult
}

interface SysMirrorAiGateway {
    suspend fun generateReply(request: SysMirrorPromptRequest): SysMirrorGatewayResult
}

class DefaultSysMirrorAiGateway(
    context: Context,
    private val networkStatusProvider: NetworkStatusProvider,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val customGeminiEndpointUrl: String = CUSTOM_GEMINI_GENERATE_ENDPOINT,
) : SysMirrorAiGateway {

    private val appContext = context.applicationContext
    private val lenientJson = Json { ignoreUnknownKeys = true }

    override suspend fun generateReply(request: SysMirrorPromptRequest): SysMirrorGatewayResult =
        withContext(ioDispatcher) {
            if (!networkStatusProvider.refreshOnlineStatus()) {
                return@withContext SysMirrorGatewayResult.Unavailable(
                    fallbackText = "[link_down] carrier_signal=0; stdout relay offline.",
                    templateId = request.templateId,
                )
            }

            val customKey = request.customApiKey?.trim()
            if (request.isRootMode && !customKey.isNullOrEmpty()) {
                return@withContext executeCustomKeyRootCall(
                    apiKey = customKey,
                    request = request,
                )
            }

            if (!FirebaseRuntimeBootstrap.isFirebaseConfigured(appContext)) {
                return@withContext SysMirrorGatewayResult.Unavailable(
                    fallbackText = deterministicUnconfiguredReply(request.templateId),
                    templateId = request.templateId,
                )
            }

            try {
                val model = Firebase.ai(
                    backend = GenerativeBackend.googleAI(),
                    useLimitedUseAppCheckTokens = true,
                ).templateGenerativeModel()
                val response = model.generateContent(
                    request.templateId,
                    request.inputs,
                )
                val reply = response.text?.trim().orEmpty()
                if (reply.isNotEmpty()) {
                    SysMirrorGatewayResult.Success(replyText = reply, templateId = request.templateId)
                } else {
                    SysMirrorGatewayResult.Unavailable(
                        fallbackText = "[stdout] empty relay frame (${request.templateId}).",
                        templateId = request.templateId,
                    )
                }
            } catch (_: Exception) {
                SysMirrorGatewayResult.Unavailable(
                    fallbackText = deterministicUnconfiguredReply(request.templateId),
                    templateId = request.templateId,
                )
            }
        }

    private fun executeCustomKeyRootCall(
        apiKey: String,
        request: SysMirrorPromptRequest,
    ): SysMirrorGatewayResult {
        var connection: HttpsURLConnection? = null
        return try {
            val systemText = buildString {
                val prompt = request.rootSystemPrompt?.trim().orEmpty()
                if (prompt.isNotEmpty()) {
                    append(prompt)
                    append("\n")
                }
                append("os_telemetry=")
                append(request.osTelemetryJson)
            }
            val userPayload = buildString {
                if (request.historyText.isNotEmpty()) {
                    append(request.historyText)
                    append("\n")
                }
                append("operator: ")
                append(request.userInput)
            }
            val requestBody = buildJsonObject {
                put(
                    "systemInstruction",
                    buildJsonObject {
                        put(
                            "parts",
                            buildJsonArray {
                                add(buildJsonObject { put("text", JsonPrimitive(systemText)) })
                            },
                        )
                    },
                )
                put(
                    "contents",
                    buildJsonArray {
                        add(
                            buildJsonObject {
                                put("role", JsonPrimitive("user"))
                                put(
                                    "parts",
                                    buildJsonArray {
                                        add(buildJsonObject { put("text", JsonPrimitive(userPayload)) })
                                    },
                                )
                            },
                        )
                    },
                )
            }.toString()

            connection = (URL(customGeminiEndpointUrl).openConnection() as HttpsURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                useCaches = false
                setRequestProperty("x-goog-api-key", apiKey)
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
            }
            connection.outputStream.bufferedWriter(Charsets.UTF_8).use { writer ->
                writer.write(requestBody)
            }

            val code = connection.responseCode
            if (code in 200..299) {
                val raw = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val root = lenientJson.parseToJsonElement(raw).jsonObject
                val firstCandidate = root["candidates"]?.jsonArray?.firstOrNull() as? JsonObject
                val content = firstCandidate?.get("content") as? JsonObject
                val firstPart = content?.get("parts")?.jsonArray?.firstOrNull() as? JsonObject
                val text = firstPart?.get("text")?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                if (text.isNotEmpty()) {
                    SysMirrorGatewayResult.Success(replyText = text, templateId = ROOT_CUSTOM_TEMPLATE_ID)
                } else {
                    SysMirrorGatewayResult.Unavailable(
                        fallbackText = "[root#] empty upstream response.",
                        templateId = ROOT_CUSTOM_TEMPLATE_ID,
                    )
                }
            } else {
                SysMirrorGatewayResult.Unavailable(
                    fallbackText = "[root#] upstream relay returned HTTP $code.",
                    templateId = ROOT_CUSTOM_TEMPLATE_ID,
                )
            }
        } catch (_: IOException) {
            SysMirrorGatewayResult.Unavailable(
                fallbackText = "[root#] upstream relay unreachable.",
                templateId = ROOT_CUSTOM_TEMPLATE_ID,
            )
        } catch (_: Exception) {
            SysMirrorGatewayResult.Unavailable(
                fallbackText = "[root#] upstream relay fault.",
                templateId = ROOT_CUSTOM_TEMPLATE_ID,
            )
        } finally {
            connection?.disconnect()
        }
    }

    private fun deterministicUnconfiguredReply(templateId: String): String = when (templateId) {
        CompiledSysMirrorScript.TEMPLATE_SPADE -> "[spade] compliance logged; channel standing by."
        CompiledSysMirrorScript.TEMPLATE_CLUB -> "[club] signal drift detected; buffer unstable."
        CompiledSysMirrorScript.TEMPLATE_DIAMOND -> "[diamond] frame indexed; symmetry nominal."
        CompiledSysMirrorScript.TEMPLATE_HEART -> "[heart] yield acknowledged; pulse steady."
        else -> "[m1rro8] stdout relay awaiting cloud attestation."
    }

    companion object {
        const val ROOT_CUSTOM_TEMPLATE_ID: String = "custom-root-session"
        const val CUSTOM_GEMINI_GENERATE_ENDPOINT: String =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"
        private const val TIMEOUT_MS: Int = 15_000
    }
}

fun interface SysMirrorRemoteConfigSource {
    suspend fun fetchLiveOverridesJson(): String?
}

class FirebaseSysMirrorRemoteConfigSource(
    context: Context,
    private val isDebugBuild: Boolean = BuildConfig.DEBUG,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : SysMirrorRemoteConfigSource {

    private val appContext = context.applicationContext

    override suspend fun fetchLiveOverridesJson(): String? = withContext(ioDispatcher) {
        if (!FirebaseRuntimeBootstrap.isFirebaseConfigured(appContext)) return@withContext null
        runCatching {
            val remoteConfig = Firebase.remoteConfig
            val settings = remoteConfigSettings {
                minimumFetchIntervalInSeconds = if (isDebugBuild) 60L else 3_600L
            }
            remoteConfig.setConfigSettingsAsync(settings).awaitResult()
            runCatching { remoteConfig.fetchAndActivate().awaitResult() }
            remoteConfig.getString(PARAM_SYS_MIRROR_LIVE_OVERRIDES).takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    companion object {
        const val PARAM_SYS_MIRROR_LIVE_OVERRIDES: String = "sys_mirror_live_overrides"
    }
}

/**
 * Strictly anonymized moderation report payload (`0` PII, `0` device IDs, `quarantinedOutput <= 4000`
 * chars) written to Firestore collection `ai_reports`.
 */
data class AiModerationReportPayload(
    val createdAtEpochMs: Long,
    val templateId: String,
    val quarantinedOutput: String,
    val reasonCode: String,
    val appVersion: String = BuildConfig.VERSION_NAME,
) {
    val boundedOutput: String
        get() = quarantinedOutput.take(MAX_QUARANTINED_OUTPUT_CHARS)

    fun toFirestoreMap(): Map<String, Any> = mapOf(
        FIELD_CREATED_AT_EPOCH_MS to createdAtEpochMs,
        FIELD_TEMPLATE_ID to templateId,
        FIELD_QUARANTINED_OUTPUT to boundedOutput,
        FIELD_REASON_CODE to reasonCode,
        FIELD_APP_VERSION to appVersion,
    )

    companion object {
        const val COLLECTION_AI_REPORTS: String = "ai_reports"
        const val MAX_QUARANTINED_OUTPUT_CHARS: Int = 4_000
        const val FIELD_CREATED_AT_EPOCH_MS: String = "createdAtEpochMs"
        const val FIELD_TEMPLATE_ID: String = "templateId"
        const val FIELD_QUARANTINED_OUTPUT: String = "quarantinedOutput"
        const val FIELD_REASON_CODE: String = "reasonCode"
        const val FIELD_APP_VERSION: String = "appVersion"
    }
}

fun interface SysMirrorReportSink {
    suspend fun submitReport(payload: AiModerationReportPayload): Boolean
}

class FirebaseFirestoreReportSink(
    context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : SysMirrorReportSink {

    private val appContext = context.applicationContext

    override suspend fun submitReport(payload: AiModerationReportPayload): Boolean =
        withContext(ioDispatcher) {
            if (!FirebaseRuntimeBootstrap.isFirebaseConfigured(appContext)) return@withContext false
            runCatching {
                Firebase.firestore
                    .collection(AiModerationReportPayload.COLLECTION_AI_REPORTS)
                    .add(payload.toFirestoreMap())
                    .awaitResult()
                true
            }.getOrDefault(false)
        }
}
