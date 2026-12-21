package com.example.banglatranslator.data

import android.content.Context
import android.content.SharedPreferences
import com.example.banglatranslator.model.CurrencyRegion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class CoachEarningStreamInfo(
    val id: String,
    val title: String,
    val summary: String,
    val netShareLabel: String
)

data class CoachEarningsConfig(
    val oneOnOneHoursPerWeek: Int = 10,
    val groupCirclesPerWeek: Int = 2,
    val feedbackReviewsPerWeek: Int = 6,
    val referredLearners: Int = 8,
    val customHourlyBdt: Int = 0, // 0 = use active language coach average
    val customHourlyUsd: Int = 0  // 0 = use active language coach average
)

data class CoachEarningsEstimate(
    val languageName: String,
    val region: CurrencyRegion,
    val currencySymbol: String,
    val effectiveHourlyRate: Double,
    val grossOneOnOneMonthly: Double,
    val grossGroupMonthly: Double,
    val grossReviewsMonthly: Double,
    val netOneOnOneMonthly: Double,
    val netGroupMonthly: Double,
    val netReviewsMonthly: Double,
    val referralBonusMonthly: Double,
    val totalGrossMonthly: Double,
    val platformFeeMonthly: Double,
    val totalNetMonthly: Double
) {
    private fun fmt(value: Double): String {
        return if (region == CurrencyRegion.BANGLADESH) {
            DecimalFormat("#,##0").format(value.roundToInt())
        } else {
            DecimalFormat("#,##0").format(value.roundToInt())
        }
    }

    fun money(value: Double): String = "$currencySymbol${fmt(value)}"

    fun netShareFraction(part: Double): Float {
        if (totalNetMonthly <= 0.0) return 0f
        return (part / totalNetMonthly).toFloat().coerceIn(0f, 1f)
    }

    fun toShareablePlan(): String = buildString {
        appendLine("Bhasha AI — Coach Earnings Estimate ($languageName)")
        appendLine("Rate: ${money(effectiveHourlyRate)}/hr · 85% coach take-home on sessions & reviews")
        appendLine("• 1:1 Sessions (net): ${money(netOneOnOneMonthly)}/mo")
        appendLine("• Group Speaking Circles (net): ${money(netGroupMonthly)}/mo")
        appendLine("• Async Feedback Reviews (net): ${money(netReviewsMonthly)}/mo")
        appendLine("• Active Learner Referrals: ${money(referralBonusMonthly)}/mo")
        appendLine("Estimated Net Total: ${money(totalNetMonthly)}/mo")
        append("Local planning estimate — final payouts depend on completed bookings.")
    }
}

data class CoachApplicationRecord(
    val fullName: String,
    val languageName: String,
    val selectedStreams: Set<String>,
    val availability: String,
    val expectedHourlyText: String,
    val experienceSummary: String,
    val contactInfo: String,
    val savedAtLabel: String
)

object CoachEarningsRepository {
    private const val PREFS_NAME = "coach_earnings_prefs"
    private const val COACH_NET_SHARE = 0.85
    private const val GROUP_SESSION_MULTIPLIER = 1.8
    private const val REVIEW_RATE_BDT = 150.0
    private const val REVIEW_RATE_USD = 4.0
    private const val REFERRAL_BONUS_BDT = 80.0
    private const val REFERRAL_BONUS_USD = 1.5

    // Config keys
    private const val KEY_HOURS = "cfg_hours"
    private const val KEY_GROUPS = "cfg_groups"
    private const val KEY_REVIEWS = "cfg_reviews"
    private const val KEY_REFERRALS = "cfg_referrals"
    private const val KEY_HOURLY_BDT = "cfg_hourly_bdt"
    private const val KEY_HOURLY_USD = "cfg_hourly_usd"

    // Application keys
    private const val KEY_APP_NAME = "app_full_name"
    private const val KEY_APP_LANG = "app_lang_name"
    private const val KEY_APP_STREAMS = "app_streams"
    private const val KEY_APP_AVAIL = "app_availability"
    private const val KEY_APP_HOURLY = "app_expected_hourly"
    private const val KEY_APP_EXP = "app_experience"
    private const val KEY_APP_CONTACT = "app_contact"
    private const val KEY_APP_SAVED_AT = "app_saved_at"

    private var prefs: SharedPreferences? = null

