package com.example.banglatranslator.data

import android.content.Context
import android.content.SharedPreferences
import com.example.banglatranslator.data.intelligence.LearnerIntelligenceEngine
import com.example.banglatranslator.model.FlashcardProgress
import com.example.banglatranslator.model.FlashcardRating
import com.example.banglatranslator.model.VocabularyEntry
import com.example.banglatranslator.model.intelligence.LearningEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * SM-2 Spaced-Repetition scheduler for Oxford 3000/5000 vocabulary flashcards.
 * Persists review intervals, ease factors, and due timestamps locally.
 */
object FlashcardSrsRepository {

    private const val PREFS_NAME = "vocab_srs_prefs"
    private const val KEY_PROGRESS_MAP = "srs_progress_json"
    private const val KEY_TOTAL_REVIEWS = "srs_total_reviews"
    private const val ONE_DAY_MS = 24L * 60L * 60L * 1000L
    private const val TEN_MINUTES_MS = 10L * 60L * 1000L

    private var prefs: SharedPreferences? = null

    private val _progressMap = MutableStateFlow<Map<Int, FlashcardProgress>>(emptyMap())
    val progressMap: StateFlow<Map<Int, FlashcardProgress>> = _progressMap.asStateFlow()

    private val _totalReviews = MutableStateFlow(0)
    val totalReviews: StateFlow<Int> = _totalReviews.asStateFlow()

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            loadState()
        }
    }

    private fun loadState() {
        val raw = prefs?.getString(KEY_PROGRESS_MAP, null)
        _totalReviews.value = prefs?.getInt(KEY_TOTAL_REVIEWS, 0) ?: 0
        if (raw.isNullOrBlank()) return
        try {
            val arr = JSONArray(raw)
            val map = mutableMapOf<Int, FlashcardProgress>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val wordId = obj.getInt("wordId")
                val ratingName = obj.optString("lastRating", "")
                val rating = FlashcardRating.entries.firstOrNull { it.name == ratingName }
                map[wordId] = FlashcardProgress(
                    wordId = wordId,
                    repetitions = obj.optInt("repetitions", 0),
                    intervalDays = obj.optInt("intervalDays", 0),
                    easeFactor = obj.optDouble("easeFactor", 2.5).toFloat(),
                    nextReviewEpochMs = obj.optLong("nextReviewEpochMs", 0L),
                    lastReviewedEpochMs = obj.optLong("lastReviewedEpochMs", 0L),
                    lastRating = rating
                )
            }
            _progressMap.value = map
        } catch (_: Exception) {
            _progressMap.value = emptyMap()
        }
    }

    private fun saveState() {
        val arr = JSONArray()
        _progressMap.value.values.forEach { p ->
            arr.put(JSONObject().apply {
                put("wordId", p.wordId)
                put("repetitions", p.repetitions)
                put("intervalDays", p.intervalDays)
                put("easeFactor", p.easeFactor.toDouble())
                put("nextReviewEpochMs", p.nextReviewEpochMs)
                put("lastReviewedEpochMs", p.lastReviewedEpochMs)
                put("lastRating", p.lastRating?.name ?: "")
            })
        }
        prefs?.edit()
            ?.putString(KEY_PROGRESS_MAP, arr.toString())
            ?.putInt(KEY_TOTAL_REVIEWS, _totalReviews.value)
            ?.apply()
    }

    fun getDueCards(
        entries: List<VocabularyEntry>,
        nowMs: Long = System.currentTimeMillis()
    ): List<VocabularyEntry> {
        val map = _progressMap.value
        return entries.filter { entry ->
            val p = map[entry.id]
            p == null || p.nextReviewEpochMs <= nowMs
        }.sortedWith(compareBy<VocabularyEntry>(
            { map[it.id]?.nextReviewEpochMs ?: 0L },
            { it.id }
        ))
    }

    fun previewNextIntervalLabel(wordId: Int, rating: FlashcardRating): String {
        val existing = _progressMap.value[wordId] ?: FlashcardProgress(wordId = wordId)
        val computed = computeUpdatedProgress(existing, rating, System.currentTimeMillis())
        return when {
            rating == FlashcardRating.AGAIN -> "10 min"
            computed.intervalDays <= 1 -> "1 day"
            else -> "${computed.intervalDays} days"
        }
    }

    fun recordReview(wordId: Int, rating: FlashcardRating) {
        val now = System.currentTimeMillis()
        val existing = _progressMap.value[wordId] ?: FlashcardProgress(wordId = wordId)
        val updated = computeUpdatedProgress(existing, rating, now)
        val nextMap = _progressMap.value.toMutableMap()
        nextMap[wordId] = updated
        _progressMap.value = nextMap
        _totalReviews.value = _totalReviews.value + 1
        saveState()
        ProductLifecycleRepository.recordDailyPractice()
        LearnerIntelligenceEngine.recordEvent(
            LearningEvent.VocabularyReviewed(
                reviewRating = rating.name.lowercase(),
                timestampEpochMs = now
            )
        )
        LearnerIntelligenceEngine.markMissionStepCompleted("mission_vocab_recall")
    }

    fun resetProgress() {
        _progressMap.value = emptyMap()
        _totalReviews.value = 0
        saveState()
    }

    private fun computeUpdatedProgress(
        current: FlashcardProgress,
        rating: FlashcardRating,
        nowMs: Long
    ): FlashcardProgress {
        val q = rating.quality
        val newEase = max(
            1.3f,
            current.easeFactor + (0.1f - (5 - q) * (0.08f + (5 - q) * 0.02f))
        )

        if (rating == FlashcardRating.AGAIN) {
            return current.copy(
                repetitions = 0,
                intervalDays = 0,
                easeFactor = newEase,
                nextReviewEpochMs = nowMs + TEN_MINUTES_MS,
                lastReviewedEpochMs = nowMs,
                lastRating = rating
            )
        }

        val nextReps = current.repetitions + 1
        val nextIntervalDays = when {
            nextReps == 1 -> if (rating == FlashcardRating.EASY) 4 else 1
            nextReps == 2 -> if (rating == FlashcardRating.HARD) 3 else 6
            else -> {
                val base = max(1, current.intervalDays) * newEase
                val multiplier = when (rating) {
                    FlashcardRating.HARD -> 0.8f
                    FlashcardRating.GOOD -> 1.0f
                    FlashcardRating.EASY -> 1.3f
                    FlashcardRating.AGAIN -> 0.5f
                }
                max(1, (base * multiplier).roundToInt())
            }
        }

        return current.copy(
            repetitions = nextReps,
            intervalDays = nextIntervalDays,
            easeFactor = newEase,
            nextReviewEpochMs = nowMs + nextIntervalDays * ONE_DAY_MS,
            lastReviewedEpochMs = nowMs,
            lastRating = rating
        )
    }
}
