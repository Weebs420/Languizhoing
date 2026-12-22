package com.example.banglatranslator.model.tutor

/**
 * Core contracts for the incremental Bhasha AI Tutor English-learning loop.
 * Deliberately excludes Big Five traits, clinical labels, and CEFR claims.
 */
enum class TutorTask {
    EXPLAIN,
    GUIDED_PRACTICE,
    INDEPENDENT_PRACTICE,
    ROLEPLAY
}

enum class LearningEvidence {
    HINTED,
    INDEPENDENT
}

enum class TutorTurnRole {
    LEARNER,
    TUTOR
}

enum class ObjectiveProgressState(val label: String) {
    NOT_ASSESSED("Not assessed"),
    PRACTISING("Practising"),
    REVIEW_DUE("Review due"),
    PROVISIONALLY_DEMONSTRATED("Provisionally demonstrated")
}

data class TutorTurnRequest(
    val sessionId: String,
    val task: TutorTask,
    val objectiveId: String,
    val learnerMessage: String,
    val targetLanguage: String = "en",
    val explanationLanguage: String = "bn",
    val levelHint: String? = null,
    val coachStyleId: String? = null,
    val recentErrorCodes: List<String> = emptyList(),
    val currentPromptId: String? = null,
    val evidenceHintUsed: Boolean = false
)

data class TutorTurnResponse(
    val turnId: String,
    val task: TutorTask,
    val message: String,
    val examples: List<String>,
    val exercise: TutorExercise?,
    val assessment: TutorAssessment?,
    val promptVersion: String
)

data class TutorExercise(
    val promptId: String,
    val instruction: String,
    val expectedResponseForm: String,
    val hints: List<String>
)

data class TutorAssessment(
    val criteria: List<CriterionScore>,
    val feedback: String,
    val correctedAnswer: String?,
    val evidence: LearningEvidence
)

data class CriterionScore(
    val criterionId: String,
    val score: Int, // 0..4, validated by backend and client
    val evidenceText: String
)

enum class TutorApiErrorKind {
    NOT_CONFIGURED,
    INVALID_INPUT,
    AUTH_REQUIRED,
    QUOTA_EXCEEDED,
    BAD_MODEL_OUTPUT,
    SERVICE_UNAVAILABLE,
    NETWORK_ERROR
}

data class TutorApiError(
    val kind: TutorApiErrorKind,
    val code: String,
    val message: String,
    val httpStatus: Int? = null
)

sealed class TutorApiResult {
    data class Success(val response: TutorTurnResponse) : TutorApiResult()
    data class Failure(val error: TutorApiError) : TutorApiResult()
}

data class RubricCriterion(
    val id: String,
    val label: String,
    val description: String
)

data class GrammarObjective(
    val id: String,
    val title: String,
    val shortFocus: String,
    val explanationEn: String,
    val explanationBn: String,
    val examples: List<Pair<String, String>>,
    val guidedExercise: TutorExercise,
    val independentExercise: TutorExercise,
    val rubric: List<RubricCriterion>,
    val rubricVersion: String
)

/**
 * Explicit tone and explanation-format configuration only.
 * Never alters correctness criteria, rubric scoring, or mastery policy.
 */
data class CoachStyleConfig(
    val id: String,
    val label: String,
    val toneDescription: String
)

object TutorCoachStyles {
    val all: List<CoachStyleConfig> = listOf(
        CoachStyleConfig(
            id = "clear_direct",
            label = "Clear & Direct",
            toneDescription = "Short, structured explanations with one direct example."
        ),
        CoachStyleConfig(
            id = "warm_supportive",
            label = "Warm & Step-by-Step",
            toneDescription = "Encouraging tone with small steps and Bangla support notes."
        ),
        CoachStyleConfig(
            id = "exam_concise",
            label = "Concise & Focused",
            toneDescription = "Compact rules and crisp corrective feedback without extra filler."
        )
    )

    fun byId(id: String?): CoachStyleConfig =
        all.firstOrNull { it.id == id } ?: all.first()
}

/**
 * Small, human-reviewed English grammar objective set for Bangla-speaking learners.
 * Provides static preview material without fabricating assessment scores.
 */
object TutorObjectiveCatalog {
    const val PAST_SIMPLE_REGULAR = "en.past_simple.regular_verbs"
    const val PRESENT_SIMPLE_SVA = "en.subject_verb_agreement.present_simple"

