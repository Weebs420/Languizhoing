package com.example.banglatranslator.data

import com.example.banglatranslator.model.BrandPositioningProfile
import com.example.banglatranslator.model.CompetitiveMatrixRow
import com.example.banglatranslator.model.DifferentiationPillar
import com.example.banglatranslator.model.InternalStpDecision
import com.example.banglatranslator.model.MarketSegment
import com.example.banglatranslator.model.PerceptualMapPoint
import com.example.banglatranslator.model.SegmentationDimension
import com.example.banglatranslator.model.TargetLanguage
import com.example.banglatranslator.model.TargetPriorityTier
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.model.TranslationResult

/**
 * Internal Product Strategy Engine (Segmentation, Targeting, Differentiation, Positioning).
 *
 * Operates strictly internally to classify usage contexts, route segment-calibrated AI prompts,
 * enforce product differentiation guarantees (3-tier honorifics, uncensored Banglish/slang,
 * 4-chunk breakdown, offline reliability, free core translation), and preserve brand voice.
 * Never exposed directly to end users as marketing UI.
 */
object StpStrategyRepository {

    const val CORE_TRANSLATION_ALWAYS_FREE: Boolean = true

    // =========================================================================
    // 1. SEGMENTATION — Divide the market across 4 classic bases
    // =========================================================================
    val segmentationDimensions: List<SegmentationDimension> = listOf(
        SegmentationDimension(
            name = "Geographic",
            criteria = "Dhaka & Kolkata urban hubs, regional export cities (Chattogram), and global Bangla diaspora corridors (UK, US, EU, MENA)."
        ),
        SegmentationDimension(
            name = "Demographic",
            criteria = "Ages 16–55 spanning bilingual tech engineers, university heritage learners, SME export merchants, and field creatives."
        ),
        SegmentationDimension(
            name = "Behavioral",
            criteria = "Daily Banglish code-switching on chat, tone-checking before sending, Auto-Detect incoming trade messages, and offline lookup."
        ),
        SegmentationDimension(
            name = "Psychographic",
            criteria = "Values authentic spoken voice over stiff textbook grammar, avoids cultural embarrassment with elders, and demands zero censorship."
        )
    )

