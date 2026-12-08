package com.example.banglatranslator.model

import androidx.compose.runtime.Immutable

/**
 * Internal 7-Stage New Product Development (NPD) Pipeline Models:
 * 1. Idea Generation
 * 2. Idea Screening
 * 3. Concept Development & Testing
 * 4. Marketing Strategy & Business Analysis
 * 5. Product Development
 * 6. Test Marketing
 * 7. Commercialization
 *
 * Strictly internal strategy & product management taxonomy — hidden from end-user UI.
 */
enum class NpdStage(
    val stageNumber: Int,
    val title: String,
    val coreDefinition: String
) {
    IDEA_GENERATION(1, "Idea Generation", "Collect new product and feature ideas from learners, mentors, and support logs."),
    IDEA_SCREENING(2, "Idea Screening", "Filter out unfeasible, off-brand, or duplicate ideas early."),
    CONCEPT_TESTING(3, "Concept Development & Testing", "Shape winning ideas into testable concepts and measure user interest."),
    BUSINESS_ANALYSIS(4, "Marketing Strategy & Business Analysis", "Verify BDT/USD pricing, projected adoption, AI/mentor costs, and margin."),
    PRODUCT_DEVELOPMENT(5, "Product Development", "Build interactive engineering prototypes and run QA/rubric validation."),
    TEST_MARKETING(6, "Test Marketing", "Release to a limited Beta Labs cohort to validate real-world usage before scaling."),
    COMMERCIALIZATION(7, "Commercialization", "Full rollout across Bhasha AI tabs, Starter Kits, Pricing, and Share previews.")
}

@Immutable
data class NpdStageSpec(
    val stage: NpdStage,
    val bhashaExecution: String,
    val gateCriteria: String,
    val deliverableOwner: String
)

enum class NpdScreeningDecision(val label: String) {
    GO("GO (Advance)"),
    HOLD("HOLD (Re-evaluate)"),
    KILL("DROP (Screened Out)")
}

@Immutable
data class NpdScreeningCandidate(
    val id: String,
    val conceptName: String,
    val decision: NpdScreeningDecision,
    val feasibilityAndBrandFit: String,
    val rationale: String
)

@Immutable
data class NpdBusinessCaseSpec(
    val id: String,
    val initiativeName: String,
    val targetTierOrBundle: String,
    val pricingModel: String,
    val costDrivers: String,
    val profitabilityOutlook: String
)

@Immutable
data class WishlistConceptItem(
    val id: String,
    val badge: String,
    val title: String,
    val summary: String,
    val baseVotes: Int
)

@Immutable
data class UserSubmittedIdea(
    val id: String,
    val title: String,
    val note: String,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Immutable
data class LabsPrototypePhrase(
    val id: String,
    val registerLabel: String,
    val banglaText: String,
    val phoneticText: String,
    val englishText: String,
    val cadenceTip: String
)
