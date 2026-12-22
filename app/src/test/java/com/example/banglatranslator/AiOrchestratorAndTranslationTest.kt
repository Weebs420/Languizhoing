package com.example.banglatranslator

import com.example.banglatranslator.data.AiTutorGeminiService
import com.example.banglatranslator.data.AiTutorLocalStore
import com.example.banglatranslator.data.GeminiTranslationService
import com.example.banglatranslator.data.ai.AiFallbackReason
import com.example.banglatranslator.data.ai.AiOrchestrator
import com.example.banglatranslator.data.ai.AiProviderKind
import com.example.banglatranslator.data.ai.AiTelemetryEvent
import com.example.banglatranslator.model.CoachLanguage
import com.example.banglatranslator.model.CoachSkill
import com.example.banglatranslator.model.CoachingSituation
import com.example.banglatranslator.model.LearnerProfile
import com.example.banglatranslator.model.TargetLanguage
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.model.TutorProgressSnapshot
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AiOrchestratorAndTranslationTest {

    @After
    fun tearDown() {
        GeminiTranslationService.endpointUrlOverride = null
        GeminiTranslationService.httpClientOverride = null
        GeminiTranslationService.authTokenOverride = null
        GeminiTranslationService.appCheckTokenOverride = null
        AiTutorGeminiService.endpointUrlOverride = null
        AiTutorGeminiService.httpClientOverride = null
        AiTutorGeminiService.authTokenOverride = null
        AiOrchestrator.setTelemetrySink(null)
    }

    private fun stubClient(code: Int, body: String): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(code)
                    .message("stub")
                    .body(body.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

    @Test
    fun buildConfig_excludesGeminiApiKey() {
        val fieldNames = BuildConfig::class.java.declaredFields.map { it.name }.toSet()
        assertFalse("GEMINI_API_KEY must not exist in Android BuildConfig", fieldNames.contains("GEMINI_API_KEY"))
        assertTrue(fieldNames.contains("TRANSLATION_ENDPOINT_URL"))
        assertTrue(fieldNames.contains("TUTOR_CHAT_ENDPOINT_URL"))
    }

    @Test
    fun endpointValidationAndHttpMapping_areConsistent() {
        assertEquals("", AiOrchestrator.normalizeEndpointUrl("NOT_CONFIGURED"))
        assertEquals(
            AiFallbackReason.ENDPOINT_NOT_CONFIGURED,
            AiOrchestrator.validateHttpsEndpoint("")
        )
        assertEquals(
            AiFallbackReason.INSECURE_ENDPOINT,
            AiOrchestrator.validateHttpsEndpoint("http://example.com/translate")
        )
        assertNull(AiOrchestrator.validateHttpsEndpoint("https://us-central1-demo.cloudfunctions.net/translateText"))
        assertNull(AiOrchestrator.validateTrustedTranslationEndpoint("https://us-central1-gen-lang-client-0967604743.cloudfunctions.net/translateText"))
        assertEquals(
            AiFallbackReason.INSECURE_ENDPOINT,
            AiOrchestrator.validateTrustedTranslationEndpoint("https://evil.example.com/translateText")
        )
        assertEquals(
            AiFallbackReason.INSECURE_ENDPOINT,
            AiOrchestrator.validateTrustedTranslationEndpoint("https://us-central1-gen-lang-client-0967604743.cloudfunctions.net.evil.com/translateText")
        )
        assertEquals(
            AiFallbackReason.INSECURE_ENDPOINT,
            AiOrchestrator.validateTrustedTranslationEndpoint("https://us-central1-gen-lang-client-0967604743.cloudfunctions.net/otherPath")
        )
        assertEquals(
            AiFallbackReason.INSECURE_ENDPOINT,
            AiOrchestrator.validateTrustedTranslationEndpoint("https://us-central1-gen-lang-client-0967604743.cloudfunctions.net:8443/translateText")
        )

        assertEquals(AiFallbackReason.AUTH_REQUIRED, AiOrchestrator.fallbackReasonForHttpStatus(401))
        assertEquals(AiFallbackReason.AUTH_REQUIRED, AiOrchestrator.fallbackReasonForHttpStatus(403))
        assertEquals(AiFallbackReason.QUOTA_EXCEEDED, AiOrchestrator.fallbackReasonForHttpStatus(429))
        assertEquals(AiFallbackReason.SERVICE_UNAVAILABLE, AiOrchestrator.fallbackReasonForHttpStatus(503))
        assertEquals(AiFallbackReason.INVALID_RESPONSE, AiOrchestrator.fallbackReasonForHttpStatus(502))
    }

    @Test
    fun parseAndValidateProxyResponse_validatesSchemaAndCapsNotes() {
        assertNull(
            GeminiTranslationService.parseAndValidateProxyResponse(
                rawBody = """{"literal":"good morning"}""",
                originalText = "Good morning",
                sourceLanguage = TargetLanguage.ENGLISH_US,
                targetLanguage = TargetLanguage.BANGLA,
                tone = Tone.NEUTRAL,
                isClassicBanglaLayout = false
            )
        )
        assertNull(
            GeminiTranslationService.parseAndValidateProxyResponse(
                rawBody = "not-json",
                originalText = "Good morning",
                sourceLanguage = TargetLanguage.ENGLISH_US,
                targetLanguage = TargetLanguage.BANGLA,
                tone = Tone.NEUTRAL,
                isClassicBanglaLayout = false
            )
        )

        val valid = GeminiTranslationService.parseAndValidateProxyResponse(
            rawBody = """
                {
                  "detectedLanguage": "English (US)",
                  "translation": "সুপ্রভাত",
                  "literal": "Good morning",
                  "pronunciation": "shuprobhat",
                  "detectedDialect": "Standard Polite",
                  "engineVersion": "gemini-2.5-flash",
                  "notes": ["n1", "n2", "n3", "n4", "n5", "n6", "n7", "n8", "n9"]
                }
            """.trimIndent(),
            originalText = "Good morning",
            sourceLanguage = TargetLanguage.AUTO_DETECT,
            targetLanguage = TargetLanguage.BANGLA,
            tone = Tone.FORMAL,
            isClassicBanglaLayout = false
        )
        assertNotNull(valid)
        assertEquals("সুপ্রভাত", valid!!.translation)
        assertTrue(valid.isGeminiPowered)
        assertEquals("gemini-2.5-flash", valid.engineVersion)
        assertEquals(TargetLanguage.ENGLISH_US, valid.sourceLanguage)
        assertTrue(valid.notes.size >= 8)
    }

    @Test
    fun translate_usesServerProxyWhenValidAndFallsBackCleanlyOnAuthOrMalformedResponse() = runBlocking {
        val events = mutableListOf<AiTelemetryEvent>()
        AiOrchestrator.setTelemetrySink { events.add(it) }

        var capturedBody = ""
        var capturedAppCheck: String? = null
        var capturedAuth: String? = null
        GeminiTranslationService.endpointUrlOverride = { "https://us-central1-gen-lang-client-0967604743.cloudfunctions.net/translateText" }
        GeminiTranslationService.appCheckTokenOverride = { "test-app-check-token" }
        GeminiTranslationService.authTokenOverride = { "test-id-token" }
        GeminiTranslationService.httpClientOverride = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                capturedAppCheck = req.header("X-Firebase-AppCheck")
                capturedAuth = req.header("Authorization")
                val buffer = okio.Buffer()
                req.body?.writeTo(buffer)
                capturedBody = buffer.readUtf8()
                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("stub")
                    .body(
                        """{"translation":"সুপ্রভাত","literal":"Good morning","detectedLanguage":"English (US)","notes":[]}"""
                            .toResponseBody("application/json".toMediaType())
                    )
                    .build()
            }
            .build()

        val serverRes = AiOrchestrator.translate(
            text = "Good morning",
            targetLanguage = TargetLanguage.BANGLA,
            tone = Tone.FORMAL,
            isBanglaToTarget = false,
            sourceLanguage = TargetLanguage.ENGLISH_US
        )
        assertEquals("test-app-check-token", capturedAppCheck)
        assertEquals("Bearer test-id-token", capturedAuth)
        assertTrue(capturedBody.contains("\"sourceLanguage\":\"ENGLISH_US\""))
        assertTrue(capturedBody.contains("\"targetLanguage\":\"BANGLA\""))
        assertTrue(capturedBody.contains("\"tone\":\"FORMAL\""))
        assertEquals(AiProviderKind.SERVER_PROXY, serverRes.meta.provider)
        assertEquals("সুপ্রভাত", serverRes.value.translation)
        assertTrue(serverRes.value.isGeminiPowered)
        assertEquals(AiProviderKind.SERVER_PROXY, events.last().provider)

        // Signed-out App Check-only caller is allowed (no Authorization header sent)
        GeminiTranslationService.authTokenOverride = { null }
        val signedOutServerRes = AiOrchestrator.translate(
            text = "Good morning",
            targetLanguage = TargetLanguage.BANGLA,
            tone = Tone.NEUTRAL,
            isBanglaToTarget = false,
            sourceLanguage = TargetLanguage.ENGLISH_US
        )
        assertEquals("test-app-check-token", capturedAppCheck)
        assertNull(capturedAuth)
        assertEquals(AiProviderKind.SERVER_PROXY, signedOutServerRes.meta.provider)

        // 401 -> fallback with AUTH_REQUIRED telemetry & notice
        GeminiTranslationService.httpClientOverride = stubClient(401, """{"error":{"code":"UNAUTHORIZED"}}""")
        val unauthRes = AiOrchestrator.translate(
            text = "Good morning",
            targetLanguage = TargetLanguage.BANGLA,
            tone = Tone.NEUTRAL,
            isBanglaToTarget = false,
            sourceLanguage = TargetLanguage.ENGLISH_US
        )
        assertEquals(AiProviderKind.LOCAL_FALLBACK, unauthRes.meta.provider)
        assertFalse(unauthRes.value.isGeminiPowered)
        assertEquals(AiFallbackReason.AUTH_REQUIRED, events.last().fallbackReason)
        assertEquals(401, events.last().httpStatus)
        assertTrue(unauthRes.value.notes.any { it.contains("Sign in", ignoreCase = true) })

        // Insecure http:// or untrusted host -> rejected without making network call
        var untrustedCalled = false
        GeminiTranslationService.httpClientOverride = OkHttpClient.Builder()
            .addInterceptor { chain ->
                untrustedCalled = true
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(500)
                    .message("should not be called")
                    .body("{}".toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()
        GeminiTranslationService.endpointUrlOverride = { "https://untrusted.example.com/translateText" }
        val untrustedRes = AiOrchestrator.translate(
            text = "Good morning",
            targetLanguage = TargetLanguage.BANGLA,
            tone = Tone.NEUTRAL,
            isBanglaToTarget = false,
            sourceLanguage = TargetLanguage.ENGLISH_US
        )
        assertFalse("Should not send tokens to untrusted hosts", untrustedCalled)
        assertEquals(AiFallbackReason.INSECURE_ENDPOINT, events.last().fallbackReason)
        assertTrue(untrustedRes.value.notes.any { it.contains("HTTPS", ignoreCase = true) })

        // Missing App Check token -> falls back locally without calling endpoint
        var networkCalled = false
        GeminiTranslationService.endpointUrlOverride = { "https://us-central1-gen-lang-client-0967604743.cloudfunctions.net/translateText" }
        GeminiTranslationService.appCheckTokenOverride = { null }
        GeminiTranslationService.authTokenOverride = { "test-id-token" }
        GeminiTranslationService.httpClientOverride = OkHttpClient.Builder()
            .addInterceptor { chain ->
                networkCalled = true
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(500)
                    .message("should not be called")
                    .body("{}".toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()
        val missingAppCheckRes = AiOrchestrator.translate(
            text = "Good morning",
            targetLanguage = TargetLanguage.BANGLA,
            tone = Tone.NEUTRAL,
            isBanglaToTarget = false,
            sourceLanguage = TargetLanguage.ENGLISH_US
        )
        assertFalse("Should not call server endpoint without an App Check token", networkCalled)
        assertEquals(AiProviderKind.LOCAL_FALLBACK, missingAppCheckRes.meta.provider)
        assertEquals(AiFallbackReason.AUTH_REQUIRED, events.last().fallbackReason)
        assertNull(events.last().httpStatus)
    }

    @Test
    fun tutorChat_unconfiguredEndpointFallsBackWithTelemetryAndNoKeyRequired() = runBlocking {
        val events = mutableListOf<AiTelemetryEvent>()
        AiOrchestrator.setTelemetrySink { events.add(it) }
        AiTutorGeminiService.endpointUrlOverride = { "NOT_CONFIGURED" }

        val routed = AiOrchestrator.generateTutorReply(
            userMessage = "I am agree",
            history = emptyList(),
            persona = AiTutorLocalStore.builtInPersonas.first(),
            language = CoachLanguage.ENGLISH,
            skill = CoachSkill.GRAMMAR,
            situation = CoachingSituation(),
            profile = LearnerProfile(),
            progress = TutorProgressSnapshot(),
            recurringErrors = emptyList()
        )
        assertEquals(AiProviderKind.LOCAL_FALLBACK, routed.meta.provider)
        assertFalse(routed.value.isGeminiPowered)
        assertTrue(routed.value.reply.corrections.isNotEmpty())
        assertEquals("tutor_chat", events.last().feature)
        assertEquals(AiFallbackReason.ENDPOINT_NOT_CONFIGURED, events.last().fallbackReason)
        assertTrue(routed.value.notice!!.contains("TUTOR_CHAT_ENDPOINT_URL"))
    }
}
