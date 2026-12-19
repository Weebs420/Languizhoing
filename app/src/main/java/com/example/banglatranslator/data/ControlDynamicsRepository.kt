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
            thermostatAnalogy = "Delayed feedback leads users to assume a press was missed and repeat it, unaware every press was queued.",
            bhashaAiFix = "Immediate haptics + loading spinners + re-tap guards across Translate (TranslationRequestFingerprint), Listen audio (isPreparingAudio), and Dual-Mic Send/Mic controls.",
            targetSurface = "Translator CTA, Audio Listen & Dual-Mic Controls",
            efficiencyMetric = "Eliminated duplicate Cloud AI, TTS, and conversation-turn requests."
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

    fun evaluateStudyPacing(
        sessionReviews: Int,
        targetRoundSize: Int = 7
    ): StudyPacingSnapshot {
        if (targetRoundSize <= 0) {
            return when {
                sessionReviews <= 0 -> StudyPacingSnapshot(
                    stage = StudyPacingStage.READY,
                    sessionReviews = 0,
                    headline = "Open session — your own pace",
                    guidance = "No round limit active. Review as many words as feel comfortable and stop anytime."
                )
                else -> StudyPacingSnapshot(
                    stage = StudyPacingStage.STEADY_GROOVE,
                    sessionReviews = sessionReviews,
                    headline = "Free flow ($sessionReviews reviewed)",
                    guidance = "No cap selected—switch to 5, 7, or 12 above whenever you want bite-sized checkpoints."
                )
            }
        }
        val secondThreshold = targetRoundSize * 2
        return when {
            sessionReviews <= 0 -> StudyPacingSnapshot(
                stage = StudyPacingStage.READY,
                sessionReviews = 0,
                headline = "Round of $targetRoundSize ready",
                guidance = "Adjust the round size above anytime (5, 7, 12, or All) to match your energy and focus."
            )
            sessionReviews < targetRoundSize -> StudyPacingSnapshot(
                stage = StudyPacingStage.STEADY_GROOVE,
                sessionReviews = sessionReviews,
                headline = "In a steady groove ($sessionReviews/$targetRoundSize)",
                guidance = "Nice rhythm—${targetRoundSize - sessionReviews} more card(s) completes this round."
            )
            sessionReviews < secondThreshold -> StudyPacingSnapshot(
                stage = StudyPacingStage.SWEET_SPOT_REACHED,
                sessionReviews = sessionReviews,
                headline = "Round complete ($sessionReviews reviewed)",
                guidance = "Great place to lock in what you practiced! Pause anytime or continue into your next round."
            )
            else -> StudyPacingSnapshot(
                stage = StudyPacingStage.REST_RECOMMENDED,
                sessionReviews = sessionReviews,
                headline = "Strong session ($sessionReviews reviewed) — pause anytime",
                guidance = "Your brain consolidates words best between sessions. Feel free to wrap up or keep going at your own pace."
            )
        }
    }
}
