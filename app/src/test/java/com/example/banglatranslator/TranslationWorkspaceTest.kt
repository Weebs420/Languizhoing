package com.example.banglatranslator

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.example.banglatranslator.data.intelligence.ChallengeEvaluation
import com.example.banglatranslator.data.intelligence.TranslationWorkspaceEnricher
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.model.tutor.LearningEvidence
import com.example.banglatranslator.ui.components.intelligence.TranslationWorkspaceCard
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
class TranslationWorkspaceTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun gratefulSentenceGeneratesFullStructuredWorkspace() {
        val insight = TranslationWorkspaceEnricher.enrich(
            sourceText = "আমি আপনার সাহায্যের জন্য কৃতজ্ঞ।",
            naturalTranslation = "I'm grateful for your help.",
            tone = Tone.NEUTRAL
        )
        assertEquals("grateful", insight.keyWord.word)
        assertEquals(3, insight.alternatives.size)
        assertEquals(3, insight.contextualExpressions.size)
        assertEquals(2, insight.miniDialogue.size)

        val copiedEval = TranslationWorkspaceEnricher.evaluateChallenge(
            insight = insight,
            learnerSentence = "I'm grateful for your help.",
            hintUsed = false
        )
        assertFalse(copiedEval.passed)

        val independentEval = TranslationWorkspaceEnricher.evaluateChallenge(
            insight = insight,
            learnerSentence = "I'm grateful for your feedback on my project.",
            hintUsed = false
        )
        assertTrue(independentEval.passed)
        assertEquals(LearningEvidence.INDEPENDENT, independentEval.evidence)

        val guidedEval = TranslationWorkspaceEnricher.evaluateChallenge(
            insight = insight,
            learnerSentence = "I'm grateful for your time this morning.",
            hintUsed = true
        )
        assertTrue(guidedEval.passed)
        assertEquals(LearningEvidence.HINTED, guidedEval.evidence)
    }

    @Test
    fun workspaceCardSwitchesTabsSavesExpressionsAndChecksChallenge() {
        val insight = TranslationWorkspaceEnricher.enrich(
            sourceText = "আমি আপনার সাহায্যের জন্য কৃতজ্ঞ।",
            naturalTranslation = "I'm grateful for your help.",
            tone = Tone.NEUTRAL
        )
        val savedPhrases = mutableListOf<String>()
        var lastEval: ChallengeEvaluation? = null

        composeRule.setContent {
            BanglaTranslatorTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    TranslationWorkspaceCard(
                        insight = insight,
                        isExpressionSaved = { it in savedPhrases },
                        onSaveExpression = { phrase, _, _ -> savedPhrases.add(phrase) },
                        onSpeakLine = {},
                        onChallengeEvaluated = { lastEval = it }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("translation_workspace_card").assertIsDisplayed()
        composeRule.onNodeWithText("I am sincerely grateful for your assistance.").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("workspace_tab_word").performScrollTo().performClick()
        composeRule.onNodeWithText("3 Contextual Expressions").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("workspace_save_expr_0").performScrollTo().performClick()
        assertEquals(1, savedPhrases.size)

        composeRule.onNodeWithTag("workspace_tab_talk").performScrollTo().performClick()
        composeRule.onNodeWithTag("workspace_listen_dialogue_0").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("workspace_tab_try").performScrollTo().performClick()
        composeRule.onNodeWithTag("workspace_challenge_input")
            .performScrollTo()
            .performTextInput("I am grateful for your guidance today.")
        composeRule.onNodeWithTag("workspace_challenge_submit_btn").performScrollTo().performClick()

        composeRule.onNodeWithTag("workspace_challenge_feedback").performScrollTo().assertIsDisplayed()
        assertEquals(LearningEvidence.INDEPENDENT, lastEval?.evidence)
        assertTrue(lastEval?.passed == true)
    }
}
