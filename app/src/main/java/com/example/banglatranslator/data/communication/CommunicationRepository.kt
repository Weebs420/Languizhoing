package com.example.banglatranslator.data.communication

import android.content.Context
import android.content.SharedPreferences
import com.example.banglatranslator.data.ProductLifecycleRepository
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.model.communication.CommunicationCategory
import com.example.banglatranslator.model.communication.CommunicationDimension
import com.example.banglatranslator.model.communication.CommunicationFeedback
import com.example.banglatranslator.model.communication.CommunicationScenario
import com.example.banglatranslator.model.communication.CommunicationSummarySnapshot
import com.example.banglatranslator.model.communication.CommunicationTurnPrompt
import com.example.banglatranslator.model.communication.DimensionEvaluation
import com.example.banglatranslator.model.communication.DimensionStatus
import com.example.banglatranslator.model.communication.EmpathyChoiceOption
import com.example.banglatranslator.model.communication.KeyPhraseTakeaway
import com.example.banglatranslator.model.communication.ScenarioProgressRecord
import com.example.banglatranslator.model.tutor.LearningEvidence
import com.example.banglatranslator.model.tutor.ObjectiveProgressState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

/**
 * Curated practical communication scenario catalog, deterministic local 8-dimension evaluator,
 * and privacy-safe progress store.
 *
 * Privacy & fairness invariants:
 * - Never persists raw learner replies or prompts in SharedPreferences.
 * - Never claims emotion detection, personality labels, or CEFR fluency.
 * - Hinted/guided answers NEVER promote a scenario to PROVISIONALLY_DEMONSTRATED.
 */
object CommunicationRepository {

    private const val PREFS_NAME = "bhasha_active_comm_prefs"
    private const val KEY_PROGRESS_JSON = "scenario_progress_json"
    private const val MIN_INDEPENDENT_TURNS_FOR_DEMO = 2

    private var prefs: SharedPreferences? = null

    private val _progressMap = MutableStateFlow<Map<String, ScenarioProgressRecord>>(emptyMap())
    val progressMap: StateFlow<Map<String, ScenarioProgressRecord>> = _progressMap.asStateFlow()

    private val _summary = MutableStateFlow(CommunicationSummarySnapshot())
    val summary: StateFlow<CommunicationSummarySnapshot> = _summary.asStateFlow()

