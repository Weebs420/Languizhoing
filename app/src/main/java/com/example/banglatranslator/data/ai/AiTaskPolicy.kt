package com.example.banglatranslator.data.ai

/**
 * Task classification for AI orchestration and cost/latency routing.
 */
enum class AiTaskType {
    TRANSLATION,
    EXPLANATION,
    GRAMMAR,
    ROLEPLAY,
    LISTENING,
    EVALUATION
}

/**
 * Bounded, minimal learner context attached to an AI request.
 * Only fields relevant to the specific [AiTaskType] are populated.
 */
data class BoundedLearnerContext(
    val targetLanguage: String,
    val preferredTone: String,
    val focusArea: String? = null,
    val recurringPatternTags: List<String> = emptyList(),
    val recentGuidedTurnCount: Int? = null
)

data class AiTaskRequest(
    val taskType: AiTaskType,
    val language: String,
    val userInput: String,
    val learnerContext: BoundedLearnerContext?,
    val responseSchemaVersion: Int = 1
)

/**
 * Execution tier policy guiding server-side model routing and deterministic fallbacks.
 */
enum class ModelExecutionTier(val label: String) {
    DETERMINISTIC_RULES("Deterministic local rules"),
    EFFICIENT_MODEL("Efficient language model"),
    CAPABLE_MODEL("Capable model when ambiguous"),
    STRUCTURED_SCHEMA_MODEL("Schema-validated model")
}

object TaskModelPolicy {

    fun tierFor(taskType: AiTaskType, isAmbiguous: Boolean = false): ModelExecutionTier = when (taskType) {
        AiTaskType.TRANSLATION -> if (isAmbiguous) ModelExecutionTier.CAPABLE_MODEL else ModelExecutionTier.EFFICIENT_MODEL
        AiTaskType.EXPLANATION -> ModelExecutionTier.EFFICIENT_MODEL
        AiTaskType.GRAMMAR -> ModelExecutionTier.STRUCTURED_SCHEMA_MODEL
        AiTaskType.ROLEPLAY -> ModelExecutionTier.STRUCTURED_SCHEMA_MODEL
        AiTaskType.LISTENING -> ModelExecutionTier.EFFICIENT_MODEL
        AiTaskType.EVALUATION -> if (isAmbiguous) ModelExecutionTier.STRUCTURED_SCHEMA_MODEL else ModelExecutionTier.DETERMINISTIC_RULES
    }
}

/**
 * Retrieves the minimum necessary learner context for a given task type.
 * For example, basic translation requests omit roleplay history and error lists.
 */
object TaskScopedContextRetriever {

    fun buildForTask(
        taskType: AiTaskType,
        targetLanguage: String,
        preferredTone: String,
        focusArea: String? = null,
        recurringPatternTags: List<String> = emptyList(),
        recentGuidedTurnCount: Int = 0
    ): BoundedLearnerContext = when (taskType) {
        AiTaskType.TRANSLATION -> BoundedLearnerContext(
            targetLanguage = targetLanguage,
            preferredTone = preferredTone
        )
        AiTaskType.EXPLANATION,
        AiTaskType.LISTENING -> BoundedLearnerContext(
            targetLanguage = targetLanguage,
            preferredTone = preferredTone,
            focusArea = focusArea
        )
        AiTaskType.GRAMMAR,
        AiTaskType.ROLEPLAY,
        AiTaskType.EVALUATION -> BoundedLearnerContext(
            targetLanguage = targetLanguage,
            preferredTone = preferredTone,
            focusArea = focusArea,
            recurringPatternTags = recurringPatternTags.take(5),
            recentGuidedTurnCount = recentGuidedTurnCount.coerceAtLeast(0)
        )
    }
}

/**
 * Separate speaking evaluation dimensions so speech-to-text recognition errors
 * are never confused with learner language mistakes.
 */
enum class SpeakingSignalStatus(val label: String) {
    RELIABLE("Reliable"),
    UNCERTAIN("Uncertain"),
    NOT_MEASURED("Not measured")
}

data class SpeakingEvaluationSignals(
    val speechRecognition: SpeakingSignalStatus,
    val pronunciationNote: String? = null,
    val fluencyNote: String? = null,
    val grammarNote: String? = null,
    val relevanceNote: String? = null,
    val clarityNote: String? = null
) {
    val canEvaluateLearnerLanguage: Boolean
        get() = speechRecognition == SpeakingSignalStatus.RELIABLE
}
