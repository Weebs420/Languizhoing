package com.example.banglatranslator

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.banglatranslator.data.communication.CommunicationRepository
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.model.intelligence.RecommendedTarget
import com.example.banglatranslator.ui.PracticePrefill
import com.example.banglatranslator.ui.components.communication.RoleplaySetupSheet
import com.example.banglatranslator.ui.screens.ConversationSimulatorScreen
import com.example.banglatranslator.ui.screens.PracticeHubScreen
import com.example.banglatranslator.ui.theme.BanglaTranslatorTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TranslationToPracticeHandoffTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun roleplaySetupSheetShowsTargetPhraseOnlyWhenProvided() {
        composeRule.setContent {
            BanglaTranslatorTheme {
                RoleplaySetupSheet(
                    scenarioTitle = "Team Update",
                    targetPhrase = "I won't be able to attend the meeting tomorrow.",
                    onStart = {},
                    onDismiss = {}
                )
            }
        }
        composeRule.onNodeWithTag("roleplay_setup_target_phrase").assertIsDisplayed()
        composeRule.onNodeWithText("\"I won't be able to attend the meeting tomorrow.\"").assertIsDisplayed()
    }

    @Test
    fun roleplaySetupSheetHidesTargetPhraseWhenNull() {
        composeRule.setContent {
            BanglaTranslatorTheme {
                RoleplaySetupSheet(
                    scenarioTitle = "Team Update",
                    targetPhrase = null,
                    onStart = {},
                    onDismiss = {}
                )
            }
        }
        assertEquals(0, composeRule.onAllNodesWithTag("roleplay_setup_target_phrase").fetchSemanticsNodes().size)
    }

    @Test
    fun conversationSimulatorShowsCarriedPhraseBannerDuringActiveTurn() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        CommunicationRepository.init(context)
        val scenario = CommunicationRepository.scenarios.firstOrNull()
        assertNotNull(scenario)

        composeRule.setContent {
            BanglaTranslatorTheme {
                ConversationSimulatorScreen(
                    scenario = scenario!!,
                    targetPhrase = "Could you clarify the deadline?",
                    onBack = {},
                    onPracticeAnother = {}
                )
            }
        }
        composeRule.onNodeWithTag("simulator_target_phrase_banner").assertIsDisplayed()
        composeRule.onNodeWithText("\"Could you clarify the deadline?\"").assertIsDisplayed()
    }

    @Test
    fun practiceHubDisplaysCarriedPhraseAndDismissesCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        CommunicationRepository.init(context)

        composeRule.setContent {
            BanglaTranslatorTheme {
                PracticeHubScreen(
                    practicePrefill = PracticePrefill(
                        target = RecommendedTarget.LISTEN,
                        sourceTone = Tone.FORMAL,
                        phraseToPractice = "I will be unable to attend tomorrow's meeting.",
                        sourcePhrase = "আমি আগামীকাল মিটিংয়ে যোগ দিতে পারব না।"
                    )
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("practice_carried_phrase_banner").assertIsDisplayed()
        composeRule.onNodeWithText("\"I will be unable to attend tomorrow's meeting.\"").assertIsDisplayed()
        composeRule.onNodeWithText("আমি আগামীকাল মিটিংয়ে যোগ দিতে পারব না।").assertIsDisplayed()

        composeRule.onNodeWithTag("practice_dismiss_phrase_btn").performClick()
        composeRule.waitForIdle()
        assertEquals(0, composeRule.onAllNodesWithTag("practice_carried_phrase_banner").fetchSemanticsNodes().size)
    }

    @Test
    fun practiceHubOpensRoleplaySetupSheetWithCarriedPhrase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        CommunicationRepository.init(context)

        composeRule.setContent {
            BanglaTranslatorTheme {
                PracticeHubScreen(
                    practicePrefill = PracticePrefill(
                        target = RecommendedTarget.ROLEPLAY,
                        phraseToPractice = "clarify"
                    )
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("roleplay_setup_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("roleplay_setup_target_phrase").assertIsDisplayed()
        composeRule.onNode(
            hasText("\"clarify\"") and hasAnyAncestor(hasTestTag("roleplay_setup_target_phrase"))
        ).assertIsDisplayed()
    }
}
