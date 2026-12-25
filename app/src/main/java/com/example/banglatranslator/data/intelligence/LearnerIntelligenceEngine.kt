package com.example.banglatranslator.data.intelligence

import android.content.Context
import android.content.SharedPreferences
import com.example.banglatranslator.model.communication.CommunicationSummarySnapshot
import com.example.banglatranslator.model.communication.ScenarioProgressRecord
import com.example.banglatranslator.model.communication.WeeklyLoopSnapshot
import com.example.banglatranslator.model.intelligence.CoachAssistSuggestion
import com.example.banglatranslator.model.intelligence.DailyMissionSnapshot
import com.example.banglatranslator.model.intelligence.DailyMissionStep
import com.example.banglatranslator.model.intelligence.LearningEvent
import com.example.banglatranslator.model.intelligence.RecommendedAction
import com.example.banglatranslator.model.intelligence.RecommendedTarget
import com.example.banglatranslator.model.intelligence.SkillEvidenceSummary
import com.example.banglatranslator.model.intelligence.TranslationMeta
import com.example.banglatranslator.model.intelligence.TranslationPracticeSuggestion
import com.example.banglatranslator.model.intelligence.TranslationToneCounts
import com.example.banglatranslator.model.intelligence.UnifiedLearnerProfile
import com.example.banglatranslator.model.tutor.ObjectiveProgressState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Central evidence-based Learner Intelligence engine.
 *
 * Design guarantees:
 * - Persists ONLY metadata (event enums, counts, timestamps, completed step IDs).
 * - Never stores raw learner text, prompts, transcripts, or audio.
 * - Never infers language proficiency from saved vocabulary counts.
 * - Guided/hinted attempts never count as independent evidence.
 * - Coach Assist handoff is strictly opt-in and exposes only metadata counts/states.
 */
object LearnerIntelligenceEngine {

    private const val PREFS_NAME = "bhasha_learner_intelligence_prefs"
    private const val KEY_EVENTS_JSON = "learning_events_ring_json"
    private const val KEY_MISSION_DAY = "daily_mission_day_index"
    private const val KEY_MISSION_COMPLETED_IDS = "daily_mission_completed_ids"
    private const val KEY_COACH_ASSIST_DISMISSED_DAY = "coach_assist_dismissed_day"

    private const val MAX_EVENT_RING = 50
    internal const val COACH_ASSIST_GUIDED_THRESHOLD = 3

    private val HIGH_STAKES_SCENARIO_IDS = mapOf(
        "work_manager_delay" to "Workplace",
        "daily_customer_complaint" to "Workplace",
        "interview_clarify_question" to "Interview"
    )

    private var prefs: SharedPreferences? = null

    private val _recentEvents = MutableStateFlow<List<LearningEvent>>(emptyList())
    val recentEvents: StateFlow<List<LearningEvent>> = _recentEvents.asStateFlow()

    private val _lastTranslationMeta = MutableStateFlow<TranslationMeta?>(null)
    val lastTranslationMeta: StateFlow<TranslationMeta?> = _lastTranslationMeta.asStateFlow()

    private val _completedMissionStepIds = MutableStateFlow<Set<String>>(emptySet())
    val completedMissionStepIds: StateFlow<Set<String>> = _completedMissionStepIds.asStateFlow()

    private val _missionDayIndex = MutableStateFlow(currentLocalDayIndex())
    private val _coachAssistDismissedDay = MutableStateFlow(-1L)

    fun init(context: Context) {
        if (prefs != null) return
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        loadState(sp)
    }

    fun recordEvent(event: LearningEvent) {
        if (event is LearningEvent.TranslationCompleted) {
            _lastTranslationMeta.value = TranslationMeta(
                languagePair = event.languagePair.take(24),
                tone = event.tone.lowercase().take(24),
                timestampEpochMs = event.timestampEpochMs
            )
        }
        val updated = (listOf(event) + _recentEvents.value).take(MAX_EVENT_RING)
        _recentEvents.value = updated
        persistEvents(updated)
    }

    /**
     * Counts recent completed translations by register/tone using metadata-only events.
     */
    fun summarizeTranslationTones(events: List<LearningEvent> = _recentEvents.value): TranslationToneCounts {
        var formal = 0
        var neutral = 0
        var casual = 0
        events.forEach { event ->
            if (event is LearningEvent.TranslationCompleted) {
                when (event.tone.lowercase()) {
                    "formal" -> formal += 1
                    "casual" -> casual += 1
                    else -> neutral += 1
                }
            }
        }
        return TranslationToneCounts(formal = formal, neutral = neutral, casual = casual)
    }

