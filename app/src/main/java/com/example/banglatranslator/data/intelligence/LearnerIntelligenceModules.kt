package com.example.banglatranslator.data.intelligence

import com.example.banglatranslator.model.CoachSkill
import com.example.banglatranslator.model.RecurringError

/**
 * Deterministic next-activity recommendations using observable learning evidence.
 * Avoids relying on opaque scores or treating saved word counts as proficiency.
 */
sealed interface LearningRecommendation {
    val label: String
    val rationale: String

    data object Listening : LearningRecommendation {
        override val label = "Listening practice"
        override val rationale = "Focus on catching spoken meaning before reading transcripts."
    }

    data object Grammar : LearningRecommendation {
        override val label = "Grammar revision"
        override val rationale = "Review the recurring pattern with one clear example, then try again."
    }

    data object IndependentPractice : LearningRecommendation {
        override val label = "Independent challenge"
        override val rationale = "You succeeded with hints—try a similar task on your own."
    }

    data object Revision : LearningRecommendation {
        override val label = "Due revision"
        override val rationale = "Review scheduled cards to strengthen active recall."
    }

    data object NewPractice : LearningRecommendation {
        override val label = "New scenario practice"
        override val rationale = "Apply your skills in a fresh real-life conversation."
    }
}

data class LearnerEvidenceSnapshot(
    val needsListeningPractice: Boolean = false,
    val needsGrammarRevision: Boolean = false,
    val guidedSuccesses: Int = 0,
    val independentSuccesses: Int = 0,
    val independentFailures: Int = 0,
    val variedContextsCount: Int = 0,
    val reviewItemsDue: Int = 0
)

/**
 * Adaptive difficulty decision grounded in repeated, varied evidence.
 * Never increases difficulty after a single successful response.
 */
enum class DifficultyAdjustment(val label: String, val guidance: String) {
    STEP_DOWN("Step down", "Break the task into a smaller example with a brief explanation."),
    HOLD_GUIDED("Stay guided", "Practice a similar guided task until the pattern feels comfortable."),
    HOLD_STEADY("Keep level", "Gather more varied evidence before changing difficulty."),
    STEP_UP("Level up", "Try a more challenging independent scenario in a new context.")
}

object AdaptiveRecommendationEngine {

    fun recommendNextActivity(evidence: LearnerEvidenceSnapshot): LearningRecommendation = when {
        evidence.needsListeningPractice -> LearningRecommendation.Listening
        evidence.needsGrammarRevision -> LearningRecommendation.Grammar
        evidence.guidedSuccesses > 0 && evidence.independentSuccesses == 0 -> LearningRecommendation.IndependentPractice
        evidence.reviewItemsDue > 0 -> LearningRecommendation.Revision
        else -> LearningRecommendation.NewPractice
    }

    /**
     * Requires at least 3 independent successes across 2+ contexts before stepping up.
     */
    fun recommendDifficulty(evidence: LearnerEvidenceSnapshot): DifficultyAdjustment = when {
        evidence.independentFailures >= 2 && evidence.independentSuccesses == 0 -> DifficultyAdjustment.STEP_DOWN
        evidence.guidedSuccesses > 0 && evidence.independentSuccesses == 0 -> DifficultyAdjustment.HOLD_GUIDED
        evidence.independentSuccesses >= 3 && evidence.variedContextsCount >= 2 -> DifficultyAdjustment.STEP_UP
        else -> DifficultyAdjustment.HOLD_STEADY
    }
}

enum class ErrorDiagnosisCategory(val label: String) {
    GRAMMAR("Grammar"),
    WORD_CHOICE("Word choice"),
    SENTENCE_STRUCTURE("Sentence structure"),
    TONE_REGISTER("Tone & register"),
    PRONUNCIATION("Pronunciation"),
    LISTENING("Listening")
}

data class DiagnosedErrorSummary(
    val error: RecurringError,
    val category: ErrorDiagnosisCategory,
    val isRecurring: Boolean,
    val diagnosisLabel: String
)

/**
 * Classifies tutor error records into clear learning categories and enforces the
 * safeguard that a single occurrence is never labeled as a recurring weakness.
 */
object ErrorPatternAnalyzer {

    fun classifyCategory(error: RecurringError): ErrorDiagnosisCategory {
        val combined = "${error.pattern} ${error.explanation}".lowercase()
        return when {
            error.skill == CoachSkill.PRONUNCIATION || combined.contains("pronounc") || combined.contains("sound") || combined.contains("stress") || combined.contains("intonation") ->
                ErrorDiagnosisCategory.PRONUNCIATION
            error.skill == CoachSkill.LISTENING || combined.contains("listen") || combined.contains("heard") || combined.contains("audio") || combined.contains("misheard") ->
                ErrorDiagnosisCategory.LISTENING
            combined.contains("tone") || combined.contains("formal") || combined.contains("casual") ||
                combined.contains("polite") || combined.contains("register") || combined.contains("apni") ||
                combined.contains("tumi") || combined.contains("tui") ->
                ErrorDiagnosisCategory.TONE_REGISTER
            combined.contains("word order") || combined.contains("order") || combined.contains("structure") ||
                combined.contains("fragment") || combined.contains("question form") ->
                ErrorDiagnosisCategory.SENTENCE_STRUCTURE
            error.skill == CoachSkill.VOCABULARY || combined.contains("word choice") || combined.contains("vocabulary") ||
                combined.contains("phrase") || combined.contains("meaning") ->
                ErrorDiagnosisCategory.WORD_CHOICE
            else -> ErrorDiagnosisCategory.GRAMMAR
        }
    }

