package com.example.banglatranslator.data.tutor

import com.example.banglatranslator.model.tutor.CriterionScore
import com.example.banglatranslator.model.tutor.LearningEvidence
import com.example.banglatranslator.model.tutor.TutorApiResult
import com.example.banglatranslator.model.tutor.TutorObjectiveCatalog
import com.example.banglatranslator.model.tutor.TutorTask
import com.example.banglatranslator.model.tutor.TutorTurnRequest
import com.example.banglatranslator.model.tutor.TutorTurnResponse
import com.example.banglatranslator.model.tutor.TutorTurnRole
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Coordinates the HTTPS tutor backend, Room persistence, and deterministic assessment policy.
 * - Keeps raw turn text out of SQLite when historyEnabled is false.
 * - Never writes an assessment or mastery update on failed/invalid backend responses.
 */
class TutorRepository(
    private val dao: TutorSessionDao,
    private val apiClient: TutorApiClient = TutorApiClient(
        authTokenProvider = { fetchFirebaseIdToken() }
    )
) {
    val profileFlow: Flow<LearnerProfileEntity?> = dao.observeProfile()

    fun observeTurns(sessionId: String): Flow<List<TutorTurnEntity>> = dao.observeTurns(sessionId)

    fun observeProgressSummary(objectiveId: String): Flow<ObjectiveProgressSummary> =
        combine(
            dao.observeAttemptsForObjective(objectiveId),
            dao.observeAllCriterionResults()
        ) { attempts, allCriteria ->
            val byAttempt = allCriteria.groupBy { it.attemptId }
            val records = attempts.map { attempt ->
                AttemptEvidenceRecord(
                    attemptId = attempt.id,
                    objectiveId = attempt.objectiveId,
                    promptId = attempt.promptId,
                    evidence = LearningEvidence.entries.firstOrNull { it.name == attempt.evidence }
                        ?: LearningEvidence.HINTED,
                    evaluatedAt = attempt.evaluatedAt,
                    criterionScores = byAttempt[attempt.id].orEmpty().map {
                        CriterionScore(it.criterionId, it.score, it.evidenceText)
                    }
                )
            }
            TutorAssessmentPolicy.evaluateProgress(objectiveId, records)
        }

    fun observeErrors(objectiveId: String): Flow<List<RecurringErrorEntity>> =
        dao.observeErrorsForObjective(objectiveId)

    suspend fun ensureProfile(): LearnerProfileEntity {
        val existing = dao.getProfile()
        if (existing != null) return existing
        val created = LearnerProfileEntity(
            id = UUID.randomUUID().toString(),
            targetLanguage = "en",
            explanationLanguage = "bn",
            levelHint = null,
            historyEnabled = true,
            coachStyleId = "clear_direct",
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertProfile(created)
        return created
    }

    suspend fun updatePreferences(
        explanationLanguage: String? = null,
        coachStyleId: String? = null,
        historyEnabled: Boolean? = null,
        levelHint: String? = null
    ): LearnerProfileEntity {
        val current = ensureProfile()
        val updated = current.copy(
            explanationLanguage = explanationLanguage ?: current.explanationLanguage,
            coachStyleId = coachStyleId ?: current.coachStyleId,
            historyEnabled = historyEnabled ?: current.historyEnabled,
            levelHint = if (levelHint != null) levelHint.trim().ifBlank { null } else current.levelHint,
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertProfile(updated)
        return updated
    }

    suspend fun startSession(objectiveId: String, coachStyleId: String): String {
        val sessionId = UUID.randomUUID().toString()
        dao.upsertSession(
            TutorSessionEntity(
                id = sessionId,
                objectiveId = objectiveId,
                startedAt = System.currentTimeMillis(),
                endedAt = null,
                coachStyleId = coachStyleId
            )
        )
        return sessionId
    }

    suspend fun submitTurn(
        sessionId: String,
        task: TutorTask,
        objectiveId: String,
        learnerMessage: String,
        currentPromptId: String?,
        evidenceHintUsed: Boolean
    ): TutorApiResult {
        val profile = ensureProfile()
        val recentErrorCodes = dao.getOpenErrorCodes(objectiveId).map { it.errorCode }

        val request = TutorTurnRequest(
            sessionId = sessionId,
            task = task,
            objectiveId = objectiveId,
            learnerMessage = learnerMessage.trim(),
            targetLanguage = profile.targetLanguage,
            explanationLanguage = profile.explanationLanguage,
            levelHint = profile.levelHint,
            coachStyleId = profile.coachStyleId,
            recentErrorCodes = recentErrorCodes,
            currentPromptId = currentPromptId,
            evidenceHintUsed = evidenceHintUsed
        )

        val result = apiClient.submitTurn(request)
        if (result is TutorApiResult.Failure) {
            // Never record an assessment or turn mutation when backend fails
            return result
        }

        val response = (result as TutorApiResult.Success).response
        val now = System.currentTimeMillis()

        // Only persist raw turn text when learner history is enabled
        if (profile.historyEnabled) {
            var nextSeq = dao.getMaxSequence(sessionId)
            if (request.learnerMessage.isNotEmpty()) {
                nextSeq += 1
                dao.insertTurn(
                    TutorTurnEntity(
                        id = UUID.randomUUID().toString(),
                        sessionId = sessionId,
                        sequence = nextSeq,
                        role = TutorTurnRole.LEARNER.name,
                        task = task.name,
                        text = request.learnerMessage,
                        promptVersion = response.promptVersion,
                        createdAt = now
                    )
                )
            }
            nextSeq += 1
            dao.insertTurn(
                TutorTurnEntity(
                    id = response.turnId,
                    sessionId = sessionId,
                    sequence = nextSeq,
                    role = TutorTurnRole.TUTOR.name,
                    task = response.task.name,
                    text = response.message,
                    promptVersion = response.promptVersion,
                    createdAt = now + 1
                )
            )
        }

        // Persist validated assessment strictly inside a transaction
        val assessment = response.assessment
        if (assessment != null && !currentPromptId.isNullOrBlank()) {
            val objective = TutorObjectiveCatalog.byId(objectiveId)
            if (TutorAssessmentPolicy.validateAssessment(assessment, objective)) {
                val safeEvidence =
                    if (task == TutorTask.INDEPENDENT_PRACTICE && !evidenceHintUsed) {
                        assessment.evidence
                    } else {
                        LearningEvidence.HINTED
                    }
                val attemptId = UUID.randomUUID().toString()
                val attemptEntity = LearningAttemptEntity(
                    id = attemptId,
                    sessionId = sessionId,
                    objectiveId = objectiveId,
                    promptId = currentPromptId,
                    evidence = safeEvidence.name,
                    evaluatedAt = now,
                    rubricVersion = objective.rubricVersion
                )
                val criterionEntities = assessment.criteria.map {
                    CriterionResultEntity(
                        attemptId = attemptId,
                        criterionId = it.criterionId,
                        score = it.score,
                        evidenceText = it.evidenceText
                    )
                }
                val errorCodes = TutorAssessmentPolicy.deriveErrorCodes(objectiveId, assessment.criteria)
                dao.recordValidatedAttempt(attemptEntity, criterionEntities, errorCodes)
            }
        }

        return TutorApiResult.Success(response)
    }

    suspend fun clearSession(sessionId: String) {
        dao.clearSession(sessionId)
    }

    suspend fun resetAllRecords() {
        dao.resetAllTutorRecords()
    }

    companion object {
        private suspend fun fetchFirebaseIdToken(): String? = runCatching {
            val user = FirebaseAuth.getInstance().currentUser ?: return null
            user.getIdToken(false).await().token
        }.getOrNull()
    }
}
