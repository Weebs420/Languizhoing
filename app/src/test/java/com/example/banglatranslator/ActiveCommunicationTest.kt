package com.example.banglatranslator

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.banglatranslator.data.ProductLifecycleRepository
import com.example.banglatranslator.data.VocabularyRepository
import com.example.banglatranslator.data.communication.CommunicationRepository
import com.example.banglatranslator.model.communication.CommunicationDimension
import com.example.banglatranslator.model.tutor.LearningEvidence
import com.example.banglatranslator.model.tutor.ObjectiveProgressState
import com.example.banglatranslator.ui.components.communication.CommunicationFeedbackCard
import com.example.banglatranslator.ui.screens.ConversationSimulatorScreen
import com.example.banglatranslator.ui.theme.BanglaTranslatorTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ActiveCommunicationTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        ProductLifecycleRepository.init(context)
        ProductLifecycleRepository.resetRetentionForTest()
        VocabularyRepository.init(context)
        VocabularyRepository.clearSavedWordsForTest()
        CommunicationRepository.init(context)
        CommunicationRepository.resetForTest()
    }

    @Test
    fun repository_evaluatesEightDimensionsAndProtectsGuidedVsIndependentMastery() {
        val scenario = CommunicationRepository.scenarioById("work_manager_delay")!!
        val turn = scenario.turns.first()

        val strongFeedback = CommunicationRepository.evaluateReplyLocally(
            scenario = scenario,
            turn = turn,
            learnerReply = "I understand your concern. I am finishing the remaining work and expect to share an update by Friday.",
            hintUsed = false
        )
        assertEquals(8, strongFeedback.evaluations.size)
        assertEquals(
            CommunicationDimension.entries.toSet(),
            strongFeedback.evaluations.map { it.dimension }.toSet()
        )
        assertEquals(LearningEvidence.INDEPENDENT, strongFeedback.evidence)

        val guidedFeedback = CommunicationRepository.evaluateReplyLocally(
            scenario = scenario,
            turn = turn,
            learnerReply = "Sorry, I will finish quickly.",
            hintUsed = true
        )
        assertEquals(8, guidedFeedback.evaluations.size)
        assertEquals(LearningEvidence.HINTED, guidedFeedback.evidence)

        // Guided-only turns must NEVER promote state to PROVISIONALLY_DEMONSTRATED
        CommunicationRepository.recordSessionComplete(
            scenarioId = scenario.id,
            independentTurnCount = 0,
            guidedTurnCount = 5
        )
        val afterGuidedOnly = CommunicationRepository.progressFor(scenario.id)
        assertEquals(ObjectiveProgressState.PRACTISING, afterGuidedOnly.state)
        assertEquals(5, afterGuidedOnly.guidedTurns)
        assertEquals(0, afterGuidedOnly.independentTurns)

        // Two or more independent turns promote cleanly to PROVISIONALLY_DEMONSTRATED
        CommunicationRepository.recordSessionComplete(
            scenarioId = scenario.id,
            independentTurnCount = 2,
            guidedTurnCount = 0
        )
        val afterIndependent = CommunicationRepository.progressFor(scenario.id)
        assertEquals(ObjectiveProgressState.PROVISIONALLY_DEMONSTRATED, afterIndependent.state)
        assertEquals(2, afterIndependent.independentTurns)
        assertEquals(2, CommunicationRepository.summary.value.totalCompletedSessions)
    }

    @Test
    fun communicationFeedbackCard_expandsToShowAllEightDimensions() {
        val scenario = CommunicationRepository.scenarioById("empathy_friend_exam")!!
        val feedback = CommunicationRepository.evaluateReplyLocally(
            scenario = scenario,
            turn = scenario.turns.first(),
            learnerReply = "That sounds really disappointing. Do you want to tell me what happened?",
            hintUsed = false
        )

        composeRule.setContent {
            BanglaTranslatorTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    CommunicationFeedbackCard(
                        feedback = feedback,
                        onPlaySuggestion = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("communication_feedback_card").assertIsDisplayed()
        composeRule.onNodeWithTag("evidence_badge_independent").assertIsDisplayed()
        composeRule.onNodeWithText("Why your response works").assertIsDisplayed()

        composeRule.onNodeWithTag("feedback_toggle_dimensions_btn")
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("feedback_dimensions_breakdown")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onAllNodesWithText("Next Step").assertCountEquals(2)
        composeRule.onAllNodesWithText("Listening").assertCountEquals(2)
    }

    @Test
    fun conversationSimulator_supportsListenToggleGuidedHintRecapAndPhraseSave() {
        val scenario = CommunicationRepository.scenarioById("empathy_parent_talk")!!
        var backClicks = 0

        composeRule.setContent {
            BanglaTranslatorTheme {
                ConversationSimulatorScreen(
                    scenario = scenario,
                    onBack = { backClicks += 1 },
                    onPracticeAnother = {}
                )
            }
        }
        composeRule.waitForIdle()

        // Toggle transcript hidden (Listen-only mode)
        composeRule.onNodeWithTag("simulator_toggle_transcript_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Show text").assertIsDisplayed()

        // Request hint — explicitly marks Guided
        composeRule.onNodeWithTag("simulator_hint_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("simulator_hint_banner").assertIsDisplayed()

        // Type reply & evaluate
        composeRule.onNodeWithTag("simulator_reply_input")
            .performScrollTo()
            .performTextInput("I know you want me to have a secure future. Can I walk you through my plan?")
        composeRule.onNodeWithTag("simulator_submit_reply_btn").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("evidence_badge_guided").assertIsDisplayed()

        // Finish session & verify recap
        composeRule.onNodeWithTag("simulator_next_turn_btn").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("simulator_recap_card").assertIsDisplayed()
        val firstPhrase = scenario.keyPhrases.first().phrase
        composeRule.onNodeWithTag("recap_save_phrase_btn_0").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertTrue(VocabularyRepository.isWordSaved(firstPhrase))
        assertEquals(0, backClicks)
    }
}
