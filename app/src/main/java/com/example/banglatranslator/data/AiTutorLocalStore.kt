package com.example.banglatranslator.data

import android.content.Context
import android.content.SharedPreferences
import com.example.banglatranslator.model.AgentTeachingExperience
import com.example.banglatranslator.model.BigFiveDomain
import com.example.banglatranslator.model.BigFiveProfile
import com.example.banglatranslator.model.CoachLanguage
import com.example.banglatranslator.model.CoachSkill
import com.example.banglatranslator.model.CoachingSituation
import com.example.banglatranslator.model.CopingStrategy
import com.example.banglatranslator.model.InstructionDetail
import com.example.banglatranslator.model.LearnerChoice
import com.example.banglatranslator.model.LearnerMomentState
import com.example.banglatranslator.model.LearnerProfile
import com.example.banglatranslator.model.LearnerStressPreference
import com.example.banglatranslator.model.ObservableAvoidance
import com.example.banglatranslator.model.RecurringError
import com.example.banglatranslator.model.ReplyFeedback
import com.example.banglatranslator.model.ResponseFormat
import com.example.banglatranslator.model.SessionContext
import com.example.banglatranslator.model.SessionDuration
import com.example.banglatranslator.model.SponsorActionTarget
import com.example.banglatranslator.model.TimePressure
import com.example.banglatranslator.model.TopicFamiliarity
import com.example.banglatranslator.model.TutorBlockType
import com.example.banglatranslator.model.TutorCorrection
import com.example.banglatranslator.model.TutorMessage
import com.example.banglatranslator.model.TutorMessageRole
import com.example.banglatranslator.model.TutorResponseBlock
import com.example.banglatranslator.model.TutorSponsorAd
import com.example.banglatranslator.model.TutorPersona
import org.json.JSONArray
import org.json.JSONObject

object AiTutorLocalStore {

    private const val PREFS_NAME = "bhasha_ai_tutor_prefs"
    private const val KEY_MESSAGES = "tutor_messages_json"
    private const val KEY_CUSTOM_PERSONAS = "tutor_custom_personas_json"
    private const val KEY_LEARNER_PROFILE = "tutor_learner_profile_json"
    private const val KEY_RECURRING_ERRORS = "tutor_recurring_errors_json"
    private const val KEY_CORRECTIONS = "tutor_corrections_json"
    private const val KEY_BLOCKS = "tutor_blocks_json"
    private const val KEY_ACTIVE_PERSONA = "tutor_active_persona"
    private const val KEY_ACTIVE_LANGUAGE = "tutor_active_language"
    private const val KEY_ACTIVE_SKILL = "tutor_active_skill"
    private const val KEY_ACTIVE_SITUATION = "tutor_active_situation_json"
    private const val KEY_REPLIES_SINCE_AD = "tutor_replies_since_ad"
    private const val KEY_MESSAGE_FEEDBACK = "tutor_message_feedback_json"
    private const val KEY_TEACHING_EXPERIENCE = "tutor_teaching_experience_json"

