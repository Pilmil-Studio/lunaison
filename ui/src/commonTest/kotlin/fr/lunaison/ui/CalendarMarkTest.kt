package fr.lunaison.ui

import fr.lunaison.core.model.Flow
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class CalendarMarkTest {
    private val today = LocalDate(2026, 4, 12)

    @Test
    fun emptyDaysOpenImmediatelyAndLoggedDaysShowTheirSummaryFirst() {
        val yesterday = LocalDate(2026, 4, 11)
        assertEquals(true, openCalendarEntry(yesterday, today, logged = false))
        assertEquals(false, openCalendarEntry(yesterday, today, logged = true))
        assertEquals(false, openCalendarEntry(yesterday, null, logged = true))
        assertEquals(true, openCalendarEntry(yesterday, yesterday, logged = true))
    }

    @Test
    fun predictionsStartTodayAndNeverCoverPastDays() {
        assertEquals(DayMark.NONE, calendarMark(LocalDate(2026, 4, 11), today, null, predicted = true))
        assertEquals(DayMark.PREDICTED, calendarMark(today, today, null, predicted = true))
        assertEquals(DayMark.PREDICTED, calendarMark(LocalDate(2026, 4, 13), today, null, predicted = true))
        assertEquals(DayMark.NONE, calendarMark(today, today, null, predicted = false))
    }

    @Test
    fun loggedFlowTakesPrecedenceOverPredictions() {
        assertEquals(DayMark.PERIOD, calendarMark(today, today, Flow.LIGHT, predicted = true))
        assertEquals(DayMark.SPOTTING, calendarMark(today, today, Flow.SPOTTING, predicted = true))
    }
}
