package fr.lunaison.core.cycle

import fr.lunaison.core.model.Language
import fr.lunaison.core.model.of
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private val LMP: LocalDate = LocalDate.of(2026, 1, 5)

private fun status(elapsedDays: Int, convention: TermConvention = TermConvention.STANDARD_40_WEEKS): PregnancyStatus =
    assertNotNull(PregnancyCalculator.calculate(LMP, LMP.plusDays(elapsedDays), convention))

class PregnancyCalculatorTest {

    @Test
    fun `terme a 280 jours en convention standard et 287 jours en France`() {
        assertEquals(LMP.plusDays(280), status(0, TermConvention.STANDARD_40_WEEKS).estimatedDueDate)
        assertEquals(LMP.plusDays(287), status(0, TermConvention.FRANCE_41_SA).estimatedDueDate)
    }

    @Test
    fun `la convention suit la langue de l'appli`() {
        assertEquals(TermConvention.FRANCE_41_SA, TermConvention.forLanguage(Language.FR))
        assertEquals(TermConvention.STANDARD_40_WEEKS, TermConvention.forLanguage(Language.EN))
        assertEquals(TermConvention.STANDARD_40_WEEKS, TermConvention.forLanguage(Language.DE))
    }

    @Test
    fun `semaines et jours d'amenorrhee`() {
        val s = status(13 * 7 + 6)
        assertEquals(13, s.weeksSA)
        assertEquals(6, s.daysSA)
        assertEquals(11, s.weeksSG)
        assertEquals(0, status(0).weeksSG)
    }

    @Test
    fun `bornes des trimestres`() {
        assertEquals(1, status(0).trimester)
        assertEquals(1, status(13 * 7 + 6).trimester)
        assertEquals(2, status(14 * 7).trimester)
        assertEquals(2, status(27 * 7 + 6).trimester)
        assertEquals(3, status(28 * 7).trimester)
        assertEquals(3, status(40 * 7).trimester)
    }

    @Test
    fun `jours restants avant le terme`() {
        assertEquals(280, status(0, TermConvention.STANDARD_40_WEEKS).daysUntilDue)
        assertEquals(287, status(0, TermConvention.FRANCE_41_SA).daysUntilDue)
        assertEquals(1, status(279).daysUntilDue)
    }

    @Test
    fun `lmpFromDueDate est l'inverse du calcul du terme`() {
        TermConvention.entries.forEach { convention ->
            val due = status(100, convention).estimatedDueDate
            assertEquals(LMP, PregnancyCalculator.lmpFromDueDate(due, convention))
        }
    }

    @Test
    fun `isPastDue seulement apres la date prevue`() {
        assertFalse(status(279).isPastDue)
        assertFalse(status(280).isPastDue)
        assertTrue(status(281).isPastDue)
        // En convention française le terme est à 287 jours.
        assertFalse(status(281, TermConvention.FRANCE_41_SA).isPastDue)
        assertTrue(status(288, TermConvention.FRANCE_41_SA).isPastDue)
        assertEquals(0, status(300).daysUntilDue)
    }

    @Test
    fun `pas de statut avant la DDR ni au-dela de 315 jours`() {
        assertNull(PregnancyCalculator.calculate(LMP, LMP.plusDays(-1), TermConvention.STANDARD_40_WEEKS))
        assertNotNull(PregnancyCalculator.calculate(LMP, LMP.plusDays(315), TermConvention.STANDARD_40_WEEKS))
        assertNull(PregnancyCalculator.calculate(LMP, LMP.plusDays(316), TermConvention.STANDARD_40_WEEKS))
    }

    @Test
    fun `une DDR plausible est comprise entre 315 jours avant aujourd'hui et aujourd'hui`() {
        val today = LMP.plusDays(400)
        assertTrue(PregnancyCalculator.isPlausibleLmp(today, today))
        assertTrue(PregnancyCalculator.isPlausibleLmp(today.plusDays(-315), today))
        assertFalse(PregnancyCalculator.isPlausibleLmp(today.plusDays(-316), today))
        assertFalse(PregnancyCalculator.isPlausibleLmp(today.plusDays(1), today))
    }
}