    val objectives: List<GrammarObjective> = listOf(
        GrammarObjective(
            id = PAST_SIMPLE_REGULAR,
            title = "Past Simple: Regular Verbs",
            shortFocus = "Talking about finished past actions using -ed",
            explanationEn = "Use the past simple (-ed) for actions that started and finished at a specific time in the past. Add -ed to most regular verbs (walk → walked), -d if it ends in e (decide → decided), and drop y for -ied after a consonant (study → studied).",
            explanationBn = "অতীতের নির্দিষ্ট সময়ে শুরু হয়ে শেষ হওয়া কাজের জন্য regular verb-এর শেষে -ed যোগ করুন। শব্দের শেষে e থাকলে শুধু -d (decide → decided), আর consonant + y থাকলে y বাদ দিয়ে -ied (study → studied)।",
            examples = listOf(
                "I visited my cousin yesterday." to "আমি গতকাল আমার কাজিনের বাসায় গিয়েছিলাম।",
                "She finished the report last night." to "সে গত রাতে রিপোর্টটি শেষ করেছে।",
                "They studied for two hours before dinner." to "তারা রাতের খাবারের আগে দুই ঘণ্টা পড়েছিল।"
            ),
            guidedExercise = TutorExercise(
                promptId = "ps_reg_guided_1",
                instruction = "Rewrite this sentence in the past simple: \"Every day I walk to the station and study on the train.\"",
                expectedResponseForm = "One English sentence using \"walked\" and \"studied\" with a past time marker (e.g., \"Yesterday...\").",
                hints = listOf(
                    "Change \"walk\" to past simple by adding -ed.",
                    "\"study\" ends with consonant + y, so change y to -ied."
                )
            ),
            independentExercise = TutorExercise(
                promptId = "ps_reg_indep_1",
                instruction = "Write 1-2 sentences describing two regular actions you completed last weekend. Use a past time marker and avoid copying the example sentence.",
                expectedResponseForm = "Original English sentence(s) with at least two correctly formed regular past-simple verbs.",
                hints = emptyList()
            ),
            rubric = listOf(
                RubricCriterion(
                    id = "verb_form",
                    label = "Past-tense form",
                    description = "Forms regular -ed / -d / -ied verbs accurately."
                ),
                RubricCriterion(
                    id = "time_context",
                    label = "Time framing",
                    description = "Places the action clearly in finished past time."
                ),
                RubricCriterion(
                    id = "sentence_clarity",
                    label = "Sentence clarity",
                    description = "Conveys the intended meaning in readable English."
                )
            ),
            rubricVersion = "ps_reg_v1"
        ),
        GrammarObjective(
            id = PRESENT_SIMPLE_SVA,
            title = "Present Simple: Subject-Verb Agreement",
            shortFocus = "Using -s / -es with he, she, and it",
            explanationEn = "In the present simple, add -s or -es to the verb when the subject is third-person singular (he, she, it, or one person/thing). Keep the base verb for I, you, we, and they. Use -es after s, sh, ch, x, or o (go → goes, watch → watches).",
            explanationBn = "Present simple-এ subject যদি he, she, it বা একজন ব্যক্তি/বস্তু হয়, তবে verb-এর শেষে -s বা -es যোগ করতে হয়। I, you, we, they হলে মূল verb অপরিবর্তিত থাকে (go → goes, watch → watches)।",
            examples = listOf(
                "He works remotely from Dhaka." to "সে ঢাকা থেকে রিমোটলি কাজ করে।",
                "My sister watches the news every morning." to "আমার বোন প্রতিদিন সকালে খবর দেখে।",
                "We practice speaking together twice a week." to "আমরা সপ্তাহে দুবার একসাথে কথা বলার চর্চা করি।"
            ),
            guidedExercise = TutorExercise(
                promptId = "ps_sva_guided_1",
                instruction = "Fix the verb forms in this sentence: \"She go to the office early and check her messages before tea.\"",
                expectedResponseForm = "One English sentence using \"goes\" and \"checks\" accurately.",
                hints = listOf(
                    "\"She\" is third-person singular, so \"go\" takes -es.",
                    "Don't forget the -s on the second verb \"check\" too."
                )
            ),
            independentExercise = TutorExercise(
                promptId = "ps_sva_indep_1",
                instruction = "Write 1-2 original sentences about a friend's or family member's daily routine using \"he\", \"she\", or a single person's name and two different present-simple verbs.",
                expectedResponseForm = "Original English sentence(s) showing consistent -s / -es agreement.",
                hints = emptyList()
            ),
            rubric = listOf(
                RubricCriterion(
                    id = "agreement_accuracy",
                    label = "Third-person -s/-es",
                    description = "Adds -s/-es consistently for he/she/it and omits it for I/you/we/they."
                ),
                RubricCriterion(
                    id = "spelling_rule",
                    label = "Ending spelling",
                    description = "Applies -s, -es, or -ies spelling correctly."
                ),
                RubricCriterion(
                    id = "sentence_clarity",
                    label = "Sentence clarity",
                    description = "Produces a clear, natural present-simple statement."
                )
            ),
            rubricVersion = "ps_sva_v1"
        )
    )

    fun byId(id: String): GrammarObjective =
        objectives.firstOrNull { it.id == id } ?: objectives.first()

    fun isSupported(id: String): Boolean =
        objectives.any { it.id == id }
}
