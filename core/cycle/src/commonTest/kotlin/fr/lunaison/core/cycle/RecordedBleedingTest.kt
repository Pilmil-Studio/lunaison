package fr.lunaison.core.cycle

import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.Pain
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RecordedBleedingTest {
    private val today = LocalDate(2026, 12, 5)

    @Test
    fun recordsLongIntervalsWithoutAddingUnloggedBleedingDays() {
        val summary = RecordedBleeding.summarize(
            listOf(
                DayLog(LocalDate(2026, 6, 10), flow = Flow.LIGHT),
                DayLog(LocalDate(2026, 10, 10), flow = Flow.HEAVY),
                DayLog(LocalDate(2026, 10, 12), flow = Flow.MEDIUM, pain = Pain.MODERATE),
                DayLog(LocalDate(2026, 10, 13), flow = Flow.SPOTTING),
                DayLog(LocalDate(2026, 11, 12)),
                DayLog(LocalDate(2026, 12, 6), flow = Flow.HEAVY, pain = Pain.SEVERE),
            ),
            today,
        )

        assertEquals(2, summary.periods.size)
        assertNull(summary.periods.first().intervalSincePreviousStart)
        assertEquals(RecordedPeriod(LocalDate(2026, 10, 10), 122, 2, 1), summary.periods.last())
        assertEquals(4, summary.loggedDays)
        assertEquals(1, summary.spottingDays)
        assertEquals(1, summary.bothersomePainDays)
    }

    @Test
    fun doesNotCreatePeriodStartsFromSpottingOrTheWindowBoundary() {
        val summary = RecordedBleeding.summarize(
            listOf(
                DayLog(LocalDate(2026, 6, 4), flow = Flow.MEDIUM),
                DayLog(LocalDate(2026, 6, 5), flow = Flow.LIGHT),
                DayLog(LocalDate(2026, 6, 15), flow = Flow.SPOTTING),
            ),
            today,
        )

        assertEquals(LocalDate(2026, 6, 5), summary.from)
        assertTrue(summary.periods.isEmpty())
        assertEquals(2, summary.loggedDays)
        assertEquals(1, summary.spottingDays)
    }
}
