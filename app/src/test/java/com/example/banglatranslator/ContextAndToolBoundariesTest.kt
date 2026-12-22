package com.example.banglatranslator

import com.example.banglatranslator.data.ai.AiFallbackReason
import com.example.banglatranslator.data.ai.AiOrchestrator
import com.example.banglatranslator.data.ai.AiProviderKind
import com.example.banglatranslator.data.ai.AiTelemetryEvent
import com.example.banglatranslator.data.ai.AiToolRegistry
import com.example.banglatranslator.data.ai.ContextRetrievalRequest
import com.example.banglatranslator.data.ai.LearnerContextRetriever
import com.example.banglatranslator.data.ai.ToolValidationResult
import com.example.banglatranslator.model.CoachLanguage
import com.example.banglatranslator.model.CoachSkill
import com.example.banglatranslator.model.CoachingSituation
import com.example.banglatranslator.model.LearnerProfile
import com.example.banglatranslator.model.RecurringError
import com.example.banglatranslator.model.SessionContext
import com.example.banglatranslator.model.TutorMessage
import com.example.banglatranslator.model.TutorMessageRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ContextAndToolBoundariesTest {

    @Test
    fun contextRetriever_scopesErrorsToTargetLanguageRanksSkillAndCapsHistoryBudget() {
        val workSit = CoachingSituation(context = SessionContext.WORKPLACE)
        val casualSit = CoachingSituation(context = SessionContext.CASUAL)

        val errors = listOf(
            RecurringError("Particle wa vs ga", 9, "watashi ga", "Use wa", CoachLanguage.JAPANESE, CoachSkill.GRAMMAR, workSit),
            RecurringError("Article omission", 2, "I am student", "Use a", CoachLanguage.ENGLISH, CoachSkill.GRAMMAR, casualSit),
            RecurringError("Polite register", 1, "Send it", "Soften", CoachLanguage.ENGLISH, CoachSkill.SPEAKING, workSit),
            RecurringError("Third-person -s", 5, "She go", "Use goes", CoachLanguage.ENGLISH, CoachSkill.SPEAKING, casualSit),
            RecurringError("Tense shift", 4, "Yesterday I go", "Use went", CoachLanguage.ENGLISH, CoachSkill.SPEAKING, workSit)
        )

        val history = (1..12).map { idx ->
            TutorMessage(
                role = if (idx % 2 == 1) TutorMessageRole.USER else TutorMessageRole.ASSISTANT,
                text = "Turn $idx " + "x".repeat(400)
            )
        }

        val retrieved = LearnerContextRetriever.retrieve(
            ContextRetrievalRequest(
                language = CoachLanguage.ENGLISH,
                skill = CoachSkill.SPEAKING,
                situation = workSit,
                profile = LearnerProfile(goal = "a".repeat(500), supportLanguage = "   "),
                history = history,
                recurringErrors = errors,
                maxHistoryTurns = 8,
                maxHistoryChars = 1000,
                maxRecurringErrors = 2
            )
        )

        // Excludes Japanese error, keeps top 2 English errors prioritizing matching skill & situation
        assertEquals(2, retrieved.relevantErrors.size)
        assertTrue(retrieved.relevantErrors.all { it.language == CoachLanguage.ENGLISH })
        assertEquals("Tense shift", retrieved.relevantErrors[0].pattern)
        assertEquals("Polite register", retrieved.relevantErrors[1].pattern)
        assertEquals(3, retrieved.droppedErrorCount)

        // Respects char budget & sanitizes profile lengths/defaults
        assertTrue(retrieved.totalHistoryChars <= 1000)
        assertEquals(2, retrieved.filteredHistory.size)
        assertEquals(240, retrieved.sanitizedProfile.goal.length)
        assertEquals("Bangla", retrieved.sanitizedProfile.supportLanguage)
    }

    @Test
    fun toolRegistry_enforcesAllowlistUnexpectedArgsWritePermissionAndInputValidation() {
        val unknown = AiToolRegistry.validateCall("shell_exec", mapOf("cmd" to "ls"))
        assertTrue(unknown is ToolValidationResult.Denied)
        assertEquals("UNKNOWN_TOOL", (unknown as ToolValidationResult.Denied).code)

        val extraArg = AiToolRegistry.validateCall(
            "save_vocab_word",
            mapOf("word" to "clarify", "meaning" to "স্পষ্ট করা", "adminRole" to "owner")
        )
        assertTrue(extraArg is ToolValidationResult.Denied)
        assertEquals("UNEXPECTED_ARGUMENTS", (extraArg as ToolValidationResult.Denied).code)

        val deniedWrite = AiToolRegistry.validateCall(
            "save_vocab_word",
            mapOf("word" to "clarify", "meaning" to "স্পষ্ট করা"),
            allowLearnerRecordWrites = false
        )
        assertTrue(deniedWrite is ToolValidationResult.Denied)
        assertEquals("WRITE_NOT_PERMITTED", (deniedWrite as ToolValidationResult.Denied).code)

        val badRating = AiToolRegistry.validateCall(
            "schedule_flashcard_review",
            mapOf("wordId" to "900001", "rating" to "PERFECT")
        )
        assertTrue(badRating is ToolValidationResult.Denied)
        assertEquals("INVALID_RATING", (badRating as ToolValidationResult.Denied).code)

        val allowedRead = AiToolRegistry.validateCall(
            "speak_text",
            mapOf("text" to "Good morning", "languageCode" to "en-US"),
            allowLearnerRecordWrites = false
        )
        assertTrue(allowedRead is ToolValidationResult.Allowed)
        assertFalse((allowedRead as ToolValidationResult.Allowed).requiresExplicitValidation)

        val allowedWrite = AiToolRegistry.validateCall(
            "schedule_flashcard_review",
            mapOf("wordId" to "900001", "rating" to "good")
        )
        assertTrue(allowedWrite is ToolValidationResult.Allowed)
        assertEquals("GOOD", (allowedWrite as ToolValidationResult.Allowed).sanitizedArgs["rating"])
        assertTrue(allowedWrite.requiresExplicitValidation)
    }

    @Test
    fun telemetrySummary_aggregatesMetadataCountsWithoutContentFields() {
        AiOrchestrator.clearTelemetryForTest()
        AiOrchestrator.recordTelemetry(
            AiTelemetryEvent("translation", AiProviderKind.SERVER_PROXY, null, 200, 120L)
        )
        AiOrchestrator.recordTelemetry(
            AiTelemetryEvent("translation", AiProviderKind.LOCAL_FALLBACK, AiFallbackReason.AUTH_REQUIRED, 401, 40L)
        )
        AiOrchestrator.recordTelemetry(
            AiTelemetryEvent("tutor_chat", AiProviderKind.LOCAL_FALLBACK, AiFallbackReason.ENDPOINT_NOT_CONFIGURED, null, 20L)
        )

        val summary = AiOrchestrator.telemetrySummary()
        assertEquals(3, summary.totalEvents)
        assertEquals(1, summary.serverProxyCount)
        assertEquals(2, summary.localFallbackCount)
        assertEquals(1, summary.fallbackCounts[AiFallbackReason.AUTH_REQUIRED])
        assertEquals(1, summary.fallbackCounts[AiFallbackReason.ENDPOINT_NOT_CONFIGURED])
        assertEquals(60L, summary.avgLatencyMs)

        // Ensure telemetry event schema contains no text/token/message fields
        val fieldNames = AiTelemetryEvent::class.java.declaredFields.map { it.name.lowercase() }
        assertTrue(fieldNames.none { it.contains("text") || it.contains("token") || it.contains("message") || it.contains("key") })
    }
}
