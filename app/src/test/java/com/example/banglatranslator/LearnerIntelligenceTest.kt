package com.example.banglatranslator

import android.content.Context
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
import androidx.test.core.app.ApplicationProvider
import com.example.banglatranslator.data.intelligence.LearnerIntelligenceEngine
import com.example.banglatranslator.model.communication.CommunicationSummarySnapshot
import com.example.banglatranslator.model.communication.ScenarioProgressRecord
import com.example.banglatranslator.model.communication.WeeklyLoopSnapshot
import com.example.banglatranslator.model.intelligence.LearningEvent
import com.example.banglatranslator.model.intelligence.RecommendedTarget
import com.example.banglatranslator.model.tutor.ObjectiveProgressState
import com.example.banglatranslator.ui.components.intelligence.CoachAssistHandoffCard
import com.example.banglatranslator.ui.components.intelligence.DailyCommunicationMissionCard
import com.example.banglatranslator.ui.components.intelligence.RecommendedNextCard
import com.example.banglatranslator.ui.components.intelligence.TranslationToPracticeCard
import com.example.banglatranslator.ui.components.intelligence.UnifiedIntelligenceSummaryCard
import com.example.banglatranslator.ui.theme.BanglaTranslatorTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LearnerIntelligenceTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        LearnerIntelligenceEngine.init(context)
        LearnerIntelligenceEngine.resetForTest()
    }

    @Test
    fun learningEventRingBufferCapsAndStoresOnlyMetadata() {
        repeat(60) { index ->
            LearnerIntelligenceEngine.recordEvent(
                LearningEvent.TranslationCompleted(
                    languagePair = "bn_en",
                    tone = if (index % 2 == 0) "formal" else "casual",
                    timestampEpochMs = 1_000L + index
                )
            )
        }
        val events = LearnerIntelligenceEngine.recentEvents.value
        assertEquals(50, events.size)
        val first = events.first() as LearningEvent.TranslationCompleted
        assertEquals("bn_en", first.languagePair)
    }

    @Test
    fun recommendationsDoNotTreatSavedWordsAsProficiency() {
        val emptySummary = CommunicationSummarySnapshot()
        val loop = WeeklyLoopSnapshot(weeklyCompletedLoops = 5, weeklyGoalLoops = 5)

        val recsNoDue = LearnerIntelligenceEngine.buildRecommendedActions(
            commSummary = emptySummary,
            loopSnapshot = loop,
            dueVocabCount = 0,
            progressMap = emptyMap()
        )
        assertTrue(recsNoDue.none { it.target == RecommendedTarget.VOCAB })
        assertTrue(recsNoDue.isNotEmpty())

        val recsWithDue = LearnerIntelligenceEngine.buildRecommendedActions(
            commSummary = emptySummary,
            loopSnapshot = loop,
            dueVocabCount = 4,
            progressMap = emptyMap()
        )
        assertTrue(recsWithDue.any { it.target == RecommendedTarget.VOCAB && it.title.contains("4") })
    }

    @Test
    fun dailyMissionPersistsTogglesAndResetsOnNextDay() {
        val dayOne = 20_500L
        val summary = CommunicationSummarySnapshot(totalGuidedTurns = 1)

        LearnerIntelligenceEngine.markMissionStepCompleted("mission_vocab_recall", todayDayIndex = dayOne)
        val afterMark = LearnerIntelligenceEngine.buildDailyMission(
            todayDayIndex = dayOne,
            commSummary = summary,
            dueVocabCount = 2,
            progressMap = emptyMap()
        )
        assertEquals(1, afterMark.completedCount)
        assertEquals(5, afterMark.totalCount)

        LearnerIntelligenceEngine.toggleMissionStep("mission_vocab_recall", todayDayIndex = dayOne)
        val afterToggleOff = LearnerIntelligenceEngine.buildDailyMission(
            todayDayIndex = dayOne,
            commSummary = summary,
            dueVocabCount = 2,
            progressMap = emptyMap()
        )
        assertEquals(0, afterToggleOff.completedCount)

        LearnerIntelligenceEngine.markMissionStepCompleted("mission_active_listening", todayDayIndex = dayOne)
        val nextDay = LearnerIntelligenceEngine.buildDailyMission(
            todayDayIndex = dayOne + 1,
            commSummary = summary,
            dueVocabCount = 2,
            progressMap = emptyMap()
        )
        assertEquals(0, nextDay.completedCount)
    }

    @Test
    fun coachAssistTriggersAfterHighStakesGuidedTurnsAndRequiresThreshold() {
        val belowThreshold = mapOf(
            "work_manager_delay" to ScenarioProgressRecord(
                scenarioId = "work_manager_delay",
                state = ObjectiveProgressState.PRACTISING,
                completedSessions = 1,
                independentTurns = 0,
                guidedTurns = 2,
                lastCompletedAtEpochMs = 1_000L
            )
        )
        assertNull(LearnerIntelligenceEngine.evaluateCoachAssist(belowThreshold, todayDayIndex = 20_500L))

        val atThreshold = mapOf(
            "work_manager_delay" to ScenarioProgressRecord(
                scenarioId = "work_manager_delay",
                state = ObjectiveProgressState.PRACTISING,
                completedSessions = 2,
                independentTurns = 0,
                guidedTurns = 2,
                lastCompletedAtEpochMs = 1_000L
            ),
            "interview_clarify_question" to ScenarioProgressRecord(
                scenarioId = "interview_clarify_question",
                state = ObjectiveProgressState.PRACTISING,
                completedSessions = 1,
                independentTurns = 0,
                guidedTurns = 1,
                lastCompletedAtEpochMs = 2_000L
            )
        )
        val suggestion = LearnerIntelligenceEngine.evaluateCoachAssist(atThreshold, todayDayIndex = 20_500L)
        assertNotNull(suggestion)
        assertEquals(3, suggestion!!.guidedCount)
        assertTrue(suggestion.shareableFields.any { it.contains("no transcripts", ignoreCase = true) })

        LearnerIntelligenceEngine.dismissCoachAssistForToday(todayDayIndex = 20_500L)
        assertNull(LearnerIntelligenceEngine.evaluateCoachAssist(atThreshold, todayDayIndex = 20_500L))
    }

    @Test
    fun intelligenceCardsRenderAndCoachAssistRequiresConsentDialog() {
        val summary = CommunicationSummarySnapshot(totalGuidedTurns = 3)
        val progress = mapOf(
            "work_manager_delay" to ScenarioProgressRecord(
                scenarioId = "work_manager_delay",
                state = ObjectiveProgressState.PRACTISING,
                completedSessions = 2,
                independentTurns = 0,
                guidedTurns = 3,
                lastCompletedAtEpochMs = 1_000L
            )
        )
        val mission = LearnerIntelligenceEngine.buildDailyMission(
            todayDayIndex = 20_500L,
            commSummary = summary,
            dueVocabCount = 2,
            progressMap = progress
        )
        val recommendation = LearnerIntelligenceEngine.buildRecommendedActions(
            commSummary = summary,
            loopSnapshot = WeeklyLoopSnapshot(weeklyCompletedLoops = 1, weeklyGoalLoops = 5),
            dueVocabCount = 2,
            progressMap = progress
        ).first()
        val coachSuggestion = LearnerIntelligenceEngine.evaluateCoachAssist(progress, todayDayIndex = 20_500L)!!

        var toggledStepId: String? = null
        var launchedRecId: String? = null
        var consentedCoach = false

        composeRule.setContent {
            BanglaTranslatorTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    RecommendedNextCard(
                        action = recommendation,
                        onLaunch = { launchedRecId = it.id }
                    )
                    DailyCommunicationMissionCard(
                        mission = mission,
                        onToggleStep = { toggledStepId = it },
                        onLaunchStep = {}
                    )
                    CoachAssistHandoffCard(
                        suggestion = coachSuggestion,
                        onConsentOpenCoach = { consentedCoach = true },
                        onDismiss = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("recommended_next_card").assertIsDisplayed()
        composeRule.onNodeWithTag("recommended_next_start_btn").performClick()
        assertEquals(recommendation.id, launchedRecId)

        composeRule.onNodeWithTag("mission_step_toggle_mission_vocab_recall").performClick()
        assertEquals("mission_vocab_recall", toggledStepId)

        composeRule.onNodeWithTag("coach_assist_review_btn").performScrollTo().performClick()
        assertFalse(consentedCoach)
        composeRule.onNodeWithText("Share only practice summary?").assertIsDisplayed()
        composeRule.onNodeWithTag("coach_assist_confirm_btn").assertIsDisplayed().performClick()
        assertTrue(consentedCoach)
    }

    @Test
    fun translationEventsAdaptProfileAndRouteToBestPractice() {
        val emptySummary = CommunicationSummarySnapshot()
        val loop = WeeklyLoopSnapshot(weeklyCompletedLoops = 1, weeklyGoalLoops = 5)

        LearnerIntelligenceEngine.recordEvent(
            LearningEvent.TranslationCompleted(languagePair = "bn_en", tone = "formal")
        )
        LearnerIntelligenceEngine.recordEvent(
            LearningEvent.TranslationCompleted(languagePair = "bn_en", tone = "formal")
        )

        val toneCounts = LearnerIntelligenceEngine.summarizeTranslationTones()
        assertEquals(2, toneCounts.formal)
        assertEquals(2, toneCounts.total)
        assertEquals("formal", LearnerIntelligenceEngine.lastTranslationMeta.value?.tone)

        val profile = LearnerIntelligenceEngine.buildUnifiedProfile(
            commSummary = emptySummary,
            loopSnapshot = loop,
            dueVocabCount = 0,
            progressMap = emptyMap()
        )
        assertEquals("Formal workplace English", profile.primaryFocusArea)

        val formalSuggestion = LearnerIntelligenceEngine.suggestPracticeFromTranslation(
            sourceLanguageCode = "bn",
            targetLanguageCode = "en-US",
            tone = "formal",
            isBanglaToTarget = true,
            progressMap = emptyMap()
        )
        assertEquals(RecommendedTarget.ROLEPLAY, formalSuggestion.target)
        assertEquals("work_manager_delay", formalSuggestion.scenarioId)

        val recs = LearnerIntelligenceEngine.buildRecommendedActions(
            commSummary = emptySummary,
            loopSnapshot = loop,
            dueVocabCount = 0,
            progressMap = emptyMap()
        )
        assertTrue(recs.any { it.id == "rec_formal_translation_bridge" })
    }

    @Test
    fun translationToPracticeAndUnifiedProfileCardsTriggerCallbacks() {
        LearnerIntelligenceEngine.recordEvent(
            LearningEvent.TranslationCompleted(languagePair = "bn_en", tone = "formal")
        )
        LearnerIntelligenceEngine.recordEvent(
            LearningEvent.PracticeCompleted(
                activityType = "roleplay",
                scenarioCategory = "workplace",
                wasGuided = false,
                turnCount = 2
            )
        )
        val suggestion = LearnerIntelligenceEngine.suggestPracticeFromTranslation(
            sourceLanguageCode = "bn",
            targetLanguageCode = "en-US",
            tone = "formal",
            isBanglaToTarget = true,
            progressMap = emptyMap()
        )
        val profile = LearnerIntelligenceEngine.buildUnifiedProfile(
            commSummary = CommunicationSummarySnapshot(totalIndependentTurns = 2),
            loopSnapshot = WeeklyLoopSnapshot(weeklyCompletedLoops = 1, weeklyGoalLoops = 5),
            dueVocabCount = 1,
            progressMap = emptyMap()
        )

        var openedTarget: RecommendedTarget? = null
        var quickJumpedTarget: RecommendedTarget? = null

        composeRule.setContent {
            BanglaTranslatorTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    TranslationToPracticeCard(
                        suggestion = suggestion,
                        onOpenSuggested = { openedTarget = it.target },
                        onQuickJump = { quickJumpedTarget = it }
                    )
                    UnifiedIntelligenceSummaryCard(
                        profile = profile,
                        toneCounts = LearnerIntelligenceEngine.summarizeTranslationTones(),
                        weeklyIndependentEvents = LearnerIntelligenceEngine.countRecentIndependentPracticeEvents()
                    )
                }
            }
        }

        composeRule.onNodeWithTag("translation_to_practice_card").assertIsDisplayed()
        composeRule.onNodeWithTag("translation_practice_primary_btn").performClick()
        assertEquals(RecommendedTarget.ROLEPLAY, openedTarget)

        composeRule.onNodeWithTag("translation_quick_listen_chip").performClick()
        assertEquals(RecommendedTarget.LISTEN, quickJumpedTarget)

        composeRule.onNodeWithTag("unified_intelligence_summary_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Unified Learner Profile").assertIsDisplayed()
    }
}

