package com.example.banglatranslator.model

enum class TutorMessageRole(val apiRole: String) {
    USER("user"),
    ASSISTANT("model")
}

enum class CoachLanguage(val label: String, val code: String) {
    ENGLISH("English", "en"),
    SPANISH("Spanish", "es"),
    PORTUGUESE("Portuguese", "pt"),
    FRENCH("French", "fr"),
    GERMAN("German", "de"),
    JAPANESE("Japanese", "ja"),
    CHINESE("Chinese", "zh")
}

enum class CoachSkill(val label: String) {
    SPEAKING("Speaking"),
    LISTENING("Listening"),
    READING("Reading"),
    WRITING("Writing"),
    GRAMMAR("Grammar"),
    VOCABULARY("Vocabulary"),
    PRONUNCIATION("Pronunciation")
}

enum class BigFiveDomain(val label: String, val facets: List<String>) {
    OPENNESS("Openness", listOf("Fantasy", "Aesthetics", "Feelings", "Actions", "Ideas", "Values")),
    CONSCIENTIOUSNESS(
        "Conscientiousness",
        listOf("Competence", "Order", "Dutifulness", "Achievement striving", "Self-discipline", "Deliberation")
    ),
    EXTRAVERSION(
        "Extraversion",
        listOf("Warmth", "Gregariousness", "Assertiveness", "Activity", "Excitement-seeking", "Positive emotions")
    ),
    AGREEABLENESS(
        "Agreeableness",
        listOf("Trust", "Straightforwardness", "Altruism", "Compliance", "Modesty", "Tender-mindedness")
    ),
    NEUROTICISM(
        "Neuroticism",
        listOf("Anxiety", "Angry hostility", "Depression", "Self-consciousness", "Impulsiveness", "Vulnerability")
    )
}

enum class SessionContext(val label: String, val guidance: String) {
    CASUAL("Casual conversation", "familiar, informal, private practice with learner choice"),
    FORMAL_ASSESSMENT("Formal assessment", "novel or formal public assessment with explicit instructions and defined responses"),
    WORKPLACE("Workplace", "professional communication with realistic social stakes"),
    ACADEMIC("Academic study", "structured study with clear learning objectives"),
    TRAVEL("Travel scenario", "practical real-world conversation in an unfamiliar setting")
}

enum class TopicFamiliarity(val label: String) {
    FAMILIAR("Familiar topic"),
    UNFAMILIAR("New topic"),
    UNSPECIFIED("Not specified")
}

enum class TimePressure(val label: String) {
    RELAXED("Relaxed pace"),
    LIMITED("Time-limited"),
    UNSPECIFIED("No time setting")
}

enum class InstructionDetail(val label: String) {
    CONCISE("Brief instructions"),
    DETAILED("Step-by-step instructions"),
    UNSPECIFIED("Default instructions")
}

enum class LearnerChoice(val label: String) {
    OPEN("Open choice"),
    GUIDED("Guided choices"),
    UNSPECIFIED("Default choice")
}

enum class ResponseFormat(val label: String) {
    FREE("Free response"),
    FOCUSED("Focused response"),
    UNSPECIFIED("Default response")
}

enum class SessionDuration(val label: String) {
    BRIEF("Brief session"),
    EXTENDED("Extended session"),
    UNSPECIFIED("Default duration")
}

enum class LearnerMomentState(val label: String) {
    CONFIDENT("Confident"),
    NERVOUS("Nervous"),
    TIRED("Tired"),
    CURIOUS("Curious"),
    RELAXED("Relaxed"),
    UNSPECIFIED("Not shared")
}

enum class LearnerStressPreference(val label: String) {
    NORMAL("Standard task pressure"),
    LOWER_PRESSURE("Prefer lower pressure"),
    PAUSE_OR_CHANGE("Prefer pause or change"),
    UNSPECIFIED("Not specified")
}

enum class CopingStrategy(val label: String) {
    PROBLEM_FOCUSED("Create a practical plan"),
    EMOTION_FOCUSED("Talk through and reduce worry"),
    AVOIDANCE("Pause or change the difficult task"),
    UNSPECIFIED("No preference")
}

enum class ObservableAvoidance(val label: String) {
    NONE("No repeated avoidance recorded"),
    OCCASIONAL("Occasionally pauses difficult tasks"),
    REPEATED("Repeatedly postpones or exits difficult tasks"),
    UNSPECIFIED("Not specified")
}

