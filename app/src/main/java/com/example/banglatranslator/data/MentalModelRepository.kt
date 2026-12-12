package com.example.banglatranslator.data

import com.example.banglatranslator.model.AppMythTruthEntry
import com.example.banglatranslator.model.EngineClaritySnapshot
import com.example.banglatranslator.model.MentalModelGapPillar
import com.example.banglatranslator.model.MentalModelPrincipleSpec
import com.example.banglatranslator.model.ScheduleTimingRule
import com.example.banglatranslator.model.TranslationConfidenceTier
import com.example.banglatranslator.model.TranslationReliabilityReport

/**
 * Internal Behavioral Psychology Engine:
 * Replaces fragmentary clues and naive guesswork with an honest, transparent System Image
 * across Translator AI vs. Offline status, App Guide quick truths, and Flashcards timing.
 */
object MentalModelRepository {

    val principleSpecs: List<MentalModelPrincipleSpec> = listOf(
        MentalModelPrincipleSpec(
            pillar = MentalModelGapPillar.FRAGMENTARY_EVIDENCE_RISK,
            naiveGuessExample = "User sees a simpler offline phrasing after a brief network drop and assumes the AI model suddenly got worse.",
            bhashaAiFix = "EngineTransparencyBanner sits directly on the Translator result card, contrasting Cloud AI vs. On-Device Offline scope.",
            targetSurface = "Cultural Translator Output Card",
            outcomeMetric = "Zero silent engine confusion; faster AI retry or pack downloads."
        ),
        MentalModelPrincipleSpec(
            pillar = MentalModelGapPillar.NAIVE_MECHANISM_POSTULATION,
            naiveGuessExample = "Learner sees a missed flashcard return immediately and assumes progress failed to save or the deck reset.",
            bhashaAiFix = "FlashcardSchedulingNoteCard explains how Again, Hard, Good, and Easy adapt intervals for long-term memory.",
            targetSurface = "Vocabulary Flashcards Practice Strip",
            outcomeMetric = "Higher spaced-repetition session completion & trust."
        ),
        MentalModelPrincipleSpec(
            pillar = MentalModelGapPillar.HONEST_SYSTEM_IMAGE,
            naiveGuessExample = "User assumes Casual vs. Formal only swaps one word at the start, or thinks Bhasha only handles textbook Bangla.",
            bhashaAiFix = "QuickTruthsGuideCard inside the Welcome Guide clears up 4 common myths with plain-English truths.",
            targetSurface = "Welcome Guide Sheet ('How It Really Works')",
            outcomeMetric = "Accurate everyday expectations across Translator, Tone & Offline modes."
        )
    )

    val mythTruthEntries: List<AppMythTruthEntry> = listOf(
        AppMythTruthEntry(
            id = "offline_vs_cloud",
            commonGuess = "\"Does Offline mode translate the exact same way as Cloud AI?\"",
            actualTruth = "No—Offline Packs handle reliable core phrasing privately with zero internet, while Cloud AI (Gemini) reads subtle slang, sarcasm, and social context.",
            practicalTip = "Check the status banner on any translation card to see which engine ran and retry with AI anytime."
        ),
        AppMythTruthEntry(
            id = "tone_word_swap",
            commonGuess = "\"Does changing Casual to Formal just swap one pronoun?\"",
            actualTruth = "Bangla links pronouns (তুই / তুমি / আপনি) directly to verb endings at the end of the sentence, so changing politeness shifts multiple parts together.",
            practicalTip = "Use 'Why This Phrasing Works' below any translation to inspect how relationship, meaning, and tone link up."
        ),
        AppMythTruthEntry(
            id = "flashcard_repeat",
            commonGuess = "\"Why did a flashcard come right back—did my progress fail to save?\"",
            actualTruth = "Repeating a tricky card quickly is intentional! Spaced practice brings missed words back sooner so your memory locks them in, while Easy words space out for days.",
            practicalTip = "Tap 'How cards are timed' inside Flashcards to preview exact review intervals before rating."
        ),
        AppMythTruthEntry(
            id = "dialect_banglish",
            commonGuess = "\"Do I have to type pure textbook Bangla to get good results?\"",
            actualTruth = "Not at all—natural Banglish (like 'wait করো'), Dhaka Gen Z slang, and regional phrases are supported directly.",
            practicalTip = "Try speaking or typing the exact mix you use in WhatsApp or daily chat."
        )
    )

    val flashcardScheduleRules: List<ScheduleTimingRule> = listOf(
        ScheduleTimingRule(
            ratingLabel = "Again",
            typicalDelay = "Back today",
            plainExplanation = "Resets the streak so you see this word right away while it is fresh."
        ),
        ScheduleTimingRule(
            ratingLabel = "Hard",
            typicalDelay = "Shorter gap",
            plainExplanation = "Keeps the card nearby in the next day or two for steady reinforcement."
        ),
        ScheduleTimingRule(
            ratingLabel = "Good",
            typicalDelay = "1 -> 6+ days",
            plainExplanation = "Standard rhythm: stretches the gap each time you recall it cleanly."
        ),
        ScheduleTimingRule(
            ratingLabel = "Easy",
            typicalDelay = "Longest jump",
            plainExplanation = "Pushes familiar words days ahead so you focus energy on new ones."
        )
    )

    fun buildEngineClarity(report: TranslationReliabilityReport): EngineClaritySnapshot {
        return when (report.tier) {
            TranslationConfidenceTier.HIGH_CULTURAL_AI -> EngineClaritySnapshot(
                isCloudAi = true,
                isVerifiedOfflinePack = false,
                title = "Cloud AI Active · Context & Tone Aware",
                whatItDoesWell = "Captures idioms, Banglish, and Casual/Formal politeness shifts naturally.",
                boundaryNote = "Powered online via ${report.engineVersion} (${report.reliabilityScore}% confidence).",
                engineVersionLabel = report.engineVersion,
                showRecoveryActions = false
            )
            TranslationConfidenceTier.VERIFIED_OFFLINE_PACK -> EngineClaritySnapshot(
                isCloudAi = false,
                isVerifiedOfflinePack = true,
                title = "Offline Language Pack Active · Private & Instant",
                whatItDoesWell = "Translates core sentences reliably on-device without mobile data.",
                boundaryNote = "Deep street slang and subtle tone shifts are richer when connected to Cloud AI.",
                engineVersionLabel = report.engineVersion,
                showRecoveryActions = true
            )
            TranslationConfidenceTier.BASIC_OFFLINE_ESTIMATE -> EngineClaritySnapshot(
                isCloudAi = false,
                isVerifiedOfflinePack = false,
                title = "Core Offline Backup · Simplified Wording",
                whatItDoesWell = "Keeps basic phrasing working even when internet or full packs are unavailable.",
                boundaryNote = "May sound literal on idioms—download an Offline Pack or retry with Cloud AI when online.",
                engineVersionLabel = report.engineVersion,
                showRecoveryActions = true
            )
        }
    }
}
