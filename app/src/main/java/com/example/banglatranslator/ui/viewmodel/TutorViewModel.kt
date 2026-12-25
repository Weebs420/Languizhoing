package com.example.banglatranslator.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.banglatranslator.data.tutor.ObjectiveProgressSummary
import com.example.banglatranslator.data.tutor.RecurringErrorEntity
import com.example.banglatranslator.data.tutor.TutorAssessmentPolicy
import com.example.banglatranslator.data.tutor.TutorDatabase
import com.example.banglatranslator.data.tutor.TutorRepository
import com.example.banglatranslator.model.tutor.GrammarObjective
import com.example.banglatranslator.model.tutor.ObjectiveProgressState
import com.example.banglatranslator.model.tutor.TutorApiError
import com.example.banglatranslator.model.tutor.TutorApiResult
import com.example.banglatranslator.model.tutor.TutorAssessment
import com.example.banglatranslator.model.tutor.TutorCoachStyles
import com.example.banglatranslator.model.tutor.TutorExercise
import com.example.banglatranslator.model.tutor.TutorObjectiveCatalog
import com.example.banglatranslator.model.tutor.TutorTask
import com.example.banglatranslator.model.tutor.TutorTurnResponse
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TutorSessionMessageItem(
    val id: String,
    val isLearner: Boolean,
    val task: TutorTask,
    val text: String,
    val examples: List<String> = emptyList(),
    val assessment: TutorAssessment? = null
)

data class TutorSessionUiState(
    val sessionId: String? = null,
    val selectedObjectiveId: String = TutorObjectiveCatalog.PAST_SIMPLE_REGULAR,
    val currentTask: TutorTask = TutorTask.EXPLAIN,
    val activeExercise: TutorExercise = TutorObjectiveCatalog.byId(TutorObjectiveCatalog.PAST_SIMPLE_REGULAR).guidedExercise,
    val hintRevealed: Boolean = false,
    val explanationLanguage: String = "bn",
    val coachStyleId: String = TutorCoachStyles.all.first().id,
    val historyEnabled: Boolean = true,
    val consentAccepted: Boolean = false,
    val draftInput: String = "",
    val isLoading: Boolean = false,
    val lastError: TutorApiError? = null,
    val inputValidationMessage: String? = null,
    val feed: List<TutorSessionMessageItem> = emptyList(),
    val progress: ObjectiveProgressSummary = ObjectiveProgressSummary(
        objectiveId = TutorObjectiveCatalog.PAST_SIMPLE_REGULAR,
        state = ObjectiveProgressState.NOT_ASSESSED,
        hintedAttempts = 0,
        independentAttempts = 0,
        nextReviewAt = null
    ),
    val recurringErrors: List<RecurringErrorEntity> = emptyList(),
    val statusBanner: String? = null
) {
    val activeObjective: GrammarObjective
        get() = TutorObjectiveCatalog.byId(selectedObjectiveId)
}

/**
 * Owns session UI state, deterministic task routing (EXPLAIN -> GUIDED_PRACTICE -> INDEPENDENT_PRACTICE),
 * validation guards, and retryable error recovery for the English grammar loop.
 */
