package com.example.banglatranslator.data.tutor

import com.example.banglatranslator.BuildConfig
import com.example.banglatranslator.model.tutor.CriterionScore
import com.example.banglatranslator.model.tutor.GrammarObjective
import com.example.banglatranslator.model.tutor.LearningEvidence
import com.example.banglatranslator.model.tutor.TutorApiError
import com.example.banglatranslator.model.tutor.TutorApiErrorKind
import com.example.banglatranslator.model.tutor.TutorApiResult
import com.example.banglatranslator.model.tutor.TutorAssessment
import com.example.banglatranslator.model.tutor.TutorExercise
import com.example.banglatranslator.model.tutor.TutorObjectiveCatalog
import com.example.banglatranslator.model.tutor.TutorTask
import com.example.banglatranslator.model.tutor.TutorTurnRequest
import com.example.banglatranslator.model.tutor.TutorTurnResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * HTTPS backend client for the versioned tutor endpoint (`POST /v1/tutor/turns`).
 * Deliberately carries NO Gemini API key. All errors map to explicit actionable states.
 */
class TutorApiClient(
    private val endpointUrlProvider: () -> String = { readConfiguredEndpoint() },
    private val authTokenProvider: suspend () -> String? = { null },
    private val appCheckTokenProvider: suspend () -> String? = { null },
    private val client: OkHttpClient = defaultClient()
) {
    suspend fun submitTurn(request: TutorTurnRequest): TutorApiResult = withContext(Dispatchers.IO) {
        val endpoint = endpointUrlProvider().trim()
        if (endpoint.isEmpty()) {
            return@withContext TutorApiResult.Failure(
                TutorApiError(
                    kind = TutorApiErrorKind.NOT_CONFIGURED,
                    code = "ENDPOINT_NOT_CONFIGURED",
                    message = "Live Grammar Loop backend (TUTOR_ENDPOINT_URL) is not configured yet. You can study the grammar guide here or go back to use the AI Language Tutor chat."
                )
            )
        }
        if (!endpoint.startsWith("https://")) {
            return@withContext TutorApiResult.Failure(
                TutorApiError(
                    kind = TutorApiErrorKind.INVALID_INPUT,
                    code = "INSECURE_ENDPOINT",
                    message = "Tutor backend endpoint must use HTTPS."
                )
            )
        }

        val objective = TutorObjectiveCatalog.byId(request.objectiveId)
        if (!TutorObjectiveCatalog.isSupported(request.objectiveId)) {
            return@withContext TutorApiResult.Failure(
                TutorApiError(
                    kind = TutorApiErrorKind.INVALID_INPUT,
                    code = "INVALID_OBJECTIVE",
                    message = "This learning objective is not available."
                )
            )
        }

        val payloadJson = JSONObject().apply {
            put("sessionId", request.sessionId)
            put("task", request.task.name)
            put("objectiveId", request.objectiveId)
            put("learnerMessage", request.learnerMessage)
            put("targetLanguage", request.targetLanguage)
            put("explanationLanguage", request.explanationLanguage)
            if (!request.levelHint.isNullOrBlank()) put("levelHint", request.levelHint)
            if (!request.coachStyleId.isNullOrBlank()) put("coachStyleId", request.coachStyleId)
            if (request.recentErrorCodes.isNotEmpty()) {
                put("recentErrorCodes", JSONArray(request.recentErrorCodes.take(5)))
            }
            if (!request.currentPromptId.isNullOrBlank()) put("currentPromptId", request.currentPromptId)
            put("evidenceHintUsed", request.evidenceHintUsed)
        }

        val requestBuilder = Request.Builder()
            .url(endpoint)
            .post(payloadJson.toString().toRequestBody(JSON_MEDIA_TYPE))
            .header("Content-Type", "application/json")

        val idToken = runCatching { authTokenProvider() }.getOrNull()
        if (!idToken.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer ${idToken.trim()}")
        }
        val appCheckToken = runCatching { appCheckTokenProvider() }.getOrNull()
        if (!appCheckToken.isNullOrBlank()) {
            requestBuilder.header("X-Firebase-AppCheck", appCheckToken.trim())
        }

        try {
            client.newCall(requestBuilder.build()).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext TutorApiResult.Failure(mapHttpError(response.code, rawBody))
                }
                val parsed = parseAndValidateResponse(rawBody, objective)
                if (parsed == null) {
                    return@withContext TutorApiResult.Failure(
                        TutorApiError(
                            kind = TutorApiErrorKind.BAD_MODEL_OUTPUT,
                            code = "INVALID_RESPONSE_SCHEMA",
                            message = "The tutor returned an invalid response. Your answer was kept so you can retry.",
                            httpStatus = response.code
                        )
                    )
                }
                TutorApiResult.Success(parsed)
            }
        } catch (_: IOException) {
            TutorApiResult.Failure(
                TutorApiError(
                    kind = TutorApiErrorKind.NETWORK_ERROR,
                    code = "NETWORK_FAILURE",
                    message = "Couldn't reach the tutor right now. Check your connection and retry."
                )
            )
        } catch (_: Exception) {
            TutorApiResult.Failure(
                TutorApiError(
                    kind = TutorApiErrorKind.BAD_MODEL_OUTPUT,
                    code = "CLIENT_PARSE_ERROR",
                    message = "Unexpected response from the tutor. Please retry."
                )
            )
        }
    }

    private fun mapHttpError(statusCode: Int, rawBody: String): TutorApiError {
        val serverErr = runCatching {
            val obj = JSONObject(rawBody).optJSONObject("error")
            val code = obj?.optString("code").orEmpty()
            val msg = obj?.optString("message").orEmpty()
            code to msg
        }.getOrNull()

        val serverCode = serverErr?.first.orEmpty()
        val serverMessage = serverErr?.second.orEmpty()

        return when (statusCode) {
            400, 415 -> TutorApiError(
                kind = TutorApiErrorKind.INVALID_INPUT,
                code = serverCode.ifBlank { "INVALID_INPUT" },
                message = serverMessage.ifBlank { "Please check your message and try again." },
                httpStatus = statusCode
            )
            401, 403 -> TutorApiError(
                kind = TutorApiErrorKind.AUTH_REQUIRED,
                code = serverCode.ifBlank { "AUTH_REQUIRED" },
                message = serverMessage.ifBlank { "Please sign in or verify your app session to continue." },
                httpStatus = statusCode
            )
            429 -> TutorApiError(
                kind = TutorApiErrorKind.QUOTA_EXCEEDED,
                code = serverCode.ifBlank { "QUOTA_EXCEEDED" },
                message = serverMessage.ifBlank { "Daily tutor limit reached. Please try again later." },
                httpStatus = statusCode
            )
            503 -> TutorApiError(
                kind = TutorApiErrorKind.SERVICE_UNAVAILABLE,
                code = serverCode.ifBlank { "SERVICE_UNAVAILABLE" },
                message = serverMessage.ifBlank { "Tutor service is temporarily unavailable. Please retry soon." },
                httpStatus = statusCode
            )
            else -> TutorApiError(
                kind = TutorApiErrorKind.BAD_MODEL_OUTPUT,
                code = serverCode.ifBlank { "UPSTREAM_ERROR" },
                message = serverMessage.ifBlank { "Tutor couldn't process that reply. Please retry." },
                httpStatus = statusCode
            )
        }
    }

    internal fun parseAndValidateResponse(
        rawBody: String,
        objective: GrammarObjective
    ): TutorTurnResponse? {
        return runCatching {
            val root = JSONObject(rawBody)
            val turnId = root.optString("turnId").trim()
            val taskName = root.optString("task").trim()
            val message = root.optString("message").trim()
            val promptVersion = root.optString("promptVersion").trim()
            if (turnId.isEmpty() || message.isEmpty() || promptVersion.isEmpty()) return null
            val task = TutorTask.entries.firstOrNull { it.name == taskName } ?: return null

            val examples = mutableListOf<String>()
            val exArr = root.optJSONArray("examples")
            if (exArr != null) {
                for (i in 0 until exArr.length()) {
                    val item = exArr.optString(i).trim()
                    if (item.isNotEmpty()) examples.add(item)
                }
            }

            val exerciseObj = root.optJSONObject("exercise")
            val exercise = if (exerciseObj != null) {
                val promptId = exerciseObj.optString("promptId").trim()
                val instruction = exerciseObj.optString("instruction").trim()
                if (promptId.isEmpty() || instruction.isEmpty()) return null
                val hints = mutableListOf<String>()
                val hArr = exerciseObj.optJSONArray("hints")
                if (hArr != null) {
                    for (i in 0 until hArr.length()) {
                        val h = hArr.optString(i).trim()
                        if (h.isNotEmpty()) hints.add(h)
                    }
                }
                TutorExercise(
                    promptId = promptId,
                    instruction = instruction,
                    expectedResponseForm = exerciseObj.optString("expectedResponseForm").trim(),
                    hints = hints
                )
            } else {
                null
            }

            val assessmentObj = root.optJSONObject("assessment")
            val assessment = if (assessmentObj != null) {
                val cArr = assessmentObj.optJSONArray("criteria") ?: return null
                val criteria = mutableListOf<CriterionScore>()
                for (i in 0 until cArr.length()) {
                    val c = cArr.getJSONObject(i)
                    val criterionId = c.optString("criterionId").trim()
                    val score = c.optInt("score", -1)
                    val evidenceText = c.optString("evidenceText").trim()
                    if (criterionId.isEmpty() || score !in 0..4 || evidenceText.isEmpty()) {
                        return null
                    }
                    criteria.add(CriterionScore(criterionId, score, evidenceText))
                }
                val evidenceStr = assessmentObj.optString("evidence").trim()
                val evidence = LearningEvidence.entries.firstOrNull { it.name == evidenceStr } ?: return null
                val corrected = if (assessmentObj.isNull("correctedAnswer")) {
                    null
                } else {
                    assessmentObj.optString("correctedAnswer").trim().ifBlank { null }
                }
                val parsedAssessment = TutorAssessment(
                    criteria = criteria,
                    feedback = assessmentObj.optString("feedback").trim(),
                    correctedAnswer = corrected,
                    evidence = evidence
                )
                if (!TutorAssessmentPolicy.validateAssessment(parsedAssessment, objective)) {
                    return null
                }
                parsedAssessment
            } else {
                null
            }

            TutorTurnResponse(
                turnId = turnId,
                task = task,
                message = message,
                examples = examples,
                exercise = exercise,
                assessment = assessment,
                promptVersion = promptVersion
            )
        }.getOrNull()
    }

    companion object {
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

        private fun readConfiguredEndpoint(): String = try {
            val raw = BuildConfig.TUTOR_ENDPOINT_URL.trim()
            if (raw.equals("NOT_CONFIGURED", ignoreCase = true)) "" else raw
        } catch (_: Throwable) {
            ""
        }

        private fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }
}