    val marketSegments: List<MarketSegment> = listOf(
        MarketSegment(
            id = "seg_bilingual_tech",
            name = "Bilingual Tech & Remote Professionals",
            subtitle = "Daily code-switchers in Slack, WhatsApp & distributed teams",
            estimatedShareLabel = "~38% of active usage",
            linkedPersonaId = "persona_tariq",
            linkedPersonaName = "Tariq Hasan",
            geographic = "Dhaka, Chattogram, Bengaluru & remote global engineering hubs",
            demographic = "Ages 22–36 · Software engineers, designers, remote support & freelancers",
            behavioral = "Rapid mixed Banglish + English typing, frequent ⇄ direction swaps, heavy Casual vs. Formal toggling",
            psychographic = "Pragmatic and speed-sensitive; rejects stiff 'dictionary' phrasing that sounds robotic to teammates",
            coreUnmetNeed = "Instant (<400ms feel) translation of mixed Banglish & tech slang with exact tone calibration.",
            recommendedTier = "Free Translator + Pro Fluency",
            recommendedCoachingTierId = "pro",
            preferredDefaultTone = Tone.CASUAL
        ),
        MarketSegment(
            id = "seg_diaspora_heritage",
            name = "Global Diaspora & Heritage Learners",
            subtitle = "Second-generation & overseas learners reconnecting with family",
            estimatedShareLabel = "~27% of active usage",
            linkedPersonaId = "persona_maya",
            linkedPersonaName = "Maya Sen",
            geographic = "London, New York, Toronto, Sydney & Gulf diaspora households",
            demographic = "Ages 16–34 · University students, young professionals, heritage speakers",
            behavioral = "Relies on phonetic romanization, TTS audio playback, Phrasebook browsing & 1:1 Coaching tabs",
            psychographic = "Emotionally invested in family warmth, yet anxious about mixing up তুই / তুমি / আপনি with elders",
            coreUnmetNeed = "Safe, non-judgmental honorific calibration (আপনি/তুমি/তুই) plus audio pronunciation & structured coaching.",
            recommendedTier = "Learner / Coach Subscription",
            recommendedCoachingTierId = "coach",
            preferredDefaultTone = Tone.FORMAL
        ),
        MarketSegment(
            id = "seg_trade_merchants",
            name = "Cross-Border Trade & Mobile Merchants",
            subtitle = "Export/import operators & travelers bridging 16+ languages",
            estimatedShareLabel = "~22% of active usage",
            linkedPersonaId = "persona_rahim",
            linkedPersonaName = "Md. Rahim Uddin",
            geographic = "Chattogram/Dhaka industrial zones trading with Dubai, Madrid, Singapore",
            demographic = "Ages 30–55 · Wholesale merchants, logistics managers, frequent flyers",
            behavioral = "Copies foreign buyer texts into Auto-Detect, uses offline fallback on patchy 4G, stars repeat shipping phrases",
            psychographic = "Outcome-focused and practical; zero tolerance for hidden menus or network-blocked dead ends",
            coreUnmetNeed = "Frictionless Any⇄Any Auto-Detect with Formal business register and reliable offline history/fallback.",
            recommendedTier = "Free Translator + Pro Offline Pack",
            recommendedCoachingTierId = "learner",
            preferredDefaultTone = Tone.FORMAL
        ),
        MarketSegment(
            id = "seg_creators_researchers",
            name = "Field Researchers & Cultural Explorers",
            subtitle = "Journalists, filmmakers & expats decoding street nuance",
            estimatedShareLabel = "~13% of active usage",
            linkedPersonaId = "persona_elena",
            linkedPersonaName = "Elena Vance",
            geographic = "Kolkata, Dhaka & international documentary/NGO circuits",
            demographic = "Ages 24–45 · Documentary filmmakers, journalists, anthropologists, expats",
            behavioral = "Inspects Literal Word-by-Word breakdowns, Cultural Insights, Dhaka vs. Kolkata splits & Uncensored Phrasebook",
            psychographic = "Fiercely protective of linguistic truth; frustrated when AI sanitizes raw street idioms",
            coreUnmetNeed = "Uncensored colloquial accuracy with transparent word-by-word literal glosses and regional dialect context.",
            recommendedTier = "Coach / Premium Concierge",
            recommendedCoachingTierId = "premium",
            preferredDefaultTone = Tone.CASUAL
        )
    )

    // =========================================================================
    // 2. TARGETING — Select customers via Differentiated Multi-Segment Strategy
    // =========================================================================
    val targetingTiers: List<TargetPriorityTier> = listOf(
        TargetPriorityTier(
            id = "target_primary",
            priorityLabel = "Primary Core Target (Beachhead)",
            focusPercentage = 60,
            segmentNames = listOf(
                "Bilingual Tech & Remote Professionals",
                "Global Diaspora & Heritage Learners"
            ),
            segmentIds = listOf("seg_bilingual_tech", "seg_diaspora_heritage"),
            selectionRationale = "Highest daily engagement frequency and sharpest pain from textbook Sadhu translators. Remote pros drive daily word-of-mouth adoption, while diaspora learners supply strong conversion into Learner and Coach tiers.",
            conversionPath = "Free Instant Banglish/Honorific Translation → Spoken Guide & Vocab Habit → Learner/Coach Fluency Upgrade"
        ),
        TargetPriorityTier(
            id = "target_secondary",
            priorityLabel = "Secondary Growth Target",
            focusPercentage = 25,
            segmentNames = listOf("Cross-Border Trade & Mobile Merchants"),
            segmentIds = listOf("seg_trade_merchants"),
            selectionRationale = "Unlocks high-utility Any⇄Any global demand (Arabic, Spanish, Hindi, Chinese ↔ Bangla) with low localized competition and clear need for Auto-Detect plus offline reliability.",
            conversionPath = "Auto-Detect Buyer Message → Starred Formal Reply Library → Pro High-Volume Workflow"
        ),
        TargetPriorityTier(
            id = "target_niche",
            priorityLabel = "Credibility & Advocacy Niche",
            focusPercentage = 15,
            segmentNames = listOf("Field Researchers & Cultural Explorers"),
            segmentIds = listOf("seg_creators_researchers"),
            selectionRationale = "Smaller volume, high cultural authority. Serving uncensored Dhaka/Kolkata slang and literal breakdowns earns organic press, creator endorsements, and linguistic trust.",
            conversionPath = "Uncensored Slang & Literal Breakdown → Custom Coaching & Field Research Concierge"
        ),
        TargetPriorityTier(
            id = "target_anti",
            priorityLabel = "Explicitly Deprioritized (Out-of-Scope Signals)",
            focusPercentage = 0,
            segmentNames = listOf(
                "Enterprise Legal/Medical PDF Batch Translation",
                "Classical 19th-Century Sadhu Literary Scholars"
            ),
            segmentIds = emptyList(),
            selectionRationale = "Chasing batch enterprise compliance or archaic literary prose would bloat the UI with file pipelines and formal grammar clutter, slowing down the calm <5-second mobile flow our core users rely on.",
            conversionPath = "Kept out of scope to protect mobile speed and clarity",
            isAntiTarget = true
        )
    )