class PregnancyMilestonesTest {

    @Test
    fun `aucun repere hors convention francaise`() {
        assertTrue(PregnancyCalculator.milestones(LMP, TermConvention.STANDARD_40_WEEKS).isEmpty())
        assertNull(PregnancyCalculator.nextMilestone(LMP, TermConvention.STANDARD_40_WEEKS, LMP.plusDays(30)))
    }

    @Test
    fun `fenetres des reperes en semaines d'amenorrhee`() {
        val byKind = PregnancyCalculator.milestones(LMP, TermConvention.FRANCE_41_SA).associateBy { it.kind }
        val echo1 = byKind.getValue(MilestoneKind.ULTRASOUND_1)
        assertEquals(LMP.plusDays(11 * 7), echo1.start)
        assertEquals(LMP.plusDays(13 * 7 + 6), echo1.end)
        val echo2 = byKind.getValue(MilestoneKind.ULTRASOUND_2)
        assertEquals(LMP.plusDays(20 * 7), echo2.start)
        assertEquals(LMP.plusDays(25 * 7 + 6), echo2.end)
        assertEquals(LMP.plusDays(30 * 7), byKind.getValue(MilestoneKind.ULTRASOUND_3).start)
        val strep = byKind.getValue(MilestoneKind.STREPTOCOCCUS_B)
        assertEquals(LMP.plusDays(35 * 7), strep.start)
        assertEquals(LMP.plusDays(38 * 7 + 6), strep.end)
        // Congé maternité : 6 semaines avant la date prévue (41 SA), donc à 35 SA.
        val leave = byKind.getValue(MilestoneKind.MATERNITY_LEAVE)
        assertEquals(LMP.plusDays(287 - 42), leave.start)
        assertEquals(leave.start, leave.end)
    }

    @Test
    fun `prochain repere selon la date du jour`() {
        val f = TermConvention.FRANCE_41_SA
        // Très tôt : seule la déclaration de grossesse est ouverte.
        assertEquals(MilestoneKind.DECLARATION, PregnancyCalculator.nextMilestone(LMP, f, LMP.plusDays(30))?.kind)
        // 12 SA : la 1re échographie est ouverte.
        assertEquals(MilestoneKind.ULTRASOUND_1, PregnancyCalculator.nextMilestone(LMP, f, LMP.plusDays(12 * 7))?.kind)
        // 14 SA : la 1re échographie et la déclaration sont dépassées.
        assertEquals(MilestoneKind.ULTRASOUND_2, PregnancyCalculator.nextMilestone(LMP, f, LMP.plusDays(14 * 7))?.kind)
        // 26 SA : on attend la 3e échographie.
        assertEquals(MilestoneKind.ULTRASOUND_3, PregnancyCalculator.nextMilestone(LMP, f, LMP.plusDays(26 * 7))?.kind)
        // 36 SA : la 3e échographie est dépassée, le dépistage du streptocoque B est en cours.
        assertEquals(MilestoneKind.STREPTOCOCCUS_B, PregnancyCalculator.nextMilestone(LMP, f, LMP.plusDays(36 * 7 + 3))?.kind)
    }

    @Test
    fun `plus de repere une fois tout depasse`() {
        val f = TermConvention.FRANCE_41_SA
        assertNull(PregnancyCalculator.nextMilestone(LMP, f, LMP.plusDays(39 * 7)))
    }

    @Test
    fun `le debut du conge maternite est propose le jour meme puis la 3e echographie`() {
        val f = TermConvention.FRANCE_41_SA
        val leaveStart = LMP.plusDays(287 - 42)
        assertEquals(MilestoneKind.MATERNITY_LEAVE, PregnancyCalculator.nextMilestone(LMP, f, leaveStart)?.kind)
        assertEquals(MilestoneKind.ULTRASOUND_3, PregnancyCalculator.nextMilestone(LMP, f, leaveStart.plusDays(1))?.kind)
    }
}
