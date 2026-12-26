package com.example.banglatranslator.data.intelligence

/**
 * Steps of the core connected learning loop spanning the three architectural layers:
 * Communication (Translate/Understand) -> Learning (Practice/Remember) -> Intelligence.
 */
enum class JourneyLoopStep(
    val order: Int,
    val label: String,
    val layerLabel: String
) {
    TRANSLATE(1, "Translate", "Communication"),
    UNDERSTAND(2, "Understand", "Communication"),
    PRACTICE(3, "Practice", "Learning"),
    REMEMBER(4, "Remember", "Intelligence")
}

data class JourneyLoopSnapshot(
    val completedSteps: Set<JourneyLoopStep>,
    val nextStep: JourneyLoopStep?,
    val summary: String
) {
    val completedCount: Int get() = completedSteps.size
    val totalCount: Int get() = JourneyLoopStep.entries.size
    val isFullLoopComplete: Boolean get() = completedCount == totalCount
}

/**
 * Computes a deterministic, metadata-only view of the learner's current journey loop.
 * Never fabricates fluency scores or counts saved words as independent mastery.
 */
object LearnerJourneyCoordinator {

    fun evaluateLoop(
        hasTranslation: Boolean,
        hasExplanationOrGuide: Boolean,
        hasPracticeAttempt: Boolean,
        hasReviewOrIndependentEvidence: Boolean
    ): JourneyLoopSnapshot {
        val done = buildSet {
            if (hasTranslation) add(JourneyLoopStep.TRANSLATE)
            if (hasExplanationOrGuide) add(JourneyLoopStep.UNDERSTAND)
            if (hasPracticeAttempt) add(JourneyLoopStep.PRACTICE)
            if (hasReviewOrIndependentEvidence) add(JourneyLoopStep.REMEMBER)
        }
        val next = JourneyLoopStep.entries.firstOrNull { it !in done }
        val summary = when {
            next == null -> "All 4 loop steps recorded. Continue practicing independently to build varied evidence."
            done.isEmpty() -> "Start by translating a real sentence you need to use."
            else -> "${done.size} of ${JourneyLoopStep.entries.size} loop steps recorded. Next step: ${next.label}."
        }
        return JourneyLoopSnapshot(
            completedSteps = done,
            nextStep = next,
            summary = summary
        )
    }
}
