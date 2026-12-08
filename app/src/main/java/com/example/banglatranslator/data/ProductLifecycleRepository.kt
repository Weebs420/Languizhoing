package com.example.banglatranslator.data

import android.content.Context
import android.content.SharedPreferences
import com.example.banglatranslator.model.PlcDeclineAction
import com.example.banglatranslator.model.PlcFeatureMapping
import com.example.banglatranslator.model.PlcStage
import com.example.banglatranslator.model.PlcStageSpec
import com.example.banglatranslator.model.QuickStartStepId
import com.example.banglatranslator.model.QuickStartStepItem
import com.example.banglatranslator.model.RetentionMilestoneSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar

/**
 * Internal Product Life Cycle (PLC) Strategy Registry & Habit Retention Manager.
 * Positions Bhasha AI in the Introduction-to-Growth transition while powering
 * zero-jargon First-Run Quick-Start onboarding and Daily Streak & Milestone retention.
 */
object ProductLifecycleRepository {

    private const val PREFS_NAME = "bhasha_plc_retention_prefs"
    private const val KEY_QUICK_START_DISMISSED = "quick_start_dismissed"
    private const val KEY_COMPLETED_STEP_IDS = "quick_start_completed_ids"
    private const val KEY_CURRENT_STREAK = "retention_current_streak"
    private const val KEY_LONGEST_STREAK = "retention_longest_streak"
    private const val KEY_TOTAL_ACTIVE_DAYS = "retention_total_active_days"
    private const val KEY_LAST_ACTIVE_DAY = "retention_last_active_local_day"
    private const val KEY_TOTAL_PRACTICE_ACTIONS = "retention_total_practice_actions"

    private var prefs: SharedPreferences? = null

    private val _quickStartDismissed = MutableStateFlow(false)
    val quickStartDismissed: StateFlow<Boolean> = _quickStartDismissed.asStateFlow()

    private val _manualCompletedSteps = MutableStateFlow<Set<QuickStartStepId>>(emptySet())
    val manualCompletedSteps: StateFlow<Set<QuickStartStepId>> = _manualCompletedSteps.asStateFlow()

    private val _retentionSnapshot = MutableStateFlow(RetentionMilestoneSnapshot())
    val retentionSnapshot: StateFlow<RetentionMilestoneSnapshot> = _retentionSnapshot.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp

        _quickStartDismissed.value = sp.getBoolean(KEY_QUICK_START_DISMISSED, false)
        val savedIds = sp.getStringSet(KEY_COMPLETED_STEP_IDS, emptySet()).orEmpty()
        _manualCompletedSteps.value = savedIds.mapNotNull { raw ->
            QuickStartStepId.entries.firstOrNull { it.name == raw }
        }.toSet()

