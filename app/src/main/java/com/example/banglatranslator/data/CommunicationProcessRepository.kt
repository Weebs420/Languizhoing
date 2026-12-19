package com.example.banglatranslator.data

import android.content.Context
import android.content.SharedPreferences
import com.example.banglatranslator.model.TargetLanguage
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.model.TranslationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class NoiseSeverity {
    INFO,
    CAUTION,
    HIGH
}

enum class NoiseFixAction {
    OPEN_OFFLINE_PACKS,
    SWITCH_TONE_CASUAL,
    SWITCH_TONE_FORMAL,
    OPEN_URGENT_CARDS,
    OPEN_FEEDBACK
}

data class CommunicationNoiseAlert(
    val id: String,
    val title: String,
    val explanation: String,
    val severity: NoiseSeverity,
    val fixLabel: String? = null,
    val fixAction: NoiseFixAction? = null
)

data class CommunicationElementSummary(
    val number: Int,
    val name: String,
    val definition: String,
    val appRole: String
)

data class CommunicationFlowSnapshot(
    val senderRole: String,
    val sourceText: String,
    val encodingLabel: String,
    val registerLabel: String,
    val scriptHint: String,
    val messageText: String,
    val targetLanguageLabel: String,
    val decodingLiteral: String,
    val decodingPronunciation: String?,
    val decodingNotes: List<String>,
    val receiverLabel: String,
    val receiverTone: Tone,
    val noiseAlerts: List<CommunicationNoiseAlert>,
    val clarityScorePercent: Int,
    val isFeedbackPositive: Boolean?
) {
    fun toShareableSummary(): String = buildString {
        appendLine("Bhasha AI — 8-Element Communication Check")
        appendLine("Clarity Score: $clarityScorePercent%")
        appendLine()
        appendLine("1. Sender: $senderRole")
        appendLine("2. Encoding: $encodingLabel · $registerLabel ($scriptHint)")
        appendLine("3. Message: ${messageText.ifBlank { "No translation generated yet" }}")
        appendLine("4. Media: Text / Audio / Live Mic / Share Card / Document Studio")
        appendLine("5. Decoding: ${decodingLiteral.ifBlank { "Literal & cultural notes appear after translation" }}")
        appendLine("6. Receiver: $receiverLabel (${receiverTone.label})")
        val fb = when (isFeedbackPositive) {
            true -> "Marked natural / helpful"
            false -> "Flagged for adjustment"
            null -> "Awaiting response"
        }
        appendLine("7. Feedback: $fb")
        val noiseText = if (noiseAlerts.isEmpty()) {
            "Clear signal — no major interference detected"
        } else {
            noiseAlerts.joinToString("; ") { it.title }
        }
        append("8. Noise: $noiseText")
    }
}

object CommunicationProcessRepository {
    private const val PREFS_NAME = "comm_process_prefs"
    private const val KEY_SENDER_ROLE = "sender_role"
    private const val KEY_LAST_CHANNEL = "last_channel"

    private var prefs: SharedPreferences? = null

    val senderRoles: List<String> = listOf(
        "Everyday Speaker",
        "Traveler",
        "Family Member",
        "Student / Colleague",
        "Care / Helper"
    )

    val canonicalElements: List<CommunicationElementSummary> = listOf(
        CommunicationElementSummary(
            number = 1,
            name = "Sender",
            definition = "Creates the message.",
            appRole = "You set the intent and speaker role before translating."
        ),
        CommunicationElementSummary(
            number = 2,
            name = "Encoding",
            definition = "Converts ideas into symbols.",
            appRole = "Maps ideas into Bangla script, Banglish, or 16+ scripts and honorifics."
        ),
        CommunicationElementSummary(
            number = 3,
            name = "Message",
            definition = "Actual information.",
            appRole = "The translated meaning preserved beyond word-for-word literalism."
        ),
        CommunicationElementSummary(
            number = 4,
            name = "Media",
            definition = "Communication channel.",
            appRole = "Send via text copy, audio speech, dual-mic live chat, share card, or doc studio."
        ),
        CommunicationElementSummary(
            number = 5,
            name = "Decoding",
            definition = "Interpreting the message.",
            appRole = "Literal word-by-word gloss, pronunciation cues, and cultural notes."
        ),
        CommunicationElementSummary(
            number = 6,
            name = "Receiver",
            definition = "Target audience.",
            appRole = "Matches Apni (elder/boss), Tumi (everyday), or Tui (close peer)."
        ),
        CommunicationElementSummary(
            number = 7,
            name = "Feedback",
            definition = "Customer response.",
            appRole = "Quick thumbs, nuance correction strip, and detailed feedback logs."
        ),
        CommunicationElementSummary(
            number = 8,
            name = "Noise",
            definition = "Interference or disturbance.",
            appRole = "Flags Banglish ambiguity, dialect shifts, offline gaps, or tone mismatches."
        )
    )

