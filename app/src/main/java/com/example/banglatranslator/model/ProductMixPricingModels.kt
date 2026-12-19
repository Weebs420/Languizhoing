package com.example.banglatranslator.model

import androidx.compose.runtime.Immutable

enum class ProductMixStrategyType(
    val id: String,
    val displayName: String,
    val shortPillLabel: String,
    val shortcut: String
) {
    PRODUCT_LINE(
        id = "product_line",
        displayName = "Product line",
        shortPillLabel = "Product Line",
        shortcut = "Different prices for different models"
    ),
    OPTIONAL_PRODUCT(
        id = "optional_product",
        displayName = "Optional product",
        shortPillLabel = "Optional",
        shortcut = "Extra features cost extra"
    ),
    CAPTIVE_PRODUCT(
        id = "captive_product",
        displayName = "Captive product",
        shortPillLabel = "Captive",
        shortcut = "Main product + necessary accessories"
    ),
    BY_PRODUCT(
        id = "by_product",
        displayName = "By-product",
        shortPillLabel = "By-Product",
        shortcut = "Sell manufacturing leftovers"
    ),
    PRODUCT_BUNDLE(
        id = "product_bundle",
        displayName = "Product bundle",
        shortPillLabel = "Bundle",
        shortcut = "Combine products at lower total price"
    )
}

@Immutable
data class ProductMixStrategySpec(
    val type: ProductMixStrategyType,
    val order: Int,
    val pricingLogic: String,
    val primaryObjective: String,
    val bdtPriceAnchor: String,
    val usdPriceAnchor: String,
    val bhashaAiExample: String,
    val realWorldExample: String,
    val marginGuardrail: String
)

enum class PricingPlaybookTrack(
    val id: String,
    val label: String
) {
    PRODUCT_MIX("product_mix", "Product Mix (5)"),
    PRICE_ADJUSTMENT("price_adjustment", "Price Adjustments (7)")
}

enum class PriceAdjustmentType(
    val id: String,
    val displayName: String,
    val shortPillLabel: String,
    val shortcut: String
) {
    DISCOUNT_ALLOWANCE(
        id = "discount_allowance",
        displayName = "Discount and Allowance Pricing",
        shortPillLabel = "Discount",
        shortcut = "Reducing price to reward customers"
    ),
    SEGMENTED(
        id = "segmented",
        displayName = "Segmented Pricing",
        shortPillLabel = "Segmented",
        shortcut = "Different customers pay different prices"
    ),
    PSYCHOLOGICAL(
        id = "psychological",
        displayName = "Psychological Pricing",
        shortPillLabel = "Psychological",
        shortcut = "Price affects customer perception"
    ),
    PROMOTIONAL(
        id = "promotional",
        displayName = "Promotional Pricing",
        shortPillLabel = "Promotional",
        shortcut = "Temporary price reduction"
    ),
    GEOGRAPHICAL(
        id = "geographical",
        displayName = "Geographical Pricing",
        shortPillLabel = "Geographical",
        shortcut = "Price varies by location"
    ),
    DYNAMIC(
        id = "dynamic",
        displayName = "Dynamic Pricing",
        shortPillLabel = "Dynamic",
        shortcut = "Price changes with demand"
    ),
    INTERNATIONAL(
        id = "international",
        displayName = "International Pricing",
        shortPillLabel = "International",
        shortcut = "Different prices in different countries"
    )
}

@Immutable
data class PriceAdjustmentSpec(
    val type: PriceAdjustmentType,
    val order: Int,
    val pricingLogic: String,
    val bdtPriceAnchor: String,
    val usdPriceAnchor: String,
    val bhashaAiExample: String,
    val realWorldExample: String,
    val marginGuardrail: String
)

enum class DiscountPricingType(
    val id: String,
    val displayName: String,
    val shortPillLabel: String,
    val triggerHook: String
) {
    CASH(
        id = "cash_discount",
        displayName = "Cash discount",
        shortPillLabel = "Cash",
        triggerHook = "Early payment"
    ),
    QUANTITY(
        id = "quantity_discount",
        displayName = "Quantity discount",
        shortPillLabel = "Quantity",
        triggerHook = "Bulk purchase"
    ),
    SEASONAL(
        id = "seasonal_discount",
        displayName = "Seasonal discount",
        shortPillLabel = "Seasonal",
        triggerHook = "Off-season purchase"
    ),
    TRADE_IN(
        id = "trade_in_allowance",
        displayName = "Trade-in allowance",
        shortPillLabel = "Trade-In",
        triggerHook = "Return old product"
    ),
    PROMOTIONAL(
        id = "promotional_allowance",
        displayName = "Promotional allowance",
        shortPillLabel = "Promotional",
        triggerHook = "Retailer advertising support"
    )
}

@Immutable
data class DiscountTypeSpec(
    val type: DiscountPricingType,
    val order: Int,
    val mechanicSummary: String,
    val bdtBillingAnchor: String,
    val usdBillingAnchor: String,
    val bhashaAiBillingExample: String,
    val retailExample: String,
    val guardrail: String
)

enum class GeographicalPricingType(
    val id: String,
    val displayName: String,
    val triggerHook: String
) {
    FOB_ORIGIN(
        id = "fob_origin",
        displayName = "FOB-origin pricing",
        triggerHook = "Buyer pays shipping from factory"
    ),
    UNIFORM_DELIVERED(
        id = "uniform_delivered",
        displayName = "Uniform-delivered pricing",
        triggerHook = "Same price for everyone"
    ),
    ZONE_PRICING(
        id = "zone_pricing",
        displayName = "Zone pricing",
        triggerHook = "Different prices by distance zone"
    ),
    FREIGHT_ABSORPTION(
        id = "freight_absorption",
        displayName = "Freight-absorption pricing",
        triggerHook = "Seller absorbs shipping cost"
    )
}

@Immutable
data class GeographicalPricingSpec(
    val type: GeographicalPricingType,
    val order: Int,
    val mechanicSummary: String,
    val bdtOperationalAnchor: String,
    val usdOperationalAnchor: String,
    val bhashaAiApplication: String,
    val commerceExample: String,
    val guardrail: String
)



