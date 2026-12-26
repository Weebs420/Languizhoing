package com.example.banglatranslator

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.banglatranslator.analytics.AnalyticsCategory
import com.example.banglatranslator.analytics.LearningFunnelStage
import com.example.banglatranslator.analytics.LearningOutcomeTracker
import com.example.banglatranslator.analytics.RecommendationFeedbackOption
import com.example.banglatranslator.data.intelligence.LearningPlanGoal
import com.example.banglatranslator.model.intelligence.RecommendedAction
import com.example.banglatranslator.model.intelligence.RecommendedTarget
import com.example.banglatranslator.onboarding.LearnerOnboardingPreferences
import com.example.banglatranslator.onboarding.LearnerOnboardingStore
import com.example.banglatranslator.ui.components.intelligence.LearnerOnboardingSheet
import com.example.banglatranslator.ui.components.intelligence.RecommendedNextCard
import com.example.banglatranslator.ui.theme.BanglaTranslatorTheme
import org.junit.After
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
class OnboardingAndAnalyticsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        LearningOutcomeTracker.resetForTest()
        LearnerOnboardingStore.resetForTest()
    }

    @After
    fun tearDown() {
        LearningOutcomeTracker.resetForTest()
        LearnerOnboardingStore.resetForTest()
    }

    @Test
    fun analyticsTaxonomyAndFunnelStagesMatchSpec() {
        assertEquals(5, AnalyticsCategory.entries.size)
        assertEquals(9, LearningFunnelStage.entries.size)
        assertEquals(LearningFunnelStage.APP_INSTALL, LearningFunnelStage.entries.first())
        assertEquals(LearningFunnelStage.SUBSCRIPTION, LearningFunnelStage.entries.last())
    }

    @Test
    fun outcomeSnapshotIsZeroDivisionSafeAndIgnoresFeedback() {
        val emptySnapshot = LearningOutcomeTracker.computeOutcomeSnapshot(
            guidedAttempts = 0,
            independentAttempts = 0,
            independentSuccesses = 0
        )
        assertEquals(0f, emptySnapshot.independentSuccessRate, 0.0001f)
        assertEquals(0f, emptySnapshot.guidedToIndependentRatio, 0.0001f)

        LearningOutcomeTracker.recordRecommendationFeedback(
            recommendationKey = "ROLEPLAY_intro",
            option = RecommendationFeedbackOption.ALREADY_KNOW
        )
        val record = LearningOutcomeTracker.feedbackRecords.value.single()
        assertFalse(record.countsAsMasteryEvidence)

        val populated = LearningOutcomeTracker.computeOutcomeSnapshot(
            guidedAttempts = 4,
            independentAttempts = 2,
            independentSuccesses = 1,
            completedLoops = 2,
            vocabularySavedCount = 10,
            vocabularyReviewedCount = 3,
            activeDaysLast7 = 4
        )
        assertEquals(0.5f, populated.independentSuccessRate, 0.0001f)
        assertEquals(0.5f, populated.guidedToIndependentRatio, 0.0001f)
        assertEquals(RecommendationFeedbackOption.ALREADY_KNOW, LearningOutcomeTracker.latestFeedbackFor("ROLEPLAY_intro"))
    }

    @Test
    fun onboardingStorePersistsSaveAndSkip() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        LearnerOnboardingStore.init(context)

        val custom = LearnerOnboardingPreferences(
            primaryLanguageCode = "en",
            learningGoal = LearningPlanGoal.INTERVIEW,
            targetLanguageCode = "en-GB",
            dailyMinutes = 15
        )
        LearnerOnboardingStore.save(custom)
        assertTrue(LearnerOnboardingStore.preferences.value.completed)
        assertFalse(LearnerOnboardingStore.preferences.value.skipped)
        assertEquals(LearningPlanGoal.INTERVIEW, LearnerOnboardingStore.preferences.value.learningGoal)
        assertEquals(15, LearnerOnboardingStore.preferences.value.dailyMinutes)

        // Reset in-memory flow without clearing prefs? Simulate fresh init via store API
        LearnerOnboardingStore.skip()
        assertTrue(LearnerOnboardingStore.preferences.value.skipped)
    }

    @Test
    fun onboardingSheetCompletesFourStepsAndSaves() {
        var savedPrefs: LearnerOnboardingPreferences? = null
        composeRule.setContent {
            BanglaTranslatorTheme {
                LearnerOnboardingSheet(
                    initialPreferences = LearnerOnboardingPreferences(),
                    onSave = { savedPrefs = it },
                    onSkip = {}
                )
            }
        }

        composeRule.onNodeWithTag("onboarding_step_label").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_primary_en").performClick()
        composeRule.onNodeWithTag("onboarding_next_btn").performClick()

        composeRule.onNodeWithTag("onboarding_goal_university").performClick()
        composeRule.onNodeWithTag("onboarding_next_btn").performClick()

        composeRule.onNodeWithTag("onboarding_target_en_gb").performClick()
        composeRule.onNodeWithTag("onboarding_next_btn").performClick()

        composeRule.onNodeWithTag("onboarding_minutes_20").performClick()
        composeRule.onNodeWithTag("onboarding_finish_btn").performClick()

        assertEquals("en", savedPrefs?.primaryLanguageCode)
        assertEquals(LearningPlanGoal.UNIVERSITY, savedPrefs?.learningGoal)
        assertEquals("en-GB", savedPrefs?.targetLanguageCode)
        assertEquals(20, savedPrefs?.dailyMinutes)
        assertTrue(savedPrefs?.completed == true)
    }

    @Test
    fun onboardingSheetAllowsSkippingImmediately() {
        var skipped = false
        composeRule.setContent {
            BanglaTranslatorTheme {
                LearnerOnboardingSheet(
                    initialPreferences = LearnerOnboardingPreferences(),
                    onSave = {},
                    onSkip = { skipped = true }
                )
            }
        }

        composeRule.onNodeWithTag("onboarding_skip_btn").performClick()
        assertTrue(skipped)
    }

    @Test
    fun recommendedNextCardShowsFeedbackRowAndSavesPreference() {
        var chosen: RecommendationFeedbackOption? = null
        val sampleAction = RecommendedAction(
            id = "rec_1",
            title = "Practice polite requests",
            rationale = "Based on recent formal translations.",
            target = RecommendedTarget.ROLEPLAY,
            scenarioId = null,
            estimatedMinutes = 5
        )
        composeRule.setContent {
            BanglaTranslatorTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    RecommendedNextCard(
                        action = sampleAction,
                        onLaunch = {},
                        selectedFeedback = chosen,
                        onFeedbackSelected = { chosen = it }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("recommended_feedback_section").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("recommended_feedback_useful").assertExists().performClick()
        assertEquals(RecommendationFeedbackOption.USEFUL, chosen)
    }
}
