package fr.lunaison.ui

import fr.lunaison.core.cycle.AlertKind
import fr.lunaison.core.cycle.TermConvention
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.data.inferredSituation
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.Situation
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.of
import fr.lunaison.core.model.plusDays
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
        val since = today.minusDays(40)
        val settings = AppSettings(onboarded = true, pausePredictions = true, postpartumSince = since)
        val logs = listOf(
            DayLog(today.minusDays(50), flow = Flow.HEAVY),
            DayLog(today.minusDays(20), flow = Flow.SPOTTING),
            DayLog(today.minusDays(5), flow = Flow.LIGHT),
            DayLog(today.minusDays(4), flow = Flow.MEDIUM),
        )
        assertEquals(today.minusDays(5), postpartumReturnCandidate(settings, logs))
        assertNull(postpartumReturnCandidate(settings.copy(postpartumSince = null), logs))
        // « Pas encore » : la date de fin ne bouge pas, l'offre ne revient qu'avec un nouvel épisode.
        val later = settings.postponePostpartumReturn(today.minusDays(5))
        assertEquals(since, later.postpartumSince)
        assertNull(postpartumReturnCandidate(later, logs))
        val nextEpisode = logs + DayLog(today.plusDays(20), flow = Flow.MEDIUM)
        assertEquals(today.plusDays(20), postpartumReturnCandidate(later, nextEpisode))
    }

    @Test
    fun `les saignements des 4 semaines apres la fin ne sont pas proposes comme retour des regles`() {
        val since = today.minusDays(40)
        val settings = AppSettings(onboarded = true, pausePredictions = true, postpartumSince = since)
        assertNull(postpartumReturnCandidate(settings, listOf(DayLog(since, flow = Flow.HEAVY))))
        assertNull(postpartumReturnCandidate(settings, listOf(DayLog(since.plusDays(10), flow = Flow.HEAVY))))
        assertNull(postpartumReturnCandidate(settings, listOf(DayLog(since.plusDays(POSTPARTUM_MIN_RETURN_DAYS - 1L), flow = Flow.MEDIUM))))
        val first = since.plusDays(POSTPARTUM_MIN_RETURN_DAYS.toLong())
        assertEquals(first, postpartumReturnCandidate(settings, listOf(DayLog(first, flow = Flow.MEDIUM))))
        // Jamais pendant le mode grossesse.
        assertNull(postpartumReturnCandidate(settings.copy(pregnancyMode = true), listOf(DayLog(first, flow = Flow.MEDIUM))))
    }

    @Test
    fun `pendant la pause rien n'est projete depuis l'avant-grossesse`() {
        val logs = (0 until 3).flatMap { c -> (0 until 5).map { DayLog(today.minusDays(150L - 28 * c + it), flow = Flow.MEDIUM) } }
        val active = AppState.compute(logs, AppSettings(onboarded = true), today)
        assertTrue(active.predictedKnown != null)
        val paused = AppState.compute(logs, AppSettings(onboarded = true).startPregnancy(lmp).endPregnancy().keepPostpartumPause(today), today)
        assertNull(paused.predictedKnown)
        assertEquals(emptyList(), paused.alerts)
        assertNull(paused.anticipation)
        assertNull(paused.recap)
    }

    @Test
    fun `garder la pause note la date de fin choisie, pas celle du jour`() {
        val endedOn = today.minusDays(3)
        val settings = AppSettings(onboarded = true).startPregnancy(lmp).endPregnancy().keepPostpartumPause(endedOn)
        assertEquals(endedOn, settings.postpartumSince)
        // Correction ulterieure de la date : meme reglage, sans toucher au reste.
        assertEquals(today.minusDays(5), settings.keepPostpartumPause(today.minusDays(5)).postpartumSince)
    }

    @Test
    fun `la date de fin est refusee si elle est future ou anterieure a la DDR`() {
        assertNull(pregnancyEndDateIssue(today, today, lmp))
        assertNull(pregnancyEndDateIssue(lmp, today, lmp))
        assertNull(pregnancyEndDateIssue(today.minusDays(10), today, lmp))
        assertEquals(EndDateIssue.FUTURE, pregnancyEndDateIssue(today.plusDays(1), today, lmp))
        assertEquals(EndDateIssue.BEFORE_LMP, pregnancyEndDateIssue(lmp.minusDays(1), today, lmp))
        // DDR deja effacee (correction apres coup) : pas de borne basse, mais toujours pas de futur.
        assertNull(pregnancyEndDateIssue(today.minusDays(400), today, null))
        assertEquals(EndDateIssue.FUTURE, pregnancyEndDateIssue(today.plusDays(1), today, null))
    }

    @Test
    fun `reprendre les previsions apres le post-partum active le mode cycles irreguliers`() {
        val resumed = AppSettings(onboarded = true, pausePredictions = true, postpartumSince = today).resumeAfterPostpartum()
        assertFalse(resumed.pausePredictions)
        assertTrue(resumed.irregularCyclesMode)
        assertNull(resumed.postpartumSince)
    }

    @Test
    fun `les fins de grossesse et retours post-partum mettent a jour la situation`() {
        val start = AppSettings(onboarded = true)
        val pregnant = start.startPregnancy(lmp)
        assertEquals(Situation.PREGNANT, pregnant.situation)

        // Fin du suivi sans date gardée : simple pause, pas encore de post-partum.
        val ended = pregnant.endPregnancy()
        assertEquals(Situation.CONTINUOUS_CONTRACEPTION, ended.situation)

        val postpartum = ended.keepPostpartumPause(today)
        assertEquals(Situation.POSTPARTUM, postpartum.situation)
        assertTrue(postpartum.pausePredictions)

        val resumed = postpartum.resumeAfterPostpartum()
        assertEquals(Situation.IRREGULAR, resumed.situation)
        assertTrue(resumed.irregularCyclesMode)
        assertFalse(resumed.pausePredictions)
    }

    @Test
    fun `chaque transition donne la meme situation que la deduction depuis les drapeaux`() {
        val start = AppSettings(onboarded = true)
        val steps = listOf(
            start.startPregnancy(lmp),
            start.startPregnancy(lmp).endPregnancy(),
            start.startPregnancy(lmp).endPregnancy().keepPostpartumPause(today),
            start.startPregnancy(lmp).endPregnancy().keepPostpartumPause(today).resumeAfterPostpartum(),
        )
        steps.forEach { assertEquals(it.inferredSituation(), it.situation) }
    }

    @Test
    fun `les durees de rappel de protection restent entre 2 et 12 heures`() {
        val settings = AppSettings().withProtectionHours(ProtectionKind.TAMPON, 40).withProtectionHours(ProtectionKind.PAD, 0)
        assertEquals(12, settings.protectionHours(ProtectionKind.TAMPON))
        assertEquals(2, settings.protectionHours(ProtectionKind.PAD))
        assertEquals(6, AppSettings().protectionHours(ProtectionKind.CUP))
    }
}
