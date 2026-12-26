package com.example.banglatranslator.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.banglatranslator.data.AiTutorCloudRepository
import com.example.banglatranslator.data.ai.AiOrchestrator
import com.example.banglatranslator.data.AiTutorLocalStore
import com.example.banglatranslator.data.FlashcardSrsRepository
import com.example.banglatranslator.data.ProcessingLevelRepository
import com.example.banglatranslator.data.ProductLifecycleRepository
import com.example.banglatranslator.data.intelligence.CorrectionIntensity
import com.example.banglatranslator.data.intelligence.TutorTeachingMode
import com.example.banglatranslator.model.AgentTeachingExperience
import com.example.banglatranslator.model.CoachLanguage
import com.example.banglatranslator.model.CoachOperatingState
import com.example.banglatranslator.model.CoachSkill
import com.example.banglatranslator.model.CoachingSituation
import com.example.banglatranslator.model.CopingStrategy
import com.example.banglatranslator.model.EvidenceSource
import com.example.banglatranslator.model.LearnerKnowledgeProfile
import com.example.banglatranslator.model.LearnerMomentState
import com.example.banglatranslator.model.LearnerProfile
import com.example.banglatranslator.model.LearnerStressPreference
import com.example.banglatranslator.model.LearnerUnderstanding
import com.example.banglatranslator.model.ObservableAvoidance
import com.example.banglatranslator.model.RecurringError
import com.example.banglatranslator.model.ReplyFeedback
import com.example.banglatranslator.model.TargetLanguage
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.model.TutorCorrection
import com.example.banglatranslator.model.TutorMessage
import com.example.banglatranslator.model.TutorMessageRole
import com.example.banglatranslator.model.TutorPersona
import com.example.banglatranslator.model.TutorProgressSnapshot
import com.example.banglatranslator.model.TutorResponseBlock
import com.example.banglatranslator.model.TutorSponsorAd
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface TutorSyncStatus {
    data object Idle : TutorSyncStatus
    data object Syncing : TutorSyncStatus
    data class Synced(val label: String) : TutorSyncStatus
    data class Error(val message: String) : TutorSyncStatus
}

