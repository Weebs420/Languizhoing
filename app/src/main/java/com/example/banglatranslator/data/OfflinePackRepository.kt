package com.example.banglatranslator.data

import android.content.Context
import android.content.SharedPreferences
import com.example.banglatranslator.model.OfflineLanguagePack
import com.example.banglatranslator.model.OfflinePackPhrase
import com.example.banglatranslator.model.RegionalDialectPack
import com.example.banglatranslator.model.RegionalDialectPhrase
import com.example.banglatranslator.model.TargetLanguage
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray

/**
 * Manages downloadable on-device offline language packs.
 * Persists installed language codes locally and provides expanded bilingual lexicons
 * to TranslationEngine when working offline or in patchy signal environments.
 */
object OfflinePackRepository {

    private const val PREFS_NAME = "offline_packs_prefs"
    private const val KEY_INSTALLED_CODES = "installed_pack_codes_json"
    private const val KEY_INSTALLED_REGIONAL = "installed_regional_pack_ids_json"

    private var prefs: SharedPreferences? = null

    private val defaultInstalledCodes = setOf(
        TargetLanguage.BANGLA.code,
        TargetLanguage.ENGLISH_US.code
    )

    private val curatedPacks: List<OfflineLanguagePack> = listOf(
        OfflineLanguagePack(
            language = TargetLanguage.BANGLA,
            version = "v2.4",
            sizeLabel = "14.2 MB",
            phraseCount = 1250,
            bundledPhrases = listOf(
                OfflinePackPhrase("I need help", "আমার একটু সাহায্য দরকার", "আমার একটু সাহায্য দরকার", "Amar ektu shahajjo dorkar", "My little help needed", "Core Dhaka/Kolkata spoken assistance phrase"),
                OfflinePackPhrase("Where is the station?", "স্টেশনটা কোথায়?", "স্টেশনটা কোথায়?", "Station-ta kothay?", "Station-the where?", "Everyday transit question")
            )
        ),
        OfflineLanguagePack(
            language = TargetLanguage.ENGLISH_US,
            version = "v2.4",
            sizeLabel = "12.8 MB",
            phraseCount = 1400,
            bundledPhrases = listOf(
                OfflinePackPhrase("দাম কত?", "দাম কত?", "How much does this cost?", "Haw mach daz dis kost?", "Price how much?", "Everyday market inquiry"),
                OfflinePackPhrase("একটু অপেক্ষা করুন", "একটু অপেক্ষা করুন", "Please hold on for a moment.", "Pliz hold on for a moment", "A little wait do", "Polite American phrasing")
            )
        ),
        OfflineLanguagePack(
            language = TargetLanguage.ENGLISH_UK,
            version = "v2.1",
            sizeLabel = "11.6 MB",
            phraseCount = 1100,
            bundledPhrases = listOf(
                OfflinePackPhrase("ধন্যবাদ", "ধন্যবাদ", "Cheers, thank you kindly!", "Chiyarz, thank yu kaindli", "Thanks!", "Natural British gratitude"),
                OfflinePackPhrase("আমি পথ হারিয়ে ফেলেছি", "আমি পথ হারিয়ে ফেলেছি", "Excuse me, I seem to have lost my way.", "Ikskyuz mi...", "I way lost have", "Polite UK street navigation")
            )
        ),
        OfflineLanguagePack(
            language = TargetLanguage.ARABIC,
            version = "v2.0",
            sizeLabel = "16.4 MB",
            phraseCount = 860,
            bundledPhrases = listOf(
                OfflinePackPhrase("shipment confirmed", "শিপমেন্ট নিশ্চিত হয়েছে", "تم تأكيد موعد الشحن بنجاح", "Tam ta'kid maw'id ash-shahn bi-najah", "Shipment schedule confirmed", "Trade & GCC merchant pack"),
                OfflinePackPhrase("peace be upon you", "আপনার উপর শান্তি বর্ষিত হোক", "السلام عليكم ورحمة الله", "As-salamu alaykum wa rahmatullah", "Peace upon you", "Courteous Arabic greeting"),
                OfflinePackPhrase("how much", "দাম কত", "بكم هذا من فضلك؟", "Bikam hadha min fadlik?", "With how much this?", "Polite shopping inquiry")
            )
        ),
        OfflineLanguagePack(
            language = TargetLanguage.SPANISH,
            version = "v2.2",
            sizeLabel = "13.5 MB",
            phraseCount = 920,
            bundledPhrases = listOf(
                OfflinePackPhrase("invoice ready", "ইনভয়েস প্রস্তুত আছে", "La factura está lista para revisar.", "La fak-tu-ra es-ta lis-ta", "The invoice is ready", "Cross-border trade confirmation"),
                OfflinePackPhrase("where is the airport", "বিমানবন্দর কোথায়", "¿Dónde está el aeropuerto?", "Don-de es-ta el a-e-ro-puer-to", "Where is the airport?", "Travel essentials"),
                OfflinePackPhrase("nice to meet you", "আপনার সাথে দেখা হয়ে ভালো লাগলো", "Mucho gusto en conocerte.", "Mu-cho gus-to", "Much pleasure", "Warm introduction")
            )
        ),
        OfflineLanguagePack(
            language = TargetLanguage.HINDI,
            version = "v2.1",
            sizeLabel = "15.1 MB",
            phraseCount = 980,
            bundledPhrases = listOf(
                OfflinePackPhrase("no problem", "কোনো সমস্যা নেই", "कोई बात नहीं, सब ठीक है।", "Koi baat nahi, sab theek hai", "No matter, all fine", "Everyday Hindi reassurance"),
                OfflinePackPhrase("see you soon", "শীঘ্রই দেখা হবে", "जल्दी मिलते हैं!", "Jaldi milte hain", "Soon we meet", "Warm farewell")
            )
        ),
        OfflineLanguagePack(
            language = TargetLanguage.FRENCH,
            version = "v1.9",
            sizeLabel = "12.9 MB",
            phraseCount = 810,
            bundledPhrases = listOf(
                OfflinePackPhrase("excuse me", "মাফ করবেন", "Excusez-moi, s'il vous plaît.", "Eks-kyu-ze mwa", "Excuse me please", "Polite French opener"),
                OfflinePackPhrase("i would like water", "আমি একটু পানি চাই", "Je voudrais de l'eau, s'il vous plaît.", "Zhe vu-dre de lo", "I would like some water", "Dining phrase")
            )
        ),
        OfflineLanguagePack(
            language = TargetLanguage.GERMAN,
            version = "v1.8",
            sizeLabel = "13.1 MB",
            phraseCount = 780,
            bundledPhrases = listOf(
                OfflinePackPhrase("can you help me", "আপনি কি আমাকে সাহায্য করতে পারবেন", "Können Sie mir bitte helfen?", "Koe-nen zi mir bi-te hel-fen", "Can you me please help?", "Formal German request")
            )
        ),
        OfflineLanguagePack(
            language = TargetLanguage.JAPANESE,
            version = "v2.0",
            sizeLabel = "17.0 MB",
            phraseCount = 840,
            bundledPhrases = listOf(
                OfflinePackPhrase("excuse me", "মাফ করবেন", "すみません。", "Su-mi-ma-sen", "Excuse me / Sorry", "Essential polite Japanese"),
                OfflinePackPhrase("delicious", "খুব মজা হয়েছে", "とても美味しいです！", "To-te-mo oi-shii desu", "Very delicious is", "Food & hospitality")
            )
        ),
        OfflineLanguagePack(
            language = TargetLanguage.URDU,
            version = "v1.8",
            sizeLabel = "13.8 MB",
            phraseCount = 740,
            bundledPhrases = listOf(
                OfflinePackPhrase("everything is fine", "সব ঠিক আছে", "سب خیریت ہے، کوئی بات نہیں۔", "Sab khairiyat hai", "All wellbeing is", "Everyday Urdu comfort")
            )
        ),
        OfflineLanguagePack(
            language = TargetLanguage.CHINESE,
            version = "v1.9",
            sizeLabel = "18.2 MB",
            phraseCount = 820,
            bundledPhrases = listOf(
                OfflinePackPhrase("check the order", "অর্ডারটি চেক করুন", "请帮我确认一下订单。", "Qing bang wo que-ren yi-xia ding-dan", "Please help me confirm order", "Supplier & trade pack")
            )
        ),
        OfflineLanguagePack(
            language = TargetLanguage.KOREAN,
            version = "v1.8",
            sizeLabel = "15.6 MB",
            phraseCount = 760,
            bundledPhrases = listOf(
                OfflinePackPhrase("nice to meet you", "দেখা হয়ে ভালো লাগলো", "만나서 반갑습니다.", "Man-na-seo ban-gap-seum-ni-da", "Meeting glad am", "Polite Korean greeting")
            )
        ),
        OfflineLanguagePack(
            language = TargetLanguage.PORTUGUESE,
            version = "v1.7",
            sizeLabel = "11.9 MB",
            phraseCount = 700,
            bundledPhrases = listOf(
                OfflinePackPhrase("all good", "সব ভালো", "Tudo bem por aqui!", "Tu-du beng por a-ki", "Everything good around here", "Brazilian Portuguese casual")
            )
        ),
        OfflineLanguagePack(
            language = TargetLanguage.ITALIAN,
            version = "v1.7",
            sizeLabel = "11.4 MB",
            phraseCount = 690,
            bundledPhrases = listOf(
                OfflinePackPhrase("delicious", "অসাধারণ স্বাদ", "È buonissimo!", "E bwo-nis-si-mo", "It is very good", "Italian dining")
            )
        ),
        OfflineLanguagePack(
            language = TargetLanguage.TURKISH,
            version = "v1.7",
            sizeLabel = "11.8 MB",
            phraseCount = 680,
            bundledPhrases = listOf(
                OfflinePackPhrase("welcome", "স্বাগতম", "Hoş geldiniz!", "Hosh gel-di-niz", "Well you came", "Polite Turkish welcome")
            )
        ),
        OfflineLanguagePack(
            language = TargetLanguage.RUSSIAN,
            version = "v1.7",
            sizeLabel = "14.5 MB",
            phraseCount = 710,
            bundledPhrases = listOf(
                OfflinePackPhrase("please help", "দয়া করে সাহায্য করুন", "Помогите, пожалуйста.", "Pa-ma-gi-tye pa-zha-lus-ta", "Help please", "Direct polite request")
            )
        )
    )

