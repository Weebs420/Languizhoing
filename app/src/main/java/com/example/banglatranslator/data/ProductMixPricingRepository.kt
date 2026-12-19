package com.example.banglatranslator.data

import com.example.banglatranslator.model.CurrencyRegion
import com.example.banglatranslator.model.DiscountPricingType
import com.example.banglatranslator.model.DiscountTypeSpec
import com.example.banglatranslator.model.GeographicalPricingSpec
import com.example.banglatranslator.model.GeographicalPricingType
import com.example.banglatranslator.model.PriceAdjustmentSpec
import com.example.banglatranslator.model.PriceAdjustmentType
import com.example.banglatranslator.model.ProductMixStrategySpec
import com.example.banglatranslator.model.ProductMixStrategyType

/**
 * Strictly internal Pricing Strategy specification registry for Bhasha AI
 * (Product Mix, Price-Adjustment, and Discount & Allowance rules).
 * Marketing jargon is intentionally hidden from consumer-facing UI.
 */
object ProductMixPricingRepository {

    val strategies: List<ProductMixStrategySpec> = listOf(
        ProductMixStrategySpec(
            type = ProductMixStrategyType.PRODUCT_LINE,
            order = 1,
            pricingLogic = "Set clear price steps across versions of the same core product based on cost differences, customer willingness to pay, and visible capability jumps.",
            primaryObjective = "Let learners self-select the depth they need without leaving anyone priced out.",
            bdtPriceAnchor = "৳79 (7-Day) → ৳199 (Learner) → ৳399 (Coach) → ৳699 (Pro)",
            usdPriceAnchor = "$0.99 (7-Day) → $2.99 (Learner) → $5.99 (Coach) → $9.99 (Pro)",
            bhashaAiExample = "Bhasha AI steps learners cleanly from Student Pass to Learner, Coach, Career Sprint, Pro, and Premium—each tier unlocks clearer feedback, SRS fluency tracking, and mentor milestones.",
            realWorldExample = "Smartphones priced across 128 GB, 256 GB, and 512 GB models, or a Honda Civic offered in LX, EX, and Touring trims.",
            marginGuardrail = "Keep noticeable value gaps between tiers so the middle flagship (Coach) stays the high-confidence default."
        ),
        ProductMixStrategySpec(
            type = ProductMixStrategyType.OPTIONAL_PRODUCT,
            order = 2,
            pricingLogic = "Price the base product competitively to win broad adoption, then offer optional add-ons and upgrades separately for users who want specialized features.",
            primaryObjective = "Keep entry prices approachable while monetizing specialist needs.",
            bdtPriceAnchor = "Base Free / Coach + Paid 1:1 Conversation & Document Add-Ons",
            usdPriceAnchor = "Base Free / Coach + Optional Live Mentor & Studio Add-Ons",
            bhashaAiExample = "Core Bangla-English translation stays permanently free; learners optionally pay separately for 1:1 private conversation practice, bespoke CEFR feedback, or specialized career prep.",
            realWorldExample = "A base car model priced lower, with GPS navigation, leather seats, and panoramic sunroof sold as paid options.",
            marginGuardrail = "Never cripple the base product just to force add-ons—optional extras should amplify delight, not fix broken basics."
        ),
        ProductMixStrategySpec(
            type = ProductMixStrategyType.CAPTIVE_PRODUCT,
            order = 3,
            pricingLogic = "Offer the primary platform or hardware at a low (or zero) entry price, generating recurring revenue from essential supplies or packs that work specifically with it.",
            primaryObjective = "Maximize install base with the main product and earn steady margin on required companions.",
            bdtPriceAnchor = "৳0 Translator Core + Paid Offline Packs & Structured Coaching",
            usdPriceAnchor = "$0 Translator Core + Essential Offline Dialect & Study Packs",
            bhashaAiExample = "Bhasha AI's free translator builds daily habit and reliance; serious travelers and exam takers unlock full Dhaka/Sylheti offline voice packs and guided SRS coaching to complete the system.",
            realWorldExample = "Inkjet printers sold near cost while replacement ink cartridges carry high margin, or razor handles paired with proprietary blades.",
            marginGuardrail = "Ensure companion pricing feels fair and transparent—overpricing essential accessories triggers resentment and churn."
        ),
        ProductMixStrategySpec(
            type = ProductMixStrategyType.BY_PRODUCT,
            order = 4,
            pricingLogic = "Package and sell secondary outputs generated naturally during core operations to cover waste/compute costs and boost net profitability.",
            primaryObjective = "Turn operational exhaust or secondary content into incremental value.",
            bdtPriceAnchor = "History & Dialect Slips → Curated Micro-Flashcard & Mistake Packs",
            usdPriceAnchor = "Logged Usage & Mistakes → Low-Cost Targeted Review Packs",
            bhashaAiExample = "Common Bangla translation slips, regional tone adjustments, and logged learner mistake patterns are curated into targeted flashcard decks and low-cost 7-day Student Passes.",
            realWorldExample = "A lumber mill selling sawdust and wood chips to particleboard or pellet makers, or a sugar refinery selling molasses and bagasse.",
            marginGuardrail = "Respect user privacy—only package anonymized, aggregated linguistic patterns or public curriculum insights."
        ),
        ProductMixStrategySpec(
            type = ProductMixStrategyType.PRODUCT_BUNDLE,
            order = 5,
            pricingLogic = "Combine multiple products or services into a single package priced lower than buying each component individually.",
            primaryObjective = "Increase average order value and introduce users to features they might skip alone.",
            bdtPriceAnchor = "Annual Coach Bundle: ৳3,599/yr vs ৳4,788 (Save 25%)",
            usdPriceAnchor = "Annual Coach Bundle: $53.99/yr vs $71.88 (Save 25%)",
            bhashaAiExample = "Bhasha AI's Annual plans bundle offline dialect packs, spaced-repetition flashcards, pronunciation audio, and milestone coaching at up to 25% off regular monthly pricing.",
            realWorldExample = "Fast-food value meals (burger + fries + drink for less than separate items) or Microsoft 365 bundling Word, Excel, PowerPoint, and OneDrive.",
            marginGuardrail = "The bundle discount must visibly beat standalone totals while keeping at least one hero feature users already crave."
        )
    )

