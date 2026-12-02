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
}
