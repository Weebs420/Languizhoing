# Bangla Translator (Languizhoing)

A modern Android application built with Kotlin, Jetpack Compose, and Material Design 3 that provides native-sounding Bangla to American English translations, idiom lookups, Oxford vocabulary, and bilingual news.

## Features

- **Conversational Translator**: Bangla → American English translation matching three authentic speech registers:
  - **Casual** ("Friend mode"): Informal contractions, friendly banter, and slang.
  - **Neutral** ("Everyday"): Clear conversational English for daily use.
  - **Formal** ("Polished"): Professional and polite phrasing.
- **Trilingual Dictionary Preview**: Side-by-side display of the Bangla input, natural American English translation, and Latin American Spanish equivalent with one-tap copy functionality.
- **Literal Translation & Cultural Notes**: Linguistic and cultural context for idioms and slang terms (e.g., *প্যারা*, *চিল*, *কোপ*, *ছ্যাঁকা*).
- **Phrasebook**: 24+ curated Bangla idioms, slang phrases, Gen Z lingo, Banglish expressions, regional dialects (Dhakaiya, Chittagonian, Sylheti), fillers, and interjections with instant search and category filtering.
- **Oxford Vocabulary**: 20 core Oxford 3000 & 5000 lemmas with CEFR level indicators (A1–C1), parts of speech, Bangla definitions, example sentences, and audio pronunciation triggers.
- **Bilingual News Feed**: Pre-translated headlines from leading Bangladeshi news outlets (Prothom Alo, BDNews24, Dhaka Tribune, Banglanews24) with an interactive "Show Bangla" toggle and external source links.
- **Spoken Grammar Guide**: Interactive reference tables covering Sadhu vs. Cholito forms, honorific pronouns and verb agreement (Formal *আপনি*, Informal *তুমি*, Intimate *তুই*), enclitic particles (*-টা*, *-টি*, *-ই*, *-ও*), and Dhaka vs. Kolkata vocabulary distinctions (*পানি* vs. *জল*, *গোসল* vs. *স্নান*).
- **Adaptive AI Language Tutor**: Practice across 7 languages (English, Spanish, Portuguese, French, German, Japanese, Chinese) with customizable Big Five coaching personas, structured learner profiles, thumbs up/down feedback tracking, recurring error tracking, and independent clear controls.
- **Task-Pressure, Coping & Avoidance Controls**: Learner-controlled settings in both **Session Setup** and the expanded **Operating State Badge** allow choosing:
  - **Task Pressure Preference**: Standard pressure, prefer lower pressure, or prefer pause/change (lower pressure and pause/change automatically activate Supportive mode).
  - **Coping Support Style**: Practical step-by-step planning (`PROBLEM_FOCUSED`), reassuring low-pressure support (`EMOTION_FOCUSED`), or pausing/switching difficult practice (`AVOIDANCE`).
  - **Task Avoidance Pattern**: Optional non-clinical tracking (`NONE`, `OCCASIONAL`, `REPEATED`) to adjust pacing when difficult tasks are postponed.

## Non-Diagnostic Coaching Boundaries & Gemini Consent

- **Explicit Teaching Behaviors vs. Situational Adaptation**: Each built-in coach profile is defined as explicit, consistent teaching behaviors (`behavioralSpecification` covering turn pacing, correction timing, feedback style, and scaffolding). Situational adaptation (`CoachOperatingState`) operates as a separate layer for temporary mood, task pressure, coping preference, avoidance, familiarity, and assessment context—and contains a single, non-duplicated tired-state branch.
- **Outcome-Based Assessment**: Assessment and feedback measure demonstrated language **outcomes** (clarity, accuracy, register, and task completion)—never personality labels or inferred fixed traits.
- **Strict Non-Diagnostic Scope**: All task-pressure, coping-strategy, moment-state, and repeated-avoidance settings are strictly educational teaching signals. Prompts and UI explicitly prohibit diagnosing, labeling, or inferring stress disorders, health conditions, anxiety disorders, or personality disorders.
- **Gemini Consent & Data Use**: Live AI Tutor replies send the active chat turn, learner profile notes, and optional session coaching settings to Gemini solely to tailor language-practice pacing and feedback. Offline fallback replies apply the same low-pressure, planning, and pause guidance locally when Gemini is unavailable or unconfigured.
- **Optional Cloud Sync**: Learner data is stored locally by default. Signing in with Google enables optional Firebase Firestore backup of profiles, custom personas, chat history, recurring errors (including task-pressure, coping, and avoidance preferences), and persona teaching-effectiveness stats.

## Tech Stack

- **Platform**: Android (minSdk 26, targetSdk 36)
- **UI Framework**: Jetpack Compose with Material 3 (M3)
- **Language**: Kotlin 2.2.10
- **Build System**: Gradle 9.3.1 with Android Gradle Plugin (AGP) 9.1.1
- **Backend & AI**: Gemini API (with offline fallback), Firebase Firestore & Auth (Google Sign-In via Credential Manager)
- **Architecture**: Single-Activity, clean modular UI with edge-to-edge system insets handling
