package com.example.banglatranslator.data

import com.example.banglatranslator.model.CapabilityRoadmapItem
import com.example.banglatranslator.model.ProductLevel
import com.example.banglatranslator.model.ProductLevelSpec
import com.example.banglatranslator.model.RoadmapActionTarget
import com.example.banglatranslator.model.RoadmapStage

/**
 * Internal-only Five Product Levels engine (Philip Kotler's framework).
 *
 * Maps what customers fundamentally seek (Core Benefit) through the tangible app
 * (Basic Product), table-stakes expectations (Expected Product), differentiating
 * competitive advantages (Augmented Product), and forward expansion (Potential Product).
 *
 * Product strategy metadata works internally; end users only see friendly,
 * actionable capability cards via [userFacingCapabilities].
 */
object ProductLevelsRepository {

    val levelSpecs: List<ProductLevelSpec> = listOf(
        ProductLevelSpec(
            level = ProductLevel.CORE_BENEFIT,
            title = "Core Benefit — Main Customer Need",
            customerPerspective = "Express myself authentically across Bangla and global languages without sounding robotic, censoring street emotion, or risking awkward social mistakes with elders and teammates.",
            mappedCapabilities = listOf(
                "Emotional & social safety when communicating across generations and cultures",
                "Effortless cross-border comprehension in <5 seconds on mobile",
                "Confidence to speak, read, and learn real living language"
            ),
            internalGuardrail = "Every UI decision and prompt directive must protect speed, authenticity, and honorific safety."
        ),
        ProductLevelSpec(
            level = ProductLevel.BASIC_PRODUCT,
            title = "Basic Product — Actual Functional Software",
            customerPerspective = "A mobile Android translation workspace accepting text/voice input and returning target-language text on screen.",
            mappedCapabilities = listOf(
                "Source composer + bilateral language selector + primary Translate CTA",
                "Dual-engine pipeline (Gemini 3.8 Flash cloud AI + local offline engine)",
                "Clean Material 3 mobile shell with bottom tab navigation"
            ),
            internalGuardrail = "Keep core translation permanently free and unobstructed."
        ),
        ProductLevelSpec(
            level = ProductLevel.EXPECTED_PRODUCT,
            title = "Expected Product — Normal Expected Features",
            customerPerspective = "Fast Any⇄Any Auto-Detect, 16+ languages, clipboard copy/paste, share, audio playback, saved history, and clean 48dp touch ergonomics.",
            mappedCapabilities = listOf(
                "16+ global languages with Auto-Detect & 1-tap swap direction (⇄)",
                "Persistent Translation History with search & Starred favorites",
                "Text-to-Speech (Listen), Copy confirmation, Share & Classic Bangla toggle",
                "Immediate unobtrusive feedback & >=48dp Fitts's Law touch targets"
            ),
            internalGuardrail = "Zero-latency visual feedback (<100ms) and seamless offline fallback on poor networks."
        ),
        ProductLevelSpec(
            level = ProductLevel.AUGMENTED_PRODUCT,
            title = "Augmented Product — Extra Differentiating Benefits",
            customerPerspective = "What makes this product unmistakably different from generic translators: cultural fluency, uncensored street truth, and structured learning.",
            mappedCapabilities = listOf(
                "3-Tier Bangla Honorific Calibration (Casual তুই · Neutral তুমি · Formal আপনি)",
                "Uncensored Banglish, Gen Z & Dhaka/Kolkata street slang fidelity",
                "4-Chunk Glass-Box Breakdown (Fluent Result, Phonetics, Literal Gloss, Cultural Insights)",
                "Curated Spoken Phrasebook, Oxford 3000/5000 Vocab, Spoken Grammar Guide & 1:1 Coaching"
            ),
            internalGuardrail = "Enforced on every translation via StpStrategyRepository.applyInternalCalibration()."
        ),
        ProductLevelSpec(
            level = ProductLevel.POTENTIAL_PRODUCT,
            title = "Potential Product — Future Improvements & Active Expansion",
            customerPerspective = "Next-generation multimodal, conversational, memory-retaining, and fully offline experiences turning a pocket translator into an all-terrain fluency companion.",
            mappedCapabilities = listOf(
                "Voice Speech-to-Text Dictation Input (hands-free multilingual speaking)",
                "Conversation Dual-Mic Split Mode (face-to-face two-speaker interpreter)",
                "Spaced-Repetition Oxford Vocab Flashcards (SM-2 memory retention)",
                "Offline Downloadable Language Packs (local lexicon packs per language)",
                "Next Horizon: Camera Menu/Sign OCR & Personalized Dialect Accent Coach"
            ),
            internalGuardrail = "Gradually graduate Potential Product capabilities into Augmented/Expected layers without bloating the primary translator screen."
        )
    )

