package com.example.banglatranslator

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.banglatranslator.data.ProductLifecycleRepository
import com.example.banglatranslator.model.DailyStreakDayItem
import com.example.banglatranslator.model.RetentionMilestoneSnapshot
import com.example.banglatranslator.ui.components.DashboardStreakCounterCard
import com.example.banglatranslator.ui.theme.BanglaTranslatorTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DailyStreakTrackerTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        ProductLifecycleRepository.init(context)
        ProductLifecycleRepository.resetRetentionForTest()
    }

    @Test
    fun streakRepository_tracksTodayCountConsecutiveDaysAndMissedDayReset() {
        val baseDay = 20_500L

        ProductLifecycleRepository.recordPracticeOnDay(baseDay)
        var snap = ProductLifecycleRepository.retentionSnapshot.value
        assertEquals(1, snap.currentStreakDays)
        assertEquals(1, snap.longestStreakDays)
        assertEquals(1, snap.totalActiveDays)
        assertEquals(1, snap.todayPracticeCount)
        assertTrue(snap.practicedToday)
        assertEquals(7, snap.recentWeekDays.size)
        assertTrue(snap.recentWeekDays.last().completed)
        assertTrue(snap.recentWeekDays.last().isToday)

        // Second practice on same day increments today counter without inflating streak days
        ProductLifecycleRepository.recordPracticeOnDay(baseDay)
        snap = ProductLifecycleRepository.retentionSnapshot.value
        assertEquals(1, snap.currentStreakDays)
        assertEquals(1, snap.totalActiveDays)
        assertEquals(2, snap.todayPracticeCount)
        assertEquals(2, snap.totalPracticeActions)

        // Consecutive day extends streak and resets today counter
        ProductLifecycleRepository.recordPracticeOnDay(baseDay + 1)
        snap = ProductLifecycleRepository.retentionSnapshot.value
        assertEquals(2, snap.currentStreakDays)
        assertEquals(2, snap.longestStreakDays)
        assertEquals(2, snap.totalActiveDays)
        assertEquals(1, snap.todayPracticeCount)
        assertTrue(snap.recentWeekDays[5].completed)
        assertTrue(snap.recentWeekDays[6].completed)

        // Gap of 2 missed days resets current streak to 0 while preserving longest streak
        ProductLifecycleRepository.refreshRetentionSnapshot(baseDay + 4)
        snap = ProductLifecycleRepository.retentionSnapshot.value
        assertEquals(0, snap.currentStreakDays)
        assertEquals(2, snap.longestStreakDays)
        assertFalse(snap.practicedToday)
        assertEquals(0, snap.todayPracticeCount)

        // Next practice restarts streak at 1 and keeps longest at 2
        ProductLifecycleRepository.recordPracticeOnDay(baseDay + 4)
        snap = ProductLifecycleRepository.retentionSnapshot.value
        assertEquals(1, snap.currentStreakDays)
        assertEquals(2, snap.longestStreakDays)
        assertEquals(1, snap.todayPracticeCount)
    }

    @Test
    fun dashboardStreakCounterCard_displaysCountersAndExpandsToPracticeAction() {
        var practiceClicks = 0
        val snapshot = RetentionMilestoneSnapshot(
            currentStreakDays = 4,
            longestStreakDays = 7,
            totalActiveDays = 9,
            totalPracticeActions = 21,
            todayPracticeCount = 3,
            practicedToday = true,
            currentBadgeTitle = "3-Day Habit Spark",
            nextMilestoneTitle = "7-Day Steady Learner",
            progressToNextMilestone = 4f / 7f,
            milestoneSummaryHint = "Practiced today! 3 more day(s) to unlock 7-Day Steady Learner.",
            recentWeekDays = listOf(
                DailyStreakDayItem("M", isToday = false, completed = false),
                DailyStreakDayItem("T", isToday = false, completed = false),
                DailyStreakDayItem("W", isToday = false, completed = false),
                DailyStreakDayItem("T", isToday = false, completed = true),
                DailyStreakDayItem("F", isToday = false, completed = true),
                DailyStreakDayItem("S", isToday = false, completed = true),
                DailyStreakDayItem("S", isToday = true, completed = true)
            )
        )

        composeRule.setContent {
            BanglaTranslatorTheme {
                DashboardStreakCounterCard(
                    snapshot = snapshot,
                    onPracticeClick = { practiceClicks += 1 }
                )
            }
        }

        composeRule.onNodeWithTag("dashboard_streak_counter_card").assertIsDisplayed()
        composeRule.onNodeWithText("4").assertIsDisplayed()
        composeRule.onNodeWithText("3 today").assertIsDisplayed()
        composeRule.onNodeWithTag("weekly_streak_strip").assertIsDisplayed()

        // Expand card to reveal milestone progress & Practice Flashcards CTA
        composeRule.onNodeWithTag("dashboard_streak_toggle_row").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Next: 7-Day Steady Learner").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_streak_practice_btn").performClick()
        assertEquals(1, practiceClicks)
    }
}
