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

enum class PullShareChannel(val key: String, val label: String) {
    EXAMPLES("examples", "Examples"),
    LIVE_TRANSLATION("live", "My Translation"),
    CAMPAIGN_FORMATS("campaign", "Campaign Formats")
}

data class BulkTierOption(
    val tierId: String,
    val tierName: String,
    val retailMonthlyBdt: Double,
    val retailMonthlyUsd: Double
)

data class BulkQuoteCalculation(
    val partnerRole: String,
    val tier: BulkTierOption,
    val region: CurrencyRegion,
    val seatCount: Int,
    val discountPercent: Int,
    val freeEducatorSeats: Int,
    val retailTotal: Double,
    val discountAmount: Double,
    val partnerTotal: Double,
    val costPerSeat: Double,
    val currencySymbol: String,
    val languageName: String = "English",
    val difficultyDemandLabel: String = "Diff 3/10 · Base rate"
) {
    private fun formatAmount(value: Double): String {
        return if (region == CurrencyRegion.BANGLADESH) {
            DecimalFormat("#,##0").format(value)
        } else {
            DecimalFormat("#,##0.00").format(value)
        }
    }

    fun retailTotalText(): String = "$currencySymbol${formatAmount(retailTotal)}"
    fun discountAmountText(): String = "$currencySymbol${formatAmount(discountAmount)}"
    fun partnerTotalText(): String = "$currencySymbol${formatAmount(partnerTotal)}"
    fun costPerSeatText(): String = "$currencySymbol${formatAmount(costPerSeat)}"

    fun formattedQuoteMessage(): String = buildString {
        appendLine("Bhasha AI — Push Partner Bulk Quote")
        appendLine("Language Track: $languageName ($difficultyDemandLabel)")
        appendLine("Partner Type: $partnerRole")
        appendLine("Plan Tier: ${tier.tierName} (Monthly Seats)")
        appendLine("Seats: $seatCount (+ $freeEducatorSeats free educator seat${if (freeEducatorSeats == 1) "" else "s"})")
        appendLine("Standard Retail: ${retailTotalText()}/mo")
        appendLine("Bulk Discount: $discountPercent% (−${discountAmountText()}/mo)")
        appendLine("Partner Wholesale Total: ${partnerTotalText()}/mo (${costPerSeatText()}/seat)")
        append("Estimate saved on device — contact partnerships to activate bulk seats.")
    }
}

data class ResellerApplication(
    val partnerRole: String,
    val organizationName: String,
    val estimatedSeats: Int,
    val incentiveType: String,
    val contactInfo: String,
    val note: String,
    val savedAtLabel: String
)

data class PullChannelStats(
    val exampleShares: Int = 0,
    val liveShares: Int = 0,
    val campaignShares: Int = 0
)

data class PullDemandMilestone(
    val tierName: String,
    val progressFraction: Float,
    val nextGoalHint: String,
    val effectiveScore: Int
)

object PushPullStrategyRepository {
    private const val PREFS_NAME = "push_pull_prefs"

    // Calculator prefs
    private const val KEY_CALC_ROLE = "calc_partner_role"
    private const val KEY_CALC_TIER_ID = "calc_tier_id"
    private const val KEY_CALC_SEATS = "calc_seats"

    // Reseller application prefs
    private const val KEY_APP_ROLE = "reseller_role"
    private const val KEY_APP_ORG = "reseller_org"
    private const val KEY_APP_SEATS = "reseller_seats"
    private const val KEY_APP_INCENTIVE = "reseller_incentive"
    private const val KEY_APP_CONTACT = "reseller_contact"
    private const val KEY_APP_NOTE = "reseller_note"
    private const val KEY_APP_SAVED_AT = "reseller_saved_at"

    // Pull channel counters
    private const val KEY_PULL_EXAMPLES = "pull_examples_shares"
    private const val KEY_PULL_LIVE = "pull_live_shares"
    private const val KEY_PULL_CAMPAIGN = "pull_campaign_shares"

    private var prefs: SharedPreferences? = null

    val partnerRoles: List<String> = listOf(
        "Independent Tutor",
        "Coaching Center",
        "Campus Reseller"
    )

    val incentiveOptions: List<String> = listOf(
        "Seat Discount",
        "Per-Seat Commission",
        "Free Educator Seats"
    )

    val seatPresets: List<Int> = listOf(10, 25, 50, 100)

    private val _selectedCalcRole = MutableStateFlow(partnerRoles.first())
    val selectedCalcRole: StateFlow<String> = _selectedCalcRole.asStateFlow()

    private val _selectedCalcTierId = MutableStateFlow("learner")
    val selectedCalcTierId: StateFlow<String> = _selectedCalcTierId.asStateFlow()