    private val curatedRegionalPacks: List<RegionalDialectPack> = listOf(
        RegionalDialectPack(
            id = "regional_sylheti",
            regionTitle = "Sylheti & Northeast Spoken",
            flagBadge = "🌿",
            version = "v1.4",
            sizeLabel = "6.8 MB",
            phraseCount = 420,
            summary = "Warm everyday Sylheti expressions, market phrases, and family greetings.",
            samplePhrases = listOf(
                RegionalDialectPhrase(
                    english = "How are you doing, is everything well?",
                    dialectPhrase = "কিতা খবর, ভালা নি?",
                    standardBangla = "কী খবর, ভালো আছেন তো?",
                    phonetic = "Kita khobor, bhala ni?",
                    contextNote = "Friendly Sylheti opener with family or locals"
                ),
                RegionalDialectPhrase(
                    english = "I am heading to the market right now.",
                    dialectPhrase = "আমি এখুন বাজারো যাইরাম।",
                    standardBangla = "আমি এখন বাজারে যাচ্ছি।",
                    phonetic = "Ami ekhun bazaro jairam.",
                    contextNote = "Everyday Sylheti verb ending (-ram)"
                )
            )
        ),
        RegionalDialectPack(
            id = "regional_chattogram",
            regionTitle = "Chattogram Everyday",
            flagBadge = "⛵",
            version = "v1.3",
            sizeLabel = "6.4 MB",
            phraseCount = 390,
            summary = "Coastal Chattogram spoken cadence, transit requests, and polite greetings.",
            samplePhrases = listOf(
                RegionalDialectPhrase(
                    english = "How are you doing today?",
                    dialectPhrase = "অঁনে কিবা আছন?",
                    standardBangla = "আপনি কেমন আছেন?",
                    phonetic = "One kiba achon?",
                    contextNote = "Respectful Chattogram greeting"
                ),
                RegionalDialectPhrase(
                    english = "Please wait a moment right here.",
                    dialectPhrase = "এক্কানা ইয়াত থাইয়োন।",
                    standardBangla = "একটু এখানে অপেক্ষা করুন।",
                    phonetic = "Ekkana iyat thaiyon.",
                    contextNote = "Quick stop or waiting request"
                )
            )
        ),
        RegionalDialectPack(
            id = "regional_kolkata",
            regionTitle = "Kolkata Literary & Colloquial",
            flagBadge = "📚",
            version = "v1.5",
            sizeLabel = "7.2 MB",
            phraseCount = 460,
            summary = "West Bengal everyday expressions, tea-house idioms, and formal correspondence.",
            samplePhrases = listOf(
                RegionalDialectPhrase(
                    english = "Excuse me, could you make a little room?",
                    dialectPhrase = "দাদা, একটু সরে বসবেন?",
                    standardBangla = "ভাই, একটু জায়গা দেবেন?",
                    phonetic = "Dada, ektu shore boshben?",
                    contextNote = "Classic Kolkata metro / tram etiquette"
                ),
                RegionalDialectPhrase(
                    english = "That turned out genuinely wonderful!",
                    dialectPhrase = "সত্যিই ভারী চমৎকার হয়েছে!",
                    standardBangla = "সত্যিই খুব সুন্দর হয়েছে!",
                    phonetic = "Shotti-i bhari chomotkar hoyeche!",
                    contextNote = "Expressive West Bengal praise"
                )
            )
        )
    )

