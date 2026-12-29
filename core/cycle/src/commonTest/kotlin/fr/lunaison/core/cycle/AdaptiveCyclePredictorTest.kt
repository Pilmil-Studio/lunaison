package fr.lunaison.core.cycle

import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AdaptiveCyclePredictorTest {

    private fun cyclesFromLengths(start: LocalDate, lengths: List<Int>): Pair<LocalDate, List<Cycle>> {
        var cur = start
        val out = mutableListOf<Cycle>()
        for (len in lengths) {
            val next = cur.plusDays(len.toLong())
            out += Cycle(cur, next)
            cur = next
        }
        return cur to out
    }

    @Test
    fun `sans historique utilise l a priori doux`() {
        val last = LocalDate(2026, 5, 1)
        val pred = AdaptiveCyclePredictor.predict(last, emptyList(), usualCycleLength = 30)

        assertEquals(30, pred.predictedCycleLength)
        assertEquals(LocalDate(2026, 5, 31), pred.start)
        assertEquals(Confidence.PROVISIONAL, pred.confidence)
        assertEquals(CycleConfig.PROVISIONAL_SPREAD, pred.spreadDays)
        assertFalse(pred.usedLutealAnchor)
    }

    @Test
    fun `un cycle atypique isole ne fausse pas la prediction sur historique regulier`() {
        val (last, cycles) = cyclesFromLengths(
            LocalDate(2026, 1, 1),
            listOf(28, 29, 28, 45, 28, 29),
        )
        val pred = AdaptiveCyclePredictor.predict(last, cycles)

        assertEquals(1, pred.outlierCyclesCount)
        assertTrue(pred.predictedCycleLength in 28..30, "attendu ~29j malgré le cycle de 45j, obtenu ${pred.predictedCycleLength}")
        assertEquals(Confidence.GOOD, pred.confidence)
    }

    @Test
    fun `ancrage luteal resserre la fenetre autour de l ovulation observee`() {
        val (last, cycles) = cyclesFromLengths(
            LocalDate(2026, 1, 1),
            listOf(30, 34, 28, 35),
        )
        val ovulation = last.plusDays(19)
        val pred = AdaptiveCyclePredictor.predict(
            lastStart = last,
            completedCycles = cycles,
            observedOvulationInCurrentCycle = ovulation,
        )

        assertTrue(pred.usedLutealAnchor)
        assertEquals(ovulation.plusDays(CycleConfig.LUTEAL_DAYS.toLong()), pred.start)
        assertEquals(CycleConfig.MIN_SPREAD, pred.spreadDays)
    }
    @Test
    fun anchoredDurationMatchesDateWithoutChangingHistoricalLength() {
        val (last, cycles) = cyclesFromLengths(LocalDate(2026, 1, 1), listOf(28, 28, 28))
        val plain = AdaptiveCyclePredictor.predict(last, cycles)
        val anchored = AdaptiveCyclePredictor.predict(last, cycles, observedOvulationInCurrentCycle = last.plusDays(20))
        assertEquals(33, anchored.predictedCycleLength)
        assertEquals(plain.predictedCycleLength, anchored.historicalCycleLength)
        assertEquals(last.plusDays(33), anchored.start)
    }

    @Test
    fun `une dispersion forte garde une confiance faible meme avec un ancrage`() {
        val (last, cycles) = cyclesFromLengths(LocalDate(2026, 1, 1), listOf(24, 40, 26, 38))
        val plain = AdaptiveCyclePredictor.predict(last, cycles)
        val anchored = AdaptiveCyclePredictor.predict(last, cycles, observedOvulationInCurrentCycle = last.plusDays(16))

        assertEquals(CycleConfig.MAX_SPREAD, plain.spreadDays)
        assertEquals(Confidence.LOW, plain.confidence)
        assertEquals(CycleConfig.MIN_SPREAD, anchored.spreadDays)
        assertEquals(Confidence.LOW, anchored.confidence)
    }

    @Test
    fun rejectsInvalidThermalAnchorEvenWithoutHistory() {
        val last = LocalDate(2026, 1, 1)
        for (history in listOf(emptyList(), cyclesFromLengths(last.plusDays(-28), listOf(28)).second)) {
            val result = AdaptiveCyclePredictor.predict(last, history, observedOvulationInCurrentCycle = last.plusDays(2))
            assertFalse(result.usedLutealAnchor)
            assertEquals(last.plusDays(28), result.start)
        }
    }

    @Test
    fun `douze cycles stables a 35 jours sans usualCycleLength predisent 35 jours`() {
        val (last, cycles) = cyclesFromLengths(LocalDate(2025, 1, 1), List(12) { 35 })
        val result = AdaptiveCyclePredictor.predict(last, cycles)
        assertEquals(35, result.predictedCycleLength)
        assertEquals(last.plusDays(35), result.start)
    }

    @Test
    fun `changement de regime reste detecte au sixieme cycle du nouveau regime`() {
        val (last, cycles) = cyclesFromLengths(
            LocalDate(2025, 1, 1),
            List(6) { 28 } + List(6) { 35 },
        )
        val result = AdaptiveCyclePredictor.predict(last, cycles)
        assertEquals(35, result.predictedCycleLength)
        assertEquals(last.plusDays(35), result.start)
    }
}
