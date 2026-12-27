package fr.lunaison.core.cycle

import fr.lunaison.core.model.Baseline
import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.plusDays
import fr.lunaison.core.model.tr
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
        assertTrue(lines.first().contains(tr("provisoire", "Provisional", pl = "Wstępne", uk = "Попередній", es = "provisional", de = "Vorläufige")))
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
        assertTrue(PredictionExplanation.lines(state).any { it.contains(tr("changement durable", "lasting shift", pl = "trwałą zmianę", uk = "тривала зміна", es = "cambio duradero", de = "anhaltende Veränderung")) })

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
        assertTrue(PredictionExplanation.lines(outlierState).any { it.contains(tr("atypique", "outlier", pl = "nietypow", uk = "нетипов", es = "atípico", de = "Ausreißer")) })
    }

    @Test
    fun `apres un changement durable les anciens cycles proches ne sont pas retenus`() {
        var start = LocalDate(2025, 1, 1)
        val cycles = (List(9) { 28 } + List(3) { 33 }).map { length ->
            Cycle(start, start.plusDays(length)).also { start = it.nextStart }
        }
        val prediction = AdaptiveCyclePredictor.predict(start, cycles)
        assertTrue(prediction.sustainedShiftDetected)
        assertEquals(33, prediction.predictedCycleLength)
    }

    @Test
    fun `un changement durable garde au moins les trois derniers cycles`() {
        var start = LocalDate(2025, 1, 1)
        val cycles = (List(9) { 28 } + listOf(33, 38, 38)).map { length ->
            Cycle(start, start.plusDays(length)).also { start = it.nextStart }
        }
        val prediction = AdaptiveCyclePredictor.predict(start, cycles)
        assertTrue(prediction.sustainedShiftDetected)
        // Avec les deux seuls cycles de 38 j, la prévision serait de 37 j.
        assertEquals(36, prediction.predictedCycleLength)
    }
}