    val earningStreams: List<CoachEarningStreamInfo> = listOf(
        CoachEarningStreamInfo(
            id = "one_on_one",
            title = "1:1 Private Sessions",
            summary = "Set your own hourly rate inside language standards.",
            netShareLabel = "85% net"
        ),
        CoachEarningStreamInfo(
            id = "group_circles",
            title = "Group Speaking Circles",
            summary = "Host 4–6 learners together for higher hourly yield (~1.8×).",
            netShareLabel = "85% net"
        ),
        CoachEarningStreamInfo(
            id = "async_reviews",
            title = "Async Feedback Reviews",
            summary = "Quick pronunciation & honorific voice notes between classes.",
            netShareLabel = "85% net"
        ),
        CoachEarningStreamInfo(
            id = "referrals",
            title = "Learner Referrals",
            summary = "Earn recurring bonuses for active learners you invite.",
            netShareLabel = "Bonus"
        )
    )

    val streamLabels: List<String> = earningStreams.map { it.title }

    val availabilityOptions: List<String> = listOf(
        "5–10 hrs / week",
        "10–20 hrs / week",
        "20+ hrs / week"
    )

    private val _config = MutableStateFlow(CoachEarningsConfig())
    val config: StateFlow<CoachEarningsConfig> = _config.asStateFlow()

    private val _coachApplication = MutableStateFlow<CoachApplicationRecord?>(null)
    val coachApplication: StateFlow<CoachApplicationRecord?> = _coachApplication.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        val store = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = store

        _config.value = CoachEarningsConfig(
            oneOnOneHoursPerWeek = store.getInt(KEY_HOURS, 10).coerceIn(0, 40),
            groupCirclesPerWeek = store.getInt(KEY_GROUPS, 2).coerceIn(0, 12),
            feedbackReviewsPerWeek = store.getInt(KEY_REVIEWS, 6).coerceIn(0, 30),
            referredLearners = store.getInt(KEY_REFERRALS, 8).coerceIn(0, 100),
            customHourlyBdt = store.getInt(KEY_HOURLY_BDT, 0),
            customHourlyUsd = store.getInt(KEY_HOURLY_USD, 0)
        )