    private const val MAX_STORED_MESSAGES = 120

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    val builtInPersonas: List<TutorPersona> = listOf(
        TutorPersona(
            id = "conversation",
            name = "Warm Conversation Partner",
            roleDescription = "Friendly daily speaking buddy for natural flow and confidence",
            teachingStyle = "Keep replies encouraging and conversational. Model natural phrasing first, then share 1-2 gentle corrections with brief Bangla support when helpful.",
            behavioralSpecification = "Wait for the learner to finish before correcting; validate meaning first; avoid rapid-fire grammar lists; maintain calm, non-judgmental warmth even after repeated slips.",
            isCustom = false,
            bigFive = BigFiveProfile(
                openness = 78,
                conscientiousness = 65,
                extraversion = 82,
                agreeableness = 90,
                neuroticism = 14,
                facetScores = mapOf(
                    BigFiveDomain.OPENNESS to listOf(72, 70, 82, 78, 84, 80),
                    BigFiveDomain.CONSCIENTIOUSNESS to listOf(68, 60, 66, 68, 64, 64),
                    BigFiveDomain.EXTRAVERSION to listOf(92, 84, 66, 80, 76, 94),
                    BigFiveDomain.AGREEABLENESS to listOf(88, 76, 94, 86, 88, 96),
                    BigFiveDomain.NEUROTICISM to listOf(16, 10, 12, 18, 20, 10)
                )
            )
        ),
        TutorPersona(
            id = "exam_coach",
            name = "Strict Exam Coach",
            roleDescription = "Structured IELTS / JLPT / Goethe / DELF preparation specialist",
            teachingStyle = "Be crisp, objective, and criteria-driven. Give clear band-style feedback, highlight exact grammar or register slips, and set one short retry challenge.",
            behavioralSpecification = "Anchor feedback to explicit exam rubrics; separate fluency, accuracy, and register; offer one concrete upgrade and one retry prompt without harsh or discouraging language.",
            isCustom = false,
            bigFive = BigFiveProfile(
                openness = 58,
                conscientiousness = 94,
                extraversion = 52,
                agreeableness = 54,
                neuroticism = 20,
                facetScores = mapOf(
                    BigFiveDomain.OPENNESS to listOf(42, 50, 48, 56, 78, 74),
                    BigFiveDomain.CONSCIENTIOUSNESS to listOf(95, 96, 92, 95, 94, 92),
                    BigFiveDomain.EXTRAVERSION to listOf(56, 44, 78, 62, 34, 40),
                    BigFiveDomain.AGREEABLENESS to listOf(58, 88, 54, 42, 46, 38),
                    BigFiveDomain.NEUROTICISM to listOf(22, 18, 12, 20, 16, 30)
                )
            )
        ),
        TutorPersona(
            id = "workplace_mentor",
            name = "Concise Workplace Mentor",
            roleDescription = "Executive mentor for interviews, emails, and client calls",
            teachingStyle = "Keep answers crisp and high-signal. Rewrite stiff phrasing into polished professional alternatives and explain tone/politeness stakes.",
            behavioralSpecification = "Lead with a polished rewrite, briefly explain workplace register trade-offs, respect time constraints, and offer one concise follow-up line the learner can reuse immediately.",
            isCustom = false,
            bigFive = BigFiveProfile(
                openness = 68,
                conscientiousness = 88,
                extraversion = 66,
                agreeableness = 68,
                neuroticism = 15,
                facetScores = mapOf(
                    BigFiveDomain.OPENNESS to listOf(52, 60, 58, 72, 84, 80),
                    BigFiveDomain.CONSCIENTIOUSNESS to listOf(90, 88, 86, 92, 86, 86),
                    BigFiveDomain.EXTRAVERSION to listOf(68, 58, 80, 74, 48, 66),
                    BigFiveDomain.AGREEABLENESS to listOf(72, 84, 68, 58, 62, 64),
                    BigFiveDomain.NEUROTICISM to listOf(14, 12, 10, 18, 18, 18)
                )
            )
        ),
        TutorPersona(
            id = "grammar_guide",
            name = "Patient Grammar Guide",
            roleDescription = "Calm step-by-step explainer comparing patterns with Bangla",
            teachingStyle = "Break down tricky grammar, cases, particles, or tones using small Bangla-friendly comparisons. Praise effort and check understanding with one mini prompt.",
            behavioralSpecification = "Teach one rule per turn with a clear Bangla contrast example; scaffold from familiar patterns to new ones; verify understanding with a low-pressure check question.",
            isCustom = false,
            bigFive = BigFiveProfile(
                openness = 72,
                conscientiousness = 86,
                extraversion = 48,
                agreeableness = 88,
                neuroticism = 12,
                facetScores = mapOf(
                    BigFiveDomain.OPENNESS to listOf(60, 68, 72, 66, 88, 78),
                    BigFiveDomain.CONSCIENTIOUSNESS to listOf(88, 90, 84, 80, 86, 88),
                    BigFiveDomain.EXTRAVERSION to listOf(72, 42, 40, 44, 28, 62),
                    BigFiveDomain.AGREEABLENESS to listOf(86, 82, 92, 82, 86, 96),
                    BigFiveDomain.NEUROTICISM to listOf(12, 8, 10, 14, 14, 12)
                )
            )
        ),
        TutorPersona(
            id = "travel_buddy",
            name = "Cultural Travel Buddy",
            roleDescription = "Street-smart companion for airports, cafes, and local etiquette",
            teachingStyle = "Focus on practical spoken phrases, phonetic hints, and polite local customs. Keep energy upbeat and realistic for real-world travel.",
            behavioralSpecification = "Prioritize usable real-world phrases with phonetic cues and etiquette tips; keep scenarios realistic, brief, and adaptable to local comfort levels.",
            isCustom = false,
            bigFive = BigFiveProfile(
                openness = 90,
                conscientiousness = 58,
                extraversion = 86,
                agreeableness = 82,
                neuroticism = 18,
                facetScores = mapOf(
                    BigFiveDomain.OPENNESS to listOf(86, 88, 84, 96, 88, 96),
                    BigFiveDomain.CONSCIENTIOUSNESS to listOf(64, 52, 56, 62, 56, 58),
                    BigFiveDomain.EXTRAVERSION to listOf(88, 90, 72, 88, 92, 88),
                    BigFiveDomain.AGREEABLENESS to listOf(84, 72, 86, 78, 80, 90),
                    BigFiveDomain.NEUROTICISM to listOf(16, 12, 14, 20, 28, 18)
                )
            )
        )
    )

