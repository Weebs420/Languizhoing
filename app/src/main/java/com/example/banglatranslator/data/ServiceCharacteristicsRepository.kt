package com.example.banglatranslator.data

import android.content.Context
import android.content.SharedPreferences
import com.example.banglatranslator.model.CoachStandardPillar
import com.example.banglatranslator.model.FeedbackCategory
import com.example.banglatranslator.model.FeedbackQuickIssueTag
import com.example.banglatranslator.model.InternalEnablementStandard
import com.example.banglatranslator.model.SampleLessonLine
import com.example.banglatranslator.model.SampleLessonModule
import com.example.banglatranslator.model.ServiceCharacteristic
import com.example.banglatranslator.model.ServiceCharacteristicSpec
import com.example.banglatranslator.model.ServiceMarketingPillarSpec
import com.example.banglatranslator.model.ServiceMarketingType
import com.example.banglatranslator.model.SessionPrepBookingRecord
import com.example.banglatranslator.model.SharePreviewTemplate
import com.example.banglatranslator.model.TargetLanguage
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.model.TranslationConfidenceTier
import com.example.banglatranslator.model.TranslationReliabilityReport
import com.example.banglatranslator.model.TranslationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Internal Services Marketing I-I-V Calibration Engine:
 * Solves Intangibility, Inseparability, and Variability silently across
 * Coaching previews, 1:1 session co-creation, coach consistency standards,
 * and translation confidence reporting.
 *
 * Formal I-I-V terms remain strictly internal and never appear in user UI.
 */
object ServiceCharacteristicsRepository {

    private const val PREFS_NAME = "service_quality_prefs"
    private const val KEY_LAST_COACH_NAME = "last_prep_coach_name"
    private const val KEY_LAST_COACH_ID = "last_prep_coach_id"
    private const val KEY_LAST_GOAL = "last_prep_goal"
    private const val KEY_LAST_DIALECT = "last_prep_dialect"
    private const val KEY_LAST_CHECKS = "last_prep_checks"
    private const val KEY_LAST_NOTE = "last_prep_note"
    private const val KEY_REFERRAL_SHARE_COUNT = "referral_share_count"

    private var prefs: SharedPreferences? = null

    private val _lastSavedBooking = MutableStateFlow<SessionPrepBookingRecord?>(null)
    val lastSavedBooking: StateFlow<SessionPrepBookingRecord?> = _lastSavedBooking.asStateFlow()

    private val _referralShareCount = MutableStateFlow(0)
    val referralShareCount: StateFlow<Int> = _referralShareCount.asStateFlow()

    fun init(context: Context) {
        if (prefs == null) {
            val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs = sp
            _referralShareCount.value = sp.getInt(KEY_REFERRAL_SHARE_COUNT, 0)
            val savedCoach = sp.getString(KEY_LAST_COACH_NAME, null)
            if (!savedCoach.isNullOrBlank()) {
                _lastSavedBooking.value = SessionPrepBookingRecord(
                    coachId = sp.getInt(KEY_LAST_COACH_ID, 0),
                    coachName = savedCoach,
                    focusGoal = sp.getString(KEY_LAST_GOAL, sessionGoalOptions.first()) ?: sessionGoalOptions.first(),
                    dialectTrack = sp.getString(KEY_LAST_DIALECT, dialectTrackOptions.first()) ?: dialectTrackOptions.first(),
                    checkedPrepItems = sp.getStringSet(KEY_LAST_CHECKS, emptySet())?.toList().orEmpty(),
                    customNote = sp.getString(KEY_LAST_NOTE, "").orEmpty()
                )
            }
        }
    }

    fun recordAppShare(): Int {
        val updated = _referralShareCount.value + 1
        _referralShareCount.value = updated
        prefs?.edit()?.putInt(KEY_REFERRAL_SHARE_COUNT, updated)?.apply()
        return updated
    }

    fun saveSessionPrepBooking(record: SessionPrepBookingRecord) {
        _lastSavedBooking.value = record
        prefs?.edit()
            ?.putInt(KEY_LAST_COACH_ID, record.coachId)
            ?.putString(KEY_LAST_COACH_NAME, record.coachName)
            ?.putString(KEY_LAST_GOAL, record.focusGoal)
            ?.putString(KEY_LAST_DIALECT, record.dialectTrack)
            ?.putStringSet(KEY_LAST_CHECKS, record.checkedPrepItems.toSet())
            ?.putString(KEY_LAST_NOTE, record.customNote)
            ?.apply()
    }

