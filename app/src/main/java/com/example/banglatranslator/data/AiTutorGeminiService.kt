package com.example.banglatranslator.data

import android.util.Log
import com.example.banglatranslator.BuildConfig
import com.example.banglatranslator.data.ai.AiFallbackReason
import com.example.banglatranslator.data.ai.AiOrchestrator
import com.example.banglatranslator.data.ai.AiProviderKind
import com.example.banglatranslator.data.ai.AiTelemetryEvent
import com.example.banglatranslator.data.ai.ContextRetrievalRequest
import com.example.banglatranslator.data.ai.LearnerContextRetriever
import com.example.banglatranslator.model.AgentTeachingExperience
import com.example.banglatranslator.model.CoachLanguage
import com.example.banglatranslator.model.CoachOperatingState
import com.example.banglatranslator.model.CoachSkill
import com.example.banglatranslator.model.CoachingSituation
import com.example.banglatranslator.model.CopingStrategy
import com.example.banglatranslator.model.EvidenceSource
import com.example.banglatranslator.model.InstructionDetail
import com.example.banglatranslator.model.LearnerChoice
import com.example.banglatranslator.model.LearnerKnowledgeProfile
import com.example.banglatranslator.model.LearnerMomentState
import com.example.banglatranslator.model.LearnerProfile
import com.example.banglatranslator.model.LearnerStressPreference
import com.example.banglatranslator.model.LearnerUnderstanding
import com.example.banglatranslator.model.ObservableAvoidance
import com.example.banglatranslator.model.RecurringError
import com.example.banglatranslator.model.ResponseFormat
import com.example.banglatranslator.model.SessionContext
import com.example.banglatranslator.model.SessionDuration
import com.example.banglatranslator.model.TimePressure
import com.example.banglatranslator.model.TopicFamiliarity
import com.example.banglatranslator.model.TutorBlockType
import com.example.banglatranslator.model.TutorCorrection
import com.example.banglatranslator.model.TutorMessage
import com.example.banglatranslator.model.TutorPersona
import com.example.banglatranslator.model.TutorProgressSnapshot
import com.example.banglatranslator.model.TutorReply
import com.example.banglatranslator.model.TutorResponseBlock
import com.google.android.gms.tasks.Tasks
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class TutorGenerationOutcome(
    val reply: TutorReply,
    val isGeminiPowered: Boolean,
    val notice: String? = null
)

/**
 * Keyless conversational AI Tutor client.
 * Routes live requests strictly to `TUTOR_CHAT_ENDPOINT_URL` (server holds Gemini secrets)
 * and falls back deterministically to a persona + recurring-error-aware local coaching reply.
 */
object AiTutorGeminiService {

    private const val TAG = "AiTutorGeminiService"
    private val defaultClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    internal var endpointUrlOverride: (() -> String)? = null
    internal var httpClientOverride: OkHttpClient? = null
    internal var authTokenOverride: (() -> String?)? = null

    private fun getChatEndpointUrl(): String {
        val raw = endpointUrlOverride?.invoke() ?: try {
            BuildConfig.TUTOR_CHAT_ENDPOINT_URL
        } catch (_: Throwable) {
            ""
        }
        return AiOrchestrator.normalizeEndpointUrl(raw)
    }

    fun isEndpointConfigured(): Boolean =
        AiOrchestrator.validateHttpsEndpoint(getChatEndpointUrl()) == null

