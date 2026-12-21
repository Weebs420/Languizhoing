package com.example.banglatranslator.data

import android.content.Context
import android.content.SharedPreferences
import com.example.banglatranslator.model.BillingCycle
import com.example.banglatranslator.model.CoachProfile
import com.example.banglatranslator.model.CoachingTier
import com.example.banglatranslator.model.CurrencyRegion
import com.example.banglatranslator.model.LearningMetric
import com.example.banglatranslator.model.ResolvedTierPrice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.DecimalFormat
import kotlin.math.roundToInt

data class CoachingLanguageTrack(
    val id: String,
    val name: String,
    val nativeName: String,
    val flag: String,
    val frameworkBadge: String,
    val scriptNote: String,
    val focusSummary: String,
    val difficultyRank: Int,
    val difficultyScore: Int,
    val mainChallenge: String,
    val objectiveGoal: String,
    val demandLevel: String,
    val priceMultiplier: Double,
    val tierHighlights: Map<String, List<String>>,
    val progressMetrics: List<LearningMetric>,
    val starterPhrases: List<CoachingStarterPhrase>
) {
    fun multiplierLabel(): String {
        val percent = ((priceMultiplier - 1.0) * 100.0).roundToInt()
        return if (percent == 0) "Base rate" else "+$percent% (${String.format("%.2f", priceMultiplier)}×)"
    }
}

data class CoachingStarterPhrase(
    val id: String,
    val category: String,
    val nativeText: String,
    val pronunciation: String,
    val meaning: String,
    val tip: String
)

/**
 * Extensible multi-language coaching registry.
 * To add future languages (e.g., Korean, Arabic, Italian), append a new CoachingLanguageTrack entry to [languageTracks]
 * and add matching CoachProfile records to [multilingualCoaches].
 */
object MultiLanguageCoachingRepository {
    private const val PREFS_NAME = "multilang_coach_prefs"
    private const val KEY_SELECTED_LANG = "selected_coaching_language_id"
    private const val KEY_PRACTICED_PHRASES = "practiced_starter_phrases"
    private const val KEY_REQUESTED_LANGS = "requested_future_languages"

    private var prefs: SharedPreferences? = null

    val upcomingLanguageSuggestions: List<String> = listOf(
        "Korean (한국어)",
        "Arabic (العربية)",
        "Italian (Italiano)",
        "Hindi (हिन्दी)",
        "Turkish (Türkçe)",
        "Malay (Bahasa Melayu)"
    )

