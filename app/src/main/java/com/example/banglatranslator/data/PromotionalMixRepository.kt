package com.example.banglatranslator.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

/**
 * Sales Promotion state: limited-time launch offer + BOGO friend pass.
 */
data class PromoOfferState(
    val code: String = "LAUNCH20",
    val discountLabel: String = "20% Off First Month + 1 Free Friend Pass",
    val expiryLabel: String = "Limited Launch Window · Saved on device",
    val isClaimed: Boolean = false,
    val bogoFriendCode: String? = null
) {
    fun formattedShareMessage(): String = buildString {
        appendLine("I claimed a Bhasha AI launch pass!")
        appendLine("Offer code: $code ($discountLabel)")
        bogoFriendCode?.let { friendCode ->
            appendLine("Your free friend pass code: $friendCode")
        }
        append("Core Bangla translation, regional slang, and offline packs stay free for everyone.")
    }
}

/**
 * Personal Selling state: direct 1-on-1 concierge trial request saved on device.
 */
data class ConciergeBookingRequest(
    val goal: String,
    val timeSlot: String,
    val channel: String,
    val note: String,
    val createdAtLabel: String
)

/**
 * Public Relations models: press kit highlights & community story quotes.
 */
data class PressKitFact(
    val label: String,
    val detail: String
)

data class CommunityStory(
    val quote: String,
    val attribution: String
)

/**
 * Direct / Digital Marketing state: opt-in weekly slang & idiom digest preference.
 */
data class EmailDigestState(
    val email: String = "",
    val selectedTopics: Set<String> = DEFAULT_TOPICS,
    val isSubscribed: Boolean = false
) {
    companion object {
        val DEFAULT_TOPICS: Set<String> = setOf("Regional Dialects", "Polite Phrases")
    }
}

/**
 * Advertising showcase model: sponsor-free campaign format previews for sharing.
 */
data class CampaignCreativePreview(
    val id: String,
    val formatLabel: String,
    val badge: String,
    val headline: String,
    val tagline: String,
    val bilingualOriginal: String,
    val bilingualMeaning: String,
    val footerNote: String,
    val shareCaption: String
)

object PromotionalMixRepository {
    private const val PREFS_NAME = "promotional_mix_prefs"

    // Sales Promotion keys
    private const val KEY_PROMO_CLAIMED = "promo_claimed"
    private const val KEY_BOGO_CODE = "promo_bogo_code"

    // Personal Selling keys
    private const val KEY_CONCIERGE_GOAL = "concierge_goal"
    private const val KEY_CONCIERGE_SLOT = "concierge_slot"
    private const val KEY_CONCIERGE_CHANNEL = "concierge_channel"
    private const val KEY_CONCIERGE_NOTE = "concierge_note"
    private const val KEY_CONCIERGE_CREATED = "concierge_created"

    // Direct / Digital Marketing keys
    private const val KEY_DIGEST_EMAIL = "digest_email"
    private const val KEY_DIGEST_TOPICS = "digest_topics"
    private const val KEY_DIGEST_SUBSCRIBED = "digest_subscribed"

    private var prefs: SharedPreferences? = null

    private val _promoOffer = MutableStateFlow(PromoOfferState())
    val promoOffer: StateFlow<PromoOfferState> = _promoOffer.asStateFlow()

    private val _conciergeBooking = MutableStateFlow<ConciergeBookingRequest?>(null)
    val conciergeBooking: StateFlow<ConciergeBookingRequest?> = _conciergeBooking.asStateFlow()

    private val _emailDigest = MutableStateFlow(EmailDigestState())
    val emailDigest: StateFlow<EmailDigestState> = _emailDigest.asStateFlow()

    // Personal Selling options
    val conciergeGoals: List<String> = listOf(
        "Everyday Conversation",
        "Family & Honorifics",
        "Regional Dialects",
        "Work & Interviews",
        "Travel & Urgent Needs"
    )

    val conciergeTimeSlots: List<String> = listOf(
        "Weekday Morning",
        "Weekday Evening",
        "Weekend Morning",
        "Weekend Afternoon"
    )

    val conciergeChannels: List<String> = listOf(
        "WhatsApp",
        "Video Call",
        "Phone"
    )

    // Direct / Digital Marketing options
    val digestTopics: List<String> = listOf(
        "Regional Dialects",
        "Street & Gen Z",
        "Polite Phrases"
    )