    val scenarios: List<CommunicationScenario> = listOf(
        CommunicationScenario(
            id = "empathy_friend_exam",
            title = "Friend failed an important exam",
            subtitle = "Acknowledge disappointment before offering advice.",
            category = CommunicationCategory.EMPATHY,
            tone = Tone.CASUAL,
            skillFocus = "Empathy & Open Questions",
            frameworkLevelLabel = "Empathy & Listening",
            estimatedMinutes = 3,
            turns = listOf(
                CommunicationTurnPrompt(
                    turnNumber = 1,
                    speakerName = "Rafiq",
                    speakerLine = "I studied so hard, but I still failed. I feel terrible.",
                    goalHint = "Acknowledge how disappointing this feels, then invite them to talk.",
                    guidedHintText = "Start with \"That sounds really disappointing...\" and ask an open question like \"Do you want to tell me what happened?\"",
                    sampleStrongResponse = "That sounds really disappointing, especially after how hard you studied. Do you want to tell me what happened?",
                    empathyChoiceOptions = listOf(
                        EmpathyChoiceOption(
                            id = "a",
                            text = "Don't worry. Just study harder next time.",
                            isStrongest = false,
                            rationale = "Jumps to advice before acknowledging the speaker's disappointment."
                        ),
                        EmpathyChoiceOption(
                            id = "b",
                            text = "That sounds really disappointing. Do you want to tell me what happened?",
                            isStrongest = true,
                            rationale = "Validates the feeling first and leaves room for the speaker to share."
                        ),
                        EmpathyChoiceOption(
                            id = "c",
                            text = "I also failed once. Let me tell you my story.",
                            isStrongest = false,
                            rationale = "Shifts attention away from your friend to your own story."
                        )
                    ),
                    reflectionCheckQuestion = "Did you acknowledge their feeling before giving advice?",
                    followUpProbe = "If Rafiq says \"I froze on the last two sections,\" what open question would you ask next?",
                    expectedKeywords = listOf("disappointing", "sorry", "hard", "tough", "tell me", "what happened", "feel"),
                    acknowledgementKeywords = listOf("disappointing", "sorry", "tough", "hard", "sounds"),
                    actionKeywords = listOf("want to", "tell me", "what happened", "talk", "here for you", "?")
                ),
                CommunicationTurnPrompt(
                    turnNumber = 2,
                    speakerName = "Rafiq",
                    speakerLine = "I ran out of time and panicked on the writing part.",
                    goalHint = "Paraphrase what you heard and ask how they'd like to be supported.",
                    guidedHintText = "Try reflecting briefly: \"So time pressure threw you off on the writing section. What would help you most right now?\"",
                    sampleStrongResponse = "So the time pressure really threw you off on the writing part. Would you rather just vent right now or look at a plan later?",
                    reflectionCheckQuestion = "Did your reply reflect their actual words without judging?",
                    followUpProbe = "How could you check in with them again next week?",
                    expectedKeywords = listOf("time", "writing", "pressure", "plan", "vent", "help", "support", "sounds like"),
                    acknowledgementKeywords = listOf("sounds like", "so", "time", "pressure", "understand", "makes sense"),
                    actionKeywords = listOf("would you", "help", "later", "together", "?")
                )
            ),
            keyPhrases = listOf(
                KeyPhraseTakeaway(
                    phrase = "That sounds really disappointing.",
                    banglaMeaning = "এটা সত্যিই খুব হতাশাজনক শোনাচ্ছে।",
                    exampleUsage = "That sounds really disappointing after all your effort."
                ),
                KeyPhraseTakeaway(
                    phrase = "Do you want to tell me what happened?",
                    banglaMeaning = "কী হয়েছিল আমাকে বলতে চাও?",
                    exampleUsage = "Whenever you're ready, do you want to tell me what happened?"
                )
            )
        ),
        CommunicationScenario(
            id = "work_manager_delay",
            title = "Manager asks about project delay",
            subtitle = "Acknowledge concern clearly and commit to a concrete next step.",
            category = CommunicationCategory.WORKPLACE,
            tone = Tone.FORMAL,
            skillFocus = "Clarity & Concrete Action",
            frameworkLevelLabel = "Clarity & Action",
            estimatedMinutes = 4,
            turns = listOf(
                CommunicationTurnPrompt(
                    turnNumber = 1,
                    speakerName = "Manager",
                    speakerLine = "I'm concerned about the delay in your project.",
                    goalHint = "Acknowledge the concern and give a clear timeline or next step.",
                    guidedHintText = "Try: \"I understand your concern. I'm finishing the remaining tasks and expect to share them by Friday.\"",
                    sampleStrongResponse = "I understand your concern. I'm finishing the remaining tasks now and expect to send the update by Friday afternoon.",
                    reflectionCheckQuestion = "Did your reply include both acknowledgement and a specific timeframe?",
                    followUpProbe = "How would you respond if your manager asked what caused the delay?",
                    expectedKeywords = listOf("understand", "concern", "working", "finish", "complete", "by", "friday", "tomorrow", "update"),
                    acknowledgementKeywords = listOf("understand", "concern", "appreciate", "sorry", "hear"),
                    actionKeywords = listOf("by ", "tomorrow", "friday", "monday", "update", "expect", "send", "share", "plan", "today")
                ),
                CommunicationTurnPrompt(
                    turnNumber = 2,
                    speakerName = "Manager",
                    speakerLine = "What caused the slip, and do you need any help?",
                    goalHint = "State the cause neutrally without blaming and ask for specific support if needed.",
                    guidedHintText = "Try: \"The review took longer than planned. If you could approve the draft today, we can stay on track for Friday.\"",
                    sampleStrongResponse = "The data review took longer than expected. If you can check the draft summary by 3 PM today, I can keep Friday on schedule.",
                    reflectionCheckQuestion = "Was your explanation factual, brief, and solution-focused?",
                    followUpProbe = "What check-in message would you send once the draft is ready?",
                    expectedKeywords = listOf("review", "took longer", "unexpected", "blocked", "need", "approve", "check", "schedule", "track"),
                    acknowledgementKeywords = listOf("took longer", "expected", "honestly", "reason", "because"),
                    actionKeywords = listOf("if you", "could", "today", "schedule", "track", "next", "help", "check", "approve")
                )
            ),
            keyPhrases = listOf(
                KeyPhraseTakeaway(
                    phrase = "I understand your concern.",
                    banglaMeaning = "আমি আপনার উদ্বেগের বিষয়টি বুঝতে পারছি।",
                    exampleUsage = "I understand your concern about the delivery date."
                ),
                KeyPhraseTakeaway(
                    phrase = "I expect to share the update by Friday.",
                    banglaMeaning = "শুক্রবারের মধ্যে আমি আপডেটটি পাঠাতে পারব বলে আশা করছি।",
                    exampleUsage = "I expect to share the final draft by Friday afternoon."
                )
            )
        ),
        CommunicationScenario(
            id = "daily_customer_complaint",
            title = "Handling a customer complaint",
            subtitle = "Stay calm, paraphrase the problem, and offer a clear fix.",
            category = CommunicationCategory.WORKPLACE,
            tone = Tone.FORMAL,
            skillFocus = "Paraphrasing & Patience",
            frameworkLevelLabel = "Active Reflection",
            estimatedMinutes = 3,
            turns = listOf(
                CommunicationTurnPrompt(
                    turnNumber = 1,
                    speakerName = "Customer",
                    speakerLine = "I ordered this two days ago and received the wrong item!",
                    goalHint = "Reflect the mistake accurately and apologize sincerely without arguing.",
                    guidedHintText = "Try: \"I'm really sorry you received the wrong item. Let me check your order number and send the right one today.\"",
                    sampleStrongResponse = "I'm sorry you received the wrong item after waiting two days. If you share your order number, I'll arrange the replacement right away.",
                    reflectionCheckQuestion = "Did you paraphrase the issue before offering the solution?",
                    followUpProbe = "What if the customer says they need the item by tomorrow morning?",
                    expectedKeywords = listOf("sorry", "wrong item", "order", "replace", "check", "fix", "today", "right away"),
                    acknowledgementKeywords = listOf("sorry", "understand", "frustrating", "wrong item"),
                    actionKeywords = listOf("order", "check", "replace", "send", "arrange", "refund", "right away")
                ),
                CommunicationTurnPrompt(
                    turnNumber = 2,
                    speakerName = "Customer",
                    speakerLine = "Can you make sure this doesn't take another week?",
                    goalHint = "Give honest, clear timing and confirm how you will follow up.",
                    guidedHintText = "Try: \"I'll confirm express shipping today and send you the tracking link within an hour.\"",
                    sampleStrongResponse = "I'll confirm priority shipping today and send you the tracking link by email within the next hour.",
                    reflectionCheckQuestion = "Did you promise only what you can clearly follow through on?",
                    followUpProbe = "How would you close the call warmly?",
                    expectedKeywords = listOf("confirm", "shipping", "tracking", "email", "today", "hour", "update"),
                    acknowledgementKeywords = listOf("understand", "make sure", "fair", "definitely"),
                    actionKeywords = listOf("tracking", "send", "email", "today", "hour", "confirm", "update")
                )
            ),
            keyPhrases = listOf(
                KeyPhraseTakeaway(
                    phrase = "I'm sorry you received the wrong item.",
                    banglaMeaning = "আপনি ভুল পণ্য পাওয়ায় আমি আন্তরিকভাবে দুঃখিত।",
                    exampleUsage = "I'm sorry you received the wrong item—let's fix that now."
                ),
                KeyPhraseTakeaway(
                    phrase = "I'll send you the tracking link within an hour.",
                    banglaMeaning = "এক ঘণ্টার মধ্যে আমি আপনাকে ট্র্যাকিং লিংক পাঠিয়ে দেব।",
                    exampleUsage = "Once shipped, I'll send you the tracking link within an hour."
                )
            )
        ),
        CommunicationScenario(
            id = "empathy_parent_talk",
            title = "Talking with parents about career plans",
            subtitle = "Stay respectful, postpone quick reactions, and share your thinking.",
            category = CommunicationCategory.EMPATHY,
            tone = Tone.NEUTRAL,
            skillFocus = "Authenticity & Respect",
            frameworkLevelLabel = "Calm Response",
            estimatedMinutes = 3,
            turns = listOf(
                CommunicationTurnPrompt(
                    turnNumber = 1,
                    speakerName = "Parent",
                    speakerLine = "Why don't you choose a safer career path instead of design?",
                    goalHint = "Acknowledge their care for your future, then calmly explain your plan.",
                    guidedHintText = "Try: \"I know you want me to be secure. I've researched real job options in design—can I walk you through them?\"",
                    sampleStrongResponse = "I know you want me to have a secure future, and I appreciate that. Can I show you the career plan and job options I researched?",
                    reflectionCheckQuestion = "Did you stay respectful and curious instead of defensive?",
                    followUpProbe = "How would you answer if they worry about income stability?",
                    expectedKeywords = listOf("know", "care", "secure", "appreciate", "plan", "research", "show", "future"),
                    acknowledgementKeywords = listOf("know you", "want", "secure", "appreciate", "understand", "care"),
                    actionKeywords = listOf("can i show", "walk you", "plan", "research", "talk", "options", "?")
                )
            ),
            keyPhrases = listOf(
                KeyPhraseTakeaway(
                    phrase = "I know you want me to have a secure future.",
                    banglaMeaning = "আমি জানি আপনারা আমার নিরাপদ ভবিষ্যৎ চান।",
                    exampleUsage = "I know you want me to have a secure future, and I value that."
                ),
                KeyPhraseTakeaway(
                    phrase = "Can I walk you through my plan?",
                    banglaMeaning = "আমি কি আমার পরিকল্পনাটা আপনাদের বুঝিয়ে বলতে পারি?",
                    exampleUsage = "Before deciding, can I walk you through my plan?"
                )
            )
        ),
        CommunicationScenario(
            id = "interview_clarify_question",
            title = "Job interview follow-up question",
            subtitle = "Clarify the question cleanly and answer with structure.",
            category = CommunicationCategory.INTERVIEW,
            tone = Tone.FORMAL,
            skillFocus = "Probes & Structured Answers",
            frameworkLevelLabel = "Smart Questions",
            estimatedMinutes = 4,
            turns = listOf(
                CommunicationTurnPrompt(
                    turnNumber = 1,
                    speakerName = "Interviewer",
                    speakerLine = "Tell me about a time you handled a tough deadline on a team.",
                    goalHint = "Share situation, action you took, and clear outcome briefly.",
                    guidedHintText = "Try 3 short parts: what the deadline was, what you did to organize it, and the result.",
                    sampleStrongResponse = "In my last project, a client moved our launch up by three days. I split tasks with two teammates, checked progress twice a day, and we delivered on time.",
                    reflectionCheckQuestion = "Did your answer include a concrete action and outcome?",
                    followUpProbe = "What clarifying question could you ask the interviewer about this role?",
                    expectedKeywords = listOf("project", "deadline", "team", "split", "organized", "delivered", "on time", "result"),
                    acknowledgementKeywords = listOf("project", "time", "deadline", "last", "once"),
                    actionKeywords = listOf("split", "coordinated", "checked", "delivered", "finished", "on time", "result", "prioritized")
                ),
                CommunicationTurnPrompt(
                    turnNumber = 2,
                    speakerName = "Interviewer",
                    speakerLine = "What questions do you have for us?",
                    goalHint = "Ask an open, thoughtful question about priorities or collaboration.",
                    guidedHintText = "Try: \"What does success look like in the first 90 days for this role?\"",
                    sampleStrongResponse = "What would a strong first 90 days look like in this role, and how does the team prefer to share updates?",
                    reflectionCheckQuestion = "Was your question open-ended (starting with What/How) rather than yes/no?",
                    followUpProbe = "How would you thank the interviewer at the end?",
                    expectedKeywords = listOf("what", "how", "90 days", "success", "team", "role", "feedback", "priority"),
                    acknowledgementKeywords = listOf("thank", "appreciate", "wonder", "like to"),
                    actionKeywords = listOf("what", "how", "?")
                )
            ),
            keyPhrases = listOf(
                KeyPhraseTakeaway(
                    phrase = "What does success look like in the first 90 days?",
                    banglaMeaning = "প্রথম ৯০ দিনে এই পদে সফলতা বলতে কী বোঝায়?",
                    exampleUsage = "What does success look like in the first 90 days for this role?"
                )
            )
        ),
        CommunicationScenario(
            id = "daily_apology_misunderstanding",
            title = "Apologizing after a misunderstanding",
            subtitle = "Own your part clearly and check shared understanding.",
            category = CommunicationCategory.DAILY,
            tone = Tone.CASUAL,
            skillFocus = "Reflection & Repair",
            frameworkLevelLabel = "Clear Repair",
            estimatedMinutes = 3,
            turns = listOf(
                CommunicationTurnPrompt(
                    turnNumber = 1,
                    speakerName = "Colleague",
                    speakerLine = "I thought we were meeting at 2 PM. I waited twenty minutes for you.",
                    goalHint = "Apologize directly, check what caused the mix-up, and confirm the next step.",
                    guidedHintText = "Try: \"I'm really sorry you waited. I wrote down 3 PM by mistake—can we meet now for 15 minutes or reschedule?\"",
                    sampleStrongResponse = "I'm really sorry you waited twenty minutes. I had 3 PM written down by mistake—can we quickly catch up now or pick a better time for you?",
                    reflectionCheckQuestion = "Did you take responsibility clearly without making excuses?",
                    followUpProbe = "How can you confirm meeting times clearly next time?",
                    expectedKeywords = listOf("sorry", "waited", "mistake", "wrote", "now", "reschedule", "time", "confirm"),
                    acknowledgementKeywords = listOf("sorry", "waited", "my mistake", "fault", "understand"),
                    actionKeywords = listOf("now", "reschedule", "calendar", "confirm", "better time", "?")
                )
            ),
            keyPhrases = listOf(
                KeyPhraseTakeaway(
                    phrase = "I'm really sorry you waited.",
                    banglaMeaning = "আপনাকে অপেক্ষা করতে হওয়ায় আমি সত্যিই দুঃখিত।",
                    exampleUsage = "I'm really sorry you waited—I should have confirmed earlier."
                ),
                KeyPhraseTakeaway(
                    phrase = "I wrote down 3 PM by mistake.",
                    banglaMeaning = "ভুলবশত আমি বিকেল ৩টা লিখে রেখেছিলাম।",
                    exampleUsage = "I wrote down 3 PM by mistake. Let's put it on the calendar now."
                )
            )
        )
    )