    private val _selectedCalcSeats = MutableStateFlow(25)
    val selectedCalcSeats: StateFlow<Int> = _selectedCalcSeats.asStateFlow()

    private val _resellerApplication = MutableStateFlow<ResellerApplication?>(null)
    val resellerApplication: StateFlow<ResellerApplication?> = _resellerApplication.asStateFlow()

    private val _pullStats = MutableStateFlow(PullChannelStats())
    val pullStats: StateFlow<PullChannelStats> = _pullStats.asStateFlow()

    /**
     * Pulls real retail monthly rates directly from IntroPricingRepository.tierSchedules.
     */
    val bulkTierOptions: List<BulkTierOption> by lazy {
        val eligibleIds = listOf("learner", "coach", "career_sprint", "pro")
        eligibleIds.mapNotNull { id ->
            val schedule = IntroPricingRepository.tierSchedules.firstOrNull { it.tierId == id }
            schedule?.let {
                BulkTierOption(
                    tierId = it.tierId,
                    tierName = it.tierName,
                    retailMonthlyBdt = it.monthlyBdtDisplay.replace(",", "").toDoubleOrNull() ?: 0.0,
                    retailMonthlyUsd = it.monthlyUsdDisplay.replace(",", "").toDoubleOrNull() ?: 0.0
                )
            }
        }
    }

    fun init(context: Context) {
        if (prefs != null) return
        val store = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = store

        store.getString(KEY_CALC_ROLE, null)?.let { saved ->
            if (saved in partnerRoles) _selectedCalcRole.value = saved
        }
        store.getString(KEY_CALC_TIER_ID, null)?.let { saved ->
            if (bulkTierOptions.any { it.tierId == saved }) _selectedCalcTierId.value = saved
        }
        val savedSeats = store.getInt(KEY_CALC_SEATS, 25).coerceIn(5, 250)
        _selectedCalcSeats.value = savedSeats

        val savedOrg = store.getString(KEY_APP_ORG, null)
        if (!savedOrg.isNullOrBlank()) {
            _resellerApplication.value = ResellerApplication(
                partnerRole = store.getString(KEY_APP_ROLE, partnerRoles.first()).orEmpty(),
                organizationName = savedOrg,
                estimatedSeats = store.getInt(KEY_APP_SEATS, 20),
                incentiveType = store.getString(KEY_APP_INCENTIVE, incentiveOptions.first()).orEmpty(),
                contactInfo = store.getString(KEY_APP_CONTACT, "").orEmpty(),
                note = store.getString(KEY_APP_NOTE, "").orEmpty(),
                savedAtLabel = store.getString(KEY_APP_SAVED_AT, "Saved on device").orEmpty()
            )
        }

        _pullStats.value = PullChannelStats(
            exampleShares = store.getInt(KEY_PULL_EXAMPLES, 0),
            liveShares = store.getInt(KEY_PULL_LIVE, 0),
            campaignShares = store.getInt(KEY_PULL_CAMPAIGN, 0)
        )
    }

    fun setCalcRole(role: String) {
        _selectedCalcRole.value = role
        prefs?.edit()?.putString(KEY_CALC_ROLE, role)?.apply()
    }

    fun setCalcTierId(tierId: String) {
        _selectedCalcTierId.value = tierId
        prefs?.edit()?.putString(KEY_CALC_TIER_ID, tierId)?.apply()
    }

    fun setCalcSeats(seats: Int) {
        val clamped = seats.coerceIn(5, 250)
        _selectedCalcSeats.value = clamped
        prefs?.edit()?.putInt(KEY_CALC_SEATS, clamped)?.apply()
    }

    fun discountPercentForSeats(seats: Int): Int = when {
        seats >= 50 -> 40
        seats >= 30 -> 35
        seats >= 15 -> 25
        else -> 15
    }

