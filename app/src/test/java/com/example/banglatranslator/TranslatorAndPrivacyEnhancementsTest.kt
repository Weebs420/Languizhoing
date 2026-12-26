package com.example.banglatranslator

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.banglatranslator.data.ai.AiExecutionMeta
import com.example.banglatranslator.data.ai.AiFallbackReason
import com.example.banglatranslator.data.ai.AiProviderKind
import com.example.banglatranslator.model.TargetLanguage
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.model.TranslationHistoryItem
import com.example.banglatranslator.model.VocabularyEntry
import com.example.banglatranslator.ui.components.intelligence.PrivacyCenterSheet
import com.example.banglatranslator.ui.components.translator.RecentHistoryCardSection
import com.example.banglatranslator.ui.components.translator.TranslatorResultFallbackBanner
import com.example.banglatranslator.ui.components.vocab.ContextualBundleCard
import com.example.banglatranslator.ui.screens.VocabularyScreen
import com.example.banglatranslator.ui.screens.buildContextualBundle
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
class TranslatorAndPrivacyEnhancementsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun fallbackBannerHiddenForServerProxyAndShownOnlyOnLocalFallback() {
        composeRule.setContent {
            BanglaTranslatorTheme {
                TranslatorResultFallbackBanner(
                    executionMeta = AiExecutionMeta(
                        provider = AiProviderKind.SERVER_PROXY,
                        endpointConfigured = true
                    )
                )
            }
        }
        assertEquals(0, composeRule.onAllNodesWithTag("bhasha_offline_fallback_banner").fetchSemanticsNodes().size)
    }

    @Test
    fun fallbackBannerShownWithNoticeOnLocalFallback() {
        composeRule.setContent {
            BanglaTranslatorTheme {
                TranslatorResultFallbackBanner(
                    executionMeta = AiExecutionMeta(
                        provider = AiProviderKind.LOCAL_FALLBACK,
                        endpointConfigured = true,
                        fallbackReason = AiFallbackReason.NETWORK_OR_TIMEOUT,
                        notice = "Using offline fallback dictionary."
                    )
                )
            }
        }
        composeRule.onNodeWithTag("bhasha_offline_fallback_banner").assertIsDisplayed()
        composeRule.onNodeWithText("Using offline fallback dictionary.").assertIsDisplayed()
    }

    @Test
    fun recentHistorySectionRendersAndDispatchesRestoreAndDelete() {
        var restoredId: String? = null
        var deletedId: String? = null
        val item = TranslationHistoryItem(
            id = "h1",
            sourceText = "কেমন আছো",
            translatedText = "How are you?",
            targetLanguage = TargetLanguage.ENGLISH_US,
            tone = Tone.CASUAL
        )

        composeRule.setContent {
            BanglaTranslatorTheme {
                RecentHistoryCardSection(
                    historyList = listOf(item),
                    onViewAll = {},
                    onRestore = { restoredId = it.id },
                    onToggleFavorite = {},
                    onDelete = { deletedId = it },
                    onCopy = { _, _ -> },
                    onSpeak = { _, _ -> }
                )
            }
        }

        composeRule.onNodeWithTag("history_item_h1").assertIsDisplayed().performClick()
        assertEquals("h1", restoredId)

        composeRule.onNodeWithTag("delete_btn_h1").performClick()
        assertEquals("h1", deletedId)
    }

    @Test
    fun privacyCenterHidesCloudDeletionWhenSignedOut() {
        composeRule.setContent {
            BanglaTranslatorTheme {
                PrivacyCenterSheet(
                    cloudSyncSignedIn = false,
                    pendingEventCount = 0,
                    feedbackRecordCount = 0,
                    onClearLocalMetadata = { 0 },
                    onResetOnboardingPreferences = {},
                    onDeleteCloudData = { Result.success(3) },
                    onDismiss = {}
                )
            }
        }
        assertEquals(0, composeRule.onAllNodesWithTag("privacy_delete_cloud_btn").fetchSemanticsNodes().size)
    }

    @Test
    fun privacyCenterConfirmsAndReportsCloudDeletionSuccess() {
        var deleteCalls = 0
        composeRule.setContent {
            BanglaTranslatorTheme {
                PrivacyCenterSheet(
                    cloudSyncSignedIn = true,
                    pendingEventCount = 1,
                    feedbackRecordCount = 2,
                    onClearLocalMetadata = { 0 },
                    onResetOnboardingPreferences = {},
                    onDeleteCloudData = {
                        deleteCalls += 1
                        Result.success(4)
                    },
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithTag("privacy_delete_cloud_btn").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("privacy_delete_cloud_confirm_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("privacy_delete_cloud_confirm_btn").performClick()
        composeRule.waitForIdle()

        assertEquals(1, deleteCalls)
        composeRule.onNodeWithTag("privacy_center_status_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Deleted 4 cloud records from your account.").assertIsDisplayed()
    }

    @Test
    fun privacyCenterReportsHonestCloudDeletionFailure() {
        composeRule.setContent {
            BanglaTranslatorTheme {
                PrivacyCenterSheet(
                    cloudSyncSignedIn = true,
                    pendingEventCount = 0,
                    feedbackRecordCount = 0,
                    onClearLocalMetadata = { 0 },
                    onResetOnboardingPreferences = {},
                    onDeleteCloudData = {
                        Result.failure(IllegalStateException("Network unavailable. Please try again."))
                    },
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithTag("privacy_delete_cloud_btn").performScrollTo().performClick()
        composeRule.onNodeWithTag("privacy_delete_cloud_confirm_btn").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Network unavailable. Please try again.").assertIsDisplayed()
    }

    @Test
    fun contextualBundleBuilderHandlesNullExampleAndCardLaunchesRoleplay() {
        val entry = VocabularyEntry(
            id = 7,
            word = "clarify",
            pos = "verb",
            cefr = "b2",
            inOxford3000 = true,
            inOxford5000 = false,
            banglaMeaning = "স্পষ্ট করা",
            exampleUs = null
        )
        val bundle = buildContextualBundle(entry)
        assertEquals("B2 · Verb", bundle.registerLabel)
        assertEquals("", bundle.exampleSentence)
        assertTrue(bundle.collocations.isNotEmpty())

        var selectedExpression: String? = null
        composeRule.setContent {
            BanglaTranslatorTheme {
                ContextualBundleCard(
                    bundle = bundle,
                    onUseInRoleplay = { selectedExpression = it.expression }
                )
            }
        }
        composeRule.onNodeWithTag("vocab_bundle_use_roleplay_btn").performClick()
        assertEquals("clarify", selectedExpression)
    }

    @Test
    fun vocabularyScreenExposesAllThreeModeTogglesAndOpensBundlesView() {
        composeRule.setContent {
            BanglaTranslatorTheme {
                VocabularyScreen()
            }
        }
        composeRule.onNodeWithTag("vocab_mode_list").assertIsDisplayed()
        composeRule.onNodeWithTag("vocab_mode_flashcards").assertIsDisplayed()
        composeRule.onNodeWithTag("vocab_mode_bundles").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("vocab_bundles_list").assertIsDisplayed()
    }
}