    val languageTracks: List<CoachingLanguageTrack> = listOf(
        CoachingLanguageTrack(
            id = "english",
            name = "English",
            nativeName = "English",
            flag = "🇺🇸",
            frameworkBadge = "CEFR",
            scriptNote = "American & global spoken registers",
            focusSummary = "Idioms, pronunciation cadence, and workplace fluency",
            difficultyRank = 1,
            difficultyScore = 3,
            mainChallenge = "Pronunciation, spelling, irregular grammar",
            objectiveGoal = "International business",
            demandLevel = "Very High",
            priceMultiplier = 1.00,
            tierHighlights = mapOf(
                "free" to listOf("Everyday English translation & basic vocab", "Simple pronunciation guides"),
                "student_pass" to listOf("7-day IELTS/spoken exam sprint drills", "Quick confidence checklists"),
                "learner" to listOf("Daily Oxford 3000 habit path", "Grammar & preposition feedback"),
                "coach" to listOf("Weekly group speaking circles", "Written error review by mentors"),
                "career_sprint" to listOf("US/UK mock interviews & email tone", "Tech team banter practice"),
                "pro" to listOf("Priority accent & stress coaching", "Custom reading & listening plan"),
                "premium" to listOf("Dedicated individual fluency roadmap", "High-touch speaking feedback"),
                "executive_team" to listOf("Shared company English glossary", "Leadership presentation rehearsals")
            ),
            progressMetrics = CoachingRepository.progressMetrics,
            starterPhrases = listOf(
                CoachingStarterPhrase("en_1", "Everyday", "No worries, take your time.", "no WUR-eez, tayk yur tyme", "Calm reassurance when someone is speaking or busy.", "Softer and friendlier than 'It is fine.'"),
                CoachingStarterPhrase("en_2", "Polite / Formal", "Could you walk me through that again?", "kood yoo wawk mee throo that uh-GEN", "Polite request for clarification.", "Ideal for meetings and interviews."),
                CoachingStarterPhrase("en_3", "Work / Travel", "Let's circle back after lunch.", "lets SUR-kul bak AF-ter lunch", "Let's revisit this topic later today.", "Common modern workplace idiom.")
            )
        ),
        CoachingLanguageTrack(
            id = "japanese",
            name = "Japanese",
            nativeName = "日本語",
            flag = "🇯🇵",
            frameworkBadge = "JLPT",
            scriptNote = "Hiragana, Katakana, Kanji & Romaji",
            focusSummary = "Keigo politeness levels, particles, and natural Tokyo cadence",
            difficultyRank = 7,
            difficultyScore = 9,
            mainChallenge = "Three writing systems, kanji, grammar",
            objectiveGoal = "Japan",
            demandLevel = "Very High",
            priceMultiplier = 1.50,
            tierHighlights = mapOf(
                "free" to listOf("Core Japanese phrase & Romaji breakdowns", "Starter Hiragana recognition cards"),
                "student_pass" to listOf("7-day JLPT N5/N4 & Japan travel kit", "Station, dining & convenience store scripts"),
                "learner" to listOf("Daily Kanji & particle (wa/ga/o) drills", "Step-by-step JLPT study pacing"),
                "coach" to listOf("Group roleplay: polite vs casual Japanese", "Pitch accent feedback from mentors"),
                "career_sprint" to listOf("Keigo emails & Japanese interview etiquette", "Office phrasing (otsukaresama, etc.)"),
                "pro" to listOf("Priority JLPT N3–N2 speaking reviews", "Reading news & workplace memos"),
                "premium" to listOf("Custom JLPT or relocation roadmap", "1:1 native nuance coaching"),
                "executive_team" to listOf("Client-facing Japanese business glossary", "Cross-border Japan team etiquette")
            ),
            progressMetrics = listOf(
                LearningMetric("Level Progression", "N5 → N4", "JLPT conversational track (44% complete)", 0.44f),
                LearningMetric("Kanji & Vocab", "180 Words", "Core Hiragana/Katakana + 65 Kanji retained", 0.36f),
                LearningMetric("Particle Accuracy", "38% Fewer Slips", "Distinguishing は (wa), が (ga), を (o) & に (ni)", 0.62f),
                LearningMetric("Polite Speech Flow", "72% Accuracy", "Desu/masu cadence & Keigo switching", 0.72f)
            ),
            starterPhrases = listOf(
                CoachingStarterPhrase("ja_1", "Everyday", "おはようございます", "Ohayō gozaimasu", "Good morning (polite).", "Drop 'gozaimasu' only with close friends."),
                CoachingStarterPhrase("ja_2", "Polite / Formal", "もう一度ゆっくりお願いします。", "Mō ichido yukkuri onegai shimasu.", "Please say that once more slowly.", "Super helpful in shops and transit."),
                CoachingStarterPhrase("ja_3", "Work / Travel", "お疲れ様です。", "Otsukaresama desu.", "Thank you for your hard work.", "Essential daily greeting among coworkers.")
            )
        ),
        CoachingLanguageTrack(
            id = "chinese",
            name = "Chinese",
            nativeName = "中文",
            flag = "🇨🇳",
            frameworkBadge = "HSK",
            scriptNote = "Simplified Hanzi + Pinyin tones",
            focusSummary = "4-tone precision, measure words, and everyday Mandarin flow",
            difficultyRank = 6,
            difficultyScore = 8,
            mainChallenge = "Tones, characters, pronunciation",
            objectiveGoal = "China",
            demandLevel = "High",
            priceMultiplier = 1.38,
            tierHighlights = mapOf(
                "free" to listOf("Mandarin translation with Pinyin tone marks", "Essential greeting & number cards"),
                "student_pass" to listOf("7-day HSK 1–2 & China travel survival pack", "Tone-pair listening warmups"),
                "learner" to listOf("Daily Hanzi recognition & tone drills", "Core measure word (个, 本, 杯) paths"),
                "coach" to listOf("Live group tone-check speaking circles", "Feedback on neutral & 3rd tone sandhi"),
                "career_sprint" to listOf("Sourcing, trade & office Mandarin drills", "WeChat-style concise business replies"),
                "pro" to listOf("Priority HSK 3–4 conversation reviews", "Pronunciation coaching for retroflex sounds"),
                "premium" to listOf("Personalized HSK or business Mandarin plan", "High-touch speaking accountability"),
                "executive_team" to listOf("Shared supply-chain & partner glossary", "Business dining & negotiation etiquette")
            ),
            progressMetrics = listOf(
                LearningMetric("Level Progression", "HSK 1 → 2", "Mandarin core track (50% complete)", 0.50f),
                LearningMetric("Hanzi & Vocab", "210 Words", "High-frequency words with Pinyin tones", 0.42f),
                LearningMetric("Tone Accuracy", "34% Fewer Slips", "1st–4th tone distinction & tone pairs", 0.66f),
                LearningMetric("Spoken Fluency", "70% Accuracy", "Natural sentence rhythm & measure words", 0.70f)
            ),
            starterPhrases = listOf(
                CoachingStarterPhrase("zh_1", "Everyday", "没关系，慢慢来。", "Méi guānxi, mànmàn lái.", "No problem, take your time.", "Warm and reassuring in daily chat."),
                CoachingStarterPhrase("zh_2", "Polite / Formal", "请问，可以再说一遍吗？", "Qǐngwèn, kěyǐ zài shuō yíbiàn ma?", "Excuse me, could you repeat that?", "'Qǐngwèn' politely gets someone's attention."),
                CoachingStarterPhrase("zh_3", "Work / Travel", "麻烦您帮我一下。", "Máfan nín bāng wǒ yíxià.", "Sorry to trouble you—could you help me?", "Uses polite 'nín' for elders or staff.")
            )
        ),
        CoachingLanguageTrack(
            id = "french",
            name = "French",
            nativeName = "Français",
            flag = "🇫🇷",
            frameworkBadge = "DELF",
            scriptNote = "Tu vs Vous registers & liaison cues",
            focusSummary = "Nasal vowels, polite Parisian flow, and real spoken contractions",
            difficultyRank = 4,
            difficultyScore = 6,
            mainChallenge = "Pronunciation, silent letters, grammar",
            objectiveGoal = "France",
            demandLevel = "Moderate",
            priceMultiplier = 1.18,
            tierHighlights = mapOf(
                "free" to listOf("French translation & polite tu/vous clues", "Core travel & café vocab"),
                "student_pass" to listOf("7-day DELF A1/A2 or Paris trip sprint", "Essential polite greetings & directions"),
                "learner" to listOf("Daily gender (le/la) & verb conjugation path", "Listening drills for silent letters"),
                "coach" to listOf("Group conversation with liaison coaching", "Mentor review of spoken pronunciation"),
                "career_sprint" to listOf("Formal French emails & interview openers", "Workplace meetings & soft politeness"),
                "pro" to listOf("Priority DELF B1–B2 speaking feedback", "Subjunctive & natural idioms coaching"),
                "premium" to listOf("Individual DELF or study-abroad roadmap", "Tailored comprehension drills"),
                "executive_team" to listOf("Shared French client & diplomatic glossary", "Executive presentation polishing")
            ),
            progressMetrics = listOf(
                LearningMetric("Level Progression", "A1 → A2", "DELF spoken track (58% complete)", 0.58f),
                LearningMetric("Vocabulary Growth", "265 Words", "Daily verbs, café & travel expressions", 0.53f),
                LearningMetric("Grammar Accuracy", "40% Fewer Slips", "Gender agreement (le/la) & tu/vous", 0.64f),
                LearningMetric("Pronunciation Flow", "78% Accuracy", "Liaison, silent endings & nasal vowels", 0.78f)
            ),
            starterPhrases = listOf(
                CoachingStarterPhrase("fr_1", "Everyday", "Pas de souci, prends ton temps.", "pah duh soo-see, prahn tohn tahn", "No worries, take your time.", "Friendly informal tone using 'tu'."),
                CoachingStarterPhrase("fr_2", "Polite / Formal", "Excusez-moi, pouvez-vous répéter ?", "eks-koo-zay mwah, poo-vay voo ray-pay-tay", "Excuse me, could you repeat that?", "Always open with 'Bonjour' first in France."),
                CoachingStarterPhrase("fr_3", "Work / Travel", "On se tient au courant.", "ohn suh tyahn oh koo-rahn", "We'll keep each other posted.", "Widely used in casual and office French.")
            )
        ),
        CoachingLanguageTrack(
            id = "spanish",
            name = "Spanish",
            nativeName = "Español",
            flag = "🇪🇸",
            frameworkBadge = "DELE",
            scriptNote = "Tú / Usted & LatAm / Spain usage",
            focusSummary = "Conversational speed, ser vs estar, and natural regional phrasing",
            difficultyRank = 2,
            difficultyScore = 4,
            mainChallenge = "Verb conjugation, gender, fast speech",
            objectiveGoal = "Spain / Latin America",
            demandLevel = "Moderate",
            priceMultiplier = 1.05,
            tierHighlights = mapOf(
                "free" to listOf("Spanish translation with tú/usted guidance", "Everyday travel & greeting phrases"),
                "student_pass" to listOf("7-day DELE starter or trip readiness pass", "Restaurant, transit & hotel roleplays"),
                "learner" to listOf("Daily verb tense & ser/estar habit track", "Listening comprehension at natural speed"),
                "coach" to listOf("Live Spanish conversation circles", "Mentor feedback on past tenses & gender"),
                "career_sprint" to listOf("Customer service & global team Spanish", "Professional emails & scheduling drills"),
                "pro" to listOf("Priority DELE B1–B2 speaking coaching", "LatAm vs Spain accent & slang nuance"),
                "premium" to listOf("Custom fluency & relocation roadmap", "Deep conversational confidence sessions"),
                "executive_team" to listOf("Shared bilingual team glossary (ES/EN)", "Regional market communication prep")
            ),
            progressMetrics = listOf(
                LearningMetric("Level Progression", "A2 → B1", "DELE conversational track (64% complete)", 0.64f),
                LearningMetric("Vocabulary Growth", "310 Words", "Core verbs & everyday phrases retained", 0.62f),
                LearningMetric("Tense Accuracy", "44% Fewer Slips", "Ser vs estar & preterite vs imperfect", 0.71f),
                LearningMetric("Speaking Rhythm", "82% Accuracy", "Natural stress, vowels & rapid listening", 0.82f)
            ),
            starterPhrases = listOf(
                CoachingStarterPhrase("es_1", "Everyday", "No pasa nada, con calma.", "noh PAH-sah NAH-dah, kohn KAHL-mah", "No worries, take it easy.", "Natural across Spain and Latin America."),
                CoachingStarterPhrase("es_2", "Polite / Formal", "Disculpe, ¿puede repetir más despacio?", "dees-KOOL-peh, PWEH-deh reh-peh-TEER mahs des-PAH-syoh", "Excuse me, could you repeat more slowly?", "Uses respectful 'usted' form."),
                CoachingStarterPhrase("es_3", "Work / Travel", "Lo revisamos en un momento.", "loh reh-bee-SAH-mohs ehn oon moh-MEHN-toh", "We'll check it in a moment.", "Handy polite line for clients and travel.")
            )
        ),
        CoachingLanguageTrack(
            id = "portuguese",
            name = "Portuguese",
            nativeName = "Português",
            flag = "🇧🇷",
            frameworkBadge = "CELPE-Bras",
            scriptNote = "Brazilian & European Portuguese cues",
            focusSummary = "Nasal rhythm, você/tu registers, and warm conversational flow",
            difficultyRank = 3,
            difficultyScore = 5,
            mainChallenge = "Pronunciation, nasal sounds, verb forms",
            objectiveGoal = "Portugal / Brazil",
            demandLevel = "Growing",
            priceMultiplier = 1.10,
            tierHighlights = mapOf(
                "free" to listOf("Portuguese translation & pronunciation tips", "Core travel & daily conversation vocab"),
                "student_pass" to listOf("7-day Brazil/Portugal trip & speaking pass", "Practical airport, food & hotel dialogues"),
                "learner" to listOf("Daily nasal vowel & verb pattern drills", "BR vs PT vocabulary awareness"),
                "coach" to listOf("Interactive speaking circles with mentors", "Feedback on warm intonation & rhythm"),
                "career_sprint" to listOf("Business emails & remote-team Portuguese", "Client check-ins & meeting openers"),
                "pro" to listOf("Priority CELPE-Bras / CAPLE feedback", "Slang, diminutives & rapid speech nuance"),
                "premium" to listOf("Individual fluency or relocation plan", "Tailored spoken listening immersion"),
                "executive_team" to listOf("Shared Lusophone partner glossary", "Cross-market presentation rehearsals")
            ),
            progressMetrics = listOf(
                LearningMetric("Level Progression", "A1 → A2", "CELPE-Bras speaking track (47% complete)", 0.47f),
                LearningMetric("Vocabulary Growth", "220 Words", "Core daily words & BR/PT pairs retained", 0.44f),
                LearningMetric("Register Accuracy", "36% Fewer Slips", "Você vs tu & gender/plural endings", 0.61f),
                LearningMetric("Pronunciation Flow", "74% Accuracy", "Nasal diphthongs (ão, õe) & melody", 0.74f)
            ),
            starterPhrases = listOf(
                CoachingStarterPhrase("pt_1", "Everyday", "Tudo bem, sem pressa.", "TOO-doo bayng, sayng PREH-sah", "It's all good, no rush.", "Very natural in Brazil and Portugal."),
                CoachingStarterPhrase("pt_2", "Polite / Formal", "Com licença, pode repetir devagar?", "kohng lee-SEHN-sah, POH-jee heh-peh-CHEER jeh-vah-GAR", "Excuse me, can you repeat slowly?", "Brazilian pronunciation shown above."),
                CoachingStarterPhrase("pt_3", "Work / Travel", "Combinado, falamos depois.", "kohng-bee-NAH-doo, fah-LAH-moos deh-POYS", "Sounds good, we'll talk later.", "Classic everyday confirmation word: 'Combinado!'")
            )
        ),
        CoachingLanguageTrack(
            id = "german",
            name = "German",
            nativeName = "Deutsch",
            flag = "🇩🇪",
            frameworkBadge = "Goethe",
            scriptNote = "Der/Die/Das articles & Du/Sie politeness",
            focusSummary = "Word order, cases (Nom/Akk/Dat), and crisp workplace clarity",
            difficultyRank = 5,
            difficultyScore = 7,
            mainChallenge = "Cases, grammatical gender, word order",
            objectiveGoal = "Germany",
            demandLevel = "High",
            priceMultiplier = 1.30,
            tierHighlights = mapOf(
                "free" to listOf("German translation with article hints", "Core daily phrases & numbers"),
                "student_pass" to listOf("7-day Goethe A1/A2 or Germany arrival pack", "Housing, transit & clinic essentials"),
                "learner" to listOf("Daily der/die/das & verb-second drills", "Structured Goethe vocabulary progression"),
                "coach" to listOf("Group speaking: du vs Sie practice", "Case & word-order mentor corrections"),
                "career_sprint" to listOf("German CV, interviews & formal emails", "Engineering & study-in-Germany prep"),
                "pro" to listOf("Priority Goethe B1–B2 exam feedback", "Separable verbs & compound noun fluency"),
                "premium" to listOf("Custom study-abroad or career roadmap", "High-touch writing & speaking review"),
                "executive_team" to listOf("Shared DACH business glossary", "Formal negotiation & meeting coaching")
            ),
            progressMetrics = listOf(
                LearningMetric("Level Progression", "A1 → A2", "Goethe exam track (52% complete)", 0.52f),
                LearningMetric("Vocabulary Growth", "250 Words", "Nouns paired with der/die/das articles", 0.50f),
                LearningMetric("Case Accuracy", "41% Fewer Slips", "Nominativ, Akkusativ & verb-second order", 0.65f),
                LearningMetric("Spoken Clarity", "76% Accuracy", "Umlauts, ch-sounds & natural intonation", 0.76f)
            ),
            starterPhrases = listOf(
                CoachingStarterPhrase("de_1", "Everyday", "Kein Problem, lass dir Zeit.", "kyne proh-BLAYM, lahs deer tsyte", "No problem, take your time.", "Informal 'dir' for friends and peers."),
                CoachingStarterPhrase("de_2", "Polite / Formal", "Entschuldigung, können Sie das wiederholen?", "ent-SHOOL-dee-goong, KUR-nen zee dahs VEE-der-hoh-len", "Excuse me, could you repeat that?", "Always use formal 'Sie' with strangers."),
                CoachingStarterPhrase("de_3", "Work / Travel", "Ich melde mich später noch einmal.", "ikh MEL-deh mikh SHPAY-ter nokh EYNE-mahl", "I'll get back to you later.", "Clear, polite standard office German.")
            )
        )
    )