    fun calculateQuote(
        partnerRole: String,
        tierId: String,
        seats: Int,
        region: CurrencyRegion,
        languageId: String = "english"
    ): BulkQuoteCalculation {
        val safeSeats = seats.coerceIn(5, 250)
        val tier = bulkTierOptions.firstOrNull { it.tierId == tierId } ?: bulkTierOptions.first()
        val track = MultiLanguageCoachingRepository.getTrack(languageId)
        val baseUnitPrice = if (region == CurrencyRegion.BANGLADESH) tier.retailMonthlyBdt else tier.retailMonthlyUsd
        val unitPrice = if (region == CurrencyRegion.BANGLADESH) {
            ((baseUnitPrice * track.priceMultiplier) / 10.0).let { kotlin.math.round(it) * 10.0 }
        } else {
            kotlin.math.round(baseUnitPrice * track.priceMultiplier * 2.0) / 2.0
        }
        val symbol = if (region == CurrencyRegion.BANGLADESH) "৳" else "$"
        val discountPercent = discountPercentForSeats(safeSeats)
        val retailTotal = unitPrice * safeSeats
        val discountAmount = retailTotal * (discountPercent / 100.0)
        val partnerTotal = retailTotal - discountAmount
        val costPerSeat = partnerTotal / safeSeats
        val freeEducatorSeats = (safeSeats / 20).coerceAtLeast(if (safeSeats >= 10) 1 else 0)

        return BulkQuoteCalculation(
            partnerRole = partnerRole,
            tier = tier,
            region = region,
            seatCount = safeSeats,
            discountPercent = discountPercent,
            freeEducatorSeats = freeEducatorSeats,
            retailTotal = retailTotal,
            discountAmount = discountAmount,
            partnerTotal = partnerTotal,
            costPerSeat = costPerSeat,
            currencySymbol = symbol,
            languageName = track.name,
            difficultyDemandLabel = "Diff ${track.difficultyScore}/10 · ${track.demandLevel} demand · ${track.multiplierLabel()}"
        )
    }

    fun saveResellerApplication(
        partnerRole: String,
        organizationName: String,
        estimatedSeats: Int,
        incentiveType: String,
        contactInfo: String,
        note: String
    ): ResellerApplication {
        val timestamp = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date())
        val app = ResellerApplication(
            partnerRole = partnerRole,
            organizationName = organizationName.trim(),
            estimatedSeats = estimatedSeats.coerceIn(5, 1000),
            incentiveType = incentiveType,
            contactInfo = contactInfo.trim(),
            note = note.trim(),
            savedAtLabel = "Saved $timestamp"
        )
        _resellerApplication.value = app
        prefs?.edit()
            ?.putString(KEY_APP_ROLE, app.partnerRole)
            ?.putString(KEY_APP_ORG, app.organizationName)
            ?.putInt(KEY_APP_SEATS, app.estimatedSeats)
            ?.putString(KEY_APP_INCENTIVE, app.incentiveType)
            ?.putString(KEY_APP_CONTACT, app.contactInfo)
            ?.putString(KEY_APP_NOTE, app.note)
            ?.putString(KEY_APP_SAVED_AT, app.savedAtLabel)
            ?.apply()
        return app
    }

    fun cancelResellerApplication() {
        _resellerApplication.value = null
        prefs?.edit()
            ?.remove(KEY_APP_ROLE)
            ?.remove(KEY_APP_ORG)
            ?.remove(KEY_APP_SEATS)
            ?.remove(KEY_APP_INCENTIVE)
            ?.remove(KEY_APP_CONTACT)
            ?.remove(KEY_APP_NOTE)
            ?.remove(KEY_APP_SAVED_AT)
            ?.apply()
    }

    fun recordPullChannelShare(channel: PullShareChannel) {
        val current = _pullStats.value
        val updated = when (channel) {
            PullShareChannel.EXAMPLES -> current.copy(exampleShares = current.exampleShares + 1)
            PullShareChannel.LIVE_TRANSLATION -> current.copy(liveShares = current.liveShares + 1)
            PullShareChannel.CAMPAIGN_FORMATS -> current.copy(campaignShares = current.campaignShares + 1)
        }
        _pullStats.value = updated
        prefs?.edit()
            ?.putInt(KEY_PULL_EXAMPLES, updated.exampleShares)
            ?.putInt(KEY_PULL_LIVE, updated.liveShares)
            ?.putInt(KEY_PULL_CAMPAIGN, updated.campaignShares)
            ?.apply()
    }

    fun computeDemandMilestone(totalShares: Int, promoClaimed: Boolean): PullDemandMilestone {
        val effective = totalShares + if (promoClaimed) 1 else 0
        return when {
            effective >= 10 -> PullDemandMilestone(
                tierName = "Champion",
                progressFraction = 1f,
                nextGoalHint = "Top pull demand tier reached!",
                effectiveScore = effective
            )
            effective >= 5 -> PullDemandMilestone(
                tierName = "Advocate",
                progressFraction = effective / 10f,
                nextGoalHint = "${10 - effective} more action(s) to Champion",
                effectiveScore = effective
            )
            effective >= 3 -> PullDemandMilestone(
                tierName = "Connector",
                progressFraction = effective / 5f,
                nextGoalHint = "${5 - effective} more action(s) to Advocate",
                effectiveScore = effective
            )
            else -> PullDemandMilestone(
                tierName = "Starter",
                progressFraction = (effective / 3f).coerceAtLeast(0.06f),
                nextGoalHint = "${(3 - effective).coerceAtLeast(1)} more action(s) to Connector",
                effectiveScore = effective
            )
        }
    }
}
