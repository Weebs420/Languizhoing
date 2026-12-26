package com.example.banglatranslator

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.banglatranslator.analytics.LearnerMetadataExporter
import com.example.banglatranslator.analytics.LearningFunnelStage
import com.example.banglatranslator.analytics.RecommendationFeedbackOption
import com.example.banglatranslator.analytics.RecommendationFeedbackRecord
import com.example.banglatranslator.data.intelligence.BhashaAnalyticsEvent
import com.example.banglatranslator.data.intelligence.LearningPlanGoal
import com.example.banglatranslator.data.intelligence.PendingLearningEvent
import com.example.banglatranslator.model.intelligence.TranslationToneCounts
import com.example.banglatranslator.model.intelligence.UnifiedLearnerProfile
import com.example.banglatranslator.onboarding.LearnerOnboardingPreferences
import com.example.banglatranslator.ui.components.intelligence.PrivacyCenterSheet
import com.example.banglatranslator.ui.components.intelligence.UnifiedIntelligenceSummaryCard
import com.example.banglatranslator.ui.theme.BanglaTranslatorTheme
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MetadataExportAndPrivacyTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun exporterBuildsPrivacySafeMetadataJsonWithZeroRawText() {
        val prefs = LearnerOnboardingPreferences(
            primaryLanguageCode = "bn",
            learningGoal = LearningPlanGoal.PROFESSIONAL,
            targetLanguageCode = "en-US",
            dailyMinutes = 15,
            completed = true
        )
        val pendingEvents = listOf(
            PendingLearningEvent(
                idempotencyKey = "k1",
                event = BhashaAnalyticsEvent.TRANSLATION_COMPLETED,
                targetLanguage = "en-US",
                assistanceLevel = "NONE",
                createdAtEpochMs = 1_700_000_000_000L
            ),
            PendingLearningEvent(
                idempotencyKey = "k2",
                event = BhashaAnalyticsEvent.INDEPENDENT_TURN_COMPLETED,
                targetLanguage = "en-US",
                assistanceLevel = "INDEPENDENT",
                createdAtEpochMs = 1_700_000_001_000L
            )
        )
        val feedback = listOf(
            RecommendationFeedbackRecord(
                recommendationKey = "roleplay_work",
                option = RecommendationFeedbackOption.USEFUL,
                recordedAtMs = 1_700_000_002_000L
            )
        )

        val jsonText = LearnerMetadataExporter.buildSafeExportJson(
            onboardingPrefs = prefs,
            completedFunnelStages = setOf(
                LearningFunnelStage.FIRST_TRANSLATION,
                LearningFunnelStage.FIRST_PRACTICE
            ),
            pendingEvents = pendingEvents,
            feedbackRecords = feedback,
            weeklyIndependentDemonstrations = 4,
            exportedAtMs = 1_700_000_005_000L
        )

        val root = JSONObject(jsonText)
        assertFalse(root.getBoolean("containsRawLearnerText"))
        assertEquals(1, root.getInt("schemaVersion"))
        assertEquals("bn", root.getString("primaryLanguageCode"))
        assertEquals("en-US", root.getString("targetLanguageCode"))
        assertEquals("PROFESSIONAL", root.getString("learningGoal"))
        assertEquals(15, root.getInt("dailyMinutes"))
        assertEquals(2, root.getJSONArray("completedFunnelStages").length())
        assertEquals(2, root.getInt("pendingEventCount"))
        assertEquals(1, root.getJSONObject("pendingEventTypes").getInt("translation_completed"))
        assertEquals(1, root.getJSONObject("pendingEventTypes").getInt("independent_turn_completed"))
        assertEquals(1, root.getInt("feedbackCount"))
        assertEquals(1, root.getJSONObject("feedbackBreakdown").getInt("USEFUL"))
        assertEquals(4, root.getInt("weeklyIndependentDemonstrations"))
        assertFalse(jsonText.contains("roleplay_work"))
        assertFalse(jsonText.contains("email"))
    }

    @Test
    fun privacyCenterShowsExportButtonInvokesCallbackAndHidesCloudDeleteWhenSignedOut() {
        var exportCalls = 0
        composeRule.setContent {
            BanglaTranslatorTheme {
                PrivacyCenterSheet(
                    cloudSyncSignedIn = false,
                    pendingEventCount = 2,
                    feedbackRecordCount = 1,
                    onClearLocalMetadata = { 0 },
                    onResetOnboardingPreferences = {},
                    onDeleteCloudData = { Result.success(1) },
                    onExportMetadata = {
                        exportCalls += 1
                        """{"containsRawLearnerText":false}"""
                    },
                    onDismiss = {}
                )
            }
        }

        assertEquals(0, composeRule.onAllNodesWithTag("privacy_delete_cloud_btn").fetchSemanticsNodes().size)
        composeRule.onNodeWithTag("privacy_export_metadata_btn").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        assertEquals(1, exportCalls)
        composeRule.onNodeWithTag("privacy_center_status_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Exported privacy-safe metadata summary.").assertIsDisplayed()
    }

    @Test
    fun unifiedIntelligenceCardSeparatesWeeklyIndependentFromLifetimeAndGuidedCounts() {
        val profile = UnifiedLearnerProfile(
            primaryFocusArea = "Workplace communication",
            totalIndependentDemonstrations = 19,
            totalGuidedTurns = 42,
            weeklyCompletedLoops = 3,
            weeklyGoalLoops = 5,
            dueReviewCount = 4,
            scenariosDemonstrated = 2
        )

        composeRule.setContent {
            BanglaTranslatorTheme {
                UnifiedIntelligenceSummaryCard(
                    profile = profile,
                    toneCounts = TranslationToneCounts(formal = 2, neutral = 1, casual = 0),
                    weeklyIndependentEvents = 3
                )
            }
        }

        composeRule.onNode(
            hasText("3") and hasAnyAncestor(hasTestTag("unified_weekly_independent_tile")),
            useUnmergedTree = true
        ).assertIsDisplayed()
        composeRule.onNodeWithText("Weekly independent").assertIsDisplayed()
        composeRule.onNodeWithText(
            "North Star: Weekly independent communication demonstrations (19 total lifetime; guided turns are counted separately)."
        ).assertIsDisplayed()
    }
}
