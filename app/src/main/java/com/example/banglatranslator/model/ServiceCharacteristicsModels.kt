package com.example.banglatranslator.model

/**
 * Internal Services Marketing I-I-V Classification Model:
 * - INTANGIBILITY: Cannot touch or see before purchase.
 * - INSEPARABILITY: Produced and consumed together.
 * - VARIABILITY: Quality may differ depending on provider, time, and place.
 *
 * Strictly internal engineering & strategy taxonomy—hidden from end-user UI.
 */
enum class ServiceCharacteristic(
    val internalTitle: String,
    val coreDefinition: String
) {
    INTANGIBILITY(
        internalTitle = "I - Intangibility",
        coreDefinition = "Cannot touch or see before purchase."
    ),
    INSEPARABILITY(
        internalTitle = "I - Inseparability",
        coreDefinition = "Produced and consumed together."
    ),
    VARIABILITY(
        internalTitle = "V - Variability",
        coreDefinition = "Quality may differ depending on provider, time and place."
    )
}

data class ServiceCharacteristicSpec(
    val characteristic: ServiceCharacteristic,
    val appChallenge: String,
    val customerAnxiety: String,
    val mitigationWorkflows: List<String>,
    val internalGuardrail: String
)

enum class TranslationConfidenceTier(
    val badgeLabel: String,
    val summaryTitle: String
) {
    HIGH_CULTURAL_AI(
        badgeLabel = "High Clarity · AI",
        summaryTitle = "Full Cultural AI Translation"
    ),
    VERIFIED_OFFLINE_PACK(
        badgeLabel = "Offline Match",
        summaryTitle = "Verified Offline Dictionary / Urgent Match"
    ),
    BASIC_OFFLINE_ESTIMATE(
        badgeLabel = "Offline Basic",
        summaryTitle = "Offline Heuristic Estimate"
    )
}

data class TranslationReliabilityReport(
    val tier: TranslationConfidenceTier,
    val reliabilityScore: Int,
    val engineVersion: String,
    val badgeLabel: String,
    val summaryTitle: String,
    val explanation: String,
    val registerCoverageNote: String,
    val canRetryWithAi: Boolean
)

data class SampleLessonLine(
    val id: String,
    val registerBadge: String,
    val speakerContext: String,
    val englishText: String,
    val banglaText: String,
    val phonetic: String,
    val insightNote: String
)

data class SampleLessonModule(
    val id: String,
    val title: String,
    val subtitle: String,
    val durationLabel: String,
    val lines: List<SampleLessonLine>,
    val quizPrompt: String,
    val quizOptions: List<String>,
    val correctOptionIndex: Int,
    val quizExplanation: String,
    val recommendedTierId: String
)

data class CoachStandardPillar(
    val id: String,
    val title: String,
    val shortSummary: String,
    val verificationDetail: String
)

data class SessionPrepBookingRecord(
    val coachId: Int,
    val coachName: String,
    val focusGoal: String,
    val dialectTrack: String,
    val checkedPrepItems: List<String>,
    val customNote: String
)

/**
 * Internal Services Marketing Triangle Model:
 * - EXTERNAL: Company -> Customers (Attract customers with clear promises & shareable previews).
 * - INTERNAL: Company -> Employees/Mentors & AI Engine (Train, calibrate, and motivate delivery teams).
 * - INTERACTIVE: Employee/AI <-> Customer Interaction (Deliver & recover promises in real time).
 *
 * Strictly internal engineering & strategy taxonomy—never exposed verbatim in end-user UI.
 */
enum class ServiceMarketingType(
    val internalTitle: String,
    val triangleLink: String,
    val coreDefinition: String
) {
    EXTERNAL(
        internalTitle = "External Service Marketing",
        triangleLink = "Company -> Customers (Making the Promise)",
        coreDefinition = "Attract customers with transparent value propositions, sample previews, and shareable referral moments."
    ),
    INTERNAL(
        internalTitle = "Internal Service Marketing",
        triangleLink = "Company -> Mentors & AI Standards (Enabling the Promise)",
        coreDefinition = "Train, standardize, and motivate mentors and AI quality rubrics so every interaction meets one quality bar."
    ),
    INTERACTIVE(
        internalTitle = "Interactive Service Marketing",
        triangleLink = "Mentors / AI <-> Customers (Delivering the Promise)",
        coreDefinition = "Deliver and co-create service quality during live interactions with instant feedback and recovery loops."
    )
}

data class ServiceMarketingPillarSpec(
    val type: ServiceMarketingType,
    val focusGoal: String,
    val bhashaTouchpoints: List<String>,
    val qualityMetric: String,
    val internalGuardrail: String
)

data class InternalEnablementStandard(
    val id: String,
    val roleTarget: String,
    val trainingFocus: String,
    val motivationAndSla: String
)

data class SharePreviewTemplate(
    val id: String,
    val badge: String,
    val title: String,
    val banglaText: String,
    val englishText: String,
    val culturalHighlight: String
)

data class FeedbackQuickIssueTag(
    val id: String,
    val label: String,
    val suggestedActionLabel: String,
    val targetTone: Tone? = null,
    val opensOfflinePacks: Boolean = false,
    val feedbackCategory: FeedbackCategory = FeedbackCategory.TRANSLATION_QUALITY,
    val preFilledNote: String
)

