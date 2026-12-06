package com.learntelugu.core.progress

import com.learntelugu.core.common.result.AppResult
import com.learntelugu.core.common.result.map
import kotlinx.datetime.LocalDate

class ProgressRepository(private val api: ProgressApi) {
    /** Loads progress; [month] is "YYYY-MM", or null for the learner's current month. */
    suspend fun load(month: String? = null): AppResult<Progress> = api.get(month).map { it.toProgress() }
}

internal fun ProgressDto.toProgress() = Progress(
    currentDay = currentDay,
    level = level,
    today = LocalDate.parse(today),
    streak = streak.current,
    longestStreak = streak.longest,
    completedToday = streak.completedToday,
    wordsLearned = wordsLearned,
    averageScore = averageScore,
    month = LocalDate.parse("$month-01"),
    completedDays = completedDays.map(LocalDate::parse).toSet(),
    wordsToRevise = wordsToRevise.map { RevisionWord(it.telugu, it.romanised, it.meaning, it.mistakes) },
)
