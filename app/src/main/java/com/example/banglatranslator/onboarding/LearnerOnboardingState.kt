package com.example.banglatranslator.onboarding

import android.content.Context
import android.content.SharedPreferences
import com.example.banglatranslator.data.intelligence.LearningPlanGoal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class OnboardingLanguageOption(
    val code: String,
    val label: String
)

data class LearnerOnboardingPreferences(
    val primaryLanguageCode: String = "bn",
    val learningGoal: LearningPlanGoal = LearningPlanGoal.EVERYDAY,
    val targetLanguageCode: String = "en-US",
    val dailyMinutes: Int = 10,
    val completed: Boolean = false,
    val skipped: Boolean = false
)

/**
 * Local preference store for the optional, skippable 4-step learner setup.
 * Stores study preferences only — never raw prompts, messages, or voice data.
 */
object LearnerOnboardingStore {

    private const val PREFS_NAME = "bhasha_onboarding_prefs"
    private const val KEY_PRIMARY_LANG = "primary_language_code"
    private const val KEY_LEARNING_GOAL = "learning_goal"
    private const val KEY_TARGET_LANG = "target_language_code"
    private const val KEY_DAILY_MINUTES = "daily_minutes"
    private const val KEY_COMPLETED = "completed"
    private const val KEY_SKIPPED = "skipped"

    val supportedPrimaryLanguages: List<OnboardingLanguageOption> = listOf(
        OnboardingLanguageOption("bn", "Bangla"),
        OnboardingLanguageOption("en", "English")
    )

    val supportedTargetLanguages: List<OnboardingLanguageOption> = listOf(
        OnboardingLanguageOption("en-US", "English (US)"),
        OnboardingLanguageOption("en-GB", "English (UK)"),
        OnboardingLanguageOption("es", "Spanish"),
        OnboardingLanguageOption("ar", "Arabic"),
        OnboardingLanguageOption("hi", "Hindi"),
        OnboardingLanguageOption("ja", "Japanese"),
        OnboardingLanguageOption("de", "German")
    )

    val supportedDailyMinutes: List<Int> = listOf(5, 10, 15, 20)

    private var prefs: SharedPreferences? = null
    private val _preferences = MutableStateFlow(LearnerOnboardingPreferences())
    val preferences: StateFlow<LearnerOnboardingPreferences> = _preferences.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        val appPrefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = appPrefs
        _preferences.value = readFromPrefs(appPrefs)
    }

    fun save(updated: LearnerOnboardingPreferences) {
        val sanitizedMinutes = if (updated.dailyMinutes in supportedDailyMinutes) {
            updated.dailyMinutes
        } else {
            updated.dailyMinutes.coerceIn(5, 20)
        }
        val finalized = updated.copy(
            dailyMinutes = sanitizedMinutes,
            completed = true,
            skipped = false
        )
        _preferences.value = finalized
        prefs?.edit()?.apply {
            putString(KEY_PRIMARY_LANG, finalized.primaryLanguageCode)
            putString(KEY_LEARNING_GOAL, finalized.learningGoal.name)
            putString(KEY_TARGET_LANG, finalized.targetLanguageCode)
            putInt(KEY_DAILY_MINUTES, finalized.dailyMinutes)
            putBoolean(KEY_COMPLETED, true)
            putBoolean(KEY_SKIPPED, false)
            apply()
        }
    }

    fun skip() {
        val updated = _preferences.value.copy(skipped = true)
        _preferences.value = updated
        prefs?.edit()?.putBoolean(KEY_SKIPPED, true)?.apply()
    }

    fun clearPreferences() {
        _preferences.value = LearnerOnboardingPreferences()
        prefs?.edit()?.clear()?.apply()
    }

    fun resetForTest() {
        prefs?.edit()?.clear()?.apply()
        prefs = null
        _preferences.value = LearnerOnboardingPreferences()
    }

    fun targetLanguageLabel(code: String): String =
        supportedTargetLanguages.firstOrNull { it.code == code }?.label ?: code

    fun primaryLanguageLabel(code: String): String =
        supportedPrimaryLanguages.firstOrNull { it.code == code }?.label ?: code

    private fun readFromPrefs(sp: SharedPreferences): LearnerOnboardingPreferences {
        val goalName = sp.getString(KEY_LEARNING_GOAL, null)
        val goal = LearningPlanGoal.entries.firstOrNull { it.name == goalName }
            ?: LearningPlanGoal.EVERYDAY
        return LearnerOnboardingPreferences(
            primaryLanguageCode = sp.getString(KEY_PRIMARY_LANG, "bn") ?: "bn",
            learningGoal = goal,
            targetLanguageCode = sp.getString(KEY_TARGET_LANG, "en-US") ?: "en-US",
            dailyMinutes = sp.getInt(KEY_DAILY_MINUTES, 10).coerceIn(5, 20),
            completed = sp.getBoolean(KEY_COMPLETED, false),
            skipped = sp.getBoolean(KEY_SKIPPED, false)
        )
    }
}
