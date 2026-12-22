package com.example.banglatranslator.data.ai

import com.example.banglatranslator.model.CoachLanguage
import com.example.banglatranslator.model.CoachSkill
import com.example.banglatranslator.model.CoachingSituation
import com.example.banglatranslator.model.LearnerProfile
import com.example.banglatranslator.model.RecurringError
import com.example.banglatranslator.model.TutorMessage

data class ContextRetrievalRequest(
    val language: CoachLanguage,
    val skill: CoachSkill,
    val situation: CoachingSituation,
    val profile: LearnerProfile,
    val history: List<TutorMessage>,
    val recurringErrors: List<RecurringError>,
    val maxHistoryTurns: Int = 8,
    val maxHistoryChars: Int = 3200,
    val maxRecurringErrors: Int = 3
)

data class RetrievedLearnerContext(
    val filteredHistory: List<TutorMessage>,
    val relevantErrors: List<RecurringError>,
    val sanitizedProfile: LearnerProfile,
    val droppedErrorCount: Int,
    val droppedHistoryCount: Int,
    val totalHistoryChars: Int
)

/**
 * Bounded context retrieval policy applied before AI generation.
 * Ensures only language-relevant errors, sanitized profile fields,
 * and a character-budgeted slice of conversation history enter prompts.
 */
object LearnerContextRetriever {

    private const val MAX_GOAL_CHARS = 240
    private const val MAX_LEVEL_CHARS = 80
    private const val MAX_PREFS_CHARS = 240
    private const val MAX_EXPERIENCE_CHARS = 320
    private const val MAX_SINGLE_TURN_CHARS = 800

    fun retrieve(request: ContextRetrievalRequest): RetrievedLearnerContext {
        val sanitizedProfile = LearnerProfile(
            goal = request.profile.goal.trim().take(MAX_GOAL_CHARS),
            currentLevel = request.profile.currentLevel.trim().take(MAX_LEVEL_CHARS),
            learningPreferences = request.profile.learningPreferences.trim().take(MAX_PREFS_CHARS),
            avoid = request.profile.avoid.trim().take(MAX_PREFS_CHARS),
            supportLanguage = request.profile.supportLanguage.trim().ifBlank { "Bangla" }.take(40),
            individualExperience = request.profile.individualExperience.trim().take(MAX_EXPERIENCE_CHARS),
            selfBelief = request.profile.selfBelief.trim().take(MAX_GOAL_CHARS),
            speakingBehavior = request.profile.speakingBehavior.trim().take(MAX_GOAL_CHARS),
            motivation = request.profile.motivation.trim().take(MAX_GOAL_CHARS)
        )

        // Strictly scope recurring errors to the active target language;
        // rank same-skill & same-task-condition evidence first, then occurrences.
        val languageScoped = request.recurringErrors.filter { it.language == request.language }
        val rankedErrors = languageScoped.sortedWith(
            compareByDescending<RecurringError> { it.skill == request.skill }
                .thenByDescending { it.situation.sameTaskConditions(request.situation) }
                .thenByDescending { it.occurrences }
        )
        val keptErrors = rankedErrors.take(request.maxRecurringErrors.coerceAtLeast(0))
        val droppedErrorCount = (request.recurringErrors.size - keptErrors.size).coerceAtLeast(0)

        // Walk backward from the most recent turns until either turn or char budget is met.
        val selectedReversed = mutableListOf<TutorMessage>()
        var charTotal = 0
        val nonBlank = request.history.filter { it.text.isNotBlank() }
        val turnLimit = request.maxHistoryTurns.coerceAtLeast(0)
        val charLimit = request.maxHistoryChars.coerceAtLeast(0)

        for (msg in nonBlank.asReversed()) {
            if (selectedReversed.size >= turnLimit) break
            val clippedText = msg.text.trim().take(MAX_SINGLE_TURN_CHARS)
            if (clippedText.isEmpty()) continue
            val nextTotal = charTotal + clippedText.length
            if (selectedReversed.isNotEmpty() && nextTotal > charLimit) break
            if (selectedReversed.isEmpty() && clippedText.length > charLimit) {
                selectedReversed.add(msg.copy(text = clippedText.take(charLimit)))
                charTotal = charLimit
                break
            }
            selectedReversed.add(msg.copy(text = clippedText))
            charTotal = nextTotal
        }

        val keptHistory = selectedReversed.asReversed()
        val droppedHistoryCount = (request.history.size - keptHistory.size).coerceAtLeast(0)

        return RetrievedLearnerContext(
            filteredHistory = keptHistory,
            relevantErrors = keptErrors,
            sanitizedProfile = sanitizedProfile,
            droppedErrorCount = droppedErrorCount,
            droppedHistoryCount = droppedHistoryCount,
            totalHistoryChars = charTotal
        )
    }
}