    /**
     * Routes a completed translation to the single most relevant hands-on practice activity
     * based strictly on register/tone and observed scenario progress (zero raw text inspected).
     */
    fun suggestPracticeFromTranslation(
        sourceLanguageCode: String,
        targetLanguageCode: String,
        tone: String,
        isBanglaToTarget: Boolean,
        progressMap: Map<String, ScenarioProgressRecord>
    ): TranslationPracticeSuggestion {
        val normalizedTone = tone.trim().lowercase()
        val highStakesRetry = progressMap.values
            .filter {
                it.scenarioId in HIGH_STAKES_SCENARIO_IDS &&
                    it.guidedTurns > 0 &&
                    it.state != ObjectiveProgressState.PROVISIONALLY_DEMONSTRATED
            }
            .maxByOrNull { it.guidedTurns }

        val pairLabel = "${sourceLanguageCode.uppercase()} → ${targetLanguageCode.uppercase()}"

        return when (normalizedTone) {
            "formal" -> {
                val targetScenarioId = highStakesRetry?.scenarioId ?: "work_manager_delay"
                val isInterview = targetScenarioId.startsWith("interview_")
                TranslationPracticeSuggestion(
                    target = RecommendedTarget.ROLEPLAY,
                    scenarioId = targetScenarioId,
                    title = if (isInterview) "Practice this tone in an interview turn"
                    else "Practice formal replies with a manager",
                    subtitle = if (highStakesRetry != null) {
                        "Retry this scenario without hints to turn your $pairLabel translation into independent skill."
                    } else {
                        "Try responding clearly in a workplace simulation using the same polite register."
                    },
                    reasonChip = "Formal · Workplace"
                )
            }
            "casual" -> {
                val casualScenarioId = if (isBanglaToTarget) "empathy_friend_exam" else "daily_apology_misunderstanding"
                TranslationPracticeSuggestion(
                    target = RecommendedTarget.ROLEPLAY,
                    scenarioId = casualScenarioId,
                    title = "Use this register in a real chat",
                    subtitle = "Respond naturally to a friend or colleague and get 8-dimension communication feedback.",
                    reasonChip = "Casual · Everyday"
                )
            }
            else -> {
                val suggestQuestions = (targetLanguageCode.equals("en", ignoreCase = true) ||
                    targetLanguageCode.equals("en-us", ignoreCase = true) ||
                    targetLanguageCode.equals("en-gb", ignoreCase = true)) &&
                    summarizeTranslationTones().neutral % 2 == 1
                if (suggestQuestions) {
                    TranslationPracticeSuggestion(
                        target = RecommendedTarget.QUESTIONS,
                        title = "Turn this into an open question",
                        subtitle = "Practice asking polite follow-up and clarification questions in Question Builder.",
                        reasonChip = "Neutral · Questions"
                    )
                } else {
                    TranslationPracticeSuggestion(
                        target = RecommendedTarget.LISTEN,
                        title = "Train your ear on a short dialogue",
                        subtitle = "Listen, check meaning, and paraphrase in your own words in the Listening Lab.",
                        reasonChip = "Neutral · Listening"
                    )
                }
            }
        }
    }

    /**
     * Computes weekly independent communication demonstrations across the metadata event buffer
     * combined with completed scenario evidence.
     */
    fun countRecentIndependentPracticeEvents(
        events: List<LearningEvent> = _recentEvents.value,
        windowDays: Int = 7,
        nowMs: Long = System.currentTimeMillis()
    ): Int {
        val cutoff = nowMs - TimeUnit.DAYS.toMillis(windowDays.toLong())
        return events.count { event ->
            event.timestampEpochMs >= cutoff && when (event) {
                is LearningEvent.PracticeCompleted -> !event.wasGuided
                is LearningEvent.ListeningCompleted -> !event.wasGuided
                else -> false
            }
        }
    }