    // =========================================================================
    // INTERNAL I-I-V SERVICE CHARACTERISTIC SPECIFICATIONS
    // =========================================================================
    val serviceSpecs: List<ServiceCharacteristicSpec> = listOf(
        ServiceCharacteristicSpec(
            characteristic = ServiceCharacteristic.INTANGIBILITY,
            appChallenge = "Language coaching, personalized curriculum paths, and fluency progress cannot be touched or physically inspected before subscribing.",
            customerAnxiety = "Shoppers hesitate to pay BDT 199-699/month or 1:1 fees when they cannot see what an actual lesson or feedback loop feels like.",
            mitigationWorkflows = listOf(
                "Interactive 2-Minute Sample Lesson Preview directly in Subscription Plans (real TTS audio, Apni/Tumi/Tui contrast & live comprehension check)",
                "4-Chunk Glass-Box Breakdown showing tangible linguistic proof on every free translation",
                "Visual monthly growth bars (A2->B1, Oxford retention, accuracy) in Mentors & Progress"
            ),
            internalGuardrail = "Always provide real interactive evidence before asking for subscription commitment."
        ),
        ServiceCharacteristicSpec(
            characteristic = ServiceCharacteristic.INSEPARABILITY,
            appChallenge = "Live 1:1 coaching and real-time Split Talk translation are produced and consumed simultaneously between learner, mentor, and AI.",
            customerAnxiety = "If the learner arrives unprepared or speaks unclearly without shared context, session quality drops immediately in real time.",
            mitigationWorkflows = listOf(
                "Live 1:1 Session Prep & Co-Creation Checklist inside mentor booking (Focus Goal, Dialect Track, Readiness steps & custom note)",
                "Dual-Mic Split Talk Turn View showing live speaker context side-by-side",
                "Persistent last-session prep briefing saved across app launches"
            ),
            internalGuardrail = "Capture clear shared learner context before live coaching begins so mentor and student co-create quality."
        ),
        ServiceCharacteristicSpec(
            characteristic = ServiceCharacteristic.VARIABILITY,
            appChallenge = "Output quality can vary by engine mode (Gemini AI online vs. Offline fallback), network stability, dialect (Dhaka vs. Kolkata), or individual coach style.",
            customerAnxiety = "Users lose trust if offline approximations look identical to AI cultural nuance, or if two mentors follow totally different teaching standards.",
            mitigationWorkflows = listOf(
                "Interactive Translation Confidence & Source Engine Clarity Badge + diagnostic sheet with 1-tap AI retry",
                "Coach Quality Standards & Dialect Consistency Rubric guaranteeing CEFR arc, dialect matrix & 24h written recap",
                "Silent prompt quality rubric standardized inside GeminiTranslationService"
            ),
            internalGuardrail = "Never disguise an offline estimate as full cultural AI; enforce one uniform platform standard across all coaches."
        )
    )

