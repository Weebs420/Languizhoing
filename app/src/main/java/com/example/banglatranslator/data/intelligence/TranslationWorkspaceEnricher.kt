package com.example.banglatranslator.data.intelligence

import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.model.intelligence.GuideReferenceLink
import com.example.banglatranslator.model.intelligence.TranslationConfidenceAssessment
import com.example.banglatranslator.model.intelligence.TranslationConfidenceLevel
import com.example.banglatranslator.model.intelligence.TranslationLearningContext
import com.example.banglatranslator.model.tutor.LearningEvidence

data class RegisterAlternative(
    val tone: Tone,
    val label: String,
    val sentence: String
)

data class ContextualExpression(
    val phrase: String,
    val registerLabel: String,
    val banglaMeaning: String
)

data class KeyWordSpotlight(
    val word: String,
    val meaning: String,
    val banglaHint: String,
    val usageNote: String
)

data class MiniDialogueLine(
    val speaker: String,
    val line: String
)

data class TranslationWorkspaceInsight(
    val sourceText: String,
    val naturalTranslation: String,
    val alternatives: List<RegisterAlternative>,
    val keyWord: KeyWordSpotlight,
    val contextualExpressions: List<ContextualExpression>,
    val miniDialogue: List<MiniDialogueLine>,
    val challengePrompt: String,
    val challengeHint: String,
    val challengeSample: String,
    val acceptedKeywords: List<String>,
    val confidence: TranslationConfidenceAssessment,
    val guideReference: GuideReferenceLink? = null,
    val needsAudienceCheck: Boolean = false
)

enum class TranslationAudience(val label: String) {
    FRIEND("Friend"),
    TEACHER("Teacher"),
    MANAGER("Manager"),
    CUSTOMER("Customer"),
    OTHER("Someone else")
}

enum class TranslationFeedbackReason(val id: String, val label: String) {
    INCORRECT_MEANING("incorrect_meaning", "Incorrect meaning"),
    UNNATURAL_EXPRESSION("unnatural", "Unnatural expression"),
    WRONG_TONE("wrong_tone", "Wrong tone"),
    MISSING_CULTURAL_CONTEXT("cultural_context", "Missing cultural context"),
    INCORRECT_REGIONAL("regional", "Incorrect regional expression")
}

data class ChallengeEvaluation(
    val passed: Boolean,
    val title: String,
    val explanation: String,
    val suggestion: String,
    val evidence: LearningEvidence
)

/**
 * Local, deterministic enrichment engine turning any translated sentence into a complete
 * multi-step learning experience (alternatives, key-word spotlight, 3 contextual expressions,
 * mini-conversation, and an independent response challenge) with zero extra API latency.
 *
 * Honesty & privacy invariants:
 * - Zero raw learner input is logged or persisted in analytics.
 * - Guided/hinted challenge responses never count as independent evidence.
 */
object TranslationWorkspaceEnricher {

    private data class PatternEntry(
        val matchTokens: List<String>,
        val alternatives: List<RegisterAlternative>,
        val keyWord: KeyWordSpotlight,
        val expressions: List<ContextualExpression>,
        val dialogue: List<MiniDialogueLine>,
        val challengePrompt: String,
        val challengeHint: String,
        val challengeSample: String,
        val acceptedKeywords: List<String>
    )

