package com.example.banglatranslator.model

import androidx.compose.runtime.Immutable

/**
 * Internal-only product strategy models for:
 * 1. Segmentation — Divide the market
 * 2. Targeting — Select customers
 * 3. Differentiation — Make product different
 * 4. Positioning — Create image in customers' minds
 *
 * These structures operate strictly internally inside repositories and translation services
 * and are not exposed as marketing UI to end users.
 */
enum class StpPillar(
    val shortLabel: String,
    val title: String,
    val coreAction: String
) {
    SEGMENTATION("Segment", "Segmentation", "Divide the market"),
    TARGETING("Target", "Targeting", "Select customers"),
    DIFFERENTIATION("Differentiate", "Differentiation", "Make product different"),
    POSITIONING("Position", "Positioning", "Create image in customers' minds")
}

@Immutable
data class SegmentationDimension(
    val name: String,
    val criteria: String
)

@Immutable
data class MarketSegment(
    val id: String,
    val name: String,
    val subtitle: String,
    val estimatedShareLabel: String,
    val linkedPersonaId: String,
    val linkedPersonaName: String,
    val geographic: String,
    val demographic: String,
    val behavioral: String,
    val psychographic: String,
    val coreUnmetNeed: String,
    val recommendedTier: String,
    val recommendedCoachingTierId: String = "learner",
    val preferredDefaultTone: Tone = Tone.NEUTRAL
)

@Immutable
data class TargetPriorityTier(
    val id: String,
    val priorityLabel: String,
    val focusPercentage: Int,
    val segmentNames: List<String>,
    val segmentIds: List<String> = emptyList(),
    val selectionRationale: String,
    val conversionPath: String,
    val isAntiTarget: Boolean = false
)

@Immutable
data class DifferentiationPillar(
    val id: String,
    val title: String,
    val genericFailure: String,
    val ourDifference: String,
    val inAppProof: String
)

@Immutable
data class CompetitiveMatrixRow(
    val dimension: String,
    val ourApp: String,
    val genericTranslators: String,
    val traditionalDictionaries: String
)

@Immutable
data class PerceptualMapPoint(
    val label: String,
    val xSpokenNuance: Float, // -1f (Textbook/Robotic) to +1f (Real Spoken & Cultural Nuance)
    val yEcosystemDepth: Float, // -1f (Single Utility) to +1f (Full Fluency Ecosystem)
    val isOurProduct: Boolean = false
)

@Immutable
data class BrandPositioningProfile(
    val targetAudienceClause: String,
    val painClause: String,
    val productCategoryClause: String,
    val keyBenefitClause: String,
    val unlikeClause: String,
    val proofClause: String,
    val mentalImprints: List<String>,
    val perceptualPoints: List<PerceptualMapPoint>
)

@Immutable
data class InternalStpDecision(
    val segment: MarketSegment,
    val targetTier: TargetPriorityTier,
    val activeDifferentiators: List<DifferentiationPillar>,
    val promptDirectives: String,
    val positioningVoiceNote: String,
    val isOutOfScopeAntiTargetSignal: Boolean = false
)