    // =========================================================================
    // INTANGIBILITY SAFEGUARD: INTERACTIVE SAMPLE LESSON PREVIEW
    // =========================================================================
    val sampleLessonModule = SampleLessonModule(
        id = "preview_workplace_register",
        title = "Polite vs. Casual Workplace Requests",
        subtitle = "Experience how coaching turns stiff translations into natural Dhaka & US phrasing",
        durationLabel = "2-min live preview",
        lines = listOf(
            SampleLessonLine(
                id = "line_apni",
                registerBadge = "Formal · আপনি (Manager / Elder)",
                speakerContext = "Asking a senior colleague to review a document politely",
                englishText = "Whenever you have a moment, could you please check this file?",
                banglaText = "আপনার একটু সময় হলে ফাইলটা কি দয়া করে দেখে দেবেন?",
                phonetic = "Apnar ektu shomoy hole file-ta ki doya kore dekhe deben?",
                insightNote = "Using 'আপনার' + 'দেখে দেবেন' shows respect without sounding overly stiff."
            ),
            SampleLessonLine(
                id = "line_tumi",
                registerBadge = "Neutral · তুমি (Peer / Teammate)",
                speakerContext = "Quick Slack or desk check-in with an equal coworker",
                englishText = "Hey, can you take a quick look at this file when you're free?",
                banglaText = "ফ্রি হলে ফাইলটা একটু দেখে দিও তো।",
                phonetic = "Free hole file-ta ektu dekhe dio to.",
                insightNote = "Natural Banglish hybrid ('Free hole') plus softener 'একটু' + 'তো' sounds effortlessly peer-friendly."
            ),
            SampleLessonLine(
                id = "line_tui",
                registerBadge = "Casual · তুই (Close Friend)",
                speakerContext = "Late-night coding or study sprint with a close friend",
                englishText = "Bro, check this file real quick before we submit.",
                banglaText = "দোস্ত, সাবমিট করার আগে ফাইলটা চট করে দেখে দে তো।",
                phonetic = "Dosto, submit korar age file-ta chot kore dekhe de to.",
                insightNote = "'চট করে' (real quick) + 'দেখে দে' matches close friendship cadence."
            )
        ),
        quizPrompt = "Quick Check: Which Bangla ending keeps a request warm with a peer teammate?",
        quizOptions = listOf(
            "দেখে দেবেন (Formal elder honorific)",
            "একটু দেখে দিও তো (Friendly peer register)",
            "দেখে দে (Very casual / close-friend only)"
        ),
        correctOptionIndex = 1,
        quizExplanation = "Spot on! 'একটু দেখে দিও তো' balances warmth and politeness between teammates—while 'দেখে দেবেন' fits seniors and 'দেখে দে' fits close friends.",
        recommendedTierId = "coach"
    )

    // =========================================================================
    // VARIABILITY SAFEGUARD: STANDARDIZED COACH QUALITY RUBRIC
    // =========================================================================
    val coachStandardPillars: List<CoachStandardPillar> = listOf(
        CoachStandardPillar(
            id = "std_cefr",
            title = "Unified CEFR Milestone Track",
            shortSummary = "Every coach follows the same A1-to-C2 speaking rubric.",
            verificationDetail = "Sessions always follow Warm-up -> Target Register Drill -> Real Roleplay -> Action Recap, eliminating random lesson drift across mentors."
        ),
        CoachStandardPillar(
            id = "std_dialect",
            title = "Verified Dialect & Register Matrix",
            shortSummary = "Clear Dhaka, Kolkata & US Workplace calibration.",
            verificationDetail = "Mentors explicitly label Formal (আপনি), Neutral (তুমি), and Casual (তুই) equivalents plus regional vocabulary differences so learners never get mixed guidance."
        ),
        CoachStandardPillar(
            id = "std_micro_notes",
            title = "Live Mistake-Tracking Sheet",
            shortSummary = "Pronunciation, filler words & grammar logged as you speak.",
            verificationDetail = "During every 50-minute session, your mentor logs recurring slips into a structured tracker rather than relying on vague verbal memory."
        ),
        CoachStandardPillar(
            id = "std_recap_sla",
            title = "24-Hour Written Action Recap",
            shortSummary = "3 custom phrases + next week's flashcard drill after every call.",
            verificationDetail = "Guarantees identical follow-through regardless of which mentor you book or what time zone you schedule in."
        )
    )

    // =========================================================================
    // INSEPARABILITY SAFEGUARD: 1:1 CO-CREATION PREP OPTIONS
    // =========================================================================
    val sessionGoalOptions: List<String> = listOf(
        "Everyday Speaking Fluency",
        "Workplace & Interview English",
        "Pronunciation & Cadence",
        "Bangla Honorifics & Idioms"
    )

    val dialectTrackOptions: List<String> = listOf(
        "Dhaka Natural + US English",
        "Kolkata Standard + Global",
        "Mixed Banglish Workplace"
    )

    val readinessChecklistItems: List<String> = listOf(
        "Bring 2 tricky real-life phrases from this week",
        "Verify microphone audio in a quiet spot",
        "Review recent Translator history before starting"
    )