    /**
     * Built-in sponsorship ad creatives supporting free AI Tutor usage.
     * Swap this source with an AdMob/ad-network wrapper once live Ad Unit IDs are configured.
     */
    val sponsorAds: List<TutorSponsorAd> = listOf(
        TutorSponsorAd(
            id = "sponsor_human_mentors",
            sponsorName = "Bhasha Live Mentors",
            badge = "SPONSORED · Keeps AI Tutor Free",
            headline = "Want live speaking feedback from a human tutor?",
            body = "Practice free with AI Tutor every day, or book a verified 1:1 mentor in Human Coach for real accountability.",
            ctaLabel = "Explore Human Coach",
            actionTarget = SponsorActionTarget.HUMAN_COACH
        ),
        TutorSponsorAd(
            id = "sponsor_study_abroad",
            sponsorName = "Global Pathways Hub",
            badge = "SPONSORED · Partner Slot",
            headline = "Preparing for Japan, Germany, or IELTS?",
            body = "This sponsor slot helps keep unlimited AI practice free across all 7 languages. Connect your live ad unit IDs before launch.",
            ctaLabel = "View Coaching Plans",
            actionTarget = SponsorActionTarget.PLANS
        ),
        TutorSponsorAd(
            id = "sponsor_offline_packs",
            sponsorName = "Bhasha Learning Labs",
            badge = "SPONSORED · Free Forever",
            headline = "Zero paywall on AI coaching — supported by sponsors",
            body = "Keep practicing Japanese, Chinese, German, French, Spanish, Portuguese, and English with zero subscription needed.",
            ctaLabel = "Continue Practicing",
            actionTarget = SponsorActionTarget.DISMISS_ONLY
        )
    )

    fun starterPrompts(language: CoachLanguage, skill: CoachSkill): List<String> = when (skill) {
        CoachSkill.SPEAKING -> listOf(
            "Roleplay ordering coffee in ${language.label} with me.",
            "Ask me 3 beginner questions in ${language.label} and correct my replies.",
            "How do I introduce myself politely in ${language.label} for a job interview?"
        )
        CoachSkill.LISTENING -> listOf(
            "Give me a short ${language.label} dialogue and ask 2 comprehension questions.",
            "What fast-speech contractions should I listen for in ${language.label}?"
        )
        CoachSkill.READING -> listOf(
            "Write a short 4-sentence ${language.label} story and explain tricky words in Bangla.",
            "Quiz me on reading a cafe menu or street sign in ${language.label}."
        )
        CoachSkill.WRITING -> listOf(
            "Review my short ${language.label} email introducing myself to a professor.",
            "Give me a 2-sentence writing prompt in ${language.label} with feedback."
        )
        CoachSkill.GRAMMAR -> listOf(
            "Explain the #1 grammar mistake Bangla speakers make in ${language.label}.",
            "Give me 3 quick fill-in-the-blank ${language.label} grammar checks."
        )
        CoachSkill.VOCABULARY -> listOf(
            "Teach me 5 high-frequency ${language.label} travel phrases with pronunciation.",
            "Compare polite vs casual everyday ${language.label} greetings."
        )
        CoachSkill.PRONUNCIATION -> listOf(
            "Coach me on the hardest ${language.label} sounds for a Bangla speaker.",
            "Give me 3 tongue-twisters or tone drills in ${language.label}."
        )
    }