    val multilingualCoaches: List<CoachProfile> = listOf(
        // Japanese
        CoachProfile(
            id = 101,
            name = "Kenji Takahashi",
            title = "JLPT N5–N2 & Natural Keigo",
            rating = 4.97,
            reviewCount = 142,
            specialty = "Keigo & Pitch Accent",
            bdtHourly = 600,
            usdHourly = 16,
            bio = "Tokyo-based bilingual tutor helping South Asian learners speak polite, natural Japanese for work, study, and travel.",
            languageId = "japanese"
        ),
        // Chinese
        CoachProfile(
            id = 102,
            name = "Mei-Ling Chen",
            title = "HSK Prep & Mandarin Tones",
            rating = 4.94,
            reviewCount = 118,
            specialty = "4-Tone Clarity & Trade Mandarin",
            bdtHourly = 550,
            usdHourly = 14,
            bio = "Former university lecturer simplifying Mandarin tones, everyday Hanzi, and practical sourcing conversations.",
            languageId = "chinese"
        ),
        // French
        CoachProfile(
            id = 103,
            name = "Camille Laurent",
            title = "DELF A1–B2 & Spoken French",
            rating = 4.96,
            reviewCount = 105,
            specialty = "Liaison, Tu/Vous & Café Flow",
            bdtHourly = 580,
            usdHourly = 15,
            bio = "Certified Alliance Française mentor turning textbook grammar into relaxed, confident everyday French.",
            languageId = "french"
        ),
        // Spanish
        CoachProfile(
            id = 104,
            name = "Mateo Rivera",
            title = "DELE Prep & Real-World Spanish",
            rating = 4.95,
            reviewCount = 164,
            specialty = "Conversational Speed & LatAm/Spain",
            bdtHourly = 500,
            usdHourly = 13,
            bio = "Energetic conversation coach guiding beginners past ser/estar slips into fluid daily and travel Spanish.",
            languageId = "spanish"
        ),
        // Portuguese
        CoachProfile(
            id = 105,
            name = "Lucas Almeida",
            title = "Brazilian & European Portuguese",
            rating = 4.92,
            reviewCount = 74,
            specialty = "Nasal Rhythm & Everyday Slang",
            bdtHourly = 520,
            usdHourly = 13,
            bio = "Helps learners sound natural with Brazilian warmth and European clarity—great for remote teams and travel.",
            languageId = "portuguese"
        ),
        // German
        CoachProfile(
            id = 106,
            name = "Hannah Weber",
            title = "Goethe A1–C1 & Career German",
            rating = 4.98,
            reviewCount = 189,
            specialty = "Cases, Interviews & Study Abroad",
            bdtHourly = 620,
            usdHourly = 16,
            bio = "Berlin mentor specializing in students moving to Germany—building clear word order, confidence, and formal Sie poise.",
            languageId = "german"
        )
    )