    private val _packs = MutableStateFlow(
        curatedPacks.map { it.copy(isDownloaded = it.language.code in defaultInstalledCodes) }
    )
    val packs: StateFlow<List<OfflineLanguagePack>> = _packs.asStateFlow()

    private val _regionalPacks = MutableStateFlow(curatedRegionalPacks)
    val regionalPacks: StateFlow<List<RegionalDialectPack>> = _regionalPacks.asStateFlow()

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            loadInstalledCodes()
            loadInstalledRegionalIds()
        }
    }

    private fun loadInstalledCodes() {
        val raw = prefs?.getString(KEY_INSTALLED_CODES, null)
        val installed = if (raw.isNullOrBlank()) {
            defaultInstalledCodes
        } else {
            try {
                val arr = JSONArray(raw)
                buildSet {
                    for (i in 0 until arr.length()) {
                        add(arr.getString(i))
                    }
                }.ifEmpty { defaultInstalledCodes }
            } catch (_: Exception) {
                defaultInstalledCodes
            }
        }
        _packs.value = curatedPacks.map { pack ->
            pack.copy(
                isDownloaded = pack.language.code in installed,
                isInstalling = false,
                installProgress = if (pack.language.code in installed) 1f else 0f
            )
        }
    }

    private fun loadInstalledRegionalIds() {
        val raw = prefs?.getString(KEY_INSTALLED_REGIONAL, null)
        val installed = if (raw.isNullOrBlank()) {
            emptySet()
        } else {
            try {
                val arr = JSONArray(raw)
                buildSet {
                    for (i in 0 until arr.length()) {
                        add(arr.getString(i))
                    }
                }
            } catch (_: Exception) {
                emptySet()
            }
        }
        _regionalPacks.value = curatedRegionalPacks.map { pack ->
            pack.copy(
                isDownloaded = pack.id in installed,
                isInstalling = false,
                installProgress = if (pack.id in installed) 1f else 0f
            )
        }
    }

    private fun saveInstalledCodes() {
        val arr = JSONArray()
        _packs.value.filter { it.isDownloaded }.forEach { arr.put(it.language.code) }
        prefs?.edit()?.putString(KEY_INSTALLED_CODES, arr.toString())?.apply()
    }

    private fun saveInstalledRegionalIds() {
        val arr = JSONArray()
        _regionalPacks.value.filter { it.isDownloaded }.forEach { arr.put(it.id) }
        prefs?.edit()?.putString(KEY_INSTALLED_REGIONAL, arr.toString())?.apply()
    }

    suspend fun installRegionalPack(packId: String) {
        val current = _regionalPacks.value.firstOrNull { it.id == packId } ?: return
        if (current.isDownloaded || current.isInstalling) return

        for (step in 1..4) {
            val progress = step * 0.25f
            _regionalPacks.value = _regionalPacks.value.map {
                if (it.id == packId) it.copy(isInstalling = true, installProgress = progress) else it
            }
            delay(130)
        }

        _regionalPacks.value = _regionalPacks.value.map {
            if (it.id == packId) it.copy(isDownloaded = true, isInstalling = false, installProgress = 1f) else it
        }
        saveInstalledRegionalIds()
    }

    fun removeRegionalPack(packId: String) {
        _regionalPacks.value = _regionalPacks.value.map {
            if (it.id == packId) it.copy(isDownloaded = false, isInstalling = false, installProgress = 0f) else it
        }
        saveInstalledRegionalIds()
    }

    fun isPackInstalled(language: TargetLanguage): Boolean {
        return _packs.value.any { it.language == language && it.isDownloaded }
    }

    suspend fun installPack(language: TargetLanguage) {
        val current = _packs.value.firstOrNull { it.language == language } ?: return
        if (current.isDownloaded || current.isInstalling) return

        for (step in 1..4) {
            val progress = step * 0.25f
            _packs.value = _packs.value.map {
                if (it.language == language) {
                    it.copy(isInstalling = true, installProgress = progress)
                } else it
            }
            delay(140)
        }

        _packs.value = _packs.value.map {
            if (it.language == language) {
                it.copy(isDownloaded = true, isInstalling = false, installProgress = 1f)
            } else it
        }
        saveInstalledCodes()
    }

    fun removePack(language: TargetLanguage) {
        // Core Bangla and English stay bundled so basic offline fallback never breaks
        if (language == TargetLanguage.BANGLA || language == TargetLanguage.ENGLISH_US) return
        _packs.value = _packs.value.map {
            if (it.language == language) {
                it.copy(isDownloaded = false, isInstalling = false, installProgress = 0f)
            } else it
        }
        saveInstalledCodes()
    }

    fun lookupInstalledPackPhrase(
        input: String,
        targetLanguage: TargetLanguage
    ): OfflinePackPhrase? {
        val pack = _packs.value.firstOrNull { it.language == targetLanguage && it.isDownloaded }
            ?: return null
        val normalized = input.trim().lowercase()
        return pack.bundledPhrases.firstOrNull { phrase ->
            normalized.contains(phrase.sourceText.lowercase()) ||
                normalized.contains(phrase.banglaText.lowercase())
        }
    }
}
