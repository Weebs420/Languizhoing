package com.example.banglatranslator.data.ai

import com.example.banglatranslator.data.AiTutorGeminiService
import com.example.banglatranslator.data.GeminiTranslationService
import com.example.banglatranslator.data.TutorGenerationOutcome
import com.example.banglatranslator.model.AgentTeachingExperience
import com.example.banglatranslator.model.CoachLanguage
import com.example.banglatranslator.model.CoachSkill
import com.example.banglatranslator.model.CoachingSituation
import com.example.banglatranslator.model.LearnerProfile
import com.example.banglatranslator.model.RecurringError
import com.example.banglatranslator.model.TargetLanguage
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.model.TranslationResult
import com.example.banglatranslator.model.TutorMessage
import com.example.banglatranslator.model.TutorPersona
import com.example.banglatranslator.model.TutorProgressSnapshot
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

enum class AiProviderKind {
    SERVER_PROXY,
    LOCAL_FALLBACK
}

enum class AiFallbackReason {
    ENDPOINT_NOT_CONFIGURED,
    INSECURE_ENDPOINT,
    AUTH_REQUIRED,
    QUOTA_EXCEEDED,
    NETWORK_OR_TIMEOUT,
    INVALID_RESPONSE,
    SERVICE_UNAVAILABLE
}

data class AiExecutionMeta(
    val provider: AiProviderKind,
    val endpointConfigured: Boolean,
    val fallbackReason: AiFallbackReason? = null,
    val notice: String? = null,
    val modelVersion: String? = null,
    val httpStatus: Int? = null
)

data class AiTelemetryEvent(
    val feature: String,
    val provider: AiProviderKind,
    val fallbackReason: AiFallbackReason?,
    val httpStatus: Int?,
    val latencyMs: Long,
    val timestampMs: Long = System.currentTimeMillis()
)

data class ProductionTelemetrySummary(
    val totalEvents: Int,
    val serverProxyCount: Int,
    val localFallbackCount: Int,
    val fallbackCounts: Map<AiFallbackReason, Int>,
    val avgLatencyMs: Long
)

data class AiRoutedResult<out T>(
    val value: T,
    val meta: AiExecutionMeta
)

/**
 * Central AI request router for Bhasha AI.
 * Keeps credential-free HTTPS proxy selection, standardized fallback notices,
 * and metadata-only telemetry (never raw learner text or tokens) in one place.
 */
object AiOrchestrator {

    private const val MAX_TELEMETRY_EVENTS = 100
    private val telemetryBuffer = ArrayDeque<AiTelemetryEvent>()
    private var telemetrySink: ((AiTelemetryEvent) -> Unit)? = null

    fun setTelemetrySink(sink: ((AiTelemetryEvent) -> Unit)?) {
        telemetrySink = sink
    }

    internal fun recordTelemetry(event: AiTelemetryEvent) {
        synchronized(telemetryBuffer) {
            if (telemetryBuffer.size >= MAX_TELEMETRY_EVENTS) {
                telemetryBuffer.removeFirst()
            }
            telemetryBuffer.addLast(event)
        }
        telemetrySink?.invoke(event)
    }

    fun telemetrySummary(): ProductionTelemetrySummary = synchronized(telemetryBuffer) {
        val total = telemetryBuffer.size
        val serverCount = telemetryBuffer.count { it.provider == AiProviderKind.SERVER_PROXY }
        val fallbackCount = telemetryBuffer.count { it.provider == AiProviderKind.LOCAL_FALLBACK }
        val reasons = telemetryBuffer.mapNotNull { it.fallbackReason }.groupingBy { it }.eachCount()
        val avgLatency = if (total > 0) telemetryBuffer.sumOf { it.latencyMs } / total else 0L
        ProductionTelemetrySummary(
            totalEvents = total,
            serverProxyCount = serverCount,
            localFallbackCount = fallbackCount,
            fallbackCounts = reasons,
            avgLatencyMs = avgLatency
        )
    }

    internal fun clearTelemetryForTest() {
        synchronized(telemetryBuffer) {
            telemetryBuffer.clear()
        }
    }

    internal fun normalizeEndpointUrl(raw: String?): String {
        val trimmed = raw.orEmpty().trim()
        return if (trimmed.equals("NOT_CONFIGURED", ignoreCase = true)) "" else trimmed
    }

    private val TRUSTED_TRANSLATION_HOST = Regex("^us-central1-[a-z0-9-]+\\.cloudfunctions\\.net$")

    internal fun validateHttpsEndpoint(endpoint: String): AiFallbackReason? = when {
        endpoint.isBlank() -> AiFallbackReason.ENDPOINT_NOT_CONFIGURED
        !endpoint.startsWith("https://") -> AiFallbackReason.INSECURE_ENDPOINT
        else -> null
    }

    internal fun validateTrustedTranslationEndpoint(endpoint: String): AiFallbackReason? {
        val baseCheck = validateHttpsEndpoint(endpoint)
        if (baseCheck != null) return baseCheck
        val parsed = endpoint.toHttpUrlOrNull() ?: return AiFallbackReason.INSECURE_ENDPOINT
        val hostOk = parsed.scheme == "https" &&
            parsed.username.isEmpty() &&
            parsed.password.isEmpty() &&
            parsed.port == 443 &&
            TRUSTED_TRANSLATION_HOST.matches(parsed.host.lowercase()) &&
            parsed.encodedPath.trimEnd('/') == "/translateText"
        return if (hostOk) null else AiFallbackReason.INSECURE_ENDPOINT
    }