    fun init(context: Context) {
        if (prefs != null) return
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        loadProgress(sp)
    }

    fun scenariosForCategory(category: CommunicationCategory): List<CommunicationScenario> =
        if (category == CommunicationCategory.ALL) scenarios
        else scenarios.filter { it.category == category }

    fun scenarioById(id: String): CommunicationScenario? =
        scenarios.firstOrNull { it.id == id }

    fun progressFor(scenarioId: String): ScenarioProgressRecord =
        _progressMap.value[scenarioId] ?: ScenarioProgressRecord(
            scenarioId = scenarioId,
            state = ObjectiveProgressState.NOT_ASSESSED,
            completedSessions = 0,
            independentTurns = 0,
            guidedTurns = 0,
            lastCompletedAtEpochMs = 0L
        )

    /**
     * Deterministic local evaluator across all 8 communication dimensions.
     * Explains why a response works and stays strictly bounded (no emotion/CEFR claims).
     */
    fun evaluateReplyLocally(
        scenario: CommunicationScenario,
        turn: CommunicationTurnPrompt,
        learnerReply: String,
        hintUsed: Boolean
    ): CommunicationFeedback {
        val clean = learnerReply.trim()
        val lower = clean.lowercase()
        val words = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
        val wordCount = words.size
        val evidence = if (hintUsed) LearningEvidence.HINTED else LearningEvidence.INDEPENDENT

        val hasAck = turn.acknowledgementKeywords.any { lower.contains(it.lowercase()) }
        val hasAction = turn.actionKeywords.any { lower.contains(it.lowercase()) }
        val keywordMatches = turn.expectedKeywords.count { lower.contains(it.lowercase()) }
        val endsWithPunctuation = clean.lastOrNull() in listOf('.', '?', '!')
        val startsCapitalized = clean.firstOrNull()?.isUpperCase() == true
        val hasQuestion = clean.contains("?")
        val hasCasualSlang = listOf("gonna", "wanna", "bro", "idk", "nah", "yeah").any { lower.contains(it) }
        val toneAligned = when (scenario.tone) {
            Tone.FORMAL -> !hasCasualSlang
            Tone.NEUTRAL -> !listOf("bro", "idk", "nah").any { lower.contains(it) }
            Tone.CASUAL -> true
        }

        val grammarScore = when {
            wordCount < 3 -> 1
            startsCapitalized && endsWithPunctuation -> 4
            startsCapitalized || endsWithPunctuation -> 3
            else -> 2
        }
        val vocabScore = when {
            keywordMatches >= 3 -> 4
            keywordMatches == 2 -> 3
            keywordMatches == 1 -> 2
            else -> 1
        }
        val naturalnessScore = when {
            wordCount in 6..32 && keywordMatches >= 2 -> 4
            wordCount in 4..40 && keywordMatches >= 1 -> 3
            wordCount >= 3 -> 2
            else -> 1
        }
        val toneScore = if (toneAligned && wordCount >= 4) 4 else if (toneAligned) 3 else 1
        val clarityScore = when {
            wordCount in 5..35 && (hasAck || hasAction) -> 4
            wordCount >= 4 -> 3
            wordCount >= 2 -> 2
            else -> 1
        }
        val contextScore = when {
            hasAck && hasAction -> 4
            hasAck || hasAction -> 3
            keywordMatches >= 1 -> 2
            else -> 1
        }
        val listeningScore = when {
            hasAck && keywordMatches >= 2 -> 4
            hasAck || keywordMatches >= 1 -> 3
            else -> 1
        }
        val responseQualityScore = when {
            hasAck && (hasAction || hasQuestion) -> 4
            hasAction || hasQuestion -> 3
            hasAck -> 2
            else -> 1
        }

        fun toStatus(score: Int): DimensionStatus = when {
            score >= 3 -> DimensionStatus.STRONG
            score == 2 -> DimensionStatus.DEVELOPING
            else -> DimensionStatus.NEEDS_FOCUS
        }

        val evaluations = listOf(
            DimensionEvaluation(
                CommunicationDimension.GRAMMAR,
                grammarScore,
                toStatus(grammarScore),
                if (grammarScore >= 3) "Sentence structure looks clear and readable."
                else "Try a complete sentence with capital start and end punctuation."
            ),
            DimensionEvaluation(
                CommunicationDimension.VOCABULARY,
                vocabScore,
                toStatus(vocabScore),
                if (vocabScore >= 3) "Key words fit the situation well."
                else "Include a specific phrase that mirrors the speaker's topic."
            ),
            DimensionEvaluation(
                CommunicationDimension.NATURALNESS,
                naturalnessScore,
                toStatus(naturalnessScore),
                if (naturalnessScore >= 3) "Reads like a natural spoken response."
                else "Adding one brief detail makes it sound more natural."
            ),
            DimensionEvaluation(
                CommunicationDimension.TONE,
                toneScore,
                toStatus(toneScore),
                if (toneScore >= 3) "Matches the ${scenario.tone.label.lowercase()} register."
                else "Adjust casual wording to match a ${scenario.tone.label.lowercase()} setting."
            ),
            DimensionEvaluation(
                CommunicationDimension.CLARITY,
                clarityScore,
                toStatus(clarityScore),
                if (clarityScore >= 3) "Your main message is easy to follow."
                else "State your main point in one clear sentence."
            ),
            DimensionEvaluation(
                CommunicationDimension.CONTEXT,
                contextScore,
                toStatus(contextScore),
                if (contextScore >= 3) "Fits the relationship and moment appropriately."
                else "Connect directly to what ${turn.speakerName} just raised."
            ),
            DimensionEvaluation(
                CommunicationDimension.LISTENING,
                listeningScore,
                toStatus(listeningScore),
                if (listeningScore >= 3) "Shows you heard the speaker's message."
                else "Try acknowledging what ${turn.speakerName} said before answering."
            ),
            DimensionEvaluation(
                CommunicationDimension.RESPONSE_QUALITY,
                responseQualityScore,
                toStatus(responseQualityScore),
                if (responseQualityScore >= 3) "Moves the conversation forward helpfully."
                else "Pair empathy with an open question or concrete next step."
            )
        )

        val avgScore = evaluations.map { it.score }.average()
        val verdictTitle = when {
            avgScore >= 3.4 -> "Clear, active response"
            avgScore >= 2.5 -> "Understandable — sharpen one detail"
            else -> "Good start — build on listening"
        }
        val verdictSummary = when {
            hasAck && hasAction -> "You acknowledged ${turn.speakerName} and added a clear next step."
            hasAck -> "Good acknowledgement. Adding a concrete next step or question makes it stronger."
            hasAction -> "Clear action step. Start by briefly acknowledging what ${turn.speakerName} said."
            else -> "Keep going — try mirroring one detail from ${turn.speakerName}'s line first."
        }
        val whyItWorks = buildString {
            append(if (toneAligned) "Register matches a ${scenario.tone.label.lowercase()} conversation. " else "A slightly more ${scenario.tone.label.lowercase()} wording will fit this setting better. ")
            append(if (evidence == LearningEvidence.HINTED) "Because you used a hint, this turn is saved as Guided practice rather than independent evidence." else "Because you answered without a hint, this counts toward independent communication evidence.")
        }

        return CommunicationFeedback(
            verdictTitle = verdictTitle,
            verdictSummary = verdictSummary,
            whyItWorks = whyItWorks,
            suggestedResponse = turn.sampleStrongResponse,
            followUpProbe = turn.followUpProbe,
            evaluations = evaluations,
            evidence = evidence,
            sourceLabel = "Local coach"
        )
    }

