package com.example.banglatranslator.data

import com.example.banglatranslator.model.ActionStage
import com.example.banglatranslator.model.ActionStageSpec
import com.example.banglatranslator.model.EvaluationMatchSnapshot
import com.example.banglatranslator.model.ExecutionPreviewSnapshot
import com.example.banglatranslator.model.TargetLanguage
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.model.TranslationResult

/**
 * Internal Don Norman 7-Stage Action Cycle Engine for Bhasha AI's
 * Core Cultural Translation & Intent Check journey.
 *
 * Bridges the Gulf of Execution (Goal -> Plan -> Specify -> Perform) via
 * ExecutionPreviewPill and the Gulf of Evaluation (Perceive -> Interpret -> Compare)
 * via GoalMatchCheckStrip without exposing cognitive UX jargon in UI.
 */
object ActionCycleRepository {

    val journeyTitle: String = "Core Cultural Translation & Intent Check"

    val stageSpecs: List<ActionStageSpec> = listOf(
        ActionStageSpec(
            stage = ActionStage.GOAL,
            bhashaAiJourneyStep = "User forms communicative intent (e.g., polite email in Bangla, friendly banter with a Dhaka friend, or quick travel phrase).",
            frictionMitigated = "Prevents tone mismatch where literal translation uses disrespectful 'তুই' in formal settings.",
            consumerUiBridge = "Starter Kits, Quick-Start hints & Casual/Neutral/Formal tone framing."
        ),
        ActionStageSpec(
            stage = ActionStage.PLAN,
            bhashaAiJourneyStep = "User chooses source/target language pair and selects Casual, Neutral, or Formal social register.",
            frictionMitigated = "Eliminates ambiguity about which social pronoun (তুই / তুমি / আপনি) the AI will target.",
            consumerUiBridge = "Live Execution Plan & Tone Preview pill displaying route and register."
        ),
        ActionStageSpec(
            stage = ActionStage.SPECIFY,
            bhashaAiJourneyStep = "User types/pastes text, picks quick sample chips, and reviews any automatic tone-fit hint.",
            frictionMitigated = "Catches accidental Formal/Casual mismatch before spending a translation tap.",
            consumerUiBridge = "1-tap inline tone adjustment cue inside the preview pill + enabled Translate button affordance."
        ),
        ActionStageSpec(
            stage = ActionStage.PERFORM,
            bhashaAiJourneyStep = "User taps Translate button (56dp Fitts thumb zone) triggering Gemini cultural inference or sub-50ms offline fallback.",
            frictionMitigated = "Eliminates dead-tap confusion during <400ms Doherty latency window.",
            consumerUiBridge = "Animated spinner state inside CTA + shimmer loading card."
        ),
        ActionStageSpec(
            stage = ActionStage.PERCEIVE,
            bhashaAiJourneyStep = "Primary translation output, phonetic script, confidence beacon, and TTS audio bar render directly below CTA.",
            frictionMitigated = "Ensures users notice dialect source, confidence rating, and listen/copy controls instantly.",
            consumerUiBridge = "High-contrast Result Card with confidence badge and clear action buttons."
        ),
        ActionStageSpec(
            stage = ActionStage.INTERPRET,
            bhashaAiJourneyStep = "User inspects literal word-by-word mapping, cultural notes, and register summary.",
            frictionMitigated = "Turns opaque AI output into transparent, trustworthy meaning.",
            consumerUiBridge = "Goal-Match & Check strip summary + Literal & Cultural breakdown cards."
        ),
        ActionStageSpec(
            stage = ActionStage.COMPARE,
            bhashaAiJourneyStep = "User compares output against original intent, confirms goal match, or retries in an alternate tone with 1 tap.",
            frictionMitigated = "Closes the evaluation loop cleanly if phrasing felt too stiff or too casual.",
            consumerUiBridge = "1-tap Compare Tone retry + Confirm Match action inside Goal-Match & Check strip."
        )
    )

    private val formalCues = listOf(
        "dear", "sir", "madam", "please", "sincerely", "regards", "meeting",
        "interview", "client", "manager", "professor", "respectfully", "kindly",
        "আপনি", "জনাব", "স্যার", "ম্যাডাম", "অনুগ্রহ", "দয়া করে"
    )

    private val casualCues = listOf(
        "bro", "dude", "lol", "omg", "chill", "bestie", "yo", "hangout",
        "vibe", "dost", "mama", "দোস্ত", "মামা", "তুই", "ভাই"
    )