    private val curatedPatterns = listOf(
        PatternEntry(
            matchTokens = listOf("grateful", "thankful", "কৃতজ্ঞ"),
            alternatives = listOf(
                RegisterAlternative(Tone.FORMAL, "Formal", "I am sincerely grateful for your assistance."),
                RegisterAlternative(Tone.NEUTRAL, "Neutral", "I really appreciate your help."),
                RegisterAlternative(Tone.CASUAL, "Casual", "Thanks a lot for helping me out!")
            ),
            keyWord = KeyWordSpotlight(
                word = "grateful",
                meaning = "Feeling warm thanks because someone helped you or did something kind.",
                banglaHint = "কৃতজ্ঞ, ধন্যবাদ অনুভব করা",
                usageNote = "Common pattern: grateful for + noun (\"grateful for your help\") or grateful to + person."
            ),
            expressions = listOf(
                ContextualExpression("I really appreciate your help.", "Neutral · Everyday", "আমি আপনার সাহায্য সত্যিই প্রশংসা করি।"),
                ContextualExpression("I'm truly grateful for your support.", "Formal · Workplace", "আপনার সমর্থনের জন্য আমি আন্তরিকভাবে কৃতজ্ঞ।"),
                ContextualExpression("Thanks a ton for being there.", "Casual · Friends", "পাশে থাকার জন্য অনেক ধন্যবাদ।")
            ),
            dialogue = listOf(
                MiniDialogueLine("You", "I'm grateful for your help with the slides today."),
                MiniDialogueLine("Colleague", "Anytime! Let me know if you need another quick review.")
            ),
            challengePrompt = "Write your own sentence using \"grateful\" (or \"appreciate\") to thank someone at university or work.",
            challengeHint = "Start with \"I'm grateful for...\" and mention one specific action (e.g., feedback, time, support).",
            challengeSample = "I'm grateful for your honest feedback on my presentation.",
            acceptedKeywords = listOf("grateful", "appreciate", "thankful", "thank")
        ),
        PatternEntry(
            matchTokens = listOf("agree", "একমত"),
            alternatives = listOf(
                RegisterAlternative(Tone.FORMAL, "Formal", "I completely agree with your perspective."),
                RegisterAlternative(Tone.NEUTRAL, "Neutral", "I agree with you on that point."),
                RegisterAlternative(Tone.CASUAL, "Casual", "Totally! That makes sense to me.")
            ),
            keyWord = KeyWordSpotlight(
                word = "agree",
                meaning = "To share the same opinion as someone else.",
                banglaHint = "একমত হওয়া",
                usageNote = "Say \"I agree\" (not \"I am agree\") because \"agree\" is already a verb."
            ),
            expressions = listOf(
                ContextualExpression("I agree with your point.", "Neutral · Clear", "আমি আপনার কথার সাথে একমত।"),
                ContextualExpression("That's a very fair point.", "Formal · Polite", "এটা খুব যুক্তিসংগত একটি কথা।"),
                RegisterAwareExpression("I'm with you on that.", "Casual · Team", "এই বিষয়ে আমি তোমার সাথেই আছি।")
            ),
            dialogue = listOf(
                MiniDialogueLine("Teammate", "Should we keep the summary short so it's easier to read?"),
                MiniDialogueLine("You", "I agree with you. A shorter summary will be much clearer.")
            ),
            challengePrompt = "Write one sentence using \"agree\" without using \"am\" before it.",
            challengeHint = "Try: \"I agree that...\" or \"I agree with...\"",
            challengeSample = "I agree that we should practice before the meeting.",
            acceptedKeywords = listOf("agree", "makes sense", "fair point")
        ),
        PatternEntry(
            matchTokens = listOf("delay", "late", "দেরি"),
            alternatives = listOf(
                RegisterAlternative(Tone.FORMAL, "Formal", "I apologize for the delay and expect to share an update shortly."),
                RegisterAlternative(Tone.NEUTRAL, "Neutral", "Sorry for the delay—I'll send the update by Friday."),
                RegisterAlternative(Tone.CASUAL, "Casual", "Sorry I'm running a bit late with this!")
            ),
            keyWord = KeyWordSpotlight(
                word = "delay",
                meaning = "A situation where something happens later than originally planned.",
                banglaHint = "বিলম্ব, দেরি হওয়া",
                usageNote = "Pair an apology or acknowledgement with a clear next timeline."
            ),
            expressions = listOf(
                ContextualExpression("I apologize for the delay.", "Formal · Email", "বিলম্বের জন্য আমি দুঃখিত।"),
                ContextualExpression("Thanks for your patience while we wrap this up.", "Neutral · Work", "শেষ করা পর্যন্ত ধৈর্য ধরার জন্য ধন্যবাদ।"),
                ContextualExpression("I'll keep you posted on the timing.", "Neutral · Team", "সময় সম্পর্কে আমি আপনাকে জানিয়ে রাখব।")
            ),
            dialogue = listOf(
                MiniDialogueLine("Manager", "Any update on the draft report?"),
                MiniDialogueLine("You", "I understand your concern about the delay. I'll share it by 4 PM today.")
            ),
            challengePrompt = "Write a brief sentence acknowledging a delay and giving a specific time for your update.",
            challengeHint = "Try: \"Sorry for the delay. I will send... by [day/time].\"",
            challengeSample = "Sorry for the delay. I will share the updated file by tomorrow morning.",
            acceptedKeywords = listOf("delay", "late", "by", "tomorrow", "today", "friday", "update")
        ),
        PatternEntry(
            matchTokens = listOf("sorry", "apologize", "দুঃখিত"),
            alternatives = listOf(
                RegisterAlternative(Tone.FORMAL, "Formal", "I sincerely apologize for the inconvenience."),
                RegisterAlternative(Tone.NEUTRAL, "Neutral", "I'm sorry for the mix-up—let's fix it now."),
                RegisterAlternative(Tone.CASUAL, "Casual", "My bad! I didn't mean to hold you up.")
            ),
            keyWord = KeyWordSpotlight(
                word = "apologize",
                meaning = "To express regret for a mistake or inconvenience clearly and respectfully.",
                banglaHint = "ক্ষমা চাওয়া, দুঃখ প্রকাশ করা",
                usageNote = "Use \"apologize for + noun/-ing\" (e.g., \"apologize for missing the call\")."
            ),
            expressions = listOf(
                ContextualExpression("I apologize for the inconvenience.", "Formal · Service", "অসুবিধার জন্য আমি আন্তরিকভাবে দুঃখিত।"),
                ContextualExpression("That was my mistake.", "Neutral · Accountable", "এটা আমারই ভুল ছিল।"),
                ContextualExpression("I'm really sorry you waited.", "Everyday · Warm", "আপনাকে অপেক্ষা করতে হওয়ায় আমি সত্যিই দুঃখিত।")
            ),
            dialogue = listOf(
                MiniDialogueLine("You", "I'm really sorry for missing your call earlier."),
                MiniDialogueLine("Friend", "No worries at all. Let's catch up now if you're free.")
            ),
            challengePrompt = "Write a polite apology stating clearly what happened and one next step.",
            challengeHint = "Try: \"I'm sorry for... Next time I'll...\" or \"Can we...\"",
            challengeSample = "I'm sorry for replying late. I'll send the notes before tonight.",
            acceptedKeywords = listOf("sorry", "apologize", "mistake", "pardon")
        ),
        PatternEntry(
            matchTokens = listOf("clarify", "explain", "mean", "বুঝতে", "স্পষ্ট"),
            alternatives = listOf(
                RegisterAlternative(Tone.FORMAL, "Formal", "Could you please clarify what you meant by that point?"),
                RegisterAlternative(Tone.NEUTRAL, "Neutral", "Could you explain that part one more time?"),
                RegisterAlternative(Tone.CASUAL, "Casual", "Wait—what do you mean by that?")
            ),
            keyWord = KeyWordSpotlight(
                word = "clarify",
                meaning = "To make a point easier to understand by explaining or checking details.",
                banglaHint = "স্পষ্ট করা, পরিষ্কারভাবে বোঝানো",
                usageNote = "Polite workplace starter: \"Could you clarify...?\" sounds calm and professional."
            ),
            expressions = listOf(
                ContextualExpression("Could you clarify the deadline?", "Formal · Work", "সময়সীমাটা কি একটু পরিষ্কার করে বলবেন?"),
                ContextualExpression("Just to make sure I understood correctly...", "Neutral · Check", "আমি ঠিকমতো বুঝেছি কি না নিশ্চিত হতে চাই..."),
                ContextualExpression("Could you give a quick example?", "Neutral · Campus", "একটা ছোট উদাহরণ দিতে পারবেন?")
            ),
            dialogue = listOf(
                MiniDialogueLine("Professor", "Focus your essay on the root cause rather than symptoms."),
                MiniDialogueLine("You", "Could you clarify what counts as a root cause here?")
            ),
            challengePrompt = "Write a polite question asking someone to clarify a point or instruction.",
            challengeHint = "Start with \"Could you clarify...\" or \"Just to make sure I understood...\"",
            challengeSample = "Could you clarify which sections we need to submit on Monday?",
            acceptedKeywords = listOf("clarify", "mean", "explain", "example", "understood", "?")
        ),
        PatternEntry(
            matchTokens = listOf("talk to you later", "পরে কথা"),
            alternatives = listOf(
                RegisterAlternative(Tone.FORMAL, "Formal", "I look forward to speaking with you later today."),
                RegisterAlternative(Tone.NEUTRAL, "Neutral", "I'll talk to you later."),
                RegisterAlternative(Tone.CASUAL, "Casual", "Catch you later!")
            ),
            keyWord = KeyWordSpotlight(
                word = "look forward to",
                meaning = "To feel pleased or ready about something happening soon.",
                banglaHint = "অপেক্ষায় থাকা, আগ্রহ নিয়ে অপেক্ষা করা",
                usageNote = "Always follow with a noun or -ing verb (\"look forward to speaking\", not \"to speak\")."
            ),
            expressions = listOf(
                ContextualExpression("I look forward to speaking with you.", "Formal · Professional", "আপনার সাথে কথা বলার অপেক্ষায় রইলাম।"),
                ContextualExpression("Let's catch up soon.", "Casual · Friendly", "শিগগিরই আবার কথা বলব।"),
                ContextualExpression("I'll follow up with you later today.", "Neutral · Work", "আজ পরে আমি আপনার সাথে যোগাযোগ করব।")
            ),
            dialogue = listOf(
                MiniDialogueLine("You", "I'm heading into a class now—I'll talk to you later."),
                MiniDialogueLine("Friend", "Sounds good! Text me when you're free.")
            ),
            challengePrompt = "Write your own closing sentence to tell someone you will continue the conversation later.",
            challengeHint = "Try \"I'll follow up...\" or \"I look forward to speaking...\"",
            challengeSample = "I'll follow up with you later this evening after class.",
            acceptedKeywords = listOf("later", "follow up", "catch up", "speak", "talk", "forward")
        )
    )

