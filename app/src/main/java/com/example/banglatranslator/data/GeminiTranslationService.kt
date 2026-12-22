package com.example.banglatranslator.data

import android.util.Log
import com.example.banglatranslator.BuildConfig
import com.example.banglatranslator.data.ai.AiFallbackReason
import com.example.banglatranslator.data.ai.AiOrchestrator
import com.example.banglatranslator.data.ai.AiProviderKind
import com.example.banglatranslator.data.ai.AiTelemetryEvent
import com.example.banglatranslator.model.TargetLanguage
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.model.TranslationResult
import com.google.android.gms.tasks.Tasks
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Keyless translation worker client.
 * Routes live requests strictly to the authenticated server endpoint (`TRANSLATION_ENDPOINT_URL`)
 * and falls back deterministically to the local linguistic engine whenever unconfigured or unavailable.
 * Carries NO Gemini API key in the Android APK or BuildConfig.
 */
object GeminiTranslationService {

    private const val TAG = "GeminiTranslationService"
    private const val MAX_INPUT_LENGTH = 5000
    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    private val defaultClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    internal var endpointUrlOverride: (() -> String)? = null
    internal var httpClientOverride: OkHttpClient? = null
    internal var authTokenOverride: (() -> String?)? = null
    internal var appCheckTokenOverride: (() -> String?)? = null

    private fun readEndpointUrl(): String {
        val raw = endpointUrlOverride?.invoke() ?: try {
            BuildConfig.TRANSLATION_ENDPOINT_URL
        } catch (_: Throwable) {
            ""
        }
        return AiOrchestrator.normalizeEndpointUrl(raw)
    }

    fun isEndpointConfigured(): Boolean =
        AiOrchestrator.validateTrustedTranslationEndpoint(readEndpointUrl()) == null

