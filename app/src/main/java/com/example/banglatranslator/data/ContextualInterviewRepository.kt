package com.example.banglatranslator.data

import android.content.Context
import android.content.SharedPreferences
import com.example.banglatranslator.model.ContextualCheckInOption
import com.example.banglatranslator.model.ContextualCheckInPrompt
import com.example.banglatranslator.model.ContextualInterviewPillar
import com.example.banglatranslator.model.ContextualInterviewRuntimeState
import com.example.banglatranslator.model.ContextualMomentType
import com.example.banglatranslator.model.ContextualObservationGuideItem
import com.example.banglatranslator.model.ContextualObservationSurface
import com.example.banglatranslator.model.FacilitationScriptStage
import com.example.banglatranslator.model.FeedbackCategory
import com.example.banglatranslator.model.UserFeedback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Internal Contextual Observation & Respectful Check-In Engine:
 * Watches real Translator & Phrasebook milestones, explains clearly what is happening
 * and what input helps, and honors a persistent "Busy now" pause signal across screens.
 *
 * All research/methodology phrasing stays strictly internal and in the PDF facilitation report.
 */
object ContextualInterviewRepository {

    private const val PREFS_NAME = "contextual_checkin_prefs"
    private const val KEY_BUSY_PAUSED = "is_busy_paused"
    private const val KEY_ANSWERED_COUNT = "answered_count"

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
            stageName = "2. Watch & Interrupt Agreement",
            verbatimTransitionScript = "While you're working, I'll stay quiet and observe. Whenever I notice something interesting—like a tone switch or phrase choice—I may interrupt briefly so we can talk through what you were aiming for.",
            whatFacilitatorNeeds = "Permission to ask short, concrete questions right in the moment before reasoning fades.",
            badTimeSafeguard = "Confirm upfront that interruptions will be brief and tied directly to what just happened."
        ),
        FacilitationScriptStage(
            stepOrder = 3,
            stageName = "3. Bad-Time Opt-Out Signal",
            verbatimTransitionScript = "And if I ever jump in at a bad time—like when you're mid-thought or typing something urgent—just tell me 'not right now' or 'busy', and I'll step back until you're ready.",
            whatFacilitatorNeeds = "Explicit shared signal so the participant feels complete control over their workflow.",
            badTimeSafeguard = "Mirrored in-app via the persistent 'Busy now' pause action on every check-in card."
        )
    )

    val observationGuideItems: List<ContextualObservationGuideItem> = listOf(
        ContextualObservationGuideItem(
            surface = ContextualObservationSurface.TRANSLATOR,
            triggerMoment = "Learner switches Tone chip (Casual <-> Neutral <-> Formal) after seeing a translation",
            whatToWatchFor = "Did the first phrasing feel too stiff, too blunt, or mismatched to who they are messaging?",
            openProbeQuestion = "I noticed you switched tone right after reading that—what felt off in the first phrasing?",
            pauseRespectRule = "Wait until the updated translation finishes rendering; never interrupt while typing."
        ),
        ContextualObservationGuideItem(
            surface = ContextualObservationSurface.TRANSLATOR,
            triggerMoment = "Learner sends a Phrasebook idiom into Translator via 'Try in Translator'",
            whatToWatchFor = "How are they adapting a street/regional expression into their own real-life context?",
            openProbeQuestion = "What kind of real conversation were you picturing when you opened this phrase here?",
            pauseRespectRule = "Show only a lightweight inline prompt beneath the result; hide immediately on 'Busy now'."
        ),
        ContextualObservationGuideItem(
            surface = ContextualObservationSurface.PHRASEBOOK,
            triggerMoment = "Learner copies a slang, Gen Z, or regional Bangla phrase to clipboard",
            whatToWatchFor = "Are they grabbing it for an active chat/trip right now, or saving/learning for later?",
            openProbeQuestion = "Who are you sharing this with—and does the English meaning match how you'd say it?",
            pauseRespectRule = "Never block clipboard copy or navigation; allow 1-tap skip ('Not now') or full pause ('Busy now')."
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
        val nextCount = current.milestoneCounter + 1
        if (current.isBusyPaused || sourceText.isBlank()) {
            _state.update { it.copy(milestoneCounter = nextCount) }
            return
        }
        val prompt = ContextualCheckInPrompt(
            momentType = ContextualMomentType.TRANSLATOR_TONE_SHIFT,
            surface = ContextualObservationSurface.TRANSLATOR,
            headerLabel = "Quick optional check-in",
            expectationNotice = "We ask one short question after a tone switch so we can tune everyday Bangla phrasing. Tap Busy now anytime if you'd rather focus.",
            question = "After switching to $toneLabel ($targetLanguageLabel), does this phrasing match who you're talking to?",
            options = listOf(
                ContextualCheckInOption(
                    id = "tone_spot_on",
                    label = "Yes, sounds natural",
                    feedbackCategory = FeedbackCategory.TRANSLATION_QUALITY,
                    rating = 5,
                    confirmationMessage = "Thanks! Glad the $toneLabel phrasing fit."
                ),
                ContextualCheckInOption(
                    id = "tone_needs_tweak",
                    label = "Still feels slightly off",
                    feedbackCategory = FeedbackCategory.SLANG_DIALECT,
                    rating = 3,
                    confirmationMessage = "Noted — we'll use this to refine tone balance."
                )
            ),
            contextSnippet = sourceText.trim().take(80)
        )
        lastShownMoment = ContextualMomentType.TRANSLATOR_TONE_SHIFT
        _state.update {
            it.copy(
                milestoneCounter = nextCount,
                activePrompt = prompt
            )
        }
    }

    fun recordPhrasebookHandoffTranslation(phraseText: String) {
        val current = _state.value
        val nextCount = current.milestoneCounter + 1
        if (current.isBusyPaused || phraseText.isBlank()) {
            _state.update { it.copy(milestoneCounter = nextCount) }
            return
        }
        val prompt = ContextualCheckInPrompt(
            momentType = ContextualMomentType.TRANSLATOR_PHRASEBOOK_HANDOFF,
            surface = ContextualObservationSurface.TRANSLATOR,
            headerLabel = "Quick optional check-in",
            expectationNotice = "We check in briefly when you bring a Phrasebook line here so our examples stay practical. Tap Busy now if it's a bad time.",
            question = "Did moving this phrase into Translator give you the variation you needed?",
            options = listOf(
                ContextualCheckInOption(
                    id = "handoff_helpful",
                    label = "Yes, ready to use",
                    feedbackCategory = FeedbackCategory.TRANSLATION_QUALITY,
                    rating = 5,
                    confirmationMessage = "Awesome — noted that this handoff helped."
                ),
                ContextualCheckInOption(
                    id = "handoff_missing_context",
                    label = "Wanted more context",
                    feedbackCategory = FeedbackCategory.FEATURE_REQUEST,
                    rating = 3,
                    confirmationMessage = "Thanks — noted that more usage context helps here."
                )
            ),
            contextSnippet = phraseText.trim().take(80)
        )
        lastShownMoment = ContextualMomentType.TRANSLATOR_PHRASEBOOK_HANDOFF
        _state.update {
            it.copy(
                milestoneCounter = nextCount,
                activePrompt = prompt
            )
        }
    }

    fun recordPhrasebookRealUse(phraseBangla: String, category: String) {
        val current = _state.value
        val nextCount = current.milestoneCounter + 1
        if (current.isBusyPaused || phraseBangla.isBlank()) {
            _state.update { it.copy(milestoneCounter = nextCount) }
            return
        }
        if (lastShownMoment == ContextualMomentType.PHRASEBOOK_REAL_USE &&
            current.activePrompt?.surface == ContextualObservationSurface.PHRASEBOOK
        ) {
            return
        }
        val prompt = ContextualCheckInPrompt(
            momentType = ContextualMomentType.PHRASEBOOK_REAL_USE,
            surface = ContextualObservationSurface.PHRASEBOOK,
            headerLabel = "Quick optional check-in",
            expectationNotice = "You just grabbed a $category phrase—one quick tap tells us what situations matter most. Tap Busy now if you're in a hurry.",
            question = "Are you using this phrase in a real chat or moment right now?",
            options = listOf(
                ContextualCheckInOption(
                    id = "phrase_live_chat",
                    label = "Yes, using right now",
                    feedbackCategory = FeedbackCategory.SLANG_DIALECT,
                    rating = 5,
                    confirmationMessage = "Got it! Keeping real-chat $category phrases prioritized."
                ),
                ContextualCheckInOption(
                    id = "phrase_browsing",
                    label = "Just browsing & learning",
                    feedbackCategory = FeedbackCategory.GENERAL,
                    rating = 5,
                    confirmationMessage = "Thanks for sharing — happy exploring!"
                )
            ),
            contextSnippet = phraseBangla.trim().take(80)
        )
        lastShownMoment = ContextualMomentType.PHRASEBOOK_REAL_USE
        _state.update {
            it.copy(
                milestoneCounter = nextCount,
                activePrompt = prompt
            )
        }
    }

    fun submitQuickAnswer(
        option: ContextualCheckInOption,
        sourceContext: String? = null,
        translationContext: String? = null
    ) {
        val prompt = _state.value.activePrompt
        FeedbackRepository.submitFeedback(
            UserFeedback(
                rating = option.rating,
                category = option.feedbackCategory,
                feedbackText = "[Check-in: ${prompt?.momentType?.name ?: "GENERAL"}] ${option.label}",
                sourceContext = sourceContext ?: prompt?.contextSnippet,
                translationContext = translationContext
            )
        )
        val nextAnswered = _state.value.answeredCount + 1
        prefs?.edit()?.putInt(KEY_ANSWERED_COUNT, nextAnswered)?.apply()
        _state.update {
            it.copy(
                activePrompt = null,
                answeredCount = nextAnswered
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
                activePrompt = null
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