    private fun RegisterAwareExpression(phrase: String, registerLabel: String, banglaMeaning: String) =
        ContextualExpression(phrase = phrase, registerLabel = registerLabel, banglaMeaning = banglaMeaning)

    fun enrich(sourceText: String, naturalTranslation: String, tone: Tone): TranslationWorkspaceInsight {
        val combinedLower = "${sourceText.trim().lowercase()} ${naturalTranslation.trim().lowercase()}"
        val matched = curatedPatterns.firstOrNull { pattern ->
            pattern.matchTokens.any { token -> combinedLower.contains(token.lowercase()) }
        }
        val confidence = assessConfidence(sourceText = sourceText, naturalTranslation = naturalTranslation, tone = tone)
        val guideReference = detectGuideReference(sourceText = sourceText, naturalTranslation = naturalTranslation)
        val needsAudienceCheck = detectNeedsAudienceCheck(sourceText = sourceText, naturalTranslation = naturalTranslation)
        if (matched != null) {
            return TranslationWorkspaceInsight(
                sourceText = sourceText.trim(),
                naturalTranslation = naturalTranslation.trim(),
                alternatives = matched.alternatives,
                keyWord = matched.keyWord,
                contextualExpressions = matched.expressions,
                miniDialogue = matched.dialogue,
                challengePrompt = matched.challengePrompt,
                challengeHint = matched.challengeHint,
                challengeSample = matched.challengeSample,
                acceptedKeywords = matched.acceptedKeywords,
                confidence = confidence,
                guideReference = guideReference,
                needsAudienceCheck = needsAudienceCheck
            )
        }

        val cleanTranslation = naturalTranslation.trim()
        val keyToken = extractKeyWord(cleanTranslation)
        val formalAlt = when {
            tone == Tone.FORMAL -> cleanTranslation
            else -> "Please note: ${cleanTranslation.replaceFirstChar { it.lowercase() }}"
        }
        val casualAlt = when {
            tone == Tone.CASUAL -> cleanTranslation
            else -> cleanTranslation.replace("I apologize", "Sorry").replace("I would like to", "I'd like to").replace("assistance", "help")
        }

        return TranslationWorkspaceInsight(
            sourceText = sourceText.trim(),
            naturalTranslation = cleanTranslation,
            alternatives = listOf(
                RegisterAlternative(Tone.FORMAL, "Formal", formalAlt),
                RegisterAlternative(Tone.NEUTRAL, "Neutral", cleanTranslation),
                RegisterAlternative(Tone.CASUAL, "Casual", casualAlt)
            ),
            keyWord = KeyWordSpotlight(
                word = keyToken,
                meaning = "Core expression in this sentence—pay attention to the words right before and after it.",
                banglaHint = "মূল শব্দবন্ধ",
                usageNote = "Try keeping \"$keyToken\" inside a full phrase rather than memorizing it alone."
            ),
            contextualExpressions = listOf(
                ContextualExpression("In other words, ${cleanTranslation.replaceFirstChar { it.lowercase() }}", "Neutral · Clarify", "অন্যভাবে বলতে গেলে..."),
                ContextualExpression("Could I share a quick update?", "Formal · Workplace", "আমি কি একটি ছোট আপডেট দিতে পারি?"),
                ContextualExpression("Just to double-check, did that make sense?", "Everyday · Check", "নিশ্চিত হতে চাই, কথাটি কি স্পষ্ট হয়েছে?")
            ),
            miniDialogue = listOf(
                MiniDialogueLine("You", cleanTranslation),
                MiniDialogueLine("Listener", "Thanks for explaining that clearly. What would you like to do next?")
            ),
            challengePrompt = "Write a new sentence of your own using \"$keyToken\" in a different situation.",
            challengeHint = "Start with a clear subject (\"I\", \"We\", \"My team\") and include \"$keyToken\".",
            challengeSample = "In my next class, I plan to use \"$keyToken\" naturally.",
            acceptedKeywords = listOf(keyToken.lowercase()),
            confidence = confidence,
            guideReference = guideReference,
            needsAudienceCheck = needsAudienceCheck
        )
    }