    fun buildExecutionPreview(
        text: String,
        sourceLanguage: TargetLanguage,
        targetLanguage: TargetLanguage,
        tone: Tone,
        downloadedPacksCount: Int
    ): ExecutionPreviewSnapshot {
        val trimmed = text.trim()
        val hasInput = trimmed.isNotBlank()
        val srcLabel = if (sourceLanguage == TargetLanguage.AUTO_DETECT) {
            "Auto-Detect"
        } else {
            sourceLanguage.displayName.substringBefore(" ")
        }
        val dstLabel = targetLanguage.displayName
        val routeSummary = "$srcLabel → $dstLabel"

        val toneSummary = if (targetLanguage == TargetLanguage.BANGLA) {
            when (tone) {
                Tone.CASUAL -> "Casual (তুই · Friend)"
                Tone.NEUTRAL -> "Neutral (তুমি · Everyday)"
                Tone.FORMAL -> "Formal (আপনি · Polite)"
            }
        } else {
            when (tone) {
                Tone.CASUAL -> "Casual · Warm & Relaxed"
                Tone.NEUTRAL -> "Neutral · Clear Everyday"
                Tone.FORMAL -> "Formal · Polished & Respectful"
            }
        }

        val deliveryModeLabel = if (downloadedPacksCount > 0) {
            "Cultural AI · Offline Ready"
        } else {
            "Cultural AI"
        }

        var suggestedTone: Tone? = null
        var suggestedCue: String? = null

        if (hasInput) {
            val lower = trimmed.lowercase()
            if (tone == Tone.CASUAL && formalCues.any { lower.contains(it) }) {
                suggestedTone = Tone.FORMAL
                suggestedCue = if (targetLanguage == TargetLanguage.BANGLA) {
                    "Polite wording detected — try Formal (আপনি)?"
                } else {
                    "Polite wording detected — switch to Formal?"
                }
            } else if (tone == Tone.FORMAL && casualCues.any { lower.contains(it) }) {
                suggestedTone = Tone.CASUAL
                suggestedCue = if (targetLanguage == TargetLanguage.BANGLA) {
                    "Friendly slang detected — try Casual (তুই)?"
                } else {
                    "Friendly slang detected — switch to Casual?"
                }
            }
        }

        return ExecutionPreviewSnapshot(
            hasInput = hasInput,
            routeSummary = routeSummary,
            toneSummary = toneSummary,
            deliveryModeLabel = deliveryModeLabel,
            suggestedTone = suggestedTone,
            suggestedToneCue = suggestedCue
        )
    }

    fun buildEvaluationSnapshot(
        result: TranslationResult,
        isGoalConfirmed: Boolean
    ): EvaluationMatchSnapshot {
        val registerPhrase = if (result.targetLanguage == TargetLanguage.BANGLA) {
            when (result.tone) {
                Tone.CASUAL -> "Casual (তুই)"
                Tone.NEUTRAL -> "Everyday (তুমি)"
                Tone.FORMAL -> "Respectful (আপনি)"
            }
        } else {
            result.tone.label
        }

        val headline = if (isGoalConfirmed) {
            "Intent confirmed · $registerPhrase fit"
        } else {
            "Ready in $registerPhrase tone"
        }

        val src = result.detectedSourceLanguage
            ?: result.sourceLanguage.displayName.substringBefore(" ")
        val dialectPart = result.detectedDialect?.takeIf { it.isNotBlank() } ?: "Natural register"
        val registerDetail = "From $src · $dialectPart"

        val nuanceDetail = buildString {
            if (result.literal.isNotBlank() && result.notes.isNotEmpty()) {
                append("Includes word-by-word meaning & ${result.notes.size} cultural insight(s)")
            } else if (result.literal.isNotBlank()) {
                append("Word-by-word literal meaning ready below")
            } else if (result.notes.isNotEmpty()) {
                append("${result.notes.size} cultural context note(s) included")
            } else {
                append("Cultural phrasing verified")
            }
        }

        val alternateTone = when (result.tone) {
            Tone.FORMAL -> Tone.CASUAL
            Tone.CASUAL -> Tone.FORMAL
            Tone.NEUTRAL -> Tone.FORMAL
        }
        val alternateLabel = if (result.targetLanguage == TargetLanguage.BANGLA) {
            when (alternateTone) {
                Tone.CASUAL -> "Compare Casual (তুই)"
                Tone.FORMAL -> "Compare Polite (আপনি)"
                Tone.NEUTRAL -> "Compare Everyday (তুমি)"
            }
        } else {
            "Compare ${alternateTone.label}"
        }

        return EvaluationMatchSnapshot(
            headline = headline,
            registerDetail = registerDetail,
            nuanceDetail = nuanceDetail,
            alternateTone = alternateTone,
            alternateToneLabel = alternateLabel,
            isGoalConfirmed = isGoalConfirmed
        )
    }
}
