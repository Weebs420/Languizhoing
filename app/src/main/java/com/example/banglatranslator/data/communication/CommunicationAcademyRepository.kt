package com.example.banglatranslator.data.communication

import android.content.Context
import android.content.SharedPreferences
import com.example.banglatranslator.data.ProductLifecycleRepository
import com.example.banglatranslator.data.intelligence.LearnerIntelligenceEngine
import com.example.banglatranslator.model.communication.ActiveListeningExercise
import com.example.banglatranslator.model.communication.KeyPhraseTakeaway
import com.example.banglatranslator.model.communication.ListeningComprehensionOption
import com.example.banglatranslator.model.communication.ListeningDialogueTurn
import com.example.banglatranslator.model.communication.ListeningParaphraseFeedback
import com.example.banglatranslator.model.communication.PracticeMode
import com.example.banglatranslator.model.communication.QuestionBuilderExercise
import com.example.banglatranslator.model.communication.QuestionEvaluationResult
import com.example.banglatranslator.model.communication.QuestionSkillType
import com.example.banglatranslator.model.communication.SafePracticeAnalyticsEvent
import com.example.banglatranslator.model.communication.WeeklyLoopSnapshot
import com.example.banglatranslator.model.intelligence.LearningEvent
import com.example.banglatranslator.model.tutor.LearningEvidence
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar

/**
 * Curated Question Builder, Active Listening Lab,
 * and privacy-safe Weekly Completed Learning Loops tracker (North Star metric).
 *
 * Strict privacy guarantee:
 * - Zero raw learner sentences, transcripts, or prompts are persisted or emitted in analytics.
 */
object CommunicationAcademyRepository {

    private const val PREFS_NAME = "bhasha_comm_academy_prefs"
    private const val KEY_WEEK_INDEX = "weekly_loop_week_index"
    private const val KEY_WEEKLY_COUNT = "weekly_loop_count"
    private const val KEY_TOTAL_COUNT = "total_loop_count"
    private const val KEY_INDEPENDENT_COUNT = "independent_loop_count"
    private const val KEY_GUIDED_COUNT = "guided_loop_count"
    private const val DEFAULT_WEEKLY_GOAL = 5

    private var prefs: SharedPreferences? = null

    private val _loopSnapshot = MutableStateFlow(WeeklyLoopSnapshot(weeklyGoalLoops = DEFAULT_WEEKLY_GOAL))
    val loopSnapshot: StateFlow<WeeklyLoopSnapshot> = _loopSnapshot.asStateFlow()

    private val _recentEvents = MutableStateFlow<List<SafePracticeAnalyticsEvent>>(emptyList())
    val recentEvents: StateFlow<List<SafePracticeAnalyticsEvent>> = _recentEvents.asStateFlow()

