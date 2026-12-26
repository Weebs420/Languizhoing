package com.example.banglatranslator.data.intelligence

import com.example.banglatranslator.model.TutorCorrection

/**
 * Six-stage teaching sequence guiding AI Tutor responses from intention to independent proof.
 */
enum class TeachingStage(val stepNumber: Int, val label: String) {
    UNDERSTAND(1, "Understand intention"),
    DIAGNOSE(2, "Diagnose issue"),
    EXPLAIN(3, "Explain why"),
    DEMONSTRATE(4, "Demonstrate natural form"),
    PRACTICE(5, "Practice a new turn"),
    EVALUATE(6, "Evaluate independently")
}

/**
 * Seven pedagogical tutor modes that adjust teaching style and task selection
 * without altering language rules, factual accuracy, or evidence standards.
 */
enum class TutorTeachingMode(
    val id: String,
    val label: String,
    val purpose: String,
    val responseStrategy: String
) {
    FRIENDLY_TUTOR(
        id = "friendly_tutor",
        label = "Friendly Tutor",
        purpose = "Beginner-friendly explanations",
        responseStrategy = "Keep language warm, brief, and encouraging with simple examples."
    ),
    GRAMMAR_TEACHER(
        id = "grammar_teacher",
        label = "Grammar Teacher",
        purpose = "Detailed grammar correction",
        responseStrategy = "Highlight exact structure, tense rules, and Bangla-English contrast."
    ),
    SPEAKING_PARTNER(
        id = "speaking_partner",
        label = "Speaking Partner",
        purpose = "Natural conversation",
        responseStrategy = "Keep dialogue flowing with realistic follow-up questions."
    ),
    INTERVIEW_COACH(
        id = "interview_coach",
        label = "Interview Coach",
        purpose = "Professional interview practice",
        responseStrategy = "Focus on concise, confident answers and polite workplace phrasing."
    ),
    ACADEMIC_COACH(
        id = "academic_coach",
        label = "Academic Coach",
        purpose = "University and academic communication",
        responseStrategy = "Guide clear arguments, presentations, and formal citation tone."
    ),
    VOCABULARY_COACH(
        id = "vocabulary_coach",
        label = "Vocabulary Coach",
        purpose = "Word choice and expressions",
        responseStrategy = "Contrast near-synonyms and teach high-value collocations in context."
    ),
    PRONUNCIATION_COACH(
        id = "pronunciation_coach",
        label = "Pronunciation Coach",
        purpose = "Pronunciation practice",
        responseStrategy = "Call out stress and clear phrasing without confusing STT errors with learner mistakes."
    )
}

/**
 * Learner-controlled correction density inside AI Tutor conversations.
 */
enum class CorrectionIntensity(
    val id: String,
    val label: String,
    val summary: String
) {
    GENTLE(
        id = "gentle",
        label = "Gentle",
        summary = "Correct only important mistakes that affect meaning."
    ),
    BALANCED(
        id = "balanced",
        label = "Balanced",
        summary = "Correct meaningful mistakes while keeping conversation flowing."
    ),
    DETAILED(
        id = "detailed",
        label = "Detailed",
        summary = "Explain grammar, vocabulary, structure, and register."
    )
}

/**
 * Explicit separation of the three tutor memory boundaries so private chats
 * are never bundled unconditionally into unrelated AI requests.
 */
enum class MemoryBoundaryLayer(
    val title: String,
    val example: String,
    val handlingPolicy: String
) {
    LEARNING_PREFERENCES(
        title = "Learning preferences",
        example = "Prefers Gentle corrections & simple explanations",
        handlingPolicy = "Stored locally with full user control; editable anytime."
    ),
    LEARNING_EVIDENCE(
        title = "Learning evidence",
        example = "Guided vs. independent turn counts & recurring patterns",
        handlingPolicy = "Structured metadata only; no raw prompts or voice recordings."
    ),
    CONVERSATION_CONTENT(
        title = "Conversation content",
        example = "Private AI Tutor chat messages",
        handlingPolicy = "Kept separate, minimized per task, and clearable independently."
    )
}

/**
 * Five-part "Why is this wrong?" breakdown attached to any tutor correction.
 */
