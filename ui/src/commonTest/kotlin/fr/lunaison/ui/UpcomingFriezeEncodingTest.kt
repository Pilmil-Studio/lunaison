package fr.lunaison.ui

import fr.lunaison.core.cycle.CycleAnalyzer
import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.Mood
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * Tests multiplateformes (Android + simulateur iOS) sur l'encodage redondant observation vs estimation
 * et le dévoilement progressif de la frise.
 */
class UpcomingFriezeEncodingTest {
    // 4 débuts de règles (cycles de 28, 28 et 31 jours) ; aujourd'hui = 2 novembre (règles probables dans les 7 prochains jours).
    private val today = LocalDate(2026, 11, 2)
    private val starts = listOf(
        LocalDate(2026, 7, 13),
        LocalDate(2026, 8, 10),
        LocalDate(2026, 9, 7),
        LocalDate(2026, 10, 8),
    )

    private fun knownCycle(extraLogs: List<DayLog> = emptyList()): CycleState.Known {
        val baseLogs = starts.flatMap { start ->
            listOf(
                DayLog(start, flow = Flow.MEDIUM),
                DayLog(start.plusDays(1), flow = Flow.HEAVY),
                DayLog(start.plusDays(2), flow = Flow.LIGHT),
            )
        }
        return CycleAnalyzer.analyze(baseLogs + extraLogs, baseline = null, today = today) as CycleState.Known
    }

    @Test
    fun buildFriezeDaysStartsWithObservedTodayFollowedBySevenEstimatedDays() {
        val todayLog = DayLog(today, symptoms = setOf(Symptom.BLOATING), moods = setOf(Mood.CALM))
        val cycle = knownCycle(listOf(todayLog))
        val days = buildFriezeDays(cycle, todayLog)

        assertEquals(8, days.size)
        assertEquals(today, days.first().date)
        assertTrue(days.first().isObserved)
        assertEquals(FriezeKind.OBSERVED_LOGGED, days.first().kind)
        assertTrue(days.drop(1).all { !it.isObserved })
        assertTrue(days.drop(1).any { it.kind == FriezeKind.ESTIMATED_LIKELY_PERIOD })
        assertTrue(days.drop(1).any { it.kind == FriezeKind.ESTIMATED_PHASE })
    }

    @Test
    fun buildFriezeDaysDistinguishesObservedBleedingLoggedAndEmpty() {
        val bleedingLog = DayLog(today, flow = Flow.MEDIUM)
        val loggedNoBleeding = DayLog(today, moods = setOf(Mood.CALM))
        val emptyLog = DayLog(today)
        val cycle = knownCycle()

        assertEquals(FriezeKind.OBSERVED_BLEEDING, buildFriezeDays(cycle, bleedingLog).first().kind)
        assertEquals(FriezeKind.OBSERVED_LOGGED, buildFriezeDays(cycle, loggedNoBleeding).first().kind)
        assertEquals(FriezeKind.OBSERVED_EMPTY, buildFriezeDays(cycle, emptyLog).first().kind)
        assertEquals(FriezeKind.OBSERVED_EMPTY, buildFriezeDays(cycle, null).first().kind)
    }

    @Test
    fun labelsAndDescriptionsClearlySeparateObservedEmptyAndEstimated() {
        val observedLabel = friezeKindLabel(FriezeKind.OBSERVED_LOGGED)
        val emptyLabel = friezeKindLabel(FriezeKind.OBSERVED_EMPTY)
        val estimatedLabel = friezeKindLabel(FriezeKind.ESTIMATED_PHASE)

        assertTrue(observedLabel.isNotBlank())
        assertTrue(emptyLabel.isNotBlank())
        assertTrue(estimatedLabel.isNotBlank())
        assertNotEquals(observedLabel, estimatedLabel)
        assertNotEquals(emptyLabel, estimatedLabel)
        assertNotEquals(observedLabel, emptyLabel)

        val cycle = knownCycle()
        val days = buildFriezeDays(cycle, DayLog(today, flow = Flow.LIGHT))
        val observedDesc = friezeDayDescription(days.first(), Format.phaseShort(days.first().phase))
        val likelyDay = days.first { it.isLikelyPeriod }
        val likelyDesc = friezeDayDescription(likelyDay, Format.phaseShort(likelyDay.phase))
        val otherEstimated = days.first { it.kind == FriezeKind.ESTIMATED_PHASE }
        val otherDesc = friezeDayDescription(otherEstimated, Format.phaseShort(otherEstimated.phase))

        assertNotEquals(observedDesc, likelyDesc)
        assertNotEquals(likelyDesc, otherDesc)
        assertNotEquals(observedDesc, otherDesc)
    }

    @Test
    fun detailSummaryNeverExposesFreeNoteOrIntimateContent() {
        val secretNote = "Note intime confidentielle 12345"
        val todayLog = DayLog(today, symptoms = setOf(Symptom.BLOATING), note = secretNote)
        val cycle = knownCycle(listOf(todayLog))
        val days = buildFriezeDays(cycle, todayLog)

        days.forEach { day ->
            val summary = friezeDetailSummary(day, Format.phaseShort(day.phase))
            assertTrue(summary.isNotBlank())
            assertFalse(summary.contains(secretNote))
        }
    }
}
