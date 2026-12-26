package com.example.banglatranslator.analytics

import com.example.banglatranslator.data.intelligence.PendingLearningEvent
import com.example.banglatranslator.onboarding.LearnerOnboardingPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * Produces a privacy-safe JSON summary of coarse learner metadata only.
 * Never includes raw sentences, translations, prompts, transcripts, emails, or tokens.
 */
object LearnerMetadataExporter {

    fun buildSafeExportJson(
        onboardingPrefs: LearnerOnboardingPreferences,
        completedFunnelStages: Set<LearningFunnelStage>,
        pendingEvents: List<PendingLearningEvent>,
        feedbackRecords: List<RecommendationFeedbackRecord>,
        weeklyIndependentDemonstrations: Int,
        exportedAtMs: Long = System.currentTimeMillis()
    ): String {
        val sortedStages = completedFunnelStages
            .sortedBy { it.order }
            .map { it.name }

        val eventTypes = pendingEvents
            .map { it.event.eventName }
            .groupingBy { it }
            .eachCount()

        val eventTypesJson = JSONObject()
        eventTypes.toSortedMap().forEach { (eventName, count) ->
            eventTypesJson.put(eventName, count)
        }

        val feedbackOptionCounts = feedbackRecords
            .map { it.option.name }
            .groupingBy { it }
            .eachCount()

        val feedbackBreakdownJson = JSONObject()
        feedbackOptionCounts.toSortedMap().forEach { (option, count) ->
            feedbackBreakdownJson.put(option, count)
        }

        val root = JSONObject().apply {
            put("schemaVersion", 1)
            put("exportedAtMs", exportedAtMs)
            put("containsRawLearnerText", false)
            put("primaryLanguageCode", onboardingPrefs.primaryLanguageCode)
            put("targetLanguageCode", onboardingPrefs.targetLanguageCode)
            put("learningGoal", onboardingPrefs.learningGoal.name)
            put("dailyMinutes", onboardingPrefs.dailyMinutes)
            put("completedFunnelStages", JSONArray(sortedStages))
            put("pendingEventCount", pendingEvents.size)
            put("pendingEventTypes", eventTypesJson)
            put("feedbackCount", feedbackRecords.size)
            put("feedbackBreakdown", feedbackBreakdownJson)
            put("weeklyIndependentDemonstrations", weeklyIndependentDemonstrations.coerceAtLeast(0))
        }
        return root.toString(2)
    }
}