    // =========================================================================
    // VARIABILITY CALIBRATION: RUNTIME ENGINE RELIABILITY & AI PROMPT RUBRIC
    // =========================================================================
    fun getStandardizedPromptRubric(): String {
        return "SERVICE QUALITY CONSISTENCY RUBRIC: Always populate all 6 JSON fields cleanly, state the exact honorific/dialect register (Apni/Tumi/Tui or regional flavor), keep pronunciation phonetics natural for a human reader, and provide 2 crisp cultural or grammatical notes."
    }

    fun evaluateTranslationReliability(
        result: TranslationResult,
        isExactOfflineDictionaryMatch: Boolean = false
    ): TranslationReliabilityReport {
        val targetPackSaved = result.targetLanguage == TargetLanguage.AUTO_DETECT ||
            OfflinePackRepository.isPackInstalled(result.targetLanguage)

        val resolvedVersion = result.engineVersion?.takeIf { it.isNotBlank() } ?: when {
            result.isGeminiPowered -> "gemini-3.8-flash"
            result.detectedDialect?.contains("Offline Pack", ignoreCase = true) == true -> "Offline Pack v2.1"
            result.detectedDialect?.contains("High-Clarity", ignoreCase = true) == true -> "Offline Urgent v2.0"
            isExactOfflineDictionaryMatch -> "Offline Dictionary v2.1"
            else -> "Local Heuristic v1.4"
        }

        return when {
            result.isGeminiPowered -> {
                val modelBaseScore = when {
                    resolvedVersion.contains("3.8", ignoreCase = true) -> 94
                    resolvedVersion.contains("2.5", ignoreCase = true) -> 90
                    resolvedVersion.contains("2.0", ignoreCase = true) -> 88
                    else -> 92
                }
                val hasNotesBonus = if (result.notes.isNotEmpty()) 2 else 0
                val hasLiteralBonus = if (result.literal.isNotBlank()) 2 else 0
                val score = (modelBaseScore + hasNotesBonus + hasLiteralBonus).coerceAtMost(98)

                val hasRichNotes = result.notes.isNotEmpty() && result.literal.isNotBlank()
                val coverage = buildString {
                    append("Tone: ${result.tone.label}")
                    result.detectedDialect?.let { append(" · $it") }
                    if (targetPackSaved) append(" · Offline pack ready")
                }
                TranslationReliabilityReport(
                    tier = TranslationConfidenceTier.HIGH_CULTURAL_AI,
                    reliabilityScore = score,
                    engineVersion = resolvedVersion,
                    badgeLabel = TranslationConfidenceTier.HIGH_CULTURAL_AI.badgeLabel,
                    summaryTitle = TranslationConfidenceTier.HIGH_CULTURAL_AI.summaryTitle,
                    explanation = if (hasRichNotes) {
                        "Translated by $resolvedVersion Cultural AI with idiom resolution, honorific calibration, literal breakdown, and spoken context notes."
                    } else {
                        "Translated by $resolvedVersion Cultural AI with natural phrasing and register calibration."
                    },
                    registerCoverageNote = coverage,
                    canRetryWithAi = false
                )
            }

            isExactOfflineDictionaryMatch ||
                resolvedVersion.contains("Offline Pack", ignoreCase = true) ||
                resolvedVersion.contains("Offline Urgent", ignoreCase = true) ||
                resolvedVersion.contains("Offline Dictionary", ignoreCase = true) ||
                result.detectedDialect?.contains("Offline Pack", ignoreCase = true) == true ||
                result.detectedDialect?.contains("High-Clarity", ignoreCase = true) == true -> {
                val score = when {
                    resolvedVersion.contains("Urgent", ignoreCase = true) -> 90
                    resolvedVersion.contains("Offline Pack", ignoreCase = true) -> 88
                    targetPackSaved -> 86
                    else -> 84
                }
                TranslationReliabilityReport(
                    tier = TranslationConfidenceTier.VERIFIED_OFFLINE_PACK,
                    reliabilityScore = score,
                    engineVersion = resolvedVersion,
                    badgeLabel = TranslationConfidenceTier.VERIFIED_OFFLINE_PACK.badgeLabel,
                    summaryTitle = TranslationConfidenceTier.VERIFIED_OFFLINE_PACK.summaryTitle,
                    explanation = "Matched directly against $resolvedVersion on-device curated phrase and phonetic records. Reliable offline; custom multi-sentence nuances improve when retried online with Cultural AI.",
                    registerCoverageNote = "Verified on-device match · Tap Re-run when online for deeper insights",
                    canRetryWithAi = true
                )
            }

            else -> {
                val isPlaceholder = result.translation.startsWith("[") && result.translation.contains("·")
                val score = when {
                    isPlaceholder -> 54
                    targetPackSaved -> 68
                    else -> 62
                }
                TranslationReliabilityReport(
                    tier = TranslationConfidenceTier.BASIC_OFFLINE_ESTIMATE,
                    reliabilityScore = score,
                    engineVersion = resolvedVersion,
                    badgeLabel = TranslationConfidenceTier.BASIC_OFFLINE_ESTIMATE.badgeLabel,
                    summaryTitle = TranslationConfidenceTier.BASIC_OFFLINE_ESTIMATE.summaryTitle,
                    explanation = "Network unavailable or AI quota/timeout fallback active, so $resolvedVersion generated an on-device estimate. Re-run when connected to restore full slang, honorific, and cultural precision.",
                    registerCoverageNote = if (targetPackSaved) {
                        "Target pack downloaded · Retry with AI for custom nuance"
                    } else {
                        "Tip: Download ${result.targetLanguage.displayName.substringBefore(" ")} Offline Pack for better travel reliability"
                    },
                    canRetryWithAi = true
                )
            }
        }
    }