    /**
     * Records a completed scenario session using ONLY counts and enums (never raw text).
     * Guided turns never promote state to PROVISIONALLY_DEMONSTRATED.
     */
    fun recordSessionComplete(
        scenarioId: String,
        independentTurnCount: Int,
        guidedTurnCount: Int,
        nowMs: Long = System.currentTimeMillis()
    ) {
        val current = progressFor(scenarioId)
        val totalInd = current.independentTurns + independentTurnCount.coerceAtLeast(0)
        val totalGuided = current.guidedTurns + guidedTurnCount.coerceAtLeast(0)
        val sessions = current.completedSessions + 1
        val nextState = when {
            totalInd >= MIN_INDEPENDENT_TURNS_FOR_DEMO -> ObjectiveProgressState.PROVISIONALLY_DEMONSTRATED
            totalInd + totalGuided > 0 -> ObjectiveProgressState.PRACTISING
            else -> ObjectiveProgressState.NOT_ASSESSED
        }
        val updatedRecord = ScenarioProgressRecord(
            scenarioId = scenarioId,
            state = nextState,
            completedSessions = sessions,
            independentTurns = totalInd,
            guidedTurns = totalGuided,
            lastCompletedAtEpochMs = nowMs
        )
        val updatedMap = _progressMap.value.toMutableMap().apply {
            put(scenarioId, updatedRecord)
        }
        _progressMap.value = updatedMap
        _summary.value = computeSummary(updatedMap)
        persistProgress(updatedMap)
        val scenario = scenarioById(scenarioId)
        CommunicationAcademyRepository.recordLearningLoopCompleted(
            mode = com.example.banglatranslator.model.communication.PracticeMode.ROLEPLAY,
            scenarioCategory = scenario?.category?.name?.lowercase() ?: "general",
            difficultyHint = scenario?.tone?.name?.lowercase() ?: "neutral",
            turnCount = (independentTurnCount + guidedTurnCount).coerceAtLeast(1),
            assistedAttempts = guidedTurnCount.coerceAtLeast(0),
            nowMs = nowMs
        )
    }