    private val _selectedSenderRole = MutableStateFlow(senderRoles.first())
    val selectedSenderRole: StateFlow<String> = _selectedSenderRole.asStateFlow()

    private val _lastUsedMediaChannel = MutableStateFlow("Text Copy")
    val lastUsedMediaChannel: StateFlow<String> = _lastUsedMediaChannel.asStateFlow()

    private val informalMarkers = listOf(
        "bro", "bhai", "dost", "mama", "chill", "para", "প্যারা", "চিল", "কোপ",
        "মামা", "তুই", "তোর", "দোস্ত", "বস", "dude", "bruh", "lol", "omg", "wtf", "lit"
    )

    private val formalMarkers = listOf(
        "sir", "madam", "boss", "doctor", "professor", "please", "kindly", "respect",
        "স্যার", "ম্যাডাম", "আপনি", "আপনার", "দয়া করে", "অনুগ্রহ", "ধন্যবাদ", "শ্রদ্ধা"
    )

    fun init(context: Context) {
        if (prefs != null) return
        val store = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = store
        val savedRole = store.getString(KEY_SENDER_ROLE, null)
        if (!savedRole.isNullOrBlank() && savedRole in senderRoles) {
            _selectedSenderRole.value = savedRole
        }
        val savedChannel = store.getString(KEY_LAST_CHANNEL, null)
        if (!savedChannel.isNullOrBlank()) {
            _lastUsedMediaChannel.value = savedChannel
        }
    }

    fun setSenderRole(role: String) {
        _selectedSenderRole.value = role
        prefs?.edit()?.putString(KEY_SENDER_ROLE, role)?.apply()
    }

    fun recordMediaChannel(channel: String) {
        _lastUsedMediaChannel.value = channel
        prefs?.edit()?.putString(KEY_LAST_CHANNEL, channel)?.apply()
    }

    fun receiverLabelForTone(tone: Tone): String = when (tone) {
        Tone.FORMAL -> "Elder, Boss or Stranger (আপনি)"
        Tone.NEUTRAL -> "Everyday Adult or Friend (তুমি)"
        Tone.CASUAL -> "Close Peer or Youth (তুই)"
    }

    fun registerLabelForTone(tone: Tone): String = when (tone) {
        Tone.FORMAL -> "Formal · আপনি (Apni)"
        Tone.NEUTRAL -> "Neutral · তুমি (Tumi)"
        Tone.CASUAL -> "Casual · তুই (Tui)"
    }

