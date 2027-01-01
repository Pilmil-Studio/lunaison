package fr.lunaison.ui

import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.Mood
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PeriodChangeTest {
    private val date = LocalDate(2026, 4, 12)
    private val change = PeriodChange(date, Flow.SPOTTING, Flow.LIGHT)

    @Test
    fun undoRestoresSpottingAndPreservesLaterEntries() {
        val edited = DayLog(date, flow = Flow.LIGHT, moods = setOf(Mood.CALM), note = "Exemple")
        assertEquals(edited.copy(flow = Flow.SPOTTING), change.undo(edited))
    }

    @Test
    fun undoLeavesAnotherDayOrCorrectionAlone() {
        assertNull(change.undo(DayLog(date, flow = Flow.HEAVY)))
        assertNull(change.undo(DayLog(LocalDate(2026, 4, 13), flow = Flow.LIGHT)))
    }

    @Test
    fun undoCanRestoreAnEmptyDay() {
        assertEquals(DayLog(date), change.copy(previous = null).undo(DayLog(date, flow = Flow.LIGHT)))
    }
}
