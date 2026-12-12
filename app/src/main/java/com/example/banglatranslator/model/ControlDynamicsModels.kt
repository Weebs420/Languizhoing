package com.example.banglatranslator.model

import androidx.compose.runtime.Immutable

/**
 * Internal Behavioral Psychology Model:
 * The "Thermostat Fallacy" — Missing External Information, Control Overshoot & Wasted Effort.
 *
 * - MISSING_EXTERNAL_FEEDBACK: Without external guidance, users invent inaccurate control stories.
 * - CONTROL_OVERSHOOT_EFFORT: Wrong mental models cause extra taps, over-correction, and large swings.
 * - STEADY_ENERGY_SAVING: Clear threshold cues and pacing guardrails save user effort and system energy.
 *
 * Strictly internal model — psychology terminology is hidden from consumer UI.
 */
enum class ControlOvershootPillar(
    val order: Int,
    val title: String,
    val psychologyInsight: String,
    val appSafeguard: String
) {
    MISSING_EXTERNAL_FEEDBACK(
        order = 1,
        title = "Absent External Control Feedback",
        psychologyInsight = "In the absence of external information, people let imagination fill gaps as long as stories account for observed facts.",
        appSafeguard = "Place concise threshold guides directly beside Tone & Dialect controls so users never treat discrete registers like intensity dials."
    ),
    CONTROL_OVERSHOOT_EFFORT(
        order = 2,
        title = "Unnecessary Effort & Large Swings",
        psychologyInsight = "Inappropriate control models lead to wasted effort and wide swings—just like cranking a thermostat to force faster heat.",
        appSafeguard = "Intercept duplicate translation re-taps cleanly and curb flashcard marathon cramming swings before burnout."
    ),
    STEADY_ENERGY_SAVING(
        order = 3,
        title = "Sustainable Energy & Effort Balance",
        psychologyInsight = "Accurate external feedback eliminates needless effort, avoids wasted energy, and stabilizes outcomes.",
        appSafeguard = "Conserve Cloud AI calls on identical inputs and reward steady 8-card daily flashcard sessions over erratic bursts."
    )
}

@Immutable
data class ControlDynamicsSpec(
    val pillar: ControlOvershootPillar,
    val thermostatAnalogy: String,
    val bhashaAiFix: String,
    val targetSurface: String,
    val efficiencyMetric: String
)

@Immutable
data class TranslationRequestFingerprint(
    val normalizedText: String,
    val sourceLanguage: TargetLanguage,
    val targetLanguage: TargetLanguage,
    val tone: Tone,
    val isClassicBanglaLayout: Boolean
)

@Immutable
data class ToneThresholdRule(
    val tone: Tone,
    val thresholdLabel: String,
    val plainRule: String
)

enum class StudyPacingStage {
    READY,
    STEADY_GROOVE,
    SWEET_SPOT_REACHED,
    REST_RECOMMENDED
}

@Immutable
data class StudyPacingSnapshot(
    val stage: StudyPacingStage,
    val sessionReviews: Int,
    val headline: String,
    val guidance: String
)
