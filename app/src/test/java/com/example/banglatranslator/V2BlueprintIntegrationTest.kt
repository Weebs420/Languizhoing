package com.example.banglatranslator

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.banglatranslator.data.billing.EntitlementTier
import com.example.banglatranslator.data.tutor.CommunicationAttemptEntity
import com.example.banglatranslator.data.tutor.DailyMissionStateEntity
import com.example.banglatranslator.data.tutor.PendingLearningEventEntity
import com.example.banglatranslator.data.tutor.RecommendationFeedbackEntity
import com.example.banglatranslator.data.tutor.TutorDatabase
import com.example.banglatranslator.data.tutor.TutorMigrations
import com.example.banglatranslator.ui.components.communication.RoleplayInputPreference
import com.example.banglatranslator.ui.components.communication.RoleplayLevelHint
import com.example.banglatranslator.ui.components.communication.RoleplaySetupConfig
import com.example.banglatranslator.ui.components.communication.RoleplaySetupSheet
import com.example.banglatranslator.ui.components.vocab.ContextualBundleCard
import com.example.banglatranslator.ui.components.vocab.ContextualVocabBundle
import com.example.banglatranslator.ui.theme.BanglaTranslatorTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class V2BlueprintIntegrationTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun entitlementTierParsesSafelyAndDefaultsToFree() {
        assertEquals(EntitlementTier.FREE, EntitlementTier.fromWireValue(null))
        assertEquals(EntitlementTier.FREE, EntitlementTier.fromWireValue("UNKNOWN_PLAN"))
        assertEquals(EntitlementTier.PLUS, EntitlementTier.fromWireValue("plus"))
        assertEquals(EntitlementTier.INSTITUTIONAL, EntitlementTier.fromWireValue("INSTITUTIONAL"))
    }

    @Test
    fun roomV2DatabaseStoresAndClearsEventsFeedbackMissionAndAttempts() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, TutorDatabase::class.java)
            .addMigrations(TutorMigrations.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.tutorSessionDao()
            dao.insertPendingEvent(
                PendingLearningEventEntity(
                    idempotencyKey = "evt-1",
                    eventName = "translation_completed",
                    targetLanguage = "en-US",
                    assistanceLevel = "none",
                    verificationState = "LOCAL_RECORDED",
                    createdAtEpochMs = 1000L
                )
            )
            assertEquals(1, dao.getLocalPendingEvents().size)
            dao.markEventsServerVerified(listOf("evt-1"))
            assertTrue(dao.getLocalPendingEvents().isEmpty())

            dao.insertRecommendationFeedback(
                RecommendationFeedbackEntity(
                    recommendationKey = "ROLEPLAY_intro",
                    option = "USEFUL",
                    recordedAtEpochMs = 2000L
                )
            )
            assertEquals(1, dao.getRecentRecommendationFeedback().size)
            assertEquals(1, dao.clearRecommendationFeedback())
            assertTrue(dao.getRecentRecommendationFeedback().isEmpty())

            dao.upsertDailyMissionState(
                DailyMissionStateEntity(
                    localDayIndex = 20000L,
                    completedStepIdsCsv = "translate,listen",
                    updatedAtEpochMs = 3000L
                )
            )
            assertEquals("translate,listen", dao.getDailyMissionState(20000L)?.completedStepIdsCsv)

            dao.insertCommunicationAttempt(
                CommunicationAttemptEntity(
                    id = "att-1",
                    scenarioId = "workplace_meeting",
                    assistanceMode = "INDEPENDENT",
                    outcomeStatus = "DEMONSTRATED",
                    evidenceOrigin = "INDEPENDENT_DEMONSTRATION",
                    createdAtEpochMs = 4000L
                )
            )
            assertEquals(1, dao.getRecentCommunicationAttempts().size)
        } finally {
            db.close()
        }
    }

    @Test
    fun roleplaySetupSheetCapturesConfigAndStarts() {
        var startedConfig: RoleplaySetupConfig? = null
        composeRule.setContent {
            BanglaTranslatorTheme {
                RoleplaySetupSheet(
                    scenarioTitle = "Manager Check-In",
                    onStart = { startedConfig = it },
                    onDismiss = {}
                )
            }
        }
        composeRule.onNodeWithTag("roleplay_level_beginner").performScrollTo().performClick()
        composeRule.onNodeWithTag("roleplay_turns_8").performScrollTo().performClick()
        composeRule.onNodeWithTag("roleplay_input_voice_assisted").performScrollTo().performClick()
        composeRule.onNodeWithTag("roleplay_setup_start_btn").performScrollTo().performClick()

        assertEquals(RoleplayLevelHint.BEGINNER, startedConfig?.levelHint)
        assertEquals(8, startedConfig?.targetTurns)
        assertEquals(RoleplayInputPreference.VOICE_ASSISTED, startedConfig?.inputPreference)
    }

    @Test
    fun contextualBundleCardDisplaysCollocationsAndTriggersRoleplay() {
        var clickedBundle: ContextualVocabBundle? = null
        val sample = ContextualVocabBundle(
            expression = "Could you clarify that?",
            banglaMeaning = "আপনি কি বিষয়টি একটু পরিষ্কার করে বলবেন?",
            registerLabel = "Formal",
            collocations = listOf("clarify a point", "clarify expectations"),
            exampleSentence = "Could you clarify that deadline before Friday?"
        )
        composeRule.setContent {
            BanglaTranslatorTheme {
                ContextualBundleCard(
                    bundle = sample,
                    onUseInRoleplay = { clickedBundle = it }
                )
            }
        }
        composeRule.onNodeWithText("Formal").assertIsDisplayed()
        composeRule.onNodeWithText("clarify a point").assertIsDisplayed()
        composeRule.onNodeWithTag("vocab_bundle_use_roleplay_btn").performClick()
        assertEquals(sample.expression, clickedBundle?.expression)
    }
}
