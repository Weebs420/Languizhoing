package com.example.banglatranslator.model

import androidx.compose.runtime.Immutable

/**
 * Internal Behavioral Psychology Model:
 * Naive Conceptual Models & Fragmentary Evidence.
 *
 * - FRAGMENTARY_EVIDENCE_RISK: Users form mental models from partial surface clues.
 * - NAIVE_MECHANISM_POSTULATION: Poor understanding leads users to invent causes or mechanisms where none exist.
 * - HONEST_SYSTEM_IMAGE: Clear engine status, boundaries, and truths replace guesswork with reliable intuition.
 *
 * Strictly internal model — psychology terminology is hidden from consumer UI.
 */
enum class MentalModelGapPillar(
    val order: Int,
    val title: String,
    val psychologyInsight: String,
    val systemImageRule: String
) {
    FRAGMENTARY_EVIDENCE_RISK(
        order = 1,
        title = "Fragmentary Evidence Trap",
        psychologyInsight = "Conceptual models are often constructed from fragmentary evidence with only a poor understanding of what is happening.",
        systemImageRule = "Expose complete, visible state on the primary card—never force users to guess why Cloud AI vs. Offline phrasing differs."
    ),
    NAIVE_MECHANISM_POSTULATION(
        order = 2,
        title = "Naive Mechanism Postulation",
        psychologyInsight = "Naive psychology postulates causes, mechanisms, and relationships even where there are none.",
        systemImageRule = "Debunk common false rules (e.g. 'repeated flashcards failed to save' or 'offline mirrors cloud') with clear functional truths."
    ),
    HONEST_SYSTEM_IMAGE(
        order = 3,
        title = "Honest & Predictable System Image",
        psychologyInsight = "Clear causal feedback turns fragile guesses into dependable predictions when outcomes surprise the user.",
        systemImageRule = "Show exact scope, real limits, and next-step recovery actions right where unexpected outputs occur."
    )
}

@Immutable
data class MentalModelPrincipleSpec(
    val pillar: MentalModelGapPillar,
    val naiveGuessExample: String,
    val bhashaAiFix: String,
    val targetSurface: String,
    val outcomeMetric: String
)

@Immutable
data class EngineClaritySnapshot(
    val isCloudAi: Boolean,
    val isVerifiedOfflinePack: Boolean,
    val title: String,
    val whatItDoesWell: String,
    val boundaryNote: String,
    val engineVersionLabel: String,
    val showRecoveryActions: Boolean
)

@Immutable
data class AppMythTruthEntry(
    val id: String,
    val commonGuess: String,
    val actualTruth: String,
    val practicalTip: String
)

@Immutable
data class ScheduleTimingRule(
    val ratingLabel: String,
    val typicalDelay: String,
    val plainExplanation: String
)