    val questionExercises: List<QuestionBuilderExercise> = listOf(
        QuestionBuilderExercise(
            id = "q_university_change",
            title = "Friend considering changing universities",
            situationContext = "Everyday / University · Active Listening",
            speakerLine = "I'm thinking about changing my university next semester.",
            targetSkill = QuestionSkillType.OPEN_ENDED,
            instruction = "Ask an open-ended question that invites your friend to share their reasons.",
            guidedHint = "Start with \"What\" or \"How\" instead of \"Do you\" or \"Are you\".",
            sampleValidQuestions = listOf(
                "What is making you consider changing your university?",
                "How are you feeling about your current program?",
                "What kind of university environment are you hoping for?"
            ),
            topicKeywords = listOf("making", "consider", "changing", "university", "program", "reason", "why", "feeling", "hoping")
        ),
        QuestionBuilderExercise(
            id = "q_clarify_assignment",
            title = "Clarifying a confusing assignment",
            situationContext = "University English · Clarification",
            speakerLine = "Make sure the analysis focuses on the main user problem, not features.",
            targetSkill = QuestionSkillType.CLARIFICATION,
            instruction = "Ask a polite clarification question to confirm what you should include.",
            guidedHint = "Try starting with \"Could you explain...\" or \"What do you mean by...\".",
            sampleValidQuestions = listOf(
                "Could you explain what you mean by the main user problem?",
                "Could you share a short example of what a good analysis looks like?"
            ),
            topicKeywords = listOf("explain", "mean", "example", "problem", "analysis", "focus", "include", "clarify")
        ),
        QuestionBuilderExercise(
            id = "q_follow_up_interview",
            title = "Following up with a teammate",
            situationContext = "Workplace · Follow-up Probe",
            speakerLine = "The client call got really tense after we mentioned the new timeline.",
            targetSkill = QuestionSkillType.FOLLOW_UP,
            instruction = "Ask a calm follow-up question that explores what happened next.",
            guidedHint = "Try \"What happened after...\" or \"What concerned the client most?\".",
            sampleValidQuestions = listOf(
                "What happened after you shared the new timeline?",
                "What part of the timeline worried the client the most?"
            ),
            topicKeywords = listOf("happened", "after", "timeline", "client", "concern", "worried", "next", "say")
        ),
        QuestionBuilderExercise(
            id = "q_reflective_deadline",
            title = "Checking you understood correctly",
            situationContext = "Workplace · Reflective Question",
            speakerLine = "We're short two people this week, so Friday is going to be tight.",
            targetSkill = QuestionSkillType.REFLECTIVE,
            instruction = "Ask a reflective question to confirm the core concern you just heard.",
            guidedHint = "Try \"So you're saying...\" or \"It sounds like Friday feels risky—did I hear that right?\".",
            sampleValidQuestions = listOf(
                "So you're saying the team may need extra time because of staffing?",
                "It sounds like Friday feels tight without two teammates—is that right?"
            ),
            topicKeywords = listOf("saying", "sounds like", "friday", "tight", "team", "short", "time", "right", "staff")
        ),
        QuestionBuilderExercise(
            id = "q_polite_embedded_library",
            title = "Polite embedded question on campus",
            situationContext = "University / Everyday · Polite Request",
            speakerLine = "You need directions to the central library from a professor.",
            targetSkill = QuestionSkillType.POLITE_EMBEDDED,
            instruction = "Write a polite embedded question asking where the library is.",
            guidedHint = "Remember word order: \"Could you tell me where the library is?\" (not \"is the library\").",
            sampleValidQuestions = listOf(
                "Could you tell me where the library is?",
                "I was wondering whether you could show me where the library is?"
            ),
            topicKeywords = listOf("could you", "would you", "wondering", "tell me", "where", "library")
        )
    )