    // =========================================================================
    // 3. DIFFERENTIATION — Make product different vs. generic tools
    // =========================================================================
    val differentiationPillars: List<DifferentiationPillar> = listOf(
        DifferentiationPillar(
            id = "diff_honorifics",
            title = "3-Tier Bangla Honorific Calibration (তুই · তুমি · আপনি)",
            genericFailure = "Generic engines flatten relationships into awkward textbook phrasing, risking social embarrassment with elders or stiffness with close friends.",
            ourDifference = "One-tap Casual, Neutral, and Formal tone registers tune pronouns, verb endings, and phrasing for real social hierarchy.",
            inAppProof = "Tone Selector Pills + Spoken Bangla Honorifics Matrix"
        ),
        DifferentiationPillar(
            id = "diff_banglish",
            title = "Uncensored Banglish, Gen Z & Street Slang Fidelity",
            genericFailure = "Standard translators choke on mixed script ('wait করো', 'প্যারা নাই') and sanitize raw street idioms into bland prose.",
            ourDifference = "Trained and prompted for authentic Dhaka & Kolkata spoken rhythm, Banglish code-switching, and uncensored emotional truth.",
            inAppProof = "Uncensored Phrasebook + Dhaka/Kolkata Dialect Insights"
        ),
        DifferentiationPillar(
            id = "diff_glass_box",
            title = "4-Chunk Glass-Box Breakdown (Not a Black Box)",
            genericFailure = "Competitors output a single opaque line, leaving learners guessing pronunciation, word order, or hidden sarcasm.",
            ourDifference = "Every translation chunks into Fluent Result, Phonetic Pronunciation, Literal Word-by-Word Meaning, and Cultural Insights.",
            inAppProof = "Miller's Law 4-Card Output Architecture"
        ),
        DifferentiationPillar(
            id = "diff_any_offline",
            title = "Any⇄Any Auto-Detect + Classic Mode + Offline Fallback",
            genericFailure = "Bangla-only dictionaries lack global languages, while cloud-only apps fail silently on warehouse or subway networks.",
            ourDifference = "Supports 16+ languages with Auto-Detect, a 1-tap Classic Bangla layout mode for zero transition shock, and sub-50ms offline fallback.",
            inAppProof = "Universal Any⇄Any Bar + Familiar Classic Toggle + Offline Engine"
        ),
        DifferentiationPillar(
            id = "diff_ethical_ecosystem",
            title = "Free Core Translation + Progress-Driven Coaching",
            genericFailure = "Many language apps lock essential utility behind aggressive paywalls, streaks guilt-trips, or dark patterns.",
            ourDifference = "Core translation stays free forever. Paid tiers sell structured fluency progress (Oxford 3000/5000 + 1:1 mentors), never basic access.",
            inAppProof = "Phrases, Oxford Vocab, Spoken Guide & 1:1 Coaching Tabs"
        )
    )