data class CoachingSituation(
    val context: SessionContext = SessionContext.CASUAL,
    val topicFamiliarity: TopicFamiliarity = TopicFamiliarity.UNSPECIFIED,
    val timePressure: TimePressure = TimePressure.UNSPECIFIED,
    val instructionDetail: InstructionDetail = InstructionDetail.UNSPECIFIED,
    val learnerChoice: LearnerChoice = LearnerChoice.UNSPECIFIED,
    val responseFormat: ResponseFormat = ResponseFormat.UNSPECIFIED,
    val sessionDuration: SessionDuration = SessionDuration.UNSPECIFIED,
    val learnerMomentState: LearnerMomentState = LearnerMomentState.UNSPECIFIED,
    val stressPreference: LearnerStressPreference = LearnerStressPreference.UNSPECIFIED,
    val copingStrategy: CopingStrategy = CopingStrategy.UNSPECIFIED,
    val observableAvoidance: ObservableAvoidance = ObservableAvoidance.UNSPECIFIED
) {
    fun sameTaskConditions(other: CoachingSituation): Boolean =
        copy(
            learnerMomentState = LearnerMomentState.UNSPECIFIED,
            stressPreference = LearnerStressPreference.UNSPECIFIED,
            copingStrategy = CopingStrategy.UNSPECIFIED,
            observableAvoidance = ObservableAvoidance.UNSPECIFIED
        ) ==
            other.copy(
                learnerMomentState = LearnerMomentState.UNSPECIFIED,
                stressPreference = LearnerStressPreference.UNSPECIFIED,
                copingStrategy = CopingStrategy.UNSPECIFIED,
                observableAvoidance = ObservableAvoidance.UNSPECIFIED
            )
}

enum class CoachingMode(val label: String) {
    FLUENCY("Fluency-first conversation"),
    SUPPORTIVE("Low-pressure support"),
    SHORT_PRACTICE("Short, low-load practice"),
    SCAFFOLDED("Scaffolded practice"),
    ASSESSMENT("Structured assessment"),
    EXPLORATION("Exploratory practice"),
    STANDARD("Standard coaching")
}

data class CoachOperatingState(
    val mode: CoachingMode,
    val pacing: String,
    val challenge: String,
    val correctionTiming: String,
    val rationale: String
) {
    companion object {
        fun derive(
            personaId: String,
            skill: CoachSkill,
            situation: CoachingSituation,
            recurringErrors: List<RecurringError>
        ): CoachOperatingState {
            val relevantEvidence = recurringErrors.filter {
                it.skill == skill && it.situation.sameTaskConditions(situation)
            }
            val repeatedDifficulty = relevantEvidence.any { it.occurrences >= 2 }

            return when {
                situation.observableAvoidance == ObservableAvoidance.REPEATED ||
                    situation.stressPreference == LearnerStressPreference.PAUSE_OR_CHANGE ||
                    situation.stressPreference == LearnerStressPreference.LOWER_PRESSURE ||
                    situation.learnerMomentState == LearnerMomentState.NERVOUS ->
                    CoachOperatingState(
                        mode = CoachingMode.SUPPORTIVE,
                        pacing = "Offer a shorter, explicit next step and allow the learner to pause.",
                        challenge = when (situation.copingStrategy) {
                            CopingStrategy.PROBLEM_FOCUSED ->
                                "Create a practical plan with one manageable task."
                            CopingStrategy.EMOTION_FOCUSED ->
                                "Acknowledge the difficulty, reduce pressure, and offer one reassuring next step."
                            CopingStrategy.AVOIDANCE ->
                                "Pause the difficult task or offer a lower-pressure alternative."
                            CopingStrategy.UNSPECIFIED ->
                                "Ask the learner which level of pressure and task support they prefer."
                        },
                        correctionTiming = "Separate communication success from error correction; correct only one essential issue.",
                        rationale = "The learner requested lower pressure or a repeated difficult-task pattern was recorded. This is a teaching signal, not a clinical stress diagnosis."
                    )
                situation.learnerMomentState == LearnerMomentState.TIRED ->
                    CoachOperatingState(
                        mode = CoachingMode.SHORT_PRACTICE,
                        pacing = "Use a brief activity with short instructions.",
                        challenge = "Reduce the amount of work, not the learner's assumed ability.",
                        correctionTiming = "Give only the most useful correction after the response.",
                        rationale = "The learner reported feeling tired in this session."
                    )
                situation.context == SessionContext.FORMAL_ASSESSMENT ->
                    CoachOperatingState(
                        mode = CoachingMode.ASSESSMENT,
                        pacing = "Give explicit instructions and allow the learner to finish each response.",
                        challenge = "Use the selected assessment task and stated success criteria.",
                        correctionTiming = "Provide evidence-based feedback after the response.",
                        rationale = "The learner selected a formal assessment situation."
                    )
                repeatedDifficulty ->
                    CoachOperatingState(
                        mode = CoachingMode.SCAFFOLDED,
                        pacing = "Break the task into smaller steps and show one example.",
                        challenge = "Practice the demonstrated recurring pattern before increasing difficulty.",
                        correctionTiming = "Explain the specific evidence and invite another attempt.",
                        rationale = "A similar language pattern has appeared repeatedly in saved examples; this is task evidence, not a learner trait."
                    )
                situation.topicFamiliarity == TopicFamiliarity.UNFAMILIAR ->
                    CoachOperatingState(
                        mode = CoachingMode.EXPLORATION,
                        pacing = "Introduce the topic with context and optional prompts.",
                        challenge = "Explore new vocabulary while allowing the learner to choose a response.",
                        correctionTiming = if (personaId == "conversation" && skill == CoachSkill.SPEAKING) {
                            "Let the learner complete the speaking turn before offering corrections."
                        } else {
                            "Give focused feedback after the learner completes the response."
                        },
                        rationale = "The learner selected a new topic, so provide more context without assuming reduced ability."
                    )
                personaId == "conversation" && skill == CoachSkill.SPEAKING ->
                    CoachOperatingState(
                        mode = CoachingMode.FLUENCY,
                        pacing = "Keep a natural conversational rhythm and let the learner finish.",
                        challenge = "Raise topic difficulty gradually based on demonstrated performance.",
                        correctionTiming = "Do not interrupt; save non-essential corrections until the speaking turn ends.",
                        rationale = "The selected coach and skill prioritize speaking fluency."
                    )
                else ->
                    CoachOperatingState(
                        mode = CoachingMode.STANDARD,
                        pacing = "Use the selected session pace and explicit instructions.",
                        challenge = "Adjust from demonstrated task performance and learner feedback.",
                        correctionTiming = "Correct specific, evidenced errors constructively.",
                        rationale = "No temporary adaptation signal was selected or observed."
                    )
            }
        }
    }
}

