package fr.lunaison.core.cycle

import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.Baseline
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.daysTo
import fr.lunaison.core.model.of
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CyclePredictionEdgeCasesTest {

    private val d0 = LocalDate.of(2026, 1, 5)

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
    fun `AdaptiveCyclePredictor ignore cycles non plausibles et pondere un seul cycle`() {
        val (last, cycles) = cyclesFromLengths(d0, listOf(10, 32, 120))
        val pred = AdaptiveCyclePredictor.predict(last, cycles, usualCycleLength = 28)

        // Seul le cycle de 32j est plausible (entre 15 et 90)
        assertEquals(Confidence.LOW, pred.confidence)
        assertEquals(CycleConfig.PROVISIONAL_SPREAD, pred.spreadDays)
        assertTrue(pred.predictedCycleLength in 29..31)
    }

    @Test
    fun `AdaptiveCyclePredictor ignore ancrage luteal si ovulation trop precoce`() {
        val (last, cycles) = cyclesFromLengths(d0, listOf(28, 28, 28))
        val tooEarly = last.plusDays(3)
        val pred = AdaptiveCyclePredictor.predict(last, cycles, observedOvulationInCurrentCycle = tooEarly)

        assertFalse(pred.usedLutealAnchor)
        assertEquals(last.plusDays(28), pred.start)
    }

    @Test
    fun `AdaptiveCyclePredictor deux cycles donnent confiance LOW et marge d au moins 3 jours`() {
        val (last, cycles) = cyclesFromLengths(d0, listOf(28, 28))
        val pred = AdaptiveCyclePredictor.predict(last, cycles)

        assertEquals(Confidence.LOW, pred.confidence)
        assertTrue(pred.spreadDays >= 3)
    }

    @Test
    fun `un retard significatif laisse la fenetre indeterminee`() {
        val baseline = Baseline(AgeGroup.ADULT, lastPeriodStart = d0, usualCycleLength = 28, usualPeriodLength = 5)
        val late = assertIs<CycleState.Known>(CycleAnalyzer.analyze(emptyList(), baseline, d0.plusDays(35)))
        assertTrue(late.possiblePregnancyHint)
        assertEquals(FertilityStatus.LATE, late.fertilityStatus)
        assertNull(late.fertileWindow)
    }

    @Test
    fun `upcomingDayForecasts et upcoming respectent la fenetre et le plafonnement de marge`() {
        val baseline = Baseline(AgeGroup.ADULT, lastPeriodStart = d0, usualCycleLength = 28, usualPeriodLength = 4)
        val state = assertIs<CycleState.Known>(CycleAnalyzer.analyze(emptyList(), baseline, d0.plusDays(26)))

        val forecasts = state.upcomingDayForecasts(5)
        assertEquals(5, forecasts.size)
        // J+2 = d0 + 28 = début des règles probables
        assertTrue(forecasts[1].inLikelyPeriod)
        assertEquals(Phase.MENSTRUAL, forecasts[1].phase)

        val upcoming = state.upcoming(10)
        assertEquals(10, upcoming.size)
        val lastPred = upcoming.last()
        val halfSpan = lastPred.start.daysTo(lastPred.latest)
        assertEquals(CycleConfig.MAX_SPREAD + 4, halfSpan)
    }

    @Test
    fun `phaseInCycle retourne null hors cycle et utilise DEFAULT_PERIOD_LENGTH sans period`() {
        val cycle = Cycle(d0, d0.plusDays(28))
        assertNull(CycleAnalyzer.phaseInCycle(d0.plusDays(-1), cycle, null))
        assertNull(CycleAnalyzer.phaseInCycle(d0.plusDays(28), cycle, null))
        assertEquals(Phase.MENSTRUAL, CycleAnalyzer.phaseInCycle(d0.plusDays(4), cycle, null))
        assertEquals(Phase.FOLLICULAR, CycleAnalyzer.phaseInCycle(d0.plusDays(5), cycle, null))
    }

    @Test
    fun `median et standardDeviation gerent cas pairs et taille inferieure a 2`() {
        assertEquals(29, median(listOf(28, 29))) // (28+29)/2.0 = 28.5 -> 29
        assertEquals(0.0, standardDeviation(emptyList()))
        assertEquals(0.0, standardDeviation(listOf(28)))
        assertTrue(standardDeviation(listOf(26, 30)) > 2.8)
    }

    @Test
    fun `upcomingDayForecasts aux bornes next start et next latest sans regles ne projette pas folliculaire`() {
        val d0 = LocalDate(2025, 10, 1)
        val logs = (0..2).flatMap { i ->
            val start = d0.plusDays((i * 28).toLong())
            (0..3).map { d -> DayLog(start.plusDays(d.toLong()), flow = Flow.MEDIUM) }
        }
        val lastStart = d0.plusDays(56)
        val atStart = CycleAnalyzer.analyze(logs, null, lastStart.plusDays(28)) as CycleState.Known
        assertEquals(atStart.next.start, atStart.today)
        val forecastsFromStart = atStart.upcomingDayForecasts(7)
        assertTrue(forecastsFromStart.none { it.phase == Phase.FOLLICULAR })
        assertTrue(forecastsFromStart.any { it.date > atStart.next.latest && it.phase == Phase.LATE })

        val atLatest = CycleAnalyzer.analyze(logs, null, atStart.next.latest) as CycleState.Known
        val forecastsFromLatest = atLatest.upcomingDayForecasts(3)
        assertTrue(forecastsFromLatest.all { !it.inLikelyPeriod && it.phase == Phase.LATE })
    }
}
