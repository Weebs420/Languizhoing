package com.example.banglatranslator.model

import androidx.compose.runtime.Immutable

/**
 * Internal Behavioral Psychology Model:
 * Storytelling, Multi-Factor Causal Attribution & Conceptual Models.
 *
 * - STORYTELLING_SCAFFOLDING: Stories resonate with lived experience and give memorable examples.
 * - MULTI_FACTOR_CAUSATION: Outcomes stem from linked chains of events rather than one single cause.
 * - CONCEPTUAL_MODEL_BUILDER: Mental stories help learners predict outcomes and handle surprises.
 *
 * Strictly internal model — psychology terminology is hidden from consumer UI.
 */
enum class CausalPsychologyPillar(
    val order: Int,
    val title: String,
    val coreInsight: String,
    val bhashaDesignGoal: String
) {
    STORYTELLING_SCAFFOLDING(
        order = 1,
        title = "Storytelling & Relatable Examples",
        coreInsight = "People naturally form explanations and generalizations through stories that resonate with lived experiences.",
        bhashaDesignGoal = "Ground Phrasebook slang, idioms, and tones in vivid real-life Bangla scenes so learners remember who uses them and when."
    ),
    MULTI_FACTOR_CAUSATION(
        order = 2,
        title = "Multi-Factor Causal Chains",
        coreInsight = "Events rarely have a single cause; a chain of linked conditions shapes the result, and changing any one link changes the outcome.",
        bhashaDesignGoal = "Show a 3-step chain (Listener + Meaning Shift + Situation) behind every translation instead of letting users assume word-for-word causes."
    ),
    CONCEPTUAL_MODEL_BUILDER(
        order = 3,
        title = "Actionable Conceptual Models",
        coreInsight = "Conceptual models are explanatory stories that help people predict action outcomes and handle unexpected responses.",
        bhashaDesignGoal = "Provide interactive 'What If One Link Changes' tone previews so learners evolve naive mental models into reliable Bangla intuition."
    )
}

@Immutable
data class CausalPrincipleSpec(
    val pillar: CausalPsychologyPillar,
    val commonMisconception: String,
    val bhashaAiSolution: String,
    val primarySurface: String,
    val successMetric: String
)

@Immutable
data class CausalChainNode(
    val stepNumber: Int,
    val factorLabel: String,
    val factorValue: String,
    val causeExplanation: String
)

@Immutable
data class TranslationCausalChain(
    val summaryHeadline: String,
    val nodes: List<CausalChainNode>,
    val counterfactualPrompt: String,
    val counterfactualTone: Tone,
    val counterfactualButtonLabel: String
)

@Immutable
data class ToneStoryVignette(
    val id: String,
    val categoryKey: String?,
    val tone: Tone,
    val scenarioTitle: String,
    val speakerContext: String,
    val storyText: String,
    val sampleBangla: String,
    val sampleEnglish: String,
    val toneShiftContrast: String
)

@Immutable
data class PhraseMomentInsight(
    val whenUsed: String,
    val storySnippet: String,
    val registerShiftHint: String
)
