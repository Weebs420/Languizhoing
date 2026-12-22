package com.example.banglatranslator

import com.example.banglatranslator.data.AiTutorGeminiService
import com.example.banglatranslator.data.AiTutorLocalStore
import com.example.banglatranslator.model.CoachLanguage
import com.example.banglatranslator.model.CoachSkill
import com.example.banglatranslator.model.CoachingSituation
import com.example.banglatranslator.model.LearnerProfile
import com.example.banglatranslator.model.TutorBlockType
import com.example.banglatranslator.model.TutorMessage
import com.example.banglatranslator.model.TutorMessageRole
import com.example.banglatranslator.model.TutorProgressSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TutorResponseParsingTest {

    private val defaultPersona = AiTutorLocalStore.builtInPersonas.first()

    @Test
    fun parseTutorResponse_parsesStrictJsonWithTypedBlocksAndSkipsThoughtParts() {
        val raw = """
            {
              "candidates": [{
                "content": {
                  "parts": [
                    { "thought": true, "text": "internal reasoning ignored" },
                    { "text": "{\"text\":\"Good try!\",\"corrections\":[{\"pattern\":\"Extra am\",\"learnerExample\":\"I am agree\",\"explanation\":\"Say I agree.\"}],\"blocks\":[{\"type\":\"CORRECTION\",\"title\":\"Extra am\",\"body\":\"Say I agree.\"},{\"type\":\"UNKNOWN\",\"title\":\"Skip\",\"body\":\"Ignored.\"},{\"type\":\"PRACTICE\",\"title\":\"Retry\",\"body\":\"Use agree in a sentence.\"}]}" }
                  ]
                }
              }]
            }
        """.trimIndent()

        val parsed = AiTutorGeminiService.parseTutorResponse(raw)
        assertNotNull(parsed)
        assertEquals("Good try!", parsed!!.text)
        assertEquals(1, parsed.corrections.size)
        assertEquals(2, parsed.blocks.size)
        assertEquals(TutorBlockType.CORRECTION, parsed.blocks[0].type)
        assertEquals(TutorBlockType.PRACTICE, parsed.blocks[1].type)
    }

    @Test
    fun parseTutorResponse_synthesizesCorrectionBlockWhenBlocksOmitted() {
        val raw = """
            {
              "candidates": [{
                "content": {
                  "parts": [
                    { "text": "{\"text\":\"Almost there.\",\"corrections\":[{\"pattern\":\"Preposition with home\",\"learnerExample\":\"go to home\",\"explanation\":\"Say go home.\"}]}" }
                  ]
                }
              }]
            }
        """.trimIndent()

        val parsed = AiTutorGeminiService.parseTutorResponse(raw)
        assertNotNull(parsed)
        assertEquals(1, parsed!!.blocks.size)
        assertEquals(TutorBlockType.CORRECTION, parsed.blocks.first().type)
        assertEquals("Preposition with home", parsed.blocks.first().title)
    }

    @Test
    fun parseTutorResponse_recoversTruncatedJsonAndPlainText() {
        val truncated = """
            {
              "candidates": [{
                "content": {
                  "parts": [
                    { "text": "{\"text\":\"Hello\\nTry this line\",\"corrections\":[{\"pat" }
                  ]
                }
              }]
            }
        """.trimIndent()
        val recovered = AiTutorGeminiService.parseTutorResponse(truncated)
        assertNotNull(recovered)
        assertEquals("Hello\nTry this line", recovered!!.text)

        val plain = """
            {
              "candidates": [{
                "content": {
                  "parts": [
                    { "text": "Plain coaching response." }
                  ]
                }
              }]
            }
        """.trimIndent()
        val plainParsed = AiTutorGeminiService.parseTutorResponse(plain)
        assertNotNull(plainParsed)
        assertEquals("Plain coaching response.", plainParsed!!.text)
    }

    @Test
    fun buildNormalizedContents_stripsLeadingModelMergesSameRoleAndDeduplicatesLastUser() {
        val history = listOf(
            TutorMessage(TutorMessageRole.ASSISTANT, "Welcome"),
            TutorMessage(TutorMessageRole.USER, "Hello"),
            TutorMessage(TutorMessageRole.USER, "How are you?"),
            TutorMessage(TutorMessageRole.ASSISTANT, "Doing well!"),
            TutorMessage(TutorMessageRole.USER, "I am agree")
        )

        val contents = AiTutorGeminiService.buildNormalizedContents(history, "I am agree")
        assertEquals(3, contents.length())
        assertEquals("user", contents.getJSONObject(0).getString("role"))
        assertEquals(
            "Hello\n\nHow are you?",
            contents.getJSONObject(0).getJSONArray("parts").getJSONObject(0).getString("text")
        )
        assertEquals("model", contents.getJSONObject(1).getString("role"))
        assertEquals("user", contents.getJSONObject(2).getString("role"))
        assertEquals(
            "I am agree",
            contents.getJSONObject(2).getJSONArray("parts").getJSONObject(0).getString("text")
        )
    }

    @Test
    fun buildOfflineReply_emitsTypedBlocksForPauseRoleplayAndCorrection() {
        val pauseReply = AiTutorGeminiService.buildOfflineReply(
            userMessage = "Can we pause? This feels too hard.",
            history = emptyList(),
            persona = defaultPersona,
            language = CoachLanguage.ENGLISH,
            skill = CoachSkill.SPEAKING,
            situation = CoachingSituation(),
            profile = LearnerProfile(),
            progress = TutorProgressSnapshot(),
            recurringErrors = emptyList()
        )
        assertTrue(pauseReply.blocks.any { it.type == TutorBlockType.EXAMPLE })

        val slipReply = AiTutorGeminiService.buildOfflineReply(
            userMessage = "I am agree with your plan.",
            history = emptyList(),
            persona = defaultPersona,
            language = CoachLanguage.ENGLISH,
            skill = CoachSkill.GRAMMAR,
            situation = CoachingSituation(),
            profile = LearnerProfile(),
            progress = TutorProgressSnapshot(),
            recurringErrors = emptyList()
        )
        assertTrue(slipReply.corrections.isNotEmpty())
        assertTrue(slipReply.blocks.any { it.type == TutorBlockType.CORRECTION })
        assertTrue(slipReply.blocks.any { it.type == TutorBlockType.PRACTICE })
    }
}
