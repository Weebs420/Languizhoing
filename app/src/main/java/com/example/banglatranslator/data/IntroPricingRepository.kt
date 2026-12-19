package com.example.banglatranslator.data

import com.example.banglatranslator.model.BillingCycle
import com.example.banglatranslator.model.CoachingTier
import com.example.banglatranslator.model.CurrencyRegion
import com.example.banglatranslator.model.IntroPricingStrategy
import com.example.banglatranslator.model.IntroStrategySpec
import com.example.banglatranslator.model.ResolvedTierPrice
import com.example.banglatranslator.model.TierPricingSchedule

/**
 * Internal Hybrid Introduction Pricing Strategy Engine for Bhasha AI:
 * - Market Penetration (Low price): Student Pass, Learner, Coach -> rapid market share & habit growth.
 * - Market Skimming (High initial price, gradual reduction): Career Sprint, Pro, Premium,
 *   Executive & Team, and Phase-2 specialized suites -> early R&D recovery before phased step-downs.
 */
object IntroPricingRepository {

    val hybridSummary: String =
        "Hybrid Dual-Engine Pricing: Market Penetration on Student Pass, Learner, and Coach drives rapid learner share across Bangladesh & diaspora; Market Skimming on Career Sprint, Pro, Premium, and Executive & Team recovers early coaching/AI overhead before planned step-downs."

    val strategySpecs: List<IntroStrategySpec> = listOf(
        IntroStrategySpec(
            strategy = IntroPricingStrategy.PENETRATION,
            bhashaAiApplication = "Applied to Student Pass (BDT 79 / 7 days), Learner (BDT 199/mo), and Coach (BDT 399/mo) alongside permanent Free core translation.",
            pricingDynamic = "Launch at accessible micro-pricing below regular anchor rates (e.g., BDT 199 vs 299) to remove hesitation, convert free translators fast, and compound word-of-mouth referrals.",
            targetCohorts = "University exam candidates, daily smartphone commuters, and self-paced habit learners.",
            primaryKpi = "Weekly active subscriber velocity, 7-day-to-monthly upgrade rate, and organic referral share."
        ),
        IntroStrategySpec(
            strategy = IntroPricingStrategy.SKIMMING,
            bhashaAiApplication = "Applied to Career Sprint (BDT 549/mo), Pro (BDT 699/mo), Premium (BDT 1,499+/mo), Executive & Team (BDT 2,999+/mo), and upcoming Phase-2 launches.",
            pricingDynamic = "Launch at premium initial pricing for urgent, high-ROI users and corporate teams, then gradually reduce effective pricing via Annual Launch discounts (-20%) and phased Phase-2 step-downs as token/mentor unit costs fall.",
            targetCohorts = "Global remote job candidates, Dhaka/diaspora executives, NGOs, and garment export workspaces.",
            primaryKpi = "Gross margin per coaching seat, annual contract lock-in %, and R&D payback speed."
        )
    )