    private val _selectedLanguageId = MutableStateFlow("english")
    val selectedLanguageId: StateFlow<String> = _selectedLanguageId.asStateFlow()

    private val _practicedPhraseIds = MutableStateFlow<Set<String>>(emptySet())
    val practicedPhraseIds: StateFlow<Set<String>> = _practicedPhraseIds.asStateFlow()

    private val _requestedLanguages = MutableStateFlow<Set<String>>(emptySet())
    val requestedLanguages: StateFlow<Set<String>> = _requestedLanguages.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        val store = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = store

        store.getString(KEY_SELECTED_LANG, null)?.let { savedId ->
            if (languageTracks.any { it.id == savedId }) {
                _selectedLanguageId.value = savedId
            }
        }
        _practicedPhraseIds.value = store.getStringSet(KEY_PRACTICED_PHRASES, emptySet())?.toSet() ?: emptySet()
        _requestedLanguages.value = store.getStringSet(KEY_REQUESTED_LANGS, emptySet())?.toSet() ?: emptySet()
    }

    fun selectLanguage(languageId: String) {
        if (languageTracks.none { it.id == languageId }) return
        _selectedLanguageId.value = languageId
        prefs?.edit()?.putString(KEY_SELECTED_LANG, languageId)?.apply()
    }

    fun getTrack(languageId: String): CoachingLanguageTrack {
        return languageTracks.firstOrNull { it.id == languageId } ?: languageTracks.first()
    }

    fun tierHighlightsFor(tierId: String, languageId: String): List<String> {
        val track = getTrack(languageId)
        return track.tierHighlights[tierId].orEmpty()
    }

    fun togglePhrasePracticed(phraseId: String) {
        val next = _practicedPhraseIds.value.toMutableSet()
        if (!next.add(phraseId)) {
            next.remove(phraseId)
        }
        _practicedPhraseIds.value = next
        prefs?.edit()?.putStringSet(KEY_PRACTICED_PHRASES, next)?.apply()
    }

    fun toggleRequestedLanguage(languageName: String) {
        val clean = languageName.trim()
        if (clean.isEmpty()) return
        val next = _requestedLanguages.value.toMutableSet()
        if (!next.add(clean)) {
            next.remove(clean)
        }
        _requestedLanguages.value = next
        prefs?.edit()?.putStringSet(KEY_REQUESTED_LANGS, next)?.apply()
    }

    fun addCustomRequestedLanguage(languageName: String): Boolean {
        val clean = languageName.trim()
        if (clean.length < 2) return false
        val next = _requestedLanguages.value.toMutableSet()
        next.add(clean)
        _requestedLanguages.value = next
        prefs?.edit()?.putStringSet(KEY_REQUESTED_LANGS, next)?.apply()
        return true
    }

    fun allCoaches(): List<CoachProfile> = CoachingRepository.coaches + multilingualCoaches

    fun coachesForLanguage(languageId: String): List<CoachProfile> {
        val matches = allCoaches().filter { it.languageId == languageId }
        return if (matches.isNotEmpty()) matches else CoachingRepository.coaches
    }

    /**
     * Tracks sorted by difficulty ranking (1 = easiest, 7 = hardest) for native Bangla speakers with some English.
     */
    fun tracksByDifficultyRank(): List<CoachingLanguageTrack> {
        return languageTracks.sortedBy { it.difficultyRank }
    }

    /**
     * Dynamically scales a coaching category's price by the selected language's difficulty & demand multiplier.
     * The Free tier always stays 0 forever.
     */
    fun resolveLanguageTierPrice(
        tier: CoachingTier,
        region: CurrencyRegion,
        billingCycle: BillingCycle,
        languageId: String
    ): ResolvedTierPrice {
        val base = IntroPricingRepository.resolveRate(tier, region, billingCycle)
        val track = getTrack(languageId)
        if (tier.isFree || track.priceMultiplier == 1.0) {
            return base
        }

        val scaledPrimary = scaleFormattedAmount(base.primaryAmount, region, track.priceMultiplier)
        val scaledStrike = base.strikethroughAmount?.let { scaleFormattedAmount(it, region, track.priceMultiplier) }
        val pct = ((track.priceMultiplier - 1.0) * 100.0).roundToInt()
        val demandNote = "${track.name} track: Diff ${track.difficultyScore}/10 · ${track.demandLevel} demand (+$pct%)"
        val mergedClarityNote = if (base.regionalClarityNote.isBlank()) {
            demandNote
        } else {
            "${base.regionalClarityNote} · $demandNote"
        }

        return base.copy(
            primaryAmount = scaledPrimary,
            strikethroughAmount = scaledStrike,
            regionalClarityNote = mergedClarityNote
        )
    }

    private fun scaleFormattedAmount(raw: String, region: CurrencyRegion, multiplier: Double): String {
        val hasPlus = raw.endsWith("+")
        val numeric = raw.replace(",", "").replace("+", "").toDoubleOrNull() ?: return raw
        val scaled = numeric * multiplier
        val formatted = if (region == CurrencyRegion.BANGLADESH) {
            val rounded = ((scaled / 10.0).roundToInt() * 10).coerceAtLeast(10)
            DecimalFormat("#,##0").format(rounded)
        } else {
            val rounded = (scaled * 2.0).roundToInt() / 2.0
            DecimalFormat("#,##0.00").format(rounded)
        }
        return if (hasPlus) "$formatted+" else formatted
    }
}
