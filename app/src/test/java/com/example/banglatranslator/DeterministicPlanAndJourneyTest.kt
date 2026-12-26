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
import com.example.banglatranslator.data.intelligence.DeterministicPlanRules
import com.example.banglatranslator.data.intelligence.DeterministicPlanTask
import com.example.banglatranslator.data.intelligence.LearningPlanGoal
import com.example.banglatranslator.data.intelligence.PlanRuleType
import com.example.banglatranslator.data.intelligence.SevenStepJourneyEvaluator
import com.example.banglatranslator.data.intelligence.SevenStepJourneyStage
import com.example.banglatranslator.model.CoachLanguage
import com.example.banglatranslator.model.CoachSkill
import com.example.banglatranslator.model.RecurringError
import com.example.banglatranslator.model.tutor.ObjectiveProgressState
import com.example.banglatranslator.model.communication.ScenarioProgressRecord
import com.example.banglatranslator.ui.components.intelligence.SevenStepJourneyCard
import com.example.banglatranslator.ui.components.intelligence.TodaysLearningPlanCard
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
class DeterministicPlanAndJourneyTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun buildsExplainablePlanPrioritizingDueVocabRecurringErrorAndGuidedToIndependent() {
        val errors = listOf(
            RecurringError(
                pattern = "past tense verb form",
                occurrences = 3,
                latestExample = "I go yesterday",
                explanation = "Use went for yesterday.",
                language = CoachLanguage.ENGLISH,
                skill = CoachSkill.GRAMMAR
            ),
            RecurringError(
                pattern = "single slip",
                occurrences = 1,
                latestExample = "one off",
                explanation = "Ignore non-recurring errors.",
                language = CoachLanguage.ENGLISH,
                skill = CoachSkill.GRAMMAR
            )
        )
        val progress = mapOf(
            "interview_intro" to ScenarioProgressRecord(
                scenarioId = "interview_intro",
                state = ObjectiveProgressState.PRACTISING,
                completedSessions = 1,
                independentTurns = 0,
                guidedTurns = 2,
                lastCompletedAtEpochMs = System.currentTimeMillis()
            )
        )
        val tasks = DeterministicPlanRules.buildTodaysPlan(
            dueVocabCount = 5,
            recurringErrors = errors,
            progressMap = progress,
            totalCompletedSessions = 1,
            goal = LearningPlanGoal.INTERVIEW,
            dailyMinutes = 10
        )
        assertEquals(3, tasks.size)
        assertEquals(PlanRuleType.DUE_VOCABULARY, tasks[0].ruleType)
        assertEquals(PlanRuleType.RECURRING_ERROR, tasks[1].ruleType)
        assertTrue(tasks[1].title.contains("past tense verb form"))
        assertEquals(PlanRuleType.GUIDED_TO_INDEPENDENT, tasks[2].ruleType)
        assertTrue(tasks.all { it.reason.isNotBlank() })
    }

    @Test
    fun fallsBackToDiagnosticAndGoalPriorityWhenEvidenceIsEmpty() {
        val tasks = DeterministicPlanRules.buildTodaysPlan(
            dueVocabCount = 0,
            recurringErrors = emptyList(),
            progressMap = emptyMap(),
            totalCompletedSessions = 0,
            goal = LearningPlanGoal.PROFESSIONAL,
            dailyMinutes = 10
        )
        assertTrue(tasks.any { it.ruleType == PlanRuleType.INSUFFICIENT_EVIDENCE })
        assertTrue(tasks.all { it.reason.isNotBlank() })
    }

    @Test
    fun respectsDailyMinuteBudgetWhileReturningAtLeastOneTask() {
        val tasks = DeterministicPlanRules.buildTodaysPlan(
            dueVocabCount = 4,
            recurringErrors = listOf(
                RecurringError(
                    pattern = "articles",
                    occurrences = 2,
                    latestExample = "bought book",
                    explanation = "Use a/an.",
                    language = CoachLanguage.ENGLISH,
                    skill = CoachSkill.GRAMMAR
                )
            ),
            progressMap = emptyMap(),
            totalCompletedSessions = 0,
            goal = LearningPlanGoal.INTERVIEW,
            dailyMinutes = 5
        )
        assertTrue(tasks.isNotEmpty())
        assertTrue(tasks.sumOf { it.estimatedMinutes } <= 5)
    }

    @Test
    fun sevenStepJourneyEvaluatorTracksNextStageAccurately() {
        val snapshot = SevenStepJourneyEvaluator.evaluate(
            hasTranslation = true,
            hasUnderstoodExplanation = true,
            hasListeningActivity = false,
            hasSavedVocab = true,
            hasRoleplayAttempt = false,
            hasFeedbackEvidence = false,
            hasIndependentDemonstration = false
        )
        assertEquals(3, snapshot.completedCount)
        assertEquals(7, snapshot.totalCount)
        assertEquals(SevenStepJourneyStage.LISTEN, snapshot.nextStage)
    }

    @Test
    fun todaysLearningPlanCardAndJourneyCardRenderAndDispatchClicks() {
        val tasks = DeterministicPlanRules.buildTodaysPlan(
            dueVocabCount = 3,
            recurringErrors = emptyList(),
            progressMap = emptyMap(),
            totalCompletedSessions = 0,
            goal = LearningPlanGoal.INTERVIEW,
            dailyMinutes = 10
        )
        var clickedTask: DeterministicPlanTask? = null
        var clickedStage: SevenStepJourneyStage? = null
        val snapshot = SevenStepJourneyEvaluator.evaluate(
            hasTranslation = true,
            hasUnderstoodExplanation = false,
            hasListeningActivity = false,
            hasSavedVocab = false,
            hasRoleplayAttempt = false,
            hasFeedbackEvidence = false,
            hasIndependentDemonstration = false
        )

        composeRule.setContent {
            BanglaTranslatorTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    TodaysLearningPlanCard(
                        tasks = tasks,
                        goalLabel = LearningPlanGoal.INTERVIEW.label,
                        dailyMinutes = 10,
                        onTaskClick = { clickedTask = it }
                    )
                    SevenStepJourneyCard(
                        snapshot = snapshot,
                        onStepClick = { clickedStage = it }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("todays_learning_plan_card").assertIsDisplayed()
        composeRule.onNodeWithText("Today's learning plan").assertIsDisplayed()
        composeRule.onNodeWithTag("todays_plan_task_${tasks.first().id}").performScrollTo().performClick()
        assertEquals(tasks.first().id, clickedTask?.id)

        composeRule.onNodeWithTag("seven_step_journey_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("journey_step_listen").performScrollTo().performClick()
        assertEquals(SevenStepJourneyStage.LISTEN, clickedStage)
    }
}