    val tierSchedules: List<TierPricingSchedule> = listOf(
        TierPricingSchedule(
            tierId = "free",
            tierName = "Free",
            strategy = null,
            supportsAnnualToggle = false,
            monthlyBdtDisplay = "0",
            monthlyUsdDisplay = "0",
            stepDownRoadmapNote = "Permanent zero-cost utility anchor.",
            rationale = "Top-of-funnel cultural translation, TTS, and SOS phrasebooks stay free forever to fuel Penetration referrals."
        ),
        TierPricingSchedule(
            tierId = "student_pass",
            tierName = "Student Pass",
            strategy = IntroPricingStrategy.PENETRATION,
            supportsAnnualToggle = false,
            monthlyBdtDisplay = "79",
            monthlyUsdDisplay = "0.99",
            compareMonthlyBdt = "129",
            compareMonthlyUsd = "1.99",
            consumerIntroBadge = "7-Day Starter Offer",
            stepDownRoadmapNote = "Micro-entry penetration pass replacing BDT 129 standard rate.",
            rationale = "Ultra-low 7-day price captures exam prep & travel volume before learners commit monthly."
        ),
        TierPricingSchedule(
            tierId = "learner",
            tierName = "Learner",
            strategy = IntroPricingStrategy.PENETRATION,
            supportsAnnualToggle = true,
            monthlyBdtDisplay = "199",
            monthlyUsdDisplay = "2.99",
            compareMonthlyBdt = "299",
            compareMonthlyUsd = "4.99",
            annualTotalBdt = "1,799",
            annualTotalUsd = "26.99",
            annualCompareBdt = "2,388",
            annualCompareUsd = "35.88",
            annualSavingsPercent = 25,
            consumerIntroBadge = "Early Learner Rate",
            stepDownRoadmapNote = "Penetration launch at BDT 199 (vs 299 regular), deepening to ~BDT 150/mo equivalent on Annual.",
            rationale = "Lowest friction recurring tier built to capture broad daily learner market share quickly."
        ),
        TierPricingSchedule(
            tierId = "coach",
            tierName = "Coach",
            strategy = IntroPricingStrategy.PENETRATION,
            supportsAnnualToggle = true,
            monthlyBdtDisplay = "399",
            monthlyUsdDisplay = "5.99",
            compareMonthlyBdt = "499",
            compareMonthlyUsd = "7.99",
            annualTotalBdt = "3,599",
            annualTotalUsd = "53.99",
            annualCompareBdt = "4,788",
            annualCompareUsd = "71.88",
            annualSavingsPercent = 25,
            consumerIntroBadge = "Community Launch Rate",
            stepDownRoadmapNote = "Penetration sweet-spot for group coaching and AI feedback.",
            rationale = "Drives rapid adoption of structured feedback among serious individual learners."
        ),
        TierPricingSchedule(
            tierId = "career_sprint",
            tierName = "Career Sprint",
            strategy = IntroPricingStrategy.SKIMMING,
            supportsAnnualToggle = true,
            monthlyBdtDisplay = "549",
            monthlyUsdDisplay = "7.99",
            annualTotalBdt = "5,249",
            annualTotalUsd = "76.99",
            annualCompareBdt = "6,588",
            annualCompareUsd = "95.88",
            annualSavingsPercent = 20,
            consumerIntroBadge = "Intro Launch Offer",
            stepDownRoadmapNote = "Initial high-ROI launch at BDT 549; planned Phase-2 step-down to BDT 449 once mock interview library amortizes.",
            rationale = "Skims early value from tech job-seekers preparing for global US/EU interviews."
        ),
        TierPricingSchedule(
            tierId = "pro",
            tierName = "Pro",
            strategy = IntroPricingStrategy.SKIMMING,
            supportsAnnualToggle = true,
            monthlyBdtDisplay = "699",
            monthlyUsdDisplay = "9.99",
            annualTotalBdt = "6,699",
            annualTotalUsd = "95.99",
            annualCompareBdt = "8,388",
            annualCompareUsd = "119.88",
            annualSavingsPercent = 20,
            consumerIntroBadge = "Priority Track Offer",
            stepDownRoadmapNote = "Launches at BDT 699; stepped reductions unlocked for multi-month & annual cohorts.",
            rationale = "High initial margin funds personalized CEFR B1-C2 mentor feedback loops."
        ),
        TierPricingSchedule(
            tierId = "premium",
            tierName = "Premium",
            strategy = IntroPricingStrategy.SKIMMING,
            supportsAnnualToggle = true,
            monthlyBdtDisplay = "1,499+",
            monthlyUsdDisplay = "19.99+",
            annualTotalBdt = "14,399+",
            annualTotalUsd = "191.99+",
            annualCompareBdt = "17,988+",
            annualCompareUsd = "239.88+",
            annualSavingsPercent = 20,
            consumerIntroBadge = "Concierge Launch Tier",
            stepDownRoadmapNote = "Pure high-price skimming for 1-on-1 custom curriculum before automated AI coach scaling lowers delivery cost.",
            rationale = "Captures top consumer willingness-to-pay for white-glove study planning."
        ),
        TierPricingSchedule(
            tierId = "executive_team",
            tierName = "Executive & Team",
            strategy = IntroPricingStrategy.SKIMMING,
            supportsAnnualToggle = true,
            monthlyBdtDisplay = "2,999+",
            monthlyUsdDisplay = "39.99+",
            annualTotalBdt = "28,799+",
            annualTotalUsd = "383.99+",
            annualCompareBdt = "35,988+",
            annualCompareUsd = "479.88+",
            annualSavingsPercent = 20,
            consumerIntroBadge = "Founding Team Rate",
            stepDownRoadmapNote = "Enters high at BDT 2,999+ for 5 seats; introduces lower per-seat enterprise tiers in Phase-2.",
            rationale = "Recovers bespoke corporate glossary & B2B workspace development costs upfront."
        )
    )