data class BigFiveProfile(
    val openness: Int,
    val conscientiousness: Int,
    val extraversion: Int,
    val agreeableness: Int,
    val neuroticism: Int,
    val facetScores: Map<BigFiveDomain, List<Int>> = emptyMap()
) {
    fun summary(includeFacets: Boolean = true): String {
        val domainScores = mapOf(
            BigFiveDomain.OPENNESS to openness,
            BigFiveDomain.CONSCIENTIOUSNESS to conscientiousness,
            BigFiveDomain.EXTRAVERSION to extraversion,
            BigFiveDomain.AGREEABLENESS to agreeableness,
            BigFiveDomain.NEUROTICISM to neuroticism
        )
        return BigFiveDomain.entries.joinToString("; ") { domain ->
            val base = "${domain.label} ${domainScores.getValue(domain)}/100"
            val values = facetScores[domain]
            if (includeFacets && values != null && values.size == domain.facets.size) {
                "$base (${domain.facets.zip(values).joinToString { (facet, score) -> "$facet $score/100" }})"
            } else {
                base
            }
        }
    }

    fun domainScore(domain: BigFiveDomain): Int = when (domain) {
        BigFiveDomain.OPENNESS -> openness
        BigFiveDomain.CONSCIENTIOUSNESS -> conscientiousness
        BigFiveDomain.EXTRAVERSION -> extraversion
        BigFiveDomain.AGREEABLENESS -> agreeableness
        BigFiveDomain.NEUROTICISM -> neuroticism
    }

    fun withDomainScore(domain: BigFiveDomain, score: Int): BigFiveProfile {
        val clamped = score.coerceIn(0, 100)
        return when (domain) {
            BigFiveDomain.OPENNESS -> copy(openness = clamped)
            BigFiveDomain.CONSCIENTIOUSNESS -> copy(conscientiousness = clamped)
            BigFiveDomain.EXTRAVERSION -> copy(extraversion = clamped)
            BigFiveDomain.AGREEABLENESS -> copy(agreeableness = clamped)
            BigFiveDomain.NEUROTICISM -> copy(neuroticism = clamped)
        }
    }

    fun toFlatFacetList(): List<Int> {
        if (facetScores.isEmpty()) return emptyList()
        return BigFiveDomain.entries.flatMap { domain ->
            val existing = facetScores[domain]
            val fallback = domainScore(domain)
            if (existing != null && existing.size == domain.facets.size) {
                existing.map { it.coerceIn(0, 100) }
            } else {
                List(domain.facets.size) { fallback }
            }
        }
    }

    companion object {
        fun fromFlatFacetList(values: List<Int>): Map<BigFiveDomain, List<Int>> {
            if (values.size != 30) return emptyMap()
            var offset = 0
            return BigFiveDomain.entries.associateWith { domain ->
                val slice = values.subList(offset, offset + domain.facets.size).map { it.coerceIn(0, 100) }
                offset += domain.facets.size
                slice
            }
        }
    }
}