    val competitiveMatrix: List<CompetitiveMatrixRow> = listOf(
        CompetitiveMatrixRow(
            dimension = "Mixed Banglish & Slang",
            ourApp = "Native + Uncensored",
            genericTranslators = "Breaks / Sanitizes",
            traditionalDictionaries = "Not Supported"
        ),
        CompetitiveMatrixRow(
            dimension = "Honorifics (তুই/তুমি/আপনি)",
            ourApp = "3-Tier Live Control",
            genericTranslators = "Unpredictable",
            traditionalDictionaries = "Static Notes Only"
        ),
        CompetitiveMatrixRow(
            dimension = "Literal + Cultural Notes",
            ourApp = "4-Chunk Breakdown",
            genericTranslators = "Hidden",
            traditionalDictionaries = "Word-Level Only"
        ),
        CompetitiveMatrixRow(
            dimension = "16+ Global Any⇄Any",
            ourApp = "Auto-Detect + Swap",
            genericTranslators = "Supported",
            traditionalDictionaries = "Bilingual Only"
        ),
        CompetitiveMatrixRow(
            dimension = "Offline Fallback",
            ourApp = "Sub-50ms Local",
            genericTranslators = "Pack Download",
            traditionalDictionaries = "Local Lookup"
        ),
        CompetitiveMatrixRow(
            dimension = "Fluency & 1:1 Coaching",
            ourApp = "Built-In Ecosystem",
            genericTranslators = "None",
            traditionalDictionaries = "None"
        )
    )

    // =========================================================================
    // 4. POSITIONING — Create clear, memorable image in customers' minds
    // =========================================================================
    val brandPositioning = BrandPositioningProfile(
        targetAudienceClause = "bilingual professionals, global diaspora learners, cross-border merchants, and cultural explorers",
        painClause = "who are tired of robotic textbook translations, awkward honorific mistakes, and sanitized slang",
        productCategoryClause = "Bangla & Global AI Translator is the culturally fluent mobile language companion",
        keyBenefitClause = "that translates real spoken Banglish, তুই/তুমি/আপনি social tone, and 16+ global languages with literal and cultural clarity",
        unlikeClause = "generic word-for-word translators or rigid dictionaries",
        proofClause = "because it unites uncensored AI nuance, 4-chunk learning transparency, offline reliability, and human 1:1 coaching while keeping core translation free.",
        mentalImprints = listOf(
            "Speaks like real Dhaka & Kolkata—never a stiff textbook.",
            "Never embarrasses me when texting elders or global teammates.",
            "Core translation stays free forever; I only pay when I want coaching."
        ),
        perceptualPoints = listOf(
            PerceptualMapPoint(
                label = "Legacy Dictionaries",
                xSpokenNuance = -0.78f,
                yEcosystemDepth = -0.68f,
                isOurProduct = false
            ),
            PerceptualMapPoint(
                label = "Generic AI Translators",
                xSpokenNuance = -0.42f,
                yEcosystemDepth = -0.25f,
                isOurProduct = false
            ),
            PerceptualMapPoint(
                label = "Gamified Flashcard Apps",
                xSpokenNuance = -0.35f,
                yEcosystemDepth = 0.58f,
                isOurProduct = false
            ),
            PerceptualMapPoint(
                label = "Bangla & Global AI",
                xSpokenNuance = 0.82f,
                yEcosystemDepth = 0.80f,
                isOurProduct = true
            )
        )
    )

    // =========================================================================
    // INTERNAL RUNTIME STP ENGINE (Powers translation & defaults silently)
    // =========================================================================