    fun analyzeFlow(
        senderRole: String,
        sourceText: String,
        sourceLanguage: TargetLanguage,
        targetLanguage: TargetLanguage,
        tone: Tone,
        result: TranslationResult?,
        isFeedbackPositive: Boolean?,
        downloadedPacksCount: Int
    ): CommunicationFlowSnapshot {
        val cleanSource = sourceText.trim()
        val hasBanglaChars = cleanSource.any { it in '\u0980'..'\u09FF' }
        val hasLatinChars = cleanSource.any { it in 'a'..'z' || it in 'A'..'Z' }
        val isMixedBanglish = hasBanglaChars && hasLatinChars
        val isPureBanglishGuess = !hasBanglaChars && hasLatinChars && sourceLanguage == TargetLanguage.BANGLA

        val scriptHint = when {
            cleanSource.isBlank() -> "No input entered yet"
            isMixedBanglish -> "Mixed Bangla + Latin (Banglish)"
            isPureBanglishGuess -> "Latin phonetic Banglish"
            hasBanglaChars -> "Bangla Unicode script"
            else -> "${sourceLanguage.displayName} script"
        }

        val activeTarget = result?.targetLanguage ?: targetLanguage
        val activeSourceLabel = result?.detectedSourceLanguage ?: sourceLanguage.displayName
        val encodingLabel = "$activeSourceLabel → ${activeTarget.displayName}"

        val noiseAlerts = buildList {
            // 1. Mixed script / phonetic Banglish ambiguity
            if (isMixedBanglish || isPureBanglishGuess) {
                add(
                    CommunicationNoiseAlert(
                        id = "banglish_ambiguity",
                        title = "Mixed script / Banglish ambiguity",
                        explanation = "Romanized Bangla spellings vary widely across speakers, which can distort literal decoding. Double-check the pronunciation and notes.",
                        severity = NoiseSeverity.CAUTION,
                        fixLabel = "Suggest Improvement",
                        fixAction = NoiseFixAction.OPEN_FEEDBACK
                    )
                )
            }

            // 2. Regional dialect variation
            val dialect = result?.detectedDialect
            if (!dialect.isNullOrBlank()) {
                add(
                    CommunicationNoiseAlert(
                        id = "dialect_shift",
                        title = "Regional dialect detected: $dialect",
                        explanation = "Regional idioms carry local nuance that listeners outside the region may decode differently unless clarified.",
                        severity = NoiseSeverity.INFO,
                        fixLabel = "Offline Packs",
                        fixAction = NoiseFixAction.OPEN_OFFLINE_PACKS
                    )
                )
            }

            // 3. Offline / fallback mode risk
            if (result != null && !result.isGeminiPowered) {
                add(
                    CommunicationNoiseAlert(
                        id = "offline_engine_noise",
                        title = if (downloadedPacksCount == 0) {
                            "Offline fallback without packs"
                        } else {
                            "Local engine used (network bypassed)"
                        },
                        explanation = if (downloadedPacksCount == 0) {
                            "Core cloud nuance was unavailable and no offline regional packs are downloaded yet."
                        } else {
                            "Translated locally. Uncommon slang or long clauses may carry slightly less context."
                        },
                        severity = if (downloadedPacksCount == 0) NoiseSeverity.HIGH else NoiseSeverity.CAUTION,
                        fixLabel = "Offline Packs",
                        fixAction = NoiseFixAction.OPEN_OFFLINE_PACKS
                    )
                )
            }

            // 4. Tone / receiver mismatch detection
            val lower = cleanSource.lowercase()
            val hasInformalCue = informalMarkers.any { lower.contains(it) }
            val hasFormalCue = formalMarkers.any { lower.contains(it) }
            if (hasInformalCue && tone == Tone.FORMAL) {
                add(
                    CommunicationNoiseAlert(
                        id = "tone_clash_formal",
                        title = "Casual words paired with Formal receiver",
                        explanation = "Your message includes street/peer cues, but the receiver is set to Formal (আপনি). That contrast can sound stiff or awkward.",
                        severity = NoiseSeverity.CAUTION,
                        fixLabel = "Switch to Casual",
                        fixAction = NoiseFixAction.SWITCH_TONE_CASUAL
                    )
                )
            } else if (hasFormalCue && tone == Tone.CASUAL) {
                add(
                    CommunicationNoiseAlert(
                        id = "tone_clash_casual",
                        title = "Respectful cue paired with Casual receiver",
                        explanation = "Words like \"please\" or \"sir\" clash with Casual (তুই) and could feel disrespectful to an elder or boss.",
                        severity = NoiseSeverity.HIGH,
                        fixLabel = "Switch to Formal",
                        fixAction = NoiseFixAction.SWITCH_TONE_FORMAL
                    )
                )
            }

            // 5. Noisy environment reminder for long or urgent messages
            if (cleanSource.length > 110) {
                add(
                    CommunicationNoiseAlert(
                        id = "message_length_noise",
                        title = "Long message increases decoding load",
                        explanation = "In loud or stressful moments, listeners miss details in long paragraphs. Try Urgent Cards or break into short lines.",
                        severity = NoiseSeverity.INFO,
                        fixLabel = "Urgent Cards",
                        fixAction = NoiseFixAction.OPEN_URGENT_CARDS
                    )
                )
            }
        }

        val penalty = noiseAlerts.sumOf { alert ->
            when (alert.severity) {
                NoiseSeverity.HIGH -> 26
                NoiseSeverity.CAUTION -> 14
                NoiseSeverity.INFO -> 6
            }
        }
        val clarityScore = (100 - penalty).coerceIn(35, 100)

        return CommunicationFlowSnapshot(
            senderRole = senderRole,
            sourceText = cleanSource,
            encodingLabel = encodingLabel,
            registerLabel = registerLabelForTone(tone),
            scriptHint = scriptHint,
            messageText = result?.translation.orEmpty(),
            targetLanguageLabel = activeTarget.displayName,
            decodingLiteral = result?.literal.orEmpty(),
            decodingPronunciation = result?.pronunciation,
            decodingNotes = result?.notes.orEmpty(),
            receiverLabel = receiverLabelForTone(tone),
            receiverTone = tone,
            noiseAlerts = noiseAlerts,
            clarityScorePercent = clarityScore,
            isFeedbackPositive = isFeedbackPositive
        )
    }
}
