package fr.lunaison.ui

import fr.lunaison.core.cycle.Phase
import fr.lunaison.core.cycle.PregnancyOdds
import fr.lunaison.core.cycle.UpcomingDayForecast
import fr.lunaison.core.model.of
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate
import java.util.Locale
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class UpcomingFriezeTest {
    private val initial = Locale.getDefault()

    @AfterTest
    fun restore() = Locale.setDefault(initial)

    // Mercredi 18 novembre 2026 : les prévisions commencent jeudi 19.
    private val today = LocalDate.of(2026, 11, 18)

    private fun week(vararg days: Pair<Phase, Boolean>): List<UpcomingDayForecast> =
        days.mapIndexed { i, (phase, likely) ->
            UpcomingDayForecast(today.plusDays(i + 1L), dayOfCycle = 10 + i, phase = phase, odds = PregnancyOdds.LOW, inLikelyPeriod = likely)
        }

    @Test
    fun `aucun changement quand la phase reste la même`() {
        val f = week(*Array(7) { Phase.FOLLICULAR to false })
        assertEquals(UpcomingChange.NoChange, upcomingChange(Phase.FOLLICULAR, false, f))
    }

    @Test
    fun `règles probables nommées au premier jour concerné`() {
        val f = week(
            Phase.LUTEAL to false, Phase.LUTEAL to false, Phase.LUTEAL to false,
            Phase.MENSTRUAL to true, Phase.MENSTRUAL to true, Phase.MENSTRUAL to true, Phase.MENSTRUAL to true,
        )
        assertEquals(UpcomingChange.PeriodLikely(today.plusDays(4)), upcomingChange(Phase.LUTEAL, false, f))
    }

    @Test
    fun `déjà en règles probables aujourd'hui : pas de changement annoncé`() {
        val f = week(*Array(7) { Phase.MENSTRUAL to true })
        assertEquals(UpcomingChange.NoChange, upcomingChange(Phase.MENSTRUAL, true, f))
    }

    @Test
    fun `fin des règles : la phase suivante est nommée`() {
        val f = week(
            Phase.MENSTRUAL to false, Phase.MENSTRUAL to false, Phase.FOLLICULAR to false,
            Phase.FOLLICULAR to false, Phase.FOLLICULAR to false, Phase.FOLLICULAR to false, Phase.FOLLICULAR to false,
        )
        assertEquals(UpcomingChange.PhaseChange(today.plusDays(3), Phase.FOLLICULAR), upcomingChange(Phase.MENSTRUAL, false, f))
    }

    @Test
    fun `phrases en français`() {
        Locale.setDefault(Locale.forLanguageTag("fr"))
        assertEquals("Règles probables à partir de lundi", upcomingChangeText(UpcomingChange.PeriodLikely(LocalDate.of(2026, 11, 23))))
        assertEquals("Pas de changement de phase cette semaine", upcomingChangeText(UpcomingChange.NoChange))
        assertEquals(
            "Phase folliculaire à partir de jeudi",
            upcomingChangeText(UpcomingChange.PhaseChange(LocalDate.of(2026, 11, 19), Phase.FOLLICULAR)),
        )
    }

    @Test
    fun `jour abrégé sur trois lettres`() {
        Locale.setDefault(Locale.forLanguageTag("fr"))
        assertEquals("Jeu", Format.shortWeekday(LocalDate.of(2026, 11, 19)))
    }
}