    // Public Relations: verified app facts & community stories
    val pressKitFacts: List<PressKitFact> = listOf(
        PressKitFact(
            label = "Ad-Free Core Translation",
            detail = "Instant Bangla ↔ English and multi-language translation stays free with no ad interruptions."
        ),
        PressKitFact(
            label = "Real Slang & Regional Dialects",
            detail = "Covers everyday Dhaka, Chittagong, Sylhet, and street expressions alongside standard Bangla."
        ),
        PressKitFact(
            label = "3-Tier Honorific Respect",
            detail = "Switches naturally between Apni (formal), Tumi (friendly), and Tui (close) registers."
        ),
        PressKitFact(
            label = "Offline Packs & Urgent Cards",
            detail = "Downloadable phrase packs and high-contrast emergency cards work without mobile data."
        ),
        PressKitFact(
            label = "Adaptive Learning Pace",
            detail = "Choose 5, 7, 12, or uncapped flashcard rounds with CEFR-grouped vocabulary lists."
        )
    )

    val communityStories: List<CommunityStory> = listOf(
        CommunityStory(
            quote = "Finally a translator that explains when to say Apni instead of Tumi before I text my relatives.",
            attribution = "Diaspora learner · London"
        ),
        CommunityStory(
            quote = "The Sylhet and Chittagong dialect cards helped our visiting team catch phrases literal tools completely miss.",
            attribution = "Field coordinator · Dhaka"
        ),
        CommunityStory(
            quote = "Short 5-card rounds on the bus let me practice daily without feeling overwhelmed by a huge deck.",
            attribution = "Evening student · Toronto"
        )
    )

    // Advertising: sponsor-free campaign format previews
    val campaignPreviews: List<CampaignCreativePreview> = listOf(
        CampaignCreativePreview(
            id = "social_card",
            formatLabel = "Social Card",
            badge = "SQUARE FEED PREVIEW · AD-FREE",
            headline = "Translate what people actually mean.",
            tagline = "Not stiff textbook lines — real Bangla tone, idioms & honorifics.",
            bilingualOriginal = "চাপ নিস না, হয়ে যাবে।",
            bilingualMeaning = "Don't stress, it'll work out.",
            footerNote = "Core translator 100% free · No third-party ad tracking",
            shareCaption = "Translate what people actually mean with Bhasha AI.\n\n\"চাপ নিস না, হয়ে যাবে।\" -> \"Don't stress, it'll work out.\"\n\nReal Bangla tone, regional slang, and 3-tier honorifics — core translator is free and ad-free."
        ),
        CampaignCreativePreview(
            id = "story_banner",
            formatLabel = "Story Banner",
            badge = "VERTICAL STORY PREVIEW",
            headline = "Speak Dhaka, Sylhet & Chittagong like a local.",
            tagline = "Explore regional slang, literal breakdowns & offline packs on the go.",
            bilingualOriginal = "কী অবস্থা, ভাই? সব ঠিকঠাক?",
            bilingualMeaning = "What's up, bro? Everything good?",
            footerNote = "Pick 5, 7, 12, or all flashcards · Study at your pace",
            shareCaption = "Speak Bangla like a local with Bhasha AI — Dhaka, Sylhet, Chittagong & polite registers all in one place.\n\n\"কী অবস্থা, ভাই? সব ঠিকঠাক?\" -> \"What's up, bro? Everything good?\"\n\nPlus offline packs and flexible flashcard rounds."
        ),
        CampaignCreativePreview(
            id = "app_spotlight",
            formatLabel = "App Spotlight",
            badge = "STORE & PRESS SPOTLIGHT",
            headline = "Bhasha AI — Nuanced Bangla Translator & Coach",
            tagline = "Built for families, travelers, and learners who value natural respect.",
            bilingualOriginal = "একটু দয়া করে আস্তে বলবেন?",
            bilingualMeaning = "Could you please speak a little slower? (Respectful)",
            footerNote = "Offline urgent cards · Voice conversation · Optional 1:1 coaching",
            shareCaption = "Spotlight on Bhasha AI — Bangla Translator & Coach.\n\nBuilt for families, travelers, and learners: respectful Apni/Tumi/Tui tone switching, regional slang, offline urgent cards, and voice conversations — core tools stay free."
        )
    )

