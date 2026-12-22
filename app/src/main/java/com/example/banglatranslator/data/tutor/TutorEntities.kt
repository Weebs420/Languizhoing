package com.example.banglatranslator.data.tutor

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entities matching Section 4 of the Bhasha AI Tutor technical specification.
 * All timestamps are stored as UTC epoch milliseconds.
 */

@Entity(tableName = "learner_profile")
data class LearnerProfileEntity(
    @PrimaryKey val id: String,
    val targetLanguage: String,
    val explanationLanguage: String,
    val levelHint: String?,
    val historyEnabled: Boolean,
    val coachStyleId: String,
    val updatedAt: Long
)

@Entity(
    tableName = "tutor_session",
    indices = [
        Index(value = ["objectiveId"]),
        Index(value = ["startedAt"])
    ]
)
data class TutorSessionEntity(
    @PrimaryKey val id: String,
    val objectiveId: String,
    val startedAt: Long,
    val endedAt: Long?,
    val coachStyleId: String
)

@Entity(
    tableName = "tutor_turn",
    foreignKeys = [
        ForeignKey(
            entity = TutorSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["sessionId", "sequence"]),
        Index(value = ["createdAt"])
    ]
)
data class TutorTurnEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val sequence: Int,
    val role: String,
    val task: String,
    val text: String,
    val promptVersion: String,
    val createdAt: Long
)

@Entity(
    tableName = "learning_attempt",
    foreignKeys = [
        ForeignKey(
            entity = TutorSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["sessionId"]),
        Index(value = ["objectiveId", "evaluatedAt"])
    ]
)
data class LearningAttemptEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val objectiveId: String,
    val promptId: String,
    val evidence: String,
    val evaluatedAt: Long,
    val rubricVersion: String
)

@Entity(
    tableName = "criterion_result",
    primaryKeys = ["attemptId", "criterionId"],
    foreignKeys = [
        ForeignKey(
            entity = LearningAttemptEntity::class,
            parentColumns = ["id"],
            childColumns = ["attemptId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["attemptId"])
    ]
)
data class CriterionResultEntity(
    val attemptId: String,
    val criterionId: String,
    val score: Int,
    val evidenceText: String
)

@Entity(
    tableName = "recurring_error",
    indices = [
        Index(value = ["objectiveId"]),
        Index(value = ["lastSeenAt"])
    ]
)
data class RecurringErrorEntity(
    @PrimaryKey val errorCode: String,
    val objectiveId: String,
    val occurrenceCount: Int,
    val firstSeenAt: Long,
    val lastSeenAt: Long,
    val status: String
)