    /**
     * Only asks "Who are you speaking to?" when wording genuinely shifts by audience.
     * Straightforward statements return false so learners aren't interrupted unnecessarily.
     */
    fun detectNeedsAudienceCheck(sourceText: String, naturalTranslation: String): Boolean {
        val lower = "${sourceText.trim().lowercase()} ${naturalTranslation.trim().lowercase()}"
        val contextSensitive = listOf(
            "need your help",
            "সাহায্য দরকার",
            "help me",
            "send it",
            "call me",
            "come here",
            "wait a minute",
            "একটু দাঁড়াও",
            "i want to talk"
        )
        return contextSensitive.any { lower.contains(it) }
    }

    /**
     * Builds the structured in-memory handoff contract sent when the learner chooses
     * to practice a translated sentence inside the AI Tutor.
     */
    fun buildLearningContext(
        sourceText: String,
        translatedText: String,
        sourceLanguage: String,
        targetLanguage: String,
        selectedTone: Tone,
        learningIntent: String = "understand_and_practice"
    ): TranslationLearningContext {
        val guideRef = detectGuideReference(sourceText, translatedText)
        return TranslationLearningContext(
            sourceText = sourceText.trim(),
            translatedText = translatedText.trim(),
            sourceLanguage = sourceLanguage,
            targetLanguage = targetLanguage,
            selectedTone = selectedTone.name.lowercase(),
            detectedContext = guideRef?.title,
            learningIntent = learningIntent
        )
    }