        val savedName = store.getString(KEY_APP_NAME, null)
        if (!savedName.isNullOrBlank()) {
            _coachApplication.value = CoachApplicationRecord(
                fullName = savedName,
                languageName = store.getString(KEY_APP_LANG, "English").orEmpty(),
                selectedStreams = store.getStringSet(KEY_APP_STREAMS, null)?.toSet()
                    ?.ifEmpty { setOf(streamLabels.first()) }
                    ?: setOf(streamLabels.first()),
                availability = store.getString(KEY_APP_AVAIL, availabilityOptions.first()).orEmpty(),
                expectedHourlyText = store.getString(KEY_APP_HOURLY, "").orEmpty(),
                experienceSummary = store.getString(KEY_APP_EXP, "").orEmpty(),
                contactInfo = store.getString(KEY_APP_CONTACT, "").orEmpty(),
                savedAtLabel = store.getString(KEY_APP_SAVED_AT, "Saved on device").orEmpty()
            )
        }
    }

    fun updateConfig(transform: (CoachEarningsConfig) -> CoachEarningsConfig) {
        val next = transform(_config.value).let {
            it.copy(
                oneOnOneHoursPerWeek = it.oneOnOneHoursPerWeek.coerceIn(0, 40),
                groupCirclesPerWeek = it.groupCirclesPerWeek.coerceIn(0, 12),
                feedbackReviewsPerWeek = it.feedbackReviewsPerWeek.coerceIn(0, 30),
                referredLearners = it.referredLearners.coerceIn(0, 100),
                customHourlyBdt = if (it.customHourlyBdt == 0) 0 else it.customHourlyBdt.coerceIn(250, 2500),
                customHourlyUsd = if (it.customHourlyUsd == 0) 0 else it.customHourlyUsd.coerceIn(5, 80)
            )
        }
        _config.value = next
        prefs?.edit()
            ?.putInt(KEY_HOURS, next.oneOnOneHoursPerWeek)
            ?.putInt(KEY_GROUPS, next.groupCirclesPerWeek)
            ?.putInt(KEY_REVIEWS, next.feedbackReviewsPerWeek)
            ?.putInt(KEY_REFERRALS, next.referredLearners)
            ?.putInt(KEY_HOURLY_BDT, next.customHourlyBdt)
            ?.putInt(KEY_HOURLY_USD, next.customHourlyUsd)
            ?.apply()
    }

    fun defaultHourlyRateFor(languageId: String, region: CurrencyRegion): Int {
        val mentors = MultiLanguageCoachingRepository.coachesForLanguage(languageId)
        return if (region == CurrencyRegion.BANGLADESH) {
            mentors.map { it.bdtHourly }.average().roundToInt().coerceAtLeast(400)
        } else {
            mentors.map { it.usdHourly }.average().roundToInt().coerceAtLeast(10)
        }
    }

    fun estimateMonthly(
        languageId: String,
        region: CurrencyRegion,
        config: CoachEarningsConfig
    ): CoachEarningsEstimate {
        val track = MultiLanguageCoachingRepository.getTrack(languageId)
        val defaultHourly = defaultHourlyRateFor(languageId, region)
        val hourly = when (region) {
            CurrencyRegion.BANGLADESH -> if (config.customHourlyBdt > 0) config.customHourlyBdt.toDouble() else defaultHourly.toDouble()
            CurrencyRegion.INTERNATIONAL -> if (config.customHourlyUsd > 0) config.customHourlyUsd.toDouble() else defaultHourly.toDouble()
        }
        val symbol = if (region == CurrencyRegion.BANGLADESH) "৳" else "$"
        val reviewRate = if (region == CurrencyRegion.BANGLADESH) REVIEW_RATE_BDT else REVIEW_RATE_USD
        val referralBonusPerLearner = if (region == CurrencyRegion.BANGLADESH) REFERRAL_BONUS_BDT else REFERRAL_BONUS_USD

        val gross1on1 = config.oneOnOneHoursPerWeek * 4.0 * hourly
        val grossGroup = config.groupCirclesPerWeek * 4.0 * hourly * GROUP_SESSION_MULTIPLIER
        val grossReviews = config.feedbackReviewsPerWeek * 4.0 * reviewRate

        val net1on1 = gross1on1 * COACH_NET_SHARE
        val netGroup = grossGroup * COACH_NET_SHARE
        val netReviews = grossReviews * COACH_NET_SHARE
        val referralBonus = config.referredLearners * referralBonusPerLearner

        val totalGross = gross1on1 + grossGroup + grossReviews + referralBonus
        val platformFee = (gross1on1 + grossGroup + grossReviews) * (1.0 - COACH_NET_SHARE)
        val totalNet = net1on1 + netGroup + netReviews + referralBonus

        return CoachEarningsEstimate(
            languageName = track.name,
            region = region,
            currencySymbol = symbol,
            effectiveHourlyRate = hourly,
            grossOneOnOneMonthly = gross1on1,
            grossGroupMonthly = grossGroup,
            grossReviewsMonthly = grossReviews,
            netOneOnOneMonthly = net1on1,
            netGroupMonthly = netGroup,
            netReviewsMonthly = netReviews,
            referralBonusMonthly = referralBonus,
            totalGrossMonthly = totalGross,
            platformFeeMonthly = platformFee,
            totalNetMonthly = totalNet
        )
    }

    fun saveCoachApplication(
        fullName: String,
        languageName: String,
        selectedStreams: Set<String>,
        availability: String,
        expectedHourlyText: String,
        experienceSummary: String,
        contactInfo: String
    ): CoachApplicationRecord {
        val timestamp = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date())
        val record = CoachApplicationRecord(
            fullName = fullName.trim(),
            languageName = languageName,
            selectedStreams = selectedStreams.ifEmpty { setOf(streamLabels.first()) },
            availability = availability,
            expectedHourlyText = expectedHourlyText.trim(),
            experienceSummary = experienceSummary.trim(),
            contactInfo = contactInfo.trim(),
            savedAtLabel = "Saved $timestamp"
        )
        _coachApplication.value = record
        prefs?.edit()
            ?.putString(KEY_APP_NAME, record.fullName)
            ?.putString(KEY_APP_LANG, record.languageName)
            ?.putStringSet(KEY_APP_STREAMS, record.selectedStreams)
            ?.putString(KEY_APP_AVAIL, record.availability)
            ?.putString(KEY_APP_HOURLY, record.expectedHourlyText)
            ?.putString(KEY_APP_EXP, record.experienceSummary)
            ?.putString(KEY_APP_CONTACT, record.contactInfo)
            ?.putString(KEY_APP_SAVED_AT, record.savedAtLabel)
            ?.apply()
        return record
    }

    fun cancelCoachApplication() {
        _coachApplication.value = null
        prefs?.edit()
            ?.remove(KEY_APP_NAME)
            ?.remove(KEY_APP_LANG)
            ?.remove(KEY_APP_STREAMS)
            ?.remove(KEY_APP_AVAIL)
            ?.remove(KEY_APP_HOURLY)
            ?.remove(KEY_APP_EXP)
            ?.remove(KEY_APP_CONTACT)
            ?.remove(KEY_APP_SAVED_AT)
            ?.apply()
    }
}