    val listeningExercises: List<ActiveListeningExercise> = listOf(
        ActiveListeningExercise(
            id = "listen_english_confidence",
            title = "Reading easily, nervous speaking",
            categoryLabel = "University English",
            difficultyHint = "Beginner–Intermediate",
            dialogue = listOf(
                ListeningDialogueTurn(
                    speaker = "Nadia",
                    line = "I've been trying to improve my English for six months. I can understand written English, but I become nervous whenever I have to speak with someone."
                )
            ),
            mainProblemPrompt = "What is Nadia's main challenge?",
            comprehensionOptions = listOf(
                ListeningComprehensionOption(
                    id = "a",
                    text = "She feels nervous speaking English even though she can read it.",
                    isCorrect = true,
                    rationale = "Matches both details Nadia shared: reading comprehension is working, speaking confidence is the gap."
                ),
                ListeningComprehensionOption(
                    id = "b",
                    text = "She cannot understand written English.",
                    isCorrect = false,
                    rationale = "She explicitly said she can understand written English."
                ),
                ListeningComprehensionOption(
                    id = "c",
                    text = "She wants to stop learning English.",
                    isCorrect = false,
                    rationale = "She has been actively practicing for six months."
                )
            ),
            paraphrasePrompt = "Paraphrase Nadia's situation in one clear sentence.",
            paraphraseKeywords = listOf("understand", "read", "written", "nervous", "speak", "speaking", "confident"),
            speakerIntentionHint = "Reflect both what is going well (reading) and what feels hard (speaking).",
            sampleParaphrase = "You understand English when reading, but speaking with others still makes you nervous.",
            keyPhrase = KeyPhraseTakeaway(
                phrase = "I can understand written English, but I get nervous speaking.",
                banglaMeaning = "আমি লেখা ইংরেজি বুঝতে পারি, কিন্তু কথা বলতে গেলে নার্ভাস হয়ে যাই।",
                exampleUsage = "I can understand written English, so now I'm practicing short spoken turns."
            )
        ),
        ActiveListeningExercise(
            id = "listen_project_handoff",
            title = "Two constraints on a group project",
            categoryLabel = "University / Team",
            difficultyHint = "Intermediate",
            dialogue = listOf(
                ListeningDialogueTurn(
                    speaker = "Tanvir",
                    line = "Our slides are almost done, but the data chart still has old numbers from last week."
                ),
                ListeningDialogueTurn(
                    speaker = "Tanvir",
                    line = "Also, Mehedi's laptop crashed yesterday, so he can't rehearse until this evening."
                )
            ),
            mainProblemPrompt = "Which summary captures all main points?",
            comprehensionOptions = listOf(
                ListeningComprehensionOption(
                    id = "a",
                    text = "The slides need updated numbers, and Mehedi can only rehearse this evening.",
                    isCorrect = true,
                    rationale = "Captures both blockers Tanvir mentioned across the two turns."
                ),
                ListeningComprehensionOption(
                    id = "b",
                    text = "The group hasn't started making the slides yet.",
                    isCorrect = false,
                    rationale = "Tanvir said the slides are almost done."
                ),
                ListeningComprehensionOption(
                    id = "c",
                    text = "Everyone has already finished rehearsing.",
                    isCorrect = false,
                    rationale = "Mehedi couldn't rehearse yet because his laptop crashed."
                )
            ),
            paraphrasePrompt = "Summarize the two things your team still needs to handle.",
            paraphraseKeywords = listOf("update", "chart", "numbers", "data", "mehedi", "rehearse", "evening", "slides", "laptop"),
            speakerIntentionHint = "Notice both updates across Turn 1 (data chart) and Turn 2 (rehearsal timing).",
            sampleParaphrase = "We need to update the chart with new numbers and wait until evening to rehearse with Mehedi.",
            keyPhrase = KeyPhraseTakeaway(
                phrase = "The slides are almost done, except for the updated numbers.",
                banglaMeaning = "স্লাইডগুলো প্রায় তৈরি, শুধু নতুন তথ্য বসানো বাকি।",
                exampleUsage = "Our presentation is almost done, except for updating the chart."
            )
        ),
        ActiveListeningExercise(
            id = "listen_polite_uncertainty",
            title = "Recognizing polite uncertainty",
            categoryLabel = "Workplace",
            difficultyHint = "Intermediate",
            dialogue = listOf(
                ListeningDialogueTurn(
                    speaker = "Manager",
                    line = "Thanks for asking about extending the budget. I'll see what I can do, though approvals have been tight this month."
                )
            ),
            mainProblemPrompt = "What is the most accurate way to interpret this message?",
            comprehensionOptions = listOf(
                ListeningComprehensionOption(
                    id = "a",
                    text = "Depending on the situation, the manager is open to checking but hasn't promised approval.",
                    isCorrect = true,
                    rationale = "\"I'll see what I can do\" paired with tight approvals signals uncertainty rather than a firm yes."
                ),
                ListeningComprehensionOption(
                    id = "b",
                    text = "The budget extension is definitely approved.",
                    isCorrect = false,
                    rationale = "No definite promise was made."
                ),
                ListeningComprehensionOption(
                    id = "c",
                    text = "The manager is angry about being asked.",
                    isCorrect = false,
                    rationale = "They thanked the speaker calmly; there's no evidence of anger."
                )
            ),
            paraphrasePrompt = "Paraphrase the manager's message politely without assuming a yes or no.",
            paraphraseKeywords = listOf("check", "try", "see", "tight", "approval", "promise", "budget", "depends", "possible"),
            speakerIntentionHint = "Keep your summary neutral: they'll check, though approval isn't guaranteed.",
            sampleParaphrase = "You'll check whether an extension is possible, even though approvals are tight right now.",
            keyPhrase = KeyPhraseTakeaway(
                phrase = "I'll see what I can do.",
                banglaMeaning = "আমি চেষ্টা করে দেখব কী করা যায় (নিশ্চিত প্রতিশ্রুতি নয়)।",
                exampleUsage = "Depending on the situation, \"I'll see what I can do\" often signals polite uncertainty."
            )
        )
    )

