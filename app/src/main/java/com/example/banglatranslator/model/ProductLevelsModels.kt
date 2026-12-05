package com.example.banglatranslator.model

import androidx.compose.runtime.Immutable

/**
 * Internal Kotler Five Product Levels taxonomy:
 * 1. Core Benefit     — Main customer need
 * 2. Basic Product    — Actual physical/functional product
 * 3. Expected Product — Normal expected features
 * 4. Augmented Product — Extra differentiating benefits
 * 5. Potential Product — Future improvements & active expansion
 */
enum class ProductLevel(
    val rank: Int,
    val levelName: String,
    val definition: String
) {
    CORE_BENEFIT(1, "Core Benefit", "Main customer need"),
    BASIC_PRODUCT(2, "Basic Product", "Actual product"),
    EXPECTED_PRODUCT(3, "Expected Product", "Normal expected features"),
    AUGMENTED_PRODUCT(4, "Augmented Product", "Extra benefits"),
    POTENTIAL_PRODUCT(5, "Potential Product", "Future improvements")
}

@Immutable
data class ProductLevelSpec(
    val level: ProductLevel,
    val title: String,
    val customerPerspective: String,
    val mappedCapabilities: List<String>,
    val internalGuardrail: String
)

enum class RoadmapStage(val badge: String) {
    LIVE_NOW("Live Now"),
    JUST_LAUNCHED("New"),
    NEXT_UP("Planned")
}

enum class RoadmapActionTarget {
    VOICE_INPUT,
    DUAL_MIC_CONVERSATION,
    VOCAB_FLASHCARDS,
    OFFLINE_PACKS,
    TRANSLATOR_TONE,
    SPOKEN_GUIDE
}

@Immutable
data class CapabilityRoadmapItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val stage: RoadmapStage,
    val internalLevel: ProductLevel,
    val actionLabel: String,
    val actionTarget: RoadmapActionTarget
)

enum class FlashcardRating(
    val label: String,
    val quality: Int,
    val hint: String
) {
    AGAIN("Again", 1, "< 10m"),
    HARD("Hard", 3, "1d"),
    GOOD("Good", 4, "3d"),
    EASY("Easy", 5, "6d")
}

@Immutable
data class FlashcardProgress(
    val wordId: Int,
    val repetitions: Int = 0,
    val intervalDays: Int = 0,
    val easeFactor: Float = 2.5f,
    val nextReviewEpochMs: Long = 0L,
    val lastReviewedEpochMs: Long = 0L,
    val lastRating: FlashcardRating? = null
)

@Immutable
data class OfflinePackPhrase(
    val sourceText: String,
    val banglaText: String,
    val targetText: String,
    val phonetic: String,
    val literal: String,
    val note: String
)

@Immutable
data class OfflineLanguagePack(
    val language: TargetLanguage,
    val version: String,
    val sizeLabel: String,
    val phraseCount: Int,
    val isDownloaded: Boolean = false,
    val isInstalling: Boolean = false,
    val installProgress: Float = 0f,
    val bundledPhrases: List<OfflinePackPhrase> = emptyList()
)

@Immutable
data class ConversationTurn(
    val id: String,
    val speakerSide: String, // "A" (top) or "B" (bottom)
    val sourceLanguage: TargetLanguage,
    val targetLanguage: TargetLanguage,
    val sourceText: String,
    val translatedText: String,
    val pronunciation: String? = null,
    val timestampMs: Long = System.currentTimeMillis()
)
