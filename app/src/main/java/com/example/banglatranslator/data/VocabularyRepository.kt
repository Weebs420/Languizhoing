package com.example.banglatranslator.data

import android.content.Context
import android.content.SharedPreferences
import com.example.banglatranslator.model.VocabularyEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

object VocabularyRepository {

    private const val PREFS_NAME = "bhasha_saved_vocab_prefs"
    private const val KEY_SAVED_WORDS = "saved_vocab_json"
    private const val CUSTOM_ID_BASE = 900_000

    private var prefs: SharedPreferences? = null
    private val _savedEntries = MutableStateFlow<List<VocabularyEntry>>(emptyList())
    val savedEntries: StateFlow<List<VocabularyEntry>> = _savedEntries.asStateFlow()

    val allEntries: List<VocabularyEntry> = listOf(
        VocabularyEntry(
            id = 1,
            word = "achieve",
            pos = "verb",
            cefr = "A2",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "অর্জন করা, সম্পন্ন করা",
            exampleUs = "She worked hard to achieve her lifelong dream.",
            audioUs = "https://www.oxfordlearnersdictionaries.com/media/english/us_pron/a/ach/achie/achieve__us_1.mp3"
        ),
        VocabularyEntry(
            id = 2,
            word = "clarify",
            pos = "verb",
            cefr = "B1",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "স্পষ্ট করা, পরিষ্কার করে ব্যাখ্যা করা",
            exampleUs = "Could you please clarify your last point?",
            audioUs = "https://www.oxfordlearnersdictionaries.com/media/english/us_pron/c/cla/clari/clarify__us_1.mp3"
        ),
        VocabularyEntry(
            id = 3,
            word = "collaborate",
            pos = "verb",
            cefr = "B2",
            inOxford3000 = false,
            inOxford5000 = true,
            banglaMeaning = "একত্রে কাজ করা, যৌথভাবে সহযোগিতা করা",
            exampleUs = "The two research teams decided to collaborate on the project.",
            audioUs = "https://www.oxfordlearnersdictionaries.com/media/english/us_pron/c/col/colla/collaborate__us_1.mp3"
        ),
        VocabularyEntry(
            id = 4,
            word = "diligent",
            pos = "adjective",
            cefr = "C1",
            inOxford3000 = false,
            inOxford5000 = true,
            banglaMeaning = "অধ্যবসায়ী, পরিশ্রমী ও যত্নশীল",
            exampleUs = "His diligent efforts finally paid off with high honors.",
            audioUs = "https://www.oxfordlearnersdictionaries.com/media/english/us_pron/d/dil/dilig/diligent__us_1.mp3"
        ),
        VocabularyEntry(
            id = 5,
            word = "everyday",
            pos = "adjective",
            cefr = "A1",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "দৈনন্দিন, নিত্যদিনের",
            exampleUs = "Traffic jams are an everyday nuisance in the city.",
            audioUs = "https://www.oxfordlearnersdictionaries.com/media/english/us_pron/e/eve/every/everyday__us_1.mp3"
        ),
        VocabularyEntry(
            id = 6,
            word = "fluently",
            pos = "adverb",
            cefr = "B1",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "সাবলীলভাবে, অনর্গলভাবে",
            exampleUs = "He speaks both Bangla and English fluently.",
            audioUs = "https://www.oxfordlearnersdictionaries.com/media/english/us_pron/f/flu/fluen/fluently__us_1.mp3"
        ),
        VocabularyEntry(
            id = 7,
            word = "genuine",
            pos = "adjective",
            cefr = "B2",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "খাঁটি, আসল, অকপট",
            exampleUs = "She showed genuine concern for the students.",
            audioUs = "https://www.oxfordlearnersdictionaries.com/media/english/us_pron/g/gen/genui/genuine__us_1.mp3"
        ),
        VocabularyEntry(
            id = 8,
            word = "hesitate",
            pos = "verb",
            cefr = "B1",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "দ্বিধা করা, ইতস্তত করা",
            exampleUs = "Do not hesitate to reach out if you need assistance.",
            audioUs = "https://www.oxfordlearnersdictionaries.com/media/english/us_pron/h/hes/hesit/hesitate__us_1.mp3"
        ),
        VocabularyEntry(
            id = 9,
            word = "illustrate",
            pos = "verb",
            cefr = "B2",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "চিত্রিত করা, দৃষ্টান্ত দিয়ে ব্যাখ্যা করা",
            exampleUs = "Let me use an example to illustrate how this rule works.",
            audioUs = "https://www.oxfordlearnersdictionaries.com/media/english/us_pron/i/ill/illus/illustrate__us_1.mp3"
        ),
        VocabularyEntry(
            id = 10,
            word = "journey",
            pos = "noun",
            cefr = "A2",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "ভ্রমণ, যাত্রা",
            exampleUs = "They embarked on a memorable road journey across the country.",
            audioUs = "https://www.oxfordlearnersdictionaries.com/media/english/us_pron/j/jou/journ/journey__us_1.mp3"
        ),
        VocabularyEntry(
            id = 11,
            word = "knowledge",
            pos = "noun",
            cefr = "A2",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "জ্ঞান, অবগতি, পাণ্ডিত্য",
            exampleUs = "His broad knowledge of linguistics impressed everyone.",
            audioUs = "https://www.oxfordlearnersdictionaries.com/media/english/us_pron/k/kno/knowl/knowledge__us_1.mp3"
        ),
        VocabularyEntry(
            id = 12,
            word = "lucid",
            pos = "adjective",
            cefr = "C1",
            inOxford3000 = false,
            inOxford5000 = true,
            banglaMeaning = "সুস্পষ্ট, সহজে বোধগম্য",
            exampleUs = "The author gave a remarkably lucid explanation of the theory.",
            audioUs = "https://www.oxfordlearnersdictionaries.com/media/english/us_pron/l/luc/lucid/lucid__us_1.mp3"
        ),
        VocabularyEntry(
            id = 13,
            word = "maintain",
            pos = "verb",
            cefr = "B1",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "বজায় রাখা, রক্ষণাবেক্ষণ করা",
            exampleUs = "It is important to maintain consistent daily practice.",
            audioUs = "https://www.oxfordlearnersdictionaries.com/media/english/us_pron/m/mai/maint/maintain__us_1.mp3"
        ),
        VocabularyEntry(
            id = 14,
            word = "nuance",
            pos = "noun",
            cefr = "C1",
            inOxford3000 = false,
            inOxford5000 = true,
            banglaMeaning = "সূক্ষ্ম পার্থক্য, শব্দের ভিন্ন অর্থছায়া",
            exampleUs = "He picked up the subtle nuances of spoken slang very quickly.",
            audioUs = "https://www.oxfordlearnersdictionaries.com/media/english/us_pron/n/nua/nuanc/nuance__us_1.mp3"
        ),
        VocabularyEntry(
            id = 15,
            word = "opportunity",
            pos = "noun",
            cefr = "A2",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "সুযোগ, অনুকূল পরিস্থিতি",
            exampleUs = "Studying abroad presented an invaluable learning opportunity.",
            audioUs = "https://www.oxfordlearnersdictionaries.com/media/english/us_pron/o/opp/oppor/opportunity__us_1.mp3"
        ),
        VocabularyEntry(
            id = 16,
            word = "polite",
            pos = "adjective",
            cefr = "A1",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "ভদ্র, মার্জিত, শিষ্ট",
            exampleUs = "Always maintain a polite tone in formal business communications.",
            audioUs = "https://www.oxfordlearnersdictionaries.com/media/english/us_pron/p/pol/polit/polite__us_1.mp3"
        ),
        VocabularyEntry(
            id = 17,
            word = "qualify",
            pos = "verb",
            cefr = "B1",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "যোগ্যতা অর্জন করা, মানানসই হওয়া",
            exampleUs = "She successfully qualified for the international fellowship.",
            audioUs = "https://www.oxfordlearnersdictionaries.com/media/english/us_pron/q/qua/quali/qualify__us_1.mp3"
        ),
        VocabularyEntry(
            id = 18,
            word = "resilient",
            pos = "adjective",
            cefr = "B2",
            inOxford3000 = false,
            inOxford5000 = true,
            banglaMeaning = "স্থিতিস্থাপক, ঘুরে দাঁড়াতে সক্ষম",
            exampleUs = "The resilient community rebuilt quickly after the monsoon.",
            audioUs = "https://www.oxfordlearnersdictionaries.com/media/english/us_pron/r/res/resil/resilient__us_1.mp3"
        ),
        VocabularyEntry(
            id = 19,
            word = "spontaneous",
            pos = "adjective",
            cefr = "B2",
            inOxford3000 = false,
            inOxford5000 = true,
            banglaMeaning = "স্বতঃস্ফূর্ত, স্বাভাবিক",
            exampleUs = "His spontaneous humor broke the tension in the room.",
            audioUs = "https://www.oxfordlearnersdictionaries.com/media/english/us_pron/s/spo/spont/spontaneous__us_1.mp3"
        ),
        VocabularyEntry(
            id = 20,
            word = "transform",
            pos = "verb",
            cefr = "B1",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "রূপান্তর করা, আমূল পরিবর্তন আনা",
            exampleUs = "Digital tools have transformed how languages are mastered.",
            audioUs = "https://www.oxfordlearnersdictionaries.com/media/english/us_pron/t/tra/trans/transform__us_1.mp3"
        ),
        VocabularyEntry(
            id = 21,
            word = "assume",
            pos = "verb",
            cefr = "B2",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "ধরে নেওয়া, প্রমাণ ছাড়াই অনুমান করা",
            exampleUs = "Do your best, don't assume, and don't take it personal."
        ),
        VocabularyEntry(
            id = 22,
            word = "motto",
            pos = "noun",
            cefr = "B2",
            inOxford3000 = false,
            inOxford5000 = false,
            banglaMeaning = "মূলমন্ত্র, নীতিবাক্য",
            exampleUs = "It wasn't meant to be an assignment; it's more of a motto."
        ),
        VocabularyEntry(
            id = 23,
            word = "grateful",
            pos = "adjective",
            cefr = "B1",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "কৃতজ্ঞ, উপকৃত ও ধন্যবাদজ্ঞাপনকারী",
            exampleUs = "How about being grateful for all the relatives we did tell you about?"
        ),
        VocabularyEntry(
            id = 24,
            word = "ashamed",
            pos = "adjective",
            cefr = "B1",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "লজ্জিত, অনুতপ্ত",
            exampleUs = "You should be ashamed of yourself."
        ),
        VocabularyEntry(
            id = 25,
            word = "dialogue",
            pos = "noun",
            cefr = "B1",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "সংলাপ, খোলামেলা আলোচনা",
            exampleUs = "Have you ever opened up a dialogue with your sister about this?"
        ),
        VocabularyEntry(
            id = 26,
            word = "eliminate",
            pos = "verb",
            cefr = "B2",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "দূর করা, বাদ দেওয়া বা নির্মূল করা",
            exampleUs = "We usually try to eliminate the problem instead of talking it through."
        ),
        VocabularyEntry(
            id = 27,
            word = "anxiety",
            pos = "noun",
            cefr = "B2",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "উদ্বেগ, দুশ্চিন্তা, উৎকণ্ঠা",
            exampleUs = "I felt a little bit of anxiety on the way to the party."
        ),
        VocabularyEntry(
            id = 28,
            word = "enlightening",
            pos = "adjective",
            cefr = "C1",
            inOxford3000 = false,
            inOxford5000 = false,
            banglaMeaning = "জ্ঞানবর্ধক, নতুন দৃষ্টিভঙ্গি দেওয়া বা চোখ খুলে দেওয়ার মতো",
            exampleUs = "Maybe this will be an enlightening experience for you, too."
        ),
        VocabularyEntry(
            id = 29,
            word = "frail",
            pos = "adjective",
            cefr = "C1",
            inOxford3000 = false,
            inOxford5000 = false,
            banglaMeaning = "দুর্বল, ভঙ্গুর, নাজুক",
            exampleUs = "She's strong and independent, not some frail little thing."
        ),
        VocabularyEntry(
            id = 30,
            word = "industrious",
            pos = "adjective",
            cefr = "C1",
            inOxford3000 = false,
            inOxford5000 = false,
            banglaMeaning = "পরিশ্রমী, কর্মঠ, অধ্যবসায়ী",
            exampleUs = "Hard-working, industrious people bring a lot of value to a team."
        ),
        VocabularyEntry(
            id = 31,
            word = "terrified",
            pos = "adjective",
            cefr = "B2",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "ভীষণ ভীত, আতঙ্কিত",
            exampleUs = "She could be terrified of what you might think if she told you."
        ),
        VocabularyEntry(
            id = 32,
            word = "dynamic",
            pos = "noun",
            cefr = "B2",
            inOxford3000 = false,
            inOxford5000 = true,
            banglaMeaning = "সম্পর্কের ধরন, পারস্পরিক গতিশীলতা",
            exampleUs = "I know that our dynamic hasn't always been the best."
        ),
        VocabularyEntry(
            id = 33,
            word = "awkward",
            pos = "adjective",
            cefr = "B2",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "অস্বস্তিকর, বিব্রতকর",
            exampleUs = "Now, this is kind of awkward because I hardly know you."
        ),
        VocabularyEntry(
            id = 34,
            word = "mandatory",
            pos = "adjective",
            cefr = "C1",
            inOxford3000 = false,
            inOxford5000 = true,
            banglaMeaning = "বাধ্যতামূলক, অপরিহার্য",
            exampleUs = "I don't think it's mandatory to follow everyone else's plan."
        ),
        VocabularyEntry(
            id = 35,
            word = "judgmental",
            pos = "adjective",
            cefr = "C1",
            inOxford3000 = false,
            inOxford5000 = false,
            banglaMeaning = "চট করে অন্যের বিচার বা দোষ ধরে এমন, পরনিন্দাপ্রবণ",
            exampleUs = "Stop being so judgmental every time I bring someone around."
        ),
        VocabularyEntry(
            id = 36,
            word = "desperately",
            pos = "adverb",
            cefr = "B2",
            inOxford3000 = true,
            inOxford5000 = true,
            banglaMeaning = "মরিয়া হয়ে, আকুলভাবে",
            exampleUs = "He sat alone, desperately trying to recall a happy memory."
        ),
        VocabularyEntry(
            id = 37,
            word = "lousy",
            pos = "adjective",
            cefr = "C1",
            inOxford3000 = false,
            inOxford5000 = false,
            banglaMeaning = "খুব খারাপ, জঘন্য, মন-খারাপ-করা",
            exampleUs = "I feel lousy about how that whole argument turned out."
        ),
        VocabularyEntry(
            id = 38,
            word = "trigger",
            pos = "verb",
            cefr = "B2",
            inOxford3000 = false,
            inOxford5000 = true,
            banglaMeaning = "উসকে দেওয়া, হঠাৎ রাগ বা প্রতিক্রিয়া জাগানো",
            exampleUs = "I hope this doesn't trigger any of your anger issues."
        )
    ) + TvSeriesVocabulary.entries

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            loadSavedWords()
        }
    }

    private fun loadSavedWords() {
        val raw = prefs?.getString(KEY_SAVED_WORDS, null) ?: return
        val parsed = runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        VocabularyEntry(
                            id = obj.getInt("id"),
                            word = obj.optString("word"),
                            pos = obj.optString("pos", "phrase"),
                            cefr = obj.optString("cefr", "Saved"),
                            inOxford3000 = false,
                            inOxford5000 = false,
                            banglaMeaning = obj.optString("banglaMeaning"),
                            exampleUs = obj.optString("exampleUs").takeIf { it.isNotBlank() }
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
        _savedEntries.value = parsed
    }

    private fun persistSavedWords(entries: List<VocabularyEntry>) {
        val arr = JSONArray()
        entries.forEach { entry ->
            arr.put(JSONObject().apply {
                put("id", entry.id)
                put("word", entry.word)
                put("pos", entry.pos)
                put("cefr", entry.cefr)
                put("banglaMeaning", entry.banglaMeaning)
                put("exampleUs", entry.exampleUs.orEmpty())
            })
        }
        prefs?.edit()?.putString(KEY_SAVED_WORDS, arr.toString())?.apply()
    }

    fun isWordSaved(word: String): Boolean {
        val normalized = word.trim().lowercase()
        if (normalized.isEmpty()) return false
        return _savedEntries.value.any { it.word.trim().lowercase() == normalized }
    }

    /**
     * Saves a translated word or phrase so it immediately appears in Vocab & Flashcard SRS review.
     * Returns true when newly added, false if already saved or blank.
     */
    fun saveWord(
        word: String,
        meaning: String,
        example: String? = null,
        pos: String = "phrase"
    ): Boolean {
        val cleanWord = word.trim().take(120)
        val cleanMeaning = meaning.trim().take(240)
        if (cleanWord.isEmpty() || cleanMeaning.isEmpty()) return false
        if (isWordSaved(cleanWord)) return false

        val nextId = (_savedEntries.value.maxOfOrNull { it.id } ?: CUSTOM_ID_BASE) + 1
        val entry = VocabularyEntry(
            id = nextId,
            word = cleanWord,
            pos = pos.trim().ifBlank { "phrase" },
            cefr = "Saved",
            inOxford3000 = false,
            inOxford5000 = false,
            banglaMeaning = cleanMeaning,
            exampleUs = example?.trim()?.takeIf { it.isNotBlank() }?.take(280)
        )
        val updated = listOf(entry) + _savedEntries.value
        _savedEntries.value = updated
        persistSavedWords(updated)
        ProductLifecycleRepository.recordDailyPractice()
        return true
    }

    internal fun clearSavedWordsForTest() {
        _savedEntries.value = emptyList()
        prefs?.edit()?.remove(KEY_SAVED_WORDS)?.apply()
    }

    fun combinedEntries(): List<VocabularyEntry> = _savedEntries.value + allEntries

    fun filter(cefr: String?, listFilter: String?, search: String): List<VocabularyEntry> {
        val q = search.trim().lowercase()
        return combinedEntries().filter { entry ->
            val matchCefr = cefr == null || cefr.equals("all", ignoreCase = true) || entry.cefr.equals(cefr, ignoreCase = true)
            val matchList = when (listFilter) {
                "3000" -> entry.inOxford3000
                "5000" -> entry.inOxford5000
                "saved" -> entry.id >= CUSTOM_ID_BASE
                else -> true
            }
            val matchQuery = q.isEmpty() ||
                entry.word.lowercase().contains(q) ||
                entry.banglaMeaning.lowercase().contains(q) ||
                (entry.exampleUs?.lowercase()?.contains(q) == true)
            matchCefr && matchList && matchQuery
        }
    }
}