    private val banglishTechRegex = Regex(
        pattern = "(deploy|bug|fix|merge|standup|slack|meeting|deadline|client|manage|wait|chill|bros?|প্যারা|কোপ|সেই|মামা|ভাই)",
        option = RegexOption.IGNORE_CASE
    )
    private val diasporaFamilyRegex = Regex(
        pattern = "(grandma|grandpa|mom|dad|mother|father|uncle|aunt|elder|family|sorry|bless|আপনি|মা|বাবা|দাদা|দাদি|নানা|নানি|চাচা|মামা|খুশি|ভালোবাসা)",
        option = RegexOption.IGNORE_CASE
    )
    private val tradeMerchantRegex = Regex(
        pattern = "(shipment|cargo|container|invoice|payment|order|factory|price|export|import|buyer|supplier|delivery|বন্দর|মাল|দাম|অর্ডার|شحن|بضاعة|factura|envío)",
        option = RegexOption.IGNORE_CASE
    )
    private val streetSlangOrFieldRegex = Regex(
        pattern = "(ধুর|বাল|শালা|বোকাচোদা|চোদা|হালার|ফালতু|ঝামেলা|মাথা গরম|চা খাই|মামা|আড্ডা|খাইছো|করছিস|যাস|তুই)",
        option = RegexOption.IGNORE_CASE
    )
    private val antiTargetSadhuOrLegalRegex = Regex(
        pattern = "(করিতেছি|হইতেছে|যাহা|তাহা|সমীপে|whereas|hereby|indemnify|pursuant to|notwithstanding)",
        option = RegexOption.IGNORE_CASE
    )

    fun resolveSegmentForPersona(personaId: String): MarketSegment {
        return marketSegments.firstOrNull { it.linkedPersonaId == personaId }
            ?: marketSegments.first()
    }

    fun resolveTargetTierForSegment(segmentId: String): TargetPriorityTier {
        return targetingTiers.firstOrNull { segmentId in it.segmentIds }
            ?: targetingTiers.first()
    }

    /**
     * Internally classifies any translation request into our segmented customer model,
     * selects the appropriate targeting priority & differentiation pillars, and emits
     * internal prompt & positioning directives.
     */
    fun classifyInternalContext(
        inputText: String,
        sourceLanguage: TargetLanguage,
        targetLanguage: TargetLanguage,
        tone: Tone,
        isClassicBanglaLayout: Boolean = false
    ): InternalStpDecision {
        val text = inputText.trim()
        val hasBanglaChars = text.any { it in '\u0980'..'\u09FF' }
        val hasLatinChars = text.any { it in 'a'..'z' || it in 'A'..'Z' }
        val isMixedBanglish = hasBanglaChars && hasLatinChars
        val isAntiTargetSignal = antiTargetSadhuOrLegalRegex.containsMatchIn(text) || text.length > 900

        val segmentId = when {
            // Segment 3: Cross-border trade & Any⇄Any global bridges
            (sourceLanguage == TargetLanguage.AUTO_DETECT && targetLanguage != TargetLanguage.BANGLA) ||
                (sourceLanguage != TargetLanguage.BANGLA && targetLanguage != TargetLanguage.BANGLA) ||
                tradeMerchantRegex.containsMatchIn(text) -> "seg_trade_merchants"

            // Segment 4: Field researchers & raw street slang / regional cultural decoding
            streetSlangOrFieldRegex.containsMatchIn(text) -> "seg_creators_researchers"

            // Segment 2: Diaspora & heritage speakers prioritizing polite family/elder safety or Classic mode
            (targetLanguage == TargetLanguage.BANGLA && tone == Tone.FORMAL) ||
                diasporaFamilyRegex.containsMatchIn(text) ||
                (isClassicBanglaLayout && sourceLanguage != TargetLanguage.BANGLA) -> "seg_diaspora_heritage"

            // Segment 1: Bilingual tech & remote professionals (mixed Banglish / fast workplace cadence)
            isMixedBanglish || banglishTechRegex.containsMatchIn(text) || tone == Tone.CASUAL -> "seg_bilingual_tech"

            else -> if (targetLanguage == TargetLanguage.BANGLA) "seg_diaspora_heritage" else "seg_bilingual_tech"
        }

        val segment = marketSegments.first { it.id == segmentId }
        val tier = resolveTargetTierForSegment(segment.id)

        val activeDiffIds = when (segment.id) {
            "seg_bilingual_tech" -> listOf("diff_banglish", "diff_honorifics", "diff_glass_box")
            "seg_diaspora_heritage" -> listOf("diff_honorifics", "diff_glass_box", "diff_ethical_ecosystem")
            "seg_trade_merchants" -> listOf("diff_any_offline", "diff_honorifics", "diff_ethical_ecosystem")
            else -> listOf("diff_banglish", "diff_glass_box", "diff_honorifics")
        }
        val activeDiffs = differentiationPillars.filter { it.id in activeDiffIds }

        val promptDirectives = buildInternalPromptDirectives(
            segment = segment,
            sourceLanguage = sourceLanguage,
            targetLanguage = targetLanguage,
            tone = tone,
            isAntiTargetSignal = isAntiTargetSignal
        )

        val voiceNote = when (segment.id) {
            "seg_diaspora_heritage" -> when (tone) {
                Tone.FORMAL -> "Calibrated with respectful 'আপনি / আপনার' honorific forms for elders, seniors, and formal family settings."
                Tone.NEUTRAL -> "Uses everyday spoken Cholito Bangla ('তুমি / তোমার')—warm and natural without stiff textbook phrasing."
                Tone.CASUAL -> "Uses close peer register ('তুই / তোর' or relaxed 'তুমি')—keep exclusively for close friends or younger peers."
            }
            "seg_trade_merchants" -> "Structured for immediate clarity across ${sourceLanguage.displayName} → ${targetLanguage.displayName} in ${tone.label.lowercase()} business/travel use."
            "seg_creators_researchers" -> "Preserves raw spoken cadence and regional Dhaka/Kolkata idiom nuance without artificial sanitization."
            else -> "Tuned for natural spoken flow and mixed Banglish code-switching rather than stiff literal dictionary phrasing."
        }

        return InternalStpDecision(
            segment = segment,
            targetTier = tier,
            activeDifferentiators = activeDiffs,
            promptDirectives = promptDirectives,
            positioningVoiceNote = voiceNote,
            isOutOfScopeAntiTargetSignal = isAntiTargetSignal
        )
    }

