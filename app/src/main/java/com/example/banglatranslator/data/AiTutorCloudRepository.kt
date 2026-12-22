package com.example.banglatranslator.data

import android.content.Context
import android.util.Log
import androidx.annotation.Keep
import com.example.banglatranslator.R
import com.example.banglatranslator.model.AgentTeachingExperience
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
import com.example.banglatranslator.model.ResponseFormat
import com.example.banglatranslator.model.SessionContext
import com.example.banglatranslator.model.SessionDuration
import com.example.banglatranslator.model.TimePressure
import com.example.banglatranslator.model.TopicFamiliarity
import com.example.banglatranslator.model.TutorMessage
import com.example.banglatranslator.model.TutorMessageRole
import com.example.banglatranslator.model.TutorPersona
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = try {
        FirebaseAuth.getInstance().currentUser
    } catch (_: Throwable) {
        null
    }

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

@Keep
@IgnoreExtraProperties
data class TutorProfileRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val goal: String = "",
    val currentLevel: String = "",
    val learningPreferences: String = "",
    val avoid: String = "",
    val supportLanguage: String = "Bangla",
    val individualExperience: String = "",
    val selfBelief: String = "",
    val speakingBehavior: String = "",
    val motivation: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TutorPersonaRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val roleDescription: String = "",
    val teachingStyle: String = "",
    val behavioralSpecification: String = "",
    val openness: Long = 70L,
    val conscientiousness: Long = 70L,
    val extraversion: Long = 50L,
    val agreeableness: Long = 70L,
    val neuroticism: Long = 20L,
    val facetValues: List<Long> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TutorMessageRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "USER",
    val text: String = "",
    val clientTimestamp: Long = 0L,
    val personaId: String = "conversation",
    val language: String = "ENGLISH",
    val skill: String = "SPEAKING",
    val context: String = "CASUAL",
    val topicFamiliarity: String = "UNSPECIFIED",
    val timePressure: String = "UNSPECIFIED",
    val instructionDetail: String = "UNSPECIFIED",
    val learnerChoice: String = "UNSPECIFIED",
    val responseFormat: String = "UNSPECIFIED",
    val sessionDuration: String = "UNSPECIFIED",
    val learnerMomentState: String = "UNSPECIFIED",
    val stressPreference: String = "UNSPECIFIED",
    val copingStrategy: String = "UNSPECIFIED",
    val observableAvoidance: String = "UNSPECIFIED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TutorErrorRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val pattern: String = "",
    val occurrences: Long = 1L,
    val latestExample: String = "",
    val explanation: String = "",
    val language: String = "ENGLISH",
    val skill: String = "GRAMMAR",
    val context: String = "CASUAL",
    val topicFamiliarity: String = "UNSPECIFIED",
    val timePressure: String = "UNSPECIFIED",
    val instructionDetail: String = "UNSPECIFIED",
    val learnerChoice: String = "UNSPECIFIED",
    val responseFormat: String = "UNSPECIFIED",
    val sessionDuration: String = "UNSPECIFIED",
    val learnerMomentState: String = "UNSPECIFIED",
    val stressPreference: String = "UNSPECIFIED",
    val copingStrategy: String = "UNSPECIFIED",
    val observableAvoidance: String = "UNSPECIFIED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TutorTeachingExperienceRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val personaId: String = "",
    val sessions: Long = 0L,
    val usefulFeedback: Long = 0L,
    val lessUsefulFeedback: Long = 0L,
    val recentLanguage: String = "",
    val recentSkill: String = "",
    val clientLastUpdated: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CloudTutorSnapshot(
    val profile: LearnerProfile?,
    val customPersonas: List<TutorPersona>,
    val messages: List<TutorMessage>,
    val recurringErrors: List<RecurringError>,
    val teachingExperience: List<AgentTeachingExperience> = emptyList()
)

class AiTutorCloudRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Please sign in with Google before syncing with cloud storage.")
        }
        return uid
    }

    private fun sanitizeDocId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        return cleaned.ifBlank { "item_${System.currentTimeMillis()}" }
    }

    private fun errorDocId(err: RecurringError): String {
        val key = "${err.language.name}_${err.skill.name}_${err.pattern.trim().lowercase()}"
        return sanitizeDocId(key)
    }

    private fun messageDocId(msg: TutorMessage): String {
        return sanitizeDocId("m_${msg.timestamp}_${msg.role.name}")
    }

    suspend fun pushAll(
        profile: LearnerProfile,
        customPersonas: List<TutorPersona>,
        messages: List<TutorMessage>,
        recurringErrors: List<RecurringError>,
        teachingExperience: List<AgentTeachingExperience> = emptyList()
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val basePath = "users/$uid"
        return try {
            val userDoc = db.collection("users").document(uid)

            // 1. Profile (create or partial update preserving createdAt)
            val profileRef = userDoc.collection("tutor_profile").document("default")
            val existingProfile = profileRef.get().await()
            if (existingProfile.exists()) {
                profileRef.update(
                    mapOf(
                        "goal" to profile.goal.take(500),
                        "currentLevel" to profile.currentLevel.take(120),
                        "learningPreferences" to profile.learningPreferences.take(500),
                        "avoid" to profile.avoid.take(300),
                        "supportLanguage" to profile.supportLanguage.ifBlank { "Bangla" }.take(60),
                        "individualExperience" to profile.individualExperience.take(800),
                        "selfBelief" to profile.selfBelief.take(400),
                        "speakingBehavior" to profile.speakingBehavior.take(400),
                        "motivation" to profile.motivation.take(400),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                profileRef.set(
                    mapOf(
                        "userId" to uid,
                        "goal" to profile.goal.take(500),
                        "currentLevel" to profile.currentLevel.take(120),
                        "learningPreferences" to profile.learningPreferences.take(500),
                        "avoid" to profile.avoid.take(300),
                        "supportLanguage" to profile.supportLanguage.ifBlank { "Bangla" }.take(60),
                        "individualExperience" to profile.individualExperience.take(800),
                        "selfBelief" to profile.selfBelief.take(400),
                        "speakingBehavior" to profile.speakingBehavior.take(400),
                        "motivation" to profile.motivation.take(400),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // 2. Custom Personas
            customPersonas.filter { it.isCustom && it.name.isNotBlank() }.forEach { persona ->
                val docId = sanitizeDocId(persona.id)
                val ref = userDoc.collection("tutor_personas").document(docId)
                val snap = ref.get().await()
                val flatFacets = persona.bigFive.toFlatFacetList().take(30).map { it.coerceIn(0, 100) }
                if (snap.exists()) {
                    ref.update(
                        mapOf(
                            "name" to persona.name.trim().take(80),
                            "roleDescription" to persona.roleDescription.trim().ifBlank { "Custom tutor" }.take(300),
                            "teachingStyle" to persona.teachingStyle.trim().ifBlank { "Supportive coaching" }.take(500),
                            "behavioralSpecification" to persona.behavioralSpecification.trim().take(800),
                            "openness" to persona.bigFive.openness.coerceIn(0, 100),
                            "conscientiousness" to persona.bigFive.conscientiousness.coerceIn(0, 100),
                            "extraversion" to persona.bigFive.extraversion.coerceIn(0, 100),
                            "agreeableness" to persona.bigFive.agreeableness.coerceIn(0, 100),
                            "neuroticism" to persona.bigFive.neuroticism.coerceIn(0, 100),
                            "facetValues" to flatFacets,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    ref.set(
                        mapOf(
                            "userId" to uid,
                            "name" to persona.name.trim().take(80),
                            "roleDescription" to persona.roleDescription.trim().ifBlank { "Custom tutor" }.take(300),
                            "teachingStyle" to persona.teachingStyle.trim().ifBlank { "Supportive coaching" }.take(500),
                            "behavioralSpecification" to persona.behavioralSpecification.trim().take(800),
                            "openness" to persona.bigFive.openness.coerceIn(0, 100),
                            "conscientiousness" to persona.bigFive.conscientiousness.coerceIn(0, 100),
                            "extraversion" to persona.bigFive.extraversion.coerceIn(0, 100),
                            "agreeableness" to persona.bigFive.agreeableness.coerceIn(0, 100),
                            "neuroticism" to persona.bigFive.neuroticism.coerceIn(0, 100),
                            "facetValues" to flatFacets,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            // 3. Recent messages (create if missing so chat history syncs cleanly without excessive writes)
            messages.filter { it.text.isNotBlank() }.takeLast(40).forEach { msg ->
                val ref = userDoc.collection("tutor_messages").document(messageDocId(msg))
                val snap = ref.get().await()
                if (!snap.exists()) {
                    ref.set(
                        mapOf(
                            "userId" to uid,
                            "role" to msg.role.name,
                            "text" to msg.text.take(4000),
                            "clientTimestamp" to msg.timestamp.coerceAtLeast(0L),
                            "personaId" to sanitizeDocId(msg.personaId),
                            "language" to msg.language.name,
                            "skill" to msg.skill.name,
                            "context" to msg.situation.context.name,
                            "topicFamiliarity" to msg.situation.topicFamiliarity.name,
                            "timePressure" to msg.situation.timePressure.name,
                            "instructionDetail" to msg.situation.instructionDetail.name,
                            "learnerChoice" to msg.situation.learnerChoice.name,
                            "responseFormat" to msg.situation.responseFormat.name,
                            "sessionDuration" to msg.situation.sessionDuration.name,
                            "learnerMomentState" to msg.situation.learnerMomentState.name,
                            "stressPreference" to msg.situation.stressPreference.name,
                            "copingStrategy" to msg.situation.copingStrategy.name,
                            "observableAvoidance" to msg.situation.observableAvoidance.name,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            // 4. Recurring errors
            recurringErrors.filter { it.pattern.isNotBlank() }.forEach { err ->
                val ref = userDoc.collection("tutor_errors").document(errorDocId(err))
                val snap = ref.get().await()
                if (snap.exists()) {
                    ref.update(
                        mapOf(
                            "pattern" to err.pattern.trim().take(160),
                            "occurrences" to err.occurrences.coerceIn(1, 10000),
                            "latestExample" to err.latestExample.take(500),
                            "explanation" to err.explanation.take(800),
                            "language" to err.language.name,
                            "skill" to err.skill.name,
                            "context" to err.situation.context.name,
                            "topicFamiliarity" to err.situation.topicFamiliarity.name,
                            "timePressure" to err.situation.timePressure.name,
                            "instructionDetail" to err.situation.instructionDetail.name,
                            "learnerChoice" to err.situation.learnerChoice.name,
                            "responseFormat" to err.situation.responseFormat.name,
                            "sessionDuration" to err.situation.sessionDuration.name,
                            "learnerMomentState" to err.situation.learnerMomentState.name,
                            "stressPreference" to err.situation.stressPreference.name,
                            "copingStrategy" to err.situation.copingStrategy.name,
                            "observableAvoidance" to err.situation.observableAvoidance.name,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    ref.set(
                        mapOf(
                            "userId" to uid,
                            "pattern" to err.pattern.trim().take(160),
                            "occurrences" to err.occurrences.coerceIn(1, 10000),
                            "latestExample" to err.latestExample.take(500),
                            "explanation" to err.explanation.take(800),
                            "language" to err.language.name,
                            "skill" to err.skill.name,
                            "context" to err.situation.context.name,
                            "topicFamiliarity" to err.situation.topicFamiliarity.name,
                            "timePressure" to err.situation.timePressure.name,
                            "instructionDetail" to err.situation.instructionDetail.name,
                            "learnerChoice" to err.situation.learnerChoice.name,
                            "responseFormat" to err.situation.responseFormat.name,
                            "sessionDuration" to err.situation.sessionDuration.name,
                            "learnerMomentState" to err.situation.learnerMomentState.name,
                            "stressPreference" to err.situation.stressPreference.name,
                            "copingStrategy" to err.situation.copingStrategy.name,
                            "observableAvoidance" to err.situation.observableAvoidance.name,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            // 5. Agent Teaching Experience stats per persona
            teachingExperience.filter { it.personaId.isNotBlank() }.forEach { exp ->
                val docId = sanitizeDocId(exp.personaId)
                val ref = userDoc.collection("tutor_teaching_experience").document(docId)
                val snap = ref.get().await()
                if (snap.exists()) {
                    ref.update(
                        mapOf(
                            "sessions" to exp.sessions.coerceIn(0, 100000),
                            "usefulFeedback" to exp.usefulFeedback.coerceIn(0, 100000),
                            "lessUsefulFeedback" to exp.lessUsefulFeedback.coerceIn(0, 100000),
                            "recentLanguage" to exp.recentLanguage.take(60),
                            "recentSkill" to exp.recentSkill.take(60),
                            "clientLastUpdated" to exp.lastUpdated.coerceAtLeast(0L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    ref.set(
                        mapOf(
                            "userId" to uid,
                            "personaId" to docId,
                            "sessions" to exp.sessions.coerceIn(0, 100000),
                            "usefulFeedback" to exp.usefulFeedback.coerceIn(0, 100000),
                            "lessUsefulFeedback" to exp.lessUsefulFeedback.coerceIn(0, 100000),
                            "recentLanguage" to exp.recentLanguage.take(60),
                            "recentSkill" to exp.recentSkill.take(60),
                            "clientLastUpdated" to exp.lastUpdated.coerceAtLeast(0L),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, basePath)
            Result.failure(e)
        }
    }

    suspend fun pullAll(): Result<CloudTutorSnapshot> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val basePath = "users/$uid"
        return try {
            val userDoc = db.collection("users").document(uid)

            val profileSnap = userDoc.collection("tutor_profile").document("default").get().await()
            val profile = profileSnap.toObject(
                TutorProfileRecord::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )?.let { rec ->
                LearnerProfile(
                    goal = rec.goal,
                    currentLevel = rec.currentLevel,
                    learningPreferences = rec.learningPreferences,
                    avoid = rec.avoid,
                    supportLanguage = rec.supportLanguage.ifBlank { "Bangla" },
                    individualExperience = rec.individualExperience,
                    selfBelief = rec.selfBelief,
                    speakingBehavior = rec.speakingBehavior,
                    motivation = rec.motivation
                )
            }

            val personasSnap = userDoc.collection("tutor_personas").get().await()
            val personas = personasSnap.toObjects(
                TutorPersonaRecord::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).map { rec ->
                TutorPersona(
                    id = rec.id.ifBlank { "custom_${rec.name.hashCode()}" },
                    name = rec.name,
                    roleDescription = rec.roleDescription,
                    teachingStyle = rec.teachingStyle,
                    isCustom = true,
                    bigFive = BigFiveProfile(
                        openness = rec.openness.toInt().coerceIn(0, 100),
                        conscientiousness = rec.conscientiousness.toInt().coerceIn(0, 100),
                        extraversion = rec.extraversion.toInt().coerceIn(0, 100),
                        agreeableness = rec.agreeableness.toInt().coerceIn(0, 100),
                        neuroticism = rec.neuroticism.toInt().coerceIn(0, 100),
                        facetScores = BigFiveProfile.fromFlatFacetList(rec.facetValues.map { it.toInt() })
                    ),
                    behavioralSpecification = rec.behavioralSpecification
                )
            }

            val messagesSnap = userDoc.collection("tutor_messages").get().await()
            val messages = messagesSnap.toObjects(
                TutorMessageRecord::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).map { rec ->
                TutorMessage(
                    role = enumByNameOrDefault(rec.role, TutorMessageRole.USER),
                    text = rec.text,
                    timestamp = rec.clientTimestamp,
                    personaId = rec.personaId,
                    language = enumByNameOrDefault(rec.language, CoachLanguage.ENGLISH),
                    skill = enumByNameOrDefault(rec.skill, CoachSkill.SPEAKING),
                    situation = CoachingSituation(
                        context = enumByNameOrDefault(rec.context, SessionContext.CASUAL),
                        topicFamiliarity = enumByNameOrDefault(rec.topicFamiliarity, TopicFamiliarity.UNSPECIFIED),
                        timePressure = enumByNameOrDefault(rec.timePressure, TimePressure.UNSPECIFIED),
                        instructionDetail = enumByNameOrDefault(rec.instructionDetail, InstructionDetail.UNSPECIFIED),
                        learnerChoice = enumByNameOrDefault(rec.learnerChoice, LearnerChoice.UNSPECIFIED),
                        responseFormat = enumByNameOrDefault(rec.responseFormat, ResponseFormat.UNSPECIFIED),
                        sessionDuration = enumByNameOrDefault(rec.sessionDuration, SessionDuration.UNSPECIFIED),
                        learnerMomentState = enumByNameOrDefault(rec.learnerMomentState, LearnerMomentState.UNSPECIFIED),
                        stressPreference = enumByNameOrDefault(rec.stressPreference, LearnerStressPreference.UNSPECIFIED),
                        copingStrategy = enumByNameOrDefault(rec.copingStrategy, CopingStrategy.UNSPECIFIED),
                        observableAvoidance = enumByNameOrDefault(rec.observableAvoidance, ObservableAvoidance.UNSPECIFIED)
                    )
                )
            }.sortedBy { it.timestamp }

            val errorsSnap = userDoc.collection("tutor_errors").get().await()
            val errors = errorsSnap.toObjects(
                TutorErrorRecord::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).map { rec ->
                RecurringError(
                    pattern = rec.pattern,
                    occurrences = rec.occurrences.toInt().coerceAtLeast(1),
                    latestExample = rec.latestExample,
                    explanation = rec.explanation,
                    language = enumByNameOrDefault(rec.language, CoachLanguage.ENGLISH),
                    skill = enumByNameOrDefault(rec.skill, CoachSkill.GRAMMAR),
                    situation = CoachingSituation(
                        context = enumByNameOrDefault(rec.context, SessionContext.CASUAL),
                        topicFamiliarity = enumByNameOrDefault(rec.topicFamiliarity, TopicFamiliarity.UNSPECIFIED),
                        timePressure = enumByNameOrDefault(rec.timePressure, TimePressure.UNSPECIFIED),
                        instructionDetail = enumByNameOrDefault(rec.instructionDetail, InstructionDetail.UNSPECIFIED),
                        learnerChoice = enumByNameOrDefault(rec.learnerChoice, LearnerChoice.UNSPECIFIED),
                        responseFormat = enumByNameOrDefault(rec.responseFormat, ResponseFormat.UNSPECIFIED),
                        sessionDuration = enumByNameOrDefault(rec.sessionDuration, SessionDuration.UNSPECIFIED),
                        learnerMomentState = enumByNameOrDefault(rec.learnerMomentState, LearnerMomentState.UNSPECIFIED),
                        stressPreference = enumByNameOrDefault(rec.stressPreference, LearnerStressPreference.UNSPECIFIED),
                        copingStrategy = enumByNameOrDefault(rec.copingStrategy, CopingStrategy.UNSPECIFIED),
                        observableAvoidance = enumByNameOrDefault(rec.observableAvoidance, ObservableAvoidance.UNSPECIFIED)
                    )
                )
            }

            val expSnap = userDoc.collection("tutor_teaching_experience").get().await()
            val teachingExpList = expSnap.toObjects(
                TutorTeachingExperienceRecord::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).map { rec ->
                AgentTeachingExperience(
                    personaId = rec.personaId.ifBlank { rec.id },
                    sessions = rec.sessions.toInt().coerceAtLeast(0),
                    usefulFeedback = rec.usefulFeedback.toInt().coerceAtLeast(0),
                    lessUsefulFeedback = rec.lessUsefulFeedback.toInt().coerceAtLeast(0),
                    recentLanguage = rec.recentLanguage,
                    recentSkill = rec.recentSkill,
                    lastUpdated = rec.clientLastUpdated.coerceAtLeast(0L)
                )
            }

            Result.success(
                CloudTutorSnapshot(
                    profile = profile,
                    customPersonas = personas,
                    messages = messages,
                    recurringErrors = errors,
                    teachingExperience = teachingExpList
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, basePath)
            Result.failure(e)
        }
    }

    suspend fun deletePersona(personaId: String): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val docId = sanitizeDocId(personaId)
        val path = "users/$uid/tutor_personas/$docId"
        return try {
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteError(error: RecurringError): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val docId = errorDocId(error)
        val path = "users/$uid/tutor_errors/$docId"
        return try {
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAllErrors(errors: List<RecurringError>): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val basePath = "users/$uid/tutor_errors"
        return try {
            errors.forEach { err ->
                db.document("$basePath/${errorDocId(err)}").delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, basePath)
            Result.failure(e)
        }
    }

    suspend fun deleteTeachingExperience(personaId: String): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val docId = sanitizeDocId(personaId)
        val path = "users/$uid/tutor_teaching_experience/$docId"
        return try {
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAllTeachingExperience(personaIds: List<String>): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val basePath = "users/$uid/tutor_teaching_experience"
        return try {
            personaIds.forEach { pid ->
                db.document("$basePath/${sanitizeDocId(pid)}").delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, basePath)
            Result.failure(e)
        }
    }

    private inline fun <reified T : Enum<T>> enumByNameOrDefault(raw: String, default: T): T =
        enumValues<T>().firstOrNull { it.name == raw } ?: default
}
