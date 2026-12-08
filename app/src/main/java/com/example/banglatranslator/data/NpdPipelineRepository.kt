package com.example.banglatranslator.data

import android.content.Context
import android.content.SharedPreferences
import com.example.banglatranslator.model.LabsPrototypePhrase
import com.example.banglatranslator.model.NpdBusinessCaseSpec
import com.example.banglatranslator.model.NpdScreeningCandidate
import com.example.banglatranslator.model.NpdScreeningDecision
import com.example.banglatranslator.model.NpdStage
import com.example.banglatranslator.model.NpdStageSpec
import com.example.banglatranslator.model.UserSubmittedIdea
import com.example.banglatranslator.model.WishlistConceptItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Internal 7-Stage New Product Development (NPD) Pipeline & Telemetry Manager.
 * Manages upcoming features and Phase-2 brand extension concepts across all 7 NPD stages
 * while powering zero-jargon Wishlist Voting and Early Access Labs previews for users.
 */
object NpdPipelineRepository {

    private const val PREFS_NAME = "bhasha_npd_labs_prefs"
    private const val KEY_VOTED_CONCEPTS = "voted_concept_ids"
    private const val KEY_CUSTOM_IDEAS_JSON = "custom_user_ideas_json"
    private const val KEY_BETA_LABS_ENABLED = "beta_labs_enabled"
    private const val KEY_LABS_FEEDBACK = "labs_concept_feedback"

    private var prefs: SharedPreferences? = null

    private val _votedConceptIds = MutableStateFlow<Set<String>>(emptySet())
    val votedConceptIds: StateFlow<Set<String>> = _votedConceptIds.asStateFlow()

    private val _customUserIdeas = MutableStateFlow<List<UserSubmittedIdea>>(emptyList())
    val customUserIdeas: StateFlow<List<UserSubmittedIdea>> = _customUserIdeas.asStateFlow()

    private val _betaLabsEnabled = MutableStateFlow(false)
    val betaLabsEnabled: StateFlow<Boolean> = _betaLabsEnabled.asStateFlow()

    private val _labsConceptUseful = MutableStateFlow<Boolean?>(null)
    val labsConceptUseful: StateFlow<Boolean?> = _labsConceptUseful.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp

        _votedConceptIds.value = sp.getStringSet(KEY_VOTED_CONCEPTS, emptySet())?.toSet() ?: emptySet()
        _betaLabsEnabled.value = sp.getBoolean(KEY_BETA_LABS_ENABLED, false)
        _labsConceptUseful.value = when (sp.getInt(KEY_LABS_FEEDBACK, -1)) {
            1 -> true
            0 -> false
            else -> null
        }

