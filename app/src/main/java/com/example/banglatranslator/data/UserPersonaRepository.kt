package com.example.banglatranslator.data

import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.DrawableRes
import com.example.banglatranslator.R
import com.example.banglatranslator.model.TargetLanguage
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.model.UserPersona
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

object UserPersonaRepository {

    private const val PREFS_NAME = "user_personas_prefs"
    private const val KEY_CUSTOM_PERSONAS = "custom_personas_json"

    private var prefs: SharedPreferences? = null

    val defaultPersonas: List<UserPersona> = listOf(
        UserPersona(
            id = "persona_tariq",
            name = "Tariq Hasan",
            age = 24,
            occupation = "Backend Software Engineer",
            location = "Dhaka, Bangladesh (Remote US Team)",
            tagline = "I think in Banglish, type fast, and need my team to get the exact tone.",
            segmentLabel = "Bilingual Tech Commuters",
            avatarKey = "tariq",
            bio = "Tariq works remotely for a distributed engineering team across Dhaka and Austin. During daily standups and Slack chats he constantly switches between colloquial Dhaka Bangla, Banglish shorthand, and natural American English—often translating idioms or hurried thoughts on mobile while commuting.",
            behavioralQualities = listOf(
                "Types rapidly with mixed Bangla script and Latin Banglish words ('wait করো', 'প্যারা নাই').",
                "Switches direction frequently using ⇄ to double-check whether his English sounds natural or stiff.",
                "Relies on immediate Copy and Share actions rather than reading lengthy grammar essays mid-workday."
            ),
            frustrations = listOf(
                "Generic translators turn casual workplace Bangla into overly formal or robotic textbook English.",
                "Censorship filters block real colloquial expressions or misunderstand Dhaka tech slang.",
                "Slow multi-step dropdowns break his flow when he just wants a quick Casual vs. Neutral check."
            ),
            goalsAndMotivations = listOf(
                "Sound like a natural, confident teammate in Slack threads without overthinking phrasing.",
                "Verify tone calibration (Casual with peers vs. Formal with leadership) in under 5 seconds.",
                "Save recurring expressions in History so he doesn't re-type the same phrases."
            ),
            productTasks = listOf(
                "Paste mixed Banglish text and switch between Casual and Formal tone pills.",
                "Tap ⇄ Swap Direction to back-translate and verify nuance.",
                "Copy the fluent output in one tap or inspect the Literal breakdown for subtle idioms."
            ),
            attitudeMindset = "Pragmatic, speed-sensitive, and skeptical of stiff 'dictionary' translations. Judges tools within the first 400ms by responsiveness and whether the output captures real spoken rhythm.",
            researchQuotes = listOf(
                "\"When I say 'আজকে অনেক প্যারা গেছে', I don't want 'today much trouble went'—I want 'today was super hectic'.\"",
                "\"If the app feels sluggish or forces me through five taps just to switch tones, I'll abandon it mid-Slack reply.\""
            ),
            samplePhrase = "ভাই, এই bug টা fix করতে গিয়ে পুরা প্যারা খেয়ে গেছি, একটু chill করে তারপর deploy দিচ্ছি।",
            sampleSourceCode = TargetLanguage.BANGLA.code,
            sampleTargetCode = TargetLanguage.ENGLISH_US.code,
            sampleTone = Tone.CASUAL
        ),
        UserPersona(
            id = "persona_maya",
            name = "Maya Sen",
            age = 21,
            occupation = "Undergraduate Media Student",
            location = "London, UK (Second-Gen Diaspora)",
            tagline = "I understand my family's jokes, but I freeze when speaking back to elders.",
            segmentLabel = "Diaspora & Heritage Speakers",
            avatarKey = "maya",
            bio = "Born in London to parents from Sylhet and Kolkata, Maya understands everyday spoken Bangla at home but hesitates when texting grandparents or visiting relatives. She struggles most with picking the right politeness register (তুই vs. তুমি vs. আপনি) and reading unfamiliar Bengali script fluently.",
            behavioralQualities = listOf(
                "Prefers familiar 'Classic Bangla' layout anchors and relies heavily on phonetic transliteration.",
                "Listens to audio playback (TTS) repeatedly before sending voice notes to family.",
                "Explores the Phrasebook, Spoken Guide, and Oxford Vocab tabs between lectures."
            ),
            frustrations = listOf(
                "Accidentally using 'তুই' or casual phrasing with aunts and grandparents causes embarrassing awkwardness.",
                "Other apps translate into pure Sadhu/bookish Bangla that nobody in her family actually speaks.",
                "Cannot easily see why a sentence changes when switching from friend-talk to elder-respect."
            ),
            goalsAndMotivations = listOf(
                "Feel proud and culturally connected when speaking Bangla with family across generations.",
                "Master the 3-tier honorific system (আপনি / তুমি / তুই) with clear cultural notes.",
                "Build spoken confidence gradually without feeling judged for mixing English words."
            ),
            productTasks = listOf(
                "Translate an English greeting into Formal (আপনি) Bangla and play TTS pronunciation.",
                "Read Linguistic & Cultural Insights to see honorific differences.",
                "Bookmark family phrases and study the Spoken Bangla Guide honorifics table."
            ),
            attitudeMindset = "Emotionally invested, self-conscious about making social mistakes, and eager for gentle, non-judgmental cultural context that bridges English thinking with authentic Bangla warmth.",
            researchQuotes = listOf(
                "\"My grandma laughs kindly when I mix up তুমি and আপনি, but I still wish I had a safety net before hitting send.\"",
                "\"Hearing the spoken cadence alongside the phonetic spelling makes me way more confident to actually say it out loud.\""
            ),
            samplePhrase = "Grandma, I'm so sorry I called late—I was stuck studying at the library all evening.",
            sampleSourceCode = TargetLanguage.ENGLISH_UK.code,
            sampleTargetCode = TargetLanguage.BANGLA.code,
            sampleTone = Tone.FORMAL
        ),
        UserPersona(
            id = "persona_rahim",
            name = "Md. Rahim Uddin",
            age = 42,
            occupation = "Garment & Spice Export Merchant",
            location = "Chattogram, Bangladesh",
            tagline = "Clients message me in Arabic, Spanish, or English—I just need clarity without friction.",
            segmentLabel = "Multilingual Trade & Travelers",
            avatarKey = "rahim",
            bio = "Rahim manages wholesale buyer relationships across Dubai, Madrid, and Singapore from his Chattogram office and on factory floors with patchy 4G. He needs an uncomplicated Any-to-Any translator that auto-detects incoming buyer messages and translates his replies politely and reliably even offline.",
            behavioralQualities = listOf(
                "Copies incoming WhatsApp messages in Arabic or Spanish and relies on Auto-Detect.",
                "Values large, clearly labeled buttons, predictable history lists, and starred favorites for repeat shipping phrases.",
                "Prefers Neutral or Formal registers for clear, respectful business communication."
            ),
            frustrations = listOf(
                "Bangla-only translators force him to juggle separate apps whenever buyers write in Arabic or Spanish.",
                "Apps fail completely with blank error screens inside warehouses with poor connectivity.",
                "Dense jargon or tiny icon-only controls make it hard to tell what a button does at a glance."
            ),
            goalsAndMotivations = listOf(
                "Respond promptly to international buyers in their own language with professional courtesy.",
                "Keep critical shipment confirmation phrases saved in Starred History for 1-tap reuse.",
                "Trust that an offline fallback still works when mobile data drops."
            ),
            productTasks = listOf(
                "Select Auto-Detect source language and paste an incoming foreign buyer message.",
                "Translate his Bangla reply into Spanish or Arabic using Neutral/Formal tone.",
                "Star key business translations in History for instant reuse during negotiations."
            ),
            attitudeMindset = "Practical, outcome-focused, and intolerant of hidden menus or ambiguous states. Appreciates clear labels, honest online/offline indicators, and zero cognitive clutter.",
            researchQuotes = listOf(
                "\"When a buyer in Jeddah texts me in Arabic, I don't even know which keyboard it is—Auto-Detect saves me ten minutes.\"",
                "\"I just need big clear buttons and my saved phrases right where I expect them, even when my signal drops.\""
            ),
            samplePhrase = "السلام عليكم، هل يمكننا تأكيد موعد شحن البضاعة هذا الأسبوع؟",
            sampleSourceCode = TargetLanguage.AUTO_DETECT.code,
            sampleTargetCode = TargetLanguage.BANGLA.code,
            sampleTone = Tone.FORMAL
        ),
        UserPersona(
            id = "persona_elena",
            name = "Elena Vance",
            age = 29,
            occupation = "Documentary Filmmaker & Field Researcher",
            location = "Kolkata & Dhaka (Traveling)",
            tagline = "Subtitles miss half the story—street slang and nuance are where the truth lives.",
            segmentLabel = "Field Researchers & Expat Creatives",
            avatarKey = "elena",
            bio = "Elena directs short documentaries across West Bengal and Bangladesh, interviewing musicians, rickshaw pullers, and university students. Standard phrasebooks leave her clueless when interviewees use vivid street slang, Dhaka vs. Kolkata regionalisms, or sharp sarcasm.",
            behavioralQualities = listOf(
                "Reads the Literal Word-by-Word card and Cultural Insights more closely than the main output.",
                "Uses source-text TTS playback and Phrasebook street/regional categories on location.",
                "Cross-checks Dhaka and Kolkata lexical differences in the Spoken Guide."
            ),
            frustrations = listOf(
                "Polite AI filters refuse to translate raw street idioms or sanitize emotional expressions into bland prose.",
                "Translators hide literal structure, making it impossible to learn how metaphors are built in Bangla.",
                "Hard to distinguish whether an expression is Dhaka slang, Kolkata colloquial, or formal literary phrasing."
            ),
            goalsAndMotivations = listOf(
                "Capture interviewees' authentic voice without flattening humor, grit, or regional identity.",
                "Learn genuine everyday spoken vocabulary and idioms directly from field transcripts.",
                "Share accurate bilingual notes and literal nuances with her editing team."
            ),
            productTasks = listOf(
                "Transcribe field Bangla into the input box and study the Literal & Cultural Insights cards.",
                "Browse Uncensored Slang & Regional categories in the Phrasebook and open them in Translator.",
                "Compare Dhaka vs. Kolkata terms inside the Spoken Bangla Guide tab."
            ),
            attitudeMindset = "Curious, detail-obsessed, and fiercely protective of linguistic authenticity. Values depth, transparency about dialect detection, and unvarnished cultural honesty.",
            researchQuotes = listOf(
                "\"If an interviewee uses raw street slang to express frustration, censoring it destroys the emotional truth of the scene.\"",
                "\"Seeing the word-by-word literal meaning right underneath the fluent translation is like having a local co-producer in my pocket.\""
            ),
            samplePhrase = "আরে ধুর, এইসব ফালতু ঝামেলায় মাথা গরম করে লাভ নাই, চল চা খাই।",
            sampleSourceCode = TargetLanguage.BANGLA.code,
            sampleTargetCode = TargetLanguage.ENGLISH_US.code,
            sampleTone = Tone.CASUAL
        )
    )