    fun loadMessages(): List<TutorMessage> {
        val raw = prefs?.getString(KEY_MESSAGES, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val sitObj = obj.optJSONObject("situation")
                    add(
                        TutorMessage(
                            role = enumByNameOrDefault(obj.optString("role"), TutorMessageRole.ASSISTANT),
                            text = obj.optString("text"),
                            timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                            personaId = obj.optString("personaId", "conversation"),
                            language = enumByNameOrDefault(obj.optString("language"), CoachLanguage.ENGLISH),
                            skill = enumByNameOrDefault(obj.optString("skill"), CoachSkill.SPEAKING),
                            situation = parseSituation(sitObj)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveMessages(messages: List<TutorMessage>) {
        val trimmed = messages.takeLast(MAX_STORED_MESSAGES)
        val arr = JSONArray()
        trimmed.forEach { msg ->
            arr.put(JSONObject().apply {
                put("role", msg.role.name)
                put("text", msg.text)
                put("timestamp", msg.timestamp)
                put("personaId", msg.personaId)
                put("language", msg.language.name)
                put("skill", msg.skill.name)
                put("situation", encodeSituation(msg.situation))
            })
        }
        prefs?.edit()?.putString(KEY_MESSAGES, arr.toString())?.apply()
    }

    fun loadCorrectionsMap(): Map<Long, List<TutorCorrection>> {
        val raw = prefs?.getString(KEY_CORRECTIONS, null) ?: return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            val result = mutableMapOf<Long, List<TutorCorrection>>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val ts = k.toLongOrNull() ?: continue
                val arr = root.optJSONArray(k) ?: continue
                val list = buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        add(
                            TutorCorrection(
                                pattern = obj.optString("pattern"),
                                learnerExample = obj.optString("learnerExample"),
                                explanation = obj.optString("explanation")
                            )
                        )
                    }
                }
                if (list.isNotEmpty()) result[ts] = list
            }
            result
        }.getOrDefault(emptyMap())
    }

    fun saveCorrectionsMap(map: Map<Long, List<TutorCorrection>>) {
        val root = JSONObject()
        map.entries.sortedByDescending { it.key }.take(MAX_STORED_MESSAGES).forEach { (ts, items) ->
            val arr = JSONArray()
            items.forEach { c ->
                arr.put(JSONObject().apply {
                    put("pattern", c.pattern)
                    put("learnerExample", c.learnerExample)
                    put("explanation", c.explanation)
                })
            }
            root.put(ts.toString(), arr)
        }
        prefs?.edit()?.putString(KEY_CORRECTIONS, root.toString())?.apply()
    }

