package com.example.banglatranslator

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import com.example.banglatranslator.model.intelligence.UnifiedLearnerProfile
import com.example.banglatranslator.ui.components.intelligence.PrivacyAndTransparencyCard
import com.example.banglatranslator.ui.components.intelligence.SkillEvidenceTimelineCard
import com.example.banglatranslator.ui.theme.BanglaTranslatorTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PrivacyAndEvidenceCardsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun timelineAndPrivacyCardsRenderEvidenceWithoutFluencyClaims() {
        val profile = UnifiedLearnerProfile(
            primaryFocusArea = "Workplace & interview clarity",
            totalIndependentDemonstrations = 4,
            totalGuidedTurns = 2,
            weeklyCompletedLoops = 3,
            weeklyGoalLoops = 5,
            dueReviewCount = 6,
            scenariosDemonstrated = 2
        )

        composeRule.setContent {
            BanglaTranslatorTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    SkillEvidenceTimelineCard(profile = profile)
                    PrivacyAndTransparencyCard(cloudSyncSignedIn = false)
                }
            }
        }

        composeRule.onNodeWithTag("skill_evidence_timeline_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("• Independent responses · 4 completed without hints").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("100% fluent", substring = true).assertDoesNotExist()

        composeRule.onNodeWithTag("privacy_transparency_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Local-only").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Consent required · summary only").performScrollTo().assertIsDisplayed()
    }
}
