package com.example.banglatranslator.data

import com.example.banglatranslator.model.BrandDevelopmentStrategy
import com.example.banglatranslator.model.BrandStrategyAssessment
import com.example.banglatranslator.model.BrandStrategyFit
import com.example.banglatranslator.model.DocumentTemplateSample
import com.example.banglatranslator.model.LineExpansionStrategy
import com.example.banglatranslator.model.PocketCardCategory
import com.example.banglatranslator.model.PocketQuickCard
import com.example.banglatranslator.model.ProductLineCategory
import com.example.banglatranslator.model.ProductLineOverview
import com.example.banglatranslator.model.ProductMixOverview
import com.example.banglatranslator.model.ProductOfferingSpec
import com.example.banglatranslator.model.TargetLanguage
import com.example.banglatranslator.model.Tone

/**
 * Internal Product Line & Product Mix Registry:
 * Maps Bhasha AI's full Product Mix (width = 3 product lines) and documents
 * every Line Filling and Line Stretching (downward & upward) expansion.
 */
object ProductPortfolioRepository {

    val allOfferings: List<ProductOfferingSpec> = listOf(
        // Line 1: Translation Utilities
        ProductOfferingSpec(
            id = "tr_pocket_quick",
            name = "Pocket Quick Cards",
            line = ProductLineCategory.TRANSLATION_UTILITIES,
            strategy = LineExpansionStrategy.DOWNWARD_STRETCH,
            positioningLabel = "Zero-typing 1-tap basics",
            targetSegment = "First-time travelers & hands-busy commuters",
            appSurface = "Pocket Card sheet inside Translator utilities"
        ),
        ProductOfferingSpec(
            id = "tr_core_any",
            name = "Any⇄Any Cultural Translator",
            line = ProductLineCategory.TRANSLATION_UTILITIES,
            strategy = LineExpansionStrategy.CORE_BASELINE,
            positioningLabel = "Core everyday translator",
            targetSegment = "All daily Bangla & global bilingual users",
            appSurface = "Primary Translator screen"
        ),
        ProductOfferingSpec(
            id = "tr_converse_sos",
            name = "Converse Dual-Mic & Urgent SOS",
            line = ProductLineCategory.TRANSLATION_UTILITIES,
            strategy = LineExpansionStrategy.CORE_BASELINE,
            positioningLabel = "Voice & high-stakes aid",
            targetSegment = "Face-to-face speakers & travelers",
            appSurface = "Converse & Urgent SOS sheets"
        ),
        ProductOfferingSpec(
            id = "tr_offline_regional",
            name = "Regional Bangla Dialect Offline Packs",
            line = ProductLineCategory.TRANSLATION_UTILITIES,
            strategy = LineExpansionStrategy.LINE_FILLING,
            positioningLabel = "Regional dialect gap fill",
            targetSegment = "Travelers & families across Sylhet, Chattogram & Kolkata",
            appSurface = "Offline Packs sheet (Regional Dialects section)"
        ),
        ProductOfferingSpec(
            id = "tr_doc_studio",
            name = "Multi-Paragraph Document Studio",
            line = ProductLineCategory.TRANSLATION_UTILITIES,
            strategy = LineExpansionStrategy.UPWARD_STRETCH,
            positioningLabel = "Long-form structured workspace",
            targetSegment = "Professionals, students & cross-border teams",
            appSurface = "Doc Studio sheet inside Translator utilities"
        ),

        // Line 2: Reference & Self-Study
        ProductOfferingSpec(
            id = "st_phrasebook",
            name = "Uncensored Slang & Idiom Phrasebook",
            line = ProductLineCategory.REFERENCE_SELF_STUDY,
            strategy = LineExpansionStrategy.CORE_BASELINE,
            positioningLabel = "Authentic cultural reference",
            targetSegment = "Diaspora & colloquial learners",
            appSurface = "Phrases tab"
        ),
        ProductOfferingSpec(
            id = "st_vocab_sm2",
            name = "Oxford 3000/5000 & SM-2 Flashcards",
            line = ProductLineCategory.REFERENCE_SELF_STUDY,
            strategy = LineExpansionStrategy.CORE_BASELINE,
            positioningLabel = "Spaced repetition vocabulary",
            targetSegment = "Exam & fluency builders",
            appSurface = "Vocab tab"
        ),
        ProductOfferingSpec(
            id = "st_grammar_guide",
            name = "Spoken Grammar & Honorifics Guide",
            line = ProductLineCategory.REFERENCE_SELF_STUDY,
            strategy = LineExpansionStrategy.CORE_BASELINE,
            positioningLabel = "Politeness & register guide",
            targetSegment = "Heritage speakers & careful communicators",
            appSurface = "Guide tab"
        ),
        ProductOfferingSpec(
            id = "st_starter_kits",
            name = "Traveler & Fluency Starter Kits",
            line = ProductLineCategory.REFERENCE_SELF_STUDY,
            strategy = LineExpansionStrategy.LINE_FILLING,
            positioningLabel = "Curated workflow bridge",
            targetSegment = "New users picking a goal path",
            appSurface = "Kits sheet inside Translator"
        ),

        // Line 3: Coaching & Immersion Plans
        ProductOfferingSpec(
            id = "co_free",
            name = "Free Core Plan",
            line = ProductLineCategory.COACHING_PLANS,
            strategy = LineExpansionStrategy.CORE_BASELINE,
            positioningLabel = "৳0 / $0 forever",
            targetSegment = "Everyone needing core translation & essentials",
            appSurface = "Coach -> Subscription Plans"
        ),
        ProductOfferingSpec(
            id = "co_student_pass",
            name = "Student Lite / 7-Day Pass",
            line = ProductLineCategory.COACHING_PLANS,
            strategy = LineExpansionStrategy.DOWNWARD_STRETCH,
            positioningLabel = "৳79 / $0.99 per 7-day pass",
            targetSegment = "Students cramming or short 1-week travelers",
            appSurface = "Coach -> Subscription Plans"
        ),
        ProductOfferingSpec(
            id = "co_learner",
            name = "Learner Habit Plan",
            line = ProductLineCategory.COACHING_PLANS,
            strategy = LineExpansionStrategy.CORE_BASELINE,
            positioningLabel = "৳199 / $2.99 monthly",
            targetSegment = "Consistent daily self-learners",
            appSurface = "Coach -> Subscription Plans"
        ),
        ProductOfferingSpec(
            id = "co_coach",
            name = "Coach Feedback Plan",
            line = ProductLineCategory.COACHING_PLANS,
            strategy = LineExpansionStrategy.CORE_BASELINE,
            positioningLabel = "৳399 / $5.99 monthly",
            targetSegment = "Learners wanting group sessions & feedback",
            appSurface = "Coach -> Subscription Plans"
        ),
        ProductOfferingSpec(
            id = "co_career_sprint",
            name = "Career Sprint Plan",
            line = ProductLineCategory.COACHING_PLANS,
            strategy = LineExpansionStrategy.LINE_FILLING,
            positioningLabel = "৳549 / $7.99 monthly (Mid-tier fill)",
            targetSegment = "Job seekers, tech engineers & interview prep",
            appSurface = "Coach -> Subscription Plans"
        ),
        ProductOfferingSpec(
            id = "co_pro",
            name = "Pro Priority Plan",
            line = ProductLineCategory.COACHING_PLANS,
            strategy = LineExpansionStrategy.CORE_BASELINE,
            positioningLabel = "৳699 / $9.99 monthly",
            targetSegment = "High-touch accelerated fluency",
            appSurface = "Coach -> Subscription Plans"
        ),
        ProductOfferingSpec(
            id = "co_premium",
            name = "Premium Custom Plan",
            line = ProductLineCategory.COACHING_PLANS,
            strategy = LineExpansionStrategy.CORE_BASELINE,
            positioningLabel = "৳1,499+ / $19.99+ monthly",
            targetSegment = "Individualized 1:1 curriculum",
            appSurface = "Coach -> Subscription Plans"
        ),
        ProductOfferingSpec(
            id = "co_executive_team",
            name = "Executive & Team Immersion",
            line = ProductLineCategory.COACHING_PLANS,
            strategy = LineExpansionStrategy.UPWARD_STRETCH,
            positioningLabel = "৳2,999+ / $39.99+ monthly (Flagship)",
            targetSegment = "Leadership cohorts, NGOs & distributed bilingual teams",
            appSurface = "Coach -> Subscription Plans"
        )
    )