    internal fun resetForTest() {
        _progressMap.value = emptyMap()
        _summary.value = CommunicationSummarySnapshot()
        prefs?.edit()?.remove(KEY_PROGRESS_JSON)?.apply()
    }

    private fun computeSummary(map: Map<String, ScenarioProgressRecord>): CommunicationSummarySnapshot =
        CommunicationSummarySnapshot(
            totalCompletedSessions = map.values.sumOf { it.completedSessions },
            totalIndependentTurns = map.values.sumOf { it.independentTurns },
            totalGuidedTurns = map.values.sumOf { it.guidedTurns },
            scenariosStarted = map.size,
            scenariosDemonstrated = map.values.count { it.state == ObjectiveProgressState.PROVISIONALLY_DEMONSTRATED }
        )

    private fun loadProgress(sp: SharedPreferences) {
        val raw = sp.getString(KEY_PROGRESS_JSON, null) ?: return
        runCatching {
            val root = JSONObject(raw)
            val parsed = mutableMapOf<String, ScenarioProgressRecord>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                val obj = root.getJSONObject(id)
                val stateName = obj.optString("state", ObjectiveProgressState.NOT_ASSESSED.name)
                val state = ObjectiveProgressState.entries.firstOrNull { it.name == stateName }
                    ?: ObjectiveProgressState.NOT_ASSESSED
                parsed[id] = ScenarioProgressRecord(
                    scenarioId = id,
                    state = state,
                    completedSessions = obj.optInt("sessions", 0),
                    independentTurns = obj.optInt("ind", 0),
                    guidedTurns = obj.optInt("guided", 0),
                    lastCompletedAtEpochMs = obj.optLong("ts", 0L)
                )
            }
            _progressMap.value = parsed
            _summary.value = computeSummary(parsed)
        }
    }

    private fun persistProgress(map: Map<String, ScenarioProgressRecord>) {
        val sp = prefs ?: return
        val root = JSONObject()
        map.values.forEach { record ->
            val obj = JSONObject()
                .put("state", record.state.name)
                .put("sessions", record.completedSessions)
                .put("ind", record.independentTurns)
                .put("guided", record.guidedTurns)
                .put("ts", record.lastCompletedAtEpochMs)
            root.put(record.scenarioId, obj)
        }
        sp.edit().putString(KEY_PROGRESS_JSON, root.toString()).apply()
    }
}
