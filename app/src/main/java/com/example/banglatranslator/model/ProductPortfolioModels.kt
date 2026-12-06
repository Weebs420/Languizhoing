package com.example.banglatranslator.model

import androidx.compose.runtime.Immutable

/**
 * Internal Product Line & Product Mix Strategy Models:
 * - Product Line: Group of closely related products/capabilities.
 * - Product Mix: Complete set of all product lines offered by Bhasha AI.
 * - Filling: Adding offerings within the existing price/capability range.
 * - Stretching: Extending a line downward (simpler/lower-cost) or upward (pro/enterprise/long-form).
 *
 * Strictly internal engineering & product strategy registry — hidden from end-user UI.
 */
enum class ProductLineCategory(
    val internalTitle: String,
    val lineRoleSummary: String
) {
    TRANSLATION_UTILITIES(
        internalTitle = "Line 1: Translation Utilities",
        lineRoleSummary = "Real-time bidirectional translation across voice, text, pocket cards, offline packs, and multi-paragraph documents."
    ),
    REFERENCE_SELF_STUDY(
        internalTitle = "Line 2: Self-Study & Reference",
        lineRoleSummary = "Cultural phrasebooks, Oxford SM-2 flashcards, spoken grammar guides, and regional dialect packs."
    ),
    COACHING_PLANS(
        internalTitle = "Line 3: Coaching & Immersion Plans",
        lineRoleSummary = "Tiered progression spanning Free, Student 7-Day Pass, Learner, Coach, Career Sprint, Pro, Premium, and Executive & Team."
    )
}

enum class LineExpansionStrategy(val label: String) {
    CORE_BASELINE("Core Line"),
    LINE_FILLING("Line Filling (Within Range)"),
    DOWNWARD_STRETCH("Downward Stretch (Lower / Lighter)"),
    UPWARD_STRETCH("Upward Stretch (Higher / Pro)")
}

@Immutable
data class ProductOfferingSpec(
    val id: String,
    val name: String,
    val line: ProductLineCategory,
    val strategy: LineExpansionStrategy,
    val positioningLabel: String,
    val targetSegment: String,
    val appSurface: String
)

@Immutable
data class ProductLineOverview(
    val category: ProductLineCategory,
    val depthCount: Int,
    val offerings: List<ProductOfferingSpec>
)

@Immutable
data class ProductMixOverview(
    val companyBrand: String,
    val mixWidth: Int,
    val totalMixDepth: Int,
    val consistencyStatement: String,
    val lines: List<ProductLineOverview>
)

@Immutable
data class RegionalDialectPhrase(
    val english: String,
    val dialectPhrase: String,
    val standardBangla: String,
    val phonetic: String,
    val contextNote: String
)

@Immutable
data class RegionalDialectPack(
    val id: String,
    val regionTitle: String,
    val flagBadge: String,
    val version: String,
    val sizeLabel: String,
    val phraseCount: Int,
    val summary: String,
    val samplePhrases: List<RegionalDialectPhrase>,
    val isDownloaded: Boolean = false,
    val isInstalling: Boolean = false,
    val installProgress: Float = 0f
)

enum class PocketCardCategory(val label: String) {
    ALL("All"),
    GREETINGS("Greetings"),
    MARKET("Market"),
    TRANSIT("Transit"),
    POLITE("Polite")
}

@Immutable
data class PocketQuickCard(
    val id: String,
    val category: PocketCardCategory,
    val title: String,
    val bangla: String,
    val english: String,
    val phonetic: String
)

@Immutable
data class DocumentParagraphTranslation(
    val index: Int,
    val sourceParagraph: String,
    val translatedText: String,
    val engineVersion: String,
    val isGeminiPowered: Boolean,
    val reliabilityScore: Int
)

@Immutable
data class DocumentTemplateSample(
    val id: String,
    val label: String,
    val targetLanguage: TargetLanguage,
    val tone: Tone,
    val content: String
)

enum class BrandDevelopmentStrategy(
    val title: String,
    val matrixFormula: String
) {
    LINE_EXTENSION("Line Extension", "Existing brand + Existing category"),
    BRAND_EXTENSION("Brand Extension", "Existing brand + New category"),
    MULTIBRANDS("Multibrands", "New brand + Existing category"),
    NEW_BRANDS("New Brands", "New brand + New category")
}

enum class BrandStrategyFit(val label: String) {
    PRIMARY_SELECTED("Primary Selected (Immediate)"),
    PHASE_TWO_HORIZON("Phase-2 Growth Horizon"),
    NOT_RECOMMENDED("Deferred / Not Recommended")
}

@Immutable
data class BrandStrategyAssessment(
    val strategy: BrandDevelopmentStrategy,
    val fit: BrandStrategyFit,
    val rationale: String,
    val bhashaAiApplication: String,
    val riskAndGuardrail: String
)

