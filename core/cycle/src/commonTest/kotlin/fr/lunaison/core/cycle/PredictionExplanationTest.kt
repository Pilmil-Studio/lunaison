package fr.lunaison.core.cycle

import fr.lunaison.core.model.Baseline
import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PredictionExplanationTest {

    @Test
    fun `explique une estimation provisoire sans historique`() {
        val today = LocalDate(2026, 5, 10)
        val state = CycleAnalyzer.analyze(emptyList(), Baseline(AgeGroup.ADULT, lastPeriodStart = LocalDate(2026, 5, 1)), today) as CycleState.Known
        val lines = PredictionExplanation.lines(state)
        assertEquals(1, lines.size)
        assertTrue(lines.first().contains("provisoire"))
    }

    @Test
    fun `explique le changement durable et l atypique isole`() {
        val base = LocalDate(2025, 1, 1)
        val shifted = listOf(28, 28, 29, 28, 36, 36, 37)
        var cur = base
        val logs = mutableListOf<DayLog>()
        for (len in shifted) {
            logs += DayLog(cur, flow = Flow.MEDIUM)
            cur = cur.plusDays(len)
        }
        logs += DayLog(cur, flow = Flow.MEDIUM)
        val state = CycleAnalyzer.analyze(logs, Baseline(AgeGroup.ADULT), cur.plusDays(5)) as CycleState.Known
        assertTrue(state.stats.sustainedShiftDetected)
        assertTrue(PredictionExplanation.lines(state).any { it.contains("changement durable") })

        val outlier = listOf(28, 28, 45, 29, 28, 28)
        cur = base
        val outlierLogs = mutableListOf<DayLog>()
        for (len in outlier) {
            outlierLogs += DayLog(cur, flow = Flow.MEDIUM)
            cur = cur.plusDays(len)
        }
        outlierLogs += DayLog(cur, flow = Flow.MEDIUM)
        val outlierState = CycleAnalyzer.analyze(outlierLogs, Baseline(AgeGroup.ADULT), cur.plusDays(5)) as CycleState.Known
        assertTrue(outlierState.stats.outlierCyclesCount >= 1)
        assertTrue(PredictionExplanation.lines(outlierState).any { it.contains("atypique") })
    }
}