        val rawIdeas = sp.getString(KEY_CUSTOM_IDEAS_JSON, null)
        if (!rawIdeas.isNullOrBlank()) {
            try {
                val arr = JSONArray(rawIdeas)
                val parsed = mutableListOf<UserSubmittedIdea>()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    parsed.add(
                        UserSubmittedIdea(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            title = obj.optString("title", ""),
                            note = obj.optString("note", ""),
                            createdAtMs = obj.optLong("createdAtMs", System.currentTimeMillis())
                        )
                    )
                }
                _customUserIdeas.value = parsed.filter { it.title.isNotBlank() }
            } catch (_: Exception) {
                _customUserIdeas.value = emptyList()
            }
        }
    }

    fun toggleConceptVote(conceptId: String) {
        val current = _votedConceptIds.value
        val updated = if (conceptId in current) current - conceptId else current + conceptId
        _votedConceptIds.value = updated
        prefs?.edit()?.putStringSet(KEY_VOTED_CONCEPTS, updated)?.apply()
    }

    fun submitCustomIdea(title: String, note: String = "") {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) return
        val newItem = UserSubmittedIdea(
            id = UUID.randomUUID().toString(),
            title = cleanTitle,
            note = note.trim()
        )
        val updated = listOf(newItem) + _customUserIdeas.value
        _customUserIdeas.value = updated
        persistCustomIdeas(updated)
    }

    fun setBetaLabsEnabled(enabled: Boolean) {
        _betaLabsEnabled.value = enabled
        prefs?.edit()?.putBoolean(KEY_BETA_LABS_ENABLED, enabled)?.apply()
    }

    fun recordLabsFeedback(useful: Boolean) {
        _labsConceptUseful.value = useful
        prefs?.edit()?.putInt(KEY_LABS_FEEDBACK, if (useful) 1 else 0)?.apply()
    }

    private fun persistCustomIdeas(list: List<UserSubmittedIdea>) {
        try {
            val arr = JSONArray()
            list.forEach { idea ->
                arr.put(
                    JSONObject().apply {
                        put("id", idea.id)
                        put("title", idea.title)
                        put("note", idea.note)
                        put("createdAtMs", idea.createdAtMs)
                    }
                )
            }
            prefs?.edit()?.putString(KEY_CUSTOM_IDEAS_JSON, arr.toString())?.apply()
        } catch (_: Exception) {
        }
    }

    // =========================================================================
    // INTERNAL 7-STAGE NPD PIPELINE SPECIFICATIONS
    // =========================================================================
    val npdStageSpecs: List<NpdStageSpec> = listOf(
        NpdStageSpec(
            stage = NpdStage.IDEA_GENERATION,
            bhashaExecution = "Collect ideas from FeedbackRepository dialect notes, Coaching mentor logs, Support Center gaps, and in-app Wishlist submissions.",
            gateCriteria = "At least 10% recurring signal or clear underserved segment need (travelers, students, career pros, diaspora families).",
            deliverableOwner = "Community Wishlist + Dialect Feedback Funnel"
        ),
        NpdStageSpec(
            stage = NpdStage.IDEA_SCREENING,
            bhashaExecution = "Score every candidate against cultural accuracy, Play Store policy safety, offline feasibility, and brand consistency before coding.",
            gateCriteria = "Must reinforce Bhasha AI's core cultural language moat without fragmenting UX or creating duplicate apps.",
            deliverableOwner = "GO / HOLD / DROP Screening Scorecard"
        ),
        NpdStageSpec(
            stage = NpdStage.CONCEPT_TESTING,
            bhashaExecution = "Package surviving ideas into plain-language concept cards inside Wishlist Voting and 2-minute interactive previews.",
            gateCriteria = ">= 35% positive upvote / usefulness rating before committing engineering sprints.",
            deliverableOwner = "WishlistConceptItem Tallies & Sample Previews"
        ),
        NpdStageSpec(
            stage = NpdStage.BUSINESS_ANALYSIS,
            bhashaExecution = "Validate BDT & USD pricing tiers, projected paid conversion (3%-8%), Gemini token / mentor cost per user, and gross margin.",
            gateCriteria = ">= 65% software gross margin (or >= 35% mentor-led margin) with zero threat to always-free core translation.",
            deliverableOwner = "BDT/USD Unit Economics & Pricing Tier Fit"
        ),
        NpdStageSpec(
            stage = NpdStage.PRODUCT_DEVELOPMENT,
            bhashaExecution = "Build interactive Compose prototypes (e.g., Pronunciation & Cadence Lab with 0.72x slow TTS) gated cleanly behind Beta Labs opt-in.",
            gateCriteria = "Zero crashes, 48.dp touch targets, offline fallback safety, and Material 3 design consistency.",
            deliverableOwner = "Working Prototype Module + QA Checklist"
        ),
        NpdStageSpec(
            stage = NpdStage.TEST_MARKETING,
            bhashaExecution = "Expose prototypes inside Early Access Labs to opted-in users and track real audio plays + 'Useful vs Needs Polish' telemetry.",
            gateCriteria = ">= 75% 'Yes, Useful' prototype rating from early adopters before wide default visibility.",
            deliverableOwner = "Beta Labs Cohort Feedback & Readiness Gate"
        ),
        NpdStageSpec(
            stage = NpdStage.COMMERCIALIZATION,
            bhashaExecution = "Graduate validated features into Starter Kits, Header Utilities, Pricing comparison matrix, and Shareable Preview cards.",
            gateCriteria = "Full Help & Support article coverage, synced copy/accessibility labels, and positive retention lift.",
            deliverableOwner = "Full Release Rollout & Phase-2 Horizon Sync"
        )
    )

    val screeningCandidates: List<NpdScreeningCandidate> = listOf(
        NpdScreeningCandidate(
            id = "scr_pronunciation_lab",
            conceptName = "AI Pronunciation & Cadence Lab",
            decision = NpdScreeningDecision.GO,
            feasibilityAndBrandFit = "High feasibility (on-device TTS rate control + Gemini phonetics) | Core Bhasha AI synergy",
            rationale = "Directly solves spoken Bangla rhythm & English interview clarity gaps; now in Stage 5-6 Beta Labs prototype testing."
        ),
        NpdScreeningCandidate(
            id = "scr_trade_suite",
            conceptName = "Bhasha AI Trade & Export Document Suite",
            decision = NpdScreeningDecision.GO,
            feasibilityAndBrandFit = "Strong Phase-2 Brand Extension | Extends Document Studio + Executive & Team tier",
            rationale = "Captures high-value B2B invoice, supplier, and customs communication in Bangladesh export corridors."
        ),
        NpdScreeningCandidate(
            id = "scr_heritage_kids",
            conceptName = "Heritage Kids Bilingual Storybooks",
            decision = NpdScreeningDecision.HOLD,
            feasibilityAndBrandFit = "High diaspora appeal | Requires bespoke illustrated audio content pipeline",
            rationale = "Promising Phase-2 Brand Extension; queued in Wishlist voting to validate parent demand before full audio production."
        ),
        NpdScreeningCandidate(
            id = "scr_crypto_news",
            conceptName = "Generic Crypto & Stock News Bot",
            decision = NpdScreeningDecision.KILL,
            feasibilityAndBrandFit = "Low brand fit | High regulatory & financial-advice risk",
            rationale = "Unrelated to cultural language fluency; screened out to protect Bhasha AI trust and focus."
        ),
        NpdScreeningCandidate(
            id = "scr_teen_meme_app",
            conceptName = "Separate Standalone Teen Meme Translator App",
            decision = NpdScreeningDecision.KILL,
            feasibilityAndBrandFit = "Negative Multibrand fragmentation | Duplicates existing Slang engine",
            rationale = "Screened out because separate apps split Play reviews and engineering; handled better via Line Extension."
        )
    )

    val businessCases: List<NpdBusinessCaseSpec> = listOf(
        NpdBusinessCaseSpec(
            id = "biz_pronunciation_lab",
            initiativeName = "AI Pronunciation & Cadence Lab",
            targetTierOrBundle = "Learner (BDT 199) + Career Sprint (BDT 549)",
            pricingModel = "Bundled retention driver; free 2-phrase preview in Beta Labs, unlimited drills in paid plans.",
            costDrivers = "Minimal marginal cost (native Android TTS + lightweight phonetic rubric).",
            profitabilityOutlook = "Strong (>80% incremental margin); projected +12% Free-to-Learner trial lift."
        ),
        NpdBusinessCaseSpec(
            id = "biz_trade_suite",
            initiativeName = "Bhasha AI Trade & Export Document Suite",
            targetTierOrBundle = "Executive & Team Immersion (BDT 2,999+ / $39.99+)",
            pricingModel = "Seat-based monthly workspace add-on for export teams, factories, and NGOs.",
            costDrivers = "Higher Gemini long-document token usage + glossary QA verification.",
            profitabilityOutlook = "High ARPU (~68% net margin after token budget); low churn due to team lock-in."
        ),
        NpdBusinessCaseSpec(
            id = "biz_heritage_kids",
            initiativeName = "Heritage Kids Bilingual Storybooks",
            targetTierOrBundle = "Family Annual Pack / Phase-2 Add-on ($4.99/mo)",
            pricingModel = "Annual diaspora subscription once 24+ narrated cultural stories are cataloged.",
            costDrivers = "Upfront voice-actor narration & artwork amortized over 12 months.",
            profitabilityOutlook = "Break-even at ~450 annual families; gated by Wishlist demand threshold."
        )
    )

    val wishlistConcepts: List<WishlistConceptItem> = listOf(
        WishlistConceptItem(
            id = "wish_pronunciation_lab",
            badge = "IN EARLY LABS",
            title = "Pronunciation & Slow-Cadence Lab",
            summary = "Compare natural vs slow syllable-by-syllable Bangla and English playback for tricky workplace words.",
            baseVotes = 142
        ),
        WishlistConceptItem(
            id = "wish_trade_docs",
            badge = "WORK & TEAMS",
            title = "Trade & Export Document Glossary",
            summary = "Translate supplier emails, shipping invoices, and compliance notes with saved company terminology.",
            baseVotes = 98
        ),
        WishlistConceptItem(
            id = "wish_heritage_kids",
            badge = "FAMILY",
            title = "Heritage Kids Bilingual Storybooks",
            summary = "Audio-guided Bangla & English folktales with read-along phonetics for children growing up abroad.",
            baseVotes = 116
        ),
        WishlistConceptItem(
            id = "wish_voice_notes",
            badge = "CONVENIENCE",
            title = "Banglish Voice-Note Summarizer",
            summary = "Turn long mixed Bangla-English voice memos into clean bullet summaries and polite replies.",
            baseVotes = 127
        )
    )

    val labsPrototypePhrases: List<LabsPrototypePhrase> = listOf(
        LabsPrototypePhrase(
            id = "labs_polite",
            registerLabel = "Polite · আপনি (Workplace)",
            banglaText = "একটু সময় হলে আমাকে জানাবেন প্লিজ।",
            phoneticText = "Ek-tu sho-moy ho-le a-ma-ke ja-na-ben please.",
            englishText = "Please let me know whenever you have a moment.",
            cadenceTip = "Keep 'ja-na-ben' gentle and slightly rising at the end for warm respect."
        ),
        LabsPrototypePhrase(
            id = "labs_casual",
            registerLabel = "Casual · তুই (Close Friend)",
            banglaText = "দোস্ত, কাজটা শেষ হলে একটা নক দিস!",
            phoneticText = "Dos-to, kaj-ta shesh ho-le ek-ta knock dis!",
            englishText = "Bro, ping me once you wrap up the work!",
            cadenceTip = "Short punchy stress on 'kaj-ta' and friendly drop on 'knock dis'."
        )
    )
}
