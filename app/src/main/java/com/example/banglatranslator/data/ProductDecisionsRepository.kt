package com.example.banglatranslator.data

import android.content.Context
import android.content.SharedPreferences
import com.example.banglatranslator.model.DisplayDensityMode
import com.example.banglatranslator.model.LabelingAuditRule
import com.example.banglatranslator.model.ProductDecisionPillar
import com.example.banglatranslator.model.ProductDecisionSpec
import com.example.banglatranslator.model.StarterKitBundle
import com.example.banglatranslator.model.StarterKitTarget
import com.example.banglatranslator.model.SupportActionTarget
import com.example.banglatranslator.model.SupportChecklistArticle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Internal Product & Service Decisions specification registry & persisted preference manager.
 * Powers Display Comfort (Compact vs Relaxed), Starter Kit packaging, UI labeling standards,
 * and the Unified Help & Support Center without surfacing marketing jargon.
 */
object ProductDecisionsRepository {
    private const val PREFS_NAME = "bhasha_product_decisions_prefs"
    private const val KEY_DISPLAY_DENSITY = "display_density_mode"

    private var prefs: SharedPreferences? = null

    private val _displayDensity = MutableStateFlow(DisplayDensityMode.RELAXED)
    val displayDensity: StateFlow<DisplayDensityMode> = _displayDensity.asStateFlow()

    val brandName: String = "Bhasha AI"
    val brandPositioning: String = "Your Personal AI Communication Coach"
    val brandTagline: String = "Understand More. Speak Naturally. Communicate Better."
    val brandPromise: String = "Understand language. Develop skills. Communicate independently."

    val productDecisionSpecs: List<ProductDecisionSpec> = listOf(
        ProductDecisionSpec(
            pillar = ProductDecisionPillar.ATTRIBUTES,
            strategicDecision = "Adaptive cultural translation accuracy paired with user-selectable Compact vs. Relaxed Display Comfort.",
            userBenefit = "Readable script clarity for extended study or high-density productivity on smaller screens.",
            implementationTouchpoints = listOf(
                "Persisted Compact/Relaxed density mode affecting card padding, section gaps & output type scale",
                "Display Comfort quick toggle and modal preference selector",
                "Offline pack fallback and tone calibration preserved across density states"
            ),
            qualityStandard = "Minimum 48.dp interactive touch targets preserved in both Compact and Relaxed layouts."
        ),
        ProductDecisionSpec(
            pillar = ProductDecisionPillar.BRANDING,
            strategicDecision = "Rebrand generic utility launcher label to 'Bhasha AI' with a unified speech-bubble & Bangla 'ব' emblem.",
            userBenefit = "Memorable, culturally grounded brand identity that stands out on home screens without truncation.",
            implementationTouchpoints = listOf(
                "Launcher label, AI Studio metadata name, and Gradle project name synced to 'Bhasha AI'",
                "Custom generated adaptive launcher icon (#0E716C solid teal + white/gold translation motif)",
                "Hero header brand mark paired with 'Your Personal AI Communication Coach' positioning and artwork"
            ),
            qualityStandard = "100% platform sync compliance, <= 30 char title, zero buzzwords or namespace breakage."
        ),
        ProductDecisionSpec(
            pillar = ProductDecisionPillar.PACKAGING,
            strategicDecision = "Bundle disparate workflows into one-tap Traveler Essential and Fluency Learner Starter Kits.",
            userBenefit = "Immediate onboarding into multi-tool workflows instead of hunting across 5 tabs.",
            implementationTouchpoints = listOf(
                "Traveler Kit: bundles Urgent SOS Phrases, Offline Language Packs, and Commute/Dining quick phrases",
                "Fluency Learner Kit: bundles SM-2 Flashcards, Spoken Grammar Guide, and Sample Lesson Preview",
                "Real-time offline readiness indicator shown directly on the Traveler Kit card"
            ),
            qualityStandard = "Every kit delivers one-tap launch into real functional sheets/tabs with zero dead-end links."
        ),
        ProductDecisionSpec(
            pillar = ProductDecisionPillar.LABELING,
            strategicDecision = "Standardize casing, honest engine source pills, numbered step headings, and TalkBack semantics.",
            userBenefit = "Eliminates ambiguous abbreviations, mixed-case buttons, and unclear AI vs. offline origin tags.",
            implementationTouchpoints = listOf(
                "Harmonized header pills ('Kits', 'Display', 'Help', 'SOS', 'Offline', 'History')",
                "Clear source & dialect pills ('Source: ...', 'Register: ...') on translation result cards",
                "Standardized engine clarity score badge ('98% · Gemini 3.8', 'Offline Pack v2.1', etc.)"
            ),
            qualityStandard = "Sentence-case action buttons, concise 1-2 word utility pills, descriptive contentDescriptions."
        ),
        ProductDecisionSpec(
            pillar = ProductDecisionPillar.SUPPORT_SERVICES,
            strategicDecision = "Consolidate disparate help entry points into a single Unified Help & Support Center sheet.",
            userBenefit = "Fast troubleshooting for offline readiness, audio/mic playback, workflow tours, and direct feedback.",
            implementationTouchpoints = listOf(
                "Live Offline Readiness Check showing installed pack count & Urgent SOS status",
                "Step-by-step Audio Pronunciation & Voice Dictation troubleshooting checklist",
                "One-tap access to Welcome Guide, Translation Quality Feedback dialog, and Privacy Promise"
            ),
            qualityStandard = "All support articles link directly to live in-app recovery tools and working feedback storage."
        )
    )