data class AiTutorUiState(
    val messages: List<TutorMessage> = emptyList(),
    val messageCorrections: Map<Long, List<TutorCorrection>> = emptyMap(),
    val messageBlocks: Map<Long, List<TutorResponseBlock>> = emptyMap(),
    val builtInPersonas: List<TutorPersona> = AiTutorLocalStore.builtInPersonas,
    val customPersonas: List<TutorPersona> = emptyList(),
    val activePersonaId: String = "conversation",
    val language: CoachLanguage = CoachLanguage.ENGLISH,
    val skill: CoachSkill = CoachSkill.SPEAKING,
    val situation: CoachingSituation = CoachingSituation(),
    val learnerProfile: LearnerProfile = LearnerProfile(),
    val progressSnapshot: TutorProgressSnapshot = TutorProgressSnapshot(),
    val recurringErrors: List<RecurringError> = emptyList(),
    val isSending: Boolean = false,
    val statusNotice: String? = null,
    val lastReplyCloudPowered: Boolean? = null,
    val repliesSinceAd: Int = 0,
    val bannerAdIndex: Int = 0,
    val pendingSponsorBreak: TutorSponsorAd? = null,
    val syncStatus: TutorSyncStatus = TutorSyncStatus.Idle,
    val currentUserUid: String? = null,
    val currentUserEmail: String? = null,
    val composerPrefill: String? = null,
    val messageFeedback: Map<Long, ReplyFeedback> = emptyMap(),
    val teachingExperience: Map<String, AgentTeachingExperience> = emptyMap(),
    val teachingMode: TutorTeachingMode = TutorTeachingMode.FRIENDLY_TUTOR,
    val correctionIntensity: CorrectionIntensity = CorrectionIntensity.BALANCED
) {
    val allPersonas: List<TutorPersona> get() = builtInPersonas + customPersonas
    val activePersona: TutorPersona
        get() = allPersonas.firstOrNull { it.id == activePersonaId } ?: builtInPersonas.first()
    val currentBannerAd: TutorSponsorAd
        get() = AiTutorLocalStore.sponsorAds[bannerAdIndex % AiTutorLocalStore.sponsorAds.size]
    val repliesUntilSponsorBreak: Int
        get() = (REPLIES_PER_SPONSOR_BREAK - (repliesSinceAd % REPLIES_PER_SPONSOR_BREAK)).coerceAtLeast(1)
    val operatingState: CoachOperatingState
        get() = CoachOperatingState.derive(
            personaId = activePersonaId,
            skill = skill,
            situation = situation,
            recurringErrors = recurringErrors
        )
    val learnerUnderstanding: LearnerUnderstanding
        get() = LearnerUnderstanding(
            selfReportedProfile = learnerProfile,
            learnerSharedExperience = learnerProfile.individualExperience,
            observedPerformance = progressSnapshot,
            observedRecurringErrors = recurringErrors
        )
    val activePersonaExperience: AgentTeachingExperience
        get() = teachingExperience[activePersonaId] ?: AgentTeachingExperience(personaId = activePersonaId)
    val learnerKnowledgeProfile: LearnerKnowledgeProfile
        get() {
            val topPattern = recurringErrors
                .filter { it.language == language }
                .maxByOrNull { it.occurrences }
                ?.let { "${it.pattern} (${it.occurrences}x)" }
                ?: recurringErrors.maxByOrNull { it.occurrences }
                    ?.let { "${it.pattern} (${it.occurrences}x)" }
                ?: "No recurring slip observed yet"
            return LearnerKnowledgeProfile(
                selfBelief = learnerProfile.selfBelief,
                learningPreference = learnerProfile.learningPreferences,
                observedPattern = topPattern,
                speakingBehavior = learnerProfile.speakingBehavior,
                motivation = learnerProfile.motivation,
                evidenceSource = EvidenceSource.SELF_REPORTED
            )
        }

    companion object {
        const val REPLIES_PER_SPONSOR_BREAK = 6
    }
}

