package com.example.banglatranslator.model.communication

import com.example.banglatranslator.model.tutor.LearningEvidence

/**
 * Shared practice mode contract aligned with the unified AI Tutor architecture.
 * Each mode carries its own distinct evaluation rules and response format.
 */
enum class PracticeMode(val label: String) {
    GENERAL_CHAT("Chat Tutor"),
    ROLEPLAY("Roleplay"),
    ACTIVE_LISTENING("Active Listening"),
    QUESTION_BUILDER("Question Builder"),
    PARAPHRASING("Paraphrasing"),
    EMPATHY_PRACTICE("Empathy Practice"),
    SPEAKING_PRACTICE("Speaking Practice")
}

enum class QuestionSkillType(val label: String) {
    OPEN_ENDED("Open-ended"),
    CLARIFICATION("Clarification"),
    FOLLOW_UP("Follow-up"),
    REFLECTIVE("Reflective"),
    POLITE_EMBEDDED("Polite / Embedded")
}

data class QuestionBuilderExercise(
    val id: String,
    val title: String,
    val situationContext: String,
    val speakerLine: String,
    val targetSkill: QuestionSkillType,
    val instruction: String,
    val guidedHint: String,
    val sampleValidQuestions: List<String>,
    val topicKeywords: List<String>
)

data class QuestionEvaluationResult(
    val learnerQuestion: String,
    val isQuestionForm: Boolean,
    val isOpenEnded: Boolean,
    val isPoliteOrEmbedded: Boolean,
    val isRelevant: Boolean,
    val grammarNote: String,
    val naturalnessNote: String,
    val whatWasDoneWell: String,
    val oneImprovement: String,
    val improvedExamples: List<String>,
    val evidence: LearningEvidence
)

data class ListeningDialogueTurn(
    val speaker: String,
    val line: String
)

data class ListeningComprehensionOption(
    val id: String,
    val text: String,
    val isCorrect: Boolean,
    val rationale: String
)

data class ActiveListeningExercise(
    val id: String,
    val title: String,
    val categoryLabel: String,
    val difficultyHint: String, // Content hint only, never a learner CEFR claim
    val dialogue: List<ListeningDialogueTurn>,
    val mainProblemPrompt: String,
    val comprehensionOptions: List<ListeningComprehensionOption>,
    val paraphrasePrompt: String,
    val paraphraseKeywords: List<String>,
    val speakerIntentionHint: String,
    val sampleParaphrase: String,
    val keyPhrase: KeyPhraseTakeaway
)

data class ListeningParaphraseFeedback(
    val capturedCoreIdea: Boolean,
    val verdictTitle: String,
    val explanation: String,
    val sampleParaphrase: String,
    val evidence: LearningEvidence
)

/**
 * Privacy-safe structured analytics payload.
 * Never includes raw learner text, prompts, transcripts, or auth tokens.
 */
data class SafePracticeAnalyticsEvent(
    val event: String,
    val mode: PracticeMode,
    val scenarioCategory: String,
    val difficultyHint: String,
    val turnCount: Int,
    val completed: Boolean,
    val assistedAttempts: Int,
    val timestampEpochMs: Long
)

data class WeeklyLoopSnapshot(
    val weeklyCompletedLoops: Int = 0,
    val weeklyGoalLoops: Int = 5,
    val totalCompletedLoops: Int = 0,
    val independentLoops: Int = 0,
    val guidedOnlyLoops: Int = 0,
    val lastEvent: SafePracticeAnalyticsEvent? = null
)