    val starterKits: List<StarterKitBundle> = listOf(
        StarterKitBundle(
            id = "traveler_kit",
            target = StarterKitTarget.TRAVELER_ESSENTIALS,
            badgeText = "TRAVEL & FIELD",
            title = "Traveler Essential Kit",
            subtitle = "Instant readiness for airports, hospitals, transit, and low-signal streets.",
            setupTimeLabel = "~1 min setup",
            includedItems = listOf(
                "Urgent Medical & Transit SOS Card (zero-network backup)",
                "Downloadable Offline Language Packs (auto fallback)",
                "One-tap Daily Commute, Rickshaw & Dining phrases"
            ),
            primaryActionLabel = "Open Offline Packs",
            secondaryActionLabel = "Open Urgent SOS"
        ),
        StarterKitBundle(
            id = "learner_kit",
            target = StarterKitTarget.FLUENCY_LEARNER,
            badgeText = "STUDY & FLUENCY",
            title = "Fluency Learner Kit",
            subtitle = "Structured practice combining real spoken Bangla, flashcards, and sample coaching.",
            setupTimeLabel = "3 min daily flow",
            includedItems = listOf(
                "SM-2 Spaced Repetition Oxford 3000 & 5000 Flashcards",
                "Interactive Spoken Grammar & Honorifics (Tui/Tumi/Apni)",
                "Try-Before-You-Buy Sample Lesson Preview"
            ),
            primaryActionLabel = "Launch Flashcards",
            secondaryActionLabel = "Open Spoken Guide"
        )
    )

    val labelingAuditRules: List<LabelingAuditRule> = listOf(
        LabelingAuditRule(
            surfaceArea = "App Identity & Header",
            previousPattern = "Generic 'Bangla Translator' utility title",
            standardizedLabel = "Bhasha AI · Your Personal AI Communication Coach",
            rationale = "Establishes distinctive brand recall while immediately clarifying scope."
        ),
        LabelingAuditRule(
            surfaceArea = "Header Utility Pills",
            previousPattern = "Long multi-word badges & scattered support links",
            standardizedLabel = "History, Urgent SOS, Offline, Kits, Display, Help",
            rationale = "Consistent 1-2 word labels prevent horizontal crowding while preserving >= 48.dp touch targets."
        ),
        LabelingAuditRule(
            surfaceArea = "Result Origin Tags",
            previousPattern = "ALL-CAPS 'FROM ...' and 'REGISTER: ...'",
            standardizedLabel = "Source: <Language> · Register: <Dialect>",
            rationale = "Title/Sentence case improves scannability alongside Bangla script."
        ),
        LabelingAuditRule(
            surfaceArea = "Engine Reliability Pill",
            previousPattern = "Generic AI/Offline icon only",
            standardizedLabel = "<Score>% · <Engine Version> (e.g., 98% · Gemini 3.8)",
            rationale = "Communicates exact translation confidence and source engine transparently."
        ),
        LabelingAuditRule(
            surfaceArea = "Coaching & Tab Labels",
            previousPattern = "Mixed 'Subscription Plans' vs 'Translate/Phrases/Vocab'",
            standardizedLabel = "Concise 1-2 word navigation labels + clear sentence-case CTAs",
            rationale = "Reduces visual noise and prevents ellipsis truncation on compact screens."
        )
    )

