package com.example.banglatranslator.data

import com.example.banglatranslator.model.CausalChainNode
import com.example.banglatranslator.model.CausalPrincipleSpec
import com.example.banglatranslator.model.CausalPsychologyPillar
import com.example.banglatranslator.model.PhraseMomentInsight
import com.example.banglatranslator.model.PhrasebookEntry
import com.example.banglatranslator.model.TargetLanguage
import com.example.banglatranslator.model.Tone
import com.example.banglatranslator.model.ToneStoryVignette
import com.example.banglatranslator.model.TranslationCausalChain
import com.example.banglatranslator.model.TranslationResult

/**
 * Internal Behavioral Psychology Engine:
 * Storytelling, Multi-Factor Causal Attribution & Conceptual Models.
 *
 * Synthesizes plain-English causal chains for Translator outputs and real-life
 * story vignettes for Phrasebook tones without exposing academic jargon.
 */
object CausalStoryRepository {

    val principleSpecs: List<CausalPrincipleSpec> = listOf(
        CausalPrincipleSpec(
            pillar = CausalPsychologyPillar.STORYTELLING_SCAFFOLDING,
            commonMisconception = "Learners memorize isolated phrase definitions without knowing who actually uses them or when they sound awkward.",
            bhashaAiSolution = "PhrasebookToneStoryBanner and PhraseMomentExpander attach vivid Dhaka/Bengal stories and speaker relationships to slang, idioms, and tones.",
            primarySurface = "Phrasebook Screen (Tone Story Spotlight & Entry Moments)",
            successMetric = "Higher phrase recall & confident 'Try in Translator' transfers."
        ),
        CausalPrincipleSpec(
            pillar = CausalPsychologyPillar.MULTI_FACTOR_CAUSATION,
            commonMisconception = "Single-cause fallacy: assuming one literal word mismatch caused an unexpected translation instead of a chain of social & grammar cues.",
            bhashaAiSolution = "MultiFactorCausalChainCard breaks every output into 3 linked factors: Listener Relationship, Meaning-vs-Literal Shift, and Cultural/Dialect Context.",
            primarySurface = "Cultural Translator Screen ('Why This Phrasing Works' Card)",
            successMetric = "Reduced unexpected tone complaints & faster register self-correction."
        ),
        CausalPrincipleSpec(
            pillar = CausalPsychologyPillar.CONCEPTUAL_MODEL_BUILDER,
            commonMisconception = "Naive mental model: treating Bangla translation like 1:1 English word replacement rather than a living social register system.",
            bhashaAiSolution = "Interactive 'What if one link changes?' counterfactual button lets learners flip tone/relationship and watch verb endings + pronouns adapt live.",
            primarySurface = "Translator Output Counterfactual Preview & Phrasebook Register Contrasts",
            successMetric = "Sustained repeat tone exploration across Casual, Neutral, and Formal modes."
        )
    )