    private fun fetchOptionalIdToken(): String? {
        authTokenOverride?.let { return it()?.takeIf { tok -> tok.isNotBlank() } }
        return runCatching {
            val user = Firebase.auth.currentUser ?: return null
            Tasks.await(user.getIdToken(false), 5, TimeUnit.SECONDS)?.token
        }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    suspend fun generateReply(
        userMessage: String,
        history: List<TutorMessage>,
        persona: TutorPersona,
        language: CoachLanguage,
        skill: CoachSkill,
        situation: CoachingSituation,
        profile: LearnerProfile,
        progress: TutorProgressSnapshot,
        recurringErrors: List<RecurringError>,
        teachingExperience: AgentTeachingExperience? = null
    ): TutorGenerationOutcome = withContext(Dispatchers.IO) {
        val startMs = System.currentTimeMillis()
        val chatEndpoint = getChatEndpointUrl()
        val endpointIssue = AiOrchestrator.validateHttpsEndpoint(chatEndpoint)
        if (endpointIssue != null) {
            AiOrchestrator.recordTelemetry(
                AiTelemetryEvent(
                    feature = "tutor_chat",
                    provider = AiProviderKind.LOCAL_FALLBACK,
                    fallbackReason = endpointIssue,
                    httpStatus = null,
                    latencyMs = System.currentTimeMillis() - startMs
                )
            )
            return@withContext TutorGenerationOutcome(
                reply = buildOfflineReply(userMessage, history, persona, language, skill, situation, profile, progress, recurringErrors),
                isGeminiPowered = false,
                notice = AiOrchestrator.buildTutorFallbackNotice(endpointIssue)
            )
        }

        val retrieved = LearnerContextRetriever.retrieve(
            ContextRetrievalRequest(
                language = language,
                skill = skill,
                situation = situation,
                profile = profile,
                history = history,
                recurringErrors = recurringErrors
            )
        )
        val systemInstruction = buildSystemPrompt(
            persona, language, skill, situation, retrieved.sanitizedProfile, progress, retrieved.relevantErrors, teachingExperience
        )
        val contents = buildNormalizedContents(retrieved.filteredHistory, userMessage)
        val temperature = personaTemperature(persona)
        val proxyPayload = JSONObject().apply {
            put("systemInstruction", systemInstruction)
            put("contents", contents)
            put("temperature", temperature)
            put("language", language.code)
            put("skill", skill.name)
            put("personaId", persona.id)
            put("supportLanguage", profile.supportLanguage.ifBlank { "Bangla" })
        }
        val proxyResult = callChatProxy(chatEndpoint, proxyPayload)
        if (proxyResult.reply != null) {
            AiOrchestrator.recordTelemetry(
                AiTelemetryEvent(
                    feature = "tutor_chat",
                    provider = AiProviderKind.SERVER_PROXY,
                    fallbackReason = null,
                    httpStatus = proxyResult.httpStatus,
                    latencyMs = System.currentTimeMillis() - startMs
                )
            )
            return@withContext TutorGenerationOutcome(
                reply = proxyResult.reply,
                isGeminiPowered = true
            )
        }
        val fallbackReason = proxyResult.fallbackReason ?: AiFallbackReason.SERVICE_UNAVAILABLE
        AiOrchestrator.recordTelemetry(
            AiTelemetryEvent(
                feature = "tutor_chat",
                provider = AiProviderKind.LOCAL_FALLBACK,
                fallbackReason = fallbackReason,
                httpStatus = proxyResult.httpStatus,
                latencyMs = System.currentTimeMillis() - startMs
            )
        )
        TutorGenerationOutcome(
            reply = buildOfflineReply(userMessage, history, persona, language, skill, situation, profile, progress, recurringErrors),
            isGeminiPowered = false,
            notice = AiOrchestrator.buildTutorFallbackNotice(fallbackReason)
        )
    }

    private data class ProxyCallResult(
        val reply: TutorReply? = null,
        val fallbackReason: AiFallbackReason? = null,
        val httpStatus: Int? = null
    )

    private fun callChatProxy(endpointUrl: String, payload: JSONObject): ProxyCallResult {
        val client = httpClientOverride ?: defaultClient
        return try {
            val reqBuilder = Request.Builder()
                .url(endpointUrl)
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .header("Content-Type", "application/json")
            fetchOptionalIdToken()?.let { token ->
                reqBuilder.header("Authorization", "Bearer $token")
            }
            client.newCall(reqBuilder.build()).execute().use { response ->
                val body = response.body?.string()
                if (!response.isSuccessful || body.isNullOrBlank()) {
                    Log.w(TAG, "Tutor chat proxy HTTP ${response.code}")
                    return ProxyCallResult(
                        fallbackReason = AiOrchestrator.fallbackReasonForHttpStatus(response.code),
                        httpStatus = response.code
                    )
                }
                val parsed = parseStructuredTutorJson(body)
                if (parsed != null) {
                    ProxyCallResult(reply = parsed, httpStatus = response.code)
                } else {
                    ProxyCallResult(
                        fallbackReason = AiFallbackReason.INVALID_RESPONSE,
                        httpStatus = response.code
                    )
                }
            }
        } catch (_: Exception) {
            Log.w(TAG, "Tutor chat proxy unreachable")
            ProxyCallResult(fallbackReason = AiFallbackReason.NETWORK_OR_TIMEOUT)
        }
    }

    internal fun buildNormalizedContents(
        history: List<TutorMessage>,
        userMessage: String
    ): JSONArray {
        val merged = mutableListOf<Pair<String, String>>()
        for (msg in history.takeLast(12)) {
            val text = msg.text.trim()
            if (text.isEmpty()) continue
            val role = msg.role.apiRole
            if (merged.isEmpty() && role != "user") {
                // Gemini generateContent requires the first turn in contents to have role "user".
                continue
            }
            if (merged.isNotEmpty() && merged.last().first == role) {
                val prev = merged.removeAt(merged.lastIndex)
                merged.add(role to "${prev.second}\n\n$text")
            } else {
                merged.add(role to text)
            }
        }

        val currentText = userMessage.trim()
        if (currentText.isNotEmpty()) {
            if (merged.isNotEmpty() && merged.last().first == "user") {
                val prev = merged.removeAt(merged.lastIndex)
                if (prev.second == currentText) {
                    merged.add(prev)
                } else {
                    merged.add("user" to "${prev.second}\n\n$currentText")
                }
            } else {
                merged.add("user" to currentText)
            }
        }

        return JSONArray().apply {
            merged.forEach { (role, text) ->
                put(JSONObject().apply {
                    put("role", role)
                    put("parts", JSONArray().put(JSONObject().put("text", text)))
                })
            }
        }
    }

    private fun personaTemperature(persona: TutorPersona): Double {
        val opennessBoost = (persona.bigFive.openness - 50) / 250.0
        return (0.55 + opennessBoost).coerceIn(0.3, 0.85)
    }

    private fun buildSystemPrompt(
        persona: TutorPersona,
        language: CoachLanguage,
        skill: CoachSkill,
        situation: CoachingSituation,
        profile: LearnerProfile,
        progress: TutorProgressSnapshot,
        recurringErrors: List<RecurringError>,
        teachingExperience: AgentTeachingExperience?
    ): String {
        val operatingState = CoachOperatingState.derive(
            personaId = persona.id,
            skill = skill,
            situation = situation,
            recurringErrors = recurringErrors
        )
        val understanding = LearnerUnderstanding(
            selfReportedProfile = profile,
            learnerSharedExperience = profile.individualExperience,
            observedPerformance = progress,
            observedRecurringErrors = recurringErrors
        )
        val topLanguageErrors = understanding.observedRecurringErrors
            .filter { it.language == language }
            .sortedByDescending { it.occurrences }
        val errorSummary = topLanguageErrors
            .take(3)
            .joinToString("; ") { "${it.pattern} (${it.occurrences}x)" }
            .ifBlank { "None logged yet" }

        val knowledgeProfile = LearnerKnowledgeProfile(
            selfBelief = profile.selfBelief.ifBlank { "Not shared" },
            learningPreference = profile.learningPreferences.ifBlank { "Clear, encouraging examples" },
            observedPattern = topLanguageErrors.firstOrNull()?.let { "${it.pattern} (${it.occurrences}x)" }
                ?: "No repeated slip observed yet",
            speakingBehavior = profile.speakingBehavior.ifBlank { "Not shared" },
            motivation = profile.motivation.ifBlank { profile.goal.ifBlank { "Not shared" } },
            evidenceSource = EvidenceSource.SELF_REPORTED
        )

        val effectivenessLine = if (teachingExperience != null &&
            (teachingExperience.usefulFeedback + teachingExperience.lessUsefulFeedback > 0 || teachingExperience.sessions > 0)
        ) {
            val totalRatings = teachingExperience.usefulFeedback + teachingExperience.lessUsefulFeedback
            val ratePct = if (totalRatings > 0) "${(teachingExperience.usefulnessRate * 100).toInt()}% useful ($totalRatings ratings)" else "No ratings yet"
            "Sessions: ${teachingExperience.sessions}, $ratePct, recent focus: ${teachingExperience.recentLanguage} ${teachingExperience.recentSkill}".trim()
        } else {
            "First session with this persona"
        }

        return """
            Layer 1 — Stable Coach Behavior (consistent across sessions):
            You are "${persona.name}" — ${persona.roleDescription}.
            Teaching style: ${persona.teachingStyle}
            Explicit behavioral rules: ${persona.behavioralSpecification.ifBlank { "Adapt constructively to learner goals, pacing, and evidence without rigid trait labels." }}
            Optional Big Five calibration (internal style cue only — never used to label learners): ${persona.bigFive.summary(includeFacets = true)}

            Session Parameters:
            Target language: ${language.label} (${language.code})
            Target skill: ${skill.label}
            Situation context: ${situation.context.label} — ${situation.context.guidance}
            Topic familiarity: ${situation.topicFamiliarity.label}
            Time pressure: ${situation.timePressure.label}
            Instruction detail: ${situation.instructionDetail.label}
            Learner choice: ${situation.learnerChoice.label}
            Response format: ${situation.responseFormat.label}
            Session duration: ${situation.sessionDuration.label}
            Current moment state: ${situation.learnerMomentState.label}
            Task pressure preference: ${situation.stressPreference.label}
            Coping strategy preference: ${situation.copingStrategy.label}
            Observable task pattern: ${situation.observableAvoidance.label} (teaching signal only — not a clinical diagnosis)

            Layer 2 — Situational Adaptation / Derived Coach Operating State (separate from coach personality; follow strictly for this turn):
            - Mode: ${operatingState.mode.label}
            - Pacing: ${operatingState.pacing}
            - Challenge: ${operatingState.challenge}
            - Correction timing: ${operatingState.correctionTiming}
            - Rationale: ${operatingState.rationale}

            Non-diagnostic & outcome-based assessment boundaries (mandatory):
            - Treat task-pressure, coping-strategy, moment-state, and repeated-avoidance settings strictly as learner-controlled language coaching preferences and observed task patterns.
            - Never diagnose, label, speculate about, or offer clinical advice for stress disorders, health conditions, anxiety disorders, or personality disorders.
            - Measure and give feedback strictly on demonstrated language outcomes (clarity, accuracy, register, and task completion)—never on personality labels or assumed fixed traits.
            - If the learner requests lower pressure, practical planning, or to pause/change difficult practice, honor that immediately.

            Structured Learner Knowledge (keep evidence sources distinct — never treat self-report or task slips as fixed ability):
            - [${EvidenceSource.SELF_REPORTED.label}] Goal: ${understanding.selfReportedProfile.goal.ifBlank { "Build practical fluency" }}
            - [${EvidenceSource.SELF_REPORTED.label}] Current level: ${understanding.selfReportedProfile.currentLevel.ifBlank { "Not specified" }}
            - [${EvidenceSource.SELF_REPORTED.label}] Self-belief: ${knowledgeProfile.selfBelief}
            - [${EvidenceSource.SELF_REPORTED.label}] Speaking behavior: ${knowledgeProfile.speakingBehavior}
            - [${EvidenceSource.SELF_REPORTED.label}] Motivation: ${knowledgeProfile.motivation}
            - [${EvidenceSource.SELF_REPORTED.label}] Preferences: ${knowledgeProfile.learningPreference}
            - [${EvidenceSource.SELF_REPORTED.label}] Avoid: ${understanding.selfReportedProfile.avoid.ifBlank { "None specified" }}
            - [${EvidenceSource.SELF_REPORTED.label}] Support language: ${understanding.selfReportedProfile.supportLanguage.ifBlank { "Bangla" }}
            - [${EvidenceSource.SHARED_EXPERIENCE.label}] Personal experience: ${understanding.learnerSharedExperience.ifBlank { "Not shared" }}
            - [${EvidenceSource.OBSERVED_BEHAVIOR.label}] Top pattern: ${knowledgeProfile.observedPattern}
            - [${EvidenceSource.TEACHING_EFFECTIVENESS.label}] This coach's history: $effectivenessLine

            Observed task evidence (treat strictly as evidence, never as fixed traits):
            - Practice actions: ${understanding.observedPerformance.practiceActions}
            - Flashcard reviews: ${understanding.observedPerformance.flashcardReviews}
            - Mastered words: ${understanding.observedPerformance.masteredWords}
            - Goal matches: ${understanding.observedPerformance.goalMatches}
            - Streak days: ${understanding.observedPerformance.streakDays}
            - Recurring ${language.label} errors: $errorSummary

            Output strictly valid JSON matching this schema:
            {
              "text": "Natural, in-character coaching response (1-2 concise paragraphs).",
              "corrections": [
                {
                  "pattern": "Short reusable error pattern name (e.g., Article omission, Polite register, Particle wa vs ga)",
                  "learnerExample": "Short snippet from the learner's message",
                  "explanation": "Brief, kind explanation in ${profile.supportLanguage.ifBlank { "Bangla" }} + English"
                }
              ],
              "blocks": [
                {
                  "type": "CORRECTION | EXPLANATION | EXAMPLE | PRACTICE",
                  "title": "Short scannable title (2-5 words)",
                  "body": "Concise, actionable content for this block."
                }
              ]
            }
            Include at most 4 concise typed blocks when helpful (e.g., EXPLANATION, EXAMPLE, PRACTICE, and CORRECTION when fixing a slip).
            If the message has no mistakes (e.g. a general question), return an empty "corrections" array.
        """.trimIndent()
    }

    internal fun parseStructuredTutorJson(rawJson: String): TutorReply? {
        return runCatching {
            val cleanJson = rawJson
                .trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            val parsedObj = JSONObject(cleanJson)
            val replyText = parsedObj.optString("text").trim()
            if (replyText.isBlank()) return null

            val corrections = parseCorrections(parsedObj.optJSONArray("corrections"))
            val parsedBlocks = parseBlocks(parsedObj.optJSONArray("blocks"))
            val finalBlocks = if (parsedBlocks.isNotEmpty()) {
                parsedBlocks
            } else {
                synthesizeBlocksFromCorrections(corrections)
            }
            TutorReply(
                text = replyText.take(3900),
                corrections = corrections,
                blocks = finalBlocks
            )
        }.getOrNull()
    }

    private fun parseCorrections(cArr: JSONArray?): List<TutorCorrection> {
        if (cArr == null) return emptyList()
        val list = mutableListOf<TutorCorrection>()
        for (i in 0 until cArr.length()) {
            val c = cArr.optJSONObject(i) ?: continue
            val pattern = c.optString("pattern").trim()
            if (pattern.isNotBlank()) {
                list.add(
                    TutorCorrection(
                        pattern = pattern.take(160),
                        learnerExample = c.optString("learnerExample").trim().take(500),
                        explanation = c.optString("explanation").trim().take(800)
                    )
                )
            }
        }
        return list
    }

    private fun parseBlocks(bArr: JSONArray?): List<TutorResponseBlock> {
        if (bArr == null) return emptyList()
        val list = mutableListOf<TutorResponseBlock>()
        for (i in 0 until bArr.length()) {
            if (list.size >= 4) break
            val b = bArr.optJSONObject(i) ?: continue
            val rawType = b.optString("type").trim().uppercase()
            val type = TutorBlockType.entries.firstOrNull { it.name == rawType } ?: continue
            val body = b.optString("body").trim()
            if (body.isBlank()) continue
            val title = b.optString("title").trim().ifBlank { type.label }
            list.add(
                TutorResponseBlock(
                    type = type,
                    title = title.take(80),
                    body = body.take(900)
                )
            )
        }
        return list
    }

    private fun synthesizeBlocksFromCorrections(corrections: List<TutorCorrection>): List<TutorResponseBlock> {
        return corrections.take(2).map { corr ->
            TutorResponseBlock(
                type = TutorBlockType.CORRECTION,
                title = corr.pattern.ifBlank { "Correction" }.take(80),
                body = buildString {
                    if (corr.learnerExample.isNotBlank()) {
                        appendLine("You wrote: \"${corr.learnerExample}\"")
                    }
                    append(corr.explanation)
                }.trim()
            )
        }
    }

    internal fun parseTutorResponse(rawBody: String): TutorReply? {
        return runCatching {
            val root = JSONObject(rawBody)
            val candidates = root.optJSONArray("candidates") ?: return null
            if (candidates.length() == 0) return null
            val content = candidates.getJSONObject(0).optJSONObject("content") ?: return null
            val parts = content.optJSONArray("parts") ?: return null

            val combinedText = buildString {
                for (i in 0 until parts.length()) {
                    val part = parts.optJSONObject(i) ?: continue
                    if (part.optBoolean("thought", false)) continue
                    val chunk = part.optString("text", "")
                    if (chunk.isNotEmpty()) append(chunk)
                }
            }.trim()

            if (combinedText.isBlank()) return null

            val cleanJson = combinedText
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            val structured = parseStructuredTutorJson(cleanJson)
            if (structured != null) {
                return@runCatching structured
            }

            // Recover "text" field from truncated JSON or fall back to plain model text rather than discarding a live reply.
            val recoveredText = Regex(""""text"\s*:\s*"((?:\\.|[^"\\])*)""")
                .find(cleanJson)
                ?.groupValues
                ?.getOrNull(1)
                ?.let { unescapeJsonString(it) }
                ?.trim()

            val finalText = when {
                !recoveredText.isNullOrBlank() -> recoveredText
                !cleanJson.startsWith("{") -> cleanJson
                else -> return null
            }

            TutorReply(text = finalText.take(3900), corrections = emptyList())
        }.getOrNull()
    }

    private fun unescapeJsonString(raw: String): String = raw
        .replace("\\n", "\n")
        .replace("\\r", "\r")
        .replace("\\t", "\t")
        .replace("\\\"", "\"")
        .replace("\\\\", "\\")

    internal fun buildOfflineReply(
        userMessage: String,
        history: List<TutorMessage>,
        persona: TutorPersona,
        language: CoachLanguage,
        skill: CoachSkill,
        situation: CoachingSituation,
        profile: LearnerProfile,
        progress: TutorProgressSnapshot,
        recurringErrors: List<RecurringError>
    ): TutorReply {
        val trimmed = userMessage.trim()
        val lower = trimmed.lowercase()
        val turnIndex = history.count { it.role == com.example.banglatranslator.model.TutorMessageRole.USER }
        val supportLang = profile.supportLanguage.ifBlank { "Bangla" }
        val corrections = detectOfflineCorrections(trimmed, language, supportLang)
        val topError = recurringErrors.filter { it.language == language }.maxByOrNull { it.occurrences }

        val wantsPauseOrLowPressure =
            situation.stressPreference == LearnerStressPreference.PAUSE_OR_CHANGE ||
                situation.observableAvoidance == ObservableAvoidance.REPEATED ||
                Regex("""\b(pause|stop|break|tired|too hard|easier|slow down|overwhelmed|stressed|nervous)\b""").containsMatchIn(lower)

        val isGreeting = Regex("""^(hi|hello|hey|good morning|good afternoon|good evening|assalamu|salam|salaam|hola|bonjour|konnichiwa|hallo|ni hao|oi|yo)\b""").containsMatchIn(lower) &&
            trimmed.split(Regex("\\s+")).size <= 6

        val isCoffeeRoleplay = lower.contains("coffee") || lower.contains("cafe") || lower.contains("order")
        val isInterviewRoleplay = lower.contains("interview") || lower.contains("introduce myself") || lower.contains("job")
        val isTravelRoleplay = lower.contains("airport") || lower.contains("hotel") || lower.contains("travel") || lower.contains("direction") || lower.contains("station")
        val isQuestion = trimmed.endsWith("?") ||
            Regex("""\b(explain|difference|how do i|how to|what is|what's|why|mistake|teach me|give me|quiz me|compare|contraction|tongue|sound|pronounc)\b""").containsMatchIn(lower)

        val opener = when {
            situation.stressPreference == LearnerStressPreference.LOWER_PRESSURE ->
                "Keeping things calm and low-pressure —"
            situation.learnerMomentState == LearnerMomentState.NERVOUS ->
                "No rush at all —"
            situation.learnerMomentState == LearnerMomentState.TIRED ->
                "Let's keep this light and short —"
            persona.bigFive.agreeableness >= 80 ->
                listOf("Glad to hear from you!", "Nice one!", "You're doing great!").elementAt(turnIndex % 3)
            persona.bigFive.conscientiousness >= 85 ->
                listOf("Good focus.", "Clear checkpoint.", "Let's refine one step.").elementAt(turnIndex % 3)
            else ->
                listOf("Got it!", "Good practice.", "Let's build on that.").elementAt(turnIndex % 3)
        }

        val replyBody = when {
            wantsPauseOrLowPressure -> {
                val safeLine = sampleLineFor(language, situation.context)
                buildString {
                    appendLine("Of course — we can pause anytime or keep this super easy. No pressure at all.")
                    appendLine()
                    if (situation.copingStrategy == CopingStrategy.PROBLEM_FOCUSED) {
                        appendLine("Simple plan: just read this one line once, or reply with 'ready' when you want to continue:")
                    } else {
                        appendLine("Whenever you feel like a tiny 1-line check, you can try:")
                    }
                    append(safeLine)
                }
            }

            isCoffeeRoleplay -> buildString {
                appendLine("$opener Let's roleplay a cafe order in **${language.label}** (${persona.name}):")
                appendLine()
                when (language) {
                    CoachLanguage.ENGLISH -> appendLine("Barista: \"Hi there! What can I get started for you today?\"\nTip: Reply politely with your drink, size, and 'please' — e.g., \"Could I get a medium iced latte, please?\"")
                    CoachLanguage.JAPANESE -> appendLine("店員: 「いらっしゃいませ。ご注文はお決まりですか？」\n(Irasshaimase. Gochūmon wa okimari desu ka? — Welcome! Have you decided?)\nReply: 「アイスコーヒーを一つください。」(One iced coffee, please.)")
                    CoachLanguage.CHINESE -> appendLine("店员: 「欢迎光临！请问您想喝点什么？」\n(Huānyíng guānglín! Qǐngwèn nín xiǎng hē diǎn shénme?)\nReply: 「我要一杯冰美式，谢谢。」(I'd like an iced Americano, thanks.)")
                    CoachLanguage.GERMAN -> appendLine("Barista: „Hallo! Was darf es für Sie sein?“\nReply: „Ich hätte gern einen Cappuccino, bitte.“ (I would like a cappuccino, please.)")
                    CoachLanguage.FRENCH -> appendLine("Serveur : « Bonjour ! Qu'est-ce que je vous sers ? »\nReply : « Un café crème, s'il vous plaît. » (A coffee with cream, please.)")
                    CoachLanguage.SPANISH -> appendLine("Barista: «¡Hola! ¿Qué te pongo hoy?»\nReply: «Un café con leche, por favor.» (A coffee with milk, please.)")
                    CoachLanguage.PORTUGUESE -> appendLine("Atendente: «Oi! O que você vai querer hoje?»\nReply: «Um café com leite, por favor.» (A coffee with milk, please.)")
                }
                appendLine()
                append("Your turn — send your order!")
            }

            isInterviewRoleplay -> buildString {
                appendLine("$opener Let's practice a polite **${language.label}** introduction:")
                appendLine()
                when (language) {
                    CoachLanguage.ENGLISH -> appendLine("Interviewer: \"Thanks for joining us. Could you briefly introduce yourself?\"\nTry a 2-part answer: (1) your current focus/role + (2) one strength or goal.\nExample: \"Hello, I'm [Name]. I focus on [skill/study], and I'm excited to grow in this role.\"")
                    CoachLanguage.JAPANESE -> appendLine("Try: 「はじめまして、[名前]と申します。よろしくお願いします。」\n(Hajimemashite, [Name] to mōshimasu. Yoroshiku onegai shimasu.)")
                    CoachLanguage.CHINESE -> appendLine("Try: 「您好，我叫[名字]。很高兴认识您。」\n(Nín hǎo, wǒ jiào [name]. Hěn gāoxìng rènshi nín.)")
                    CoachLanguage.GERMAN -> appendLine("Try: „Guten Tag, mein Name ist [Name]. Ich freue mich auf dieses Gespräch.“")
                    CoachLanguage.FRENCH -> appendLine("Try: « Bonjour, je m'appelle [Nom]. Merci de me recevoir aujourd'hui. »")
                    CoachLanguage.SPANISH -> appendLine("Try: «Mucho gusto, me llamo [Nombre]. Gracias por esta oportunidad.»")
                    CoachLanguage.PORTUGUESE -> appendLine("Try: «Prazer, meu nome é [Nome]. Obrigado por esta oportunidade.»")
                }
                appendLine()
                append("Reply with your own version and I'll check the phrasing!")
            }

            isTravelRoleplay -> buildString {
                appendLine("$opener Let's practice a quick travel moment in **${language.label}**:")
                appendLine()
                appendLine(sampleLineFor(language, SessionContext.TRAVEL))
                appendLine()
                append("Change the destination or ask a follow-up question in ${language.label}!")
            }

            isGreeting -> {
                val followUp = when (language) {
                    CoachLanguage.ENGLISH -> listOf(
                        "How is your day going so far? Reply in 1–2 sentences and I'll give you natural feedback.",
                        "What topic would you like to practice today — daily chat, work, travel, or a grammar check?",
                        "Tell me one thing you did yesterday or plan to do tonight!"
                    ).elementAt(turnIndex % 3)
                    else -> "How would you say \"My day is going well\" in ${language.label}? Give it a try — I'll help refine it."
                }
                "$opener I'm ${persona.name}, ready to practice **${language.label} ${skill.label}** with you.\n\n$followUp"
            }

            corrections.isNotEmpty() -> {
                val first = corrections.first()
                buildString {
                    appendLine("$opener Nice sentence — I spotted one quick thing we can polish:")
                    appendLine()
                    appendLine("**${first.pattern}**: ${first.explanation}")
                    appendLine()
                    append("Try rewriting your line once with that tweak and send it back!")
                }
            }

            isQuestion -> buildString {
                appendLine("$opener Here's a quick **${language.label} ${skill.label}** note for what you asked:")
                appendLine()
                appendLine(quickLanguageTip(language, skill, supportLang))
                appendLine()
                append("Try writing 1 short example sentence using this pattern so we can check it together.")
            }

            else -> {
                val preview = trimmed.take(90)
                val nextQuestion = when (language) {
                    CoachLanguage.ENGLISH -> listOf(
                        "That reads clearly! Can you add one detail about *when* or *why*?",
                        "Good flow! How would you say the same idea in a slightly more polite/formal tone?",
                        "Nice! Now turn that into a short question you could ask a friend or coworker."
                    ).elementAt(turnIndex % 3)
                    else -> listOf(
                        "Good effort! Try adding one polite ending or a time word (today / tomorrow).",
                        "Nice try! Can you send one follow-up sentence in ${language.label}?",
                        "Keep going — try reusing one phrase from above with your own example."
                    ).elementAt(turnIndex % 3)
                }
                val errorNote = topError?.takeIf { turnIndex % 3 == 2 }?.let {
                    "\n\nQuick reminder: watch out for **${it.pattern}** (${it.occurrences}x logged)."
                }.orEmpty()
                "$opener You wrote: \"$preview\"\n\n$nextQuestion$errorNote"
            }
        }

        val paceSuffix = when {
            wantsPauseOrLowPressure -> ""
            situation.timePressure == TimePressure.LIMITED -> "\n\n(Quick pace: keep your reply under 20 words.)"
            situation.sessionDuration == SessionDuration.BRIEF -> "\n\n(Brief mode: 1 short line is plenty.)"
            else -> ""
        }

        val blocks = buildList {
            if (corrections.isNotEmpty()) {
                val first = corrections.first()
                add(
                    TutorResponseBlock(
                        type = TutorBlockType.CORRECTION,
                        title = first.pattern,
                        body = buildString {
                            if (first.learnerExample.isNotBlank()) {
                                appendLine("You wrote: \"${first.learnerExample}\"")
                            }
                            append(first.explanation)
                        }.trim()
                    )
                )
            }
            when {
                wantsPauseOrLowPressure -> {
                    add(
                        TutorResponseBlock(
                            type = TutorBlockType.EXAMPLE,
                            title = "Low-pressure line",
                            body = sampleLineFor(language, situation.context)
                        )
                    )
                }
                isCoffeeRoleplay -> {
                    add(
                        TutorResponseBlock(
                            type = TutorBlockType.PRACTICE,
                            title = "Your turn at the cafe",
                            body = "Reply in ${language.label} with your drink, size, and polite phrasing."
                        )
                    )
                }
                isInterviewRoleplay -> {
                    add(
                        TutorResponseBlock(
                            type = TutorBlockType.PRACTICE,
                            title = "2-part introduction",
                            body = "Share (1) your current role/focus and (2) one strength or goal in ${language.label}."
                        )
                    )
                }
                isTravelRoleplay -> {
                    add(
                        TutorResponseBlock(
                            type = TutorBlockType.EXAMPLE,
                            title = "Travel phrase",
                            body = sampleLineFor(language, SessionContext.TRAVEL)
                        )
                    )
                    add(
                        TutorResponseBlock(
                            type = TutorBlockType.PRACTICE,
                            title = "Try adapting it",
                            body = "Swap in your own destination or ask a short follow-up question in ${language.label}."
                        )
                    )
                }
                isQuestion -> {
                    add(
                        TutorResponseBlock(
                            type = TutorBlockType.EXPLANATION,
                            title = "${language.label} ${skill.label} tip",
                            body = quickLanguageTip(language, skill, supportLang)
                        )
                    )
                    add(
                        TutorResponseBlock(
                            type = TutorBlockType.PRACTICE,
                            title = "Quick check",
                            body = "Write 1 short sentence using this pattern so we can polish it together."
                        )
                    )
                }
                corrections.isNotEmpty() -> {
                    add(
                        TutorResponseBlock(
                            type = TutorBlockType.PRACTICE,
                            title = "Rewrite once",
                            body = "Send your sentence again with the fix applied."
                        )
                    )
                }
                !isGreeting -> {
                    add(
                        TutorResponseBlock(
                            type = TutorBlockType.PRACTICE,
                            title = "Next step",
                            body = "Add one detail about when/why, or try saying the same idea more politely."
                        )
                    )
                }
            }
        }

        return TutorReply(
            text = (replyBody + paceSuffix).trim(),
            corrections = corrections,
            blocks = blocks
        )
    }

    private fun sampleLineFor(language: CoachLanguage, context: SessionContext): String = when (language) {
        CoachLanguage.ENGLISH -> when (context) {
            SessionContext.WORKPLACE -> "\"Thank you for reaching out — I'd be happy to walk through the next steps today.\""
            SessionContext.FORMAL_ASSESSMENT -> "\"In my view, regular daily practice builds stronger fluency than last-minute cramming.\""
            SessionContext.TRAVEL -> "\"Excuse me, could you tell me the quickest way to the central station?\""
            else -> "\"Hey, how's your week going? I've been practicing a little every day.\""
        }
        CoachLanguage.JAPANESE -> "「すみません、駅はどこですか？」 (Sumimasen, eki wa doko desu ka? — Excuse me, where is the station?)"
        CoachLanguage.CHINESE -> "「请问，去地铁站怎么走？」 (Qǐngwèn, qù dìtiězhàn zěnme zǒu? — Excuse me, how do I get to the subway?)"
        CoachLanguage.GERMAN -> "„Entschuldigung, wie komme ich zum Bahnhof?“ (Excuse me, how do I get to the train station?)"
        CoachLanguage.FRENCH -> "« Excusez-moi, où est la gare la plus proche ? » (Excuse me, where is the nearest station?)"
        CoachLanguage.SPANISH -> "«Perdón, ¿cómo llego a la estación central?» (Excuse me, how do I get to the central station?)"
        CoachLanguage.PORTUGUESE -> "«Com licença, como chego à estação central?» (Excuse me, how do I get to the central station?)"
    }

    private fun quickLanguageTip(language: CoachLanguage, skill: CoachSkill, supportLang: String): String = when (language) {
        CoachLanguage.ENGLISH -> when (skill) {
            CoachSkill.GRAMMAR -> "Common Bangla → English slip: adding extra 'am/is' before action verbs (say \"I agree\", not \"I am agree\") or forgetting -s after he/she/it (\"she works\"). ($supportLang: verb এর আগে অপ্রয়োজনীয় am/is বসাবেন না।)"
            CoachSkill.PRONUNCIATION -> "Focus on clear 'v' vs 'b' (very / berry), 'f' vs 'p' (fan / pan), and 'th' sounds (think / thank) rather than rushing."
            CoachSkill.LISTENING -> "Listen for natural reductions like 'gonna' (going to), 'wanna' (want to), and 'couldja' (could you) in casual speech."
            else -> "Keep your sentence built around Subject + Verb + Detail (e.g., \"I finished the report yesterday\"). Natural rhythm matters more than big words."
        }
        CoachLanguage.JAPANESE -> "Use は (wa) for the topic and が (ga) for new or emphasized info, and soften requests with ～お願いします / ～ください."
        CoachLanguage.CHINESE -> "Keep basic word order Subject + Time + Verb + Object (e.g., 我明天去学校 — I tomorrow go school) and watch the 4 tones."
        CoachLanguage.GERMAN -> "Remember: capitalize every noun (das Buch, der Bahnhof) and place the main verb in position 2 in normal statements."
        CoachLanguage.FRENCH -> "Pay attention to noun gender (le / la) and polite 'vous' vs casual 'tu' when speaking with strangers or colleagues."
        CoachLanguage.SPANISH -> "Use 'ser' for lasting identity/traits and 'estar' for temporary feelings or locations (e.g., \"Estoy cansado\", \"Soy estudiante\")."
        CoachLanguage.PORTUGUESE -> "Like Spanish, 'ser' is permanent and 'estar' is temporary; polite 'você' works broadly in everyday conversation."
    }

    private fun detectOfflineCorrections(
        input: String,
        language: CoachLanguage,
        supportLanguage: String
    ): List<TutorCorrection> {
        val corrections = mutableListOf<TutorCorrection>()
        val lower = input.trim().lowercase()
        if (lower.isEmpty() || lower.endsWith("?")) return corrections

        if (language == CoachLanguage.ENGLISH) {
            if (Regex("""\bi\s+(am|was|will)?\s*go\s+to\s+home\b""").containsMatchIn(lower) || lower.contains("go to home")) {
                corrections.add(
                    TutorCorrection(
                        pattern = "Preposition with 'home'",
                        learnerExample = input.take(120),
                        explanation = "Say 'go home' instead of 'go to home'. ($supportLanguage: 'home' এর আগে সাধারণত 'to' বসে না।)"
                    )
                )
            }
            if (Regex("""\bi\s+am\s+agree\b""").containsMatchIn(lower)) {
                corrections.add(
                    TutorCorrection(
                        pattern = "Extra 'am' before verb",
                        learnerExample = input.take(120),
                        explanation = "Say 'I agree' instead of 'I am agree'. ($supportLanguage: 'agree' নিজেই verb, তাই 'am' লাগবে না।)"
                    )
                )
            }
            if (Regex("""\bhe\s+(go|come|want|like|work|study|live)\b""").containsMatchIn(lower) ||
                Regex("""\bshe\s+(go|come|want|like|work|study|live)\b""").containsMatchIn(lower)
            ) {
                corrections.add(
                    TutorCorrection(
                        pattern = "Third-person singular -s",
                        learnerExample = input.take(120),
                        explanation = "Add '-s/-es' after he/she/it in simple present (e.g., 'he goes', 'she works')."
                    )
                )
            }
            if (Regex("""\b(did not|didn't)\s+(went|came|saw|did|ate|knew|bought|made)\b""").containsMatchIn(lower)) {
                corrections.add(
                    TutorCorrection(
                        pattern = "Base verb after 'didn't'",
                        learnerExample = input.take(120),
                        explanation = "After 'didn't' / 'did not', use the base verb (e.g., 'didn't go', 'didn't know'). ($supportLanguage: didn't এর পর verb এর মূল রূপ বসে।)"
                    )
                )
            }
            if (Regex("""\bdiscuss\s+about\b|\breturn\s+back\b|\bmore\s+better\b""").containsMatchIn(lower)) {
                corrections.add(
                    TutorCorrection(
                        pattern = "Redundant wording",
                        learnerExample = input.take(120),
                        explanation = "Trim the extra word: say 'discuss [topic]', 'return', or 'better' (not 'discuss about', 'return back', or 'more better')."
                    )
                )
            }
            if (Regex("""\byesterday\s+i\s+(go|come|eat|see|buy)\b""").containsMatchIn(lower)) {
                corrections.add(
                    TutorCorrection(
                        pattern = "Past simple tense",
                        learnerExample = input.take(120),
                        explanation = "Use past tense with 'yesterday' (e.g., 'yesterday I went / saw / ate')."
                    )
                )
            }
            if (Regex("""\bi\s+am\s+(student|teacher|engineer|doctor)\b""").containsMatchIn(lower)) {
                corrections.add(
                    TutorCorrection(
                        pattern = "Article before singular job/role",
                        learnerExample = input.take(120),
                        explanation = "Add 'a' or 'an' before a singular role (e.g., 'I am a student', 'I am an engineer')."
                    )
                )
            }
            if (lower.startsWith("i ") && input.trim().startsWith("i ")) {
                corrections.add(
                    TutorCorrection(
                        pattern = "Capitalize pronoun 'I'",
                        learnerExample = input.take(120),
                        explanation = "Always capitalize standalone 'I' in formal writing and emails."
                    )
                )
            }
        } else if (language == CoachLanguage.JAPANESE && lower.contains("ga") && lower.contains("watashi")) {
            corrections.add(
                TutorCorrection(
                    pattern = "Topic marker wa vs ga",
                    learnerExample = input.take(120),
                    explanation = "Use 'watashi wa' when introducing yourself as the topic; reserve 'ga' for emphasis or new info."
                )
            )
        } else if (language == CoachLanguage.GERMAN && Regex("""\bich\s+bin\s+\d+\s+jahre\s+alt\b""").containsMatchIn(lower)) {
            corrections.add(
                TutorCorrection(
                    pattern = "German noun capitalization",
                    learnerExample = input.take(120),
                    explanation = "Capitalize every German noun — write 'Jahre' with a capital J."
                )
            )
        }
        return corrections
    }
}