data class WhyWrongBreakdown(
    val whatIsWrong: String,
    val whyItIsWrong: String,
    val naturalAlternative: String,
    val whenToUse: String,
    val avoidMistake: String,
    val quickPracticePrompt: String
)

object TutorPedagogyEngine {

    /**
     * Produces a clear, structured 5-part explanation for a tutor correction,
     * with Bangla-to-English structural notes for common learner slips.
     */
    fun explainWhyWrong(correction: TutorCorrection): WhyWrongBreakdown {
        val patternLower = correction.pattern.lowercase()
        val exampleLower = correction.learnerExample.lowercase()
        val combined = "$patternLower $exampleLower ${correction.explanation.lowercase()}"

        return when {
            combined.contains("i am agree") || combined.contains("i'm agree") -> WhyWrongBreakdown(
                whatIsWrong = "\"am\" is used before the verb \"agree\".",
                whyItIsWrong = "In English, \"agree\" is already an action/state verb, unlike Bangla \"আমি একমত\" which feels adjective-like.",
                naturalAlternative = "I agree with you.",
                whenToUse = "Everyday, academic, and workplace discussions when sharing an opinion.",
                avoidMistake = "Avoid \"I am agree\" or \"I was agree\" — use \"I agree\" / \"I agreed\".",
                quickPracticePrompt = "Write a new sentence agreeing with a classmate or teammate."
            )
            combined.contains("he go") || combined.contains("she go") || combined.contains("third-person") || combined.contains("-s") -> WhyWrongBreakdown(
                whatIsWrong = "The simple present verb is missing its -s / -es ending.",
                whyItIsWrong = "With he, she, and it in present habits, English verbs take -s or -es (e.g., goes, works, studies).",
                naturalAlternative = "He goes to university every day.",
                whenToUse = "Describing daily routines, facts, and repeated habits.",
                avoidMistake = "Do not drop -s after he/she/it, and do not add -s after \"does\" (say \"Does she go?\").",
                quickPracticePrompt = "Complete: \"She ___ to class every morning.\""
            )
            combined.contains("look forward to") -> WhyWrongBreakdown(
                whatIsWrong = "A base verb follows \"look forward to\" instead of an -ing form.",
                whyItIsWrong = "Here \"to\" is a preposition, so it must be followed by a noun or verb-ing.",
                naturalAlternative = "I look forward to speaking with you.",
                whenToUse = "Polite emails, interview follow-ups, and professional closings.",
                avoidMistake = "Avoid \"look forward to speak\" or \"look forward to meet\".",
                quickPracticePrompt = "Write one closing line using \"look forward to\" + verb-ing."
            )
            combined.contains("tone") || combined.contains("formal") || combined.contains("polite") || combined.contains("register") -> WhyWrongBreakdown(
                whatIsWrong = "The wording is too casual or direct for the situation.",
                whyItIsWrong = "Just as Bangla distinguishes আপনি, তুমি, and তুই, English adjusts tone through softening verbs like \"could\" and \"would\".",
                naturalAlternative = "Could you please share an update when you have a moment?",
                whenToUse = "Speaking to managers, professors, interviewers, or new contacts.",
                avoidMistake = "Avoid abrupt commands like \"Send it now\" in professional messages.",
                quickPracticePrompt = "Rewrite one direct request using \"Could you please...\""
            )
            else -> WhyWrongBreakdown(
                whatIsWrong = correction.pattern,
                whyItIsWrong = correction.explanation.ifBlank {
                    "This phrasing differs slightly from standard natural sentence order or word choice."
                },
                naturalAlternative = "Review the corrected form explained above.",
                whenToUse = "Use the natural version in everyday and workplace conversations for clarity.",
                avoidMistake = "Double-check verb endings, helper verbs (am/is/do), and word order before submitting.",
                quickPracticePrompt = "Write one fresh sentence applying this pattern without copying the example."
            )
        }
    }

    /**
     * Filters or enriches visible corrections according to the learner's chosen [CorrectionIntensity].
     */
    fun filterCorrectionsForIntensity(
        corrections: List<TutorCorrection>,
        intensity: CorrectionIntensity
    ): List<TutorCorrection> = when (intensity) {
        CorrectionIntensity.GENTLE -> corrections.take(1)
        CorrectionIntensity.BALANCED -> corrections.take(2)
        CorrectionIntensity.DETAILED -> corrections
    }
}
