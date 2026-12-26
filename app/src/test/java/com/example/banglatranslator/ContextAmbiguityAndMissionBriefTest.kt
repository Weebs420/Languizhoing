package com.example.banglatranslator

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.banglatranslator.model.CoachLanguage
import com.example.banglatranslator.model.CoachSkill
import com.example.banglatranslator.model.TutorCorrection
import com.example.banglatranslator.model.TutorMessage
import com.example.banglatranslator.model.TutorMessageRole
import com.example.banglatranslator.ui.components.TutorMessageBubble
import com.example.banglatranslator.ui.components.communication.RoleplayMissionBrief
import com.example.banglatranslator.ui.components.communication.RoleplaySetupSheet
import com.example.banglatranslator.ui.components.translator.TranslationAmbiguityCard
import com.example.banglatranslator.ui.components.translator.TranslationAmbiguityDetector
import com.example.banglatranslator.ui.components.translator.TranslationContextPreset
import com.example.banglatranslator.ui.components.translator.TranslatorContextSelectorStrip
import com.example.banglatranslator.ui.theme.BanglaTranslatorTheme
import org.junit.Assert.assertEquals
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
class ContextAmbiguityAndMissionBriefTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun ambiguityDetectorFlagsBanglaGenderNeutralPronoun() {
        val notice = TranslationAmbiguityDetector.detect(
            sourceText = "সে ভালো আছে।",
            translatedText = "He is fine.",
            isBanglaToTarget = true
        )
        assertNotNull(notice)
        assertEquals("Possible gender ambiguity", notice!!.headline)
        assertTrue(notice.alternatives.any { it.contains("She is fine.") })
    }

    @Test
    fun ambiguityDetectorFlagsBanglaHonorificRegisterShift() {
        val notice = TranslationAmbiguityDetector.detect(
            sourceText = "আপনি কেমন আছেন?",
            translatedText = "How are you?",
            isBanglaToTarget = true
        )
        assertNotNull(notice)
        assertEquals("Politeness level shifts in translation", notice!!.headline)
    }

    @Test
    fun ambiguityDetectorReturnsNullWhenUnambiguousOrNonBanglaSource() {
        assertNull(
            TranslationAmbiguityDetector.detect(
                sourceText = "আমি বাড়ি যাচ্ছি।",
                translatedText = "I am going home.",
                isBanglaToTarget = true
            )
        )
        assertNull(
            TranslationAmbiguityDetector.detect(
                sourceText = "She is fine.",
                translatedText = "সে ভালো আছে।",
                isBanglaToTarget = false
            )
        )
    }

    @Test
    fun contextSelectorStripDispatchesPresetSelection() {
        var selected: TranslationContextPreset = TranslationContextPreset.AUTO
        composeRule.setContent {
            BanglaTranslatorTheme {
                TranslatorContextSelectorStrip(
                    selected = selected,
                    onSelect = { selected = it }
                )
            }
        }
        composeRule.onNodeWithTag("translation_context_auto").assertIsDisplayed()
        composeRule.onNodeWithTag("translation_context_workplace").performClick()
        assertEquals(TranslationContextPreset.WORKPLACE, selected)
    }

    @Test
    fun ambiguityCardRendersHeadlineDetailAndAlternative() {
        val notice = TranslationAmbiguityDetector.detect(
            sourceText = "সে ভালো আছে।",
            translatedText = "He is fine.",
            isBanglaToTarget = true
        )!!
        composeRule.setContent {
            BanglaTranslatorTheme {
                TranslationAmbiguityCard(notice = notice)
            }
        }
        composeRule.onNodeWithTag("translation_ambiguity_card").assertIsDisplayed()
        composeRule.onNodeWithText("Possible gender ambiguity").assertIsDisplayed()
        composeRule.onNodeWithText("Alt: She is fine.").assertIsDisplayed()
    }

    @Test
    fun roleplaySetupSheetDisplaysSixElementMissionBrief() {
        val brief = RoleplayMissionBrief(
            scenario = "Explain a schedule delay to your manager",
            learnerRole = "Team Member",
            aiRole = "Manager",
            objective = "Clear accountability and updated timeline",
            levelLabel = "B1",
            successCriteria = listOf("Polite tone", "Propose a new date")
        )
        composeRule.setContent {
            BanglaTranslatorTheme {
                RoleplaySetupSheet(
                    scenarioTitle = "Schedule Delay",
                    missionBrief = brief,
                    onStart = {},
                    onDismiss = {}
                )
            }
        }
        composeRule.onNodeWithTag("roleplay_mission_brief").assertIsDisplayed()
        composeRule.onNodeWithText("Mission brief · B1").assertIsDisplayed()
        composeRule.onNodeWithText("Your role: Team Member  •  AI role: Manager").assertIsDisplayed()
        composeRule.onNodeWithText("Objective: Clear accountability and updated timeline").assertIsDisplayed()
    }

    @Test
    fun tutorMessageBubbleDisplaysStructuredCorrectionLabels() {
        val msg = TutorMessage(
            role = TutorMessageRole.ASSISTANT,
            text = "Let's fix that sentence.",
            language = CoachLanguage.ENGLISH,
            skill = CoachSkill.GRAMMAR,
            personaId = "friendly"
        )
        val corr = TutorCorrection(
            pattern = "She doesn't like coffee.",
            learnerExample = "She don't like coffee.",
            explanation = "Use doesn't with he, she, and it in the present simple negative."
        )
        composeRule.setContent {
            BanglaTranslatorTheme {
                TutorMessageBubble(
                    message = msg,
                    personaLabel = "Friendly Tutor",
                    corrections = listOf(corr),
                    onPracticeError = {}
                )
            }
        }
        composeRule.onNodeWithText("Correction · She doesn't like coffee.").assertIsDisplayed()
        composeRule.onNodeWithText("Your sentence: \"She don't like coffee.\"").assertIsDisplayed()
        composeRule.onNodeWithText("Why? Use doesn't with he, she, and it in the present simple negative.").assertIsDisplayed()
    }
}