    fun buildUnifiedProfile(
        commSummary: CommunicationSummarySnapshot,
        loopSnapshot: WeeklyLoopSnapshot,
        dueVocabCount: Int,
        progressMap: Map<String, ScenarioProgressRecord>
    ): UnifiedLearnerProfile {
        val toneCounts = summarizeTranslationTones()
        val focusArea = when {
            commSummary.totalGuidedTurns > commSummary.totalIndependentTurns -> "Independent responses"
            progressMap.values.any {
                it.scenarioId in HIGH_STAKES_SCENARIO_IDS && it.guidedTurns >= 2
            } -> "Workplace & interview clarity"
            toneCounts.formal >= 2 && toneCounts.formal >= toneCounts.casual -> "Formal workplace English"
            loopSnapshot.weeklyCompletedLoops < loopSnapshot.weeklyGoalLoops -> "Weekly communication loops"
            dueVocabCount > 0 -> "Active recall & phrases"
            else -> "Balanced communication practice"
        }
        return UnifiedLearnerProfile(
            primaryFocusArea = focusArea,
            totalIndependentDemonstrations = commSummary.totalIndependentTurns,
            totalGuidedTurns = commSummary.totalGuidedTurns,
            weeklyCompletedLoops = loopSnapshot.weeklyCompletedLoops,
            weeklyGoalLoops = loopSnapshot.weeklyGoalLoops,
            dueReviewCount = dueVocabCount.coerceAtLeast(0),
            scenariosDemonstrated = commSummary.scenariosDemonstrated
        )
    }

    /**
     * Generates top 1–3 evidence-based recommendations.
     * Saved vocabulary count is never treated as proficiency evidence; only due SRS reviews
     * and observed practice/roleplay states drive recommendations.
     */
    fun buildRecommendedActions(
        commSummary: CommunicationSummarySnapshot,
        loopSnapshot: WeeklyLoopSnapshot,
        dueVocabCount: Int,
        progressMap: Map<String, ScenarioProgressRecord>
    ): List<RecommendedAction> {
        val candidates = mutableListOf<RecommendedAction>()

        // 1. Scenarios with guided turns but not yet demonstrated independently
        val guidedScenario = progressMap.values
            .filter { it.guidedTurns > 0 && it.state != ObjectiveProgressState.PROVISIONALLY_DEMONSTRATED }
            .maxByOrNull { it.guidedTurns }

        if (guidedScenario != null) {
            val isInterview = guidedScenario.scenarioId.startsWith("interview_")
            candidates.add(
                RecommendedAction(
                    id = "rec_retry_independent_${guidedScenario.scenarioId}",
                    title = if (isInterview) "Retry your interview turn without hints"
                    else "Complete one independent roleplay turn",
                    rationale = "You used ${guidedScenario.guidedTurns} guided ${pluralize(guidedScenario.guidedTurns, "turn")} here. One unassisted try builds independent evidence.",
                    estimatedMinutes = 3,
                    target = RecommendedTarget.ROLEPLAY,
                    scenarioId = guidedScenario.scenarioId
                )
            )
        }

        // 2. If the learner has been translating formal sentences recently, nudge Workplace practice
        val toneCounts = summarizeTranslationTones()
        if (candidates.size < 3 && toneCounts.formal >= 2 && guidedScenario == null) {
            candidates.add(
                RecommendedAction(
                    id = "rec_formal_translation_bridge",
                    title = "Practice a formal workplace reply",
                    rationale = "You recently translated ${toneCounts.formal} formal ${pluralize(toneCounts.formal, "sentence")}. Apply that register in a short manager simulation.",
                    estimatedMinutes = 3,
                    target = RecommendedTarget.ROLEPLAY,
                    scenarioId = "work_manager_delay"
                )
            )
        }

        // 3. Weekly loop momentum
        if (loopSnapshot.weeklyCompletedLoops < loopSnapshot.weeklyGoalLoops) {
            val remaining = loopSnapshot.weeklyGoalLoops - loopSnapshot.weeklyCompletedLoops
            candidates.add(
                RecommendedAction(
                    id = "rec_listening_loop",
                    title = "Build listening reflection",
                    rationale = "Finish $remaining more ${pluralize(remaining, "loop")} this week with a short dialogue paraphrase.",
                    estimatedMinutes = 2,
                    target = RecommendedTarget.LISTEN
                )
            )
        }

        // 3. Due spaced-repetition review (strictly due reviews, never total saved words)
        if (dueVocabCount > 0) {
            candidates.add(
                RecommendedAction(
                    id = "rec_due_vocab_review",
                    title = "Review $dueVocabCount due ${pluralize(dueVocabCount, "card")}",
                    rationale = "Scheduled review helps move saved phrases into active recall during conversations.",
                    estimatedMinutes = 2,
                    target = RecommendedTarget.VOCAB
                )
            )
        }

        // 4. Question building & grammar loop fallbacks
        if (candidates.size < 3 && commSummary.totalCompletedSessions == 0) {
            candidates.add(
                RecommendedAction(
                    id = "rec_first_roleplay",
                    title = "Try your first real-life roleplay",
                    rationale = "Respond to a manager about a project delay and get structured 8-dimension feedback.",
                    estimatedMinutes = 4,
                    target = RecommendedTarget.ROLEPLAY,
                    scenarioId = "work_manager_delay"
                )
            )
        }

        if (candidates.size < 3) {
            candidates.add(
                RecommendedAction(
                    id = "rec_question_drill",
                    title = "Practice open-ended questions",
                    rationale = "Short drills sharpen polite follow-ups and clarification questions for campus and work.",
                    estimatedMinutes = 2,
                    target = RecommendedTarget.QUESTIONS
                )
            )
        }

        if (candidates.size < 3) {
            candidates.add(
                RecommendedAction(
                    id = "rec_grammar_loop",
                    title = "Run a structured grammar loop",
                    rationale = "Walk through Explain → Guided → Independent → Evidence on one core rule.",
                    estimatedMinutes = 3,
                    target = RecommendedTarget.LOOPS
                )
            )
        }

        return candidates.take(3)
    }

