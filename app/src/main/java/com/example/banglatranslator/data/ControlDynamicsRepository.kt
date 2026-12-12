package com.example.banglatranslator.data

import com.example.banglatranslator.model.ControlDynamicsSpec
import com.example.banglatranslator.model.ControlOvershootPillar
import com.example.banglatranslator.model.StudyPacingSnapshot
import com.example.banglatranslator.model.StudyPacingStage
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.model.ToneThresholdRule
import com.example.banglatranslator.model.TranslationRequestFingerprint

/**
 * Internal Behavioral Psychology Engine:
 * Prevents unnecessary control effort, duplicate API waste, and study-cramming swings
 * by supplying timely external feedback alongside Translator and Flashcard controls.
 */
object ControlDynamicsRepository {

    val principleSpecs: List<ControlDynamicsSpec> = listOf(
        ControlDynamicsSpec(
            pillar = ControlOvershootPillar.MISSING_EXTERNAL_FEEDBACK,
            thermostatAnalogy = "Without external explanation, users assume cranking a thermostat higher heats a room faster instead of acting as a steady target threshold.",
            bhashaAiFix = "ToneThresholdGuideCard clarifies right under the Tone chips that Casual, Neutral, and Formal pick social audience—not politeness intensity.",
            targetSurface = "Translator Tone & Dialect Controls",
            efficiencyMetric = "Fewer blind tone flips & clearer first-try register picks."
        ),
        ControlDynamicsSpec(
            pillar = ControlOvershootPillar.CONTROL_OVERSHOOT_EFFORT,
            thermostatAnalogy = "Repeatedly adjusting a control while waiting triggers overshoot swings, wasted effort, and energy waste.",
            bhashaAiFix = "TranslationRequestFingerprint blocks identical Translate re-taps with DuplicateTranslationGuardBanner while offering an explicit refresh option.",
            targetSurface = "Translator Primary CTA & Tone Chips",
            efficiencyMetric = "Eliminated duplicate Cloud AI requests & dead effort."
        ),
        ControlDynamicsSpec(
            pillar = ControlOvershootPillar.STEADY_ENERGY_SAVING,
            thermostatAnalogy = "Moderate, steady adjustments outperform extreme swings in both energy conservation and long-term comfort.",
            bhashaAiFix = "StudyPacingNudgeCard guides learners toward a sustainable 8-card daily sweet spot instead of 40-card cramming bursts followed by drop-off.",
            targetSurface = "Vocabulary Flashcards Practice Session",
            efficiencyMetric = "Steadier multi-day retention without cramming fatigue."
        )
    )

    val toneThresholdRules: List<ToneThresholdRule> = listOf(
        ToneThresholdRule(
            tone = Tone.CASUAL,
            thresholdLabel = "Casual (তুই / তুমি)",
            plainRule = "Threshold: close friends, siblings, and playful chat. Not 'sloppy'—just warm familiarity."
        ),
        ToneThresholdRule(
            tone = Tone.NEUTRAL,
            thresholdLabel = "Neutral (Standard)",
            plainRule = "Threshold: peers, shops, and everyday messages without leaning overly strict or intimate."
        ),
        ToneThresholdRule(
            tone = Tone.FORMAL,
            thresholdLabel = "Formal (আপনি / Apni)",
            plainRule = "Threshold: elders, bosses, clients, and respectful requests. Picks polite grammar automatically."
        )
    )

    const val dialectThresholdNote: String =
        "Dialect detection adapts automatically to your phrasing—you don't need to retype or re-tap Translate twice for the same sentence."

    fun isDuplicateRequest(
        candidate: TranslationRequestFingerprint,
        lastCompleted: TranslationRequestFingerprint?
    ): Boolean {
        if (lastCompleted == null) return false
        return candidate.normalizedText == lastCompleted.normalizedText &&
            candidate.sourceLanguage == lastCompleted.sourceLanguage &&
            candidate.targetLanguage == lastCompleted.targetLanguage &&
            candidate.tone == lastCompleted.tone &&
            candidate.isClassicBanglaLayout == lastCompleted.isClassicBanglaLayout
    }

    fun evaluateStudyPacing(sessionReviews: Int): StudyPacingSnapshot {
        return when {
            sessionReviews <= 0 -> StudyPacingSnapshot(
                stage = StudyPacingStage.READY,
                sessionReviews = 0,
                headline = "Steady pace works best",
                guidance = "Aim for 5–8 cards today—short, consistent sessions beat cramming all at once."
            )
            sessionReviews < 8 -> StudyPacingSnapshot(
                stage = StudyPacingStage.STEADY_GROOVE,
                sessionReviews = sessionReviews,
                headline = "In a steady groove ($sessionReviews reviewed)",
                guidance = "Nice rhythm—${8 - sessionReviews} more card(s) reaches today's 8-card memory sweet spot."
            )
            sessionReviews < 15 -> StudyPacingSnapshot(
                stage = StudyPacingStage.SWEET_SPOT_REACHED,
                sessionReviews = sessionReviews,
                headline = "Daily sweet spot reached ($sessionReviews reviewed)",
                guidance = "Great place to lock in today's words! Stopping on a win keeps your energy high for tomorrow."
            )
            else -> StudyPacingSnapshot(
                stage = StudyPacingStage.REST_RECOMMENDED,
                sessionReviews = sessionReviews,
                headline = "Strong marathon ($sessionReviews reviewed) — pause anytime",
                guidance = "Your brain consolidates words best between sessions. Feel free to wrap up today and return fresh tomorrow."
            )
        }
    }
}