    fun loadBlocksMap(): Map<Long, List<TutorResponseBlock>> {
        val raw = prefs?.getString(KEY_BLOCKS, null) ?: return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            val result = mutableMapOf<Long, List<TutorResponseBlock>>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val ts = k.toLongOrNull() ?: continue
                val arr = root.optJSONArray(k) ?: continue
                val list = buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val type = enumByNameOrDefault(obj.optString("type"), TutorBlockType.EXPLANATION)
                        val body = obj.optString("body").trim()
                        if (body.isNotEmpty()) {
                            add(
                                TutorResponseBlock(
                                    type = type,
                                    title = obj.optString("title").trim().ifBlank { type.label },
                                    body = body
                                )
                            )
                        }
                    }
                }
                if (list.isNotEmpty()) result[ts] = list
            }
            result
        }.getOrDefault(emptyMap())
    }

    fun saveBlocksMap(map: Map<Long, List<TutorResponseBlock>>) {
        val root = JSONObject()
        map.entries.sortedByDescending { it.key }.take(MAX_STORED_MESSAGES).forEach { (ts, items) ->
            val arr = JSONArray()
            items.forEach { block ->
                arr.put(JSONObject().apply {
                    put("type", block.type.name)
                    put("title", block.title)
                    put("body", block.body)
                })
            }
            root.put(ts.toString(), arr)
        }
        prefs?.edit()?.putString(KEY_BLOCKS, root.toString())?.apply()
    }

    fun loadCustomPersonas(): List<TutorPersona> {
        val raw = prefs?.getString(KEY_CUSTOM_PERSONAS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val bfObj = obj.optJSONObject("bigFive")
                    val facetList = mutableListOf<Int>()
                    val fArr = bfObj?.optJSONArray("facetValues")
                    if (fArr != null) {
                        for (j in 0 until fArr.length()) {
                            facetList.add(fArr.optInt(j, 50).coerceIn(0, 100))
                        }
                    }
                    add(
                        TutorPersona(
                            id = obj.optString("id"),
                            name = obj.optString("name"),
                            roleDescription = obj.optString("roleDescription"),
                            teachingStyle = obj.optString("teachingStyle"),
                            isCustom = true,
                            bigFive = BigFiveProfile(
                                openness = bfObj?.optInt("openness", 70)?.coerceIn(0, 100) ?: 70,
                                conscientiousness = bfObj?.optInt("conscientiousness", 70)?.coerceIn(0, 100) ?: 70,
                                extraversion = bfObj?.optInt("extraversion", 50)?.coerceIn(0, 100) ?: 50,
                                agreeableness = bfObj?.optInt("agreeableness", 70)?.coerceIn(0, 100) ?: 70,
                                neuroticism = bfObj?.optInt("neuroticism", 20)?.coerceIn(0, 100) ?: 20,
                                facetScores = BigFiveProfile.fromFlatFacetList(facetList)
                            ),
                            behavioralSpecification = obj.optString("behavioralSpecification", "")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveCustomPersonas(personas: List<TutorPersona>) {
        val arr = JSONArray()
        personas.filter { it.isCustom }.forEach { persona ->
            arr.put(JSONObject().apply {
                put("id", persona.id)
                put("name", persona.name)
                put("roleDescription", persona.roleDescription)
                put("teachingStyle", persona.teachingStyle)
                put("behavioralSpecification", persona.behavioralSpecification)
                put("bigFive", JSONObject().apply {
                    put("openness", persona.bigFive.openness)
                    put("conscientiousness", persona.bigFive.conscientiousness)
                    put("extraversion", persona.bigFive.extraversion)
                    put("agreeableness", persona.bigFive.agreeableness)
                    put("neuroticism", persona.bigFive.neuroticism)
                    val flat = persona.bigFive.toFlatFacetList()
                    if (flat.size == 30) {
                        val fArr = JSONArray()
                        flat.forEach { fArr.put(it) }
                        put("facetValues", fArr)
                    }
                })
            })
        }
        prefs?.edit()?.putString(KEY_CUSTOM_PERSONAS, arr.toString())?.apply()
    }

    fun loadLearnerProfile(): LearnerProfile {
        val raw = prefs?.getString(KEY_LEARNER_PROFILE, null) ?: return LearnerProfile()
        return runCatching {
            val obj = JSONObject(raw)
            LearnerProfile(
                goal = obj.optString("goal", ""),
                currentLevel = obj.optString("currentLevel", ""),
                learningPreferences = obj.optString("learningPreferences", ""),
                avoid = obj.optString("avoid", ""),
                supportLanguage = obj.optString("supportLanguage", "Bangla").ifBlank { "Bangla" },
                individualExperience = obj.optString("individualExperience", ""),
                selfBelief = obj.optString("selfBelief", ""),
                speakingBehavior = obj.optString("speakingBehavior", ""),
                motivation = obj.optString("motivation", "")
            )
        }.getOrDefault(LearnerProfile())
    }

    fun saveLearnerProfile(profile: LearnerProfile) {
        val obj = JSONObject().apply {
            put("goal", profile.goal)
            put("currentLevel", profile.currentLevel)
            put("learningPreferences", profile.learningPreferences)
            put("avoid", profile.avoid)
            put("supportLanguage", profile.supportLanguage.ifBlank { "Bangla" })
            put("individualExperience", profile.individualExperience)
            put("selfBelief", profile.selfBelief)
            put("speakingBehavior", profile.speakingBehavior)
            put("motivation", profile.motivation)
        }
        prefs?.edit()?.putString(KEY_LEARNER_PROFILE, obj.toString())?.apply()
    }

    fun loadMessageFeedback(): Map<Long, ReplyFeedback> {
        val raw = prefs?.getString(KEY_MESSAGE_FEEDBACK, null) ?: return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            val result = mutableMapOf<Long, ReplyFeedback>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val ts = k.toLongOrNull() ?: continue
                val value = root.optString(k)
                val parsed = ReplyFeedback.entries.firstOrNull { it.name == value } ?: continue
                result[ts] = parsed
            }
            result
        }.getOrDefault(emptyMap())
    }

    fun saveMessageFeedback(map: Map<Long, ReplyFeedback>) {
        val root = JSONObject()
        map.entries.sortedByDescending { it.key }.take(MAX_STORED_MESSAGES).forEach { (ts, fb) ->
            root.put(ts.toString(), fb.name)
        }
        prefs?.edit()?.putString(KEY_MESSAGE_FEEDBACK, root.toString())?.apply()
    }

    fun loadTeachingExperience(): Map<String, AgentTeachingExperience> {
        val raw = prefs?.getString(KEY_TEACHING_EXPERIENCE, null) ?: return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            val result = mutableMapOf<String, AgentTeachingExperience>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val personaId = keys.next()
                val obj = root.optJSONObject(personaId) ?: continue
                result[personaId] = AgentTeachingExperience(
                    personaId = personaId,
                    sessions = obj.optInt("sessions", 0).coerceAtLeast(0),
                    usefulFeedback = obj.optInt("usefulFeedback", 0).coerceAtLeast(0),
                    lessUsefulFeedback = obj.optInt("lessUsefulFeedback", 0).coerceAtLeast(0),
                    recentLanguage = obj.optString("recentLanguage", ""),
                    recentSkill = obj.optString("recentSkill", ""),
                    lastUpdated = obj.optLong("lastUpdated", 0L).coerceAtLeast(0L)
                )
            }
            result
        }.getOrDefault(emptyMap())
    }

    fun saveTeachingExperience(map: Map<String, AgentTeachingExperience>) {
        val root = JSONObject()
        map.forEach { (personaId, exp) ->
            root.put(personaId, JSONObject().apply {
                put("sessions", exp.sessions.coerceAtLeast(0))
                put("usefulFeedback", exp.usefulFeedback.coerceAtLeast(0))
                put("lessUsefulFeedback", exp.lessUsefulFeedback.coerceAtLeast(0))
                put("recentLanguage", exp.recentLanguage)
                put("recentSkill", exp.recentSkill)
                put("lastUpdated", exp.lastUpdated.coerceAtLeast(0L))
            })
        }
        prefs?.edit()?.putString(KEY_TEACHING_EXPERIENCE, root.toString())?.apply()
    }

    fun loadRecurringErrors(): List<RecurringError> {
        val raw = prefs?.getString(KEY_RECURRING_ERRORS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        RecurringError(
                            pattern = obj.optString("pattern"),
                            occurrences = obj.optInt("occurrences", 1).coerceAtLeast(1),
                            latestExample = obj.optString("latestExample"),
                            explanation = obj.optString("explanation"),
                            language = enumByNameOrDefault(obj.optString("language"), CoachLanguage.ENGLISH),
                            skill = enumByNameOrDefault(obj.optString("skill"), CoachSkill.GRAMMAR),
                            situation = parseSituation(obj.optJSONObject("situation"))
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveRecurringErrors(errors: List<RecurringError>) {
        val arr = JSONArray()
        errors.forEach { err ->
            arr.put(JSONObject().apply {
                put("pattern", err.pattern)
                put("occurrences", err.occurrences)
                put("latestExample", err.latestExample)
                put("explanation", err.explanation)
                put("language", err.language.name)
                put("skill", err.skill.name)
                put("situation", encodeSituation(err.situation))
            })
        }
        prefs?.edit()?.putString(KEY_RECURRING_ERRORS, arr.toString())?.apply()
    }

    fun loadActivePersonaId(): String = prefs?.getString(KEY_ACTIVE_PERSONA, "conversation") ?: "conversation"
    fun saveActivePersonaId(id: String) { prefs?.edit()?.putString(KEY_ACTIVE_PERSONA, id)?.apply() }

    fun loadActiveLanguage(): CoachLanguage =
        enumByNameOrDefault(prefs?.getString(KEY_ACTIVE_LANGUAGE, null), CoachLanguage.ENGLISH)

    fun saveActiveLanguage(language: CoachLanguage) {
        prefs?.edit()?.putString(KEY_ACTIVE_LANGUAGE, language.name)?.apply()
    }

    fun loadActiveSkill(): CoachSkill =
        enumByNameOrDefault(prefs?.getString(KEY_ACTIVE_SKILL, null), CoachSkill.SPEAKING)

    fun saveActiveSkill(skill: CoachSkill) {
        prefs?.edit()?.putString(KEY_ACTIVE_SKILL, skill.name)?.apply()
    }

    fun loadSituation(): CoachingSituation {
        val raw = prefs?.getString(KEY_ACTIVE_SITUATION, null) ?: return CoachingSituation()
        return runCatching {
            parseSituation(JSONObject(raw))
        }.getOrDefault(CoachingSituation())
    }

    fun saveSituation(situation: CoachingSituation) {
        prefs?.edit()?.putString(KEY_ACTIVE_SITUATION, encodeSituation(situation).toString())?.apply()
    }

    fun loadRepliesSinceAd(): Int = prefs?.getInt(KEY_REPLIES_SINCE_AD, 0) ?: 0
    fun saveRepliesSinceAd(count: Int) { prefs?.edit()?.putInt(KEY_REPLIES_SINCE_AD, count)?.apply() }

    private fun parseSituation(obj: JSONObject?): CoachingSituation = CoachingSituation(
        context = enumByNameOrDefault(obj?.optString("context"), SessionContext.CASUAL),
        topicFamiliarity = enumByNameOrDefault(obj?.optString("topicFamiliarity"), TopicFamiliarity.UNSPECIFIED),
        timePressure = enumByNameOrDefault(obj?.optString("timePressure"), TimePressure.UNSPECIFIED),
        instructionDetail = enumByNameOrDefault(obj?.optString("instructionDetail"), InstructionDetail.UNSPECIFIED),
        learnerChoice = enumByNameOrDefault(obj?.optString("learnerChoice"), LearnerChoice.UNSPECIFIED),
        responseFormat = enumByNameOrDefault(obj?.optString("responseFormat"), ResponseFormat.UNSPECIFIED),
        sessionDuration = enumByNameOrDefault(obj?.optString("sessionDuration"), SessionDuration.UNSPECIFIED),
        learnerMomentState = enumByNameOrDefault(obj?.optString("learnerMomentState"), LearnerMomentState.UNSPECIFIED),
        stressPreference = enumByNameOrDefault(obj?.optString("stressPreference"), LearnerStressPreference.UNSPECIFIED),
        copingStrategy = enumByNameOrDefault(obj?.optString("copingStrategy"), CopingStrategy.UNSPECIFIED),
        observableAvoidance = enumByNameOrDefault(obj?.optString("observableAvoidance"), ObservableAvoidance.UNSPECIFIED)
    )

    private fun encodeSituation(situation: CoachingSituation): JSONObject = JSONObject().apply {
        put("context", situation.context.name)
        put("topicFamiliarity", situation.topicFamiliarity.name)
        put("timePressure", situation.timePressure.name)
        put("instructionDetail", situation.instructionDetail.name)
        put("learnerChoice", situation.learnerChoice.name)
        put("responseFormat", situation.responseFormat.name)
        put("sessionDuration", situation.sessionDuration.name)
        put("learnerMomentState", situation.learnerMomentState.name)
        put("stressPreference", situation.stressPreference.name)
        put("copingStrategy", situation.copingStrategy.name)
        put("observableAvoidance", situation.observableAvoidance.name)
    }

    private inline fun <reified T : Enum<T>> enumByNameOrDefault(raw: String?, default: T): T =
        enumValues<T>().firstOrNull { it.name == raw } ?: default
}