    /**
     * Builds the adaptive 5-step Daily Communication Mission (~10 minutes total).
     * Automatically resets completed IDs when `todayDayIndex` advances.
     */
    fun buildDailyMission(
        todayDayIndex: Long = currentLocalDayIndex(),
        commSummary: CommunicationSummarySnapshot,
        dueVocabCount: Int,
        progressMap: Map<String, ScenarioProgressRecord>
    ): DailyMissionSnapshot {
        ensureMissionDay(todayDayIndex)
        val doneIds = _completedMissionStepIds.value

        val needsGuidedRetry = commSummary.totalGuidedTurns > 0 &&
            progressMap.values.any { it.guidedTurns > 0 && it.state != ObjectiveProgressState.PROVISIONALLY_DEMONSTRATED }
        val focusScenarioId = progressMap.values
            .filter { it.guidedTurns > 0 && it.state != ObjectiveProgressState.PROVISIONALLY_DEMONSTRATED }
            .maxByOrNull { it.guidedTurns }
            ?.scenarioId
            ?: if (todayDayIndex % 2L == 0L) "work_manager_delay" else "interview_clarify_question"

        val themeLabel = when {
            needsGuidedRetry -> "Independent Clarity"
            todayDayIndex % 3L == 0L -> "Workplace Communication"
            todayDayIndex % 3L == 1L -> "University & Interviews"
            else -> "Everyday Listening"
        }

        val vocabDetail = if (dueVocabCount > 0) {
            "Review $dueVocabCount due saved ${pluralize(dueVocabCount, "phrase")}."
        } else {
            "Save or review 2–3 useful expressions in Vocab."
        }

        val steps = listOf(
            DailyMissionStep(
                id = "mission_vocab_recall",
                title = if (dueVocabCount > 0) "Review due phrases" else "Refresh key phrases",
                detail = vocabDetail,
                estimatedMinutes = 2,
                completed = doneIds.contains("mission_vocab_recall"),
                target = RecommendedTarget.VOCAB
            ),
            DailyMissionStep(
                id = "mission_active_listening",
                title = "Listen to a short dialogue",
                detail = "Catch the main concern and paraphrase it in your own words.",
                estimatedMinutes = 2,
                completed = doneIds.contains("mission_active_listening"),
                target = RecommendedTarget.LISTEN
            ),
            DailyMissionStep(
                id = "mission_roleplay_turn",
                title = if (needsGuidedRetry) "Retry a tricky scenario" else "Answer a realistic prompt",
                detail = "Reply clearly in a workplace or interview simulation.",
                estimatedMinutes = 3,
                completed = doneIds.contains("mission_roleplay_turn"),
                target = RecommendedTarget.ROLEPLAY,
                scenarioId = focusScenarioId
            ),
            DailyMissionStep(
                id = "mission_question_builder",
                title = "Write one open question",
                detail = "Practice asking a clear, polite follow-up question.",
                estimatedMinutes = 2,
                completed = doneIds.contains("mission_question_builder"),
                target = RecommendedTarget.QUESTIONS
            ),
            DailyMissionStep(
                id = "mission_grammar_review",
                title = "Check one grammar pattern",
                detail = "Complete one unassisted sentence in the Grammar Loop.",
                estimatedMinutes = 1,
                completed = doneIds.contains("mission_grammar_review"),
                target = RecommendedTarget.LOOPS
            )
        )

        return DailyMissionSnapshot(
            localDayIndex = todayDayIndex,
            themeLabel = themeLabel,
            steps = steps,
            completedCount = steps.count { it.completed },
            totalCount = steps.size
        )
    }