class TutorViewModel(
    appContext: Context,
    private val repository: TutorRepository = TutorRepository(
        dao = TutorDatabase.getInstance(appContext).tutorSessionDao()
    )
) : ViewModel() {

    private val _uiState = MutableStateFlow(TutorSessionUiState())
    val uiState: StateFlow<TutorSessionUiState> = _uiState.asStateFlow()

    private var objectiveObserversJob: Job? = null

    init {
        viewModelScope.launch {
            val profile = repository.ensureProfile()
            val initialObjectiveId = _uiState.value.selectedObjectiveId
            val sessionId = repository.startSession(initialObjectiveId, profile.coachStyleId)
            _uiState.update {
                it.copy(
                    sessionId = sessionId,
                    explanationLanguage = profile.explanationLanguage,
                    coachStyleId = profile.coachStyleId,
                    historyEnabled = profile.historyEnabled
                )
            }
            observeObjective(initialObjectiveId)
        }
    }

    private fun observeObjective(objectiveId: String) {
        objectiveObserversJob?.cancel()
        objectiveObserversJob = viewModelScope.launch {
            launch {
                repository.observeProgressSummary(objectiveId).collect { summary ->
                    _uiState.update { it.copy(progress = summary) }
                }
            }
            launch {
                repository.observeErrors(objectiveId).collect { errors ->
                    _uiState.update { it.copy(recurringErrors = errors) }
                }
            }
        }
    }

    fun selectObjective(objectiveId: String) {
        if (!TutorObjectiveCatalog.isSupported(objectiveId)) return
        if (objectiveId == _uiState.value.selectedObjectiveId && _uiState.value.sessionId != null) return
        val objective = TutorObjectiveCatalog.byId(objectiveId)
        viewModelScope.launch {
            val sessionId = repository.startSession(objectiveId, _uiState.value.coachStyleId)
            _uiState.update {
                it.copy(
                    sessionId = sessionId,
                    selectedObjectiveId = objectiveId,
                    currentTask = TutorTask.EXPLAIN,
                    activeExercise = objective.guidedExercise,
                    hintRevealed = false,
                    feed = emptyList(),
                    lastError = null,
                    inputValidationMessage = null,
                    draftInput = "",
                    statusBanner = null
                )
            }
            observeObjective(objectiveId)
        }
    }

    fun acceptConsent() {
        _uiState.update { it.copy(consentAccepted = true) }
    }

    fun updateDraft(text: String) {
        _uiState.update {
            it.copy(
                draftInput = text.take(1000),
                inputValidationMessage = null
            )
        }
    }

    fun revealHint() {
        _uiState.update { it.copy(hintRevealed = true) }
    }

    fun setCoachStyle(styleId: String) {
        viewModelScope.launch {
            repository.updatePreferences(coachStyleId = styleId)
            _uiState.update { it.copy(coachStyleId = styleId) }
        }
    }

    fun setExplanationLanguage(code: String) {
        if (code != "bn" && code != "en") return
        viewModelScope.launch {
            repository.updatePreferences(explanationLanguage = code)
            _uiState.update { it.copy(explanationLanguage = code) }
        }
    }

    fun setHistoryEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updatePreferences(historyEnabled = enabled)
            _uiState.update {
                it.copy(
                    historyEnabled = enabled,
                    statusBanner = if (enabled) {
                        "Local turn history enabled."
                    } else {
                        "Raw turn history paused — future replies won't be saved as text."
                    }
                )
            }
        }
    }

    fun advanceTask(nextTask: TutorTask) {
        val obj = _uiState.value.activeObjective
        val nextExercise = when (nextTask) {
            TutorTask.INDEPENDENT_PRACTICE -> obj.independentExercise
            else -> obj.guidedExercise
        }
        _uiState.update {
            it.copy(
                currentTask = nextTask,
                activeExercise = nextExercise,
                hintRevealed = false,
                lastError = null,
                inputValidationMessage = null
            )
        }
    }

    fun requestLiveExplanation() {
        val state = _uiState.value
        if (state.isLoading) return
        if (!state.consentAccepted) {
            _uiState.update {
                it.copy(inputValidationMessage = "Please confirm the AI privacy notice before sending.")
            }
            return
        }
        val sessionId = state.sessionId ?: return
        submitTurnInternal(
            sessionId = sessionId,
            task = TutorTask.EXPLAIN,
            message = "Explain ${state.activeObjective.title} with clear examples.",
            promptId = null,
            hintUsed = false,
            clearDraftOnSuccess = false
        )
    }

    fun submitLearnerAnswer() {
        val state = _uiState.value
        if (state.isLoading) return
        if (!state.consentAccepted) {
            _uiState.update {
                it.copy(inputValidationMessage = "Please confirm the AI privacy notice before sending.")
            }
            return
        }
        val trimmed = state.draftInput.trim()
        if (trimmed.isEmpty()) {
            _uiState.update {
                it.copy(inputValidationMessage = "Please type your English sentence or a quick question first.")
            }
            return
        }
        val sessionId = state.sessionId ?: return
        val isQuestion = TutorAssessmentPolicy.isClarificationQuestion(trimmed)
        val effectiveTask = if (state.currentTask == TutorTask.EXPLAIN) {
            TutorTask.GUIDED_PRACTICE
        } else {
            state.currentTask
        }
        val promptId = if (isQuestion) null else state.activeExercise.promptId

        submitTurnInternal(
            sessionId = sessionId,
            task = effectiveTask,
            message = trimmed,
            promptId = promptId,
            hintUsed = state.hintRevealed || effectiveTask == TutorTask.GUIDED_PRACTICE,
            clearDraftOnSuccess = true,
            preserveExerciseOnQuestion = isQuestion
        )
    }

    fun retryLastError() {
        val state = _uiState.value
        if (state.currentTask == TutorTask.EXPLAIN && state.draftInput.isBlank()) {
            requestLiveExplanation()
        } else {
            submitLearnerAnswer()
        }
    }

    private fun submitTurnInternal(
        sessionId: String,
        task: TutorTask,
        message: String,
        promptId: String?,
        hintUsed: Boolean,
        clearDraftOnSuccess: Boolean,
        preserveExerciseOnQuestion: Boolean = false
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    lastError = null,
                    inputValidationMessage = null,
                    statusBanner = null
                )
            }
            val result = repository.submitTurn(
                sessionId = sessionId,
                task = task,
                objectiveId = _uiState.value.selectedObjectiveId,
                learnerMessage = message,
                currentPromptId = promptId,
                evidenceHintUsed = hintUsed
            )
            when (result) {
                is TutorApiResult.Failure -> {
                    // Preserve learner draft & exercise state; never mutate progress
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            lastError = result.error
                        )
                    }
                }
                is TutorApiResult.Success -> {
                    com.example.banglatranslator.data.ProductLifecycleRepository.recordDailyPractice()
                    if (task == TutorTask.GUIDED_PRACTICE || task == TutorTask.INDEPENDENT_PRACTICE) {
                        val isGuided = task != TutorTask.INDEPENDENT_PRACTICE || hintUsed
                        com.example.banglatranslator.data.intelligence.LearnerIntelligenceEngine.recordEvent(
                            com.example.banglatranslator.model.intelligence.LearningEvent.PracticeCompleted(
                                activityType = "grammar_loop",
                                scenarioCategory = "grammar",
                                wasGuided = isGuided,
                                turnCount = 1
                            )
                        )
                        com.example.banglatranslator.data.intelligence.LearnerIntelligenceEngine.markMissionStepCompleted(
                            "mission_grammar_review"
                        )
                    }
                    applySuccessResponse(
                        sentTask = task,
                        learnerMessage = message,
                        response = result.response,
                        clearDraft = clearDraftOnSuccess,
                        preserveExercise = preserveExerciseOnQuestion
                    )
                }
            }
        }
    }

    private fun applySuccessResponse(
        sentTask: TutorTask,
        learnerMessage: String,
        response: TutorTurnResponse,
        clearDraft: Boolean,
        preserveExercise: Boolean
    ) {
        _uiState.update { state ->
            val appended = buildList {
                if (sentTask != TutorTask.EXPLAIN && learnerMessage.isNotBlank()) {
                    add(
                        TutorSessionMessageItem(
                            id = "learner_${System.currentTimeMillis()}",
                            isLearner = true,
                            task = sentTask,
                            text = learnerMessage
                        )
                    )
                }
                add(
                    TutorSessionMessageItem(
                        id = response.turnId,
                        isLearner = false,
                        task = response.task,
                        text = response.message,
                        examples = response.examples,
                        assessment = response.assessment
                    )
                )
            }

            val obj = state.activeObjective
            val nextTask = when {
                preserveExercise -> state.currentTask
                sentTask == TutorTask.EXPLAIN -> TutorTask.GUIDED_PRACTICE
                sentTask == TutorTask.GUIDED_PRACTICE &&
                    response.assessment != null &&
                    TutorAssessmentPolicy.isPassingAttempt(response.assessment.criteria) ->
                    TutorTask.INDEPENDENT_PRACTICE
                else -> state.currentTask
            }
            val nextExercise = when {
                preserveExercise -> state.activeExercise
                response.exercise != null -> response.exercise
                nextTask == TutorTask.INDEPENDENT_PRACTICE -> obj.independentExercise
                else -> state.activeExercise
            }

            state.copy(
                isLoading = false,
                lastError = null,
                draftInput = if (clearDraft) "" else state.draftInput,
                feed = state.feed + appended,
                currentTask = nextTask,
                activeExercise = nextExercise,
                hintRevealed = if (nextTask != state.currentTask) false else state.hintRevealed
            )
        }
    }

    fun clearCurrentSession() {
        val currentSessionId = _uiState.value.sessionId ?: return
        val objective = _uiState.value.activeObjective
        viewModelScope.launch {
            repository.clearSession(currentSessionId)
            val newSessionId = repository.startSession(objective.id, _uiState.value.coachStyleId)
            _uiState.update {
                it.copy(
                    sessionId = newSessionId,
                    currentTask = TutorTask.EXPLAIN,
                    activeExercise = objective.guidedExercise,
                    hintRevealed = false,
                    feed = emptyList(),
                    draftInput = "",
                    lastError = null,
                    statusBanner = "Session cleared. Saved attempts remain in local progress."
                )
            }
        }
    }

    fun resetAllRecords() {
        val objective = _uiState.value.activeObjective
        viewModelScope.launch {
            repository.resetAllRecords()
            val newSessionId = repository.startSession(objective.id, _uiState.value.coachStyleId)
            _uiState.update {
                it.copy(
                    sessionId = newSessionId,
                    currentTask = TutorTask.EXPLAIN,
                    activeExercise = objective.guidedExercise,
                    hintRevealed = false,
                    feed = emptyList(),
                    draftInput = "",
                    lastError = null,
                    statusBanner = "All local tutor sessions, attempts, and recurring errors were reset."
                )
            }
        }
    }

    fun dismissStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }
}