data class TutorMessage(
    val role: TutorMessageRole,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val personaId: String = "conversation",
    val language: CoachLanguage = CoachLanguage.ENGLISH,
    val skill: CoachSkill = CoachSkill.SPEAKING,
    val situation: CoachingSituation = CoachingSituation()
)

data class TutorPersona(
    val id: String,
    val name: String,
    val roleDescription: String,
    val teachingStyle: String,
    val isCustom: Boolean = false,
    val bigFive: BigFiveProfile = BigFiveProfile(70, 70, 50, 70, 20),
    val behavioralSpecification: String = ""
)

data class LearnerProfile(
    val goal: String = "",
    val currentLevel: String = "",
    val learningPreferences: String = "",
    val avoid: String = "",
    val supportLanguage: String = "Bangla",
    val individualExperience: String = "",
    val selfBelief: String = "",
    val speakingBehavior: String = "",
    val motivation: String = ""
)

enum class EvidenceSource(val label: String) {
    SELF_REPORTED("Learner self-report"),
    OBSERVED_BEHAVIOR("Observed language behavior"),
    SHARED_EXPERIENCE("Learner-shared experience"),
    TEACHING_EFFECTIVENESS("Teaching response effectiveness")
}

data class LearnerKnowledgeProfile(
    val selfBelief: String,
    val learningPreference: String,
    val observedPattern: String,
    val speakingBehavior: String,
    val motivation: String,
    val evidenceSource: EvidenceSource
)

data class AgentTeachingExperience(
    val personaId: String,
    val sessions: Int = 0,
    val usefulFeedback: Int = 0,
    val lessUsefulFeedback: Int = 0,
    val recentLanguage: String = "",
    val recentSkill: String = "",
    val lastUpdated: Long = 0
) {
    val usefulnessRate: Float
        get() = if (usefulFeedback + lessUsefulFeedback == 0) {
            0f
        } else {
            usefulFeedback.toFloat() / (usefulFeedback + lessUsefulFeedback)
        }
}

enum class ReplyFeedback {
    USEFUL,
    LESS_USEFUL
}

data class LearnerUnderstanding(
    val selfReportedProfile: LearnerProfile,
    val learnerSharedExperience: String,
    val observedPerformance: TutorProgressSnapshot,
    val observedRecurringErrors: List<RecurringError>
)

data class TutorProgressSnapshot(
    val practiceActions: Int = 0,
    val flashcardReviews: Int = 0,
    val masteredWords: Int = 0,
    val goalMatches: Int = 0,
    val streakDays: Int = 0
)

enum class TutorBlockType(val label: String) {
    CORRECTION("Correction"),
    EXPLANATION("Explanation"),
    EXAMPLE("Example"),
    PRACTICE("Practice")
}

data class TutorResponseBlock(
    val type: TutorBlockType,
    val title: String,
    val body: String
)

data class TutorCorrection(
    val pattern: String,
    val learnerExample: String,
    val explanation: String
)

data class TutorReply(
    val text: String,
    val corrections: List<TutorCorrection> = emptyList(),
    val blocks: List<TutorResponseBlock> = emptyList()
)

data class RecurringError(
    val pattern: String,
    val occurrences: Int,
    val latestExample: String,
    val explanation: String,
    val language: CoachLanguage = CoachLanguage.ENGLISH,
    val skill: CoachSkill = CoachSkill.GRAMMAR,
    val situation: CoachingSituation = CoachingSituation()
)

/**
 * Sponsor placement creative supporting free AI Tutor usage.
 * Designed as a swappable slot until an external ad SDK (e.g. AdMob) unit ID is connected.
 */
data class TutorSponsorAd(
    val id: String,
    val sponsorName: String,
    val badge: String,
    val headline: String,
    val body: String,
    val ctaLabel: String,
    val actionTarget: SponsorActionTarget = SponsorActionTarget.HUMAN_COACH
)

enum class SponsorActionTarget {
    HUMAN_COACH,
    PLANS,
    DISMISS_ONLY
}
