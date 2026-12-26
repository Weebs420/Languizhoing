package com.example.banglatranslator.data.ai

import com.example.banglatranslator.data.intelligence.TutorFallbackGuidance
import com.example.banglatranslator.data.intelligence.TutorFallbackSituation
import com.example.banglatranslator.data.intelligence.TutorIntent
import com.example.banglatranslator.data.intelligence.TutorIntentRouter

/**
 * Explicit stages of the formalized AI request execution pipeline.
 */
enum class PipelineStage {
    INPUT_VALIDATION,
    INTENT_CLASSIFICATION,
    TASK_MODEL_POLICY,
    CONTEXT_RETRIEVAL,
    SECURE_PROXY_OR_FALLBACK,
    RESPONSE_VALIDATION,
    SAFE_RETRY_FALLBACK,
    COMPLETED
}

data class ValidatedPipelinePlan(
    val sanitizedInput: String,
    val intent: TutorIntent,
    val taskType: AiTaskType,
    val modelTier: ModelExecutionTier,
    val context: BoundedLearnerContext,
    val stagesExecuted: List<PipelineStage>,
    val fallbackGuidance: TutorFallbackGuidance? = null
)

data class PipelineExecutionResult<T>(
    val value: T,
    val provider: AiProviderKind,
    val stageTrace: List<PipelineStage>,
    val fallbackGuidance: TutorFallbackGuidance? = null
)

/**
 * Formalizes Bhasha AI's request execution flow on top of existing components:
 * Input Validation -> Intent Classification -> Task Model Policy -> Task-Scoped Context
 * -> Secure Proxy (or Local Deterministic Fallback) -> Response Validation -> Safe Retry/Fallback.
 */
object AiExecutionPipeline {

    private const val MAX_INPUT_CHARS = 4000

    fun plan(
        rawInput: String,
        targetLanguage: String,
        preferredTone: String,
        isAmbiguous: Boolean = false,
        focusArea: String? = null,
        recurringPatternTags: List<String> = emptyList(),
        recentGuidedTurnCount: Int = 0
    ): ValidatedPipelinePlan {
        val sanitized = rawInput.trim().take(MAX_INPUT_CHARS)
        val stages = mutableListOf(PipelineStage.INPUT_VALIDATION)

        if (sanitized.isEmpty()) {
            return ValidatedPipelinePlan(
                sanitizedInput = "",
                intent = TutorIntent.UNCLEAR,
                taskType = AiTaskType.EXPLANATION,
                modelTier = ModelExecutionTier.DETERMINISTIC_RULES,
                context = TaskScopedContextRetriever.buildForTask(
                    taskType = AiTaskType.EXPLANATION,
                    targetLanguage = targetLanguage,
                    preferredTone = preferredTone
                ),
                stagesExecuted = stages + PipelineStage.SAFE_RETRY_FALLBACK,
                fallbackGuidance = TutorIntentRouter.fallbackFor(TutorFallbackSituation.UNCLEAR_SENTENCE)
            )
        }

        val intent = TutorIntentRouter.classify(sanitized)
        stages.add(PipelineStage.INTENT_CLASSIFICATION)

        val taskType = mapIntentToTaskType(intent)
        val modelTier = TaskModelPolicy.tierFor(taskType, isAmbiguous = isAmbiguous)
        stages.add(PipelineStage.TASK_MODEL_POLICY)

        val context = TaskScopedContextRetriever.buildForTask(
            taskType = taskType,
            targetLanguage = targetLanguage,
            preferredTone = preferredTone,
            focusArea = focusArea,
            recurringPatternTags = recurringPatternTags,
            recentGuidedTurnCount = recentGuidedTurnCount
        )
        stages.add(PipelineStage.CONTEXT_RETRIEVAL)

        return ValidatedPipelinePlan(
            sanitizedInput = sanitized,
            intent = intent,
            taskType = taskType,
            modelTier = modelTier,
            context = context,
            stagesExecuted = stages
        )
    }

    /**
     * Executes a planned request against the proxy when available, validates the response,
     * and gracefully falls back to a local deterministic implementation if unavailable or invalid.
     */
    fun <T> execute(
        plan: ValidatedPipelinePlan,
        proxyAvailable: Boolean,
        invokeProxy: (ValidatedPipelinePlan) -> T?,
        isValidResponse: (T) -> Boolean,
        localFallback: (ValidatedPipelinePlan) -> T
    ): PipelineExecutionResult<T> {
        val trace = plan.stagesExecuted.toMutableList()
        trace.add(PipelineStage.SECURE_PROXY_OR_FALLBACK)

        if (!proxyAvailable) {
            trace.add(PipelineStage.COMPLETED)
            return PipelineExecutionResult(
                value = localFallback(plan),
                provider = AiProviderKind.LOCAL_FALLBACK,
                stageTrace = trace,
                fallbackGuidance = TutorIntentRouter.fallbackFor(TutorFallbackSituation.PROVIDER_UNAVAILABLE)
            )
        }

        val candidate = runCatching { invokeProxy(plan) }.getOrNull()
        trace.add(PipelineStage.RESPONSE_VALIDATION)

        if (candidate != null && isValidResponse(candidate)) {
            trace.add(PipelineStage.COMPLETED)
            return PipelineExecutionResult(
                value = candidate,
                provider = AiProviderKind.SERVER_PROXY,
                stageTrace = trace
            )
        }

        trace.add(PipelineStage.SAFE_RETRY_FALLBACK)
        trace.add(PipelineStage.COMPLETED)
        return PipelineExecutionResult(
            value = localFallback(plan),
            provider = AiProviderKind.LOCAL_FALLBACK,
            stageTrace = trace,
            fallbackGuidance = TutorIntentRouter.fallbackFor(TutorFallbackSituation.PROVIDER_UNAVAILABLE)
        )
    }

    private fun mapIntentToTaskType(intent: TutorIntent): AiTaskType = when (intent) {
        TutorIntent.TRANSLATION -> AiTaskType.TRANSLATION
        TutorIntent.GRAMMAR, TutorIntent.WRITING -> AiTaskType.GRAMMAR
        TutorIntent.SPEAKING, TutorIntent.QUESTIONS -> AiTaskType.ROLEPLAY
        TutorIntent.LISTENING -> AiTaskType.LISTENING
        TutorIntent.VOCABULARY,
        TutorIntent.PRONUNCIATION,
        TutorIntent.LEARNING_PLAN,
        TutorIntent.HUMAN_ASSISTANCE,
        TutorIntent.UNCLEAR -> AiTaskType.EXPLANATION
    }
}