    val supportArticles: List<SupportChecklistArticle> = listOf(
        SupportChecklistArticle(
            id = "support_rules_regulations",
            categoryTag = "RULES & REGULATIONS · APPLICABLE LAWS",
            title = "App Rules & Regulations",
            summary = "Applicable governing statutes in Bangladesh: The Contract Act, 1872; Negotiable Instruments Act, 1881; Bangladesh Labour Act, 2006; and Sale of Goods Act, 1930.",
            steps = listOf(
                "Contract & Agency (Contract Act, 1872): Seven discharge methods (Secs. 56, 62–63) and agency capacity, authority & delegation (Secs. 182–194, 227–228).",
                "Negotiable Instruments (NI Act, 1881 · Secs. 4, 5, 6, 13): Statutory rules for promissory notes, bills of exchange, and cheques payable to order or bearer.",
                "Workplace Health & Hygiene (Bangladesh Labour Act, 2006 · Secs. 51–60): Minimum 9.5 m³ per worker (space > 4.25m excluded) and drinking water marked in Bengali.",
                "Sale of Goods (Sale of Goods Act, 1930 · Sec. 2(7)): Types of goods, Sale vs. Agreement to Sell, Condition vs. Warranty, and Caveat Emptor exceptions."
            ),
            actionLabel = "Acknowledge Rules & Regulations",
            actionTarget = SupportActionTarget.ACKNOWLEDGE_RULES_AND_REGULATIONS
        ),
        SupportChecklistArticle(
            id = "support_offline",
            categoryTag = "CONNECTIVITY & PACKS",
            title = "Offline Translation & Low-Signal Recovery",
            summary = "When mobile data drops, Bhasha AI automatically falls back to installed phrase packs and urgent cards.",
            steps = listOf(
                "Download at least the Bangla-English Core Pack before traveling.",
                "If a result shows 'Local Heuristic v1.4', tap it to retry with Gemini AI or install the full pack.",
                "Use Urgent SOS anytime for medical, police, transit, and document phrases."
            ),
            actionLabel = "Manage Offline Packs",
            actionTarget = SupportActionTarget.OPEN_OFFLINE_PACKS
        ),
        SupportChecklistArticle(
            id = "support_audio",
            categoryTag = "VOICE & AUDIO",
            title = "Voice Dictation & Pronunciation Audio Tips",
            summary = "Ensure clear speech capture and natural Bangla/English playback across devices.",
            steps = listOf(
                "Grant Microphone permission when prompted to dictate directly into the source box.",
                "Make sure device media volume is turned up and Google Speech Services is enabled for Bangla TTS.",
                "Use Converse mode for back-and-forth split-screen bilingual dialogue."
            ),
            actionLabel = "Open Urgent Voice Cards",
            actionTarget = SupportActionTarget.OPEN_URGENT_SOS
        ),
        SupportChecklistArticle(
            id = "support_comfort",
            categoryTag = "READABILITY",
            title = "Adjust Display Comfort & Script Sizing",
            summary = "Switch between Compact mode for dense productivity and Relaxed mode for larger Bangla script.",
            steps = listOf(
                "Choose Relaxed for generous card breathing room and larger 21sp translation output.",
                "Choose Compact to view language selection, input, and translated cards simultaneously."
            ),
            actionLabel = "Change Display Comfort",
            actionTarget = SupportActionTarget.OPEN_DISPLAY_DENSITY
        ),
        SupportChecklistArticle(
            id = "support_guide",
            categoryTag = "WORKFLOW TOUR",
            title = "3-Step Translation & Tab Tour",
            summary = "Learn how Auto-Detect, Uncensored Slang mapping, Phrasebook, and Flashcards work together.",
            steps = listOf(
                "Pick any source & target language (or leave Source on Auto-Detect).",
                "Choose Casual, Formal, or Raw/Street tone before tapping Translate.",
                "Star any useful translation to revisit it in History or practice it later."
            ),
            actionLabel = "Open Full App Guide",
            actionTarget = SupportActionTarget.OPEN_APP_GUIDE
        ),
        SupportChecklistArticle(
            id = "support_feedback",
            categoryTag = "QUALITY & PRIVACY",
            title = "Report a Dialect Nuance or Request Improvement",
            summary = "Core translation, slang mapping, and urgent offline cards are always free. Your feedback improves regional accuracy.",
            steps = listOf(
                "Tap thumbs-down on any result to apply an instant tone fix or send a dialect correction.",
                "History, starred translations, feedback notes, and display preferences are stored locally on your device."
            ),
            actionLabel = "Send Feedback Now",
            actionTarget = SupportActionTarget.OPEN_FEEDBACK
        ),
        SupportChecklistArticle(
            id = "support_share",
            categoryTag = "INVITE & SHARE",
            title = "Share Bhasha AI With Friends & Travelers",
            summary = "Send a real bilingual nuance preview card showing natural Bangla expressions and free core tools.",
            steps = listOf(
                "Choose between curated workplace/slang previews or your live active translation.",
                "Share directly to WhatsApp, Messages, or copy an invite message in one tap."
            ),
            actionLabel = "Open Share Preview",
            actionTarget = SupportActionTarget.OPEN_SHARE_INVITE
        )
    )

    fun init(context: Context) {
        if (prefs != null) return
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        val savedName = sp.getString(KEY_DISPLAY_DENSITY, DisplayDensityMode.RELAXED.name)
        val parsed = DisplayDensityMode.values().firstOrNull { it.name == savedName }
            ?: DisplayDensityMode.RELAXED
        _displayDensity.value = parsed
    }

    fun setDisplayDensity(mode: DisplayDensityMode) {
        _displayDensity.value = mode
        prefs?.edit()?.putString(KEY_DISPLAY_DENSITY, mode.name)?.apply()
    }

    fun toggleDisplayDensity() {
        val next = if (_displayDensity.value == DisplayDensityMode.RELAXED) {
            DisplayDensityMode.COMPACT
        } else {
            DisplayDensityMode.RELAXED
        }
        setDisplayDensity(next)
    }
}
