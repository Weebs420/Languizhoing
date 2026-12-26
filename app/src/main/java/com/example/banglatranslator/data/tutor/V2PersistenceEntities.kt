package com.example.banglatranslator.data.tutor

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room v2 entities adding durable local persistence for pending metadata-only events,
 * suggestion preference feedback, daily mission completion, and communication attempts.
 * Zero raw learner prompts, transcripts, or audio blobs are stored in analytics tables.
 */

@Entity(
    tableName = "pending_learning_event",
    indices = [
        Index(value = ["verificationState"]),
        Index(value = ["createdAtEpochMs"])
    ]
)
data class PendingLearningEventEntity(
    @PrimaryKey val idempotencyKey: String,
    val eventName: String,
    val targetLanguage: String,
    val assistanceLevel: String,
    val verificationState: String,
    val createdAtEpochMs: Long
)

@Entity(
    tableName = "recommendation_feedback",
    indices = [
        Index(value = ["recommendationKey"]),
        Index(value = ["recordedAtEpochMs"])
    ]
)
data class RecommendationFeedbackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val recommendationKey: String,
    val option: String,
    val recordedAtEpochMs: Long
)

@Entity(tableName = "daily_mission_state")
data class DailyMissionStateEntity(
    @PrimaryKey val localDayIndex: Long,
    val completedStepIdsCsv: String,
    val updatedAtEpochMs: Long
)

@Entity(
    tableName = "communication_attempt",
    indices = [
        Index(value = ["scenarioId"]),
        Index(value = ["createdAtEpochMs"])
    ]
)
data class CommunicationAttemptEntity(
    @PrimaryKey val id: String,
    val scenarioId: String,
    val assistanceMode: String,
    val outcomeStatus: String,
    val evidenceOrigin: String,
    val createdAtEpochMs: Long
)