    fun scheduleForTier(tierId: String): TierPricingSchedule? =
        tierSchedules.firstOrNull { it.tierId == tierId }

    fun resolveRate(
        tier: CoachingTier,
        region: CurrencyRegion,
        cycle: BillingCycle
    ): ResolvedTierPrice {
        val schedule = scheduleForTier(tier.id)
        val isBd = region == CurrencyRegion.BANGLADESH

        val regionalNote = ProductMixPricingRepository.resolveRegionalClarityNote(
            region = region,
            isFreeTier = tier.isFree
        )

        if (schedule == null || tier.isFree || !schedule.supportsAnnualToggle) {
            val baseAmount = if (isBd) {
                schedule?.monthlyBdtDisplay ?: tier.bdtPrice
            } else {
                schedule?.monthlyUsdDisplay ?: tier.usdPrice
            }
            val compareAmount = if (isBd) schedule?.compareMonthlyBdt else schedule?.compareMonthlyUsd
            return ResolvedTierPrice(
                primaryAmount = baseAmount,
                strikethroughAmount = compareAmount,
                periodLabel = tier.period,
                introOfferBadge = schedule?.consumerIntroBadge,
                savingsTag = if (compareAmount != null) "Special Offer" else null,
                billingNote = if (tier.isFree) "Free forever" else "One-time 7-day pass",
                regionalClarityNote = regionalNote
            )
        }

        return if (cycle == BillingCycle.ANNUAL && schedule.annualTotalBdt != null && schedule.annualTotalUsd != null) {
            val annualAmount = if (isBd) schedule.annualTotalBdt else schedule.annualTotalUsd
            val annualCompare = if (isBd) schedule.annualCompareBdt else schedule.annualCompareUsd
            val pct = schedule.annualSavingsPercent
            ResolvedTierPrice(
                primaryAmount = annualAmount,
                strikethroughAmount = annualCompare,
                periodLabel = "/year",
                introOfferBadge = schedule.consumerIntroBadge,
                savingsTag = if (pct > 0) "Save $pct%" else null,
                billingNote = "Billed yearly · Includes launch savings",
                regionalClarityNote = regionalNote
            )
        } else {
            val monthlyAmount = if (isBd) schedule.monthlyBdtDisplay else schedule.monthlyUsdDisplay
            val monthlyCompare = if (isBd) schedule.compareMonthlyBdt else schedule.compareMonthlyUsd
            ResolvedTierPrice(
                primaryAmount = monthlyAmount,
                strikethroughAmount = monthlyCompare,
                periodLabel = tier.period,
                introOfferBadge = schedule.consumerIntroBadge,
                savingsTag = if (monthlyCompare != null) "Intro Rate" else null,
                billingNote = "Flexible monthly billing · Cancel anytime",
                regionalClarityNote = regionalNote
            )
        }
    }
}
