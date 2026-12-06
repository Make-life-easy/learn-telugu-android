package com.learntelugu.core.progress

import kotlinx.datetime.LocalDate

/** The learner's progress, for the Progress tab and the Profile badges. Zeros until lessons are done. */
data class Progress(
    /** The lesson day the learner is on (completed lessons + 1). */
    val currentDay: Int,
    val level: Int,
    /** The learner's local date, decided by the server from their time zone. */
    val today: LocalDate,
    /** The streak to show today: 0 once it is broken. */
    val streak: Int,
    val longestStreak: Int,
    val completedToday: Boolean,
    val wordsLearned: Int,
    /** Percent over post-tests, or null before the first one. */
    val averageScore: Int?,
    /** First day of the month the calendar shows. */
    val month: LocalDate,
    val completedDays: Set<LocalDate>,
    val wordsToRevise: List<RevisionWord>,
) {
    /** Nothing learned yet: the screens show a first-lesson hint. */
    val isEmpty: Boolean get() = wordsLearned == 0 && averageScore == null && streak == 0 && completedDays.isEmpty()
}

data class RevisionWord(
    val telugu: String,
    val romanised: String,
    /** Hindi or English, following the learner's "Explain in" setting. */
    val meaning: String,
    val mistakes: Int,
)
