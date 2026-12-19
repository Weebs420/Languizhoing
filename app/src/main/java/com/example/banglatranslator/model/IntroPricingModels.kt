package com.example.banglatranslator.model

import androidx.compose.runtime.Immutable

/**
 * Internal Introduction Pricing Strategy Taxonomy:
 * - SKIMMING:    High initial price, gradually reduce price. (Remember: Skimming = High price.)
 * - PENETRATION: Low initial price to attract customers quickly and capture market share. (Remember: Penetration = Low price.)
 *
 * Strictly internal strategy architecture — marketing jargon is hidden from consumer UI.
 */
enum class IntroPricingStrategy(
    val title: String,
    val coreDefinition: String,
    val quickRule: String
) {
    SKIMMING(
        title = "Market Skimming",
        coreDefinition = "High initial price, gradually reduce price as early-adopter demand matures.",
        quickRule = "Skimming = High initial price"
    ),
    PENETRATION(
        title = "Market Penetration",
        coreDefinition = "Low initial price to attract customers quickly and capture market share.",
        quickRule = "Penetration = Low initial price"
    )
}

enum class BillingCycle(val label: String) {
    MONTHLY("Monthly"),
    ANNUAL("Annual")
}

@Immutable
data class IntroStrategySpec(
    val strategy: IntroPricingStrategy,
    val bhashaAiApplication: String,
    val pricingDynamic: String,
    val targetCohorts: String,
    val primaryKpi: String
)

@Immutable
data class TierPricingSchedule(
    val tierId: String,
    val tierName: String,
    val strategy: IntroPricingStrategy?,
    val supportsAnnualToggle: Boolean,
    val monthlyBdtDisplay: String,
    val monthlyUsdDisplay: String,
    val compareMonthlyBdt: String? = null,
    val compareMonthlyUsd: String? = null,
    val annualTotalBdt: String? = null,
    val annualTotalUsd: String? = null,
    val annualCompareBdt: String? = null,
    val annualCompareUsd: String? = null,
    val annualSavingsPercent: Int = 0,
    val consumerIntroBadge: String? = null,
    val stepDownRoadmapNote: String,
    val rationale: String
)

@Immutable
data class ResolvedTierPrice(
    val primaryAmount: String,
    val strikethroughAmount: String?,
    val periodLabel: String,
    val introOfferBadge: String?,
    val savingsTag: String?,
    val billingNote: String,
    val regionalClarityNote: String = ""
)