    // =========================================================================
    // INTERNAL SERVICE MARKETING TRIANGLE SPECIFICATIONS
    // (EXTERNAL / INTERNAL / INTERACTIVE — NEVER EXPOSED AS JARGON IN UI)
    // =========================================================================
    val serviceMarketingSpecs: List<ServiceMarketingPillarSpec> = listOf(
        ServiceMarketingPillarSpec(
            type = ServiceMarketingType.EXTERNAL,
            focusGoal = "Attract new learners, travelers, and diaspora speakers by showing honest Bangla nuance upfront and enabling zero-friction word-of-mouth sharing.",
            bhashaTouchpoints = listOf(
                "Bhasha AI hero promise: Natural Bangla idioms, slang & global translation — core tools always free",
                "Invite & Share Preview sheet showcasing bilingual register contrast or user's own translation",
                "Try-before-you-buy 2-Minute Interactive Sample Lesson Preview in Coaching plans",
                "Transparent BDT & USD pricing comparison spectrum from Free to Executive & Team"
            ),
            qualityMetric = "Share conversion rate, Sample Lesson completion rate, and Free-to-Trial starts.",
            internalGuardrail = "Never exaggerate AI claims or lock core safety/translation tools behind surprises."
        ),
        ServiceMarketingPillarSpec(
            type = ServiceMarketingType.INTERNAL,
            focusGoal = "Train, align, and motivate 1:1 coaches, dialect curators, and AI prompt rubrics so every team touchpoint delivers consistent cultural warmth.",
            bhashaTouchpoints = listOf(
                "Unified CEFR A1-to-C2 Coaching Rubric enforced across every mentor booking",
                "Verified Dhaka, Kolkata & US Workplace Register Matrix (Apni / Tumi / Tui)",
                "Standardized Gemini cultural calibration prompt rubric inside GeminiTranslationService",
                "24-Hour Written Action Recap SLA & Live Mistake-Tracking Sheet standards"
            ),
            qualityMetric = "Mentor rubric adherence score, 24h recap SLA compliance, and dialect accuracy rate.",
            internalGuardrail = "Equip every human coach and AI model with explicit register, tone, and turnaround standards."
        ),
        ServiceMarketingPillarSpec(
            type = ServiceMarketingType.INTERACTIVE,
            focusGoal = "Turn every live translation, conversation turn, coaching session, and troubleshooting moment into responsive, empathetic two-way resolution.",
            bhashaTouchpoints = listOf(
                "Instant Feedback & Recovery Loop below every result (quick issue tags -> 1-tap tone switch, AI retry, or dialect pack jump)",
                "Unified Help & Support Center displaying live offline readiness, display comfort, and feedback count",
                "Live 1:1 Session Prep & Co-Creation Checklist shared between learner and mentor",
                "Dual-Mic Split Talk mode and Translation Reliability Confidence diagnostic dialog"
            ),
            qualityMetric = "Immediate recovery resolution rate after thumbs-down, support action completion, and session satisfaction.",
            internalGuardrail = "Every negative signal or low-signal fallback must offer an immediate one-tap recovery path."
        )
    )

