package com.example.banglatranslator.model

import androidx.compose.runtime.Immutable

/**
 * Internal 5-Stage Product Life Cycle (PLC) Strategy Models:
 * - Development:  Sales = None           | Profit = Investment/loss | Main idea = Product creation
 * - Introduction: Sales = Slow           | Profit = Low             | Main idea = Product launch
 * - Growth:       Sales = Rapid increase | Profit = Increasing      | Main idea = Market expansion
 * - Maturity:     Sales = Slow growth    | Profit = Stabilized      | Main idea = Retain customers
 * - Decline:      Sales = Decreasing     | Profit = Decreasing      | Main idea = Maintain, harvest or drop
 *
 * Strictly internal strategy taxonomy — hidden from end-user UI.
 */
enum class PlcStage(
    val stageNumber: Int,
    val title: String,
    val salesProfile: String,
    val profitProfile: String,
    val mainIdea: String
) {
    DEVELOPMENT(1, "Development", "None", "Investment/loss", "Product creation"),
    INTRODUCTION(2, "Introduction", "Slow", "Low", "Product launch"),
    GROWTH(3, "Growth", "Rapid increase", "Increasing", "Market expansion"),
    MATURITY(4, "Maturity", "Slow growth", "Stabilized", "Retain customers"),
    DECLINE(5, "Decline", "Decreasing", "Decreasing", "Maintain, harvest or drop")
}

@Immutable
data class PlcStageSpec(
    val stage: PlcStage,
    val bhashaAiStatus: String,
    val strategicLever: String,
    val successKpi: String
)

enum class PlcDeclineAction(val label: String) {
    MAINTAIN("Maintain"),
    HARVEST("Harvest"),
    DROP("Drop")
}

@Immutable
data class PlcFeatureMapping(
    val id: String,
    val featureName: String,
    val currentStage: PlcStage,
    val declineDisposition: PlcDeclineAction? = null,
    val rationale: String
)

enum class QuickStartStepId {
    TRY_TONE,
    PREPARE_OFFLINE,
    EXPLORE_KITS_OR_STAR
}

@Immutable
data class QuickStartStepItem(
    val id: QuickStartStepId,
    val stepNumber: Int,
    val title: String,
    val subtitle: String,
    val actionLabel: String
)

@Immutable
data class DailyStreakDayItem(
    val dayLabel: String,
    val isToday: Boolean,
    val completed: Boolean
)

@Immutable
data class RetentionMilestoneSnapshot(
    val currentStreakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val totalActiveDays: Int = 0,
    val totalPracticeActions: Int = 0,
    val todayPracticeCount: Int = 0,
    val practicedToday: Boolean = false,
    val currentBadgeTitle: String = "Fresh Starter",
    val nextMilestoneTitle: String = "3-Day Habit Spark",
    val progressToNextMilestone: Float = 0f,
    val milestoneSummaryHint: String = "Complete a translation or word review to start your daily streak.",
    val recentWeekDays: List<DailyStreakDayItem> = emptyList()
)