    fun init(context: Context) {
        if (prefs != null) return
        val store = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = store

        val claimed = store.getBoolean(KEY_PROMO_CLAIMED, false)
        val bogoCode = store.getString(KEY_BOGO_CODE, null)
        _promoOffer.value = PromoOfferState(
            isClaimed = claimed,
            bogoFriendCode = bogoCode
        )

        val savedGoal = store.getString(KEY_CONCIERGE_GOAL, null)
        if (!savedGoal.isNullOrBlank()) {
            _conciergeBooking.value = ConciergeBookingRequest(
                goal = savedGoal,
                timeSlot = store.getString(KEY_CONCIERGE_SLOT, conciergeTimeSlots.first()).orEmpty(),
                channel = store.getString(KEY_CONCIERGE_CHANNEL, conciergeChannels.first()).orEmpty(),
                note = store.getString(KEY_CONCIERGE_NOTE, "").orEmpty(),
                createdAtLabel = store.getString(KEY_CONCIERGE_CREATED, "Saved on device").orEmpty()
            )
        }

        val savedEmail = store.getString(KEY_DIGEST_EMAIL, "").orEmpty()
        val savedTopics = store.getStringSet(KEY_DIGEST_TOPICS, null)
        val subscribed = store.getBoolean(KEY_DIGEST_SUBSCRIBED, false)
        _emailDigest.value = EmailDigestState(
            email = savedEmail,
            selectedTopics = savedTopics?.toSet()?.ifEmpty { EmailDigestState.DEFAULT_TOPICS }
                ?: EmailDigestState.DEFAULT_TOPICS,
            isSubscribed = subscribed
        )
    }

    fun claimPromoOffer(): PromoOfferState {
        val current = _promoOffer.value
        if (current.isClaimed && !current.bogoFriendCode.isNullOrBlank()) return current

        val code = generateBogoCode()
        val updated = current.copy(isClaimed = true, bogoFriendCode = code)
        _promoOffer.value = updated
        prefs?.edit()
            ?.putBoolean(KEY_PROMO_CLAIMED, true)
            ?.putString(KEY_BOGO_CODE, code)
            ?.apply()
        return updated
    }

    fun saveConciergeBooking(
        goal: String,
        timeSlot: String,
        channel: String,
        note: String
    ): ConciergeBookingRequest {
        val timestamp = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date())
        val request = ConciergeBookingRequest(
            goal = goal,
            timeSlot = timeSlot,
            channel = channel,
            note = note.trim(),
            createdAtLabel = "Saved $timestamp"
        )
        _conciergeBooking.value = request
        prefs?.edit()
            ?.putString(KEY_CONCIERGE_GOAL, request.goal)
            ?.putString(KEY_CONCIERGE_SLOT, request.timeSlot)
            ?.putString(KEY_CONCIERGE_CHANNEL, request.channel)
            ?.putString(KEY_CONCIERGE_NOTE, request.note)
            ?.putString(KEY_CONCIERGE_CREATED, request.createdAtLabel)
            ?.apply()
        return request
    }

    fun cancelConciergeBooking() {
        _conciergeBooking.value = null
        prefs?.edit()
            ?.remove(KEY_CONCIERGE_GOAL)
            ?.remove(KEY_CONCIERGE_SLOT)
            ?.remove(KEY_CONCIERGE_CHANNEL)
            ?.remove(KEY_CONCIERGE_NOTE)
            ?.remove(KEY_CONCIERGE_CREATED)
            ?.apply()
    }

    fun subscribeDigest(email: String, topics: Set<String>): EmailDigestState {
        val safeTopics = topics.ifEmpty { setOf(digestTopics.first()) }
        val updated = EmailDigestState(
            email = email.trim(),
            selectedTopics = safeTopics,
            isSubscribed = true
        )
        _emailDigest.value = updated
        prefs?.edit()
            ?.putString(KEY_DIGEST_EMAIL, updated.email)
            ?.putStringSet(KEY_DIGEST_TOPICS, updated.selectedTopics)
            ?.putBoolean(KEY_DIGEST_SUBSCRIBED, true)
            ?.apply()
        return updated
    }

    fun updateDigestTopics(topics: Set<String>): EmailDigestState {
        val safeTopics = topics.ifEmpty { setOf(digestTopics.first()) }
        val updated = _emailDigest.value.copy(selectedTopics = safeTopics)
        _emailDigest.value = updated
        prefs?.edit()
            ?.putStringSet(KEY_DIGEST_TOPICS, updated.selectedTopics)
            ?.apply()
        return updated
    }

    fun unsubscribeDigest() {
        val updated = _emailDigest.value.copy(isSubscribed = false)
        _emailDigest.value = updated
        prefs?.edit()
            ?.putBoolean(KEY_DIGEST_SUBSCRIBED, false)
            ?.apply()
    }

    fun formattedPressKitSummary(): String = buildString {
        appendLine("Bhasha AI — Media & Press Fact Sheet")
        appendLine()
        pressKitFacts.forEach { fact ->
            appendLine("• ${fact.label}: ${fact.detail}")
        }
        appendLine()
        appendLine("Community Voices:")
        communityStories.forEach { story ->
            appendLine("\"${story.quote}\" — ${story.attribution}")
        }
    }.trim()

    private fun generateBogoCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val suffix = (1..4).map { chars[Random.nextInt(chars.length)] }.joinToString("")
        return "BHASHA-BOGO-$suffix"
    }
}
