package fr.lunaison.core.cycle

import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.DayTag
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.Mood
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ClinicalReportAnalyzerTest {

    private fun cycleLogs(start: LocalDate, length: Int, preAffect: Boolean, follAffect: Boolean): List<DayLog> {
        val out = mutableListOf<DayLog>()
        out += DayLog(start, flow = Flow.MEDIUM)
        // Fenêtre folliculaire (J+4..J+10) : 3 jours saisis
        for (offset in 4..6) {
            out += if (follAffect) {
                DayLog(start.plusDays(offset), moods = setOf(Mood.IRRITABLE, Mood.ANXIOUS))
            } else {
                DayLog(start.plusDays(offset), moods = setOf(Mood.CALM))
            }
        }
        // Fenêtre prémenstruelle (J-7..J-1) : 3 jours saisis
        for (offset in (length - 4)..(length - 2)) {
            out += if (preAffect) {
                DayLog(start.plusDays(offset), moods = setOf(Mood.IRRITABLE), symptoms = setOf(Symptom.SLEEP))
            } else {
                DayLog(start.plusDays(offset), moods = setOf(Mood.CALM))
            }
        }
        return out
    }

    @Test
    fun `detecte un motif prospectif sur deux cycles avec contraste luteal net`() {
        val c1 = LocalDate(2026, 1, 1)
        val c2 = c1.plusDays(28)
        val c3 = c2.plusDays(28)
        val logs = cycleLogs(c1, 28, preAffect = true, follAffect = false) +
            cycleLogs(c2, 28, preAffect = true, follAffect = false) +
            DayLog(c3, flow = Flow.MEDIUM)

        val summary = ClinicalReportAnalyzer.prospectivePremenstrual(logs, c3.plusDays(5))
        assertEquals(2, summary.evaluatedCycles)
        assertEquals(2, summary.cyclesWithLutealContrast)
        assertTrue(summary.meetsTwoCyclePattern)
        assertTrue(summary.recurringMoods.any { it.first == Mood.IRRITABLE && it.second == 2 })
        assertTrue(summary.recurringSymptoms.any { it.first == Symptom.SLEEP && it.second == 2 })
    }

    @Test
    fun `un seul cycle ne suffit pas a confirmer un motif prospectif`() {
        val c1 = LocalDate(2026, 1, 1)
        val c2 = c1.plusDays(28)
        val logs = cycleLogs(c1, 28, preAffect = true, follAffect = false) + DayLog(c2, flow = Flow.MEDIUM)

        val summary = ClinicalReportAnalyzer.prospectivePremenstrual(logs, c2.plusDays(2))
        assertEquals(1, summary.evaluatedCycles)
        assertEquals(1, summary.cyclesWithLutealContrast)
        assertFalse(summary.meetsTwoCyclePattern)
    }

    @Test
    fun `humeur basse permanente ne cree pas de faux contraste premenstruel`() {
        val c1 = LocalDate(2026, 1, 1)
        val c2 = c1.plusDays(28)
        val c3 = c2.plusDays(28)
        val logs = cycleLogs(c1, 28, preAffect = true, follAffect = true) +
            cycleLogs(c2, 28, preAffect = true, follAffect = true) +
            DayLog(c3, flow = Flow.MEDIUM)

        val summary = ClinicalReportAnalyzer.prospectivePremenstrual(logs, c3.plusDays(2))
        assertEquals(2, summary.evaluatedCycles)
        assertEquals(0, summary.cyclesWithLutealContrast)
        assertFalse(summary.meetsTwoCyclePattern)
    }

    @Test
    fun `les jours non saisis ne sont pas comptes comme jours calmes`() {
        val c1 = LocalDate(2026, 1, 1)
        val c2 = c1.plusDays(28)
        val logs = listOf(
            DayLog(c1, flow = Flow.MEDIUM),
            // Seulement 1 jour saisi en folliculaire : insuffisant pour évaluer le cycle
            DayLog(c1.plusDays(5), moods = setOf(Mood.CALM)),
            DayLog(c1.plusDays(24), moods = setOf(Mood.SAD)),
            DayLog(c1.plusDays(25), moods = setOf(Mood.SAD)),
            DayLog(c1.plusDays(26), moods = setOf(Mood.SAD)),
            DayLog(c2, flow = Flow.MEDIUM),
        )
        val summary = ClinicalReportAnalyzer.prospectivePremenstrual(logs, c2.plusDays(2))
        assertEquals(0, summary.evaluatedCycles)
        assertFalse(summary.meetsTwoCyclePattern)
    }

    @Test
    fun `flux seul en phase folliculaire ne compte pas comme jour sans symptome`() {
        val c1 = LocalDate(2026, 1, 1)
        val c2 = c1.plusDays(28)
        val logs = listOf(
            DayLog(c1, flow = Flow.MEDIUM),
            DayLog(c1.plusDays(4), flow = Flow.LIGHT),
            DayLog(c1.plusDays(5), flow = Flow.LIGHT),
            DayLog(c1.plusDays(24), moods = setOf(Mood.SAD)),
            DayLog(c1.plusDays(25), moods = setOf(Mood.SAD)),
            DayLog(c2, flow = Flow.MEDIUM),
        )
        val summary = ClinicalReportAnalyzer.prospectivePremenstrual(logs, c2.plusDays(2))
        assertEquals(0, summary.evaluatedCycles)
        assertFalse(summary.meetsTwoCyclePattern)
    }

    @Test
    fun `symptomes somatiques seuls sans humeur affective ne declenchent pas de contraste`() {
        val c1 = LocalDate(2026, 1, 1)
        val c2 = c1.plusDays(28)
        val c3 = c2.plusDays(28)
        val logs = buildList {
            listOf(c1, c2).forEach { start ->
                add(DayLog(start, flow = Flow.MEDIUM))
                for (d in 4..6) add(DayLog(start.plusDays(d), moods = setOf(Mood.CALM)))
                for (d in 24..26) add(DayLog(start.plusDays(d), symptoms = setOf(Symptom.BLOATING, Symptom.HEADACHE)))
            }
            add(DayLog(c3, flow = Flow.MEDIUM))
        }
        val summary = ClinicalReportAnalyzer.prospectivePremenstrual(logs, c3.plusDays(2))
        assertEquals(2, summary.evaluatedCycles)
        assertEquals(0, summary.cyclesWithLutealContrast)
        assertFalse(summary.meetsTwoCyclePattern)
    }

    @Test
    fun `retentissement fonctionnel exclut IMPACT_NONE et evite le double compte`() {
        val logs = listOf(
            DayLog(LocalDate(2026, 3, 1), pain = Pain.SEVERE, tags = setOf(DayTag.IMPACT_WORK, DayTag.IMPACT_SLEEP)),
            DayLog(LocalDate(2026, 3, 2), pain = Pain.MODERATE, tags = setOf(DayTag.IMPACT_WORK)),
            DayLog(LocalDate(2026, 3, 3), pain = Pain.MILD, tags = setOf(DayTag.IMPACT_NONE)),
        )
        val impact = ClinicalReportAnalyzer.functionalPainImpact(logs)
        assertEquals(2, impact.impactedDays)
        assertEquals(1, impact.severePainDays)
        assertTrue(impact.hasImpact)
        assertEquals(listOf(DayTag.IMPACT_WORK to 2, DayTag.IMPACT_SLEEP to 1), impact.impactTagCounts)
    }

    @Test
    fun `completude calcule le pourcentage sans depasser 100 pour cent`() {
        val today = LocalDate(2026, 3, 30)
        assertEquals(0, ClinicalReportAnalyzer.completeness(emptyList(), today, 30).coveragePercent)
        val logs = listOf(
            DayLog(today, flow = Flow.HEAVY, pain = Pain.MODERATE),
            DayLog(today.plusDays(-1), moods = setOf(Mood.CALM)),
            DayLog(today.plusDays(-2), note = "RAS"),
            DayLog(today.plusDays(-3)), // entrée vide ignorée
            DayLog(today.plusDays(-35), flow = Flow.LIGHT), // hors fenêtre
        )
        val comp = ClinicalReportAnalyzer.completeness(logs, today, 10)
        assertEquals(3, comp.loggedDays)
        assertEquals(1, comp.bleedingDays)
        assertEquals(1, comp.painLoggedDays)
        assertEquals(1, comp.moodOrSymptomLoggedDays)
        assertEquals(30, comp.coveragePercent)

        val full = ClinicalReportAnalyzer.completeness((0..5).map { DayLog(today.plusDays(-it), note = "x") }, today, 3)
        assertEquals(100, full.coveragePercent)
    }
}