        refreshRetentionSnapshot()
    }

    fun markQuickStartStepDone(stepId: QuickStartStepId) {
        val next = _manualCompletedSteps.value + stepId
        _manualCompletedSteps.value = next
        prefs?.edit()?.putStringSet(KEY_COMPLETED_STEP_IDS, next.map { it.name }.toSet())?.apply()
    }

    fun setQuickStartDismissed(dismissed: Boolean) {
        _quickStartDismissed.value = dismissed
        prefs?.edit()?.putBoolean(KEY_QUICK_START_DISMISSED, dismissed)?.apply()
    }

    fun recordDailyPractice() {
        val sp = prefs ?: return
        val today = currentLocalDayIndex()
        val lastDay = sp.getLong(KEY_LAST_ACTIVE_DAY, -1L)
        var currentStreak = sp.getInt(KEY_CURRENT_STREAK, 0)
        var longestStreak = sp.getInt(KEY_LONGEST_STREAK, 0)
        var totalDays = sp.getInt(KEY_TOTAL_ACTIVE_DAYS, 0)
        val totalActions = sp.getInt(KEY_TOTAL_PRACTICE_ACTIONS, 0) + 1

        if (lastDay != today) {
            currentStreak = if (lastDay == today - 1L) currentStreak + 1 else 1
            totalDays += 1
            if (currentStreak > longestStreak) longestStreak = currentStreak
            sp.edit()
                .putInt(KEY_CURRENT_STREAK, currentStreak)
                .putInt(KEY_LONGEST_STREAK, longestStreak)
                .putInt(KEY_TOTAL_ACTIVE_DAYS, totalDays)
                .putLong(KEY_LAST_ACTIVE_DAY, today)
                .putInt(KEY_TOTAL_PRACTICE_ACTIONS, totalActions)
                .apply()
        } else {
            sp.edit()
                .putInt(KEY_TOTAL_PRACTICE_ACTIONS, totalActions)
                .apply()
        }
        refreshRetentionSnapshot()
    }

    private fun refreshRetentionSnapshot() {
        val sp = prefs ?: return
        val today = currentLocalDayIndex()
        val lastDay = sp.getLong(KEY_LAST_ACTIVE_DAY, -1L)
        val storedStreak = sp.getInt(KEY_CURRENT_STREAK, 0)
        val effectiveStreak = when {
            lastDay == today || lastDay == today - 1L -> storedStreak
            else -> 0
        }
        val longest = sp.getInt(KEY_LONGEST_STREAK, effectiveStreak)
        val totalDays = sp.getInt(KEY_TOTAL_ACTIVE_DAYS, 0)
        val totalActions = sp.getInt(KEY_TOTAL_PRACTICE_ACTIONS, 0)
        val practicedToday = lastDay == today

        val (badge, nextTitle, targetDays) = when {
            effectiveStreak >= 30 -> Triple("Monthly Polyglot", "60-Day Fluency Legend", 60)
            effectiveStreak >= 14 -> Triple("2-Week Fluent Builder", "30-Day Monthly Polyglot", 30)
            effectiveStreak >= 7 -> Triple("7-Day Steady Learner", "14-Day Fluent Builder", 14)
            effectiveStreak >= 3 -> Triple("3-Day Habit Spark", "7-Day Steady Learner", 7)
            effectiveStreak >= 1 -> Triple("Day 1 Momentum", "3-Day Habit Spark", 3)
            else -> Triple("Ready to Start", "3-Day Habit Spark", 3)
        }
        val progress = (effectiveStreak.toFloat() / targetDays.toFloat()).coerceIn(0f, 1f)
        val remaining = (targetDays - effectiveStreak).coerceAtLeast(0)
        val hint = when {
            effectiveStreak == 0 -> "Translate a phrase or review a flashcard today to light Day 1."
            practicedToday && remaining > 0 -> "Practiced today! $remaining more day(s) to unlock $nextTitle."
            !practicedToday && remaining > 0 -> "Keep your ${effectiveStreak}-day streak alive today — $remaining day(s) to $nextTitle."
            else -> "Milestone reached! Keep practicing daily to lock in fluency."
        }

        _retentionSnapshot.value = RetentionMilestoneSnapshot(
            currentStreakDays = effectiveStreak,
            longestStreakDays = longest,
            totalActiveDays = totalDays,
            totalPracticeActions = totalActions,
            practicedToday = practicedToday,
            currentBadgeTitle = badge,
            nextMilestoneTitle = nextTitle,
            progressToNextMilestone = progress,
            milestoneSummaryHint = hint
        )
    }

    private fun currentLocalDayIndex(): Long {
        val cal = Calendar.getInstance()
        val offsetMs = cal.timeZone.getOffset(cal.timeInMillis).toLong()
        return (cal.timeInMillis + offsetMs) / 86_400_000L
    }

    // =========================================================================
    // ZERO-JARGON FIRST-RUN QUICK-START STEPS (INTRODUCTION STAGE ADOPTION)
    // =========================================================================
    val quickStartSteps: List<QuickStartStepItem> = listOf(
        QuickStartStepItem(
            id = QuickStartStepId.TRY_TONE,
            stepNumber = 1,
            title = "Translate with Natural Tone",
            subtitle = "Switch between Casual, Neutral, or Formal (আপনি) and listen to pronunciation.",
            actionLabel = "Run Sample"
        ),
        QuickStartStepItem(
            id = QuickStartStepId.PREPARE_OFFLINE,
            stepNumber = 2,
            title = "Save an Offline Language Pack",
            subtitle = "Keep instant phrase backup ready when mobile signal drops.",
            actionLabel = "Open Packs"
        ),
        QuickStartStepItem(
            id = QuickStartStepId.EXPLORE_KITS_OR_STAR,
            stepNumber = 3,
            title = "Pick a Starter Kit or Vocab Drill",
            subtitle = "Choose Traveler Essentials or launch Oxford flashcards in one tap.",
            actionLabel = "Open Kits"
        )
    )

    // =========================================================================
    // INTERNAL 5-STAGE PRODUCT LIFE CYCLE (PLC) PORTFOLIO FRAMEWORK
    // CURRENT APP POSITION: INTRODUCTION -> GROWTH TRANSITION
    // =========================================================================
    val overallPositionSummary: String =
        "Introduction-to-Growth Transition: Core cultural translation & slang phrasebooks are scaling adoption, while new Coaching passes, Regional Dialect packs, and Document Studio launch into early growth."

    val plcStageSpecs: List<PlcStageSpec> = listOf(
        PlcStageSpec(
            stage = PlcStage.DEVELOPMENT,
            bhashaAiStatus = "Prototype & Validation Stage for Phase-2 brand extensions (Pronunciation & Cadence Lab inside Early Labs, Trade & Export Suite, Heritage Kids).",
            strategicLever = "Wishlist voting & Beta Labs prototype feedback reduce R&D waste before heavy investment.",
            successKpi = ">= 75% 'Yes, Useful' prototype rating before full launch."
        ),
        PlcStageSpec(
            stage = PlcStage.INTRODUCTION,
            bhashaAiStatus = "Newly launched offerings building early awareness: Regional Dialect Offline Packs, Document Studio, Student 7-Day Pass, Career Sprint, Starter Kits & Quick-Start checklist.",
            strategicLever = "Eliminate friction via 2-minute Sample Lesson Previews, Invite Share cards, and First-Run Quick-Start guidance.",
            successKpi = "Quick-Start 3/3 completion rate and first-week multi-tool activation."
        ),
        PlcStageSpec(
            stage = PlcStage.GROWTH,
            bhashaAiStatus = "Primary inflection engine: Any⇄Any Cultural AI Translator, Uncensored Bangla Slang Phrasebook, Dual-Mic Converse, and Learner/Coach plans.",
            strategicLever = "Compounding ASO reviews, Shareable bilingual nuance cards, dialect accuracy feedback recovery, and Career Sprint differentiation.",
            successKpi = "Rising weekly active translators, paid plan conversion, and organic share volume."
        ),
        PlcStageSpec(
            stage = PlcStage.MATURITY,
            bhashaAiStatus = "Stabilized retention anchors: Oxford 3000/5000 SM-2 Flashcards, Core Offline Language Packs, and Urgent SOS medical/transit phrases.",
            strategicLever = "Defend user habit and maximize lifetime retention via Daily Streak & Retention Milestones and Display Comfort polish.",
            successKpi = "7-day & 30-day streak retention, zero churn among active learners."
        ),
        PlcStageSpec(
            stage = PlcStage.DECLINE,
            bhashaAiStatus = "Proactive portfolio hygiene: Maintain legacy Classic Bangla layout quietly, Harvest redundant shortcuts into Kits, and Drop unaligned multibrand clones.",
            strategicLever = "Avoid engineering drag and UI bloat by consolidating fading entry points without breaking loyal users.",
            successKpi = "Lean header density, zero dead-end UI buttons, focused R&D allocation."
        )
    )

    val featureLifecycleMap: List<PlcFeatureMapping> = listOf(
        PlcFeatureMapping(
            id = "plc_labs_pronunciation",
            featureName = "Pronunciation & Cadence Lab + Trade Suite",
            currentStage = PlcStage.DEVELOPMENT,
            rationale = "Zero revenue yet (R&D investment); currently tested cleanly via Wishlist voting & Early Access Labs."
        ),
        PlcFeatureMapping(
            id = "plc_intro_expansions",
            featureName = "Starter Kits, Regional Packs, Doc Studio & 7-Day Pass",
            currentStage = PlcStage.INTRODUCTION,
            rationale = "Newly launched; supported by First-Run Quick-Start checklist and Starter Kit discovery."
        ),
        PlcFeatureMapping(
            id = "plc_growth_core",
            featureName = "Cultural AI Translator, Slang Phrasebook, Converse & Coaching",
            currentStage = PlcStage.GROWTH,
            rationale = "Rapid user adoption; propelled by Invite & Share preview cards and instant feedback recovery."
        ),
        PlcFeatureMapping(
            id = "plc_maturity_anchors",
            featureName = "Oxford SM-2 Flashcards, Core Offline Packs & Urgent SOS",
            currentStage = PlcStage.MATURITY,
            rationale = "Stabilized high-trust utilities; strengthened by Daily Streak & Retention Milestone reinforcement."
        ),
        PlcFeatureMapping(
            id = "plc_decline_classic",
            featureName = "Legacy Classic Bangla Static Toggle",
            currentStage = PlcStage.DECLINE,
            declineDisposition = PlcDeclineAction.MAINTAIN,
            rationale = "Low-cost maintenance for early adopters while default growth centers on Universal Any⇄Any."
        ),
        PlcFeatureMapping(
            id = "plc_decline_shortcuts",
            featureName = "Scattered Single-Help & Tip Prompts",
            currentStage = PlcStage.DECLINE,
            declineDisposition = PlcDeclineAction.HARVEST,
            rationale = "Consolidated/harvested into Unified Help & Support Center and Starter Kits to cut maintenance overhead."
        ),
        PlcFeatureMapping(
            id = "plc_decline_clones",
            featureName = "Standalone Meme / Crypto Spin-Off Concepts",
            currentStage = PlcStage.DECLINE,
            declineDisposition = PlcDeclineAction.DROP,
            rationale = "Dropped to keep focus and profitability anchored on core Bhasha AI value."
        )
    )
}