    fun init(context: Context) {
        if (prefs != null) return
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        loadSnapshot(sp)
    }

    /**
     * Evaluates a Question Builder answer flexibly — accepts many valid phrasings.
     */
    fun evaluateQuestionLocally(
        exercise: QuestionBuilderExercise,
        learnerInput: String,
        hintUsed: Boolean
    ): QuestionEvaluationResult {
        val clean = learnerInput.trim()
        val lower = clean.lowercase()
        val words = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
        val evidence = if (hintUsed) LearningEvidence.HINTED else LearningEvidence.INDEPENDENT

        val isQuestionForm = clean.endsWith("?") ||
            lower.startsWith("what ") || lower.startsWith("how ") ||
            lower.startsWith("why ") || lower.startsWith("could ") ||
            lower.startsWith("would ") || lower.startsWith("can ") ||
            lower.startsWith("so you") || lower.startsWith("i was wondering") ||
            lower.startsWith("it sounds like")

        val isClosedStart = listOf("do you", "did you", "are you", "is it", "have you", "will you")
            .any { lower.startsWith(it) }
        val isOpenEnded = !isClosedStart && listOf(
            "what ", "how ", "why ", "tell me", "could you explain", "could you share", "in what way"
        ).any { lower.contains(it) }

        val isPoliteOrEmbedded = listOf(
            "could you", "would you", "may i", "i was wondering", "do you happen to", "please"
        ).any { lower.contains(it) }

        val embeddedOrderBug = lower.contains("where is the library") &&
            (lower.contains("tell me") || lower.contains("wondering"))

        val relevantMatches = exercise.topicKeywords.count { lower.contains(it.lowercase()) }
        val isRelevant = relevantMatches >= 1 || words.size >= 4

        val grammarNote = when {
            embeddedOrderBug -> "Check embedded word order: use \"where the library is?\" instead of \"where is the library?\"."
            !clean.endsWith("?") -> "Add a question mark (?) at the end to make the question clear."
            clean.firstOrNull()?.isUpperCase() != true -> "Capitalize the first letter for clean written English."
            else -> "Clean question structure and readable phrasing."
        }

        val naturalnessNote = when {
            exercise.targetSkill == QuestionSkillType.POLITE_EMBEDDED && isPoliteOrEmbedded && !embeddedOrderBug ->
                "Very natural polite request phrasing."
            exercise.targetSkill == QuestionSkillType.OPEN_ENDED && isOpenEnded ->
                "Encourages a fuller, more thoughtful reply."
            words.size >= 5 && isRelevant ->
                "Sounds natural and fits the conversation context."
            else ->
                "Adding one specific word from the speaker's situation makes it sound more natural."
        }

        val whatDoneWell = when {
            exercise.targetSkill == QuestionSkillType.POLITE_EMBEDDED && isPoliteOrEmbedded ->
                "You used polite framing that fits speaking with a professor or colleague."
            exercise.targetSkill == QuestionSkillType.OPEN_ENDED && isOpenEnded ->
                "You framed an open question that gives the other person room to explain."
            isRelevant && isQuestionForm ->
                "Your question stays directly focused on what the speaker brought up."
            else ->
                "Good effort responding promptly to the situation."
        }

        val oneImprovement = when {
            embeddedOrderBug -> "Switch the ending to \"...where the library is?\" (statement word order)."
            exercise.targetSkill == QuestionSkillType.OPEN_ENDED && isClosedStart ->
                "Try starting with \"What\" or \"How\" so the speaker can say more than yes or no."
            exercise.targetSkill == QuestionSkillType.POLITE_EMBEDDED && !isPoliteOrEmbedded ->
                "Soften the start with \"Could you tell me...\" or \"I was wondering whether...\"."
            !clean.endsWith("?") -> "End with a question mark so your intent is unmistakable."
            else -> "Optional polish: compare your phrasing with the natural examples below."
        }

        return QuestionEvaluationResult(
            learnerQuestion = clean,
            isQuestionForm = isQuestionForm,
            isOpenEnded = isOpenEnded,
            isPoliteOrEmbedded = isPoliteOrEmbedded,
            isRelevant = isRelevant,
            grammarNote = grammarNote,
            naturalnessNote = naturalnessNote,
            whatWasDoneWell = whatDoneWell,
            oneImprovement = oneImprovement,
            improvedExamples = exercise.sampleValidQuestions,
            evidence = evidence
        )
    }