    internal fun fallbackReasonForHttpStatus(statusCode: Int): AiFallbackReason = when (statusCode) {
        401, 403 -> AiFallbackReason.AUTH_REQUIRED
        429 -> AiFallbackReason.QUOTA_EXCEEDED
        503 -> AiFallbackReason.SERVICE_UNAVAILABLE
        else -> AiFallbackReason.INVALID_RESPONSE
    }

    internal fun buildTranslationFallbackNotice(reason: AiFallbackReason): String = when (reason) {
        AiFallbackReason.ENDPOINT_NOT_CONFIGURED ->
            "⚡ Local Engine Active: Live translation backend (TRANSLATION_ENDPOINT_URL) is not configured yet. Using the offline linguistic engine."
        AiFallbackReason.INSECURE_ENDPOINT ->
            "⚡ Local Engine Active: Translation endpoint must use HTTPS on the trusted Firebase Functions host. Using the offline linguistic engine."
        AiFallbackReason.AUTH_REQUIRED ->
            "⚡ Local Engine Active: Sign in or verify your app session for live server translations. Showing offline translation."
        AiFallbackReason.QUOTA_EXCEEDED ->
            "⚡ Local Engine Active: Daily translation limit reached. Showing offline translation."
        AiFallbackReason.NETWORK_OR_TIMEOUT ->
            "⚡ Local Engine Active: Network unavailable or timed out. Showing offline translation."
        AiFallbackReason.INVALID_RESPONSE ->
            "⚡ Local Engine Active: Cloud translation returned an unreadable response. Showing offline translation."
        AiFallbackReason.SERVICE_UNAVAILABLE ->
            "⚡ Local Engine Active: Translation service is temporarily unavailable. Showing offline translation."
    }

    internal fun buildTutorFallbackNotice(reason: AiFallbackReason): String = when (reason) {
        AiFallbackReason.ENDPOINT_NOT_CONFIGURED ->
            "Offline Tutor Mode: Configure TUTOR_CHAT_ENDPOINT_URL in AI Studio Secrets for live replies."
        AiFallbackReason.INSECURE_ENDPOINT ->
            "Offline Tutor Mode: Tutor backend URL must use HTTPS — serving local coaching reply."
        AiFallbackReason.AUTH_REQUIRED ->
            "Offline Tutor Mode: Sign in or verify your app session for live replies — serving local coaching reply."
        AiFallbackReason.QUOTA_EXCEEDED ->
            "Offline Tutor Mode: Daily tutor limit reached — serving local coaching reply."
        AiFallbackReason.NETWORK_OR_TIMEOUT ->
            "Offline Tutor Mode: Network unavailable or timed out — serving local coaching reply."
        AiFallbackReason.INVALID_RESPONSE ->
            "Offline Tutor Mode: Server returned an unreadable reply — serving local coaching reply."
        AiFallbackReason.SERVICE_UNAVAILABLE ->
            "Offline Tutor Mode: Tutor service is temporarily unavailable — serving local coaching reply."
    }

    suspend fun translate(
        text: String,
        targetLanguage: TargetLanguage,
        tone: Tone,
        isBanglaToTarget: Boolean = true,
        sourceLanguage: TargetLanguage = if (isBanglaToTarget) TargetLanguage.BANGLA else targetLanguage,
        isClassicBanglaLayout: Boolean = false
    ): AiRoutedResult<TranslationResult> {
        val result = GeminiTranslationService.translate(
            banglaText = text,
            targetLanguage = targetLanguage,
            tone = tone,
            isBanglaToTarget = isBanglaToTarget,
            sourceLanguage = sourceLanguage,
            isClassicBanglaLayout = isClassicBanglaLayout
        )
        val meta = if (result.isGeminiPowered) {
            AiExecutionMeta(
                provider = AiProviderKind.SERVER_PROXY,
                endpointConfigured = true,
                modelVersion = result.engineVersion
            )
        } else {
            AiExecutionMeta(
                provider = AiProviderKind.LOCAL_FALLBACK,
                endpointConfigured = GeminiTranslationService.isEndpointConfigured(),
                notice = result.notes.lastOrNull()
            )
        }
        return AiRoutedResult(value = result, meta = meta)
    }

    suspend fun generateTutorReply(
        userMessage: String,
        history: List<TutorMessage>,
        persona: TutorPersona,
        language: CoachLanguage,
        skill: CoachSkill,
        situation: CoachingSituation,
        profile: LearnerProfile,
        progress: TutorProgressSnapshot,
        recurringErrors: List<RecurringError>,
        teachingExperience: AgentTeachingExperience? = null
    ): AiRoutedResult<TutorGenerationOutcome> {
        val outcome = AiTutorGeminiService.generateReply(
            userMessage = userMessage,
            history = history,
            persona = persona,
            language = language,
            skill = skill,
            situation = situation,
            profile = profile,
            progress = progress,
            recurringErrors = recurringErrors,
            teachingExperience = teachingExperience
        )
        val meta = if (outcome.isGeminiPowered) {
            AiExecutionMeta(
                provider = AiProviderKind.SERVER_PROXY,
                endpointConfigured = true
            )
        } else {
            AiExecutionMeta(
                provider = AiProviderKind.LOCAL_FALLBACK,
                endpointConfigured = AiTutorGeminiService.isEndpointConfigured(),
                notice = outcome.notice
            )
        }
        return AiRoutedResult(value = outcome, meta = meta)
    }
}
