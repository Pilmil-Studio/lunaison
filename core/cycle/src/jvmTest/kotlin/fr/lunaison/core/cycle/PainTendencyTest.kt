package fr.lunaison.core.cycle

import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.PainTendencyLevel
import fr.lunaison.core.model.PartnerPain
import fr.lunaison.core.model.of
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class PainTendencyTest {

    private val d0: LocalDate = LocalDate.of(2026, 1, 5)

    /**
     * Règles de 5 jours tous les 28 jours. [pains] donne, pour chaque règle, la douleur de chaque jour
     * (liste vide : aucune douleur notée pour cette règle).
     */
    private fun logs(vararg pains: List<Pain>): List<DayLog> = pains.flatMapIndexed { index, perDay ->
        (0 until 5).map { day ->
            DayLog(d0.plusDays((index * 28 + day).toLong()), flow = Flow.MEDIUM, pain = perDay.getOrNull(day))
        }
    }

    private fun compute(logs: List<DayLog>, cyclesCount: Int): PainTendency? {
        val today = d0.plusDays((cyclesCount * 28 + 10).toLong())
        val state = CycleAnalyzer.analyze(logs, null, today) as CycleState.Known
        return PainTendency.compute(logs, state.periods, today)
    }

    private val none = emptyList<Pain>()
    private val mild = List(5) { Pain.MILD }
    private fun painful(days: Int) = List(5) { if (it < days) Pain.MODERATE else Pain.NONE }

    @Test
    fun `moins de deux regles renseignees ne donne rien`() {
        assertNull(compute(logs(painful(2), none, none), 3))
    }

    @Test
    fun `au moins la moitie des regles douloureuses donne souvent`() {
        val tendency = assertNotNull(compute(logs(painful(2), painful(2), mild, mild), 4))
        assertEquals(PainTendencyLevel.OFTEN, tendency.level)
        assertEquals(2, tendency.typicalDays)
        assertEquals(4, tendency.periodsConsidered)
        assertEquals(2, tendency.painfulPeriods)
    }

    @Test
    fun `un tiers des regles douloureuses donne parfois`() {
        val tendency = assertNotNull(compute(logs(painful(3), mild, mild), 3))
        assertEquals(PainTendencyLevel.SOMETIMES, tendency.level)
        assertEquals(3, tendency.typicalDays)
    }

    @Test
    fun `moins d'un tiers ou aucune regle douloureuse ne donne rien`() {
        assertNull(compute(logs(painful(1), mild, mild, mild), 4))
        assertNull(compute(logs(mild, mild, mild), 3))
    }

    @Test
    fun `seules les six dernieres regles renseignees comptent`() {
        // Deux anciennes règles douloureuses, puis six règles sans douleur forte : la tendance disparaît.
        val all = logs(painful(2), painful(2), mild, mild, mild, mild, mild, mild)
        assertNull(compute(all, 8))
    }

    @Test
    fun `les regles sans douleur notee ne comptent pas comme renseignees`() {
        val tendency = assertNotNull(compute(logs(painful(2), none, painful(2), none, mild), 5))
        assertEquals(3, tendency.periodsConsidered)
        assertEquals(PainTendencyLevel.OFTEN, tendency.level)
    }

    @Test
    fun `la regle en cours est exclue`() {
        // Trois règles terminées sans douleur, la dernière (en cours) est douloureuse : elle ne compte pas.
        val all = logs(mild, mild, mild, painful(5))
        val today = d0.plusDays((3 * 28 + 2).toLong())
        val state = CycleAnalyzer.analyze(all.filter { it.date <= today }, null, today) as CycleState.Known
        assertNull(PainTendency.compute(all, state.periods, today))
    }

    @Test
    fun `la veille des regles compte et le nombre de jours est borne`() {
        val before = DayLog(d0.plusDays(-1), pain = Pain.SEVERE)
        val base = logs(painful(0), painful(0), painful(0))
        val tendency = assertNotNull(compute(base + before, 3))
        assertEquals(PainTendencyLevel.SOMETIMES, tendency.level)
        assertEquals(1, tendency.typicalDays)
        // Douleur sur les cinq jours : borné à 5.
        val long = assertNotNull(compute(logs(List(5) { Pain.SEVERE }, List(5) { Pain.SEVERE }), 2))
        assertEquals(PartnerPain.MAX_DAYS, long.typicalDays)
    }
}
