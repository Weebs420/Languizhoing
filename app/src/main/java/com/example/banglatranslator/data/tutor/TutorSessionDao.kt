package com.example.banglatranslator.data.tutor

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TutorSessionDao {
    @Query("SELECT * FROM learner_profile LIMIT 1")
    fun observeProfile(): Flow<LearnerProfileEntity?>

    @Query("SELECT * FROM learner_profile LIMIT 1")
    suspend fun getProfile(): LearnerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: LearnerProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: TutorSessionEntity)

    @Query("UPDATE tutor_session SET endedAt = :endedAt WHERE id = :sessionId")
    suspend fun endSession(sessionId: String, endedAt: Long)

    @Query("SELECT * FROM tutor_turn WHERE sessionId = :sessionId ORDER BY sequence ASC")
    fun observeTurns(sessionId: String): Flow<List<TutorTurnEntity>>

    @Query("SELECT COALESCE(MAX(sequence), 0) FROM tutor_turn WHERE sessionId = :sessionId")
    suspend fun getMaxSequence(sessionId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTurn(turn: TutorTurnEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: LearningAttemptEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCriterionResults(results: List<CriterionResultEntity>)

    @Query("SELECT * FROM learning_attempt WHERE objectiveId = :objectiveId ORDER BY evaluatedAt ASC")
    fun observeAttemptsForObjective(objectiveId: String): Flow<List<LearningAttemptEntity>>

    @Query("SELECT * FROM learning_attempt ORDER BY evaluatedAt ASC")
    fun observeAllAttempts(): Flow<List<LearningAttemptEntity>>

    @Query("SELECT * FROM criterion_result")
    fun observeAllCriterionResults(): Flow<List<CriterionResultEntity>>

    @Query("SELECT * FROM criterion_result WHERE attemptId = :attemptId")
    suspend fun getCriterionResults(attemptId: String): List<CriterionResultEntity>

    @Query("SELECT * FROM recurring_error WHERE objectiveId = :objectiveId ORDER BY lastSeenAt DESC")
    fun observeErrorsForObjective(objectiveId: String): Flow<List<RecurringErrorEntity>>

    @Query("SELECT * FROM recurring_error WHERE errorCode = :errorCode LIMIT 1")
    suspend fun getRecurringError(errorCode: String): RecurringErrorEntity?

    @Query("SELECT * FROM recurring_error WHERE objectiveId = :objectiveId AND status = 'OPEN' ORDER BY lastSeenAt DESC LIMIT 5")
    suspend fun getOpenErrorCodes(objectiveId: String): List<RecurringErrorEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecurringError(error: RecurringErrorEntity)

    @Transaction
    suspend fun recordValidatedAttempt(
        attempt: LearningAttemptEntity,
        criteria: List<CriterionResultEntity>,
        errorCodes: List<String>
    ) {
        insertAttempt(attempt)
        insertCriterionResults(criteria)
        errorCodes.forEach { code ->
            val existing = getRecurringError(code)
            if (existing != null) {
                upsertRecurringError(
                    existing.copy(
                        occurrenceCount = existing.occurrenceCount + 1,
                        lastSeenAt = attempt.evaluatedAt,
                        status = "OPEN"
                    )
                )
            } else {
                upsertRecurringError(
                    RecurringErrorEntity(
                        errorCode = code,
                        objectiveId = attempt.objectiveId,
                        occurrenceCount = 1,
                        firstSeenAt = attempt.evaluatedAt,
                        lastSeenAt = attempt.evaluatedAt,
                        status = "OPEN"
                    )
                )
            }
        }
    }

    @Query("DELETE FROM tutor_turn WHERE sessionId = :sessionId")
    suspend fun deleteTurnsForSession(sessionId: String)

    @Query("DELETE FROM tutor_session WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: String)

    @Transaction
    suspend fun clearSession(sessionId: String) {
        deleteTurnsForSession(sessionId)
        deleteSession(sessionId)
    }

    @Query("DELETE FROM criterion_result")
    suspend fun deleteAllCriterionResults()

    @Query("DELETE FROM learning_attempt")
    suspend fun deleteAllAttempts()

    @Query("DELETE FROM tutor_turn")
    suspend fun deleteAllTurns()

    @Query("DELETE FROM tutor_session")
    suspend fun deleteAllSessions()

    @Query("DELETE FROM recurring_error")
    suspend fun deleteAllRecurringErrors()

    @Transaction
    suspend fun resetAllTutorRecords() {
        deleteAllCriterionResults()
        deleteAllAttempts()
        deleteAllTurns()
        deleteAllSessions()
        deleteAllRecurringErrors()
    }

    // Room v2 durable analytics, preference feedback, daily mission & attempt queries
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPendingEvent(event: PendingLearningEventEntity)

    @Query("SELECT * FROM pending_learning_event WHERE verificationState = 'LOCAL_RECORDED' ORDER BY createdAtEpochMs ASC")
    suspend fun getLocalPendingEvents(): List<PendingLearningEventEntity>

    @Query("UPDATE pending_learning_event SET verificationState = 'SERVER_VERIFIED' WHERE idempotencyKey IN (:keys)")
    suspend fun markEventsServerVerified(keys: List<String>)

    @Query("DELETE FROM pending_learning_event WHERE verificationState = 'LOCAL_RECORDED'")
    suspend fun clearLocalPendingEvents(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecommendationFeedback(record: RecommendationFeedbackEntity): Long

    @Query("SELECT * FROM recommendation_feedback ORDER BY recordedAtEpochMs DESC LIMIT 100")
    suspend fun getRecentRecommendationFeedback(): List<RecommendationFeedbackEntity>

    @Query("DELETE FROM recommendation_feedback")
    suspend fun clearRecommendationFeedback(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyMissionState(state: DailyMissionStateEntity)

    @Query("SELECT * FROM daily_mission_state WHERE localDayIndex = :localDayIndex LIMIT 1")
    suspend fun getDailyMissionState(localDayIndex: Long): DailyMissionStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunicationAttempt(attempt: CommunicationAttemptEntity)

    @Query("SELECT * FROM communication_attempt ORDER BY createdAtEpochMs DESC LIMIT 200")
    suspend fun getRecentCommunicationAttempts(): List<CommunicationAttemptEntity>
}
