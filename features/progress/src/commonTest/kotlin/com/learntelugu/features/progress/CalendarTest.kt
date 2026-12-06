package com.learntelugu.features.progress

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CalendarTest {

    @Test
    fun october2026StartsOnThursday() {
        val weeks = calendarWeeks(LocalDate(2026, 10, 1))
        assertEquals(listOf(null, null, null), weeks.first().take(3))
        assertEquals(LocalDate(2026, 10, 1), weeks.first()[3])
        assertEquals(31, weeks.flatten().count { it != null })
    }

    @Test
    fun december2026StartsOnTuesday() {
        val first = calendarWeeks(LocalDate(2026, 12, 15)).first()
        assertNull(first[0])
        assertEquals(LocalDate(2026, 12, 1), first[1])
    }

    @Test
    fun leapFebruaryHas29Days() {
        assertEquals(29, calendarWeeks(LocalDate(2028, 2, 1)).flatten().count { it != null })
    }

    @Test
    fun monthStartingOnMondayHasNoBlanks() {
        // June 2026 starts on a Monday.
        assertEquals(LocalDate(2026, 6, 1), calendarWeeks(LocalDate(2026, 6, 1)).first().first())
    }

    @Test
    fun everyWeekHasSevenCells() {
        assertTrue(calendarWeeks(LocalDate(2026, 10, 1)).all { it.size == 7 })
    }

    @Test
    fun titleIsMonthAndYear() {
        assertEquals("October 2026", monthTitle(LocalDate(2026, 10, 1)))
    }
}