    val toneStoryVignettes: List<ToneStoryVignette> = listOf(
        ToneStoryVignette(
            id = "story_casual_campus",
            categoryKey = "genz",
            tone = Tone.CASUAL,
            scenarioTitle = "Campus Tea Stall Before Finals",
            speakerContext = "Close friends · Dhaka University TSC",
            storyText = "Two friends sit over cha the night before an exam. Using 'প্যারা নাই, চিল!' immediately lowers tension — formal Bangla would sound distant or sarcastic here.",
            sampleBangla = "দোস্ত, প্যারা নাই, চিল! কালকে কোপ দিয়া আসব।",
            sampleEnglish = "Bro, no stress, just chill! We'll crush it tomorrow.",
            toneShiftContrast = "To a professor, drop slang & switch to Formal: 'চিন্তা করবেন না স্যার, ভালো প্রস্তুতি নিয়েছি।'"
        ),
        ToneStoryVignette(
            id = "story_neutral_market",
            categoryKey = "banglish",
            tone = Tone.NEUTRAL,
            scenarioTitle = "Checking With a Coworker on Slack",
            speakerContext = "Peer colleagues · Everyday urban chat",
            storyText = "Colleagues in Dhaka naturally weave English tech or office nouns into smooth Bangla verbs. Pure textbook Bangla feels stiff, while pure street slang feels unprofessional.",
            sampleBangla = "ফাইলটা একটু আপডেট করে পাঠাও তো, মিটিংয়ে লাগবে।",
            sampleEnglish = "Update that file a bit and send it over, we need it in the meeting.",
            toneShiftContrast = "To your director, shift 'পাঠাও' to Formal 'পাঠিয়ে দেবেন' with আপনি (Apni)."
        ),
        ToneStoryVignette(
            id = "story_formal_elder",
            categoryKey = "idiom",
            tone = Tone.FORMAL,
            scenarioTitle = "Speaking With an Elder or In-Law",
            speakerContext = "Respectful family or formal visit",
            storyText = "When addressing an elder aunt or uncle, pronoun choice ('আপনি') and verb endings carry all the warmth and respect—changing even one verb ending changes how polite you sound.",
            sampleBangla = "আপনি কি চা খাবেন, নাকি একটু বিশ্রাম নেবেন?",
            sampleEnglish = "Would you like some tea, or would you prefer to rest for a moment?",
            toneShiftContrast = "With a younger sibling, those same words shorten to Casual 'তুই কি চা খাবি?'"
        ),
        ToneStoryVignette(
            id = "story_slang_hangout",
            categoryKey = "slang",
            tone = Tone.CASUAL,
            scenarioTitle = "Hyping Up a Friend's Concert Night",
            speakerContext = "Close hangout · Banani / Dhanmondi cafe",
            storyText = "Everyday Bangla words flip meaning through context—'অস্থির' literally means restless, yet friends use it to praise amazing energy or music.",
            sampleBangla = "আজকের ক্যাফেটার পরিবেশটা সত্যি অস্থির ছিল!",
            sampleEnglish = "The vibe at today's cafe was seriously incredible!",
            toneShiftContrast = "In a formal review, replace 'অস্থির' with Neutral/Formal 'দারুণ' or 'চমৎকার'."
        ),
        ToneStoryVignette(
            id = "story_regional_sylhet_ctg",
            categoryKey = "regional",
            tone = Tone.CASUAL,
            scenarioTitle = "Instant Warmth Outside Dhaka",
            speakerContext = "Local shopkeeper or regional relatives",
            storyText = "Switching even a single regional greeting or particle builds instant hometown rapport because dialect signals shared roots, not carelessness.",
            sampleBangla = "কেমন আছেন ভাই? বাড়ির সবাই ভালো তো?",
            sampleEnglish = "How are you brother? Everyone back home doing well?",
            toneShiftContrast = "Regional phrasing shines with locals; stick to Standard Neutral in formal documents."
        ),
        ToneStoryVignette(
            id = "story_filler_chat",
            categoryKey = "filler",
            tone = Tone.NEUTRAL,
            scenarioTitle = "Sounding Natural Mid-Conversation",
            speakerContext = "Everyday phone call · Natural pacing",
            storyText = "Native speakers rarely pause in silence; soft conversational fillers like 'আসলে' or 'মানে' signal thoughtfulness and keep the tone approachable.",
            sampleBangla = "আসলে ব্যাপারটা হচ্ছে কী, একটু সময় লাগবে।",
            sampleEnglish = "Actually the thing is, it's going to take a little time.",
            toneShiftContrast = "Keep fillers light in Formal speeches, where concise phrasing sounds sharper."
        ),
        ToneStoryVignette(
            id = "story_interjection_reaction",
            categoryKey = "interjection",
            tone = Tone.CASUAL,
            scenarioTitle = "Reacting to Surprising Good News",
            speakerContext = "Family group chat · Genuine emotion",
            storyText = "Short one-word reactions express disbelief, relief, or delight faster than full sentences—pitch and relationship decide whether it feels playful or rude.",
            sampleBangla = "আরে বাহ! এটা তো দারুণ খবর দিলে!",
            sampleEnglish = "Oh wow! That's awesome news you just shared!",
            toneShiftContrast = "With elders, soften playful exclamations to respectful 'মাশাআল্লাহ / দারুণ খবর!'"
        ),
        ToneStoryVignette(
            id = "story_uncensored_honest",
            categoryKey = "uncensored",
            tone = Tone.CASUAL,
            scenarioTitle = "Decoding Raw Street Expressions Safely",
            speakerContext = "Understanding movies, drama & real speech",
            storyText = "Uncensored street phrases pop up constantly in Bangla cinema and heated banter. Knowing the backstory helps you recognize tone without accidentally using it with elders.",
            sampleBangla = "এত ফালতু প্যাঁচাল বাদ দিয়ে আসল কথা বলো।",
            sampleEnglish = "Drop the pointless rambling and get to the real point.",
            toneShiftContrast = "To keep it respectful at work, rephrase as Formal: 'মূল বিষয়ে আসুন, দয়া করে।'"
        )
    )

    fun storyForCategory(category: String?, preferredTone: Tone? = null): ToneStoryVignette {
        if (preferredTone != null && category == null) {
            toneStoryVignettes.firstOrNull { it.tone == preferredTone }?.let { return it }
        }
        if (category != null) {
            toneStoryVignettes.firstOrNull { it.categoryKey == category }?.let { return it }
        }
        return toneStoryVignettes.first()
    }

