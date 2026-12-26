package com.example.banglatranslator

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.banglatranslator.data.intelligence.BhashaAnalyticsEvent
import com.example.banglatranslator.data.intelligence.OfflineLearningEventQueue
import com.example.banglatranslator.model.intelligence.RecommendedTarget
import com.example.banglatranslator.model.intelligence.TranslationPracticeSuggestion
import com.example.banglatranslator.ui.components.TranscriptConfidenceLevel
import com.example.banglatranslator.ui.components.assessTranscriptConfidence
import com.example.banglatranslator.ui.components.intelligence.TranslationToPracticeCard
import com.example.banglatranslator.ui.theme.BanglaTranslatorTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TranscriptConfidenceAndLoopTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun transcriptConfidenceSeparatesAsrUncertaintyFromSpeakingQuality() {
        val unknown = assessTranscriptConfidence(null)
        assertEquals(TranscriptConfidenceLevel.UNKNOWN, unknown.level)
        assertNull(unknown.rawScore)
        assertFalse(unknown.shouldWarnLearner)

        val invalid = assessTranscriptConfidence(1.4f)
        assertEquals(TranscriptConfidenceLevel.UNKNOWN, invalid.level)
        assertFalse(invalid.shouldWarnLearner)

        val low = assessTranscriptConfidence(0.42f)
        assertEquals(TranscriptConfidenceLevel.LOW, low.level)
        assertTrue(low.shouldWarnLearner)
        assertTrue(low.message.contains("not a speaking score"))

        val medium = assessTranscriptConfidence(0.68f)
        assertEquals(TranscriptConfidenceLevel.MEDIUM, medium.level)
        assertTrue(medium.shouldWarnLearner)

        val high = assessTranscriptConfidence(0.91f)
        assertEquals(TranscriptConfidenceLevel.HIGH, high.level)
        assertFalse(high.shouldWarnLearner)
    }

    @Test
    fun translationToPracticeCardExposesLoopAndSaveAction() {
        val suggestion = TranslationPracticeSuggestion(
            target = RecommendedTarget.ROLEPLAY,
            scenarioId = "workplace_clarify",
            title = "Use this phrase in a workplace check-in",
            subtitle = "Practice politely asking for clarification.",
            reasonChip = "Formal register"
        )
        var saveClicks = 0
        var openClicks = 0

        composeRule.setContent {
            BanglaTranslatorTheme {
                TranslationToPracticeCard(
                    suggestion = suggestion,
                    isPhraseSaved = false,
                    onSavePhrase = { saveClicks += 1 },
                    onOpenSuggested = { openClicks += 1 },
                    onQuickJump = {}
                )
            }
        }

        composeRule.onNodeWithText("Translate → Understand → Save → Practice").assertIsDisplayed()
        composeRule.onNodeWithTag("translation_practice_save_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("translation_practice_primary_btn").assertIsDisplayed().performClick()

        assertEquals(1, saveClicks)
        assertEquals(1, openClicks)
    }

    @Test
    fun translationPracticeEventEnqueuesMetadataIdempotently() {
        OfflineLearningEventQueue.clearPending()
        val first = OfflineLearningEventQueue.enqueue(
            event = BhashaAnalyticsEvent.TRANSLATION_PRACTICE_STARTED,
            targetLanguage = "en-US",
            assistanceLevel = "SUGGESTED_ROLEPLAY",
            idempotencyKey = "tp_test_1"
        )
        val duplicate = OfflineLearningEventQueue.enqueue(
            event = BhashaAnalyticsEvent.TRANSLATION_PRACTICE_STARTED,
            targetLanguage = "en-US",
            assistanceLevel = "SUGGESTED_ROLEPLAY",
            idempotencyKey = "tp_test_1"
        )

        assertNotNull(first)
        assertNull(duplicate)
        assertEquals(1, OfflineLearningEventQueue.pendingCount())
        OfflineLearningEventQueue.clearPending()
    }
}
