package com.example.banglatranslator.analytics

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Coarse product analytics taxonomy for measuring product health without
 * capturing raw learner sentences, prompts, transcripts, or voice recordings.
 */
enum class AnalyticsCategory(val label: String) {
    ACQUISITION("Acquisition"),
    ENGAGEMENT("Engagement"),
    LEARNING("Learning"),
    AI_QUALITY("AI quality"),
    BUSINESS("Business")
}

/**
 * Ordered 9-stage activation and retention funnel.
 */
enum class LearningFunnelStage(
    val order: Int,
    val label: String,
    val category: AnalyticsCategory
) {
    APP_INSTALL(1, "App install", AnalyticsCategory.ACQUISITION),
    ONBOARDING(2, "Onboarding", AnalyticsCategory.ACQUISITION),
    FIRST_TRANSLATION(3, "First translation", AnalyticsCategory.ENGAGEMENT),
    FIRST_EXPLANATION(4, "First explanation", AnalyticsCategory.ENGAGEMENT),
    FIRST_PRACTICE(5, "First practice", AnalyticsCategory.LEARNING),
    FIRST_VOCAB_SAVE(6, "First vocab save", AnalyticsCategory.LEARNING),
    FIRST_REVIEW(7, "First review", AnalyticsCategory.LEARNING),
    DAY_7_RETURN(8, "Day 7 return", AnalyticsCategory.ENGAGEMENT),
    SUBSCRIPTION(9, "Subscription", AnalyticsCategory.BUSINESS)
}

/**
 * Learner feedback options on a suggested next activity.
 * Stored strictly as preference metadata and never counted as mastery evidence.
 */
enum class RecommendationFeedbackOption(val label: String) {
    USEFUL("Useful"),
    NOT_RELEVANT("Not relevant"),
    TOO_DIFFICULT("Too difficult"),
    TOO_EASY("Too easy"),
    ALREADY_KNOW("Already know")
}

data class RecommendationFeedbackRecord(
    val recommendationKey: String,
    val option: RecommendationFeedbackOption,
    val recordedAtMs: Long
) {
    /** Always false: subjective feedback tunes suggestions but never proves skill mastery. */
    val countsAsMasteryEvidence: Boolean = false
}

/**
 * Observational learning outcome counts and safe ratios.
 * Avoids causal claims, fluency percentages, or fabricated grades.
 */
data class LearningOutcomeSnapshot(
    val guidedAttempts: Int = 0,
    val independentAttempts: Int = 0,
    val independentSuccesses: Int = 0,
    val completedLoops: Int = 0,
    val vocabularySavedCount: Int = 0,
    val vocabularyReviewedCount: Int = 0,
    val activeDaysLast7: Int = 0,
    val independentSuccessRate: Float = 0f,
    val guidedToIndependentRatio: Float = 0f,
    val note: String = "Observational counts only. Ratios describe recent attempts, not guaranteed fluency or causation."
)

/**
 * In-memory metadata tracker for funnel progression, safe outcome snapshots,
 * and optional recommendation feedback.
 */
object LearningOutcomeTracker {

    private const val MAX_FEEDBACK_RECORDS = 100

    private val _completedFunnelStages = MutableStateFlow<Set<LearningFunnelStage>>(emptySet())
    val completedFunnelStages: StateFlow<Set<LearningFunnelStage>> = _completedFunnelStages.asStateFlow()

    private val _feedbackRecords = MutableStateFlow<List<RecommendationFeedbackRecord>>(emptyList())
    val feedbackRecords: StateFlow<List<RecommendationFeedbackRecord>> = _feedbackRecords.asStateFlow()

    fun recordFunnelStage(stage: LearningFunnelStage) {
        _completedFunnelStages.value = _completedFunnelStages.value + stage
    }

    fun recordRecommendationFeedback(
        recommendationKey: String,
        option: RecommendationFeedbackOption,
        nowMs: Long = System.currentTimeMillis()
    ) {
        val safeKey = recommendationKey.trim().take(64).ifEmpty { "default" }
        val entry = RecommendationFeedbackRecord(
            recommendationKey = safeKey,
            option = option,
            recordedAtMs = nowMs
        )
        _feedbackRecords.value = (_feedbackRecords.value + entry).takeLast(MAX_FEEDBACK_RECORDS)
    }

    fun latestFeedbackFor(recommendationKey: String): RecommendationFeedbackOption? {
        val safeKey = recommendationKey.trim().take(64).ifEmpty { "default" }
        return _feedbackRecords.value.lastOrNull { it.recommendationKey == safeKey }?.option
    }

    fun computeOutcomeSnapshot(
        guidedAttempts: Int,
        independentAttempts: Int,
        independentSuccesses: Int,
        completedLoops: Int = 0,
        vocabularySavedCount: Int = 0,
        vocabularyReviewedCount: Int = 0,
        activeDaysLast7: Int = 0
    ): LearningOutcomeSnapshot {
        val safeGuided = guidedAttempts.coerceAtLeast(0)
        val safeIndependent = independentAttempts.coerceAtLeast(0)
        val safeSuccesses = independentSuccesses.coerceIn(0, safeIndependent)
        val successRate = if (safeIndependent == 0) {
            0f
        } else {
            (safeSuccesses.toFloat() / safeIndependent.toFloat()).coerceIn(0f, 1f)
        }
        val guidedToIndependent = if (safeGuided == 0) {
            0f
        } else {
            safeIndependent.toFloat() / safeGuided.toFloat()
        }
        return LearningOutcomeSnapshot(
            guidedAttempts = safeGuided,
            independentAttempts = safeIndependent,
            independentSuccesses = safeSuccesses,
            completedLoops = completedLoops.coerceAtLeast(0),
            vocabularySavedCount = vocabularySavedCount.coerceAtLeast(0),
            vocabularyReviewedCount = vocabularyReviewedCount.coerceAtLeast(0),
            activeDaysLast7 = activeDaysLast7.coerceIn(0, 7),
            independentSuccessRate = successRate,
            guidedToIndependentRatio = guidedToIndependent
        )
    }

    fun clearLocalMetadata(): Int {
        val feedbackCount = _feedbackRecords.value.size
        _feedbackRecords.value = emptyList()
        _completedFunnelStages.value = emptySet()
        return feedbackCount
    }

    fun resetForTest() {
        _completedFunnelStages.value = emptySet()
        _feedbackRecords.value = emptyList()
    }
}