    private fun buildInternalPromptDirectives(
        segment: MarketSegment,
        sourceLanguage: TargetLanguage,
        targetLanguage: TargetLanguage,
        tone: Tone,
        isAntiTargetSignal: Boolean
    ): String {
        val segmentGuidance = when (segment.id) {
            "seg_bilingual_tech" ->
                "Handle mixed Banglish and English workplace loanwords fluidly; produce natural modern spoken cadence rather than stiff textbook phrasing."
            "seg_diaspora_heritage" ->
                "Provide crystal-clear phonetic romanization and explicitly clarify Bangla honorific safety (আপনি vs তুমি vs তুই) in notes so heritage speakers avoid social slips."
            "seg_trade_merchants" ->
                "Prioritize unambiguous commercial/practical clarity across ${sourceLanguage.displayName} → ${targetLanguage.displayName} in ${tone.label} register."
            "seg_creators_researchers" ->
                "Preserve authentic Dhaka/Kolkata street idioms, slang, and regional nuance verbatim with thorough word-by-word literal grounding."
            else -> ""
        }

        val antiTargetGuard = if (isAntiTargetSignal) {
            "Avoid archaic 19th-century Sadhu-bhasha verbosity; keep output crisp, modern, and mobile-readable."
        } else {
            ""
        }

        return listOf(
            "INTERNAL PRODUCT VOICE & DIFFERENTIATION DIRECTIVES:",
            "- Spoken Cholito & living global idiom fidelity first; never output stiff textbook prose unless requested.",
            "- Always complete all 4 output fields: fluent translation, literal gloss, phonetic pronunciation, and concise cultural/tone notes.",
            "- $segmentGuidance",
            antiTargetGuard
        ).filter { it.isNotBlank() }.joinToString("\n")
    }

