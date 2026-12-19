package com.example.banglatranslator.data

import android.content.Context
import android.content.SharedPreferences
import com.example.banglatranslator.model.ContextualActionKind
import com.example.banglatranslator.model.ContextualCheckInOption
import com.example.banglatranslator.model.ContextualCheckInPrompt
import com.example.banglatranslator.model.ContextualInterviewPillar
import com.example.banglatranslator.model.ContextualInterviewRuntimeState
import com.example.banglatranslator.model.ContextualMomentType
import com.example.banglatranslator.model.ContextualObservationEvent
import com.example.banglatranslator.model.ContextualObservationGuideItem
import com.example.banglatranslator.model.ContextualObservationSurface
import com.example.banglatranslator.model.ContextualWrapUpStage
import com.example.banglatranslator.model.FacilitationScriptStage
import com.example.banglatranslator.model.FeedbackCategory
import com.example.banglatranslator.model.SessionWorkflowSummary
import com.example.banglatranslator.model.UserFeedback
import com.example.banglatranslator.model.WrapUpChecklistItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Internal Contextual Observation, Open-Ended Explore & Wrap-Up Summary Engine:
 * - Passively records standard copy/share/tone workflows and uncommon variations.
 * - Surfaces selective open-ended "why & what app" prompts without over-validating mid-flow.
 * - Holds overall workflow interpretation until wrap-up (3+ natural observations) so
 *   users can confirm or correct any misunderstandings without early behavior bias.
 * - Respects persistent "Busy now" pause state across Translator and Phrasebook.
 */
object ContextualInterviewRepository {

    private const val PREFS_NAME = "contextual_checkin_prefs"
    private const val KEY_BUSY_PAUSED = "is_busy_paused"
    private const val KEY_ANSWERED_COUNT = "answered_count"
    private const val WRAPUP_TRIGGER_THRESHOLD = 3

    private var prefs: SharedPreferences? = null
    private var lastShownMoment: ContextualMomentType? = null

    private val _state = MutableStateFlow(ContextualInterviewRuntimeState())
    val state: StateFlow<ContextualInterviewRuntimeState> = _state.asStateFlow()

    val facilitationScriptStages: List<FacilitationScriptStage> = listOf(
        FacilitationScriptStage(
            stepOrder = 1,
            stageName = "1. Transition & Purpose",
            verbatimTransitionScript = "Now we'll move into the live work portion of our session. I'd like to watch how you naturally use Bhasha AI for your real translations or messages today.",
            whatFacilitatorNeeds = "Ask the user to work at their normal pace on real phrases rather than demonstrating features.",
            badTimeSafeguard = "Keep voice calm and conversational—never rush them into starting."
        ),
        FacilitationScriptStage(
            stepOrder = 2,
            stageName = "2. Watch, Explore & Defer Validation",
            verbatimTransitionScript = "While you're working, I'll watch and learn. I may pause briefly to ask an open question about why you chose an action or what outside app you're using, and I'll save my overall summary for the end.",
            whatFacilitatorNeeds = "Understand underlying process, variations, and external tools without steering future behavior.",
            badTimeSafeguard = "Avoid asking 'so you always do X?' mid-flow; save pattern validation for wrap-up."
        ),
        FacilitationScriptStage(
            stepOrder = 3,
            stageName = "3. Bad-Time Signal & Wrap-Up Check",
            verbatimTransitionScript = "If it's ever a bad time to talk, just say 'busy' and I'll hold off. At the end, I'll review my notes and summarize what I understood so you can correct anything I missed.",
            whatFacilitatorNeeds = "Clear permission to pause mid-task plus accurate final alignment on observed workflows.",
            badTimeSafeguard = "Mirrored in-app via 'Busy now' pause and the deferred Wrap-Up Summary card."
        )
    )

