package com.example.banglatranslator.data

import android.content.Context
import android.content.SharedPreferences
import com.example.banglatranslator.model.CoachingGoalOption
import com.example.banglatranslator.model.ConsumerClassSpec
import com.example.banglatranslator.model.ConsumerContextSignal
import com.example.banglatranslator.model.ConsumerProductClass
import com.example.banglatranslator.model.DailyShortcutEntry
import com.example.banglatranslator.model.DiscoveryTipTarget
import com.example.banglatranslator.model.PlanComparisonRow
import com.example.banglatranslator.model.ProactiveDiscoveryTip
import com.example.banglatranslator.model.ProductLevel
import com.example.banglatranslator.model.TargetLanguage
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.model.UrgentCategory
import com.example.banglatranslator.model.UrgentPhraseEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Internal Kotler Consumer Product Classification Engine:
 * Maps Convenience, Shopping, Specialty, Emergency, and Unsought buying/usage
 * habits into silent prompt calibration and clean, friendly user workflows.
 *
 * Keeps formal marketing taxonomy strictly internal while empowering real
 * everyday shortcuts, urgent cards, coaching comparisons, and proactive tips.
 */
object ConsumerClassificationRepository {

    private const val PREFS_NAME = "consumer_classification_prefs"
    private const val KEY_DISMISSED_TIPS = "dismissed_discovery_tips"

    private var prefs: SharedPreferences? = null