    /**
     * Evaluates a learner's paraphrase in the Active Listening Lab without enforcing one exact sentence.
     */
    fun evaluateParaphraseLocally(
        exercise: ActiveListeningExercise,
        learnerParaphrase: String,
        hintUsed: Boolean
    ): ListeningParaphraseFeedback {
        val lower = learnerParaphrase.trim().lowercase()
        val words = lower.split(Regex("\\s+")).filter { it.isNotBlank() }
        val matches = exercise.paraphraseKeywords.count { lower.contains(it.lowercase()) }
        val capturedCore = matches >= 2 && words.size >= 5
        val evidence = if (hintUsed) LearningEvidence.HINTED else LearningEvidence.INDEPENDENT

        val verdict = when {
            capturedCore -> "Clear paraphrase — core idea captured"
            matches == 1 && words.size >= 4 -> "Partial match — add one more detail"
            else -> "Try capturing the speaker's main point in your own words"
        }
        val explanation = when {
            capturedCore -> "Your summary reflects the key message neutrally without jumping to advice. Multiple phrasings are valid here."
            else -> "Make sure your paraphrase includes the speaker's main concern. ${exercise.speakerIntentionHint}"
        }

        return ListeningParaphraseFeedback(
            capturedCoreIdea = capturedCore,
            verdictTitle = verdict,
            explanation = explanation,
            sampleParaphrase = exercise.sampleParaphrase,
            evidence = evidence
        )
    }