class AiTutorViewModel(
    private val appContext: Context,
    private val cloudRepository: AiTutorCloudRepository = AiTutorCloudRepository(appContext)
) : ViewModel() {

    private val auth: FirebaseAuth = Firebase.auth
    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        _uiState.update {
            it.copy(
                currentUserUid = user?.uid,
                currentUserEmail = user?.email,
                syncStatus = if (user == null) TutorSyncStatus.Idle else it.syncStatus
            )
        }
    }

    private val _uiState = MutableStateFlow(AiTutorUiState())
    val uiState: StateFlow<AiTutorUiState> = _uiState.asStateFlow()
    private val countedSessionKeys = mutableSetOf<String>()

    init {
        AiTutorLocalStore.init(appContext)
        ProductLifecycleRepository.init(appContext)
        FlashcardSrsRepository.init(appContext)
        ProcessingLevelRepository.init(appContext)
        auth.addAuthStateListener(authListener)
        loadFromLocal()
        val pedagogyPrefs = appContext.getSharedPreferences("bhasha_tutor_pedagogy_prefs", Context.MODE_PRIVATE)
        val savedMode = TutorTeachingMode.entries.firstOrNull { it.id == pedagogyPrefs.getString("mode", null) }
            ?: TutorTeachingMode.FRIENDLY_TUTOR
        val savedIntensity = CorrectionIntensity.entries.firstOrNull { it.id == pedagogyPrefs.getString("intensity", null) }
            ?: CorrectionIntensity.BALANCED
        _uiState.update { it.copy(teachingMode = savedMode, correctionIntensity = savedIntensity) }
        refreshProgressSnapshot()
    }

    override fun onCleared() {
        auth.removeAuthStateListener(authListener)
        super.onCleared()
    }

    private fun loadFromLocal() {
        val currentUser = auth.currentUser
        _uiState.update {
            it.copy(
                messages = AiTutorLocalStore.loadMessages(),
                messageCorrections = AiTutorLocalStore.loadCorrectionsMap(),
                messageBlocks = AiTutorLocalStore.loadBlocksMap(),
                customPersonas = AiTutorLocalStore.loadCustomPersonas(),
                activePersonaId = AiTutorLocalStore.loadActivePersonaId(),
                language = AiTutorLocalStore.loadActiveLanguage(),
                skill = AiTutorLocalStore.loadActiveSkill(),
                situation = AiTutorLocalStore.loadSituation(),
                learnerProfile = AiTutorLocalStore.loadLearnerProfile(),
                recurringErrors = AiTutorLocalStore.loadRecurringErrors(),
                repliesSinceAd = AiTutorLocalStore.loadRepliesSinceAd(),
                messageFeedback = AiTutorLocalStore.loadMessageFeedback(),
                teachingExperience = AiTutorLocalStore.loadTeachingExperience(),
                currentUserUid = currentUser?.uid,
                currentUserEmail = currentUser?.email
            )
        }
    }

    fun refreshProgressSnapshot() {
        val retention = ProductLifecycleRepository.retentionSnapshot.value
        val srsProgress = FlashcardSrsRepository.progressMap.value
        val masteredWords = srsProgress.values.count { it.repetitions >= 2 || it.intervalDays >= 3 }
        val snapshot = TutorProgressSnapshot(
            practiceActions = retention.totalPracticeActions,
            flashcardReviews = FlashcardSrsRepository.totalReviews.value,
            masteredWords = masteredWords,
            goalMatches = ProcessingLevelRepository.goalMatchConfirmations.value,
            streakDays = retention.currentStreakDays
        )
        _uiState.update { it.copy(progressSnapshot = snapshot) }
    }

    fun selectPersona(personaId: String) {
        AiTutorLocalStore.saveActivePersonaId(personaId)
        _uiState.update { it.copy(activePersonaId = personaId) }
    }

    fun saveCustomPersona(persona: TutorPersona): String? {
        val trimmedName = persona.name.trim()
        if (trimmedName.isEmpty()) return "Please enter a persona name."
        val cleaned = persona.copy(
            id = persona.id.ifBlank { "custom_${System.currentTimeMillis()}" },
            name = trimmedName.take(80),
            roleDescription = persona.roleDescription.trim().ifBlank { "Custom AI language coach" }.take(300),
            teachingStyle = persona.teachingStyle.trim().ifBlank { "Supportive, practical coaching" }.take(500),
            isCustom = true,
            behavioralSpecification = persona.behavioralSpecification.trim().take(800)
        )
        val updated = _uiState.value.customPersonas
            .filterNot { it.id == cleaned.id } + cleaned
        AiTutorLocalStore.saveCustomPersonas(updated)
        AiTutorLocalStore.saveActivePersonaId(cleaned.id)
        _uiState.update {
            it.copy(
                customPersonas = updated,
                activePersonaId = cleaned.id,
                statusNotice = "Saved persona \"${cleaned.name}\"."
            )
        }
        return null
    }

    fun deleteCustomPersona(personaId: String) {
        val updated = _uiState.value.customPersonas.filterNot { it.id == personaId }
        val nextActive = if (_uiState.value.activePersonaId == personaId) "conversation" else _uiState.value.activePersonaId
        AiTutorLocalStore.saveCustomPersonas(updated)
        AiTutorLocalStore.saveActivePersonaId(nextActive)
        _uiState.update {
            it.copy(
                customPersonas = updated,
                activePersonaId = nextActive,
                statusNotice = "Custom persona removed."
            )
        }
        if (auth.currentUser != null) {
            viewModelScope.launch {
                cloudRepository.deletePersona(personaId)
            }
        }
    }

    fun updateSessionConfig(
        language: CoachLanguage = _uiState.value.language,
        skill: CoachSkill = _uiState.value.skill,
        situation: CoachingSituation = _uiState.value.situation
    ) {
        AiTutorLocalStore.saveActiveLanguage(language)
        AiTutorLocalStore.saveActiveSkill(skill)
        AiTutorLocalStore.saveSituation(situation)
        _uiState.update { it.copy(language = language, skill = skill, situation = situation) }
    }

    fun updateMomentState(momentState: LearnerMomentState) {
        val updatedSituation = _uiState.value.situation.copy(learnerMomentState = momentState)
        AiTutorLocalStore.saveSituation(updatedSituation)
        _uiState.update { it.copy(situation = updatedSituation) }
    }

    fun updateStressPreference(stressPreference: LearnerStressPreference) {
        val updatedSituation = _uiState.value.situation.copy(stressPreference = stressPreference)
        AiTutorLocalStore.saveSituation(updatedSituation)
        _uiState.update { it.copy(situation = updatedSituation) }
    }

    fun updateCopingStrategy(copingStrategy: CopingStrategy) {
        val updatedSituation = _uiState.value.situation.copy(copingStrategy = copingStrategy)
        AiTutorLocalStore.saveSituation(updatedSituation)
        _uiState.update { it.copy(situation = updatedSituation) }
    }

    fun updateObservableAvoidance(observableAvoidance: ObservableAvoidance) {
        val updatedSituation = _uiState.value.situation.copy(observableAvoidance = observableAvoidance)
        AiTutorLocalStore.saveSituation(updatedSituation)
        _uiState.update { it.copy(situation = updatedSituation) }
    }

    fun updateTeachingMode(mode: TutorTeachingMode) {
        appContext.getSharedPreferences("bhasha_tutor_pedagogy_prefs", Context.MODE_PRIVATE)
            .edit().putString("mode", mode.id).apply()
        _uiState.update {
            it.copy(
                teachingMode = mode,
                statusNotice = "${mode.label} mode active — ${mode.purpose.lowercase()}."
            )
        }
    }

    fun updateCorrectionIntensity(intensity: CorrectionIntensity) {
        appContext.getSharedPreferences("bhasha_tutor_pedagogy_prefs", Context.MODE_PRIVATE)
            .edit().putString("intensity", intensity.id).apply()
        _uiState.update {
            it.copy(
                correctionIntensity = intensity,
                statusNotice = "Corrections set to ${intensity.label}: ${intensity.summary}"
            )
        }
    }

    fun saveLearnerProfile(profile: LearnerProfile) {
        val cleaned = profile.copy(
            goal = profile.goal.trim().take(500),
            currentLevel = profile.currentLevel.trim().take(120),
            learningPreferences = profile.learningPreferences.trim().take(500),
            avoid = profile.avoid.trim().take(300),
            supportLanguage = profile.supportLanguage.trim().ifBlank { "Bangla" }.take(60),
            individualExperience = profile.individualExperience.trim().take(800),
            selfBelief = profile.selfBelief.trim().take(400),
            speakingBehavior = profile.speakingBehavior.trim().take(400),
            motivation = profile.motivation.trim().take(400)
        )
        AiTutorLocalStore.saveLearnerProfile(cleaned)
        _uiState.update {
            it.copy(
                learnerProfile = cleaned,
                statusNotice = "Learner profile saved."
            )
        }
    }

    fun sendMessage(rawText: String) {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty() || _uiState.value.isSending) return
        val state = _uiState.value
        val persona = state.activePersona
        val userMsg = TutorMessage(
            role = TutorMessageRole.USER,
            text = trimmed.take(4000),
            timestamp = System.currentTimeMillis(),
            personaId = persona.id,
            language = state.language,
            skill = state.skill,
            situation = state.situation
        )
        val historyWithUser = state.messages + userMsg
        AiTutorLocalStore.saveMessages(historyWithUser)
        _uiState.update {
            it.copy(
                messages = historyWithUser,
                isSending = true,
                statusNotice = null
            )
        }

        viewModelScope.launch {
            refreshProgressSnapshot()
            val outcome = try {
                AiOrchestrator.generateTutorReply(
                    userMessage = trimmed,
                    history = state.messages,
                    persona = persona,
                    language = state.language,
                    skill = state.skill,
                    situation = state.situation,
                    profile = state.learnerProfile,
                    progress = _uiState.value.progressSnapshot,
                    recurringErrors = state.recurringErrors,
                    teachingExperience = state.activePersonaExperience
                ).value
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isSending = false,
                        statusNotice = "Could not generate a reply right now. Please try sending again."
                    )
                }
                return@launch
            }

            ProductLifecycleRepository.recordDailyPractice()
            refreshProgressSnapshot()

            val assistantTs = System.currentTimeMillis().coerceAtLeast(userMsg.timestamp + 1L)
            val assistantMsg = TutorMessage(
                role = TutorMessageRole.ASSISTANT,
                text = outcome.reply.text,
                timestamp = assistantTs,
                personaId = persona.id,
                language = state.language,
                skill = state.skill,
                situation = state.situation
            )

            val updatedMessages = _uiState.value.messages + assistantMsg
            val updatedCorrectionsMap = if (outcome.reply.corrections.isNotEmpty()) {
                _uiState.value.messageCorrections + (assistantTs to outcome.reply.corrections)
            } else {
                _uiState.value.messageCorrections
            }
            val updatedBlocksMap = if (outcome.reply.blocks.isNotEmpty()) {
                _uiState.value.messageBlocks + (assistantTs to outcome.reply.blocks)
            } else {
                _uiState.value.messageBlocks
            }
            val updatedErrors = mergeCorrections(
                existing = _uiState.value.recurringErrors,
                corrections = outcome.reply.corrections,
                language = state.language,
                skill = state.skill,
                situation = state.situation
            )

            val nextReplyCount = _uiState.value.repliesSinceAd + 1
            val shouldShowBreak = nextReplyCount % AiTutorUiState.REPLIES_PER_SPONSOR_BREAK == 0
            val nextBannerIndex = (_uiState.value.bannerAdIndex + 1) % AiTutorLocalStore.sponsorAds.size
            val sponsorBreak = if (shouldShowBreak) {
                AiTutorLocalStore.sponsorAds[nextBannerIndex]
            } else {
                null
            }

            val sessionKey = "${persona.id}_${state.language.name}_${state.skill.name}"
            val currentExp = _uiState.value.teachingExperience[persona.id]
                ?: AgentTeachingExperience(personaId = persona.id)
            val isNewSession = countedSessionKeys.add(sessionKey)
            val updatedExp = currentExp.copy(
                sessions = if (isNewSession) currentExp.sessions + 1 else currentExp.sessions,
                recentLanguage = state.language.label,
                recentSkill = state.skill.label,
                lastUpdated = assistantTs
            )
            val updatedExpMap = _uiState.value.teachingExperience + (persona.id to updatedExp)

            AiTutorLocalStore.saveMessages(updatedMessages)
            AiTutorLocalStore.saveCorrectionsMap(updatedCorrectionsMap)
            AiTutorLocalStore.saveBlocksMap(updatedBlocksMap)
            AiTutorLocalStore.saveRecurringErrors(updatedErrors)
            AiTutorLocalStore.saveRepliesSinceAd(nextReplyCount)
            AiTutorLocalStore.saveTeachingExperience(updatedExpMap)

            _uiState.update {
                it.copy(
                    messages = updatedMessages,
                    messageCorrections = updatedCorrectionsMap,
                    messageBlocks = updatedBlocksMap,
                    recurringErrors = updatedErrors,
                    teachingExperience = updatedExpMap,
                    isSending = false,
                    lastReplyCloudPowered = outcome.isGeminiPowered,
                    statusNotice = outcome.notice,
                    repliesSinceAd = nextReplyCount,
                    bannerAdIndex = nextBannerIndex,
                    pendingSponsorBreak = sponsorBreak
                )
            }
        }
    }

    private fun mergeCorrections(
        existing: List<RecurringError>,
        corrections: List<TutorCorrection>,
        language: CoachLanguage,
        skill: CoachSkill,
        situation: CoachingSituation
    ): List<RecurringError> {
        if (corrections.isEmpty()) return existing
        val mutable = existing.toMutableList()
        corrections.forEach { corr ->
            val norm = corr.pattern.trim().lowercase()
            if (norm.isBlank()) return@forEach
            val idx = mutable.indexOfFirst {
                it.pattern.trim().lowercase() == norm && it.language == language && it.skill == skill
            }
            if (idx >= 0) {
                val cur = mutable[idx]
                mutable[idx] = cur.copy(
                    occurrences = (cur.occurrences + 1).coerceAtMost(10000),
                    latestExample = corr.learnerExample.ifBlank { cur.latestExample }.take(500),
                    explanation = corr.explanation.ifBlank { cur.explanation }.take(800),
                    situation = situation
                )
            } else {
                mutable.add(
                    RecurringError(
                        pattern = corr.pattern.trim().take(160),
                        occurrences = 1,
                        latestExample = corr.learnerExample.take(500),
                        explanation = corr.explanation.take(800),
                        language = language,
                        skill = skill,
                        situation = situation
                    )
                )
            }
        }
        return mutable.sortedByDescending { it.occurrences }
    }

    fun dismissSponsorBreak() {
        _uiState.update { it.copy(pendingSponsorBreak = null) }
    }

    fun practiceRecurringError(error: RecurringError) {
        updateSessionConfig(
            language = error.language,
            skill = error.skill,
            situation = error.situation
        )
        val prompt = "Help me practice fixing my recurring error \"${error.pattern}\" in ${error.language.label} (${error.situation.context.label}). Example I wrote earlier: \"${error.latestExample}\"."
        _uiState.update { it.copy(composerPrefill = prompt) }
    }

    fun preparePracticeFromTranslation(
        sourceText: String,
        translatedText: String,
        targetLanguage: TargetLanguage,
        tone: Tone
    ) {
        val mappedLanguage = when (targetLanguage) {
            TargetLanguage.ENGLISH_US, TargetLanguage.ENGLISH_UK -> CoachLanguage.ENGLISH
            TargetLanguage.SPANISH -> CoachLanguage.SPANISH
            TargetLanguage.PORTUGUESE -> CoachLanguage.PORTUGUESE
            TargetLanguage.FRENCH -> CoachLanguage.FRENCH
            TargetLanguage.GERMAN -> CoachLanguage.GERMAN
            TargetLanguage.JAPANESE -> CoachLanguage.JAPANESE
            TargetLanguage.CHINESE -> CoachLanguage.CHINESE
            else -> CoachLanguage.ENGLISH
        }
        updateSessionConfig(
            language = mappedLanguage,
            skill = CoachSkill.SPEAKING
        )
        val cleanSource = sourceText.trim().take(240)
        val cleanTranslated = translatedText.trim().take(240)
        val prompt = if (cleanSource.isNotBlank()) {
            "Help me practice saying \"$cleanTranslated\" (${tone.label.lowercase()} tone, from \"$cleanSource\") naturally in ${mappedLanguage.label}. Explain any key phrasing and give me a quick retry prompt."
        } else {
            "Help me practice saying \"$cleanTranslated\" (${tone.label.lowercase()} tone) naturally in ${mappedLanguage.label}. Explain any key phrasing and give me a quick retry prompt."
        }
        _uiState.update {
            it.copy(
                composerPrefill = prompt,
                statusNotice = "Loaded translation into Tutor — edit or tap Send to practice."
            )
        }
    }

    fun consumeComposerPrefill() {
        _uiState.update { it.copy(composerPrefill = null) }
    }

    fun resolveRecurringError(error: RecurringError) {
        val updated = _uiState.value.recurringErrors.filterNot {
            it.pattern == error.pattern && it.language == error.language && it.skill == error.skill
        }
        AiTutorLocalStore.saveRecurringErrors(updated)
        _uiState.update {
            it.copy(
                recurringErrors = updated,
                statusNotice = "Marked \"${error.pattern}\" as resolved."
            )
        }
        if (auth.currentUser != null) {
            viewModelScope.launch {
                cloudRepository.deleteError(error)
            }
        }
    }

    fun clearAllRecurringErrors() {
        val previous = _uiState.value.recurringErrors
        AiTutorLocalStore.saveRecurringErrors(emptyList())
        _uiState.update {
            it.copy(
                recurringErrors = emptyList(),
                statusNotice = "Recurring language patterns cleared."
            )
        }
        if (auth.currentUser != null && previous.isNotEmpty()) {
            viewModelScope.launch {
                cloudRepository.deleteAllErrors(previous)
            }
        }
    }

    fun clearTeachingExperience(personaId: String) {
        val updatedExp = _uiState.value.teachingExperience - personaId
        val timestampsToRemove = _uiState.value.messages
            .filter { it.personaId == personaId }
            .map { it.timestamp }
            .toSet()
        val updatedFeedback = _uiState.value.messageFeedback.filterKeys { it !in timestampsToRemove }
        countedSessionKeys.removeAll { it.startsWith("${personaId}_") }

        AiTutorLocalStore.saveTeachingExperience(updatedExp)
        AiTutorLocalStore.saveMessageFeedback(updatedFeedback)
        _uiState.update {
            it.copy(
                teachingExperience = updatedExp,
                messageFeedback = updatedFeedback,
                statusNotice = "Teaching history cleared for this coach."
            )
        }
        if (auth.currentUser != null) {
            viewModelScope.launch {
                cloudRepository.deleteTeachingExperience(personaId)
            }
        }
    }

    fun clearAllTeachingExperience() {
        val personaIds = _uiState.value.teachingExperience.keys.toList()
        countedSessionKeys.clear()
        AiTutorLocalStore.saveTeachingExperience(emptyMap())
        AiTutorLocalStore.saveMessageFeedback(emptyMap())
        _uiState.update {
            it.copy(
                teachingExperience = emptyMap(),
                messageFeedback = emptyMap(),
                statusNotice = "All coach teaching experience cleared."
            )
        }
        if (auth.currentUser != null && personaIds.isNotEmpty()) {
            viewModelScope.launch {
                cloudRepository.deleteAllTeachingExperience(personaIds)
            }
        }
    }

    fun clearChatHistory() {
        AiTutorLocalStore.saveMessages(emptyList())
        AiTutorLocalStore.saveCorrectionsMap(emptyMap())
        AiTutorLocalStore.saveBlocksMap(emptyMap())
        _uiState.update {
            it.copy(
                messages = emptyList(),
                messageCorrections = emptyMap(),
                messageBlocks = emptyMap(),
                statusNotice = "Conversation cleared locally."
            )
        }
    }

    fun rateMessage(messageTimestamp: Long, personaId: String, rating: ReplyFeedback) {
        val currentMap = _uiState.value.messageFeedback
        val previous = currentMap[messageTimestamp]
        val nextRating: ReplyFeedback? = if (previous == rating) null else rating

        val updatedFeedbackMap = currentMap.toMutableMap()
        if (nextRating == null) {
            updatedFeedbackMap.remove(messageTimestamp)
        } else {
            updatedFeedbackMap[messageTimestamp] = nextRating
        }

        val currentExp = _uiState.value.teachingExperience[personaId]
            ?: AgentTeachingExperience(personaId = personaId)
        var useful = currentExp.usefulFeedback
        var lessUseful = currentExp.lessUsefulFeedback
        when (previous) {
            ReplyFeedback.USEFUL -> useful = (useful - 1).coerceAtLeast(0)
            ReplyFeedback.LESS_USEFUL -> lessUseful = (lessUseful - 1).coerceAtLeast(0)
            null -> Unit
        }
        when (nextRating) {
            ReplyFeedback.USEFUL -> useful += 1
            ReplyFeedback.LESS_USEFUL -> lessUseful += 1
            null -> Unit
        }
        val updatedExp = currentExp.copy(
            usefulFeedback = useful,
            lessUsefulFeedback = lessUseful,
            lastUpdated = System.currentTimeMillis()
        )
        val updatedExpMap = _uiState.value.teachingExperience + (personaId to updatedExp)

        AiTutorLocalStore.saveMessageFeedback(updatedFeedbackMap)
        AiTutorLocalStore.saveTeachingExperience(updatedExpMap)

        _uiState.update {
            it.copy(
                messageFeedback = updatedFeedbackMap,
                teachingExperience = updatedExpMap
            )
        }
    }

    fun dismissStatusNotice() {
        _uiState.update { it.copy(statusNotice = null) }
    }

    fun syncWithCloud() {
        if (auth.currentUser == null) {
            _uiState.update {
                it.copy(syncStatus = TutorSyncStatus.Error("Sign in with Google to sync across devices."))
            }
            return
        }
        _uiState.update { it.copy(syncStatus = TutorSyncStatus.Syncing) }
        viewModelScope.launch {
            val state = _uiState.value
            val pullResult = cloudRepository.pullAll()
            if (pullResult.isFailure) {
                val errMsg = pullResult.exceptionOrNull()?.localizedMessage ?: "Cloud sync download failed."
                _uiState.update { it.copy(syncStatus = TutorSyncStatus.Error(errMsg)) }
                return@launch
            }
            val cloud = pullResult.getOrThrow()

            // Merge local + cloud safely
            val mergedProfile = if (state.learnerProfile.goal.isNotBlank() ||
                state.learnerProfile.currentLevel.isNotBlank() ||
                state.learnerProfile.learningPreferences.isNotBlank() ||
                state.learnerProfile.individualExperience.isNotBlank() ||
                state.learnerProfile.selfBelief.isNotBlank() ||
                state.learnerProfile.speakingBehavior.isNotBlank() ||
                state.learnerProfile.motivation.isNotBlank()
            ) {
                state.learnerProfile
            } else {
                cloud.profile ?: state.learnerProfile
            }

            val mergedPersonas = (cloud.customPersonas + state.customPersonas)
                .associateBy { it.id }
                .values
                .toList()

            val mergedMessages = (cloud.messages + state.messages)
                .distinctBy { "${it.timestamp}_${it.role.name}" }
                .sortedBy { it.timestamp }
                .takeLast(120)

            val mergedErrors = mutableMapOf<String, RecurringError>()
            (cloud.recurringErrors + state.recurringErrors).forEach { err ->
                val key = "${err.language.name}_${err.skill.name}_${err.pattern.trim().lowercase()}"
                val prev = mergedErrors[key]
                mergedErrors[key] = if (prev == null || err.occurrences >= prev.occurrences) err else prev
            }
            val sortedErrors = mergedErrors.values.sortedByDescending { it.occurrences }

            val mergedExperience = mutableMapOf<String, AgentTeachingExperience>()
            (cloud.teachingExperience + state.teachingExperience.values).forEach { exp ->
                val prev = mergedExperience[exp.personaId]
                val curWeight = exp.sessions + exp.usefulFeedback + exp.lessUsefulFeedback
                val prevWeight = prev?.let { it.sessions + it.usefulFeedback + it.lessUsefulFeedback } ?: -1
                if (prev == null || curWeight > prevWeight || (curWeight == prevWeight && exp.lastUpdated >= prev.lastUpdated)) {
                    mergedExperience[exp.personaId] = exp
                }
            }

            AiTutorLocalStore.saveLearnerProfile(mergedProfile)
            AiTutorLocalStore.saveCustomPersonas(mergedPersonas)
            AiTutorLocalStore.saveMessages(mergedMessages)
            AiTutorLocalStore.saveRecurringErrors(sortedErrors)
            AiTutorLocalStore.saveTeachingExperience(mergedExperience)

            val pushResult = cloudRepository.pushAll(
                profile = mergedProfile,
                customPersonas = mergedPersonas,
                messages = mergedMessages,
                recurringErrors = sortedErrors,
                teachingExperience = mergedExperience.values.toList()
            )

            if (pushResult.isSuccess) {
                val stamp = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                _uiState.update {
                    it.copy(
                        learnerProfile = mergedProfile,
                        customPersonas = mergedPersonas,
                        messages = mergedMessages,
                        recurringErrors = sortedErrors,
                        teachingExperience = mergedExperience,
                        syncStatus = TutorSyncStatus.Synced("Synced at $stamp")
                    )
                }
            } else {
                val errMsg = pushResult.exceptionOrNull()?.localizedMessage ?: "Cloud sync upload failed."
                _uiState.update { it.copy(syncStatus = TutorSyncStatus.Error(errMsg)) }
            }
        }
    }

    fun onAuthError(message: String) {
        _uiState.update { it.copy(syncStatus = TutorSyncStatus.Error(message)) }
    }
}