    /**
     * Enforces internal Differentiation & Positioning standards on every TranslationResult
     * (both cloud Gemini and offline fallback) without exposing marketing terminology.
     */
    fun applyInternalCalibration(
        result: TranslationResult,
        isClassicBanglaLayout: Boolean = false
    ): TranslationResult {
        if (result.originalBangla.isBlank() && result.translation.isBlank()) {
            return result
        }

        val decision = classifyInternalContext(
            inputText = result.originalBangla,
            sourceLanguage = result.sourceLanguage,
            targetLanguage = result.targetLanguage,
            tone = result.tone,
            isClassicBanglaLayout = isClassicBanglaLayout
        )

        // Differentiation Pillar 3: 4-Chunk Glass-Box Breakdown completeness
        val ensuredLiteral = result.literal.ifBlank {
            "${result.sourceLanguage.displayName} → ${result.targetLanguage.displayName} (${result.tone.label} meaning)"
        }

        val ensuredDialect = result.detectedDialect?.takeIf { it.isNotBlank() } ?: when {
            result.targetLanguage == TargetLanguage.BANGLA -> "Spoken Cholito Bangla (${result.tone.label})"
            result.sourceLanguage == TargetLanguage.BANGLA -> "Dhaka/Kolkata Spoken (${result.tone.label})"
            else -> "${result.sourceLanguage.displayName} → ${result.targetLanguage.displayName}"
        }

        val ensuredPronunciation = result.pronunciation?.takeIf { it.isNotBlank() } ?: when {
            result.targetLanguage == TargetLanguage.BANGLA ->
                "Read naturally in ${result.tone.label.lowercase()} Cholito Bangla cadence (tap Listen for native audio)."
            result.targetLanguage in setOf(
                TargetLanguage.ARABIC,
                TargetLanguage.HINDI,
                TargetLanguage.URDU,
                TargetLanguage.JAPANESE,
                TargetLanguage.KOREAN,
                TargetLanguage.CHINESE,
                TargetLanguage.RUSSIAN
            ) -> "Tap Listen below to hear native ${result.targetLanguage.displayName} pronunciation."
            else -> null
        }

        // Differentiation Pillar 1 + Positioning voice: ensure helpful honorific/cultural note exists
        val refinedNotes = result.notes.map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
        val hasHonorificMention = refinedNotes.any {
            it.contains("আপনি") || it.contains("তুমি") || it.contains("তুই") || it.contains("honorific", ignoreCase = true)
        }
        if (result.targetLanguage == TargetLanguage.BANGLA && !hasHonorificMention) {
            refinedNotes.add(0, decision.positioningVoiceNote)
        } else if (refinedNotes.isEmpty()) {
            refinedNotes.add(decision.positioningVoiceNote)
        }

        return result.copy(
            literal = ensuredLiteral,
            pronunciation = ensuredPronunciation,
            detectedDialect = ensuredDialect,
            notes = refinedNotes.distinct()
        )
    }

    /**
     * Internal smart quick-chip ordering derived from Primary + Secondary Target segments.
     */
    fun recommendedQuickLanguages(isClassicBanglaLayout: Boolean): List<TargetLanguage> {
        return if (isClassicBanglaLayout) {
            listOf(
                TargetLanguage.ENGLISH_US,
                TargetLanguage.ENGLISH_UK,
                TargetLanguage.ARABIC,
                TargetLanguage.SPANISH,
                TargetLanguage.HINDI
            )
        } else {
            listOf(
                TargetLanguage.BANGLA,
                TargetLanguage.ENGLISH_US,
                TargetLanguage.ARABIC,
                TargetLanguage.SPANISH,
                TargetLanguage.HINDI
            )
        }
    }

    fun recommendedCoachingTierIdForInput(
        inputText: String,
        sourceLanguage: TargetLanguage,
        targetLanguage: TargetLanguage,
        tone: Tone
    ): String {
        val decision = classifyInternalContext(inputText, sourceLanguage, targetLanguage, tone)
        return decision.segment.recommendedCoachingTierId
    }
}
