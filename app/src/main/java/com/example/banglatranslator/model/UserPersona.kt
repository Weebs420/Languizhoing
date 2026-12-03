package com.example.banglatranslator.model

import androidx.compose.runtime.Immutable

@Immutable
data class UserPersona(
    val id: String,
    val isCustom: Boolean = false,
    // INFO — Realistic representation of a target audience group
    val name: String,
    val age: Int,
    val occupation: String,
    val location: String,
    val tagline: String,
    val segmentLabel: String,
    val avatarKey: String,
    // DETAILS — Empathy & product design focus
    val bio: String,
    val behavioralQualities: List<String>,
    val frustrations: List<String>,
    val goalsAndMotivations: List<String>,
    val productTasks: List<String>,
    // INSIGHTS — Framing user attitude, mindset & direct research quotes
    val attitudeMindset: String,
    val researchQuotes: List<String>,
    // Interactive live scenario in TranslatorScreen
    val samplePhrase: String,
    val sampleSourceCode: String = TargetLanguage.BANGLA.code,
    val sampleTargetCode: String = TargetLanguage.ENGLISH_US.code,
    val sampleTone: Tone = Tone.CASUAL
)