    /**
     * Acknowledges translation uncertainty honestly without fabricating numeric percentages.
     */
    fun assessConfidence(
        sourceText: String,
        naturalTranslation: String,
        tone: Tone
    ): TranslationConfidenceAssessment {
        val source = sourceText.trim()
        val lower = source.lowercase()
        val wordCount = source.split(Regex("\\s+")).filter { it.isNotBlank() }.size
        val hasBangla = source.any { it in '\u0980'..'\u09FF' }
        val hasLatin = source.any { it in 'a'..'z' || it in 'A'..'Z' }
        val hasMixedScript = hasBangla && hasLatin
        val hasRegionalCues = listOf("ক্যান", "হুনেন", "খাইছো", "খাইসেন", "আইচ্ছা", "বাপজান", "মামা", "ভাইজান", "অহন", "কই").any { source.contains(it) }
        val hasPronounAmbiguity = listOf("ওটা", "সেটা", "এটা", "ইট", "this", "that", "it").any { lower.split(Regex("\\s+")).contains(it) } && wordCount <= 4
        val hasMultipleHonorifics = (source.contains("আপনি") || source.contains("তুমি") || source.contains("তুই")) ||
            lower.contains("you")
        val hasIdiomOrPoliteNuance = listOf("কৃতজ্ঞ", "দয়া করে", "অসুবিধা", "মাফ", "ব্যাপার না", "issue", "mind", "grateful").any {
            lower.contains(it) || naturalTranslation.lowercase().contains(it)
        }

        val limitations = buildList {
            if (wordCount <= 2) add("Very short phrase — extra context can shift the meaning.")
            if (hasMixedScript) add("Mixed Bangla and English script detected — verify intended tone.")
            if (hasRegionalCues) add("Contains regional or colloquial Bangla phrasing with multiple standard equivalents.")
            if (hasPronounAmbiguity) add("Unclear reference word (\"this\" / \"it\") — meaning depends on what you point to.")
            if (hasMultipleHonorifics && !hasBangla) add("English \"you\" maps to আপনি, তুমি, or তুই in Bangla depending on relationship.")
            if (hasIdiomOrPoliteNuance) add("Multiple natural translations exist across formal and casual registers.")
        }

        val level = when {
            wordCount <= 2 || hasMixedScript || hasRegionalCues || hasPronounAmbiguity -> TranslationConfidenceLevel.NEEDS_CONTEXT
            limitations.isNotEmpty() -> TranslationConfidenceLevel.MODERATE
            else -> TranslationConfidenceLevel.HIGH
        }

        val summary = when (level) {
            TranslationConfidenceLevel.NEEDS_CONTEXT ->
                "Adding who you are speaking to or a full sentence can sharpen this ${tone.name.lowercase()} translation."
            TranslationConfidenceLevel.MODERATE ->
                "Natural wording can vary by politeness and situation — check the alternatives below."
            TranslationConfidenceLevel.HIGH ->
                "Direct ${tone.name.lowercase()} phrasing with low ambiguity for everyday use."
        }

        return TranslationConfidenceAssessment(
            level = level,
            summary = summary,
            limitations = limitations
        )
    }