    val adjustmentStrategies: List<PriceAdjustmentSpec> = listOf(
        PriceAdjustmentSpec(
            type = PriceAdjustmentType.DISCOUNT_ALLOWANCE,
            order = 1,
            pricingLogic = "Reward specific buying behaviors—such as paying annually upfront, enrolling early, or trading in—with a structured price reduction or credit allowance.",
            bdtPriceAnchor = "Save 20%–25% on Annual Commitments (৳1,799 vs ৳2,388)",
            usdPriceAnchor = "Save 20%–25% on Annual Commitments ($26.99 vs $35.88)",
            bhashaAiExample = "Bhasha AI rewards annual commitment on Learner and Coach with a 25% billing discount (20% on Career Sprint through Executive & Team) for paying upfront instead of monthly.",
            realWorldExample = "2/10 net 30 cash discounts on wholesale invoices, seasonal bulk-order rebates, or smartphone trade-in allowances for returning an old device.",
            marginGuardrail = "Tie discounts strictly to valuable behaviors (annual lock-in, referrals, volume)—never discount passively without a customer action."
        ),
        PriceAdjustmentSpec(
            type = PriceAdjustmentType.SEGMENTED,
            order = 2,
            pricingLogic = "Charge distinct customer segments different prices for the same underlying core engine based on willingness to pay, cohort role, or usage context.",
            bdtPriceAnchor = "Student Pass ৳79 · Individual Coach ৳399 · Team ৳2,999+",
            usdPriceAnchor = "Student Pass $0.99 · Coach $5.99 · Executive & Team $39.99+",
            bhashaAiExample = "University exam candidates pay ৳79 for a 7-Day Student Pass, career seekers pay ৳549 for Career Sprint, and corporate NGOs pay ৳2,999+ for 5-seat Executive & Team workspaces.",
            realWorldExample = "Student and senior discounts at museums or cinemas, and airline economy vs. business-class fares on the exact same flight.",
            marginGuardrail = "Keep segment boundaries clearly defined (e.g., exam duration, seat count, workspace admin) so high-ROI buyers don't downgrade."
        ),
        PriceAdjustmentSpec(
            type = PriceAdjustmentType.PSYCHOLOGICAL,
            order = 3,
            pricingLogic = "Structure price digits and reference anchors so buyers perceive stronger fairness, savings, and quality signals.",
            bdtPriceAnchor = "৳79, ৳199, ৳399, ৳699 + Strikethrough Anchors (৳299 → ৳199)",
            usdPriceAnchor = "$0.99, $2.99, $5.99, $9.99 + Regular Rate Anchors",
            bhashaAiExample = "Bhasha AI uses left-digit charm endings (৳199 instead of ৳200, $2.99 instead of $3.00) paired with crossed-out standard prices and a 'MOST POPULAR' Coach badge.",
            realWorldExample = "Retail pricing at $9.99 instead of $10.00 to emphasize affordability, or luxury watches priced at round numbers ($5,000) to signal prestige.",
            marginGuardrail = "Keep anchor reference prices honest and verifiable—fabricated 'was' prices destroy user trust instantly."
        ),
        PriceAdjustmentSpec(
            type = PriceAdjustmentType.PROMOTIONAL,
            order = 4,
            pricingLogic = "Temporarily drop prices below standard list rates to spark immediate trial, overcome switching hesitation, or celebrate launch windows.",
            bdtPriceAnchor = "7-Day Starter Offer ৳79 (Reg. ৳129) · Early Learner ৳199 (Reg. ৳299)",
            usdPriceAnchor = "7-Day Starter Offer $0.99 (Reg. $1.99) · Intro Rate $2.99 (Reg. $4.99)",
            bhashaAiExample = "Bhasha AI runs time-bounded Introductory Launch Rates on Student Pass, Learner, and Coach to help first-time translators build a daily study habit fast.",
            realWorldExample = "Black Friday flash sales, 0% introductory financing on appliances, or Eid/New Year storewide weekend coupons.",
            marginGuardrail = "Keep promotions genuinely temporary—permanent sales train customers to wait and erode perceived brand value."
        ),
        PriceAdjustmentSpec(
            type = PriceAdjustmentType.GEOGRAPHICAL,
            order = 5,
            pricingLogic = "Adjust effective prices across domestic cities or delivery zones to reflect local purchasing conditions, freight/bandwidth costs, or regional hubs.",
            bdtPriceAnchor = "Zone-Aware Offline Pack & Campus Workshop Rates",
            usdPriceAnchor = "Local Market & Campus Hub Adjustments",
            bhashaAiExample = "Regional dialect packs (Dhaka, Sylheti, Chattogram) and university campus bootcamps tailor local payment options (bKash/Nagad zones) and workshop rates by region.",
            realWorldExample = "Zone-based shipping surcharges for remote islands, or higher retail fuel and dining prices in metro city centers vs. rural towns.",
            marginGuardrail = "Communicate regional differences clearly—hidden checkout surcharges drive immediate cart abandonment."
        ),
        PriceAdjustmentSpec(
            type = PriceAdjustmentType.DYNAMIC,
            order = 6,
            pricingLogic = "Continuously adjust prices in real time based on live demand spikes, peak capacity utilization, and seasonal urgency.",
            bdtPriceAnchor = "Peak Pre-Exam / Interview Cohort Windows vs Off-Peak Slots",
            usdPriceAnchor = "Live Demand-Matched Mentor & Sprint Availability",
            bhashaAiExample = "During peak IELTS/BCS exam seasons or urgent 1:1 mentor slot demand, priority rush coaching slots price higher while off-peak self-paced practice stays affordable.",
            realWorldExample = "Ride-share surge pricing during rush hour rain, airline seats rising days before departure, or weekend hotel rate fluctuations.",
            marginGuardrail = "Maintain a stable, transparent free or fixed-rate baseline so surge spikes never lock out everyday learners."
        ),
        PriceAdjustmentSpec(
            type = PriceAdjustmentType.INTERNATIONAL,
            order = 7,
            pricingLogic = "Tailor pricing per country around local purchasing power, currency stability, payment rails, tax rules, and competitive alternatives.",
            bdtPriceAnchor = "Bangladesh Domestic: ৳199/mo (Learner) · ৳399/mo (Coach)",
            usdPriceAnchor = "Global Diaspora (US/UK/EU/Middle East): $2.99/mo · $5.99/mo",
            bhashaAiExample = "Bhasha AI switches cleanly between Bangladesh (৳) domestic purchasing-power pricing and International ($) diaspora pricing via the region selector on the Pricing screen.",
            realWorldExample = "Spotify, Netflix, or Adobe Creative Cloud offering localized monthly rates in Bangladesh/India versus higher USD/EUR/GBP pricing in North America and Europe.",
            marginGuardrail = "Balance cross-border purchasing power parity with local payment support and guard against cross-region billing abuse."
        )
    )