    val productMixOverview: ProductMixOverview by lazy {
        val groupedLines = ProductLineCategory.values().map { category ->
            val items = allOfferings.filter { it.line == category }
            ProductLineOverview(
                category = category,
                depthCount = items.size,
                offerings = items
            )
        }
        ProductMixOverview(
            companyBrand = "Bhasha AI",
            mixWidth = groupedLines.size,
            totalMixDepth = allOfferings.size,
            consistencyStatement = "High mix consistency: all 3 product lines share Bangla-global bilingual intelligence, honorific precision, and offline-first trust.",
            lines = groupedLines
        )
    }

    val pocketQuickCards: List<PocketQuickCard> = listOf(
        PocketQuickCard(
            id = "pk_greet_salam",
            category = PocketCardCategory.GREETINGS,
            title = "Warm Greeting",
            bangla = "আসসালামু আলাইকুম, কেমন আছেন?",
            english = "Peace be upon you — how are you doing?",
            phonetic = "As-salamu alaykum, kemon achen?"
        ),
        PocketQuickCard(
            id = "pk_greet_nomoshkar",
            category = PocketCardCategory.GREETINGS,
            title = "Respectful Hello",
            bangla = "নমস্কার, ভালো আছেন তো?",
            english = "Hello, hope you are doing well!",
            phonetic = "Nomoshkar, bhalo achen to?"
        ),
        PocketQuickCard(
            id = "pk_market_price",
            category = PocketCardCategory.MARKET,
            title = "Check Price",
            bangla = "এটার দাম কত পড়বে?",
            english = "How much does this cost?",
            phonetic = "Etar dam koto porbe?"
        ),
        PocketQuickCard(
            id = "pk_market_discount",
            category = PocketCardCategory.MARKET,
            title = "Friendly Bargain",
            bangla = "ভাই, একটু কম রাখা যাবে না?",
            english = "Could you give a slightly better price?",
            phonetic = "Bhai, ektu kom rakha jabe na?"
        ),
        PocketQuickCard(
            id = "pk_transit_stop",
            category = PocketCardCategory.TRANSIT,
            title = "Drop-off Here",
            bangla = "দয়া করে এখানেই থামান।",
            english = "Please stop right here.",
            phonetic = "Doya kore ekhanei thaman."
        ),
        PocketQuickCard(
            id = "pk_transit_fare",
            category = PocketCardCategory.TRANSIT,
            title = "Confirm Fare First",
            bangla = "যাওয়ার আগে ভাড়াটা ঠিক করে নিই?",
            english = "Can we agree on the fare before heading out?",
            phonetic = "Jawar age bhara-ta thik kore nii?"
        ),
        PocketQuickCard(
            id = "pk_polite_thanks",
            category = PocketCardCategory.POLITE,
            title = "Warm Gratitude",
            bangla = "অনেক ধন্যবাদ, খুব উপকার হলো।",
            english = "Thank you so much, that really helped.",
            phonetic = "Onek dhonnobad, khub upokar holo."
        ),
        PocketQuickCard(
            id = "pk_polite_slow",
            category = PocketCardCategory.POLITE,
            title = "Speak Slowly",
            bangla = "একটু আস্তে বলবেন প্লিজ? আমি শিখছি।",
            english = "Could you speak a bit slower please? I'm still learning.",
            phonetic = "Ektu aste bolben please? Ami shikhchi."
        )
    )

