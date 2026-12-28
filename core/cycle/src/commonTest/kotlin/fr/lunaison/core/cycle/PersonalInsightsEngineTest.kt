package fr.lunaison.core.cycle

import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class PersonalInsightsEngineTest {
    private val today = LocalDate(2024, 3, 31)

    @Test
    fun separatesMissingPainAndExplicitAbsence() {
        val logs = listOf(
            DayLog(today, symptoms = setOf(Symptom.FATIGUE)),
            DayLog(today.minusDays(1), pain = Pain.NONE),
            DayLog(today.minusDays(90), pain = Pain.SEVERE),
            DayLog(today.minusDays(91), pain = Pain.SEVERE),
            DayLog(today.plusDays(1), pain = Pain.SEVERE),
            DayLog(today.minusDays(2)),
        )
        val result = PersonalInsightsEngine.analyze(logs, today, 3)
        assertEquals(91, result.calendarDays)
        assertEquals(3, result.loggedDays)
        assertEquals(2, result.painEntries)
        assertEquals(1, result.disruptivePainDays)
        assertEquals(1, result.symptoms[Symptom.FATIGUE])
        assertEquals(4, PersonalInsightsEngine.analyze(logs, today, 0).loggedDays)
    }

    @Test
    fun countsOnlyCyclesWithRatingsAndExcludesTheNextStart() {
        val cycles = (4 downTo 1).map { Cycle(today.minusDays(it * 28), today.minusDays((it - 1) * 28)) }
        val logs = listOf(
            DayLog(today.minusDays(112), pain = Pain.MODERATE),
            DayLog(today.minusDays(84), pain = Pain.SEVERE),
            DayLog(today.minusDays(56), pain = Pain.NONE),
            DayLog(today, pain = Pain.SEVERE),
        )
        val result = PersonalInsightsEngine.analyze(logs, today, 6, cycles)
        assertEquals(PainCount(2, 3), result.recurringPain)
        assertEquals(4, result.monthlyPain.values.sumOf { it.rated })
        assertEquals(null, PersonalInsightsEngine.analyze(logs, today, 3, cycles).recurringPain)
        assertEquals(null, PersonalInsightsEngine.analyze(logs, today, 6).recurringPain)
    }

    @Test
    fun emptyHistory() {
        val result = PersonalInsightsEngine.analyze(emptyList(), today, 0)
        assertEquals(0, result.loggedDays)
        assertEquals(0, result.painEntries)
    }
}
