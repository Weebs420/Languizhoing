package com.example.banglatranslator

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.banglatranslator.data.intelligence.TranslationWorkspaceEnricher
import com.example.banglatranslator.data.intelligence.TutorFallbackSituation
import com.example.banglatranslator.data.intelligence.TutorIntent
import com.example.banglatranslator.data.intelligence.TutorIntentRouter
import com.example.banglatranslator.data.intelligence.TutorRecoveryAction
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.ui.components.intelligence.TranslationWorkspaceCard
import com.example.banglatranslator.ui.components.intelligence.TutorRecoveryStrip
import com.example.banglatranslator.ui.components.intelligence.TutorSmartWelcomeCard
import com.example.banglatranslator.ui.theme.BanglaTranslatorTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TutorIntentAndTranslationFeedbackTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun intentRouterClassifiesAndFallbacksStayHonest() {
        assertEquals(TutorIntent.TRANSLATION, TutorIntentRouter.classify("Translate this sentence into English"))
        assertEquals(TutorIntent.GRAMMAR, TutorIntentRouter.classify("Explain present perfect tense"))
        assertEquals(TutorIntent.VOCABULARY, TutorIntentRouter.classify("What does this word mean?"))
        assertEquals(TutorIntent.SPEAKING, TutorIntentRouter.classify("I want interview practice"))
        assertEquals(TutorIntent.LISTENING, TutorIntentRouter.classify("Help me understand spoken audio"))
        assertEquals(TutorIntent.QUESTIONS, TutorIntentRouter.classify("How to ask politely?"))
        assertEquals(TutorIntent.LEARNING_PLAN, TutorIntentRouter.classify("What should I study today?"))
        assertEquals(TutorIntent.HUMAN_ASSISTANCE, TutorIntentRouter.classify("I need a human coach"))
        assertEquals(TutorIntent.UNCLEAR, TutorIntentRouter.classify("hi"))

        TutorFallbackSituation.entries.forEach { situation ->
            val guidance = TutorIntentRouter.fallbackFor(situation)
            assertTrue(guidance.isLocalFallback)
            assertFalse(guidance.message.equals("Something went wrong.", ignoreCase = true))
        }
    }

    @Test
    fun audienceCheckIsSelectiveAndFeedbackRevealsReasons() {
        assertTrue(TranslationWorkspaceEnricher.detectNeedsAudienceCheck("আমার সাহায্য দরকার।", "I need your help."))
        assertFalse(TranslationWorkspaceEnricher.detectNeedsAudienceCheck("ট্রেন সকাল ৯টায় ছাড়ে।", "The train leaves at nine AM."))

        val insight = TranslationWorkspaceEnricher.enrich(
            sourceText = "আমার সাহায্য দরকার।",
            naturalTranslation = "I need your help.",
            tone = Tone.NEUTRAL
        )
        assertTrue(insight.needsAudienceCheck)

        composeRule.setContent {
            BanglaTranslatorTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    TranslationWorkspaceCard(
                        insight = insight,
                        isExpressionSaved = { false },
                        onSaveExpression = { _, _, _ -> },
                        onSpeakLine = {},
                        onChallengeEvaluated = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("workspace_audience_check").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("workspace_audience_manager").performScrollTo().performClick()
        composeRule.onNodeWithTag("workspace_feedback_needs_work_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("workspace_feedback_reason_incorrect_meaning").assertExists()
        composeRule.onNodeWithTag("workspace_feedback_reason_wrong_tone").assertExists()
        composeRule.onNodeWithTag("workspace_feedback_section").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun smartWelcomeAndRecoveryStripTriggerActions() {
        var selectedPrompt = ""
        var errorsOpened = false
        var recoveryAction: TutorRecoveryAction? = null

        composeRule.setContent {
            BanglaTranslatorTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    TutorSmartWelcomeCard(
                        onSelectPrompt = { selectedPrompt = it },
                        onOpenErrors = { errorsOpened = true }
                    )
                    TutorRecoveryStrip(onAction = { recoveryAction = it })
                }
            }
        }

        composeRule.onNodeWithTag("welcome_practice_btn").performScrollTo().performClick()
        assertTrue(selectedPrompt.contains("conversation practice"))

        composeRule.onNodeWithTag("welcome_errors_btn").performScrollTo().performClick()
        assertTrue(errorsOpened)

        composeRule.onNodeWithTag("tutor_recovery_simpler").performScrollTo().performClick()
        assertEquals(TutorRecoveryAction.EXPLAIN_SIMPLER, recoveryAction)
    }
}