    fun toggleMissionStep(stepId: String, todayDayIndex: Long = currentLocalDayIndex()) {
        ensureMissionDay(todayDayIndex)
        val updated = _completedMissionStepIds.value.toMutableSet()
        if (!updated.add(stepId)) {
            updated.remove(stepId)
        }
        _completedMissionStepIds.value = updated
        persistMissionState(todayDayIndex, updated)
    }

    fun markMissionStepCompleted(stepId: String, todayDayIndex: Long = currentLocalDayIndex()) {
        ensureMissionDay(todayDayIndex)
        if (_completedMissionStepIds.value.contains(stepId)) return
        val updated = _completedMissionStepIds.value + stepId
        _completedMissionStepIds.value = updated
        persistMissionState(todayDayIndex, updated)
    }

    /**
     * Surfaces an opt-in Coach Assist suggestion only when a learner has accumulated
     * repeated guided/hinted turns in high-stakes Workplace or Interview scenarios.
     * Exposes ONLY metadata field names — zero raw learner transcripts.
     */
    fun evaluateCoachAssist(
        progressMap: Map<String, ScenarioProgressRecord>,
        todayDayIndex: Long = currentLocalDayIndex()
    ): CoachAssistSuggestion? {
        if (_coachAssistDismissedDay.value == todayDayIndex) return null

        val highStakesRecords = progressMap.values.filter { it.scenarioId in HIGH_STAKES_SCENARIO_IDS }
        val totalGuided = highStakesRecords.sumOf { it.guidedTurns }
        if (totalGuided < COACH_ASSIST_GUIDED_THRESHOLD) return null

        val topRecord = highStakesRecords.maxByOrNull { it.guidedTurns } ?: return null
        val categoryLabel = HIGH_STAKES_SCENARIO_IDS[topRecord.scenarioId] ?: "Workplace"

        return CoachAssistSuggestion(
            categoryLabel = categoryLabel,
            reasonSummary = "You used hints on $totalGuided $categoryLabel ${pluralize(totalGuided, "turn")}. A short session with a human coach can help you respond comfortably without prompts.",
            shareableFields = listOf(
                "Skill focus category ($categoryLabel)",
                "Completed session count",
                "Independent vs. guided turn counts",
                "Progress state labels (no transcripts or messages)"
            ),
            guidedCount = totalGuided
        )
    }

    fun dismissCoachAssistForToday(todayDayIndex: Long = currentLocalDayIndex()) {
        _coachAssistDismissedDay.value = todayDayIndex
        prefs?.edit()?.putLong(KEY_COACH_ASSIST_DISMISSED_DAY, todayDayIndex)?.apply()
    }

    fun isCoachAssistDismissed(todayDayIndex: Long = currentLocalDayIndex()): Boolean =
        _coachAssistDismissedDay.value == todayDayIndex

    fun buildMetadataSummaryList(
        progressMap: Map<String, ScenarioProgressRecord>
    ): List<SkillEvidenceSummary> = progressMap.values.map { record ->
        SkillEvidenceSummary(
            scenarioId = record.scenarioId,
            state = record.state,
            completedSessions = record.completedSessions,
            independentTurns = record.independentTurns,
            guidedTurns = record.guidedTurns,
            updatedAtEpochMs = record.lastCompletedAtEpochMs
        )
    }

    fun currentLocalDayIndex(nowMs: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        val offsetMs = cal.get(Calendar.ZONE_OFFSET) + cal.get(Calendar.DST_OFFSET)
        return TimeUnit.MILLISECONDS.toDays(nowMs + offsetMs)
    }

    internal fun resetForTest() {
        _recentEvents.value = emptyList()
        _lastTranslationMeta.value = null
        _completedMissionStepIds.value = emptySet()
        _missionDayIndex.value = currentLocalDayIndex()
        _coachAssistDismissedDay.value = -1L
        prefs?.edit()?.clear()?.apply()
    }

    private fun ensureMissionDay(todayDayIndex: Long) {
        if (_missionDayIndex.value != todayDayIndex) {
            _missionDayIndex.value = todayDayIndex
            _completedMissionStepIds.value = emptySet()
            persistMissionState(todayDayIndex, emptySet())
        }
    }

