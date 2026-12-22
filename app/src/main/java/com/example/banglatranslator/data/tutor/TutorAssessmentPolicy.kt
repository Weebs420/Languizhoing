package com.example.banglatranslator.data.tutor

import com.example.banglatranslator.model.tutor.CriterionScore
import com.example.banglatranslator.model.tutor.GrammarObjective
import com.example.banglatranslator.model.tutor.LearningEvidence
import com.example.banglatranslator.model.tutor.ObjectiveProgressState
import com.example.banglatranslator.model.tutor.TutorAssessment

data class AttemptEvidenceRecord(
    val attemptId: String,
    val objectiveId: String,
    val promptId: String,
    val evidence: LearningEvidence,
    val evaluatedAt: Long,
    val criterionScores: List<CriterionScore>
)

data class ObjectiveProgressSummary(
    val objectiveId: String,
    val state: ObjectiveProgressState,
    val hintedAttempts: Int,
    val independentAttempts: Int,
    val nextReviewAt: Long?
)

/**
 * Deterministic policy engine owning durable learning-state transitions.
 * - Corrections or explanations alone never count as assessments.
 * - Hinted practice never counts as independent mastery evidence.
 * - Never invents a CEFR level or percentage score from model prose.
 */
object TutorAssessmentPolicy {
    const val REVIEW_INTERVAL_PRACTISING_MS = 24L * 60 * 60 * 1000 // 24 hours
    const val REVIEW_INTERVAL_DEMONSTRATED_MS = 3L * 24 * 60 * 60 * 1000 // 3 days
    const val MIN_PASSING_SCORE = 3 // out of 4 on every criterion

    fun validateAssessment(
        assessment: TutorAssessment,
        objective: GrammarObjective
    ): Boolean {
        val allowedIds = objective.rubric.map { it.id }.toSet()
        if (assessment.criteria.isEmpty()) return false
        val seen = mutableSetOf<String>()
        return assessment.criteria.all { score ->
            score.criterionId in allowedIds &&
                seen.add(score.criterionId) &&
                score.score in 0..4 &&
                score.evidenceText.trim().isNotEmpty()
        }
    }

    fun isPassingAttempt(scores: List<CriterionScore>): Boolean {
        if (scores.isEmpty()) return false
        return scores.all { it.score >= MIN_PASSING_SCORE }
    }

    fun deriveErrorCodes(
        objectiveId: String,
        scores: List<CriterionScore>
    ): List<String> = scores
        .filter { it.score <= 2 }
        .map { "${objectiveId}.${it.criterionId}" }

    fun evaluateProgress(
        objectiveId: String,
        attempts: List<AttemptEvidenceRecord>,
        nowMs: Long = System.currentTimeMillis()
    ): ObjectiveProgressSummary {
        val relevant = attempts
            .filter { it.objectiveId == objectiveId }
            .sortedBy { it.evaluatedAt }

        if (relevant.isEmpty()) {
            return ObjectiveProgressSummary(
                objectiveId = objectiveId,
                state = ObjectiveProgressState.NOT_ASSESSED,
                hintedAttempts = 0,
                independentAttempts = 0,
                nextReviewAt = null
            )
        }

        val hintedCount = relevant.count { it.evidence == LearningEvidence.HINTED }
        val independent = relevant.filter { it.evidence == LearningEvidence.INDEPENDENT }
        val passingIndependentPrompts = independent
            .filter { isPassingAttempt(it.criterionScores) }
            .map { it.promptId }
            .toSet()

        val lastAttempt = relevant.last()
        val lastIndependentPassed = independent.lastOrNull()?.let { isPassingAttempt(it.criterionScores) } == true

        val nextReviewAt = if (passingIndependentPrompts.isNotEmpty() && lastIndependentPassed) {
            lastAttempt.evaluatedAt + REVIEW_INTERVAL_DEMONSTRATED_MS
        } else {
            lastAttempt.evaluatedAt + REVIEW_INTERVAL_PRACTISING_MS
        }

        val state = when {
            nowMs >= nextReviewAt -> ObjectiveProgressState.REVIEW_DUE
            passingIndependentPrompts.isNotEmpty() && lastIndependentPassed ->
                ObjectiveProgressState.PROVISIONALLY_DEMONSTRATED
            else -> ObjectiveProgressState.PRACTISING
        }

        return ObjectiveProgressSummary(
            objectiveId = objectiveId,
            state = state,
            hintedAttempts = hintedCount,
            independentAttempts = independent.size,
            nextReviewAt = nextReviewAt
        )
    }

    /**
     * Light heuristic to preserve exercise state when a learner asks a clarification
     * question instead of answering the active prompt.
     */
    fun isClarificationQuestion(message: String): Boolean {
        val trimmed = message.trim().lowercase()
        if (trimmed.isEmpty()) return false
        if (trimmed.endsWith("?")) return true
        val prefixes = listOf("why ", "what does ", "how do ", "can you explain", "meaning of ", "explain ")
        return prefixes.any { trimmed.startsWith(it) }
    }
}