    val discountTypes: List<DiscountTypeSpec> = listOf(
        DiscountTypeSpec(
            type = DiscountPricingType.CASH,
            order = 1,
            mechanicSummary = "Rewards buyers who pay upfront immediately instead of deferring payments over monthly cycles or credit windows.",
            bdtBillingAnchor = "Annual Upfront: Learner ৳1,799 vs ৳2,388 · Coach ৳3,599 vs ৳4,788 (-25%)",
            usdBillingAnchor = "Annual Upfront: Learner $26.99 vs $35.88 · Coach $53.99 vs $71.88 (-25%)",
            bhashaAiBillingExample = "Paying upfront for a 12-month Learner or Coach commitment via bKash, Nagad, or card unlocks an immediate 25% annual cash discount (20% on Career Sprint through Executive & Team).",
            retailExample = "Wholesale B2B invoice terms like '2/10, net 30'—giving a 2% cash deduction when the buyer settles within 10 days instead of 30.",
            guardrail = "Confirm upfront payment clears completely before applying the annual discount to prevent installment or chargeback arbitrage."
        ),
        DiscountTypeSpec(
            type = DiscountPricingType.QUANTITY,
            order = 2,
            mechanicSummary = "Reduces the effective price per unit or seat when customers commit to larger volumes in one order.",
            bdtBillingAnchor = "Executive & Team 5+ Seats: ৳2,999+/mo (vs 5× ৳699 Pro = ৳3,495+)",
            usdBillingAnchor = "Executive & Team 5+ Seats: $39.99+/mo (vs 5× $9.99 Pro = $49.95+)",
            bhashaAiBillingExample = "Universities, NGOs, and export teams purchasing 5+ seats together on Executive & Team get reduced per-learner billing plus a shared team glossary instead of separate Pro licenses.",
            retailExample = "Wholesale paper or electronics distributors charging $12/unit for 1–9 boxes, $10/unit for 10–49 boxes, and $8.50/unit for 50+ boxes.",
            guardrail = "Enforce verified seat minimums and non-stackable volume brackets so small orders cannot split invoices to game bulk tiers."
        ),
        DiscountTypeSpec(
            type = DiscountPricingType.SEASONAL,
            order = 3,
            mechanicSummary = "Offers temporary price reductions during predictable slow demand months to keep learner engagement and capacity steady.",
            bdtBillingAnchor = "Off-Peak Cohort Window: Early Learner ৳199/mo (Reg. ৳299)",
            usdBillingAnchor = "Off-Peak Cohort Window: Early Learner $2.99/mo (Reg. $4.99)",
            bhashaAiBillingExample = "Between peak BCS, IELTS, and university exam seasons, Bhasha AI opens off-season Early Learner renewal windows to keep daily speaking practice active during quieter months.",
            retailExample = "Winter jackets discounted 35% in late spring, or Cox's Bazar hotels offering off-monsoon weekday rates to maintain steady room occupancy.",
            guardrail = "Keep seasonal markdowns strictly bound to off-peak calendar windows so peak exam cohorts still pay standard anchor pricing."
        ),
        DiscountTypeSpec(
            type = DiscountPricingType.TRADE_IN,
            order = 4,
            mechanicSummary = "Credits the residual value of a customer's older product or starter pass toward upgrading to a higher tier.",
            bdtBillingAnchor = "7-Day Student Pass (৳79) Credited Toward Monthly Learner (৳199)",
            usdBillingAnchor = "7-Day Student Pass ($0.99) Credited Toward Monthly Learner ($2.99)",
            bhashaAiBillingExample = "Learners who purchase a 7-Day Student Pass can trade in their active pass credit within 7 days for an instant deduction when upgrading to Monthly Learner or Coach without double-paying.",
            retailExample = "Smartphone brands deducting $150–$500 at checkout when a buyer trades in an older handset, or auto dealers applying used-car trade-in equity.",
            guardrail = "Limit trade-in upgrade credits to one active starter pass per account within a clear 7-day window to protect net ARPU."
        ),
        DiscountTypeSpec(
            type = DiscountPricingType.PROMOTIONAL,
            order = 5,
            mechanicSummary = "Compensates retail partners, clubs, or creators via fee rebates or credits when they actively advertise and distribute the product.",
            bdtBillingAnchor = "Campus & Creator Co-Promo: ৳100–৳200 Billing Credit per Verified Cohort",
            usdBillingAnchor = "Campus & Creator Co-Promo: $1.50–$3.00 Billing Credit per Verified Cohort",
            bhashaAiBillingExample = "University English clubs, coaching centers, and Bangla study creators receive promotional billing credits or partner fee rebates when featuring Bhasha AI in local workshops and study campaigns.",
            retailExample = "Consumer electronics or FMCG brands granting a 5% co-op advertising allowance to retail chains that fund end-cap displays and weekly store flyers.",
            guardrail = "Release promotional allowances only upon verified campaign delivery or qualified learner activations—never as unverified payouts."
        )
    )

