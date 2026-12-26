package com.example.banglatranslator.data.intelligence

import com.example.banglatranslator.model.RecurringError
import com.example.banglatranslator.model.tutor.ObjectiveProgressState
import com.example.banglatranslator.model.communication.ScenarioProgressRecord
import com.example.banglatranslator.model.intelligence.RecommendedTarget

enum class PlanRuleType(val label: String) {
    DUE_VOCABULARY("Due review"),
    RECURRING_ERROR("Recurring error"),
    GUIDED_TO_INDEPENDENT("Independent check"),
    INSUFFICIENT_EVIDENCE("Diagnostic start"),
    GOAL_PRIORITY("Goal focus")
}

data class DeterministicPlanTask(
    val id: String,
    val title: String,
    val reason: String,
    val ruleType: PlanRuleType,
    val estimatedMinutes: Int,
    val target: RecommendedTarget,
    val scenarioId: String? = null
)

/**
 * Pure, predictable rule engine powering Today's Learning Plan.
 * Every recommendation includes an explicit reason and never uses an LLM or
 * treats saved vocabulary or guided turns as independent mastery.
 */
object DeterministicPlanRules {

    fun buildTodaysPlan(
        dueVocabCount: Int,
        recurringErrors: List<RecurringError>,
        progressMap: Map<String, ScenarioProgressRecord>,
        totalCompletedSessions: Int,
        goal: LearningPlanGoal,
        dailyMinutes: Int = 10,
        maxTasks: Int = 3
    ): List<DeterministicPlanTask> {
        val candidates = mutableListOf<DeterministicPlanTask>()

        // Rule 1: Due spaced-repetition vocabulary items come first for active recall
        if (dueVocabCount > 0) {
            val plural = if (dueVocabCount == 1) "card" else "cards"
            candidates.add(
                DeterministicPlanTask(
                    id = "plan_due_vocab",
                    title = "Review $dueVocabCount due vocabulary $plural",
                    reason = "Scheduled spaced repetition is due now to strengthen active recall.",
                    ruleType = PlanRuleType.DUE_VOCABULARY,
                    estimatedMinutes = if (dueVocabCount >= 10) 4 else 2,
                    target = RecommendedTarget.VOCAB
                )
            )
        }

        // Rule 2: Verified repeated error (occurrences >= 2) triggers targeted practice
        val topRecurringError = recurringErrors
            .filter { it.occurrences >= 2 }
            .maxByOrNull { it.occurrences }
        if (topRecurringError != null) {
            val category = ErrorPatternAnalyzer.classifyCategory(topRecurringError)
            candidates.add(
                DeterministicPlanTask(
                    id = "plan_recurring_error",
                    title = "Practice ${category.label.lowercase()}: ${topRecurringError.pattern}",
                    reason = "This verified pattern appeared ${topRecurringError.occurrences} times in your history.",
                    ruleType = PlanRuleType.RECURRING_ERROR,
                    estimatedMinutes = 3,
                    target = RecommendedTarget.LOOPS
                )
            )
        }

        // Rule 3: Guided success without independent mastery triggers an unassisted retry
        val guidedOnlyScenario = progressMap.values
            .filter { it.guidedTurns > 0 && it.state != ObjectiveProgressState.PROVISIONALLY_DEMONSTRATED }
            .maxByOrNull { it.guidedTurns }
        if (guidedOnlyScenario != null) {
            val turnsLabel = if (guidedOnlyScenario.guidedTurns == 1) "turn" else "turns"
            candidates.add(
                DeterministicPlanTask(
                    id = "plan_guided_to_independent",
                    title = "Try one independent roleplay turn",
                    reason = "You completed ${guidedOnlyScenario.guidedTurns} guided $turnsLabel; an unassisted try builds real evidence.",
                    ruleType = PlanRuleType.GUIDED_TO_INDEPENDENT,
                    estimatedMinutes = 3,
                    target = RecommendedTarget.ROLEPLAY,
                    scenarioId = guidedOnlyScenario.scenarioId
                )
            )
        }

        // Rule 4: Insufficient evidence triggers a quick diagnostic roleplay
        if (totalCompletedSessions == 0 && guidedOnlyScenario == null) {
            val diagnosticScenarioId = goalScenarioId(goal)
            candidates.add(
                DeterministicPlanTask(
                    id = "plan_diagnostic",
                    title = "Start a short diagnostic roleplay",
                    reason = "There is not enough practice evidence yet to personalize difficulty.",
                    ruleType = PlanRuleType.INSUFFICIENT_EVIDENCE,
                    estimatedMinutes = 3,
                    target = RecommendedTarget.ROLEPLAY,
                    scenarioId = diagnosticScenarioId
                )
            )
        }

        // Rule 5: Goal priority fills remaining slots with relevant tasks
        if (candidates.size < maxTasks) {
            val goalTask = when (goal) {
                LearningPlanGoal.INTERVIEW -> DeterministicPlanTask(
                    id = "plan_goal_interview",
                    title = "Practice answering interview questions",
                    reason = "Matched to your Job Interviews goal.",
                    ruleType = PlanRuleType.GOAL_PRIORITY,
                    estimatedMinutes = 4,
                    target = RecommendedTarget.ROLEPLAY,
                    scenarioId = "interview_intro"
                )
                LearningPlanGoal.PROFESSIONAL -> DeterministicPlanTask(
                    id = "plan_goal_professional",
                    title = "Practice explaining a project delay",
                    reason = "Matched to your Professional English goal.",
                    ruleType = PlanRuleType.GOAL_PRIORITY,
                    estimatedMinutes = 4,
                    target = RecommendedTarget.ROLEPLAY,
                    scenarioId = "work_manager_delay"
                )
                LearningPlanGoal.UNIVERSITY -> DeterministicPlanTask(
                    id = "plan_goal_university",
                    title = "Build polite academic questions",
                    reason = "Matched to your University & Academic goal.",
                    ruleType = PlanRuleType.GOAL_PRIORITY,
                    estimatedMinutes = 3,
                    target = RecommendedTarget.QUESTIONS
                )
                LearningPlanGoal.EVERYDAY -> DeterministicPlanTask(
                    id = "plan_goal_everyday",
                    title = "Listen and paraphrase a short dialogue",
                    reason = "Matched to your Everyday Speaking goal.",
                    ruleType = PlanRuleType.GOAL_PRIORITY,
                    estimatedMinutes = 2,
                    target = RecommendedTarget.LISTEN
                )
            }
            if (candidates.none { it.scenarioId != null && it.scenarioId == goalTask.scenarioId && it.target == goalTask.target }) {
                candidates.add(goalTask)
            }
        }

        // Respect daily minute budget while always returning at least 1 actionable task
        val budget = dailyMinutes.coerceAtLeast(3)
        val result = mutableListOf<DeterministicPlanTask>()
        var usedMinutes = 0
        for (task in candidates) {
            if (result.size >= maxTasks) break
            if (result.isEmpty() || usedMinutes + task.estimatedMinutes <= budget) {
                result.add(task)
                usedMinutes += task.estimatedMinutes
            }
        }
        return result
    }

