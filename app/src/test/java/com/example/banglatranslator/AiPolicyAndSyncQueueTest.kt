package com.example.banglatranslator

import com.example.banglatranslator.data.ai.AiTaskType
import com.example.banglatranslator.data.ai.TaskScopedContextRetriever
import com.example.banglatranslator.data.ai.ModelExecutionTier
import com.example.banglatranslator.data.ai.SpeakingEvaluationSignals
import com.example.banglatranslator.data.ai.SpeakingSignalStatus
import com.example.banglatranslator.data.ai.TaskModelPolicy
import com.example.banglatranslator.data.intelligence.BhashaAnalyticsEvent
import com.example.banglatranslator.data.intelligence.EventVerificationState
import com.example.banglatranslator.data.intelligence.OfflineLearningEventQueue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AiPolicyAndSyncQueueTest {

    @Before
    fun setUp() {
        OfflineLearningEventQueue.resetForTest()
    }

    @Test
    fun translationContextOmitsRoleplayHistoryAndUsesTaskPolicy() {
        val translationCtx = TaskScopedContextRetriever.buildForTask(
            taskType = AiTaskType.TRANSLATION,
            targetLanguage = "en",
            preferredTone = "formal",
            focusArea = "Workplace",
            recurringPatternTags = listOf("agree_verb"),
            recentGuidedTurnCount = 4
        )
        assertNull(translationCtx.focusArea)
        assertTrue(translationCtx.recurringPatternTags.isEmpty())
        assertNull(translationCtx.recentGuidedTurnCount)

        val roleplayCtx = TaskScopedContextRetriever.buildForTask(
            taskType = AiTaskType.ROLEPLAY,
            targetLanguage = "en",
            preferredTone = "formal",
            focusArea = "Workplace",
            recurringPatternTags = listOf("agree_verb", "tense_shift"),
            recentGuidedTurnCount = 4
        )
        assertEquals("Workplace", roleplayCtx.focusArea)
        assertEquals(2, roleplayCtx.recurringPatternTags.size)
        assertEquals(4, roleplayCtx.recentGuidedTurnCount)

        assertEquals(ModelExecutionTier.EFFICIENT_MODEL, TaskModelPolicy.tierFor(AiTaskType.TRANSLATION, isAmbiguous = false))
        assertEquals(ModelExecutionTier.CAPABLE_MODEL, TaskModelPolicy.tierFor(AiTaskType.TRANSLATION, isAmbiguous = true))
        assertEquals(ModelExecutionTier.DETERMINISTIC_RULES, TaskModelPolicy.tierFor(AiTaskType.EVALUATION, isAmbiguous = false))
    }

    @Test
    fun speakingSignalsDoNotConfuseUncertainSttWithLearnerErrors() {
        val uncertain = SpeakingEvaluationSignals(speechRecognition = SpeakingSignalStatus.UNCERTAIN)
        assertFalse(uncertain.canEvaluateLearnerLanguage)

        val reliable = SpeakingEvaluationSignals(speechRecognition = SpeakingSignalStatus.RELIABLE)
        assertTrue(reliable.canEvaluateLearnerLanguage)
    }

    @Test
    fun offlineQueueDeduplicatesAndSeparatesLocalFromServerVerified() {
        val first = OfflineLearningEventQueue.enqueue(
            event = BhashaAnalyticsEvent.INDEPENDENT_TURN_COMPLETED,
            targetLanguage = "en",
            assistanceLevel = "independent",
            idempotencyKey = "evt-1001"
        )
        assertNotNull(first)
        assertEquals(EventVerificationState.LOCAL_RECORDED, first?.verificationState)
        assertFalse(first?.isAuthoritativeMasteryEvidence == true)

        // Duplicate idempotency key is dropped
        val dup = OfflineLearningEventQueue.enqueue(
            event = BhashaAnalyticsEvent.INDEPENDENT_TURN_COMPLETED,
            targetLanguage = "en",
            assistanceLevel = "independent",
            idempotencyKey = "evt-1001"
        )
        assertNull(dup)
        assertEquals(1, OfflineLearningEventQueue.pendingCount())

        val verified = OfflineLearningEventQueue.markServerVerified(listOf("evt-1001"))
        assertEquals(1, verified.size)
        assertEquals(EventVerificationState.SERVER_VERIFIED, verified.first().verificationState)
        assertTrue(verified.first().isAuthoritativeMasteryEvidence)
        assertEquals(0, OfflineLearningEventQueue.pendingCount())

        // Already-verified idempotency key cannot be re-enqueued
        val replayed = OfflineLearningEventQueue.enqueue(
            event = BhashaAnalyticsEvent.INDEPENDENT_TURN_COMPLETED,
            targetLanguage = "en",
            assistanceLevel = "independent",
            idempotencyKey = "evt-1001"
        )
        assertNull(replayed)
    }
}