    /**
     * Connects honorific, dialect, or Sadhu/Cholito cues directly to the Spoken & Grammar Guide.
     */
    fun detectGuideReference(
        sourceText: String,
        naturalTranslation: String
    ): GuideReferenceLink? {
        val combined = "$sourceText $naturalTranslation"
        return when {
            sourceText.contains("আপনি") || sourceText.contains("আপনার") -> GuideReferenceLink(
                badge = "Honorific · আপনি",
                title = "Respectful formal address (আপনি)",
                detail = "Best for elders, professors, managers, and strangers. Compare with তুমি and তুই in the Guide.",
                suggestedFilter = "Honorifics (আপনি/তুমি/তুই)"
            )
            sourceText.contains("তুমি") || sourceText.contains("তোমার") -> GuideReferenceLink(
                badge = "Honorific · তুমি",
                title = "Warm familiar address (তুমি)",
                detail = "Natural with peers, classmates, and close family. See how verb endings shift in the Guide.",
                suggestedFilter = "Honorifics (আপনি/তুমি/তুই)"
            )
            sourceText.contains("তুই") || sourceText.contains("তোর") -> GuideReferenceLink(
                badge = "Honorific · তুই",
                title = "Very intimate or casual address (তুই)",
                detail = "Only for closest friends or younger siblings — can feel disrespectful in formal settings.",
                suggestedFilter = "Honorifics (আপনি/তুমি/তুই)"
            )
            listOf("করিয়া", "যাইতে", "হইবে", "তাহার").any { combined.contains(it) } -> GuideReferenceLink(
                badge = "Register · Sadhu",
                title = "Literary Sadhu form detected",
                detail = "Spoken Bangla uses Cholito forms instead of Sadhu verb endings. Compare side-by-side in the Guide.",
                suggestedFilter = "Sadhu vs Cholito"
            )
            listOf("দাদা", "জল", "রোজ", "খাইছো", "ক্যান", "অহন").any { sourceText.contains(it) } -> GuideReferenceLink(
                badge = "Dialect · Regional",
                title = "Regional vocabulary nuance",
                detail = "Word choice differs between Dhaka, Kolkata, and regional spoken Bangla.",
                suggestedFilter = "Dhaka vs Kolkata"
            )
            else -> null
        }
    }