    private fun goalScenarioId(goal: LearningPlanGoal): String = when (goal) {
        LearningPlanGoal.INTERVIEW -> "interview_intro"
        LearningPlanGoal.PROFESSIONAL -> "work_manager_delay"
        LearningPlanGoal.UNIVERSITY -> "empathy_friend_exam"
        LearningPlanGoal.EVERYDAY -> "daily_apology_misunderstanding"
    }
}

/**
 * The signature 7-step Translation-to-Practice learning cycle.
 */
enum class SevenStepJourneyStage(
    val order: Int,
    val label: String
) {
    TRANSLATE(1, "Translate"),
    UNDERSTAND(2, "Understand"),
    LISTEN(3, "Listen"),
    SAVE(4, "Save"),
    ROLEPLAY(5, "Roleplay"),
    FEEDBACK(6, "Feedback"),
    DEMONSTRATE(7, "Demonstrate")
}

data class SevenStepJourneySnapshot(
    val completedStages: Set<SevenStepJourneyStage>,
    val nextStage: SevenStepJourneyStage?,
    val summary: String
) {
    val completedCount: Int get() = completedStages.size
    val totalCount: Int get() = SevenStepJourneyStage.entries.size
}

object SevenStepJourneyEvaluator {

    fun evaluate(
        hasTranslation: Boolean,
        hasUnderstoodExplanation: Boolean,
        hasListeningActivity: Boolean,
        hasSavedVocab: Boolean,
        hasRoleplayAttempt: Boolean,
        hasFeedbackEvidence: Boolean,
        hasIndependentDemonstration: Boolean
    ): SevenStepJourneySnapshot {
        val completed = buildSet {
            if (hasTranslation) add(SevenStepJourneyStage.TRANSLATE)
            if (hasUnderstoodExplanation) add(SevenStepJourneyStage.UNDERSTAND)
            if (hasListeningActivity) add(SevenStepJourneyStage.LISTEN)
            if (hasSavedVocab) add(SevenStepJourneyStage.SAVE)
            if (hasRoleplayAttempt) add(SevenStepJourneyStage.ROLEPLAY)
            if (hasFeedbackEvidence) add(SevenStepJourneyStage.FEEDBACK)
            if (hasIndependentDemonstration) add(SevenStepJourneyStage.DEMONSTRATE)
        }
        val next = SevenStepJourneyStage.entries.firstOrNull { it !in completed }
        val summary = when {
            next == null -> "All 7 steps practiced. Repeat in a new scenario to reinforce independent use."
            completed.isEmpty() -> "Start by translating a real sentence you want to use."
            else -> "${completed.size} of ${SevenStepJourneyStage.entries.size} steps recorded · Next: ${next.label}"
        }
        return SevenStepJourneySnapshot(
            completedStages = completed,
            nextStage = next,
            summary = summary
        )
    }
}
