package fr.lunaison.core.cycle

import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class IrregularModeFertilityTest {
    private val first = LocalDate(2026, 1, 5)
    private val logs = (0 until 7).flatMap { cycle ->
        (0 until 4).map { day -> DayLog(first.plusDays(cycle * 28L + day), flow = Flow.MEDIUM) }
    }
    private val today = first.plusDays(6 * 28L + 8)

    @Test
    fun regularHistoryOffersAWindowWithoutTheMode() {
        val state = assertIs<CycleState.Known>(CycleAnalyzer.analyze(logs, null, today))
        assertEquals(FertilityStatus.AVAILABLE, state.fertilityStatus)
        assertNotNull(state.fertileWindow)
    }

    @Test
    fun irregularModeHidesTheWindowForEveryConsumer() {
        val state = assertIs<CycleState.Known>(CycleAnalyzer.analyze(logs, null, today, irregularMode = true))
        assertEquals(FertilityStatus.IRREGULAR_CYCLES, state.fertilityStatus)
        assertEquals(FertilityStatus.IRREGULAR_CYCLES, state.fertilityStatus(irregularCycles = false))
        assertNull(state.fertileWindow)
        assertFalse(state.inFertileWindow)
    }
}
