package fr.lunaison.ui

import fr.lunaison.core.cycle.AlertKind
import fr.lunaison.core.cycle.TermConvention
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.of
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PregnancyUiTest {

    private val today = LocalDate.of(2026, 6, 10)
    private val lmp = today.minusDays(70)

    @Test
    fun `activer le mode grossesse met aussi les previsions en pause`() {
        val settings = AppSettings(onboarded = true).startPregnancy(lmp)
        assertTrue(settings.pregnancyMode)
        assertEquals(lmp, settings.pregnancyLmpDate)
        assertTrue(settings.pausePredictions)
    }

    @Test
    fun `la fin de grossesse efface la date, desactive le mode et garde les previsions en pause`() {
        val settings = AppSettings(onboarded = true).startPregnancy(lmp).endPregnancy()
        assertFalse(settings.pregnancyMode)
        assertNull(settings.pregnancyLmpDate)
        assertTrue(settings.pausePredictions)
    }

    @Test
    fun `terme de 41 semaines en France et 40 ailleurs`() {
        assertEquals(41, TermConvention.FRANCE_41_SA.termWeeks)
        assertEquals(40, TermConvention.STANDARD_40_WEEKS.termWeeks)
    }

    @Test
    fun `en grossesse l'accueil ne recoit que les alertes de grossesse`() {
        val settings = AppSettings(onboarded = true).startPregnancy(lmp)
        val logs = listOf(DayLog(today.minusDays(2), flow = Flow.SPOTTING))
        assertEquals(listOf(AlertKind.PREGNANCY_BLEEDING), AppState.compute(logs, settings, today).alerts)
        // Sans saignement récent : rien.
        assertEquals(emptyList(), AppState.compute(emptyList(), settings, today).alerts)
        // Une alerte fermée reste masquée.
        val dismissed = settings.copy(dismissedAlerts = mapOf(AlertKind.PREGNANCY_BLEEDING to today))
        assertEquals(emptyList(), AppState.compute(logs, dismissed, today).alerts)
    }

    @Test
    fun `garder la pause apres la grossesse note la date, sans rien presumer`() {
        val settings = AppSettings(onboarded = true).startPregnancy(lmp).endPregnancy().keepPostpartumPause(today)
        assertEquals(today, settings.postpartumSince)
        assertTrue(settings.pausePredictions)
        assertFalse(settings.pregnancyMode)
    }

    @Test
    fun `le retour des regles est propose au premier saignement note apres la date, pas aux traces`() {
        val settings = AppSettings(onboarded = true, pausePredictions = true, postpartumSince = today.minusDays(30))
        val logs = listOf(
            DayLog(today.minusDays(40), flow = Flow.HEAVY),
            DayLog(today.minusDays(20), flow = Flow.SPOTTING),
            DayLog(today.minusDays(5), flow = Flow.LIGHT),
            DayLog(today.minusDays(4), flow = Flow.MEDIUM),
        )
        assertEquals(today.minusDays(5), postpartumReturnCandidate(settings, logs))
        assertNull(postpartumReturnCandidate(settings.copy(postpartumSince = null), logs))
        // « Pas encore » : la date de référence avance, l'offre ne revient qu'avec un nouveau saignement.
        val later = settings.postponePostpartumReturn(today.minusDays(4))
        assertNull(postpartumReturnCandidate(later, logs))
    }

    @Test
    fun `reprendre les previsions apres le post-partum active le mode cycles irreguliers`() {
        val resumed = AppSettings(onboarded = true, pausePredictions = true, postpartumSince = today).resumeAfterPostpartum()
        assertFalse(resumed.pausePredictions)
        assertTrue(resumed.irregularCyclesMode)
        assertNull(resumed.postpartumSince)
    }

    @Test
    fun `les durees de rappel de protection restent entre 2 et 12 heures`() {
        val settings = AppSettings().withProtectionHours(ProtectionKind.TAMPON, 40).withProtectionHours(ProtectionKind.PAD, 0)
        assertEquals(12, settings.protectionHours(ProtectionKind.TAMPON))
        assertEquals(2, settings.protectionHours(ProtectionKind.PAD))
        assertEquals(6, AppSettings().protectionHours(ProtectionKind.CUP))
    }
}
