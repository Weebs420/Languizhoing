package com.example.banglatranslator.model

import androidx.compose.runtime.Immutable

/**
 * Internal UX Research Engine:
 * Contextual Interview Transition, Watch-Learn Observation & Wrap-Up Validation Framework.
 *
 * Captures foundational principles across the entire interview lifecycle:
 * 1. EXPLAIN_WHAT_HAPPENS: Explicitly explain what will happen and what is needed.
 * 2. WATCH_WHILE_WORKING: Watch natural tasks unfold without staging artificial tests.
 * 3. TIMELY_OBSERVATION_CHECKINS: Explore open-ended "why" and external resources selectively.
 * 4. BAD_TIME_PAUSE_SIGNAL: Empower the participant to signal a bad time and pause gracefully.
 * 5. DEFER_VALIDATION_TO_WRAPUP: Avoid over-validating mid-flow; summarize for final confirmation/correction.
 *
 * Strictly internal — research/methodology jargon is never exposed in consumer UI copy.
 */
enum class ContextualInterviewPillar(
    val order: Int,
    val title: String,
    val methodPrinciple: String,
    val bhashaAiTranslation: String
) {
    EXPLAIN_WHAT_HAPPENS(
        order = 1,
        title = "Explicit Expectations & Need",
        methodPrinciple = "Transition clearly by explaining what will happen during observation and what input you need from the user.",
        bhashaAiTranslation = "Every inline check-in briefly states why it appeared and what optional context helps improve Bangla phrasing."
    ),
    WATCH_WHILE_WORKING(
        order = 2,
        title = "Watch Real Tasks & Variations",
        methodPrinciple = "Observe standard steps, uncommon workflow variations, and external resources without interrupting initial work.",
        bhashaAiTranslation = "Translator and Phrasebook log copy, share, handoff, and tone-shift paths silently on entry."
    ),
    TIMELY_OBSERVATION_CHECKINS(
        order = 3,
        title = "Open-Ended 'Why & What App' Probes",
        methodPrinciple = "Ask open-ended questions selectively right when interesting actions happen to understand intent and external tools.",
        bhashaAiTranslation = "Check-ins include quick external-app pills (Chat, Email, Live talk) and an optional short 'why' note."
    ),
    BAD_TIME_PAUSE_SIGNAL(
        order = 4,
        title = "Respectful 'Bad Time' Signal",
        methodPrinciple = "Explicitly tell users they can say if it is a bad time for an interruption, and respect that boundary immediately.",
        bhashaAiTranslation = "A 48.dp+ 'Busy now' button immediately pauses all check-ins and summaries until the learner resumes."
    ),
    DEFER_VALIDATION_TO_WRAPUP(
        order = 5,
        title = "Deferred Wrap-Up & Correction",
        methodPrinciple = "Avoid validating interpretations repeatedly mid-flow; hold observations until wrap-up so users confirm or correct understandings.",
        bhashaAiTranslation = "After 3+ natural actions, a calm session recap invites 1-tap confirmation ('Looks right') or editable clarification."
    )
}

enum class ContextualObservationSurface {
    TRANSLATOR,
    PHRASEBOOK
}

enum class ContextualMomentType {
    TRANSLATOR_TONE_SHIFT,
    TRANSLATOR_PHRASEBOOK_HANDOFF,
    TRANSLATOR_COPY_SHARE,
    PHRASEBOOK_REAL_USE
}

enum class ContextualActionKind(val displayName: String) {
    TONE_SHIFT("Tone Switch"),
    COPY_PHRASE("Copy Phrase"),
    SHARE_PHRASE("Share Phrase"),
    PHRASEBOOK_HANDOFF("Phrasebook to Translator")
}

@Immutable
data class ContextualObservationEvent(
    val surface: ContextualObservationSurface,
    val actionKind: ContextualActionKind,
    val detailLabel: String,
    val isVariation: Boolean = false,
    val externalAppHint: String? = null
)

@Immutable
data class ContextualCheckInOption(
    val id: String,
    val label: String,
    val feedbackCategory: FeedbackCategory,
    val rating: Int,
    val confirmationMessage: String
)

@Immutable
data class ContextualCheckInPrompt(
    val momentType: ContextualMomentType,
    val surface: ContextualObservationSurface,
    val headerLabel: String,
    val expectationNotice: String,
    val question: String,
    val options: List<ContextualCheckInOption>,
    val contextSnippet: String,
    val externalAppChips: List<String> = listOf("Chat / WhatsApp", "Work / Email", "Live conversation"),
    val openEndedPlaceholder: String = "Optional: why this choice or what app are you using?"
)

enum class ContextualWrapUpStage {
    HIDDEN,
    READY,
    CONFIRMED,
    CORRECTED
}

@Immutable
data class SessionWorkflowSummary(
    val headline: String,
    val observedStepsSummary: String,
    val variationsAndToolsNote: String,
    val stage: ContextualWrapUpStage = ContextualWrapUpStage.READY,
    val totalActionsObserved: Int = 0
)

@Immutable
data class FacilitationScriptStage(
    val stepOrder: Int,
    val stageName: String,
    val verbatimTransitionScript: String,
    val whatFacilitatorNeeds: String,
    val badTimeSafeguard: String
)

@Immutable
data class ContextualObservationGuideItem(
    val surface: ContextualObservationSurface,
    val triggerMoment: String,
    val whatToWatchFor: String,
    val openProbeQuestion: String,
    val pauseRespectRule: String
)

@Immutable
data class WrapUpChecklistItem(
    val stepOrder: Int,
    val phaseTitle: String,
    val moderatorAction: String,
    val biasAvoidanceNote: String
)

@Immutable
data class ContextualInterviewRuntimeState(
    val isInitialized: Boolean = false,
    val isBusyPaused: Boolean = false,
    val activePrompt: ContextualCheckInPrompt? = null,
    val answeredCount: Int = 0,
    val milestoneCounter: Int = 0,
    val observedEvents: List<ContextualObservationEvent> = emptyList(),
    val notedExternalResources: List<String> = emptyList(),
    val wrapUpSummary: SessionWorkflowSummary? = null,
    val hasCompletedWrapUpThisSession: Boolean = false
)
