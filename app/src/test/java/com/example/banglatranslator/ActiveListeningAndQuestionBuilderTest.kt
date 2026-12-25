package com.example.banglatranslator

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.banglatranslator.data.ProductLifecycleRepository
import com.example.banglatranslator.data.VocabularyRepository
import com.example.banglatranslator.data.communication.CommunicationAcademyRepository
import com.example.banglatranslator.model.communication.PracticeMode
import com.example.banglatranslator.model.tutor.LearningEvidence
import com.example.banglatranslator.ui.screens.ActiveListeningLabContent
import com.example.banglatranslator.ui.screens.QuestionBuilderContent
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
class ActiveListeningAndQuestionBuilderTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        ProductLifecycleRepository.init(context)
        ProductLifecycleRepository.resetRetentionForTest()
        VocabularyRepository.init(context)
        VocabularyRepository.clearSavedWordsForTest()
        CommunicationAcademyRepository.init(context)
        CommunicationAcademyRepository.resetForTest()
    }

    @Test
    fun questionBuilder_distinguishesOpenClosedPoliteAndEmbeddedOrder() {
        val openExercise = CommunicationAcademyRepository.questionExercises.first { it.id == "q_university_change" }
        val openResult = CommunicationAcademyRepository.evaluateQuestionLocally(
            exercise = openExercise,
            learnerInput = "What is making you consider changing your university?",
            hintUsed = false
        )
        assertTrue(openResult.isQuestionForm)
        assertTrue(openResult.isOpenEnded)
        assertEquals(LearningEvidence.INDEPENDENT, openResult.evidence)

        val closedResult = CommunicationAcademyRepository.evaluateQuestionLocally(
            exercise = openExercise,
            learnerInput = "Do you want to change universities?",
            hintUsed = true
        )
        assertFalse(closedResult.isOpenEnded)
        assertEquals(LearningEvidence.HINTED, closedResult.evidence)

        val embeddedExercise = CommunicationAcademyRepository.questionExercises.first { it.id == "q_polite_embedded_library" }
        val orderBug = CommunicationAcademyRepository.evaluateQuestionLocally(
            exercise = embeddedExercise,
            learnerInput = "Could you tell me where is the library?",
            hintUsed = false
        )
        assertTrue(orderBug.isPoliteOrEmbedded)
        assertTrue(orderBug.grammarNote.contains("where the library is"))
    }

    @Test
    fun weeklyLearningLoops_tracksCountsWithoutStoringRawText() {
        val secretPhrase = "This is private learner transcript text"
        CommunicationAcademyRepository.recordLearningLoopCompleted(
            mode = PracticeMode.ROLEPLAY,
            scenarioCategory = "job_interview",
            difficultyHint = "formal",
            turnCount = 4,
            assistedAttempts = 0,
            weekIndex = 202652
        )
        CommunicationAcademyRepository.recordLearningLoopCompleted(
            mode = PracticeMode.ACTIVE_LISTENING,
            scenarioCategory = "university",
            difficultyHint = "intermediate",
            turnCount = 2,
            assistedAttempts = 1,
            weekIndex = 202652
        )
        val snap = CommunicationAcademyRepository.loopSnapshot.value
        assertEquals(2, snap.weeklyCompletedLoops)
        assertEquals(2, snap.totalCompletedLoops)
        assertEquals(1, snap.independentLoops)
        assertEquals(1, snap.guidedOnlyLoops)
        val eventString = CommunicationAcademyRepository.recentEvents.value.toString()
        assertFalse(eventString.contains(secretPhrase))
        assertEquals("communication_session_completed", snap.lastEvent?.event)
    }

    @Test
    fun questionBuilderUi_evaluatesAndMarksGuidedEvidence() {
        composeRule.setContent {
            BanglaTranslatorTheme {
                QuestionBuilderContent()
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("question_hint_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("question_hint_banner").assertIsDisplayed()

        composeRule.onNodeWithTag("question_builder_input")
            .performScrollTo()
            .performTextInput("What is making you consider changing your university?")
        composeRule.onNodeWithTag("question_evaluate_btn").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("question_evaluation_card").assertIsDisplayed()
        composeRule.onNodeWithTag("evidence_badge_guided").assertIsDisplayed()
        assertEquals(1, CommunicationAcademyRepository.loopSnapshot.value.weeklyCompletedLoops)
    }

    @Test
    fun activeListeningLabUi_checksComprehensionParaphraseAndSavesKeyPhrase() {
        composeRule.setContent {
            BanglaTranslatorTheme {
                ActiveListeningLabContent()
            }
        }
        composeRule.waitForIdle()

        val listNode = composeRule.onNode(hasScrollToNodeAction())

        composeRule.onNodeWithTag("listening_speed_0.75x").assertIsDisplayed()
        composeRule.onNodeWithTag("listening_toggle_text_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Show transcript").assertIsDisplayed()

        listNode.performScrollToNode(hasTestTag("listening_option_a"))
        composeRule.onNodeWithTag("listening_option_a").performClick()
        composeRule.waitForIdle()

        listNode.performScrollToNode(hasTestTag("listening_paraphrase_input"))
        composeRule.onNodeWithTag("listening_paraphrase_input")
            .performTextInput("She can understand written English, but feels nervous speaking with people.")
        composeRule.onNodeWithTag("listening_check_paraphrase_btn").performClick()
        composeRule.waitForIdle()

        listNode.performScrollToNode(hasTestTag("listening_paraphrase_feedback"))
        composeRule.onNodeWithTag("listening_paraphrase_feedback").assertIsDisplayed()
        composeRule.onNodeWithTag("evidence_badge_independent").assertIsDisplayed()

        listNode.performScrollToNode(hasTestTag("listening_save_phrase_btn"))
        composeRule.onNodeWithTag("listening_save_phrase_btn").performClick()
        composeRule.waitForIdle()
        val expectedPhrase = CommunicationAcademyRepository.listeningExercises.first().keyPhrase.phrase
        assertTrue(VocabularyRepository.isWordSaved(expectedPhrase))
        assertEquals(1, CommunicationAcademyRepository.loopSnapshot.value.weeklyCompletedLoops)
    }
}
