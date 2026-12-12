package com.example.banglatranslator.model

import androidx.compose.runtime.Immutable

/**
 * Internal Neuropsychology UX Model: Don Norman's Three Levels of Processing
 * - VISCERAL:   Lowest level — control of simple muscles & sensing state of world and body.
 * - BEHAVIORAL: About expectations — sensitive to action sequence expectations & feedback interpretations.
 * - REFLECTIVE: Goal- and plan-setting activity — comparing expectations with what actually happened.
 *
 * Strictly internal model — neuropsychology jargon is hidden from consumer UI.
 */
enum class ProcessingLevel(
    val levelNumber: Int,
    val title: String,
    val coreDefinition: String,
    val appFocus: String
) {
    VISCERAL(
        levelNumber = 1,
        title = "Visceral Level",
        coreDefinition = "Lowest level: control of simple muscles and sensing the state of the world and body.",
        appFocus = "Tactile micro-haptics, crisp press feedback, voice waveform calm & clean color balance."
    ),
    BEHAVIORAL(
        levelNumber = 2,
        title = "Behavioral Level",
        coreDefinition = "Sensitive to expectations of the action sequence and interpretations of feedback.",
        appFocus = "Execution preview pills, <400ms shimmer speed, confidence badges & instant tone recovery."
    ),
    REFLECTIVE(
        levelNumber = 3,
        title = "Reflective Level",
        coreDefinition = "Goal- and plan-setting activity affected by comparing expectations with what actually happened.",
        appFocus = "Zero-jargon Learning Recap comparing user goals & expectations against real practice progress."
    )
}

enum class TactileCueProfile(val purpose: String) {
    LIGHT_SELECTION("Language swap, tone chip, or filter tap"),
    EXECUTION_CONFIRM("Translate trigger or flashcard recall tap"),
    OUTCOME_SUCCESS("Copy confirmation or intent match verified"),
    GENTLE_CORRECTION("Mismatch recovery or Needs Review flashcard tap")
}

@Immutable
data class ProcessingLevelSpec(
    val level: ProcessingLevel,
    val bhashaAiExecution: String,
    val balancedScope: String,
    val primaryKpi: String
)

@Immutable
data class LearningRecapSnapshot(
    val totalPracticeActions: Int = 0,
    val reviewedWordsCount: Int = 0,
    val masteredWordsCount: Int = 0,
    val goalMatchConfirmations: Int = 0,
    val currentStreakDays: Int = 0,
    val expectationVsOutcomeHeadline: String = "Set a small goal for today",
    val expectationVsOutcomeSummary: String = "Translate one real phrase or review 3 flashcards to see your progress recap.",
    val recommendedNextStep: String = "Review due flashcards",
    val goalProgressFraction: Float = 0f
)
