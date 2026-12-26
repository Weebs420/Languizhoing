package com.example.banglatranslator

import com.example.banglatranslator.data.ai.AiExecutionPipeline
import com.example.banglatranslator.data.ai.AiProviderKind
import com.example.banglatranslator.data.ai.AiTaskType
import com.example.banglatranslator.data.ai.PipelineStage
import com.example.banglatranslator.data.intelligence.TutorIntent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AiExecutionPipelineTest {

    @Test
    fun translationPlanOmitsRoleplayHistoryAndFollowsExactStages() {
        val plan = AiExecutionPipeline.plan(
            rawInput = "  Translate this sentence into English  ",
            targetLanguage = "en",
            preferredTone = "formal",
            focusArea = "Workplace",
            recurringPatternTags = listOf("agree_verb"),
            recentGuidedTurnCount = 5
        )
        assertEquals(TutorIntent.TRANSLATION, plan.intent)
        assertEquals(AiTaskType.TRANSLATION, plan.taskType)
        assertNull(plan.context.focusArea)
        assertTrue(plan.context.recurringPatternTags.isEmpty())
        assertEquals(
            listOf(
                PipelineStage.INPUT_VALIDATION,
                PipelineStage.INTENT_CLASSIFICATION,
                PipelineStage.TASK_MODEL_POLICY,
                PipelineStage.CONTEXT_RETRIEVAL
            ),
            plan.stagesExecuted
        )
    }

    @Test
    fun emptyInputTriggersSafeUnclearFallback() {
        val plan = AiExecutionPipeline.plan(
            rawInput = "   ",
            targetLanguage = "en",
            preferredTone = "neutral"
        )
        assertEquals(TutorIntent.UNCLEAR, plan.intent)
        assertNotNull(plan.fallbackGuidance)
        assertTrue(plan.stagesExecuted.contains(PipelineStage.SAFE_RETRY_FALLBACK))
    }

    @Test
    fun invalidProxyOutputFallsBackSafelyWithoutCrashing() {
        val plan = AiExecutionPipeline.plan(
            rawInput = "Explain present perfect tense",
            targetLanguage = "en",
            preferredTone = "neutral"
        )
        val result = AiExecutionPipeline.execute(
            plan = plan,
            proxyAvailable = true,
            invokeProxy = { "" }, // invalid empty output
            isValidResponse = { it.isNotBlank() },
            localFallback = { "Local grammar tip" }
        )
        assertEquals(AiProviderKind.LOCAL_FALLBACK, result.provider)
        assertEquals("Local grammar tip", result.value)
        assertTrue(result.stageTrace.contains(PipelineStage.RESPONSE_VALIDATION))
        assertTrue(result.stageTrace.contains(PipelineStage.SAFE_RETRY_FALLBACK))
        assertNotNull(result.fallbackGuidance)

        val validResult = AiExecutionPipeline.execute(
            plan = plan,
            proxyAvailable = true,
            invokeProxy = { "Valid cloud reply" },
            isValidResponse = { it.isNotBlank() },
            localFallback = { "Local grammar tip" }
        )
        assertEquals(AiProviderKind.SERVER_PROXY, validResult.provider)
        assertEquals("Valid cloud reply", validResult.value)
        assertNull(validResult.fallbackGuidance)
    }
}
