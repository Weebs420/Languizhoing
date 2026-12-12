package com.example.banglatranslator.model

import androidx.compose.runtime.Immutable

/**
 * Internal UX Cognitive Architecture: Don Norman's Seven Stages of Action
 * - 1 stage for goals:      Goal (form the goal)
 * - 3 stages for execution: Plan, Specify, Perform
 * - 3 stages for evaluation: Perceive, Interpret, Compare
 *
 * Strictly internal UX model — academic terminology is hidden from consumer UI.
 */
enum class ActionGulf(
    val title: String,
    val stageCountLabel: String
) {
    GOAL_FORMATION("Goal Formation", "1 stage for goals"),
    GULF_OF_EXECUTION("Gulf of Execution", "3 stages for execution"),
    GULF_OF_EVALUATION("Gulf of Evaluation", "3 stages for evaluation")
}

enum class ActionStage(
    val stageNumber: Int,
    val gulf: ActionGulf,
    val title: String,
    val cognitiveQuestion: String
) {
    GOAL(
        stageNumber = 1,
        gulf = ActionGulf.GOAL_FORMATION,
        title = "Goal (form the goal)",
        cognitiveQuestion = "What do I want to say, to whom, and with what social respect?"
    ),
    PLAN(
        stageNumber = 2,
        gulf = ActionGulf.GULF_OF_EXECUTION,
        title = "Plan (the action)",
        cognitiveQuestion = "Which language direction, tone, and mode fits my communication goal?"
    ),
    SPECIFY(
        stageNumber = 3,
        gulf = ActionGulf.GULF_OF_EXECUTION,
        title = "Specify (an action sequence)",
        cognitiveQuestion = "Are my phrase, target language, and tone register properly lined up?"
    ),
    PERFORM(
        stageNumber = 4,
        gulf = ActionGulf.GULF_OF_EXECUTION,
        title = "Perform (the action sequence)",
        cognitiveQuestion = "Execute the translation cleanly with immediate visual acknowledgment."
    ),
    PERCEIVE(
        stageNumber = 5,
        gulf = ActionGulf.GULF_OF_EVALUATION,
        title = "Perceive (the state of the world)",
        cognitiveQuestion = "Did the translation appear clearly with audio, script, and dialect cues?"
    ),
    INTERPRET(
        stageNumber = 6,
        gulf = ActionGulf.GULF_OF_EVALUATION,
        title = "Interpret (the perception)",
        cognitiveQuestion = "What literal words and cultural honorifics does this result actually convey?"
    ),
    COMPARE(
        stageNumber = 7,
        gulf = ActionGulf.GULF_OF_EVALUATION,
        title = "Compare (the outcome with the goal)",
        cognitiveQuestion = "Does this phrasing match my original intent, or should I compare another tone?"
    )
}

@Immutable
data class ActionStageSpec(
    val stage: ActionStage,
    val bhashaAiJourneyStep: String,
    val frictionMitigated: String,
    val consumerUiBridge: String
)

@Immutable
data class ExecutionPreviewSnapshot(
    val hasInput: Boolean,
    val routeSummary: String,
    val toneSummary: String,
    val deliveryModeLabel: String,
    val suggestedTone: Tone? = null,
    val suggestedToneCue: String? = null
)

@Immutable
data class EvaluationMatchSnapshot(
    val headline: String,
    val registerDetail: String,
    val nuanceDetail: String,
    val alternateTone: Tone,
    val alternateToneLabel: String,
    val isGoalConfirmed: Boolean
)