    val observationGuideItems: List<ContextualObservationGuideItem> = listOf(
        ContextualObservationGuideItem(
            surface = ContextualObservationSurface.TRANSLATOR,
            triggerMoment = "Learner switches Tone chip (Casual <-> Neutral <-> Formal) after seeing a translation",
            whatToWatchFor = "Standard single-tone use vs. variation where they test 2+ tones to find social fit.",
            openProbeQuestion = "What made you adjust the tone right there—and who are you picturing reading it?",
            pauseRespectRule = "Wait until the updated translation renders; avoid validating your guess mid-task."
        ),
        ContextualObservationGuideItem(
            surface = ContextualObservationSurface.TRANSLATOR,
            triggerMoment = "Learner copies or shares translated output out of Bhasha AI",
            whatToWatchFor = "External resources used next (WhatsApp, Messenger, email, notes) and any final manual edits.",
            openProbeQuestion = "Where are you sending or pasting this—and do you usually tweak anything afterward?",
            pauseRespectRule = "Never block clipboard copy or Android Share sheet; show prompt gently afterward."
        ),
        ContextualObservationGuideItem(
            surface = ContextualObservationSurface.PHRASEBOOK,
            triggerMoment = "Learner copies or shares a slang/regional phrase or taps 'Try in Translator'",
            whatToWatchFor = "Whether Phrasebook acts as an instant reply bank or a starting draft customized in Translator.",
            openProbeQuestion = "What prompted you to grab this phrase—and what tool or moment is it headed into?",
            pauseRespectRule = "Honor 'Not now' or persistent 'Busy now' immediately across both screens."
        )
    )

    val wrapUpChecklistItems: List<WrapUpChecklistItem> = listOf(
        WrapUpChecklistItem(
            stepOrder = 1,
            phaseTitle = "Review Observation Notes Silently",
            moderatorAction = "Scan logged standard steps (translate -> copy/share), uncommon variations (multi-tone flips, Phrasebook handoffs), and external apps noted.",
            biasAvoidanceNote = "Keep raw notes factual before interpreting user motives."
        ),
        WrapUpChecklistItem(
            stepOrder = 2,
            phaseTitle = "Ask Final Open Clarifying Questions",
            moderatorAction = "Ask about any unexplained workaround or switch noticed earlier without leading toward a specific answer.",
            biasAvoidanceNote = "Use 'Walk me through why you switched back there' instead of 'Did you switch because it was broken?'"
        ),
        WrapUpChecklistItem(
            stepOrder = 3,
            phaseTitle = "Summarize Interpretation Plainly",
            moderatorAction = "State your end-to-end understanding of their workflow and external tools in plain language.",
            biasAvoidanceNote = "Wait until the end of the session so early interpretations don't change how they work."
        ),
        WrapUpChecklistItem(
            stepOrder = 4,
            phaseTitle = "Invite Corrections & Final Clarifications",
            moderatorAction = "Explicitly invite the user to confirm ('Looks right') or fix any misunderstanding ('Actually, here is what I meant').",
            biasAvoidanceNote = "Treat corrections as the highest-value insight of the interview."
        )
    )

