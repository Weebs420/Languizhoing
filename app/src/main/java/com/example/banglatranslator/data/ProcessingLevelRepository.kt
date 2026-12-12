package com.example.banglatranslator.data

import android.content.Context
import android.content.SharedPreferences
import com.example.banglatranslator.model.FlashcardProgress
import com.example.banglatranslator.model.LearningRecapSnapshot
import com.example.banglatranslator.model.ProcessingLevel
import com.example.banglatranslator.model.ProcessingLevelSpec
import com.example.banglatranslator.model.RetentionMilestoneSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Internal Don Norman Three Levels of Processing Engine (Visceral, Behavioral, Reflective)
 * balanced across Bhasha AI and driving the zero-jargon Learning Recap evaluation.
 */
object ProcessingLevelRepository {

    private const val PREFS_NAME = "bhasha_reflective_prefs"
    private const val KEY_GOAL_MATCH_CONFIRMED_COUNT = "goal_match_confirmations_count"

    private var prefs: SharedPreferences? = null

    private val _goalMatchConfirmations = MutableStateFlow(0)
    val goalMatchConfirmations: StateFlow<Int> = _goalMatchConfirmations.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        _goalMatchConfirmations.value = sp.getInt(KEY_GOAL_MATCH_CONFIRMED_COUNT, 0)
    }

    fun recordGoalMatchConfirmation() {
        val next = _goalMatchConfirmations.value + 1
        _goalMatchConfirmations.value = next
        prefs?.edit()?.putInt(KEY_GOAL_MATCH_CONFIRMED_COUNT, next)?.apply()
    }

    val levelSpecs: List<ProcessingLevelSpec> = listOf(
        ProcessingLevelSpec(
            level = ProcessingLevel.VISCERAL,
            bhashaAiExecution = "Native system-respected Android View haptics across Translate taps, Language Swap, Clipboard Copy, Goal-Match checks, and Flashcard ratings—plus calm Teal M3 colors, animated shimmer skeletons, and gentle elevation.",
            balancedScope = "Translator, Vocabulary & Flashcards, Subscription Plans",
            primaryKpi = "Zero dead-tap ambiguity; sub-100ms tactile & visual sensory response."
        ),
        ProcessingLevelSpec(
            level = ProcessingLevel.BEHAVIORAL,
            bhashaAiExecution = "ExecutionPreviewPill clarifies route, social pronoun (আপনি/তুমি/তুই), and delivery mode before tapping; GoalMatchCheckStrip and FeedbackRecoveryStrip align returned output with expected action outcome.",
            balancedScope = "Core Cultural Translator, Offline Packs, Coach Booking Prep",
            primaryKpi = "Expectation-to-output accuracy and 1-tap tone recovery completion."
        ),
        ProcessingLevelSpec(
            level = ProcessingLevel.REFLECTIVE,
            bhashaAiExecution = "ReflectiveLearningRecapCard synthesizes real translations, confirmed intent matches, Oxford SRS reviews, and daily streaks so learners compare their goals/expectations against actual mastery progress.",
            balancedScope = "Vocabulary Word List, Coach Progress Tab & Retention Milestones",
            primaryKpi = "Multi-day streak continuity and repeat flashcard mastery growth."
        )
    )

    fun buildRecapSnapshot(
        retention: RetentionMilestoneSnapshot,
        srsProgress: Map<Int, FlashcardProgress>,
        totalFlashcardReviews: Int,
        goalMatchConfirmations: Int
    ): LearningRecapSnapshot {
        val reviewedWords = srsProgress.size
        val masteredWords = srsProgress.values.count { it.repetitions >= 2 || it.intervalDays >= 3 }
        val totalActions = retention.totalPracticeActions + totalFlashcardReviews
        val targetDailyBenchmark = 5
        val progressFraction = (totalActions.coerceAtMost(targetDailyBenchmark).toFloat() / targetDailyBenchmark.toFloat())
            .coerceIn(0f, 1f)

        val (headline, summary, nextStep) = when {
            totalActions == 0 -> Triple(
                "Ready for your first win today",
                "Try one cultural translation or review 3 Oxford flashcards to turn today's goal into real progress.",
                "Start 3-Card Review"
            )
            retention.practicedToday && masteredWords > 0 -> Triple(
                "Ahead of pace: $masteredWords word(s) locked in",
                "You logged ${retention.totalPracticeActions} translation practice(s), $reviewedWords reviewed word(s), and $goalMatchConfirmations verified intent match(es).",
                "Review Due Words"
            )
            retention.practicedToday -> Triple(
                "Goal in motion · Day ${retention.currentStreakDays.coerceAtLeast(1)} active",
                "You've completed $totalActions practice step(s) so far. A quick 3-card Oxford drill builds long-term recall.",
                "Practice 3 Flashcards"
            )
            else -> Triple(
                "Keep your ${retention.currentStreakDays}-day momentum alive",
                "So far: $reviewedWords word(s) reviewed and $goalMatchConfirmations tone check(s) confirmed. One quick session today locks in your habit.",
                "Resume Daily Drill"
            )
        }

        return LearningRecapSnapshot(
            totalPracticeActions = totalActions,
            reviewedWordsCount = reviewedWords,
            masteredWordsCount = masteredWords,
            goalMatchConfirmations = goalMatchConfirmations,
            currentStreakDays = retention.currentStreakDays,
            expectationVsOutcomeHeadline = headline,
            expectationVsOutcomeSummary = summary,
            recommendedNextStep = nextStep,
            goalProgressFraction = progressFraction
        )
    }
}
