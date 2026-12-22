package com.example.banglatranslator

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.banglatranslator.data.FlashcardSrsRepository
import com.example.banglatranslator.data.VocabularyRepository
import com.example.banglatranslator.model.FlashcardRating
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VocabularySaveAndSrsTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        VocabularyRepository.init(context)
        VocabularyRepository.clearSavedWordsForTest()
        FlashcardSrsRepository.init(context)
        FlashcardSrsRepository.resetProgress()
    }

    @Test
    fun saveWord_deduplicatesAndAppearsInSavedFilterAndSrsDueCards() {
        val addedFirst = VocabularyRepository.saveWord(
            word = "Good morning",
            meaning = "সুপ্রভাত",
            example = "Good morning, how are you?"
        )
        val addedDuplicate = VocabularyRepository.saveWord(
            word = "good morning",
            meaning = "সুপ্রভাত"
        )
        val addedBlank = VocabularyRepository.saveWord(word = "   ", meaning = "Meaning")

        assertTrue(addedFirst)
        assertFalse(addedDuplicate)
        assertFalse(addedBlank)
        assertTrue(VocabularyRepository.isWordSaved("GOOD MORNING"))

        val savedOnly = VocabularyRepository.filter(cefr = null, listFilter = "saved", search = "")
        assertEquals(1, savedOnly.size)
        val savedEntry = savedOnly.first()
        assertEquals("Good morning", savedEntry.word)
        assertEquals("সুপ্রভাত", savedEntry.banglaMeaning)

        val dueBefore = FlashcardSrsRepository.getDueCards(savedOnly, nowMs = 1_000_000L)
        assertEquals(1, dueBefore.size)
        assertEquals(savedEntry.id, dueBefore.first().id)

        FlashcardSrsRepository.recordReview(savedEntry.id, FlashcardRating.GOOD)
        val dueAfter = FlashcardSrsRepository.getDueCards(savedOnly, nowMs = System.currentTimeMillis())
        assertTrue(dueAfter.isEmpty())
    }
}
