package com.example.banglatranslator

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.banglatranslator.data.ProductDecisionsRepository
import com.example.banglatranslator.ui.components.BhashaVisionJourneyStrip
import com.example.banglatranslator.ui.components.BhashaVisionPillar
import com.example.banglatranslator.ui.theme.BanglaTranslatorTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BhashaVisionTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun brandMessagingMatchesCommunicationCoachVision() {
        assertEquals("Bhasha AI", ProductDecisionsRepository.brandName)
        assertEquals("Your Personal AI Communication Coach", ProductDecisionsRepository.brandPositioning)
        assertEquals("Understand More. Speak Naturally. Communicate Better.", ProductDecisionsRepository.brandTagline)
        assertEquals("Understand language. Develop skills. Communicate independently.", ProductDecisionsRepository.brandPromise)
    }

    @Test
    fun visionJourneyStripRendersAllSixPillarsAndRoutesClicks() {
        val clicked = mutableListOf<BhashaVisionPillar>()
        composeRule.setContent {
            BanglaTranslatorTheme {
                BhashaVisionJourneyStrip(onPillarClick = { clicked.add(it) })
            }
        }

        composeRule.onNodeWithTag("bhasha_vision_journey_strip").assertIsDisplayed()
        BhashaVisionPillar.entries.forEach { pillar ->
            composeRule.onNodeWithTag("vision_pillar_${pillar.id}")
                .performScrollTo()
                .assertIsDisplayed()
                .performClick()
        }
        assertEquals(BhashaVisionPillar.entries, clicked)
    }
}
