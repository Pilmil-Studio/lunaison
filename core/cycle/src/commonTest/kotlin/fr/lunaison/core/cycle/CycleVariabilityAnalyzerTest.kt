package fr.lunaison.core.cycle

import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CycleVariabilityAnalyzerTest {

    private fun periodStarts(vararg lengths: Int, start: LocalDate = LocalDate(2025, 1, 1)): List<DayLog> {
        val logs = mutableListOf<DayLog>()
        var cursor = start
        logs += DayLog(cursor, flow = Flow.MEDIUM)
        for (len in lengths) {
            cursor = cursor.plusDays(len)
            logs += DayLog(cursor, flow = Flow.MEDIUM)
        }
        return logs
    }

    @Test
    fun `retourne null avec moins de trois cycles complets`() {
        val logs = periodStarts(28, 29)
        assertNull(CycleVariabilityAnalyzer.analyze(logs, AgeGroup.ADULT, LocalDate(2025, 4, 1)))
    }

    @Test
    fun `calcule ecart decalages de sept jours et symptomes vasomoteurs`() {
        val lengths = intArrayOf(27, 29, 38, 23, 41, 26)
        val base = periodStarts(*lengths)
        val logs = base + listOf(
            DayLog(LocalDate(2025, 2, 10), symptoms = setOf(Symptom.HOT_FLASHES)),
            DayLog(LocalDate(2025, 3, 15), symptoms = setOf(Symptom.NIGHT_SWEATS, Symptom.SLEEP)),
        )
        val summary = CycleVariabilityAnalyzer.analyze(logs, AgeGroup.ADULT, LocalDate(2025, 10, 1), windowSize = 6)!!
        assertEquals(6, summary.cycleCount)
        assertFalse(summary.underReferenceSample)
        assertEquals(23, summary.minLength)
        assertEquals(41, summary.maxLength)
        assertEquals(18, summary.span)
        assertEquals(1, summary.shortCycleCount)
        assertEquals(1, summary.longCycleCount)
        assertTrue(summary.consecutiveShifts7Plus >= 4)
        assertEquals(CycleTrendDirection.VARIABLE, summary.trendDirection)
        assertEquals(2, summary.vasomotorDaysCount)
    }

    @Test
    fun `fenetre douze cycles et tendance d allongement`() {
        val logs = periodStarts(26, 27, 28, 27, 28, 29, 32, 33, 34, 35, 36, 37)
        val summary = CycleVariabilityAnalyzer.analyze(logs, AgeGroup.ADULT, LocalDate(2026, 5, 1), windowSize = 12)!!
        assertEquals(12, summary.cycleCount)
        assertEquals(12, summary.windowSize)
        assertEquals(CycleTrendDirection.LENGTHENING, summary.trendDirection)
    }

    @Test
    fun `sous six cycles signale echantillon limite et adapte les reperes avant 18 ans`() {
        val logs = periodStarts(22, 40, 29, 30)
        val summary = CycleVariabilityAnalyzer.analyze(logs, AgeGroup.UNDER_18, LocalDate(2025, 7, 1), windowSize = 6)!!
        assertTrue(summary.underReferenceSample)
        assertEquals(21..45, summary.usualRange)
        assertEquals(0, summary.shortCycleCount)
        assertEquals(0, summary.longCycleCount)
        assertEquals(CycleTrendDirection.INSUFFICIENT_DATA, summary.trendDirection)
    }

    @Test
    fun `un seul cycle atypique ne donne pas un allongement progressif`() {
        val logs = periodStarts(28, 28, 28, 28, 28, 45)
        val summary = CycleVariabilityAnalyzer.analyze(logs, AgeGroup.ADULT, LocalDate(2025, 10, 1), windowSize = 6)!!
        assertEquals(CycleTrendDirection.VARIABLE, summary.trendDirection)
    }

    @Test
    fun `detecte un intervalle passe de 60 jours ou plus comme repere STRAW stade moins 1`() {
        val logs = periodStarts(28, 36, 26, 72, 29)
        val summary = CycleVariabilityAnalyzer.analyze(logs, AgeGroup.ADULT, LocalDate(2025, 8, 1), windowSize = 6)!!
        assertEquals(1, summary.amenorrhea60PlusCount)
        assertTrue(summary.hasStrawLateMarker)
        assertEquals(2, summary.distinctShift7Episodes)
        assertTrue(summary.hasStrawEarlyMarker)
        assertEquals(72, summary.longestObservedInterval)
        assertNull(summary.ongoingGapDays)
    }

    @Test
    fun `un seul cycle atypique isole compte pour un episode distinct`() {
        val logs = periodStarts(28, 28, 36, 28, 28, 28)
        val summary = CycleVariabilityAnalyzer.analyze(logs, AgeGroup.ADULT, LocalDate(2025, 10, 1), windowSize = 6)!!
        assertEquals(2, summary.consecutiveShifts7Plus)
        assertEquals(1, summary.distinctShift7Episodes)
        assertFalse(summary.hasStrawEarlyMarker)
    }

    @Test
    fun `les reperes STRAW sont desactives avant 18 ans`() {
        val logs = periodStarts(28, 36, 28, 38, 70, 29)
        val summary = CycleVariabilityAnalyzer.analyze(logs, AgeGroup.UNDER_18, LocalDate(2025, 10, 1), windowSize = 6)!!
        assertFalse(summary.hasStrawEarlyMarker)
        assertFalse(summary.hasStrawLateMarker)
    }

    @Test
    fun `pas de faux ecart consecutif a travers un trou superieur a la duree plausible`() {
        val logs = periodStarts(28, 29, 95, 42, 41)
        val summary = CycleVariabilityAnalyzer.analyze(logs, AgeGroup.ADULT, LocalDate(2026, 1, 1), windowSize = 6)!!
        assertEquals(0, summary.consecutiveShifts7Plus)
        assertEquals(0, summary.distinctShift7Episodes)
        assertFalse(summary.hasStrawEarlyMarker)
        assertTrue(summary.hasStrawLateMarker)
    }

    @Test
    fun `detecte une absence de regles en cours de 60 jours ou plus`() {
        val logs = periodStarts(28, 29, 28, 29)
        val lastStart = LocalDate(2025, 1, 1).plusDays(28 + 29 + 28 + 29)
        val today = lastStart.plusDays(68)
        val summary = CycleVariabilityAnalyzer.analyze(logs, AgeGroup.ADULT, today, windowSize = 6)!!
        assertEquals(0, summary.amenorrhea60PlusCount)
        assertEquals(68, summary.ongoingGapDays)
        assertTrue(summary.hasStrawLateMarker)
        assertFalse(summary.hasStrawEarlyMarker)
        assertEquals(68, summary.longestObservedInterval)
    }
}