    /**
     * Evaluates the learner's independent challenge response deterministically.
     * Hinted attempts are ALWAYS marked [LearningEvidence.HINTED], never independent.
     */
    fun evaluateChallenge(
        insight: TranslationWorkspaceInsight,
        learnerSentence: String,
        hintUsed: Boolean
    ): ChallengeEvaluation {
        val clean = learnerSentence.trim()
        val lower = clean.lowercase()
        val words = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
        val evidence = if (hintUsed) LearningEvidence.HINTED else LearningEvidence.INDEPENDENT

        val copiedOriginal = clean.equals(insight.naturalTranslation.trim(), ignoreCase = true)
        val hasTarget = insight.acceptedKeywords.any { lower.contains(it.lowercase()) }
        val hasAgreeGrammarSlip = lower.contains("i am agree") || lower.contains("i'm agree")
        val hasLookForwardSlip = lower.contains("look forward to speak") || lower.contains("look forward to meet")

        val passed = words.size >= 4 && hasTarget && !copiedOriginal && !hasAgreeGrammarSlip && !hasLookForwardSlip

        val title = when {
            copiedOriginal -> "Try your own example"
            hasAgreeGrammarSlip -> "Small grammar tweak needed"
            hasLookForwardSlip -> "Check the verb form after \"to\""
            passed && !hintUsed -> "Independent sentence verified"
            passed && hintUsed -> "Good guided practice"
            !hasTarget -> "Include the target expression"
            else -> "Add a bit more detail"
        }

        val explanation = when {
            copiedOriginal -> "This matches the translated sentence word for word. Change the situation or subject to practice building your own English."
            hasAgreeGrammarSlip -> "Use \"I agree\" instead of \"I am agree\" because \"agree\" is already a verb."
            hasLookForwardSlip -> "After \"look forward to\", use the -ing form (e.g., \"speaking\" or \"meeting\")."
            passed && !hintUsed -> "You formed a new sentence using the target expression without a hint, so it counts as independent evidence."
            passed && hintUsed -> "You built a clear new sentence! Because you viewed a hint first, this turn is saved as Guided practice."
            !hasTarget -> "Try using \"${insight.keyWord.word}\" (or a close alternative) in your sentence."
            else -> "Write a complete sentence of at least 4 words so the meaning is clear."
        }

        return ChallengeEvaluation(
            passed = passed,
            title = title,
            explanation = explanation,
            suggestion = insight.challengeSample,
            evidence = evidence
        )
    }

    private fun extractKeyWord(sentence: String): String {
        val stopWords = setOf(
            "the", "and", "for", "with", "that", "this", "from", "your", "you", "have",
            "are", "was", "were", "will", "would", "could", "should", "about", "into",
            "very", "just", "here", "there", "what", "when", "where", "been", "they"
        )
        return sentence
            .replace(Regex("[^A-Za-z\\s'-]"), " ")
            .split(Regex("\\s+"))
            .map { it.trim('\'', '-') }
            .filter { it.length >= 4 && it.lowercase() !in stopWords }
            .maxByOrNull { it.length }
            ?: "message"
    }
}