    /**
     * Records a privacy-safe completed learning loop (North Star metric: Weekly Completed Learning Loops).
     * Never stores raw text, transcripts, or prompts.
     */
    fun recordLearningLoopCompleted(
        mode: PracticeMode,
        scenarioCategory: String,
        difficultyHint: String,
        turnCount: Int,
        assistedAttempts: Int,
        weekIndex: Int = currentWeekIndex(),
        nowMs: Long = System.currentTimeMillis()
    ) {
        val isIndependent = assistedAttempts == 0
        val current = _loopSnapshot.value
        val sp = prefs
        val storedWeek = sp?.getInt(KEY_WEEK_INDEX, weekIndex) ?: weekIndex
        val weeklyCount = if (storedWeek == weekIndex) current.weeklyCompletedLoops + 1 else 1
        val totalCount = current.totalCompletedLoops + 1
        val indCount = current.independentLoops + if (isIndependent) 1 else 0
        val guidedCount = current.guidedOnlyLoops + if (isIndependent) 0 else 1

        val event = SafePracticeAnalyticsEvent(
            event = "communication_session_completed",
            mode = mode,
            scenarioCategory = scenarioCategory,
            difficultyHint = difficultyHint,
            turnCount = turnCount.coerceAtLeast(1),
            completed = true,
            assistedAttempts = assistedAttempts.coerceAtLeast(0),
            timestampEpochMs = nowMs
        )

        val updated = WeeklyLoopSnapshot(
            weeklyCompletedLoops = weeklyCount,
            weeklyGoalLoops = DEFAULT_WEEKLY_GOAL,
            totalCompletedLoops = totalCount,
            independentLoops = indCount,
            guidedOnlyLoops = guidedCount,
            lastEvent = event
        )
        _loopSnapshot.value = updated
        _recentEvents.value = (listOf(event) + _recentEvents.value).take(25)

        sp?.edit()
            ?.putInt(KEY_WEEK_INDEX, weekIndex)
            ?.putInt(KEY_WEEKLY_COUNT, weeklyCount)
            ?.putInt(KEY_TOTAL_COUNT, totalCount)
            ?.putInt(KEY_INDEPENDENT_COUNT, indCount)
            ?.putInt(KEY_GUIDED_COUNT, guidedCount)
            ?.apply()

        when (mode) {
            PracticeMode.ACTIVE_LISTENING -> {
                LearnerIntelligenceEngine.recordEvent(
                    LearningEvent.ListeningCompleted(
                        comprehensionEvidence = if (isIndependent) "independent" else "guided",
                        wasGuided = !isIndependent,
                        timestampEpochMs = nowMs
                    )
                )
                LearnerIntelligenceEngine.markMissionStepCompleted("mission_active_listening")
            }
            PracticeMode.QUESTION_BUILDER -> {
                LearnerIntelligenceEngine.recordEvent(
                    LearningEvent.PracticeCompleted(
                        activityType = mode.name.lowercase(),
                        scenarioCategory = scenarioCategory,
                        wasGuided = !isIndependent,
                        turnCount = turnCount.coerceAtLeast(1),
                        timestampEpochMs = nowMs
                    )
                )
                LearnerIntelligenceEngine.markMissionStepCompleted("mission_question_builder")
            }
            PracticeMode.ROLEPLAY -> {
                LearnerIntelligenceEngine.recordEvent(
                    LearningEvent.PracticeCompleted(
                        activityType = mode.name.lowercase(),
                        scenarioCategory = scenarioCategory,
                        wasGuided = !isIndependent,
                        turnCount = turnCount.coerceAtLeast(1),
                        timestampEpochMs = nowMs
                    )
                )
                LearnerIntelligenceEngine.markMissionStepCompleted("mission_roleplay_turn")
            }
            else -> {
                LearnerIntelligenceEngine.recordEvent(
                    LearningEvent.PracticeCompleted(
                        activityType = mode.name.lowercase(),
                        scenarioCategory = scenarioCategory,
                        wasGuided = !isIndependent,
                        turnCount = turnCount.coerceAtLeast(1),
                        timestampEpochMs = nowMs
                    )
                )
            }
        }

        ProductLifecycleRepository.recordDailyPractice()
    }

    internal fun resetForTest() {
        _loopSnapshot.value = WeeklyLoopSnapshot(weeklyGoalLoops = DEFAULT_WEEKLY_GOAL)
        _recentEvents.value = emptyList()
        prefs?.edit()?.clear()?.apply()
    }

    private fun loadSnapshot(sp: SharedPreferences) {
        val thisWeek = currentWeekIndex()
        val storedWeek = sp.getInt(KEY_WEEK_INDEX, thisWeek)
        val weeklyCount = if (storedWeek == thisWeek) sp.getInt(KEY_WEEKLY_COUNT, 0) else 0
        _loopSnapshot.value = WeeklyLoopSnapshot(
            weeklyCompletedLoops = weeklyCount,
            weeklyGoalLoops = DEFAULT_WEEKLY_GOAL,
            totalCompletedLoops = sp.getInt(KEY_TOTAL_COUNT, 0),
            independentLoops = sp.getInt(KEY_INDEPENDENT_COUNT, 0),
            guidedOnlyLoops = sp.getInt(KEY_GUIDED_COUNT, 0)
        )
    }

    private fun currentWeekIndex(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) * 100 + cal.get(Calendar.WEEK_OF_YEAR)
    }
}