    fun buildCausalChain(result: TranslationResult): TranslationCausalChain {
        val toneActor = when (result.tone) {
            Tone.FORMAL -> "Elder, colleague, or polite request (আপনি / Apni)"
            Tone.CASUAL -> "Close friend, sibling, or peer (তুই / তুমি)"
            Tone.NEUTRAL -> "Everyday conversation (Standard Neutral)"
        }
        val toneCause = when (result.tone) {
            Tone.FORMAL -> "Respectful verb endings and courteous pronouns were chosen so the listener feels honored, not bossed around."
            Tone.CASUAL -> "Shorter, relaxed phrasing was chosen to sound warm and natural rather than stiff or textbook-heavy."
            Tone.NEUTRAL -> "Balanced everyday grammar avoids sounding either overly strict or too slangy for mixed company."
        }

        val hasDistinctLiteral = result.literal.isNotBlank() &&
            !result.literal.equals(result.translation, ignoreCase = true)
        val meaningValue = if (hasDistinctLiteral) {
            "Adapted word order & natural idiom"
        } else {
            "Direct meaning in ${result.targetLanguage.displayName}"
        }
        val meaningCause = if (hasDistinctLiteral) {
            "Word-by-word would read \"${result.literal.take(70)}\", so phrasing was reshaped to carry natural intent."
        } else {
            "Sentence order shifts between English (SVO) and Bangla (SOV) so the main action lands cleanly at the end."
        }

        val dialectLabel = result.detectedDialect?.takeIf { it.isNotBlank() }
            ?: if (result.targetLanguage == TargetLanguage.BANGLA || result.isBanglaToTarget) {
                "Cultural context & clarity"
            } else {
                "${result.targetLanguage.displayName} nuance"
            }
        val firstNote = result.notes.firstOrNull()?.takeIf { it.isNotBlank() }
        val contextCause = firstNote
            ?: "Together with relationship and word order, cultural etiquette locks in why this exact version feels right."

        val counterfactualTone = when (result.tone) {
            Tone.FORMAL -> Tone.CASUAL
            Tone.CASUAL -> Tone.FORMAL
            Tone.NEUTRAL -> Tone.FORMAL
        }
        val counterfactualPrompt = when (counterfactualTone) {
            Tone.CASUAL -> "If you said this to a close friend instead, pronouns and verb endings would shorten right away."
            Tone.FORMAL -> "If you addressed a respected elder or manager instead, verbs would lengthen into polite আপনি (Apni) forms."
            Tone.NEUTRAL -> "Switching to Neutral softens extremes for everyday conversation."
        }

        return TranslationCausalChain(
            summaryHeadline = "3 linked cues shaped this ${result.tone.label.lowercase()} phrasing",
            nodes = listOf(
                CausalChainNode(
                    stepNumber = 1,
                    factorLabel = "Who you're talking to",
                    factorValue = toneActor,
                    causeExplanation = toneCause
                ),
                CausalChainNode(
                    stepNumber = 2,
                    factorLabel = "Meaning vs. literal words",
                    factorValue = meaningValue,
                    causeExplanation = meaningCause
                ),
                CausalChainNode(
                    stepNumber = 3,
                    factorLabel = "Situation & cultural flow",
                    factorValue = dialectLabel,
                    causeExplanation = contextCause
                )
            ),
            counterfactualPrompt = counterfactualPrompt,
            counterfactualTone = counterfactualTone,
            counterfactualButtonLabel = "What if: Try ${counterfactualTone.label} Tone"
        )
    }

    fun buildPhraseMoment(entry: PhrasebookEntry): PhraseMomentInsight {
        val whenUsed = when (entry.category.lowercase()) {
            "genz" -> "Used among young Dhaka friends, dorm mates, or group chats"
            "slang" -> "Casual banter with peers who know the inside context"
            "idiom" -> "Storytelling or witty commentary when literal words fall short"
            "banglish" -> "Natural office, campus, and WhatsApp everyday blending"
            "regional" -> "Warm regional speech showing hometown familiarity"
            "filler" -> "Natural pause-bridges during live spoken Bangla"
            "interjection" -> "Spontaneous reactions in family or friend conversations"
            "uncensored" -> "Raw street expression heard in dramas, banter, or heated moments"
            else -> "Everyday spoken Bangla conversation"
        }

        val storySnippet = buildString {
            if (!entry.note.isNullOrBlank()) {
                append(entry.note)
            } else {
                append("Speakers choose \"${entry.bangla}\" when direct English wording would feel flat.")
            }
            if (!entry.example.isNullOrBlank()) {
                append(" Real moment: \"${entry.example}\"")
            }
        }

        val registerShiftHint = when (entry.category.lowercase()) {
            "genz", "slang", "uncensored" ->
                "Keep with close friends—for elders or work, tap 'Try in Translator' and switch to Formal."
            "idiom" ->
                "Meaning comes from the cultural picture as a whole rather than translating each word literally."
            "regional" ->
                "Changing region or switching to Dhaka Neutral shifts accent particles while keeping the warm intent."
            else ->
                "Pronoun choice (তুমি vs. আপনি) at the end of the sentence changes how formal the exact same idea feels."
        }

        return PhraseMomentInsight(
            whenUsed = whenUsed,
            storySnippet = storySnippet,
            registerShiftHint = registerShiftHint
        )
    }
}