    fun diagnose(error: RecurringError): DiagnosedErrorSummary {
        val recurring = error.occurrences >= 2
        val category = classifyCategory(error)
        return DiagnosedErrorSummary(
            error = error,
            category = category,
            isRecurring = recurring,
            diagnosisLabel = if (recurring) "Recurring · ${error.occurrences}x" else "Single slip · Watching"
        )
    }

    fun countByCategory(errors: List<RecurringError>): Map<ErrorDiagnosisCategory, Int> =
        errors.groupingBy { classifyCategory(it) }.eachCount()
}

enum class LearningPlanGoal(val label: String) {
    PROFESSIONAL("Professional English"),
    UNIVERSITY("University & Academic"),
    INTERVIEW("Job Interviews"),
    EVERYDAY("Everyday Speaking")
}

data class DailyPlanItem(
    val dayName: String,
    val activityTitle: String,
    val durationMinutes: Int,
    val focusTag: String
)

data class PersonalLearningPlan(
    val goal: LearningPlanGoal,
    val dailyMinutes: Int,
    val days: List<DailyPlanItem>,
    val adaptationNote: String
)

/**
 * Generates an adaptive 7-day study schedule driven by learner goal, daily time budget,
 * and current error/guided evidence counts.
 */
object PersonalLearningPlanGenerator {

    val supportedDailyMinutes = listOf(5, 10, 15, 20)

    fun generate(
        goal: LearningPlanGoal,
        dailyMinutes: Int,
        recurringErrorCount: Int = 0,
        guidedTurnCount: Int = 0
    ): PersonalLearningPlan {
        val safeMinutes = dailyMinutes.coerceIn(5, 30)
        val extraErrorFocus = recurringErrorCount > 0
        val extraIndependentFocus = guidedTurnCount >= 2

        val days = when (goal) {
            LearningPlanGoal.PROFESSIONAL -> listOf(
                DailyPlanItem("Monday", "Professional vocabulary", safeMinutes, "Vocab"),
                DailyPlanItem("Tuesday", "Workplace listening", safeMinutes, "Listen"),
                DailyPlanItem("Wednesday", if (extraErrorFocus) "Recurring error revision" else "Question building", safeMinutes, if (extraErrorFocus) "Errors" else "Questions"),
                DailyPlanItem("Thursday", "Manager & meeting roleplay", safeMinutes, "Roleplay"),
                DailyPlanItem("Friday", "Speaking follow-up", safeMinutes, "Speak"),
                DailyPlanItem("Saturday", "Error & phrase review", safeMinutes, "Review"),
                DailyPlanItem("Sunday", if (extraIndependentFocus) "Unassisted workplace challenge" else "Independent communication challenge", safeMinutes, "Independent")
            )
            LearningPlanGoal.UNIVERSITY -> listOf(
                DailyPlanItem("Monday", "Academic expressions", safeMinutes, "Vocab"),
                DailyPlanItem("Tuesday", "Lecture & discussion listening", safeMinutes, "Listen"),
                DailyPlanItem("Wednesday", "Clarification questions", safeMinutes, "Questions"),
                DailyPlanItem("Thursday", "Presentation Q&A roleplay", safeMinutes, "Roleplay"),
                DailyPlanItem("Friday", "Group project speaking", safeMinutes, "Speak"),
                DailyPlanItem("Saturday", "Error & tone review", safeMinutes, "Review"),
                DailyPlanItem("Sunday", "Independent seminar response", safeMinutes, "Independent")
            )
            LearningPlanGoal.INTERVIEW -> listOf(
                DailyPlanItem("Monday", "Strengths & action verbs", safeMinutes, "Vocab"),
                DailyPlanItem("Tuesday", "Interview question listening", safeMinutes, "Listen"),
                DailyPlanItem("Wednesday", "Follow-up questions to ask", safeMinutes, "Questions"),
                DailyPlanItem("Thursday", "Guided interview mock", safeMinutes, "Roleplay"),
                DailyPlanItem("Friday", "Clear answer pacing", safeMinutes, "Speak"),
                DailyPlanItem("Saturday", if (extraErrorFocus) "Fix recurring interview slips" else "Tone & clarity review", safeMinutes, "Review"),
                DailyPlanItem("Sunday", "Independent interview turn", safeMinutes, "Independent")
            )
            LearningPlanGoal.EVERYDAY -> listOf(
                DailyPlanItem("Monday", "Daily phrases & idioms", safeMinutes, "Vocab"),
                DailyPlanItem("Tuesday", "Short dialogue listening", safeMinutes, "Listen"),
                DailyPlanItem("Wednesday", "Natural follow-up questions", safeMinutes, "Questions"),
                DailyPlanItem("Thursday", "Everyday chat roleplay", safeMinutes, "Roleplay"),
                DailyPlanItem("Friday", "Polite apologies & empathy", safeMinutes, "Speak"),
                DailyPlanItem("Saturday", "Due flashcard review", safeMinutes, "Review"),
                DailyPlanItem("Sunday", "Independent real-life reply", safeMinutes, "Independent")
            )
        }

        val note = when {
            extraErrorFocus && extraIndependentFocus ->
                "Adjusted for $recurringErrorCount recurring ${if (recurringErrorCount == 1) "pattern" else "patterns"} and extra unassisted practice."
            extraErrorFocus ->
                "Wednesday & Saturday highlight your $recurringErrorCount recurring ${if (recurringErrorCount == 1) "pattern" else "patterns"}."
            extraIndependentFocus ->
                "Sunday focuses on completing one scenario turn without hints."
            else ->
                "Balanced $safeMinutes min/day rhythm built around ${goal.label.lowercase()}."
        }

        return PersonalLearningPlan(
            goal = goal,
            dailyMinutes = safeMinutes,
            days = days,
            adaptationNote = note
        )
    }
}