    private fun pluralize(count: Int, singular: String): String =
        if (count == 1) singular else "${singular}s"

    private fun loadState(sp: SharedPreferences) {
        val today = currentLocalDayIndex()
        val storedDay = sp.getLong(KEY_MISSION_DAY, today)
        _missionDayIndex.value = today
        _completedMissionStepIds.value = if (storedDay == today) {
            sp.getStringSet(KEY_MISSION_COMPLETED_IDS, emptySet())?.toSet() ?: emptySet()
        } else {
            emptySet()
        }
        _coachAssistDismissedDay.value = sp.getLong(KEY_COACH_ASSIST_DISMISSED_DAY, -1L)

        val rawEvents = sp.getString(KEY_EVENTS_JSON, null) ?: return
        runCatching {
            val arr = JSONArray(rawEvents)
            val parsed = buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val ts = obj.optLong("ts", 0L)
                    when (obj.optString("type")) {
                        "translation" -> add(
                            LearningEvent.TranslationCompleted(
                                languagePair = obj.optString("pair", "bn_en"),
                                tone = obj.optString("tone", "neutral"),
                                timestampEpochMs = ts
                            )
                        )
                        "practice" -> add(
                            LearningEvent.PracticeCompleted(
                                activityType = obj.optString("activity", "roleplay"),
                                scenarioCategory = obj.optString("category", "general"),
                                wasGuided = obj.optBoolean("guided", false),
                                turnCount = obj.optInt("turns", 1),
                                timestampEpochMs = ts
                            )
                        )
                        "vocab" -> add(
                            LearningEvent.VocabularyReviewed(
                                reviewRating = obj.optString("rating", "good"),
                                timestampEpochMs = ts
                            )
                        )
                        "listening" -> add(
                            LearningEvent.ListeningCompleted(
                                comprehensionEvidence = obj.optString("evidence", "local"),
                                wasGuided = obj.optBoolean("guided", false),
                                timestampEpochMs = ts
                            )
                        )
                        "speaking" -> add(
                            LearningEvent.SpeakingCompleted(
                                assessmentStatus = obj.optString("status", "local"),
                                timestampEpochMs = ts
                            )
                        )
                    }
                }
            }
            _recentEvents.value = parsed.take(MAX_EVENT_RING)
            _lastTranslationMeta.value = parsed
                .filterIsInstance<LearningEvent.TranslationCompleted>()
                .firstOrNull()
                ?.let {
                    TranslationMeta(
                        languagePair = it.languagePair,
                        tone = it.tone,
                        timestampEpochMs = it.timestampEpochMs
                    )
                }
        }
    }

    private fun persistMissionState(dayIndex: Long, completedIds: Set<String>) {
        prefs?.edit()
            ?.putLong(KEY_MISSION_DAY, dayIndex)
            ?.putStringSet(KEY_MISSION_COMPLETED_IDS, completedIds)
            ?.apply()
    }

    private fun persistEvents(events: List<LearningEvent>) {
        val sp = prefs ?: return
        val arr = JSONArray()
        events.take(MAX_EVENT_RING).forEach { event ->
            val obj = JSONObject().put("ts", event.timestampEpochMs)
            when (event) {
                is LearningEvent.TranslationCompleted -> {
                    obj.put("type", "translation")
                        .put("pair", event.languagePair.take(24))
                        .put("tone", event.tone.take(24))
                }
                is LearningEvent.PracticeCompleted -> {
                    obj.put("type", "practice")
                        .put("activity", event.activityType.take(32))
                        .put("category", event.scenarioCategory.take(32))
                        .put("guided", event.wasGuided)
                        .put("turns", event.turnCount.coerceAtLeast(1))
                }
                is LearningEvent.VocabularyReviewed -> {
                    obj.put("type", "vocab")
                        .put("rating", event.reviewRating.take(16))
                }
                is LearningEvent.ListeningCompleted -> {
                    obj.put("type", "listening")
                        .put("evidence", event.comprehensionEvidence.take(24))
                        .put("guided", event.wasGuided)
                }
                is LearningEvent.SpeakingCompleted -> {
                    obj.put("type", "speaking")
                        .put("status", event.assessmentStatus.take(24))
                }
            }
            arr.put(obj)
        }
        sp.edit().putString(KEY_EVENTS_JSON, arr.toString()).apply()
    }
}
