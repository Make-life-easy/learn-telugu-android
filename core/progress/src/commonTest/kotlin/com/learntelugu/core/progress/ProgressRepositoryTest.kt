package com.learntelugu.core.progress

import com.learntelugu.core.common.result.AppError
import com.learntelugu.core.common.result.AppResult
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProgressRepositoryTest {

    private val dto = ProgressDto(
        currentDay = 9,
        level = 1,
        today = "2026-10-11",
        streak = StreakDto(current = 6, longest = 6, completedToday = false),
        wordsLearned = 42,
        averageScore = 86,
        month = "2026-10",
        completedDays = listOf("2026-10-05", "2026-10-10"),
        wordsToRevise = listOf(RevisionWordDto(wordId = 1, telugu = "అమ్మ", meaning = "Mother", mistakes = 2)),
    )

    @Test
    fun mapsServerFieldsToAppTypes() = runTest {
        var askedMonth: String? = "unset"
        val repository = ProgressRepository { month -> askedMonth = month; AppResult.Success(dto) }

        val progress = (repository.load() as AppResult.Success).data

        assertNull(askedMonth)
        assertEquals(LocalDate(2026, 10, 11), progress.today)
        assertEquals(LocalDate(2026, 10, 1), progress.month)
        assertEquals(setOf(LocalDate(2026, 10, 5), LocalDate(2026, 10, 10)), progress.completedDays)
        assertEquals(6, progress.streak)
        assertEquals(86, progress.averageScore)
        assertEquals("అమ్మ", progress.wordsToRevise.single().telugu)
    }

    @Test
    fun newLearnerIsEmpty() = runTest {
        val empty = ProgressDto(today = "2026-12-07", month = "2026-12")
        val progress = (ProgressRepository { AppResult.Success(empty) }.load() as AppResult.Success).data

        assertTrue(progress.isEmpty)
        assertNull(progress.averageScore)
        assertEquals(1, progress.currentDay)
    }

    @Test
    fun passesFailuresThrough() = runTest {
        val result = ProgressRepository { AppResult.Failure(AppError.Network) }.load("2026-10")
        assertIs<AppResult.Failure>(result)
    }
}