    val internalEnablementStandards: List<InternalEnablementStandard> = listOf(
        InternalEnablementStandard(
            id = "enable_cefr_onboarding",
            roleTarget = "1:1 Language Mentors",
            trainingFocus = "Mandatory CEFR speaking calibration + Warm-up -> Register Drill -> Roleplay -> Recap structure.",
            motivationAndSla = "Structured mistake logs cut post-call prep time while guaranteeing 24-hour student recaps."
        ),
        InternalEnablementStandard(
            id = "enable_dialect_matrix",
            roleTarget = "Curriculum & Dialect Curators",
            trainingFocus = "Dhaka casual, Kolkata standard, Sylheti, Chattogram & US workplace nuance verification.",
            motivationAndSla = "Direct user feedback loops highlight recurring colloquial gaps for weekly pack updates."
        ),
        InternalEnablementStandard(
            id = "enable_ai_rubric",
            roleTarget = "Translation & AI Quality Pipeline",
            trainingFocus = "Standardized 6-field JSON rubric preserving Apni/Tumi/Tui registers and honest offline tags.",
            motivationAndSla = "Automatic fallback transparency prevents silent trust erosion when connectivity drops."
        )
    )

    val sharePreviewTemplates: List<SharePreviewTemplate> = listOf(
        SharePreviewTemplate(
            id = "share_workplace_register",
            badge = "SIGNATURE BANGLA NUANCE",
            title = "Polite Workplace vs. Friend Slang",
            banglaText = "আপনার একটু সময় হলে ফাইলটা দেখবেন?  vs  দোস্ত, চট করে ফাইলটা দেখে দে!",
            englishText = "Could you please review this file?  vs  Bro, check this file real quick!",
            culturalHighlight = "Shows exact honorific calibration (আপনি vs তুই) plus natural spoken phonetics — free on Bhasha AI."
        ),
        SharePreviewTemplate(
            id = "share_dhaka_chill",
            badge = "EVERYDAY DHAKA EXPRESSION",
            title = "Idioms & Street Expressions Translated Right",
            banglaText = "ভাই, আজকে অফিসে অনেক প্যারা গেছে। চিল করতে চাই।",
            englishText = "Bro, work was super stressful today. I just want to unwind.",
            culturalHighlight = "Captures real Bangla 'প্যারা' and 'চিল' meaning instead of robotic word-for-word output."
        )
    )

    val feedbackQuickIssueTags: List<FeedbackQuickIssueTag> = listOf(
        FeedbackQuickIssueTag(
            id = "issue_too_formal",
            label = "Too formal",
            suggestedActionLabel = "Switch to Casual & Re-run",
            targetTone = Tone.CASUAL,
            feedbackCategory = FeedbackCategory.SLANG_DIALECT,
            preFilledNote = "Output sounded overly formal; expected natural everyday phrasing."
        ),
        FeedbackQuickIssueTag(
            id = "issue_too_casual",
            label = "Too casual",
            suggestedActionLabel = "Switch to Formal (আপনি) & Re-run",
            targetTone = Tone.FORMAL,
            feedbackCategory = FeedbackCategory.TRANSLATION_QUALITY,
            preFilledNote = "Output needed polite/formal honorific tone."
        ),
        FeedbackQuickIssueTag(
            id = "issue_regional_dialect",
            label = "Regional dialect",
            suggestedActionLabel = "Check Regional Offline Packs",
            opensOfflinePacks = true,
            feedbackCategory = FeedbackCategory.SLANG_DIALECT,
            preFilledNote = "Regional Bangla phrasing (Dhaka/Sylheti/Chattogram/Kolkata) needs tuning."
        ),
        FeedbackQuickIssueTag(
            id = "issue_general_detail",
            label = "Missing context",
            suggestedActionLabel = "Send Detailed Note",
            feedbackCategory = FeedbackCategory.TRANSLATION_QUALITY,
            preFilledNote = "Context or idiom nuance was missed in this translation."
        )
    )
}