    val documentSampleTemplates: List<DocumentTemplateSample> = listOf(
        DocumentTemplateSample(
            id = "doc_client_email",
            label = "Client Project Update",
            targetLanguage = TargetLanguage.ENGLISH_US,
            tone = Tone.FORMAL,
            content = "প্রিয় টিম, আজকের স্প্রিন্ট আপডেট শেয়ার করছি। মূল পেমেন্ট গেটওয়ে এবং অফলাইন সাপোর্ট এখন সম্পূর্ণ প্রস্তুত।\n\nআগামীকাল সকাল ১১টায় আমরা চূড়ান্ত রিভিউ মিটিংয়ে বসবো। কোনো প্রশ্ন থাকলে আগে জানাবেন।"
        ),
        DocumentTemplateSample(
            id = "doc_travel_note",
            label = "Host & Check-in Note",
            targetLanguage = TargetLanguage.BANGLA,
            tone = Tone.FORMAL,
            content = "Hello! Our flight lands around 8:30 PM, so we should reach the guesthouse near 10:00 PM.\n\nCould you please keep two bottles of drinking water ready and share the caretaker's contact details?"
        ),
        DocumentTemplateSample(
            id = "doc_casual_story",
            label = "Friendly Recap",
            targetLanguage = TargetLanguage.ENGLISH_US,
            tone = Tone.CASUAL,
            content = "ভাই, কালকে সন্ধ্যায় পুরান ঢাকায় গিয়েছিলাম। রাস্তায় প্রচুর জ্যাম ছিল, কিন্তু বিরিয়ানি আর চা খেয়ে পুরো মুড ফ্রেশ হয়ে গেছে!\n\nনেক্সট উইকেন্ডে সবাই মিলে আবার যাওয়ার প্ল্যান করতেছি।"
        )
    )