    val geographicalPricingTypes: List<GeographicalPricingSpec> = listOf(
        GeographicalPricingSpec(
            type = GeographicalPricingType.FOB_ORIGIN,
            order = 1,
            mechanicSummary = "The customer takes ownership at the seller's dispatch point and pays the actual shipping or delivery cost based on their destination.",
            bdtOperationalAnchor = "Printed Study Kits & Corporate Team Packs: Base Pack + Actual Courier Fee",
            usdOperationalAnchor = "Physical Workbooks / Bulk Merchandise: Base Price + Carrier Shipping",
            bhashaAiApplication = "Applied strictly to optional physical deliverables—such as printed Dhaka/Sylheti pocket workbooks or corporate team welcome kits—where the buyer selects their preferred courier tier at checkout.",
            commerceExample = "A furniture maker in Chattogram quoting an ex-factory price while buyers in Sylhet or Rajshahi pay their own actual truck or courier freight from the factory gate.",
            guardrail = "Never apply variable delivery surcharges to core digital subscriptions; reserve buyer-paid courier pricing strictly for optional physical kits."
        ),
        GeographicalPricingSpec(
            type = GeographicalPricingType.UNIFORM_DELIVERED,
            order = 2,
            mechanicSummary = "Every customer across a national market pays the exact same all-inclusive delivered price regardless of distance or local infrastructure.",
            bdtOperationalAnchor = "All 64 Districts in Bangladesh: Same ৳79 / ৳199 / ৳399 / ৳699 Rate",
            usdOperationalAnchor = "Unified International Rate: Same $0.99 / $2.99 / $5.99 / $9.99 Tier",
            bhashaAiApplication = "Every Bangladeshi learner—whether in central Dhaka, coastal Cox's Bazar, or rural northern upazilas—pays the exact same flat BDT plan price with zero regional network surcharge.",
            commerceExample = "National e-commerce brands or pizza chains charging one flat 'free-delivery' nationwide price across every city and district.",
            guardrail = "Verify average bandwidth and payment-rail cost stays safely under the uniform subscription margin across remote districts."
        ),
        GeographicalPricingSpec(
            type = GeographicalPricingType.ZONE_PRICING,
            order = 3,
            mechanicSummary = "The seller divides markets into broad geographic zones and assigns a uniform price within each zone while varying rates between zones.",
            bdtOperationalAnchor = "Zone A (Bangladesh Domestic ৳) vs. Campus Bootcamp Hubs",
            usdOperationalAnchor = "Zone B (Global Diaspora $: US / UK / EU / Middle East)",
            bhashaAiApplication = "Bhasha AI separates Bangladesh Domestic (BDT ৳199 Learner / ৳399 Coach) and International Diaspora (USD $2.99 / $5.99) purchasing-power zones, plus Dhaka vs. regional university workshop zones.",
            commerceExample = "Parcel carriers and bottled beverage distributors setting Zone 1 metro pricing, Zone 2 regional highway pricing, and Zone 3 remote island pricing.",
            guardrail = "Keep zone boundaries simple and transparent (two clear currency regions) so users never encounter confusing postcode surcharges."
        ),
        GeographicalPricingSpec(
            type = GeographicalPricingType.FREIGHT_ABSORPTION,
            order = 4,
            mechanicSummary = "The seller absorbs part or all of the shipping, payment-gateway, or delivery overhead internally to stay competitive against closer rivals.",
            bdtOperationalAnchor = "bKash / Nagad Gateway Fees & Offline Pack CDN Bandwidth Absorbed",
            usdOperationalAnchor = "Cross-Border Card Processing & Voice TTS Compute Absorbed",
            bhashaAiApplication = "Instead of adding 1.8%–2.9% mobile-wallet cash-out fees or offline voice pack download charges onto the customer's checkout bill, Bhasha AI absorbs gateway and CDN costs inside its flat plan price.",
            commerceExample = "An appliance manufacturer absorbing cross-country freight charges so distant retailers pay the same landed cost as local competitors.",
            guardrail = "Monitor gateway fee % and heavy offline pack downloads on low-ARPU passes so absorbed overhead never turns a tier margin-negative."
        )
    )

    fun byType(type: ProductMixStrategyType): ProductMixStrategySpec =
        strategies.firstOrNull { it.type == type } ?: strategies.first()

    fun adjustmentByType(type: PriceAdjustmentType): PriceAdjustmentSpec =
        adjustmentStrategies.firstOrNull { it.type == type } ?: adjustmentStrategies.first()

    fun discountByType(type: DiscountPricingType): DiscountTypeSpec =
        discountTypes.firstOrNull { it.type == type } ?: discountTypes.first()

    fun geographicalByType(type: GeographicalPricingType): GeographicalPricingSpec =
        geographicalPricingTypes.firstOrNull { it.type == type } ?: geographicalPricingTypes.first()

    /**
     * Consumer-safe, zero-jargon regional clarity note driven silently by Uniform-delivered,
     * Zone, and Freight-absorption policies without exposing marketing terminology.
     */
    fun resolveRegionalClarityNote(region: CurrencyRegion, isFreeTier: Boolean): String =
        when {
            isFreeTier -> "Free everywhere · No extra region or gateway fees"
            region == CurrencyRegion.BANGLADESH -> "Same rate across all 64 districts · bKash & Nagad fees included"
            else -> "Unified international rate · Card processing fees included"
        }
}

