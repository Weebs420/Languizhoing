package com.example.banglatranslator.model

import androidx.compose.runtime.Immutable

/**
 * Internal Kotler Consumer Product Classification taxonomy (Buying Habits):
 * - CONVENIENCE: Frequently purchased, minimal comparison effort
 * - SHOPPING:    Compared on quality, price, and fit before committing
 * - SPECIALTY:   Unique brand differentiation worth special effort
 * - EMERGENCY:   Unexpected urgent need requiring instant clarity
 * - UNSOUGHT:    Valuable capabilities users do not actively search for
 */
enum class ConsumerProductClass(
    val rank: Int,
    val label: String,
    val shortSummary: String,
    val frequencyLabel: String,
    val decisionEffortLabel: String
) {
    CONVENIENCE(1, "Convenience", "Frequently purchased", "High (Daily)", "Minimal (<5s)"),
    SHOPPING(2, "Shopping", "Compare before buying", "Periodic", "Moderate-High"),
    SPECIALTY(3, "Specialty", "Unique brand, special effort", "Intentional", "High Loyalty"),
    EMERGENCY(4, "Emergency", "Unexpected need", "Sudden / Urgent", "Zero Deliberation"),
    UNSOUGHT(5, "Unsought", "Not actively searched for", "Low Awareness", "Prompted Discovery")
}

@Immutable
data class ConsumerClassSpec(
    val productClass: ConsumerProductClass,
    val customerMindset: String,
    val emotionalPosture: String,
    val mappedWorkflows: List<String>,
    val internalGuardrail: String,
    val linkedProductLevel: ProductLevel
)

enum class UrgentCategory(val label: String) {
    ALL("All"),
    MEDICAL("Medical"),
    TRANSIT("Transit"),
    DOCUMENTS("Docs & Help"),
    ALLERGY("Allergy")
}

@Immutable
data class UrgentPhraseEntry(
    val id: String,
    val category: UrgentCategory,
    val englishPhrase: String,
    val banglaPhrase: String,
    val phonetic: String,
    val contextNote: String
)

@Immutable
data class DailyShortcutEntry(
    val id: String,
    val label: String,
    val sourceText: String,
    val sourceLang: TargetLanguage,
    val targetLang: TargetLanguage,
    val tone: Tone
)

enum class DiscoveryTipTarget {
    OFFLINE_PACKS,
    SPLIT_CONVERSATION,
    VOCAB_FLASHCARDS,
    GRAMMAR_GUIDE,
    URGENT_PHRASES
}

@Immutable
data class ProactiveDiscoveryTip(
    val id: String,
    val title: String,
    val message: String,
    val actionLabel: String,
    val target: DiscoveryTipTarget,
    val originClass: ConsumerProductClass = ConsumerProductClass.UNSOUGHT
)

@Immutable
data class ConsumerContextSignal(
    val detectedClass: ConsumerProductClass,
    val isUrgentContext: Boolean,
    val internalPromptDirective: String,
    val suggestedDiscoveryTip: ProactiveDiscoveryTip?,
    val recommendedCoachingGoalId: String
)

@Immutable
data class PlanComparisonRow(
    val feature: String,
    val freeValue: String,
    val learnerValue: String,
    val coachValue: String,
    val proValue: String,
    val studentPassValue: String = "Included",
    val careerSprintValue: String = "Included",
    val premiumValue: String = "Included",
    val executiveTeamValue: String = "Included"
) {
    fun valueForTier(tierId: String): String = when (tierId) {
        "free" -> freeValue
        "student_pass" -> studentPassValue
        "learner" -> learnerValue
        "coach" -> coachValue
        "career_sprint" -> careerSprintValue
        "pro" -> proValue
        "premium" -> premiumValue
        "executive_team" -> executiveTeamValue
        else -> "—"
    }
}

@Immutable
data class CoachingGoalOption(
    val id: String,
    val label: String,
    val subtitle: String,
    val recommendedTierId: String,
    val whyBestFit: String
)
