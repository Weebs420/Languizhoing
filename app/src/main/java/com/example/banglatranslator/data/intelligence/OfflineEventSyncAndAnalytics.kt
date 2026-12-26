package com.example.banglatranslator.data.intelligence

import java.util.UUID

/**
 * Distinguishes locally captured learning activity from server-validated records.
 * Only [SERVER_VERIFIED] events should contribute to authoritative server mastery.
 */
enum class EventVerificationState {
    LOCAL_RECORDED,
    SERVER_VERIFIED
}

/**
 * Privacy-safe analytics event names aligned with Bhasha AI measurement guidelines.
 * Raw learner text, voice recordings, and full prompts are never attached.
 */
enum class BhashaAnalyticsEvent(val eventName: String) {
    APP_FIRST_OPEN("app_first_open"),
    ONBOARDING_COMPLETED("onboarding_completed"),
    LEARNING_GOAL_SELECTED("learning_goal_selected"),
    TRANSLATION_COMPLETED("translation_completed"),
    TRANSLATION_PRACTICE_STARTED("translation_practice_started"),
    TUTOR_TURN_COMPLETED("tutor_turn_completed"),
    ROLEPLAY_STARTED("roleplay_started"),
    ROLEPLAY_COMPLETED("roleplay_completed"),
    GUIDED_TURN_COMPLETED("guided_turn_completed"),
    INDEPENDENT_TURN_COMPLETED("independent_turn_completed"),
    LISTENING_COMPLETED("listening_completed"),
    VOCABULARY_SAVED("vocabulary_saved"),
    FLASHCARD_REVIEWED("flashcard_reviewed"),
    LEARNING_RECOMMENDATION_OPENED("learning_recommendation_opened"),
    PREMIUM_OFFER_VIEWED("premium_offer_viewed"),
    SUBSCRIPTION_STARTED("subscription_started"),
    COACH_BOOKING_COMPLETED("coach_booking_completed")
}

data class PendingLearningEvent(
    val idempotencyKey: String,
    val event: BhashaAnalyticsEvent,
    val targetLanguage: String,
    val assistanceLevel: String,
    val createdAtEpochMs: Long,
    val verificationState: EventVerificationState = EventVerificationState.LOCAL_RECORDED
) {
    val isAuthoritativeMasteryEvidence: Boolean
        get() = verificationState == EventVerificationState.SERVER_VERIFIED
}

/**
 * Bounded, idempotent offline-first queue for metadata-only learning events.
 * Deduplicates by [PendingLearningEvent.idempotencyKey] before syncing.
 */
object OfflineLearningEventQueue {

    private const val MAX_QUEUE_SIZE = 200
    private val lock = Any()
    private val pendingById = LinkedHashMap<String, PendingLearningEvent>()
    private val verifiedKeys = LinkedHashSet<String>()

    fun enqueue(
        event: BhashaAnalyticsEvent,
        targetLanguage: String,
        assistanceLevel: String,
        idempotencyKey: String = UUID.randomUUID().toString(),
        createdAtEpochMs: Long = System.currentTimeMillis()
    ): PendingLearningEvent? = synchronized(lock) {
        if (idempotencyKey in verifiedKeys || idempotencyKey in pendingById) {
            return null
        }
        val item = PendingLearningEvent(
            idempotencyKey = idempotencyKey,
            event = event,
            targetLanguage = targetLanguage.take(16),
            assistanceLevel = assistanceLevel.take(24),
            createdAtEpochMs = createdAtEpochMs,
            verificationState = EventVerificationState.LOCAL_RECORDED
        )
        if (pendingById.size >= MAX_QUEUE_SIZE) {
            val oldestKey = pendingById.keys.firstOrNull()
            if (oldestKey != null) pendingById.remove(oldestKey)
        }
        pendingById[idempotencyKey] = item
        item
    }

    fun pendingCount(): Int = synchronized(lock) { pendingById.size }

    fun snapshotPending(): List<PendingLearningEvent> = synchronized(lock) {
        pendingById.values.toList()
    }

    fun markServerVerified(idempotencyKeys: Collection<String>): List<PendingLearningEvent> = synchronized(lock) {
        val verified = mutableListOf<PendingLearningEvent>()
        idempotencyKeys.forEach { key ->
            val removed = pendingById.remove(key)
            if (removed != null) {
                verifiedKeys.add(key)
                if (verifiedKeys.size > MAX_QUEUE_SIZE * 2) {
                    val oldest = verifiedKeys.firstOrNull()
                    if (oldest != null) verifiedKeys.remove(oldest)
                }
                verified.add(removed.copy(verificationState = EventVerificationState.SERVER_VERIFIED))
            }
        }
        verified
    }

    fun clearPending(): Int = synchronized(lock) {
        val count = pendingById.size
        pendingById.clear()
        count
    }

    internal fun resetForTest() = synchronized(lock) {
        pendingById.clear()
        verifiedKeys.clear()
    }
}