    private val _dismissedTipIds = MutableStateFlow<Set<String>>(emptySet())
    val dismissedTipIds: StateFlow<Set<String>> = _dismissedTipIds.asStateFlow()

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val saved = prefs?.getStringSet(KEY_DISMISSED_TIPS, emptySet()) ?: emptySet()
            _dismissedTipIds.value = saved.toSet()
        }
    }

    fun dismissTip(tipId: String) {
        val next = _dismissedTipIds.value + tipId
        _dismissedTipIds.value = next
        prefs?.edit()?.putStringSet(KEY_DISMISSED_TIPS, next)?.apply()
    }

    fun resetDismissedTips() {
        _dismissedTipIds.value = emptySet()
        prefs?.edit()?.remove(KEY_DISMISSED_TIPS)?.apply()
    }

    // =========================================================================
    // INTERNAL KOTLER 5-CLASS SPECIFICATIONS
    // =========================================================================
    val classificationSpecs: List<ConsumerClassSpec> = listOf(
        ConsumerClassSpec(
            productClass = ConsumerProductClass.CONVENIENCE,
            customerMindset = "Need an answer in 3 seconds during a ride, tea stall order, price check, or Slack ping without thinking about settings.",
            emotionalPosture = "Impatient, distracted, thumb-scrolling",
            mappedWorkflows = listOf(
                "One-tap Everyday Quick Shortcuts strip in Translator composer",
                "Recent languages row + Swap (⇄) output reuse",
                "Thumb-zone Translate CTA & Instant Offline Fallback"
            ),
            internalGuardrail = "Zero paywall and <=2 taps for any high-frequency daily translation.",
            linkedProductLevel = ProductLevel.EXPECTED_PRODUCT
        ),
        ConsumerClassSpec(
            productClass = ConsumerProductClass.SHOPPING,
            customerMindset = "Weighing Free vs. Learner vs. Coach vs. Pro plans—comparing features, regional BDT/USD value, and measurable outcomes before subscribing.",
            emotionalPosture = "Analytical, value-conscious, skeptical of dark patterns",
            mappedWorkflows = listOf(
                "Plan Comparison Matrix inside Coaching Pricing",
                "Goal Fit Finder matching user study goal to the right tier",
                "Transparent 'Free translation forever' guarantee"
            ),
            internalGuardrail = "Never coerce upgrades; show honest side-by-side plan differences.",
            linkedProductLevel = ProductLevel.AUGMENTED_PRODUCT
        ),
        ConsumerClassSpec(
            productClass = ConsumerProductClass.SPECIALTY,
            customerMindset = "Sought out specifically because generic translators fail on Banglish, আপনি/তুমি/তুই social hierarchy, Dhaka vs. Kolkata nuance, and uncensored slang.",
            emotionalPosture = "Culturally invested, fidelity-driven, high brand loyalty",
            mappedWorkflows = listOf(
                "3-Tier Bangla Honorific Calibration + 4-Chunk Glass-Box Breakdown",
                "Uncensored Gen Z / Street Slang Phrasebook + Spoken Grammar Guide",
                "Bespoke 1:1 Specialists in Coaching Mentors tab"
            ),
            internalGuardrail = "Never sanitize authentic street idioms or flatten honorific respect tiers.",
            linkedProductLevel = ProductLevel.AUGMENTED_PRODUCT
        ),
        ConsumerClassSpec(
            productClass = ConsumerProductClass.EMERGENCY,
            customerMindset = "Unexpected clinic visit, lost passport, food allergy warning, or stranded late-night transit in an unfamiliar place.",
            emotionalPosture = "High stress, urgent, needs oversized readable display & loud audio",
            mappedWorkflows = listOf(
                "Urgent Medical & Transit Phrase Sheet (Offline-ready)",
                "High-contrast Show Big Card screen display for showing across counters",
                "Silent urgent clarity calibration forcing polite Formal output"
            ),
            internalGuardrail = "Zero permissions friction; bilingual translation & TTS aid only (no deceptive calling claims).",
            linkedProductLevel = ProductLevel.CORE_BENEFIT
        ),
        ConsumerClassSpec(
            productClass = ConsumerProductClass.UNSOUGHT,
            customerMindset = "Didn't know they needed Offline Language Packs, SM-2 Flashcards, or Split Conversation until a real moment makes them essential.",
            emotionalPosture = "Unaware until triggered by friction (lost signal, repeat mistake, live chat)",
            mappedWorkflows = listOf(
                "Contextual Helpful Tool Tip banner after translation",
                "What's New & Roadmap capability explorer",
                "Persistent one-tap dismissal to respect user focus"
            ),
            internalGuardrail = "Show at most 1 relevant suggestion per translation; never block the primary translation result.",
            linkedProductLevel = ProductLevel.POTENTIAL_PRODUCT
        )
    )

    // =========================================================================
    // CONVENIENCE: 1-TAP DAILY SHORTCUTS
    // =========================================================================
    val dailyConvenienceShortcuts: List<DailyShortcutEntry> = listOf(
        DailyShortcutEntry(
            id = "conv_ride",
            label = "Ride / Drop-off",
            sourceText = "ভাই, আমাকে সামনের মোড়ে নামিয়ে দিয়েন।",
            sourceLang = TargetLanguage.BANGLA,
            targetLang = TargetLanguage.ENGLISH_US,
            tone = Tone.NEUTRAL
        ),
        DailyShortcutEntry(
            id = "conv_price",
            label = "Ask Price",
            sourceText = "দাম কত? একটু কম রাখা যাবে?",
            sourceLang = TargetLanguage.BANGLA,
            targetLang = TargetLanguage.ENGLISH_US,
            tone = Tone.NEUTRAL
        ),
        DailyShortcutEntry(
            id = "conv_food",
            label = "Tea & Food",
            sourceText = "এক কাপ দুধ চা আর একটু পানি দিন, প্লিজ।",
            sourceLang = TargetLanguage.BANGLA,
            targetLang = TargetLanguage.ENGLISH_US,
            tone = Tone.NEUTRAL
        ),
        DailyShortcutEntry(
            id = "conv_sync",
            label = "Team Wait",
            sourceText = "Wait করো, আমি ৫ মিনিটে call-এ join করছি।",
            sourceLang = TargetLanguage.BANGLA,
            targetLang = TargetLanguage.ENGLISH_US,
            tone = Tone.CASUAL
        ),
        DailyShortcutEntry(
            id = "conv_elder_greet",
            label = "Polite Check-in",
            sourceText = "How are you doing today? Did you eat properly?",
            sourceLang = TargetLanguage.ENGLISH_US,
            targetLang = TargetLanguage.BANGLA,
            tone = Tone.FORMAL
        ),
        DailyShortcutEntry(
            id = "conv_directions",
            label = "Where is…",
            sourceText = "Excuse me, where is the nearest train station?",
            sourceLang = TargetLanguage.ENGLISH_US,
            targetLang = TargetLanguage.BANGLA,
            tone = Tone.FORMAL
        )
    )

    // =========================================================================
    // EMERGENCY: URGENT MEDICAL, TRANSIT, DOCUMENTS & ALLERGY PHRASES
    // =========================================================================
    val urgentPhrases: List<UrgentPhraseEntry> = listOf(
        UrgentPhraseEntry(
            id = "urg_med_doctor",
            category = UrgentCategory.MEDICAL,
            englishPhrase = "I need a doctor or clinic urgently. Please help me.",
            banglaPhrase = "আমার জরুরি ভিত্তিতে ডাক্তার বা ক্লিনিক দরকার। দয়া করে সাহায্য করুন।",
            phonetic = "Amar joruri bhittite daktar ba clinic dorkar. Doya kore shahajjo korun.",
            contextNote = "Clear formal request for medical attention anywhere."
        ),
        UrgentPhraseEntry(
            id = "urg_med_pharmacy",
            category = UrgentCategory.MEDICAL,
            englishPhrase = "Where is the nearest pharmacy? I have severe pain.",
            banglaPhrase = "সবচেয়ে কাছের ফার্মেসি কোথায়? আমার খুব ব্যথা করছে।",
            phonetic = "Shobcheye kacher pharmacy kothay? Amar khub byatha korche.",
            contextNote = "Useful for sudden fever, stomach pain, or prescriptions."
        ),
        UrgentPhraseEntry(
            id = "urg_med_breath",
            category = UrgentCategory.MEDICAL,
            englishPhrase = "I feel dizzy and short of breath. Please get water and sit with me.",
            banglaPhrase = "আমার মাথা ঘুরছে এবং শ্বাস নিতে কষ্ট হচ্ছে। দয়া করে একটু পানি দিন।",
            phonetic = "Amar matha ghurche ebong shwash nite koshto hocche.",
            contextNote = "Immediate bystander communication during dizziness."
        ),
        UrgentPhraseEntry(
            id = "urg_transit_lost",
            category = UrgentCategory.TRANSIT,
            englishPhrase = "I am lost. Can you point me toward the main bus or train station?",
            banglaPhrase = "আমি পথ হারিয়ে ফেলেছি। দয়া করে মূল বাস বা ট্রেন স্টেশনের দিকটা দেখিয়ে দেবেন?",
            phonetic = "Ami poth hariye felechi. Doya kore mul station-er dikta dekhiye deben?",
            contextNote = "Works in stations, markets, and late-evening transit."
        ),
        UrgentPhraseEntry(
            id = "urg_transit_airport",
            category = UrgentCategory.TRANSIT,
            englishPhrase = "Please take me straight to the airport departure gate. My flight is soon.",
            banglaPhrase = "দয়া করে আমাকে সরাসরি বিমানবন্দরের ডিপার্চার গেটে নিয়ে যান। আমার ফ্লাইট শীঘ্রই।",
            phonetic = "Doya kore amake shorashori airport gate-e niye jan.",
            contextNote = "Driver clarity card for taxis and rideshares."
        ),
        UrgentPhraseEntry(
            id = "urg_transit_stop",
            category = UrgentCategory.TRANSIT,
            englishPhrase = "Please stop here right away and pull over safely.",
            banglaPhrase = "দয়া করে এখনই গাড়িটা নিরাপদ জায়গায় থামান।",
            phonetic = "Doya kore ekhoni gari-ta nirapod jaygay thaman.",
            contextNote = "Direct, unambiguous driver instruction."
        ),
        UrgentPhraseEntry(
            id = "urg_doc_passport",
            category = UrgentCategory.DOCUMENTS,
            englishPhrase = "My bag and passport are missing. Where is the nearest police desk or embassy help?",
            banglaPhrase = "আমার ব্যাগ আর পাসপোর্ট হারিয়ে গেছে। কাছের পুলিশ ডেস্ক বা দূতাবাসের সহায়তা কোথায় পাবো?",
            phonetic = "Amar bag ar passport hariye geche. Kacher police desk kothay pabo?",
            contextNote = "Show this card at airport, hotel, or tourist help desks."
        ),
        UrgentPhraseEntry(
            id = "urg_doc_phone_battery",
            category = UrgentCategory.DOCUMENTS,
            englishPhrase = "My mobile network is down. Can I message my family or write down a number?",
            banglaPhrase = "আমার ফোনে নেটওয়ার্ক নেই। পরিবারকে একটি জরুরি মেসেজ পাঠাতে সাহায্য করবেন?",
            phonetic = "Amar phone-e network nei. Poribarke ekti joruri message pathate parbo?",
            contextNote = "For asking a hotel reception or counter clerk politely."
        ),
        UrgentPhraseEntry(
            id = "urg_doc_card_blocked",
            category = UrgentCategory.DOCUMENTS,
            englishPhrase = "My bank card is not working. Do you accept cash or another payment method?",
            banglaPhrase = "আমার ব্যাংক কার্ড কাজ করছে না। আমি কি ক্যাশ বা অন্যভাবে পেমেন্ট করতে পারি?",
            phonetic = "Amar bank card kaj korche na. Cash ba onnobhabe payment kora jabe?",
            contextNote = "Helpful at pharmacies, clinics, or toll counters."
        ),
        UrgentPhraseEntry(
            id = "urg_allergy_nuts",
            category = UrgentCategory.ALLERGY,
            englishPhrase = "I have a severe food allergy to peanuts, shellfish, and sesame.",
            banglaPhrase = "আমার চিনাবাদাম, চিংড়ি/শেলফিশ এবং তিলে মারাত্মক এলার্জি আছে।",
            phonetic = "Amar chinabadam, chingri ebong til-e marattok allergy ache.",
            contextNote = "Critical dining warning before ordering."
        ),
        UrgentPhraseEntry(
            id = "urg_allergy_meds",
            category = UrgentCategory.ALLERGY,
            englishPhrase = "I am allergic to penicillin / aspirin. Please verify before giving medicine.",
            banglaPhrase = "পেনিসিলিন বা অ্যাসপিরিনে আমার এলার্জি আছে। ওষুধ দেওয়ার আগে দয়া করে যাচাই করুন।",
            phonetic = "Penicillin ba aspirin-e amar allergy ache. Oshudh dewar age jachai korun.",
            contextNote = "Essential at hospitals and pharmacies."
        )
    )

    // =========================================================================
    // SHOPPING: COACHING GOAL FINDER & PLAN COMPARISON MATRIX
    // =========================================================================
    val coachingGoals: List<CoachingGoalOption> = listOf(
        CoachingGoalOption(
            id = "goal_free_daily",
            label = "Daily Translation",
            subtitle = "Chat, travel & slang checks",
            recommendedTierId = "free",
            whyBestFit = "Free forever gives you unlimited Any⇄Any translation, 3-tier honorifics, offline packs, and basic vocabulary."
        ),
        CoachingGoalOption(
            id = "goal_student_pass",
            label = "7-Day Exam / Trip",
            subtitle = "Short pass, zero renewal",
            recommendedTierId = "student_pass",
            whyBestFit = "Student Pass unlocks focused speaking and vocab drills for 7 days at micro-pricing with no monthly lock-in."
        ),
        CoachingGoalOption(
            id = "goal_habit",
            label = "Daily Study Habit",
            subtitle = "Structured lessons & tracking",
            recommendedTierId = "learner",
            whyBestFit = "Learner adds personal paths and daily guided lessons without paying for live group coaching."
        ),
        CoachingGoalOption(
            id = "goal_confident_speaking",
            label = "Confident Speaking",
            subtitle = "Mentor feedback & group practice",
            recommendedTierId = "coach",
            whyBestFit = "Coach is the most popular value pick—combining structured modules with coach feedback and group speaking."
        ),
        CoachingGoalOption(
            id = "goal_career_sprint",
            label = "Workplace & Interviews",
            subtitle = "Tech banter & formal writing",
            recommendedTierId = "career_sprint",
            whyBestFit = "Career Sprint bridges Coach and Pro with dedicated mock interviews, client emails, and US/Bangla workplace nuance."
        ),
        CoachingGoalOption(
            id = "goal_career_pro",
            label = "Priority Mastery",
            subtitle = "Fast-track 1:1 reviews",
            recommendedTierId = "pro",
            whyBestFit = "Pro unlocks priority feedback and high-touch coaching for fast fluency milestones."
        ),
        CoachingGoalOption(
            id = "goal_executive_team",
            label = "Executive & Team",
            subtitle = "Shared glossaries & seats",
            recommendedTierId = "executive_team",
            whyBestFit = "Executive & Team stretches into a 5-seat bilingual workspace with custom glossaries and dedicated concierge coaching."
        )
    )

    val planComparisonRows: List<PlanComparisonRow> = listOf(
        PlanComparisonRow(
            feature = "Any⇄Any & Slang Translation",
            freeValue = "Unlimited",
            learnerValue = "Unlimited",
            coachValue = "Unlimited",
            proValue = "Unlimited",
            studentPassValue = "Unlimited",
            careerSprintValue = "Unlimited",
            premiumValue = "Unlimited",
            executiveTeamValue = "Unlimited"
        ),
        PlanComparisonRow(
            feature = "Offline Packs & Flashcards",
            freeValue = "Included",
            learnerValue = "Included",
            coachValue = "Included",
            proValue = "Included",
            studentPassValue = "Included",
            careerSprintValue = "Included",
            premiumValue = "Included",
            executiveTeamValue = "Team Sync"
        ),
        PlanComparisonRow(
            feature = "Guided Path & Drills",
            freeValue = "Basic",
            learnerValue = "Full Path",
            coachValue = "Full Path",
            proValue = "Custom",
            studentPassValue = "7-Day Burst",
            careerSprintValue = "Career Track",
            premiumValue = "1:1 Plan",
            executiveTeamValue = "Org Plan"
        ),
        PlanComparisonRow(
            feature = "Coach Feedback & Speaking",
            freeValue = "—",
            learnerValue = "Self-check",
            coachValue = "Group + Notes",
            proValue = "Priority 1:1",
            studentPassValue = "Self-check",
            careerSprintValue = "Mock Review",
            premiumValue = "Direct 1:1",
            executiveTeamValue = "Concierge"
        ),
        PlanComparisonRow(
            feature = "Workspace & Glossary Seats",
            freeValue = "1 user",
            learnerValue = "1 user",
            coachValue = "1 user",
            proValue = "1 user",
            studentPassValue = "1 user",
            careerSprintValue = "1 user",
            premiumValue = "1 user",
            executiveTeamValue = "5 seats"
        )
    )

    // =========================================================================
    // RUNTIME CLASSIFICATION & UNSOUGHT DISCOVERY ENGINE
    // =========================================================================
    private val emergencyRegex = Regex(
        pattern = "(emergency|urgent|ambulance|hospital|clinic|doctor|police|embassy|passport|stolen|lost|allergy|allergic|bleeding|pain|chest|medicine|pharmacy|accident|জরুরি|হাসপাতাল|ডাক্তার|পুলিশ|পাসপোর্ট|হারিয়ে|ব্যথা|এলার্জি|ওষুধ|অ্যাম্বুলেন্স|সাহায্য)",
        option = RegexOption.IGNORE_CASE
    )
    private val conversationalDialogueRegex = Regex(
        pattern = "(\\?|please|could you|how much|where is|can we|tell me|কোথায়|কত|পারবেন|বলুন|দাম|চল|যাবো)",
        option = RegexOption.IGNORE_CASE
    )
    private val honorificOrRegionalRegex = Regex(
        pattern = "(আপনি|তুমি|তুই|প্যারা|চিল|কোপ|ভাই|মামা|খুশি|দাদা|বৌদি|দোস্ত)",
        option = RegexOption.IGNORE_CASE
    )

    fun classifyConsumptionContext(
        inputText: String,
        sourceLanguage: TargetLanguage,
        targetLanguage: TargetLanguage,
        tone: Tone,
        isOfflineFallback: Boolean = false,
        dismissedIds: Set<String> = _dismissedTipIds.value
    ): ConsumerContextSignal {
        val text = inputText.trim()
        val isUrgent = emergencyRegex.containsMatchIn(text)
        val isMixedOrHonorific = honorificOrRegionalRegex.containsMatchIn(text)
        val isLongOrVocabRich = text.split(Regex("\\s+")).size >= 6 || text.length >= 42
        val targetPackInstalled = targetLanguage == TargetLanguage.AUTO_DETECT ||
            OfflinePackRepository.isPackInstalled(targetLanguage)

        val detectedClass = when {
            isUrgent -> ConsumerProductClass.EMERGENCY
            isMixedOrHonorific || tone == Tone.FORMAL -> ConsumerProductClass.SPECIALTY
            text.length <= 45 -> ConsumerProductClass.CONVENIENCE
            else -> ConsumerProductClass.SPECIALTY
        }

        val promptDirective = when (detectedClass) {
            ConsumerProductClass.EMERGENCY ->
                "CONSUMER CONTEXT DIRECTIVE (URGENT CLARITY): Keep translation calm, unambiguous, polite, and immediately actionable so any bystander, medic, or transit staff understands instantly."
            ConsumerProductClass.CONVENIENCE ->
                "CONSUMER CONTEXT DIRECTIVE (QUICK CONVENIENCE): Keep translation punchy, natural, and idiomatic for rapid daily conversation."
            ConsumerProductClass.SPECIALTY ->
                "CONSUMER CONTEXT DIRECTIVE (CULTURAL SPECIALTY): Showcase authentic spoken nuance, exact honorific register, and concise cultural/literal context."
            else -> ""
        }

        val tipCandidates = buildList {
            if (isUrgent) {
                add(
                    ProactiveDiscoveryTip(
                        id = "tip_urgent_phrases",
                        title = "Need quick medical or transit help?",
                        message = "Open Urgent Phrases for large-text counter cards and instant audio playback—even offline.",
                        actionLabel = "Open Urgent Cards",
                        target = DiscoveryTipTarget.URGENT_PHRASES,
                        originClass = ConsumerProductClass.EMERGENCY
                    )
                )
            }
            if (isOfflineFallback || !targetPackInstalled) {
                add(
                    ProactiveDiscoveryTip(
                        id = "tip_offline_packs",
                        title = "Save ${targetLanguage.displayName.substringBefore(" ")} for offline travel",
                        message = "Download the compact ${targetLanguage.displayName.substringBefore(" ")} pack once so key phrases work anywhere without signal.",
                        actionLabel = "Offline Packs",
                        target = DiscoveryTipTarget.OFFLINE_PACKS,
                        originClass = ConsumerProductClass.UNSOUGHT
                    )
                )
            }
            if (conversationalDialogueRegex.containsMatchIn(text)) {
                add(
                    ProactiveDiscoveryTip(
                        id = "tip_split_talk",
                        title = "Speaking face-to-face right now?",
                        message = "Switch to Split Talk for two-way live mic translation with optional 180° screen rotation.",
                        actionLabel = "Try Split Talk",
                        target = DiscoveryTipTarget.SPLIT_CONVERSATION,
                        originClass = ConsumerProductClass.UNSOUGHT
                    )
                )
            }
            if (isMixedOrHonorific) {
                add(
                    ProactiveDiscoveryTip(
                        id = "tip_grammar_guide",
                        title = "Explore তুই / তুমি / আপনি & Dhaka vs. Kolkata",
                        message = "Check the Spoken Grammar Guide to see when each honorific tier fits elders, friends, or colleagues.",
                        actionLabel = "Open Guide",
                        target = DiscoveryTipTarget.GRAMMAR_GUIDE,
                        originClass = ConsumerProductClass.UNSOUGHT
                    )
                )
            }
            if (isLongOrVocabRich) {
                add(
                    ProactiveDiscoveryTip(
                        id = "tip_vocab_flashcards",
                        title = "Remember key words with smart flashcards",
                        message = "Review Oxford 3000 & 5000 words with spaced-repetition flip cards inside the Vocab tab.",
                        actionLabel = "Study Flashcards",
                        target = DiscoveryTipTarget.VOCAB_FLASHCARDS,
                        originClass = ConsumerProductClass.UNSOUGHT
                    )
                )
            }
        }

        val chosenTip = tipCandidates.firstOrNull { it.id !in dismissedIds }

        val goalId = when (detectedClass) {
            ConsumerProductClass.CONVENIENCE, ConsumerProductClass.EMERGENCY -> "goal_free_daily"
            ConsumerProductClass.SPECIALTY -> if (tone == Tone.FORMAL) "goal_career_pro" else "goal_confident_speaking"
            else -> "goal_habit"
        }

        return ConsumerContextSignal(
            detectedClass = detectedClass,
            isUrgentContext = isUrgent,
            internalPromptDirective = promptDirective,
            suggestedDiscoveryTip = chosenTip,
            recommendedCoachingGoalId = goalId
        )
    }
}
