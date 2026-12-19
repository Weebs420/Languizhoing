package com.example.banglatranslator.data

import com.example.banglatranslator.model.PhrasebookEntry

object PhrasebookRepository {

    val allEntries: List<PhrasebookEntry> = listOf(
        PhrasebookEntry(
            id = 1,
            bangla = "প্যারা নাই, চিল!",
            english = "No stress, just chill!",
            category = "genz",
            example = "দোস্ত, রেজাল্ট যাই হোক, প্যারা নাই, চিল!",
            note = "Quintessential Dhaka Gen Z catchphrase."
        ),
        PhrasebookEntry(
            id = 2,
            bangla = "পরীক্ষায় কোপ দিয়া আসছি!",
            english = "I totally aced that exam!",
            category = "genz",
            example = "ভাই প্রশ্ন এত সহজ ছিল, একবারে কোপ দিয়া আসছি।",
            note = "Metaphorical use of 'কোপ' meaning killing it or crushing it."
        ),
        PhrasebookEntry(
            id = 3,
            bangla = "গানটা সেই ছিল!",
            english = "That song was absolute fire!",
            category = "genz",
            example = "কনসার্টে শেষ ট্র্যাকটা পুরা সেই ছিল রে ভাই।",
            note = "‘সেই’ expresses superlative slang praise."
        ),
        PhrasebookEntry(
            id = 4,
            bangla = "ছ্যাঁকা খাওয়া",
            english = "To get dumped / heartbreak",
            category = "slang",
            example = "ফার্স্ট ইয়ারে ও একটা মারাত্মক ছ্যাঁকা খেয়েছিল।",
            note = "Literally getting scorched; idiom for rejection in love."
        ),
        PhrasebookEntry(
            id = 5,
            bangla = "অস্থির পরিবেশ",
            english = "Incredible vibes / awesome atmosphere",
            category = "slang",
            example = "আজকের ক্যাফেটার পরিবেশটা সত্যি অস্থির।",
            note = "‘অস্থির’ literally means restless, but colloquially means electrifying/awesome."
        ),
        PhrasebookEntry(
            id = 6,
            bangla = "ঘোল খাওয়ানো",
            english = "To take someone for a ride / bamboozle",
            category = "idiom",
            example = "দালালটা ওকে ভালোমতো ঘোল খাইয়ে টাকা নিয়ে গেল।",
            note = "Traditional idiom for deceiving or running circles around someone."
        ),
        PhrasebookEntry(
            id = 7,
            bangla = "আকাশ কুসুম কল্পনা",
            english = "Building castles in the air / pipe dream",
            category = "idiom",
            example = "কোনো কাজ না করে লটারি জেতার আশা আকাশ কুসুম কল্পনা।",
            note = "Literally 'sky flower' fantasy."
        ),
        PhrasebookEntry(
            id = 8,
            bangla = "ডুমুরের ফুল",
            english = "Rare as hen's teeth / once in a blue moon",
            category = "idiom",
            example = "তুমি তো ডুমুরের ফুল হয়ে গেলে, দেখাই মেলে না!",
            note = "Figs flower internally, so a visible fig flower is an impossibility."
        ),
        PhrasebookEntry(
            id = 9,
            bangla = "কাজটা manage করে নেব",
            english = "I'll handle it / take care of it",
            category = "banglish",
            example = "কোনো সমস্যা নেই, বস, আমি প্রেজেন্টেশনটা manage করে নেব।",
            note = "English loan verb 'manage' seamlessly combined with 'করে নেওয়া'."
        ),
        PhrasebookEntry(
            id = 10,
            bangla = "আমার জন্য একটু wait করো",
            english = "Hold on a sec for me",
            category = "banglish",
            example = "আমি ট্রাফিকে আটকা, আমার জন্য পাঁচ মিনিট wait করো।",
            note = "Everyday spoken Banglish."
        ),
        PhrasebookEntry(
            id = 11,
            bangla = "ব্যাপারটা খুব confusing",
            english = "The whole thing is super confusing",
            category = "banglish",
            example = "নতুন সফটওয়্যারের ইন্টারফেসটা আসলেই খুব confusing।",
            note = "Adjective loanword common in youth dialogue."
        ),
        PhrasebookEntry(
            id = 12,
            bangla = "খাইসো নি?",
            english = "Did you eat? (Dhakaiya)",
            category = "regional",
            example = "মামা, দুপুরের খানা খাইসো নি?",
            note = "Old Dhaka regional dialect question for 'খেয়েছো?'"
        ),
        PhrasebookEntry(
            id = 13,
            bangla = "ক্যান আছুন?",
            english = "How are you? (Chatgaiya)",
            category = "regional",
            example = "ও ভাই, অনারা বেগ্গুন ক্যান আছুন?",
            note = "Chittagong regional dialect greeting."
        ),
        PhrasebookEntry(
            id = 14,
            bangla = "বালা নি?",
            english = "Are you doing well? (Sylheti)",
            category = "regional",
            example = "কিতা খবর ভাই, বালা নি?",
            note = "Sylhet regional greeting equivalent to 'ভালো আছেন?'"
        ),
        PhrasebookEntry(
            id = 15,
            bangla = "মানে...",
            english = "I mean... / Like...",
            category = "filler",
            example = "মানে, আমি বলতে চাচ্ছিলাম যে কালকে যাব।",
            note = "Conversational pause particle to organize thoughts."
        ),
        PhrasebookEntry(
            id = 16,
            bangla = "আসলে...",
            english = "Actually... / The truth is...",
            category = "filler",
            example = "আসলে আমি মিটিংয়ের সময়টা ভুলে গিয়েছিলাম।",
            note = "Soft opener before explaining a situation."
        ),
        PhrasebookEntry(
            id = 17,
            bangla = "ধুর!",
            english = "Ugh! / Shoot!",
            category = "interjection",
            example = "ধুর! বাসটা আবার মিস হয়ে গেল!",
            note = "Spoken interjection expressing mild annoyance."
        ),
        PhrasebookEntry(
            id = 18,
            bangla = "ইশ!",
            english = "Ouch! / Dang it!",
            category = "interjection",
            example = "ইশ! গরম চায়ে জিহ্বা পুড়ে গেল!",
            note = "Interjection for sharp pain or empathy."
        ),
        PhrasebookEntry(
            id = 19,
            bangla = "আরে!",
            english = "Whoa! / Hey there!",
            category = "interjection",
            example = "আরে! তুমি হঠাৎ এখানে কোথা থেকে?",
            note = "Surprise or delighted greeting."
        ),
        PhrasebookEntry(
            id = 20,
            bangla = "চোখের বালি",
            english = "An eyesore / thorn in the flesh",
            category = "idiom",
            example = "ওর অহংকারের জন্য ও পুরো ক্লাসের চোখের বালি হয়ে দাঁড়িয়েছে।",
            note = "Classic idiom immortalized by Rabindranath Tagore."
        ),
        PhrasebookEntry(
            id = 21,
            bangla = "তেল মারা",
            english = "To butter someone up / kiss up",
            category = "slang",
            example = "বসকে তেল মেরে প্রমোশন পাওয়ার চেষ্টা করো না।",
            note = "Literally applying oil; slang for flattering superiors."
        ),
        PhrasebookEntry(
            id = 22,
            bangla = "মাথায় হাত দেওয়া",
            english = "At one's wit's end / devastated",
            category = "idiom",
            example = "সব সঞ্চয় হারিয়ে ব্যবসায়ী মাথায় হাত দিয়ে বসে পড়লেন।",
            note = "Gesture of placing hand on forehead in despair."
        ),
        PhrasebookEntry(
            id = 23,
            bangla = "প্যাঁচ লাগানো",
            english = "To stir the pot / overcomplicate things",
            category = "slang",
            example = "সোজা কথায় প্যাঁচ না লাগিয়ে আসল ঘটনা বলো।",
            note = "Twisting matters or creating misunderstandings."
        ),
        PhrasebookEntry(
            id = 24,
            bangla = "হাঁটুজল",
            english = "Knee-deep water",
            category = "regional",
            example = "বর্ষায় ঢাকার রাস্তায় হাঁটুজল জমে যায়।",
            note = "Descriptive compound for monsoon waterlogging."
        ),
        PhrasebookEntry(
            id = 25,
            bangla = "ধুর বাল!",
            english = "Fuck this shit! / Damn it!",
            category = "uncensored",
            example = "ধুর বাল, এই কাজটা আর ভালো লাগছে না।",
            note = "Extremely common Dhaka street expletive expressing exasperation."
        ),
        PhrasebookEntry(
            id = 26,
            bangla = "কী বাল করছো?",
            english = "What the fuck are you doing?",
            category = "uncensored",
            example = "ঘণ্টার পর ঘণ্টা বসে কী বাল করছো?",
            note = "Raw conversational questioning used among friends when someone is messing around."
        ),
        PhrasebookEntry(
            id = 27,
            bangla = "বোকাচোদা",
            english = "Dumbass motherfucker / complete idiot",
            category = "uncensored",
            example = "ও এমন একটা বোকাচোদা, নিজের ফোনটাই হারায় ফেলল।",
            note = "Sharp compound insult combining 'বোকা' (fool) and 'চোদা' (fucker)."
        ),
        PhrasebookEntry(
            id = 28,
            bangla = "গাঁড় মারিস না",
            english = "Quit busting my balls / don't fuck with me",
            category = "uncensored",
            example = "মাথা গরম আছে, বেশি গাঁড় মারিস না।",
            note = "Direct warning telling someone not to annoy, provoke, or screw with you."
        ),
        PhrasebookEntry(
            id = 29,
            bangla = "বাল ছাল বকা",
            english = "Talking absolute bullshit",
            category = "uncensored",
            example = "কাজে মন না দিয়ে সারাদিন বাল ছাল বকে।",
            note = "Street phrase for talking nonsensical, worthless garbage."
        ),
        PhrasebookEntry(
            id = 30,
            bangla = "আবালের দল",
            english = "Pack of clueless morons",
            category = "uncensored",
            example = "পুরো প্রজেক্টটা আবালের দলের হাতে পড়ে নষ্ট হলো।",
            note = "Derogatory description of an incompetent group or circle."
        ),
        PhrasebookEntry(
            id = 31,
            bangla = "করিকিশৃ্টা",
            english = "Extreme miser / stingy tightwad",
            category = "regional",
            example = "করিকিশৃ্টা লোকটা একটা পয়শাও খরচ করবু লয়।",
            note = "বিণ. [রা · Rajshahi] খুব কৃপণ, অত্যন্ত ব্যয়কুণ্ঠ ও সঞ্চয়প্রিয়।"
        ),
        PhrasebookEntry(
            id = 32,
            bangla = "করেচ্চা",
            english = "Precocious / overly grown know-it-all",
            category = "regional",
            example = "তুই একটা করেচ্চা পোলা।",
            note = "বিণ. [কুম · Cumilla] ইঁচড়ে পাকা, অকালপক্ব।"
        ),
        PhrasebookEntry(
            id = 33,
            bangla = "করেললা",
            english = "Precocious / smart-aleck kid",
            category = "regional",
            example = "করেললা সেঁটাকাডা কে?",
            note = "বিণ. [কুম · Cumilla] ইঁচড়ে পাকা, অকালপক্ব।"
        ),
        PhrasebookEntry(
            id = 34,
            bangla = "করেস্সা",
            english = "Hot-tempered / harsh-tempered person",
            category = "regional",
            example = "এ্যান করেস্সা মানুষ যে হনঅ হথাত চোঁগ গরি ওডে।",
            note = "বিণ. [চট্ট · Chattogram] কড়া মেজাজ, গরম মেজাজের মানুষ।"
        ),
        PhrasebookEntry(
            id = 35,
            bangla = "কলঙ্কিনি",
            english = "Disgraced woman / scandal-maker",
            category = "regional",
            example = "এই কলঙ্কিনিকে কে বেআ করব।",
            note = "বিণ. [ম · Mymensingh] অপবাদগ্রস্ত মহিলা, বদনামকারী নারী।"
        ),
        PhrasebookEntry(
            id = 36,
            bangla = "কলগেট হাসি",
            english = "Beaming toothpaste-ad smile / exuberant grin",
            category = "regional",
            example = "শালির কলগেটমার্কা হাসি দেখেইতো পাগোল হলাম।",
            note = "বিণ. [খু · Khulna] উচ্ছ্বসিত, স্ফীত, উচ্ছলিত (lit. Colgate-brand smile)."
        ),
        PhrasebookEntry(
            id = 37,
            bangla = "কলঙ্কী",
            english = "Disgraced / stained by scandal",
            category = "regional",
            example = "কাঁদেরে কলঙ্কী চাঁদ মৃগ লয়ে কোলে- [ভারত]।",
            note = "বিণ. কলঙ্কযুক্ত, দুর্নামগ্রস্ত। [ভারত]"
        ),
        PhrasebookEntry(
            id = 38,
            bangla = "কল টেপা",
            english = "Pulling the strings / advising from behind the scenes",
            category = "regional",
            example = "তারপর যাই ছোটরাণী কল টিপে দিলে, ওম্নি সব ভুলে গেলেন- [ন.ত.,দী.মি.]",
            note = "ক্রি. বি. নেপথ্যে থেকে পরামর্শ দেওয়া। [ন.ত.,দী.মি.]"
        ),
        PhrasebookEntry(
            id = 39,
            bangla = "কশ্টুিয়া",
            english = "Extreme miser / stingy tightwad",
            category = "regional",
            example = "রং- তুই শালা একটা কশ্টুিয়া মানুষ। দি- তর মতন কশ্টুিয়াখানের মুক্ মুঁই আর দেখিম্না।",
            note = "বিণ. [দি রং · Dinajpur, Rangpur] কৃপণ, অত্যন্ত ব্যয়কুণ্ঠ ও সঞ্চয়প্রিয়।"
        ),
        PhrasebookEntry(
            id = 40,
            bangla = "কশ্টুিয়ার হদ্দ",
            english = "Peak cheapskate / ultimate miser",
            category = "regional",
            example = "তুই কশ্টুিয়ার হদ্দ হয়া গেচিস্।",
            note = "বিণ. [রং · Rangpur] কৃপণের চূড়ান্ত, অত্যন্ত কৃপণ মানুষ।"
        ),
        PhrasebookEntry(
            id = 41,
            bangla = "কশপি",
            english = "Prostitute / harlot (derogatory regional slang)",
            category = "regional",
            example = "দিনত্ থাকিস গরত আর আইতত্ বেরাস কশপিগিরি করি।",
            note = "বি. [রং · Rangpur] বেশ্যা, গণিকা, বারনারী, বারস্ত্রী, কুলটা, দুশ্চরিত্রা।"
        ),
        PhrasebookEntry(
            id = 42,
            bangla = "কশবি",
            english = "Prostitute / whore (Sylheti derogatory slang)",
            category = "regional",
            example = "বেশ্যা ছিলান কশবি ছুতমারাউনী।",
            note = "বি. [সি · Sylhet] বেশ্যা, গণিকা, বারাঙ্গনা, দেহোপজীবিনী, বারবধূ।"
        ),
        PhrasebookEntry(
            id = 43,
            bangla = "কশমি",
            english = "Prostitute / courtesan (Chattogram regional slang)",
            category = "regional",
            example = "কশমির রূপত মজি বেয়াগ্গিন হারাবি।",
            note = "বি. [চট্ট · Chattogram] বেশ্যা, গণিকা, বারনারী, বারবধূ, বারস্ত্রী, কামিনী, বারবনিতা, পতিতা।"
        ),
        PhrasebookEntry(
            id = 44,
            bangla = "কসবি",
            english = "Prostitute / sex worker (Kolkata regional slang)",
            category = "regional",
            example = "শহরে একটা কসবি পাড়া আছে, চল ঘুরে আসিগে।",
            note = "বি. [কল · Kolkata] দেহজীবী, গণিকা, বারবধূ, বেশ্যা, বারনারী, বারস্ত্রী, পতিতা, বারবনিতা।"
        ),
        PhrasebookEntry(
            id = 45,
            bangla = "কসাই",
            english = "Ruthless / cruel, heartless person",
            category = "regional",
            example = "ম- এই কসাই ইমুন কাম ক্যামনে করলে। ডা- পোলার বাপে এটা কসাই, রাইজ্যের যৌতুক চায়।",
            note = "বি. বিণ. [ম ডা · Mymensingh, Dhaka] নিষ্ঠুর লোক, নির্মম (lit. butcher)."
        ),
        PhrasebookEntry(
            id = 46,
            bangla = "কসাই চো",
            english = "Troublemaker / calamity-prone boy",
            category = "regional",
            example = null,
            note = "[খুমি · Khumi] বিপদ আপদের ছেলে।"
        ),
        PhrasebookEntry(
            id = 47,
            bangla = "কস্তাকস্তি",
            english = "Grappling / wrestling / heated arguing or haggling",
            category = "regional",
            example = "সারারাত মাগিটারে কোলে নিয়ে কস্তাকস্তি করলাম সুখ পেলাম না।",
            note = "ক্রি. বি. [কল · Kolkata] ধস্তাধস্তি, তর্কাতর্কি, দরকষাকষি।"
        ),
        PhrasebookEntry(
            id = 48,
            bangla = "কুঞ্জুস",
            english = "Stingy miser / mean, ungenerous cheapskate",
            category = "regional",
            example = "কুঞ্জুসস্যাফানাম কইরা দন করলে কি অইব।",
            note = "বিণ. [ম · Mymensingh] কৃপণ, অত্যন্ত ব্যয়কুণ্ঠ ও সঞ্চয়প্রিয়, অনুদার, নীচ।"
        ),
        PhrasebookEntry(
            id = 49,
            bangla = "কুঞ্জুস্নী",
            english = "Stingy, miserly woman (fem.)",
            category = "regional",
            example = "আরে কুঞ্জুস্নী- তর কতা কেডা কইব।",
            note = "বিণ. [ম · Mymensingh] কৃপণ মহিলা, অত্যন্ত ব্যয়কুণ্ঠ ও সঞ্চয়প্রিয়, অনুদার, নীচ।"
        ),
        PhrasebookEntry(
            id = 50,
            bangla = "কাইক্রেং সরএন",
            english = "May you die by a lightning strike (curse)",
            category = "regional",
            example = null,
            note = "[স্রো] বজ্রাঘাতে যেন তোমার মৃত্যু হয়।"
        ),
        PhrasebookEntry(
            id = 51,
            bangla = "কাইজ্জা",
            english = "Fight / quarrel / bickering dispute",
            category = "regional",
            example = "ম- তুই যিহানঅ যাস ইহানঅই কাইজ্জা করছ্। বরি- কাইজ্জা করিয়াই তো দিন পার হরলি।",
            note = "ক্রি. বি. [ম বরি · Mymensingh, Barishal] ঝগড়া, কলহ, বিবাদ।"
        ),
        PhrasebookEntry(
            id = 52,
            bangla = "কাইজ্জা হুর",
            english = "Quarrelsome man / habitual bickerer",
            category = "regional",
            example = "কাইজ্জা হুরাডা আইছে জ্বালাইতে।",
            note = "বিণ. [ম · Mymensingh] ঝগড়াটে পুরুষ, কলহপ্রিয় পুরুষ।"
        )
    ) + TvSeriesLexicon.entries

    fun filter(category: String?, query: String): List<PhrasebookEntry> {
        val q = query.trim().lowercase()
        return allEntries.filter { entry ->
            val matchCategory = category == null || category.equals("all", ignoreCase = true) || entry.category.equals(category, ignoreCase = true)
            val matchQuery = q.isEmpty() ||
                entry.bangla.lowercase().contains(q) ||
                entry.english.lowercase().contains(q) ||
                (entry.example?.lowercase()?.contains(q) == true) ||
                (entry.note?.lowercase()?.contains(q) == true)
            matchCategory && matchQuery
        }
    }
}
