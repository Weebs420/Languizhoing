package com.example.banglatranslator.model

import androidx.compose.runtime.Immutable

/**
 * Internal UX Research Engine:
 * Contextual Interview Transition & Respectful Observation Framework.
 *
 * Captures the four foundational principles for transitioning into live contextual observation:
 * 1. EXPLAIN_WHAT_HAPPENS: Explicitly explain what will happen and what is needed.
 * 2. WATCH_WHILE_WORKING: Watch natural, real-world tasks unfold without staging artificial tests.
 * 3. TIMELY_OBSERVATION_CHECKINS: Interrupt briefly right when an interesting observation happens.
 * 4. BAD_TIME_PAUSE_SIGNAL: Empower the participant to signal a bad time and pause gracefully.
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
        bhashaAiTranslation = "Every inline check-in briefly states why it appeared and what 1-tap feedback helps improve Bangla phrasing."
    ),
    WATCH_WHILE_WORKING(
        order = 2,
        title = "Watch Real Tasks Unfold",
        methodPrinciple = "Watch while users perform their authentic everyday work instead of interrupting entry with test modals.",
        bhashaAiTranslation = "Translator and Phrasebook stay completely unobstructed on entry; prompts appear only after real task milestones."
    ),
    TIMELY_OBSERVATION_CHECKINS(
        order = 3,
        title = "Moment-of-Action Discussion",
        methodPrinciple = "Discuss interesting observations right when they happen—like tone adjustments or idiom handoffs—while intent is fresh.",
        bhashaAiTranslation = "Soft inline cards surface directly below Translator results or inside Phrasebook right after copying or switching tones."
    ),
    BAD_TIME_PAUSE_SIGNAL(
        order = 4,
        title = "Respectful 'Bad Time' Signal",
        methodPrinciple = "Explicitly tell users they can say if it is a bad time for an interruption, and respect that boundary immediately.",
        bhashaAiTranslation = "A 48.dp+ 'Busy now' button immediately pauses all check-ins across Translator and Phrasebook until the learner resumes."
    )
}

enum class ContextualObservationSurface {
    TRANSLATOR,
    PHRASEBOOK
}

enum class ContextualMomentType {
    TRANSLATOR_TONE_SHIFT,
    TRANSLATOR_PHRASEBOOK_HANDOFF,
    PHRASEBOOK_REAL_USE
}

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
    val contextSnippet: String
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
data class ContextualInterviewRuntimeState(
    val isInitialized: Boolean = false,
    val isBusyPaused: Boolean = false,
    val activePrompt: ContextualCheckInPrompt? = null,
    val answeredCount: Int = 0,
    val milestoneCounter: Int = 0
)
