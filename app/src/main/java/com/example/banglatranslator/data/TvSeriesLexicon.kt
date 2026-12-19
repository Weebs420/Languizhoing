package com.example.banglatranslator.data

import com.example.banglatranslator.model.PhrasebookEntry

/**
 * Curated phrases, idioms, slang, and reusable everyday dialogues extracted from
 * American TV series conversation. Combined into PhrasebookRepository and matched
 * by TranslationEngine for instant English <-> Bangla lookup.
 */
object TvSeriesLexicon {

    val entries: List<PhrasebookEntry> = listOf(
        // --- Idioms & Everyday Expressions ---
        PhrasebookEntry(
            id = 53,
            bangla = "কথা রাখা / নিজের কথায় অটল থাকা",
            english = "Be your word",
            category = "idiom",
            example = "Do your best, don't assume, don't take it personal, and be your word.",
            note = "TV dialogue · Keep your promises and follow through on what you say."
        ),
        PhrasebookEntry(
            id = 54,
            bangla = "ব্যক্তিগতভাবে নেওয়া / গায়ে মাখা",
            english = "Take it personal",
            category = "idiom",
            example = "Don't take it personal—it wasn't meant as an attack.",
            note = "TV dialogue · Colloquial form of 'take it personally'; feeling personally offended."
        ),
        PhrasebookEntry(
            id = 55,
            bangla = "না বলে হুট করে ঢুকে পড়া",
            english = "Barge in",
            category = "idiom",
            example = "Sorry to barge in. I'm just outside waiting, Dad.",
            note = "TV dialogue · Polite apology for entering a room or interrupting unexpectedly."
        ),
        PhrasebookEntry(
            id = 56,
            bangla = "জোর করে কোনো বিষয়ে মুখ খুলতে বাধ্য করা",
            english = "Force the issue",
            category = "idiom",
            example = "Even if she doesn't want to say it, no one here can force the issue.",
            note = "TV dialogue · To push someone into making a decision or admitting something immediately."
        ),
        PhrasebookEntry(
            id = 57,
            bangla = "কাউকে জীবন থেকে মুছে ফেলা / সম্পর্ক ছিন্ন করা",
            english = "Write someone out of your life",
            category = "idiom",
            example = "So you've just written this person out of your life?",
            note = "TV dialogue · Cutting off all contact permanently with a friend or family member."
        ),
        PhrasebookEntry(
            id = 58,
            bangla = "সম্পর্ক জোড়া লাগানো / মিটমাট করা",
            english = "Patch things up",
            category = "idiom",
            example = "I should go and try to patch things up with my sister.",
            note = "TV dialogue · To repair a broken relationship or end a long argument."
        ),
        PhrasebookEntry(
            id = 59,
            bangla = "গা ছমছম করা / অস্বস্তিকর লাগা",
            english = "Give me the creeps",
            category = "idiom",
            example = "Just the thought of it gives me the creeps.",
            note = "TV dialogue · Making you feel uneasy, grossed out, or slightly scared."
        ),
        PhrasebookEntry(
            id = 60,
            bangla = "অহেতুক হালকা গল্পগুজব / খুচরো আড্ডা",
            english = "Idle chitchat",
            category = "idiom",
            example = "They sit in a car and make idle chitchat and pass the time.",
            note = "TV dialogue · Casual, unimportant small talk just to fill silence."
        ),
        PhrasebookEntry(
            id = 61,
            bangla = "দেরি না করে কঠিন সত্যটা এক ঝটকায় বলে ফেলা",
            english = "Rip the Band-Aid off",
            category = "idiom",
            example = "Just rip the Band-Aid off and get right to it.",
            note = "TV dialogue · Dealing with an awkward or painful conversation quickly instead of dragging it out."
        ),
        PhrasebookEntry(
            id = 62,
            bangla = "মূল বিষয়টা এড়িয়ে ঘুরিয়ে কথা বলা",
            english = "Tiptoe around the subject",
            category = "idiom",
            example = "Don't tiptoe around the subject. Just say what you mean.",
            note = "TV dialogue · Avoiding being direct out of hesitation or politeness."
        ),
        PhrasebookEntry(
            id = 63,
            bangla = "ইঙ্গিতে বা রসিকতায় সমকামী বোঝানো",
            english = "Play for the other team",
            category = "idiom",
            example = "People automatically assume that she plays for the other team.",
            note = "TV dialogue · Informal American sports-metaphor idiom meaning to be gay."
        ),
        PhrasebookEntry(
            id = 64,
            bangla = "আগে থেকেই নিজের ব্যর্থতার পথ তৈরি করা",
            english = "Set yourself up for failure",
            category = "idiom",
            example = "I don't think I can do this. — Don't set yourself up for failure.",
            note = "TV dialogue · Entering a situation with a negative mindset that makes failing likely."
        ),
        PhrasebookEntry(
            id = 65,
            bangla = "কারো পাতা ফাঁদে পা দেওয়া",
            english = "Play right into someone's hands",
            category = "idiom",
            example = "I know, I know. I played right into her hands.",
            note = "TV dialogue · Reacting in the exact way an opponent hoped you would."
        ),
        PhrasebookEntry(
            id = 66,
            bangla = "কারো ভুল বা লজ্জার কথা শুনিয়ে খোঁচা দেওয়া",
            english = "Rub someone's nose in it",
            category = "idiom",
            example = "I was so excited to rub your nose in the fact that you were wrong.",
            note = "TV dialogue · Gloating or repeatedly reminding someone of a mistake or defeat."
        ),
        PhrasebookEntry(
            id = 67,
            bangla = "চেষ্টার কমতির কারণে নয়",
            english = "Not for lack of trying",
            category = "idiom",
            example = "Well, it's not for lack of trying.",
            note = "TV dialogue · Witty remark saying someone certainly put in lots of effort, even if it failed."
        ),
        PhrasebookEntry(
            id = 68,
            bangla = "সাম্প্রতিক সব খবর জানিয়ে দেওয়া",
            english = "Get someone caught up",
            category = "idiom",
            example = "What happened? — Let me get you caught up.",
            note = "TV dialogue · Quickly summarizing what someone missed while away."
        ),
        PhrasebookEntry(
            id = 69,
            bangla = "ঝগড়া এড়িয়ে শান্তভাবে সরে আসা",
            english = "Walk away",
            category = "idiom",
            example = "Take a breath. You can either choose to continue or walk away.",
            note = "TV dialogue · Choosing to leave an argument instead of escalating it."
        ),
        PhrasebookEntry(
            id = 70,
            bangla = "এটা আমি একদমই আশা করিনি",
            english = "I didn't see that coming",
            category = "idiom",
            example = "Wow. I didn't see that coming.",
            note = "TV dialogue · Very common reaction to an unexpected twist or confession."
        ),

        // --- Slang & Conversational Expressions ---
        PhrasebookEntry(
            id = 71,
            bangla = "কথা চেপে রাখা / নিজেকে সামলে রাখা",
            english = "Bite my lip",
            category = "slang",
            example = "All right, I am bleeding from biting my lip.",
            note = "TV dialogue · Holding yourself back from saying something blunt or sarcastic."
        ),
        PhrasebookEntry(
            id = 72,
            bangla = "পুরো সপ্তাহটা বরবাদ করে দেওয়া",
            english = "Torpedo my week",
            category = "slang",
            example = "I get one letter from her, it torpedoes my entire week.",
            note = "TV dialogue · Figurative verb 'torpedo' meaning to completely wreck plans or mood."
        ),
        PhrasebookEntry(
            id = 73,
            bangla = "কোনো কিছুর প্রতি বিশেষ দুর্বলতা বা ঝোঁক থাকা",
            english = "Have a thing about",
            category = "slang",
            example = "Nah. I just got a thing about muffins.",
            note = "TV dialogue · Casual way to say you really like (or are obsessed with) something."
        ),
        PhrasebookEntry(
            id = 74,
            bangla = "বারবার খোঁটা দেওয়া / সমালোচনা করে জ্বালানো",
            english = "Rag on someone",
            category = "slang",
            example = "She'll be too busy ragging on me to even notice you.",
            note = "TV dialogue · Constantly teasing, criticizing, or picking on someone."
        ),
        PhrasebookEntry(
            id = 75,
            bangla = "অতিরিক্ত ও অপ্রয়োজনীয় ব্যক্তিগত তথ্য",
            english = "T.M.I. (Too Much Information)",
            category = "slang",
            example = "My birthday comes four or five times a week. — T.M.I.",
            note = "TV dialogue · Playful reply when someone overshares personal or awkward details."
        ),
        PhrasebookEntry(
            id = 76,
            bangla = "দুই-শূন্য (২-০) ব্যবধানে এগিয়ে থাকা",
            english = "Up two-zip",
            category = "slang",
            example = "Last time I looked, we were up two-zip.",
            note = "TV dialogue · Sports slang where 'zip' means zero."
        ),
        PhrasebookEntry(
            id = 77,
            bangla = "সময় কাটানো",
            english = "Pass the time",
            category = "slang",
            example = "Just giving you a status report to pass the time.",
            note = "TV dialogue · Doing something casual simply while waiting or traveling."
        ),
        PhrasebookEntry(
            id = 78,
            bangla = "ব্যঙ্গাত্মকভাবে 'জি, ঠিক আছে প্রিয়' বলা",
            english = "Yes, dear",
            category = "slang",
            example = "Yes, dear. — Don't do that.",
            note = "TV dialogue · Playful or sarcastic way to act like an old married couple avoiding an argument."
        ),
        PhrasebookEntry(
            id = 79,
            bangla = "কারো মৃত্যু বা পতনে চরম আনন্দ পাওয়া",
            english = "Dance on someone's grave",
            category = "slang",
            example = "At my dad's funeral, I'll be too busy dancing on his grave.",
            note = "TV dialogue · Hyperbolic dark humor expressing deep resentment."
        ),
        PhrasebookEntry(
            id = 80,
            bangla = "পুরো উল্টো বা অদ্ভুত উপায়ে",
            english = "Bass-ackwards",
            category = "slang",
            example = "Unless this is some kind of bass-ackwards way to hit on me.",
            note = "TV dialogue · Humorous spoonerism meaning completely backwards or illogical."
        ),
        PhrasebookEntry(
            id = 81,
            bangla = "গুরুত্বপূর্ণ বা সংবেদনশীল বিষয়ে খোলামেলা আলোচনা করা",
            english = "Have the talk",
            category = "slang",
            example = "Oh, my God. You had the talk. Is she okay?",
            note = "TV dialogue · Referring to a serious, overdue conversation with family or a partner."
        ),
        PhrasebookEntry(
            id = 82,
            bangla = "গাড়ি রাস্তার পাশে থামানো",
            english = "Pull over",
            category = "slang",
            example = "What would you say if I pulled over right here?",
            note = "TV dialogue · Driving phrasal verb: steering a vehicle to stop on the side of the road."
        ),

        // --- Raw / Uncensored Sitcom Slang ---
        PhrasebookEntry(
            id = 83,
            bangla = "তোমাকে খুব পেটানো / উচিত শিক্ষা দেওয়া",
            english = "Kick your ass",
            category = "uncensored",
            example = "Yeah, or Ed's daughter will kick your ass.",
            note = "TV dialogue · Blunt slang meaning to beat someone up or defeat them badly."
        ),
        PhrasebookEntry(
            id = 84,
            bangla = "দূর হও! / নিজের চরকায় তেল দাও!",
            english = "Screw you!",
            category = "uncensored",
            example = "Depends. Is 'Screw you' — 'No, screw you' a dialogue?",
            note = "TV dialogue · Milder spoken curse expressing anger or total dismissal."
        ),
        PhrasebookEntry(
            id = 85,
            bangla = "খুব রেগে যাওয়া / মেজাজ খারাপ হওয়া",
            english = "Get pissed",
            category = "uncensored",
            example = "I still get pissed when I think about what she said to you.",
            note = "TV dialogue · American slang for getting angry (note: in UK English it means getting drunk)."
        ),
        PhrasebookEntry(
            id = 86,
            bangla = "শারীরিক সম্পর্ক করা (স্ল্যাং)",
            english = "Get laid",
            category = "uncensored",
            example = "These guys only get laid on their birthday?",
            note = "TV dialogue · Informal American slang for having sex."
        ),
        PhrasebookEntry(
            id = 87,
            bangla = "ফালতু বাজে কথা / ধোঁকাবাজি",
            english = "B.S. (bullshit)",
            category = "uncensored",
            example = "Okay, that B.S. might work in LA, but not with me.",
            note = "TV dialogue · Abbreviated slang for nonsense, lies, or hollow talk."
        ),
        PhrasebookEntry(
            id = 88,
            bangla = "মজা করা / ফাজলামি করা / গুরুত্ব না দেওয়া",
            english = "Mess around",
            category = "uncensored",
            example = "I am not messing around. We are not a couple.",
            note = "TV dialogue · Said when someone wants to make it clear they are dead serious."
        )
    ) + TvSeriesLexiconPart2.entries
}
