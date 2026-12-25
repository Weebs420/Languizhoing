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
import com.example.banglatranslator.data.intelligence.AdaptiveRecommendationEngine
import com.example.banglatranslator.data.intelligence.DifficultyAdjustment
import com.example.banglatranslator.data.intelligence.ErrorDiagnosisCategory
import com.example.banglatranslator.data.intelligence.ErrorPatternAnalyzer
import com.example.banglatranslator.data.intelligence.LearnerEvidenceSnapshot
import com.example.banglatranslator.data.intelligence.LearningPlanGoal
import com.example.banglatranslator.data.intelligence.LearningRecommendation
import com.example.banglatranslator.data.intelligence.PersonalLearningPlanGenerator
import com.example.banglatranslator.data.intelligence.TranslationWorkspaceEnricher
import com.example.banglatranslator.model.CoachSkill
import com.example.banglatranslator.model.RecurringError
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.model.intelligence.TranslationConfidenceLevel
import com.example.banglatranslator.ui.components.intelligence.PersonalLearningPlanCard
import com.example.banglatranslator.ui.components.intelligence.TranslationWorkspaceCard
import com.example.banglatranslator.ui.theme.BanglaTranslatorTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AdaptiveIntelligenceAndContextTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun translationConfidenceAndGuideLinkReflectRealCues() {
        val shortOrRegional = TranslationWorkspaceEnricher.assessConfidence(
            sourceText = "ক্যান অহন?",
            naturalTranslation = "Why now?",
            tone = Tone.CASUAL
        )
        assertEquals(TranslationConfidenceLevel.NEEDS_CONTEXT, shortOrRegional.level)
        assertTrue(shortOrRegional.limitations.isNotEmpty())

        val honorificRef = TranslationWorkspaceEnricher.detectGuideReference(
            sourceText = "আমি আপনার সাহায্যের জন্য কৃতজ্ঞ।",
            naturalTranslation = "I'm grateful for your help."
        )
        assertNotNull(honorificRef)
        assertEquals("Honorific · আপনি", honorificRef?.badge)

        val ctx = TranslationWorkspaceEnricher.buildLearningContext(
            sourceText = "আমি আপনার সাহায্যের জন্য কৃতজ্ঞ।",
            translatedText = "I'm grateful for your help.",
            sourceLanguage = "bn",
            targetLanguage = "en",
            selectedTone = Tone.FORMAL
        )
        assertEquals("formal", ctx.selectedTone)
        assertEquals("understand_and_practice", ctx.learningIntent)
        assertEquals("Respectful formal address (আপনি)", ctx.detectedContext)
    }

    @Test
    fun adaptiveRecommendationAndDifficultyRequireRepeatedEvidence() {
        assertEquals(
            LearningRecommendation.Listening,
            AdaptiveRecommendationEngine.recommendNextActivity(
                LearnerEvidenceSnapshot(needsListeningPractice = true, needsGrammarRevision = true)
            )
        )
        assertEquals(
            LearningRecommendation.IndependentPractice,
            AdaptiveRecommendationEngine.recommendNextActivity(
                LearnerEvidenceSnapshot(guidedSuccesses = 2, independentSuccesses = 0, reviewItemsDue = 5)
            )
        )
        // Single independent success must NOT promote difficulty
        assertEquals(
            DifficultyAdjustment.HOLD_STEADY,
            AdaptiveRecommendationEngine.recommendDifficulty(
                LearnerEvidenceSnapshot(independentSuccesses = 1, variedContextsCount = 1)
            )
        )
        // Repeated independent successes across 2+ contexts DO promote difficulty
        assertEquals(
            DifficultyAdjustment.STEP_UP,
            AdaptiveRecommendationEngine.recommendDifficulty(
                LearnerEvidenceSnapshot(independentSuccesses = 3, variedContextsCount = 2)
            )
        )
        assertEquals(
            DifficultyAdjustment.STEP_DOWN,
            AdaptiveRecommendationEngine.recommendDifficulty(
                LearnerEvidenceSnapshot(independentFailures = 2, independentSuccesses = 0)
            )
        )
    }

    @Test
    fun errorPatternAnalyzerProtectsSingleSlipAndCategorizesCorrectly() {
        val singleSlip = RecurringError(
            pattern = "Tone mismatch with manager",
            occurrences = 1,
            latestExample = "Hey boss, send file.",
            explanation = "Use formal polite phrasing at work.",
            skill = CoachSkill.WRITING
        )
        val singleDiag = ErrorPatternAnalyzer.diagnose(singleSlip)
        assertFalse(singleDiag.isRecurring)
        assertEquals(ErrorDiagnosisCategory.TONE_REGISTER, singleDiag.category)

        val repeatGrammar = RecurringError(
            pattern = "Verb agreement with agree",
            occurrences = 3,
            latestExample = "I am agree with you.",
            explanation = "Do not use am before agree.",
            skill = CoachSkill.GRAMMAR
        )
        val repeatDiag = ErrorPatternAnalyzer.diagnose(repeatGrammar)
        assertTrue(repeatDiag.isRecurring)
        assertEquals(ErrorDiagnosisCategory.GRAMMAR, repeatDiag.category)

        val wordChoice = RecurringError(
            pattern = "Collocation mismatch",
            occurrences = 2,
            latestExample = "Make a mistake vs do a mistake",
            explanation = "Word choice phrasing.",
            skill = CoachSkill.VOCABULARY
        )
        assertEquals(ErrorDiagnosisCategory.WORD_CHOICE, ErrorPatternAnalyzer.classifyCategory(wordChoice))
    }

    @Test
    fun personalLearningPlanAdaptsToErrorsAndGuidedTurns() {
        val plan = PersonalLearningPlanGenerator.generate(
            goal = LearningPlanGoal.PROFESSIONAL,
            dailyMinutes = 15,
            recurringErrorCount = 2,
            guidedTurnCount = 3
        )
        assertEquals(7, plan.days.size)
        assertEquals("Recurring error revision", plan.days[2].activityTitle)
        assertEquals("Unassisted workplace challenge", plan.days[6].activityTitle)
        assertTrue(plan.days.all { it.durationMinutes == 15 })
    }

    @Test
    fun workspaceCardShowsConfidenceBannerAndGuideLinkAction() {
        val insight = TranslationWorkspaceEnricher.enrich(
            sourceText = "আমি আপনার সাহায্যের জন্য কৃতজ্ঞ।",
            naturalTranslation = "I'm grateful for your help.",
            tone = Tone.FORMAL
        )
        var openedGuide = false

        composeRule.setContent {
            BanglaTranslatorTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    TranslationWorkspaceCard(
                        insight = insight,
                        isExpressionSaved = { false },
                        onSaveExpression = { _, _, _ -> },
                        onSpeakLine = {},
                        onChallengeEvaluated = {},
                        onOpenGuide = { openedGuide = true }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("workspace_confidence_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("workspace_guide_link_card").assertIsDisplayed()
        composeRule.onNodeWithTag("workspace_open_guide_btn").performScrollTo().performClick()
        assertTrue(openedGuide)
    }

    @Test
    fun personalLearningPlanCardSwitchesGoalAndDuration() {
        composeRule.setContent {
            BanglaTranslatorTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    PersonalLearningPlanCard(recurringErrorCount = 1, guidedTurnCount = 2)
                }
            }
        }

        composeRule.onNodeWithTag("personal_learning_plan_card").assertIsDisplayed()
        composeRule.onNodeWithTag("plan_goal_interview").performClick()
        composeRule.onNodeWithTag("plan_minutes_10").performClick()
        composeRule.onNodeWithText("Guided interview mock").assertIsDisplayed()
        composeRule.onNodeWithText("Roleplay · 10m").assertIsDisplayed()
    }
}
