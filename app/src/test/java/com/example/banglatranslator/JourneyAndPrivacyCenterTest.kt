package com.example.banglatranslator

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.banglatranslator.analytics.LearningOutcomeTracker
import com.example.banglatranslator.analytics.RecommendationFeedbackOption
import com.example.banglatranslator.data.intelligence.BhashaAnalyticsEvent
import com.example.banglatranslator.data.intelligence.JourneyLoopStep
import com.example.banglatranslator.data.intelligence.LearnerJourneyCoordinator
import com.example.banglatranslator.data.intelligence.LearningPlanGoal
import com.example.banglatranslator.data.intelligence.OfflineLearningEventQueue
import com.example.banglatranslator.onboarding.LearnerOnboardingPreferences
import com.example.banglatranslator.onboarding.LearnerOnboardingStore
import com.example.banglatranslator.ui.components.intelligence.BhashaErrorState
import com.example.banglatranslator.ui.components.intelligence.BhashaOfflineFallbackBanner
import com.example.banglatranslator.ui.components.intelligence.PrivacyAndTransparencyCard
import com.example.banglatranslator.ui.components.intelligence.PrivacyCenterSheet
import com.example.banglatranslator.ui.theme.BanglaTranslatorTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class JourneyAndPrivacyCenterTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        LearningOutcomeTracker.resetForTest()
        OfflineLearningEventQueue.resetForTest()
        LearnerOnboardingStore.resetForTest()
    }

    @After
    fun tearDown() {
        LearningOutcomeTracker.resetForTest()
        OfflineLearningEventQueue.resetForTest()
        LearnerOnboardingStore.resetForTest()
    }

    @Test
    fun journeyCoordinatorTracksFourStepLoopDeterministically() {
        val start = LearnerJourneyCoordinator.evaluateLoop(
            hasTranslation = false,
            hasExplanationOrGuide = false,
            hasPracticeAttempt = false,
            hasReviewOrIndependentEvidence = false
        )
        assertEquals(0, start.completedCount)
        assertEquals(JourneyLoopStep.TRANSLATE, start.nextStep)
        assertFalse(start.isFullLoopComplete)

        val partial = LearnerJourneyCoordinator.evaluateLoop(
            hasTranslation = true,
            hasExplanationOrGuide = true,
            hasPracticeAttempt = false,
            hasReviewOrIndependentEvidence = false
        )
        assertEquals(2, partial.completedCount)
        assertEquals(JourneyLoopStep.PRACTICE, partial.nextStep)
        assertFalse(partial.isFullLoopComplete)

        val full = LearnerJourneyCoordinator.evaluateLoop(
            hasTranslation = true,
            hasExplanationOrGuide = true,
            hasPracticeAttempt = true,
            hasReviewOrIndependentEvidence = true
        )
        assertEquals(4, full.completedCount)
        assertNull(full.nextStep)
        assertTrue(full.isFullLoopComplete)
    }

    @Test
    fun clearPendingAndClearPreferencesResetLocalState() {
        OfflineLearningEventQueue.enqueue(
            event = BhashaAnalyticsEvent.TRANSLATION_COMPLETED,
            targetLanguage = "en-US",
            assistanceLevel = "none"
        )
        assertEquals(1, OfflineLearningEventQueue.pendingCount())
        val clearedEvents = OfflineLearningEventQueue.clearPending()
        assertEquals(1, clearedEvents)
        assertEquals(0, OfflineLearningEventQueue.pendingCount())

        LearningOutcomeTracker.recordRecommendationFeedback(
            recommendationKey = "ROLEPLAY_test",
            option = RecommendationFeedbackOption.USEFUL
        )
        assertEquals(1, LearningOutcomeTracker.clearLocalMetadata())
        assertTrue(LearningOutcomeTracker.feedbackRecords.value.isEmpty())

        val context = ApplicationProvider.getApplicationContext<Context>()
        LearnerOnboardingStore.init(context)
        LearnerOnboardingStore.save(
            LearnerOnboardingPreferences(
                primaryLanguageCode = "en",
                learningGoal = LearningPlanGoal.PROFESSIONAL,
                dailyMinutes = 20
            )
        )
        assertTrue(LearnerOnboardingStore.preferences.value.completed)
        LearnerOnboardingStore.clearPreferences()
        assertFalse(LearnerOnboardingStore.preferences.value.completed)
        assertEquals(10, LearnerOnboardingStore.preferences.value.dailyMinutes)
    }

    @Test
    fun privacyCenterSheetShowsEvidenceTypesAndClearsLocalMetadataWithConfirmation() {
        var clearedCalled = false
        var resetCalled = false
        composeRule.setContent {
            BanglaTranslatorTheme {
                PrivacyCenterSheet(
                    cloudSyncSignedIn = false,
                    pendingEventCount = 2,
                    feedbackRecordCount = 1,
                    onClearLocalMetadata = {
                        clearedCalled = true
                        3
                    },
                    onResetOnboardingPreferences = {
                        resetCalled = true
                    },
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithTag("privacy_center_evidence_types").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("privacy_clear_local_btn").performScrollTo().performClick()
        composeRule.onNodeWithTag("privacy_clear_confirm_btn").performClick()
        assertTrue(clearedCalled)

        composeRule.onNodeWithTag("privacy_reset_onboarding_btn").performScrollTo().performClick()
        assertTrue(resetCalled)
        composeRule.onNodeWithTag("privacy_center_status_banner").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun privacyTransparencyCardTriggersPrivacyCenterWhenCallbackProvided() {
        var opened = false
        composeRule.setContent {
            BanglaTranslatorTheme {
                PrivacyAndTransparencyCard(
                    cloudSyncSignedIn = false,
                    onOpenPrivacyCenter = { opened = true }
                )
            }
        }
        composeRule.onNodeWithTag("open_privacy_center_btn").assertIsDisplayed().performClick()
        assertTrue(opened)
    }

    @Test
    fun errorStateRetriesAndOfflineBannerDisplaysHonestMessage() {
        var retried = false
        composeRule.setContent {
            BanglaTranslatorTheme {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BhashaErrorState(
                        message = "Network unavailable right now.",
                        onRetry = { retried = true }
                    )
                    BhashaOfflineFallbackBanner()
                }
            }
        }
        composeRule.onNodeWithTag("bhasha_error_retry_btn").performClick()
        assertTrue(retried)
        composeRule.onNodeWithTag("bhasha_offline_fallback_banner").assertIsDisplayed()
        composeRule.onNodeWithText("Offline mode", substring = true).assertIsDisplayed()
    }
}