    private val _personas = MutableStateFlow<List<UserPersona>>(defaultPersonas)
    val personas: StateFlow<List<UserPersona>> = _personas.asStateFlow()

    val avatarOptions: List<Pair<String, String>> = listOf(
        "tariq" to "Tariq (Tech)",
        "maya" to "Maya (Student)",
        "rahim" to "Rahim (Business)",
        "elena" to "Elena (Creative)"
    )

    @DrawableRes
    fun resolveAvatarRes(avatarKey: String): Int = when (avatarKey) {
        "tariq" -> R.drawable.img_persona_tariq
        "maya" -> R.drawable.img_persona_maya
        "rahim" -> R.drawable.img_persona_rahim
        "elena" -> R.drawable.img_persona_elena
        else -> R.drawable.img_persona_tariq
    }

    internal fun resolveSegmentForPersona(personaId: String) =
        StpStrategyRepository.resolveSegmentForPersona(personaId)

    internal fun resolveTargetTierForPersona(personaId: String) =
        StpStrategyRepository.resolveTargetTierForSegment(
            StpStrategyRepository.resolveSegmentForPersona(personaId).id
        )

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            loadPersonas()
        }
    }

    private fun loadPersonas() {
        val raw = prefs?.getString(KEY_CUSTOM_PERSONAS, null)
        val customList = mutableListOf<UserPersona>()
        if (!raw.isNullOrBlank()) {
            try {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    customList.add(fromJson(obj))
                }
            } catch (_: Exception) {
                // Keep defaults if corrupted
            }
        }
        _personas.value = defaultPersonas + customList
    }

    fun addCustomPersona(persona: UserPersona) {
        val currentCustom = _personas.value.filter { it.isCustom }
        val updatedCustom = currentCustom + persona.copy(isCustom = true)
        saveCustomPersonas(updatedCustom)
        _personas.value = defaultPersonas + updatedCustom
    }

    fun deleteCustomPersona(id: String) {
        val updatedCustom = _personas.value.filter { it.isCustom && it.id != id }
        saveCustomPersonas(updatedCustom)
        _personas.value = defaultPersonas + updatedCustom
    }

    private fun saveCustomPersonas(customList: List<UserPersona>) {
        val arr = JSONArray()
        customList.forEach { arr.put(toJson(it)) }
        prefs?.edit()?.putString(KEY_CUSTOM_PERSONAS, arr.toString())?.apply()
    }

    private fun toJson(p: UserPersona): JSONObject = JSONObject().apply {
        put("id", p.id)
        put("name", p.name)
        put("age", p.age)
        put("occupation", p.occupation)
        put("location", p.location)
        put("tagline", p.tagline)
        put("segmentLabel", p.segmentLabel)
        put("avatarKey", p.avatarKey)
        put("bio", p.bio)
        put("behavioralQualities", JSONArray(p.behavioralQualities))
        put("frustrations", JSONArray(p.frustrations))
        put("goalsAndMotivations", JSONArray(p.goalsAndMotivations))
        put("productTasks", JSONArray(p.productTasks))
        put("attitudeMindset", p.attitudeMindset)
        put("researchQuotes", JSONArray(p.researchQuotes))
        put("samplePhrase", p.samplePhrase)
        put("sampleSourceCode", p.sampleSourceCode)
        put("sampleTargetCode", p.sampleTargetCode)
        put("sampleTone", p.sampleTone.name)
    }

    private fun fromJson(obj: JSONObject): UserPersona {
        fun jsonArrayToList(key: String): List<String> {
            val arr = obj.optJSONArray(key) ?: return emptyList()
            return buildList {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i).trim()
                    if (v.isNotEmpty()) add(v)
                }
            }
        }
        val toneName = obj.optString("sampleTone", Tone.CASUAL.name)
        val parsedTone = Tone.entries.firstOrNull { it.name == toneName } ?: Tone.CASUAL

        return UserPersona(
            id = obj.optString("id", "custom_${System.currentTimeMillis()}"),
            isCustom = true,
            name = obj.optString("name", "Custom Persona"),
            age = obj.optInt("age", 28),
            occupation = obj.optString("occupation", "Product User"),
            location = obj.optString("location", "Global"),
            tagline = obj.optString("tagline", ""),
            segmentLabel = obj.optString("segmentLabel", "Custom Audience Group"),
            avatarKey = obj.optString("avatarKey", "tariq"),
            bio = obj.optString("bio", ""),
            behavioralQualities = jsonArrayToList("behavioralQualities"),
            frustrations = jsonArrayToList("frustrations"),
            goalsAndMotivations = jsonArrayToList("goalsAndMotivations"),
            productTasks = jsonArrayToList("productTasks"),
            attitudeMindset = obj.optString("attitudeMindset", ""),
            researchQuotes = jsonArrayToList("researchQuotes"),
            samplePhrase = obj.optString("samplePhrase", "Hello! How are you doing today?"),
            sampleSourceCode = obj.optString("sampleSourceCode", TargetLanguage.ENGLISH_US.code),
            sampleTargetCode = obj.optString("sampleTargetCode", TargetLanguage.BANGLA.code),
            sampleTone = parsedTone
        )
    }
}
