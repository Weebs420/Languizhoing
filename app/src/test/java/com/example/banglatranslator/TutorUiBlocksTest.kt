package com.example.banglatranslator

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.banglatranslator.model.TutorBlockType
import com.example.banglatranslator.model.TutorCorrection
import com.example.banglatranslator.model.TutorMessage
import com.example.banglatranslator.model.TutorMessageRole
import com.example.banglatranslator.model.TutorResponseBlock
import com.example.banglatranslator.ui.components.TutorMessageBubble
import com.example.banglatranslator.ui.theme.BanglaTranslatorTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TutorUiBlocksTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun tutorMessageBubble_rendersTypedBlocksAndTriggersPracticeAction() {
        var practicedPattern: String? = null
        val correction = TutorCorrection(
            pattern = "Extra 'am'",
            learnerExample = "I am agree",
            explanation = "Say 'I agree' without 'am'."
        )
        val blocks = listOf(
            TutorResponseBlock(
                type = TutorBlockType.CORRECTION,
                title = "Extra 'am'",
                body = "Say 'I agree' without 'am'."
            ),
            TutorResponseBlock(
                type = TutorBlockType.EXAMPLE,
                title = "Natural line",
                body = "I agree with your idea."
            ),
            TutorResponseBlock(
                type = TutorBlockType.PRACTICE,
                title = "Try once",
                body = "Write a short sentence using 'agree'."
            )
        )

        composeTestRule.setContent {
            BanglaTranslatorTheme {
                TutorMessageBubble(
                    message = TutorMessage(
                        role = TutorMessageRole.ASSISTANT,
                        text = "Good effort!",
                        timestamp = 12345L
                    ),
                    personaLabel = "Warm Conversation Partner",
                    corrections = listOf(correction),
                    blocks = blocks,
                    onPracticeError = { practicedPattern = it.pattern }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("tutor_typed_blocks").assertIsDisplayed()
        composeTestRule.onNodeWithText("CORRECTION · Extra 'am'").assertIsDisplayed()
        composeTestRule.onNodeWithText("EXAMPLE · Natural line").assertIsDisplayed()
        composeTestRule.onNodeWithText("PRACTICE · Try once").assertIsDisplayed()
        composeTestRule.onNodeWithTag("practice_block_correction_btn_0").performClick()
        assertEquals("Extra 'am'", practicedPattern)
    }
}
