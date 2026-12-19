package com.example.banglatranslator.model

/**
 * Internal Product & Service Decisions Framework (Kotler's 5 Individual Decisions):
 * - ATTRIBUTES: Quality, features, and style/density design.
 * - BRANDING: Name, identity mark, and tone/positioning.
 * - PACKAGING: Curated starter-kit workflows & app icon presentation.
 * - LABELING: Standardized microcopy, status badges, and accessibility tags.
 * - SUPPORT_SERVICES: Unified Help & Support, recovery diagnostics, and trust assurances.
 *
 * Strictly internal strategy taxonomy — never exposed verbatim in end-user UI.
 */
enum class ProductDecisionPillar(
    val internalTitle: String,
    val coreDefinition: String
) {
    ATTRIBUTES(
        internalTitle = "1. Attributes",
        coreDefinition = "Core quality, features, and visual comfort/density controls."
    ),
    BRANDING(
        internalTitle = "2. Branding",
        coreDefinition = "Distinctive Bhasha AI name, emblem, and voice positioning."
    ),
    PACKAGING(
        internalTitle = "3. Packaging",
        coreDefinition = "Curated Traveler & Learner starter kits plus adaptive launcher packaging."
    ),
    LABELING(
        internalTitle = "4. Labeling",
        coreDefinition = "Audited microcopy, honest engine badges, and accessible semantics."
    ),
    SUPPORT_SERVICES(
        internalTitle = "5. Support Services",
        coreDefinition = "Unified Help & Support Center, offline recovery, and feedback loops."
    )
}

data class ProductDecisionSpec(
    val pillar: ProductDecisionPillar,
    val strategicDecision: String,
    val userBenefit: String,
    val implementationTouchpoints: List<String>,
    val qualityStandard: String
)

enum class DisplayDensityMode(
    val title: String,
    val shortLabel: String,
    val description: String,
    val sectionSpacingDp: Int,
    val cardPaddingDp: Int,
    val outputFontSizeSp: Int,
    val outputLineHeightSp: Int,
    val inputMinHeightDp: Int
) {
    COMPACT(
        title = "Compact",
        shortLabel = "Compact",
        description = "Tighter card spacing and denser layout so more translation context fits at once.",
        sectionSpacingDp = 10,
        cardPaddingDp = 12,
        outputFontSizeSp = 18,
        outputLineHeightSp = 25,
        inputMinHeightDp = 96
    ),
    RELAXED(
        title = "Relaxed",
        shortLabel = "Relaxed",
        description = "Generous breathing room and larger readable Bangla & target typography.",
        sectionSpacingDp = 16,
        cardPaddingDp = 18,
        outputFontSizeSp = 21,
        outputLineHeightSp = 30,
        inputMinHeightDp = 120
    )
}

enum class StarterKitTarget {
    TRAVELER_ESSENTIALS,
    FLUENCY_LEARNER
}

data class StarterKitBundle(
    val id: String,
    val target: StarterKitTarget,
    val badgeText: String,
    val title: String,
    val subtitle: String,
    val setupTimeLabel: String,
    val includedItems: List<String>,
    val primaryActionLabel: String,
    val secondaryActionLabel: String
)

data class LabelingAuditRule(
    val surfaceArea: String,
    val previousPattern: String,
    val standardizedLabel: String,
    val rationale: String
)

enum class SupportActionTarget {
    ACKNOWLEDGE_RULES_AND_REGULATIONS,
    OPEN_APP_GUIDE,
    OPEN_OFFLINE_PACKS,
    OPEN_URGENT_SOS,
    OPEN_FEEDBACK,
    OPEN_DISPLAY_DENSITY,
    OPEN_SHARE_INVITE
}

data class SupportChecklistArticle(
    val id: String,
    val categoryTag: String,
    val title: String,
    val summary: String,
    val steps: List<String>,
    val actionLabel: String,
    val actionTarget: SupportActionTarget
)