    val primaryBrandStrategy: BrandDevelopmentStrategy = BrandDevelopmentStrategy.LINE_EXTENSION

    val brandDevelopmentAssessments: List<BrandStrategyAssessment> = listOf(
        BrandStrategyAssessment(
            strategy = BrandDevelopmentStrategy.LINE_EXTENSION,
            fit = BrandStrategyFit.PRIMARY_SELECTED,
            rationale = "Compounds one Bhasha AI brand equity across store reviews, ASO, and word-of-mouth while sharing a single cultural AI engine.",
            bhashaAiApplication = "Regional Dialect Packs (Sylheti, Chattogram, Kolkata), Pocket Quick Cards, Document Studio, Student 7-Day Pass, Career Sprint, and Executive & Team.",
            riskAndGuardrail = "Prevent screen clutter or feature cannibalization via curated Starter Kits and clean modal sheets."
        ),
        BrandStrategyAssessment(
            strategy = BrandDevelopmentStrategy.BRAND_EXTENSION,
            fit = BrandStrategyFit.PHASE_TWO_HORIZON,
            rationale = "Leverages Bhasha AI credibility to enter adjacent new categories once core translator retention matures.",
            bhashaAiApplication = "Bhasha AI Corporate Cross-Border Trade Compliance, Heritage Kids Literacy, or Tech Interview Prep Suite.",
            riskAndGuardrail = "Protect core brand trust—ensure every extension keeps Bhasha AI's accuracy and cultural fidelity."
        ),
        BrandStrategyAssessment(
            strategy = BrandDevelopmentStrategy.MULTIBRANDS,
            fit = BrandStrategyFit.NOT_RECOMMENDED,
            rationale = "Launching separate apps (e.g., standalone slang or travel apps) splits downloads, doubles maintenance, and dilutes brand authority.",
            bhashaAiApplication = "Only revisit if launching a strictly separate teen-focused slang-only spin-off that could clash with formal enterprise positioning.",
            riskAndGuardrail = "Avoid fragmenting engineering bandwidth across duplicate translator codebases."
        ),
        BrandStrategyAssessment(
            strategy = BrandDevelopmentStrategy.NEW_BRANDS,
            fit = BrandStrategyFit.NOT_RECOMMENDED,
            rationale = "Entering a new category with an unknown brand abandons Bhasha AI's linguistic moat and incurs maximum acquisition cost.",
            bhashaAiApplication = "Not aligned with Bhasha AI's core mission or resource focus.",
            riskAndGuardrail = "Keep product investments centered inside the Bhasha AI ecosystem."
        )
    )
}
