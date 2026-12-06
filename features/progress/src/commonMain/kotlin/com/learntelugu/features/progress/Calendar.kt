package com.learntelugu.features.progress

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.plus

private const val DAYS_PER_WEEK = 7

/**
 * The month as weeks starting on Monday. Cells before the 1st and after the last day are null,
 * so every week has 7 cells.
 */
internal fun calendarWeeks(month: LocalDate): List<List<LocalDate?>> {
    val first = LocalDate(month.year, month.month, 1)
    // toEpochDays() is Int on Android and Long on iOS.
    val daysInMonth = (first.plus(DatePeriod(months = 1)).toEpochDays() - first.toEpochDays()).toInt()
    val leading = first.dayOfWeek.isoDayNumber - 1
    val cells = List<LocalDate?>(leading) { null } + (0 until daysInMonth).map { first.plus(DatePeriod(days = it)) }
    val trailing = (DAYS_PER_WEEK - cells.size % DAYS_PER_WEEK) % DAYS_PER_WEEK
    return (cells + List(trailing) { null }).chunked(DAYS_PER_WEEK)
}

/** e.g. "October 2026". */
internal fun monthTitle(month: LocalDate): String =
    month.month.name.lowercase().replaceFirstChar { it.uppercase() } + " " + month.year