    /**
     * Lightweight, user-friendly capability cards shown in the "What's New & Roadmap"
     * sheet—free of internal marketing taxonomy.
     */
    val userFacingCapabilities: List<CapabilityRoadmapItem> = listOf(
        CapabilityRoadmapItem(
            id = "cap_voice_stt",
            title = "Voice Speech-to-Text Input",
            subtitle = "Speak naturally into the mic pill to dictate Bangla, English, or global phrases hands-free.",
            stage = RoadmapStage.JUST_LAUNCHED,
            internalLevel = ProductLevel.POTENTIAL_PRODUCT,
            actionLabel = "Try Mic",
            actionTarget = RoadmapActionTarget.VOICE_INPUT
        ),
        CapabilityRoadmapItem(
            id = "cap_dual_mic",
            title = "Conversation Split-Screen Mode",
            subtitle = "Face-to-face dual-mic interpreter with optional 180° top-speaker rotation and instant audio playback.",
            stage = RoadmapStage.JUST_LAUNCHED,
            internalLevel = ProductLevel.POTENTIAL_PRODUCT,
            actionLabel = "Open Converse",
            actionTarget = RoadmapActionTarget.DUAL_MIC_CONVERSATION
        ),
        CapabilityRoadmapItem(
            id = "cap_srs_flashcards",
            title = "Spaced-Repetition Vocab Flashcards",
            subtitle = "Flip Oxford 3000/5000 cards and rate recall (Again / Hard / Good / Easy) to schedule smart daily reviews.",
            stage = RoadmapStage.JUST_LAUNCHED,
            internalLevel = ProductLevel.POTENTIAL_PRODUCT,
            actionLabel = "Study Cards",
            actionTarget = RoadmapActionTarget.VOCAB_FLASHCARDS
        ),
        CapabilityRoadmapItem(
            id = "cap_offline_packs",
            title = "Offline Downloadable Language Packs",
            subtitle = "Install compact on-device language packs so travel, trade, and everyday phrases work without signal.",
            stage = RoadmapStage.JUST_LAUNCHED,
            internalLevel = ProductLevel.POTENTIAL_PRODUCT,
            actionLabel = "Manage Packs",
            actionTarget = RoadmapActionTarget.OFFLINE_PACKS
        ),
        CapabilityRoadmapItem(
            id = "cap_honorific_tone",
            title = "3-Tier Honorific & Uncensored Tone",
            subtitle = "Switch Casual (তুই), Neutral (তুমি), and Formal (আপনি) registers with literal and cultural insights.",
            stage = RoadmapStage.LIVE_NOW,
            internalLevel = ProductLevel.AUGMENTED_PRODUCT,
            actionLabel = "Open Translator",
            actionTarget = RoadmapActionTarget.TRANSLATOR_TONE
        ),
        CapabilityRoadmapItem(
            id = "cap_spoken_guide",
            title = "Dhaka vs. Kolkata & Spoken Guide",
            subtitle = "Side-by-side spoken grammar rules, Sadhu vs. Cholito contrast, and regional vocabulary.",
            stage = RoadmapStage.LIVE_NOW,
            internalLevel = ProductLevel.AUGMENTED_PRODUCT,
            actionLabel = "Open Guide",
            actionTarget = RoadmapActionTarget.SPOKEN_GUIDE
        ),
        CapabilityRoadmapItem(
            id = "cap_camera_ocr_next",
            title = "Camera Sign & Menu Scanner",
            subtitle = "Point your camera at street signs, restaurant menus, or handwritten Bangla notes for instant overlays.",
            stage = RoadmapStage.NEXT_UP,
            internalLevel = ProductLevel.POTENTIAL_PRODUCT,
            actionLabel = "Explore Translator",
            actionTarget = RoadmapActionTarget.TRANSLATOR_TONE
        )
    )
}
