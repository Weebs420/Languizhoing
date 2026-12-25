package com.example.banglatranslator.model.communication

import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.model.tutor.LearningEvidence
import com.example.banglatranslator.model.tutor.ObjectiveProgressState

/**
 * Core practical communication models for real-world listening,
 * questioning, reflection, and clear expression.
 *
 * Guardrails:
 * - Never claims official CEFR proficiency, guaranteed fluency, or personality traits.
 * - Never claims voice/face emotion detection.
 * - Guided (hinted) answers never count as independent mastery.
 */
enum class CommunicationDimension(
    val id: String,
    val label: String,
    val question: String
) {
    GRAMMAR("grammar", "Grammar", "Is the sentence structure accurate?"),
    VOCABULARY("vocabulary", "Vocabulary", "Are the words fitting and specific?"),
    NATURALNESS("naturalness", "Naturalness", "Would a fluent speaker phrase it this way?"),
    TONE("tone", "Tone", "Does it match the Casual, Neutral, or Formal register?"),
    CLARITY("clarity", "Clarity", "Can the listener easily understand your point?"),
    CONTEXT("context", "Context", "Does the reply fit the relationship and moment?"),
    LISTENING("listening", "Listening", "Did it respond to what the speaker actually said?"),
    RESPONSE_QUALITY("response_quality", "Next Step", "Did it acknowledge feelings or offer a clear follow-up?")
}

enum class DimensionStatus(val label: String) {
    STRONG("Strong"),
    DEVELOPING("Developing"),
    NEEDS_FOCUS("Focus here")
}

data class DimensionEvaluation(
    val dimension: CommunicationDimension,
    val score: Int, // 0..4 internal rubric
    val status: DimensionStatus,
    val note: String
)

data class CommunicationFeedback(
    val verdictTitle: String,
    val verdictSummary: String,
    val whyItWorks: String,
    val suggestedResponse: String,
    val followUpProbe: String,
    val evaluations: List<DimensionEvaluation>,
    val evidence: LearningEvidence,
    val sourceLabel: String = "Local coach"
)

enum class CommunicationCategory(val label: String) {
    ALL("All"),
    EMPATHY("Empathy"),
    WORKPLACE("Work"),
    DAILY("Daily Life"),
    INTERVIEW("Interview")
}

data class KeyPhraseTakeaway(
    val phrase: String,
    val banglaMeaning: String,
    val exampleUsage: String
)

data class CommunicationTurnPrompt(
    val turnNumber: Int,
    val speakerName: String,
    val speakerLine: String,
    val goalHint: String,
    val guidedHintText: String,
    val sampleStrongResponse: String,
    val empathyChoiceOptions: List<EmpathyChoiceOption> = emptyList(),
    val reflectionCheckQuestion: String,
    val followUpProbe: String,
    val expectedKeywords: List<String>,
    val acknowledgementKeywords: List<String>,
    val actionKeywords: List<String>
)

data class EmpathyChoiceOption(
    val id: String,
    val text: String,
    val isStrongest: Boolean,
    val rationale: String
)

data class CommunicationScenario(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: CommunicationCategory,
    val tone: Tone,
    val skillFocus: String,
    val frameworkLevelLabel: String, // Subtle communication skill tag
    val estimatedMinutes: Int,
    val turns: List<CommunicationTurnPrompt>,
    val keyPhrases: List<KeyPhraseTakeaway>
)

data class ScenarioProgressRecord(
    val scenarioId: String,
    val state: ObjectiveProgressState,
    val completedSessions: Int,
    val independentTurns: Int,
    val guidedTurns: Int,
    val lastCompletedAtEpochMs: Long
)

data class CompletedTurnRecord(
    val turnNumber: Int,
    val speakerLine: String,
    val learnerReply: String,
    val feedback: CommunicationFeedback
)

data class CommunicationSummarySnapshot(
    val totalCompletedSessions: Int = 0,
    val totalIndependentTurns: Int = 0,
    val totalGuidedTurns: Int = 0,
    val scenariosStarted: Int = 0,
    val scenariosDemonstrated: Int = 0
)
