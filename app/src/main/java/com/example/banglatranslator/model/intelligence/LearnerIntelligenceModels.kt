package com.example.banglatranslator.model.intelligence

import com.example.banglatranslator.model.tutor.ObjectiveProgressState

/**
 * Standardized, strictly metadata-only learning events shared across Bhasha AI features.
 *
 * Privacy invariant:
 * - Zero raw learner text, translated sentences, prompts, transcripts, or voice recordings.
 * - Only enums, bounded codes, booleans, and timestamps are permitted.
 */
sealed interface LearningEvent {
    val timestampEpochMs: Long

    data class TranslationCompleted(
        val languagePair: String,
        val tone: String,
        override val timestampEpochMs: Long = System.currentTimeMillis()
    ) : LearningEvent

    data class PracticeCompleted(
        val activityType: String,
        val scenarioCategory: String,
        val wasGuided: Boolean,
        val turnCount: Int,
        override val timestampEpochMs: Long = System.currentTimeMillis()
    ) : LearningEvent

    data class VocabularyReviewed(
        val reviewRating: String,
        override val timestampEpochMs: Long = System.currentTimeMillis()
    ) : LearningEvent

    data class ListeningCompleted(
        val comprehensionEvidence: String,
        val wasGuided: Boolean,
        override val timestampEpochMs: Long = System.currentTimeMillis()
    ) : LearningEvent

    data class SpeakingCompleted(
        val assessmentStatus: String,
        override val timestampEpochMs: Long = System.currentTimeMillis()
    ) : LearningEvent
}

/**
 * Lightweight unified learner snapshot built strictly from observable learning evidence.
 * Avoids personality labels, emotion claims, or official CEFR proficiency assertions.
 */
data class UnifiedLearnerProfile(
    val primaryFocusArea: String,
    val totalIndependentDemonstrations: Int,
    val totalGuidedTurns: Int,
    val weeklyCompletedLoops: Int,
    val weeklyGoalLoops: Int,
    val dueReviewCount: Int,
    val scenariosDemonstrated: Int
)

/**
 * Navigation target for a recommended action or daily mission step.
 */
enum class RecommendedTarget {
    ROLEPLAY,
    LISTEN,
    QUESTIONS,
    LOOPS,
    VOCAB,
    COACH
}

/**
 * Single evidence-based recommendation shown to guide the learner's next meaningful step.
 */
data class RecommendedAction(
    val id: String,
    val title: String,
    val rationale: String,
    val estimatedMinutes: Int,
    val target: RecommendedTarget,
    val scenarioId: String? = null
)

/**
 * One step inside the adaptive 10-minute Daily Communication Mission.
 */
data class DailyMissionStep(
    val id: String,
    val title: String,
    val detail: String,
    val estimatedMinutes: Int,
    val completed: Boolean,
    val target: RecommendedTarget,
    val scenarioId: String? = null
)

/**
 * Daily Communication Mission state persisted per local day index.
 */
data class DailyMissionSnapshot(
    val localDayIndex: Long,
    val themeLabel: String,
    val steps: List<DailyMissionStep>,
    val completedCount: Int,
    val totalCount: Int
) {
    val totalEstimatedMinutes: Int
        get() = steps.sumOf { it.estimatedMinutes }
}

/**
 * Opt-in human coaching suggestion triggered after repeated guided/struggle turns
 * in career, workplace, or interview scenarios.
 *
 * Privacy invariant:
 * - Lists ONLY shareable summary field labels (counts and skill states), never transcripts.
 */
data class CoachAssistSuggestion(
    val categoryLabel: String,
    val reasonSummary: String,
    val shareableFields: List<String>,
    val guidedCount: Int
)

/**
 * Metadata-only summary mirror suitable for optional Firestore sync
 * under `users/{userId}/communication_summary/{scenarioId}`.
 */
data class SkillEvidenceSummary(
    val scenarioId: String,
    val state: ObjectiveProgressState,
    val completedSessions: Int,
    val independentTurns: Int,
    val guidedTurns: Int,
    val updatedAtEpochMs: Long
)

/**
 * Metadata-only context from the most recent completed translation.
 * Zero raw source or translated text is ever stored.
 */
data class TranslationMeta(
    val languagePair: String,
    val tone: String,
    val timestampEpochMs: Long
)

/**
 * Aggregated counts of recent translations by register/tone.
 */
data class TranslationToneCounts(
    val formal: Int = 0,
    val neutral: Int = 0,
    val casual: Int = 0
) {
    val total: Int get() = formal + neutral + casual
}

/**
 * Tone- and progress-aware practice bridge displayed after a translation succeeds.
 */
data class TranslationPracticeSuggestion(
    val target: RecommendedTarget,
    val scenarioId: String? = null,
    val title: String,
    val subtitle: String,
    val reasonChip: String
)

/**
 * In-memory handoff contract passed when a learner explicitly taps "Practice in Tutor"
 * from a translation result. Never persisted raw in analytics events.
 */
data class TranslationLearningContext(
    val sourceText: String,
    val translatedText: String,
    val sourceLanguage: String,
    val targetLanguage: String,
    val selectedTone: String,
    val detectedContext: String?,
    val learningIntent: String
)

enum class TranslationConfidenceLevel(val label: String) {
    HIGH("Clear meaning"),
    MODERATE("Context helps"),
    NEEDS_CONTEXT("Needs more context")
}

data class TranslationConfidenceAssessment(
    val level: TranslationConfidenceLevel,
    val summary: String,
    val limitations: List<String>
)

data class GuideReferenceLink(
    val badge: String,
    val title: String,
    val detail: String,
    val suggestedFilter: String
)

/**
 * Distinguishes the five forms of evidence so users and analytics never treat
 * AI suggestions or deterministic hints as equivalent to independent mastery.
 */
enum class EvidenceOrigin(val label: String) {
    AI_SUGGESTION("AI suggestion"),
    HUMAN_REVIEWED("Human-reviewed material"),
    DETERMINISTIC_CHECK("Deterministic check"),
    AI_EVALUATED("AI evaluation"),
    INDEPENDENT_DEMONSTRATION("Independent demonstration")
}