    val pillarSpecs: List<ContextualInterviewPillar> = ContextualInterviewPillar.values().toList()

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
        val p = prefs
        val isPaused = p?.getBoolean(KEY_BUSY_PAUSED, false) ?: false
        val answered = p?.getInt(KEY_ANSWERED_COUNT, 0) ?: 0
        _state.update {
            it.copy(
                isInitialized = true,
                isBusyPaused = isPaused,
                answeredCount = answered
            )
        }
    }

    fun recordTranslatorToneShift(
        sourceText: String,
        targetLanguageLabel: String,
        toneLabel: String
    ) {
        val current = _state.value
        val alreadyShiftedTone = current.observedEvents.any { it.actionKind == ContextualActionKind.TONE_SHIFT }
        val event = ContextualObservationEvent(
            surface = ContextualObservationSurface.TRANSLATOR,
            actionKind = ContextualActionKind.TONE_SHIFT,
            detailLabel = "$toneLabel ($targetLanguageLabel)",
            isVariation = alreadyShiftedTone
        )
        val prompt = if (!current.isBusyPaused &&
            sourceText.isNotBlank() &&
            !current.hasCompletedWrapUpThisSession &&
            current.observedEvents.size < WRAPUP_TRIGGER_THRESHOLD
        ) {
            ContextualCheckInPrompt(
                momentType = ContextualMomentType.TRANSLATOR_TONE_SHIFT,
                surface = ContextualObservationSurface.TRANSLATOR,
                headerLabel = "Quick optional check-in",
                expectationNotice = "We ask briefly after a tone change to understand why it helped or felt off. Tap Busy now anytime to pause.",
                question = "What made you try the $toneLabel ($targetLanguageLabel) wording just now?",
                options = listOf(
                    ContextualCheckInOption(
                        id = "tone_spot_on",
                        label = "Fits who I'm messaging",
                        feedbackCategory = FeedbackCategory.TRANSLATION_QUALITY,
                        rating = 5,
                        confirmationMessage = "Thanks! Glad the $toneLabel phrasing fit."
                    ),
                    ContextualCheckInOption(
                        id = "tone_needs_tweak",
                        label = "Testing different vibes",
                        feedbackCategory = FeedbackCategory.SLANG_DIALECT,
                        rating = 4,
                        confirmationMessage = "Noted — helpful to know you compare tones here."
                    )
                ),
                contextSnippet = sourceText.trim().take(80),
                openEndedPlaceholder = "Optional: tell us why you switched or who it's for…"
            )
        } else {
            null
        }
        appendObservationAndEvaluateWrapUp(event, prompt)
    }

    fun recordTranslatorCopyOrShare(
        isShare: Boolean,
        sourceText: String,
        targetLanguageLabel: String
    ) {
        val current = _state.value
        val kind = if (isShare) ContextualActionKind.SHARE_PHRASE else ContextualActionKind.COPY_PHRASE
        val event = ContextualObservationEvent(
            surface = ContextualObservationSurface.TRANSLATOR,
            actionKind = kind,
            detailLabel = if (isShare) "Shared $targetLanguageLabel" else "Copied $targetLanguageLabel",
            isVariation = isShare
        )
        val verb = if (isShare) "sharing" else "copying"
        val prompt = if (!current.isBusyPaused &&
            sourceText.isNotBlank() &&
            !current.hasCompletedWrapUpThisSession &&
            current.observedEvents.size < WRAPUP_TRIGGER_THRESHOLD &&
            current.activePrompt == null
        ) {
            ContextualCheckInPrompt(
                momentType = ContextualMomentType.TRANSLATOR_COPY_SHARE,
                surface = ContextualObservationSurface.TRANSLATOR,
                headerLabel = "Quick optional check-in",
                expectationNotice = "Sharing where you use translations helps us shape output length and tone. Tap Busy now if it's a bad time.",
                question = "Where are you $verb this translation—and why this phrasing?",
                options = listOf(
                    ContextualCheckInOption(
                        id = "copy_ready_as_is",
                        label = "Ready to send as-is",
                        feedbackCategory = FeedbackCategory.TRANSLATION_QUALITY,
                        rating = 5,
                        confirmationMessage = "Awesome — glad it's ready to use!"
                    ),
                    ContextualCheckInOption(
                        id = "copy_will_tweak",
                        label = "Will tweak before sending",
                        feedbackCategory = FeedbackCategory.FEATURE_REQUEST,
                        rating = 4,
                        confirmationMessage = "Good to know — feel free to add what you usually tweak."
                    )
                ),
                contextSnippet = sourceText.trim().take(80),
                openEndedPlaceholder = "Optional: e.g., pasting to WhatsApp, replying to family…"
            )
        } else {
            null
        }
        appendObservationAndEvaluateWrapUp(event, prompt)
    }

    fun recordPhrasebookHandoffTranslation(phraseText: String) {
        val current = _state.value
        val event = ContextualObservationEvent(
            surface = ContextualObservationSurface.TRANSLATOR,
            actionKind = ContextualActionKind.PHRASEBOOK_HANDOFF,
            detailLabel = "Phrasebook -> Translator",
            isVariation = true
        )
        val prompt = if (!current.isBusyPaused &&
            phraseText.isNotBlank() &&
            !current.hasCompletedWrapUpThisSession &&
            current.observedEvents.size < WRAPUP_TRIGGER_THRESHOLD
        ) {
            ContextualCheckInPrompt(
                momentType = ContextualMomentType.TRANSLATOR_PHRASEBOOK_HANDOFF,
                surface = ContextualObservationSurface.TRANSLATOR,
                headerLabel = "Quick optional check-in",
                expectationNotice = "We check in briefly when you bring a Phrasebook line here so our examples stay practical. Tap Busy now if it's a bad time.",
                question = "What led you to bring this Phrasebook line into Translator?",
                options = listOf(
                    ContextualCheckInOption(
                        id = "handoff_adapt_tone",
                        label = "Adapting for my situation",
                        feedbackCategory = FeedbackCategory.TRANSLATION_QUALITY,
                        rating = 5,
                        confirmationMessage = "Awesome — noted how you customize Phrasebook lines."
                    ),
                    ContextualCheckInOption(
                        id = "handoff_missing_context",
                        label = "Checking pronunciation/notes",
                        feedbackCategory = FeedbackCategory.FEATURE_REQUEST,
                        rating = 4,
                        confirmationMessage = "Thanks — noted that extra context helps here."
                    )
                ),
                contextSnippet = phraseText.trim().take(80),
                openEndedPlaceholder = "Optional: tell us what you wanted to change or verify…"
            )
        } else {
            null
        }
        appendObservationAndEvaluateWrapUp(event, prompt)
    }

    fun recordPhrasebookRealUse(
        phraseBangla: String,
        category: String,
        isShare: Boolean = false
    ) {
        val current = _state.value
        val event = ContextualObservationEvent(
            surface = ContextualObservationSurface.PHRASEBOOK,
            actionKind = if (isShare) ContextualActionKind.SHARE_PHRASE else ContextualActionKind.COPY_PHRASE,
            detailLabel = if (isShare) "Shared $category phrase" else "Copied $category phrase",
            isVariation = isShare
        )
        val prompt = if (!current.isBusyPaused &&
            phraseBangla.isNotBlank() &&
            !current.hasCompletedWrapUpThisSession &&
            current.observedEvents.size < WRAPUP_TRIGGER_THRESHOLD &&
            !(lastShownMoment == ContextualMomentType.PHRASEBOOK_REAL_USE &&
                current.activePrompt?.surface == ContextualObservationSurface.PHRASEBOOK)
        ) {
            ContextualCheckInPrompt(
                momentType = ContextualMomentType.PHRASEBOOK_REAL_USE,
                surface = ContextualObservationSurface.PHRASEBOOK,
                headerLabel = "Quick optional check-in",
                expectationNotice = "You just grabbed a $category phrase—one quick note tells us what real situations matter most. Tap Busy now if you're busy.",
                question = "What prompted you to pick this phrase right now?",
                options = listOf(
                    ContextualCheckInOption(
                        id = "phrase_live_chat",
                        label = "Using in a real chat",
                        feedbackCategory = FeedbackCategory.SLANG_DIALECT,
                        rating = 5,
                        confirmationMessage = "Got it! Keeping real-chat $category phrases prioritized."
                    ),
                    ContextualCheckInOption(
                        id = "phrase_browsing",
                        label = "Saving/learning for later",
                        feedbackCategory = FeedbackCategory.GENERAL,
                        rating = 5,
                        confirmationMessage = "Thanks for sharing — happy exploring!"
                    )
                ),
                contextSnippet = phraseBangla.trim().take(80),
                openEndedPlaceholder = "Optional: what app or conversation is this for?"
            )
        } else {
            null
        }
        appendObservationAndEvaluateWrapUp(event, prompt)
    }

    private fun appendObservationAndEvaluateWrapUp(
        event: ContextualObservationEvent,
        candidatePrompt: ContextualCheckInPrompt?
    ) {
        val current = _state.value
        val updatedEvents = current.observedEvents + event
        val nextCounter = current.milestoneCounter + 1

        val shouldShowWrapUp = !current.isBusyPaused &&
            !current.hasCompletedWrapUpThisSession &&
            updatedEvents.size >= WRAPUP_TRIGGER_THRESHOLD

        val nextSummary = if (shouldShowWrapUp) {
            buildSessionSummary(updatedEvents, current.notedExternalResources)
        } else {
            current.wrapUpSummary
        }

        val nextPrompt = when {
            current.isBusyPaused -> null
            shouldShowWrapUp -> null // Defer mid-task questioning once ready for clean wrap-up recap
            candidatePrompt != null -> {
                lastShownMoment = candidatePrompt.momentType
                candidatePrompt
            }
            else -> current.activePrompt
        }

        _state.update {
            it.copy(
                milestoneCounter = nextCounter,
                observedEvents = updatedEvents,
                activePrompt = nextPrompt,
                wrapUpSummary = nextSummary
            )
        }
    }

    private fun buildSessionSummary(
        events: List<ContextualObservationEvent>,
        externalResources: List<String>
    ): SessionWorkflowSummary {
        val copyCount = events.count { it.actionKind == ContextualActionKind.COPY_PHRASE }
        val shareCount = events.count { it.actionKind == ContextualActionKind.SHARE_PHRASE }
        val toneCount = events.count { it.actionKind == ContextualActionKind.TONE_SHIFT }
        val handoffCount = events.count { it.actionKind == ContextualActionKind.PHRASEBOOK_HANDOFF }

        val stepParts = mutableListOf<String>()
        if (copyCount > 0) stepParts.add("copied $copyCount phrase(s)")
        if (shareCount > 0) stepParts.add("shared $shareCount translation(s)")
        if (toneCount > 0) stepParts.add("adjusted tone $toneCount time(s)")
        if (handoffCount > 0) stepParts.add("moved $handoffCount Phrasebook line(s) to Translator")

        val stepsLine = if (stepParts.isEmpty()) {
            "You explored translations and phrases naturally."
        } else {
            "So far we noticed you ${stepParts.joinToString(", ")}."
        }

        val variationNotes = mutableListOf<String>()
        if (toneCount >= 2) variationNotes.add("comparing multiple tones to fine-tune social fit")
        if (handoffCount > 0) variationNotes.add("starting from Phrasebook examples before customizing")
        if (externalResources.isNotEmpty()) {
            variationNotes.add("using external context (${externalResources.distinct().joinToString(", ")})")
        }
        val variationsText = if (variationNotes.isEmpty()) {
            "Looks like a straightforward flow—let us know if you're using another app or tweaking wording afterward."
        } else {
            "Notable details: ${variationNotes.joinToString("; ")}."
        }

        return SessionWorkflowSummary(
            headline = "Quick recap of how you used Bhasha AI today",
            observedStepsSummary = stepsLine,
            variationsAndToolsNote = variationsText,
            stage = ContextualWrapUpStage.READY,
            totalActionsObserved = events.size
        )
    }

    fun submitQuickAnswer(
        option: ContextualCheckInOption,
        selectedExternalApp: String? = null,
        openEndedNote: String = "",
        sourceContext: String? = null,
        translationContext: String? = null
    ) {
        val prompt = _state.value.activePrompt
        val parts = mutableListOf(option.label)
        if (!selectedExternalApp.isNullOrBlank()) parts.add("App: $selectedExternalApp")
        if (openEndedNote.isNotBlank()) parts.add("Why: ${openEndedNote.trim()}")

        FeedbackRepository.submitFeedback(
            UserFeedback(
                rating = option.rating,
                category = option.feedbackCategory,
                feedbackText = "[Check-in: ${prompt?.momentType?.name ?: "GENERAL"}] ${parts.joinToString(" | ")}",
                sourceContext = sourceContext ?: prompt?.contextSnippet,
                translationContext = translationContext
            )
        )
        val nextAnswered = _state.value.answeredCount + 1
        prefs?.edit()?.putInt(KEY_ANSWERED_COUNT, nextAnswered)?.apply()
        _state.update { state ->
            val updatedExternal = if (!selectedExternalApp.isNullOrBlank()) {
                (state.notedExternalResources + selectedExternalApp).distinct()
            } else {
                state.notedExternalResources
            }
            state.copy(
                activePrompt = null,
                answeredCount = nextAnswered,
                notedExternalResources = updatedExternal
            )
        }
    }

    fun confirmWrapUpSummary() {
        val summary = _state.value.wrapUpSummary ?: return
        FeedbackRepository.submitFeedback(
            UserFeedback(
                rating = 5,
                category = FeedbackCategory.GENERAL,
                feedbackText = "[Wrap-Up Confirmed] ${summary.observedStepsSummary} | ${summary.variationsAndToolsNote}"
            )
        )
        _state.update {
            it.copy(
                wrapUpSummary = summary.copy(stage = ContextualWrapUpStage.CONFIRMED),
                hasCompletedWrapUpThisSession = true
            )
        }
    }

    fun submitWrapUpCorrection(correctionText: String) {
        val summary = _state.value.wrapUpSummary ?: return
        val cleanNote = correctionText.trim()
        if (cleanNote.isBlank()) return
        FeedbackRepository.submitFeedback(
            UserFeedback(
                rating = 4,
                category = FeedbackCategory.FEATURE_REQUEST,
                feedbackText = "[Wrap-Up Correction] Observed: ${summary.observedStepsSummary} | User Clarification: $cleanNote"
            )
        )
        _state.update {
            it.copy(
                wrapUpSummary = summary.copy(stage = ContextualWrapUpStage.CORRECTED),
                hasCompletedWrapUpThisSession = true
            )
        }
    }

    fun dismissWrapUpSummary() {
        _state.update {
            it.copy(
                wrapUpSummary = null,
                hasCompletedWrapUpThisSession = true
            )
        }
    }

    fun dismissCurrentPrompt() {
        _state.update { it.copy(activePrompt = null) }
    }

    fun pauseForBusyNow() {
        prefs?.edit()?.putBoolean(KEY_BUSY_PAUSED, true)?.apply()
        _state.update {
            it.copy(
                isBusyPaused = true,
                activePrompt = null,
                wrapUpSummary = null
            )
        }
    }

    fun resumeCheckIns() {
        prefs?.edit()?.putBoolean(KEY_BUSY_PAUSED, false)?.apply()
        _state.update {
            it.copy(isBusyPaused = false)
        }
    }
}
