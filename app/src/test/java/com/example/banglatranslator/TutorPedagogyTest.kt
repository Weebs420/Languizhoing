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
import com.example.banglatranslator.data.intelligence.CorrectionIntensity
import com.example.banglatranslator.data.intelligence.MemoryBoundaryLayer
import com.example.banglatranslator.data.intelligence.TeachingStage
import com.example.banglatranslator.data.intelligence.TutorPedagogyEngine
import com.example.banglatranslator.data.intelligence.TutorTeachingMode
import com.example.banglatranslator.model.TutorCorrection
import com.example.banglatranslator.ui.components.intelligence.MemoryBoundariesCard
import com.example.banglatranslator.ui.components.intelligence.TutorPedagogyControlBar
import com.example.banglatranslator.ui.components.intelligence.WhyWrongExpandableSection
import com.example.banglatranslator.ui.theme.BanglaTranslatorTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TutorPedagogyTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun pedagogyEnumsAndWhyWrongEngineAreComplete() {
        assertEquals(6, TeachingStage.entries.size)
        assertEquals(7, TutorTeachingMode.entries.size)
        assertEquals(3, CorrectionIntensity.entries.size)
        assertEquals(3, MemoryBoundaryLayer.entries.size)

        val agreeBreakdown = TutorPedagogyEngine.explainWhyWrong(
            TutorCorrection(
                pattern = "Extra 'am' with agree",
                learnerExample = "I am agree with you.",
                explanation = "Agree is already a verb."
            )
        )
        assertEquals("I agree with you.", agreeBreakdown.naturalAlternative)
        assertTrue(agreeBreakdown.whyItIsWrong.contains("আমি একমত"))

        val thirdPerson = TutorPedagogyEngine.explainWhyWrong(
            TutorCorrection(
                pattern = "Third-person singular -s",
                learnerExample = "He go to university every day.",
                explanation = "Add -es after he/she/it."
            )
        )
        assertEquals("He goes to university every day.", thirdPerson.naturalAlternative)

        val list = listOf(
            TutorCorrection("P1", "E1", "Ex1"),
            TutorCorrection("P2", "E2", "Ex2"),
            TutorCorrection("P3", "E3", "Ex3")
        )
        assertEquals(1, TutorPedagogyEngine.filterCorrectionsForIntensity(list, CorrectionIntensity.GENTLE).size)
        assertEquals(2, TutorPedagogyEngine.filterCorrectionsForIntensity(list, CorrectionIntensity.BALANCED).size)
        assertEquals(3, TutorPedagogyEngine.filterCorrectionsForIntensity(list, CorrectionIntensity.DETAILED).size)
    }

    @Test
    fun pedagogyControlsWhyWrongToggleAndMemoryCardWork() {
        var selectedMode = TutorTeachingMode.FRIENDLY_TUTOR
        var selectedIntensity = CorrectionIntensity.BALANCED
        val breakdown = TutorPedagogyEngine.explainWhyWrong(
            TutorCorrection(
                pattern = "Third-person singular -s",
                learnerExample = "He go to university every day.",
                explanation = "Add -es after he."
            )
        )

        composeRule.setContent {
            BanglaTranslatorTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    TutorPedagogyControlBar(
                        selectedMode = selectedMode,
                        selectedIntensity = selectedIntensity,
                        onSelectMode = { selectedMode = it },
                        onSelectIntensity = { selectedIntensity = it }
                    )
                    WhyWrongExpandableSection(breakdown = breakdown, tagSuffix = "t1")
                    MemoryBoundariesCard()
                }
            }
        }

        composeRule.onNodeWithTag("correction_intensity_gentle").performScrollTo().performClick()
        assertEquals(CorrectionIntensity.GENTLE, selectedIntensity)

        composeRule.onNodeWithTag("tutor_mode_grammar_teacher").performScrollTo().performClick()
        assertEquals(TutorTeachingMode.GRAMMAR_TEACHER, selectedMode)

        composeRule.onNodeWithTag("why_wrong_toggle_t1").performScrollTo().performClick()
        composeRule.onNodeWithTag("why_wrong_panel_t1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("He goes to university every day.").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("memory_boundaries_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Learning preferences").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Conversation content").performScrollTo().assertIsDisplayed()
    }
}