    private fun fetchAppCheckToken(): String? {
        appCheckTokenOverride?.let { return it()?.takeIf { tok -> tok.isNotBlank() } }
        return runCatching {
            Tasks.await(Firebase.appCheck.getAppCheckToken(false), 5, TimeUnit.SECONDS)?.token
        }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    private fun fetchOptionalIdToken(): String? {
        authTokenOverride?.let { return it()?.takeIf { tok -> tok.isNotBlank() } }
        return runCatching {
            val user = Firebase.auth.currentUser ?: return null
            Tasks.await(user.getIdToken(false), 5, TimeUnit.SECONDS)?.token
        }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    suspend fun translate(
        banglaText: String,
        targetLanguage: TargetLanguage,
        tone: Tone,
        isBanglaToTarget: Boolean = true,
        sourceLanguage: TargetLanguage = if (isBanglaToTarget) TargetLanguage.BANGLA else targetLanguage,
        isClassicBanglaLayout: Boolean = false
    ): TranslationResult = withContext(Dispatchers.IO) {
        val startMs = System.currentTimeMillis()
        val trimmed = banglaText.trim()
        val effectiveTarget = if (targetLanguage == TargetLanguage.AUTO_DETECT) {
            TargetLanguage.ENGLISH_US
        } else {
            targetLanguage
        }
        val banglaToTargetFlag = sourceLanguage == TargetLanguage.BANGLA && effectiveTarget != TargetLanguage.BANGLA

        if (trimmed.isEmpty()) {
            return@withContext TranslationResult(
                originalBangla = "",
                translation = "",
                literal = "",
                sourceLanguage = sourceLanguage,
                targetLanguage = effectiveTarget,
                tone = tone,
                notes = emptyList(),
                isGeminiPowered = false,
                isBanglaToTarget = banglaToTargetFlag
            )
        }

        val endpoint = readEndpointUrl()
        val endpointIssue = AiOrchestrator.validateTrustedTranslationEndpoint(endpoint)
        if (endpointIssue != null) {
            AiOrchestrator.recordTelemetry(
                AiTelemetryEvent(
                    feature = "translation",
                    provider = AiProviderKind.LOCAL_FALLBACK,
                    fallbackReason = endpointIssue,
                    httpStatus = null,
                    latencyMs = System.currentTimeMillis() - startMs
                )
            )
            return@withContext fallbackWithNotice(
                text = trimmed,
                tone = tone,
                targetLanguage = effectiveTarget,
                reason = endpointIssue,
                isBanglaToTarget = isBanglaToTarget,
                sourceLanguage = sourceLanguage,
                isClassicBanglaLayout = isClassicBanglaLayout
            )
        }

        val appCheckToken = fetchAppCheckToken()
        if (appCheckToken == null) {
            AiOrchestrator.recordTelemetry(
                AiTelemetryEvent(
                    feature = "translation",
                    provider = AiProviderKind.LOCAL_FALLBACK,
                    fallbackReason = AiFallbackReason.AUTH_REQUIRED,
                    httpStatus = null,
                    latencyMs = System.currentTimeMillis() - startMs
                )
            )
            return@withContext fallbackWithNotice(
                text = trimmed,
                tone = tone,
                targetLanguage = effectiveTarget,
                reason = AiFallbackReason.AUTH_REQUIRED,
                isBanglaToTarget = isBanglaToTarget,
                sourceLanguage = sourceLanguage,
                isClassicBanglaLayout = isClassicBanglaLayout
            )
        }

        val payloadJson = JSONObject().apply {
            put("text", trimmed.take(MAX_INPUT_LENGTH))
            put("sourceLanguage", sourceLanguage.name)
            put("targetLanguage", effectiveTarget.name)
            put("tone", tone.name)
        }

        val requestBuilder = Request.Builder()
            .url(endpoint)
            .post(payloadJson.toString().toRequestBody(JSON_MEDIA_TYPE))
            .header("Content-Type", "application/json")
            .header("X-Firebase-AppCheck", appCheckToken)

        fetchOptionalIdToken()?.let { idToken ->
            requestBuilder.header("Authorization", "Bearer $idToken")
        }

        val client = httpClientOverride ?: defaultClient
        var lastReason = AiFallbackReason.NETWORK_OR_TIMEOUT
        var lastStatus: Int? = null

        try {
            client.newCall(requestBuilder.build()).execute().use { response ->
                lastStatus = response.code
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    lastReason = AiOrchestrator.fallbackReasonForHttpStatus(response.code)
                    Log.w(TAG, "Translation proxy returned HTTP ${response.code}")
                } else {
                    val parsed = parseAndValidateProxyResponse(
                        rawBody = rawBody,
                        originalText = trimmed,
                        sourceLanguage = sourceLanguage,
                        targetLanguage = effectiveTarget,
                        tone = tone,
                        isClassicBanglaLayout = isClassicBanglaLayout
                    )
                    if (parsed != null) {
                        AiOrchestrator.recordTelemetry(
                            AiTelemetryEvent(
                                feature = "translation",
                                provider = AiProviderKind.SERVER_PROXY,
                                fallbackReason = null,
                                httpStatus = response.code,
                                latencyMs = System.currentTimeMillis() - startMs
                            )
                        )
                        return@withContext parsed
                    }
                    lastReason = AiFallbackReason.INVALID_RESPONSE
                    Log.w(TAG, "Translation proxy returned invalid schema")
                }
            }
        } catch (_: IOException) {
            lastReason = AiFallbackReason.NETWORK_OR_TIMEOUT
            Log.w(TAG, "Translation proxy unreachable")
        } catch (_: Exception) {
            lastReason = AiFallbackReason.INVALID_RESPONSE
            Log.w(TAG, "Translation proxy client error")
        }

        AiOrchestrator.recordTelemetry(
            AiTelemetryEvent(
                feature = "translation",
                provider = AiProviderKind.LOCAL_FALLBACK,
                fallbackReason = lastReason,
                httpStatus = lastStatus,
                latencyMs = System.currentTimeMillis() - startMs
            )
        )
        fallbackWithNotice(
            text = trimmed,
            tone = tone,
            targetLanguage = effectiveTarget,
            reason = lastReason,
            isBanglaToTarget = isBanglaToTarget,
            sourceLanguage = sourceLanguage,
            isClassicBanglaLayout = isClassicBanglaLayout
        )
    }

    internal fun parseAndValidateProxyResponse(
        rawBody: String,
        originalText: String,
        sourceLanguage: TargetLanguage,
        targetLanguage: TargetLanguage,
        tone: Tone,
        isClassicBanglaLayout: Boolean
    ): TranslationResult? {
        return runCatching {
            val parsedJson = JSONObject(rawBody)
            val translation = parsedJson.optString("translation", "").trim()
            if (translation.isEmpty()) return null

            val literal = parsedJson.optString("literal", "").trim().take(MAX_INPUT_LENGTH)
            val pronunciation = if (parsedJson.isNull("pronunciation")) {
                null
            } else {
                parsedJson.optString("pronunciation", "").trim().take(800).ifBlank { null }
            }
            val detectedDialect = parsedJson.optString("detectedDialect", "").trim().take(120)
                .ifBlank { "Standard Register" }
            val detectedLangStr = if (parsedJson.isNull("detectedLanguage")) {
                null
            } else {
                parsedJson.optString("detectedLanguage", "").trim().take(60).ifBlank { null }
            }
            val engineVersion = if (parsedJson.isNull("engineVersion")) {
                null
            } else {
                parsedJson.optString("engineVersion", "").trim().take(80).ifBlank { null }
            }

            val resolvedSource = if (sourceLanguage == TargetLanguage.AUTO_DETECT) {
                TargetLanguage.fromCodeOrName(detectedLangStr) ?: TranslationEngine.detectLanguage(originalText)
            } else {
                sourceLanguage
            }

            val notes = mutableListOf<String>()
            val notesArray = parsedJson.optJSONArray("notes")
            if (notesArray != null) {
                for (i in 0 until notesArray.length().coerceAtMost(8)) {
                    val note = notesArray.optString(i, "").trim().take(500)
                    if (note.isNotEmpty()) notes.add(note)
                }
            }

            StpStrategyRepository.applyInternalCalibration(
                result = TranslationResult(
                    originalBangla = originalText,
                    translation = translation.take(MAX_INPUT_LENGTH),
                    literal = literal,
                    sourceLanguage = resolvedSource,
                    targetLanguage = targetLanguage,
                    tone = tone,
                    pronunciation = pronunciation,
                    notes = notes,
                    isGeminiPowered = true,
                    detectedDialect = detectedDialect,
                    detectedSourceLanguage = if (sourceLanguage == TargetLanguage.AUTO_DETECT) {
                        detectedLangStr ?: resolvedSource.displayName
                    } else null,
                    isBanglaToTarget = resolvedSource == TargetLanguage.BANGLA && targetLanguage != TargetLanguage.BANGLA,
                    engineVersion = engineVersion
                ),
                isClassicBanglaLayout = isClassicBanglaLayout
            )
        }.getOrNull()
    }

    private fun fallbackWithNotice(
        text: String,
        tone: Tone,
        targetLanguage: TargetLanguage,
        reason: AiFallbackReason,
        isBanglaToTarget: Boolean = true,
        sourceLanguage: TargetLanguage = if (isBanglaToTarget) TargetLanguage.BANGLA else targetLanguage,
        isClassicBanglaLayout: Boolean = false
    ): TranslationResult {
        val fallback = TranslationEngine.translate(
            input = text,
            tone = tone,
            targetLanguage = targetLanguage,
            isBanglaToTarget = isBanglaToTarget,
            sourceLanguage = sourceLanguage
        )
        val calibratedFallback = StpStrategyRepository.applyInternalCalibration(
            result = fallback,
            isClassicBanglaLayout = isClassicBanglaLayout
        )
        val notes = calibratedFallback.notes.toMutableList()
        notes.add(AiOrchestrator.buildTranslationFallbackNotice(reason))
        return calibratedFallback.copy(
            notes = notes,
            isGeminiPowered = false
        )
    }
}
