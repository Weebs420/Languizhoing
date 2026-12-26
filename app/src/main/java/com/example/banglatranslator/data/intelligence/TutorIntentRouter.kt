package com.example.banglatranslator.data.intelligence

/**
 * Lightweight, deterministic conversation intents classified locally before calling cloud AI.
 */
enum class TutorIntent(val label: String, val destinationLabel: String) {
    TRANSLATION("Translation", "Translate"),
    GRAMMAR("Grammar", "Grammar Guide / Tutor"),
    VOCABULARY("Vocabulary", "Vocab / Tutor"),
    SPEAKING("Speaking", "Roleplay"),
    LISTENING("Listening", "Listening Lab"),
    WRITING("Writing", "Tutor"),
    PRONUNCIATION("Pronunciation", "Spoken Guide"),
    QUESTIONS("Questions", "Question Builder"),
    LEARNING_PLAN("Learning plan", "Practice Hub"),
    HUMAN_ASSISTANCE("Human assistance", "Coach"),
    UNCLEAR("Needs clarification", "Ask one short question")
}

/**
 * Recoverable quick-actions keeping Tutor conversations flexible and user-controlled.
 */
enum class TutorRecoveryAction(val id: String, val label: String, val promptTemplate: String) {
    EXPLAIN_SIMPLER("simpler", "Explain more simply", "Please explain your last point more simply with short words."),
    ANOTHER_EXAMPLE("example", "Another example", "Please give me another natural example of that."),
    BANGLA_EXPLANATION("bangla", "Show Bangla", "Please explain that briefly in Bangla too."),
    CONTINUE_PRACTICE("practice", "Continue practicing", "Give me one new sentence to practice this independently."),
    START_AGAIN("restart", "Start again", "")
}

/**
 * Specific, honest fallback situations replacing generic error messages.
 */
enum class TutorFallbackSituation {
    NO_INTERNET,
    PROVIDER_UNAVAILABLE,
    REQUEST_TIMEOUT,
    UNSUPPORTED_LANGUAGE,
    UNCLEAR_SENTENCE,
    EVALUATION_UNAVAILABLE,
    VOICE_UNAVAILABLE
}

data class TutorFallbackGuidance(
    val title: String,
    val message: String,
    val suggestedAction: String,
    val isLocalFallback: Boolean = true
)

/**
 * Deterministic router and honest fallback catalog for Bhasha AI Tutor.
 * Never labels local fallback guidance as an AI-generated expert assessment.
 */
object TutorIntentRouter {

    fun classify(rawInput: String): TutorIntent {
        val text = rawInput.trim().lowercase()
        if (text.length < 3) return TutorIntent.UNCLEAR

        return when {
            listOf("human coach", "book a coach", "real teacher", "need a coach", "1:1").any { text.contains(it) } ->
                TutorIntent.HUMAN_ASSISTANCE
            listOf("translate", "in bangla", "in english", "অনুবাদ", "মানে কি", "meaning of").any { text.contains(it) } ->
                TutorIntent.TRANSLATION
            listOf("what should i study", "study today", "learning plan", "daily mission", "schedule").any { text.contains(it) } ->
                TutorIntent.LEARNING_PLAN
            listOf("listen", "audio", "comprehension", "heard", "understand spoken").any { text.contains(it) } ->
                TutorIntent.LISTENING
            listOf("pronounc", "accent", "syllable", "how to say").any { text.contains(it) } ->
                TutorIntent.PRONUNCIATION
            listOf("ask politely", "question builder", "how to ask", "make a question", "polite request").any { text.contains(it) } ->
                TutorIntent.QUESTIONS
            listOf("roleplay", "practice speaking", "interview practice", "simulate", "conversation practice").any { text.contains(it) } ->
                TutorIntent.SPEAKING
            listOf("grammar", "tense", "verb", "present perfect", "preposition", "article", "why is this wrong").any { text.contains(it) } ->
                TutorIntent.GRAMMAR
            listOf("vocab", "synonym", "idiom", "slang", "word choice", "what does this word mean").any { text.contains(it) } ->
                TutorIntent.VOCABULARY
            listOf("improve my sentence", "rewrite", "check my sentence", "fix my", "proofread", "email").any { text.contains(it) } ->
                TutorIntent.WRITING
            else -> TutorIntent.UNCLEAR
        }
    }

    fun fallbackFor(situation: TutorFallbackSituation): TutorFallbackGuidance = when (situation) {
        TutorFallbackSituation.NO_INTERNET -> TutorFallbackGuidance(
            title = "You're offline",
            message = "Local practice, saved flashcards, and the Spoken Guide still work without internet.",
            suggestedAction = "Try offline exercises"
        )
        TutorFallbackSituation.PROVIDER_UNAVAILABLE -> TutorFallbackGuidance(
            title = "Cloud tutor temporarily unavailable",
            message = "We couldn't reach the cloud service right now. Showing local rule-based guidance instead.",
            suggestedAction = "Use local coach"
        )
        TutorFallbackSituation.REQUEST_TIMEOUT -> TutorFallbackGuidance(
            title = "Request timed out",
            message = "The reply took too long. Retry once or continue with a local practice drill.",
            suggestedAction = "Retry reply"
        )
        TutorFallbackSituation.UNSUPPORTED_LANGUAGE -> TutorFallbackGuidance(
            title = "Language not yet supported",
            message = "AI Tutor supports 7 coaching languages and Translate supports 16 languages plus Auto-Detect.",
            suggestedAction = "Switch language"
        )
        TutorFallbackSituation.UNCLEAR_SENTENCE -> TutorFallbackGuidance(
            title = "A little more context helps",
            message = "Add who you're speaking to or the full sentence so we can give a more natural suggestion.",
            suggestedAction = "Add context"
        )
        TutorFallbackSituation.EVALUATION_UNAVAILABLE -> TutorFallbackGuidance(
            title = "Attempt saved locally",
            message = "Cloud evaluation is unavailable right now. Your turn is saved locally without claiming it was graded.",
            suggestedAction = "Try later"
        )
        TutorFallbackSituation.VOICE_UNAVAILABLE -> TutorFallbackGuidance(
            title = "Voice service unavailable",
            message = "You can keep typing your answer and use on-device speech playback where supported.",
            suggestedAction = "Continue with text"
        )
    }
}
