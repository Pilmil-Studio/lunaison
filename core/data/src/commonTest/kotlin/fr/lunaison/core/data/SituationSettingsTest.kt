package fr.lunaison.core.data

import fr.lunaison.core.model.Situation
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class SituationSettingsTest {
    @Test
    fun journalOnlySurvivesPersistenceWithoutChangingOlderSituations() {
        val journal = AppSettings().withSituation(Situation.JOURNAL_ONLY)
        assertTrue(journal.pausePredictions)
        assertFalse(journal.pregnancyMode)
        assertEquals(Situation.JOURNAL_ONLY, journal.toEntity().toModel().situation)
        assertEquals(Situation.CONTINUOUS_CONTRACEPTION, journal.toEntity().copy(situation = "").toModel().situation)
    }


    private val lmp = LocalDate(2026, 8, 3)
    private val birth = LocalDate(2026, 10, 20)

    @Test
    fun cycleHabituelEtJePrefereNePasDireEffacentTout() {
        val messy = AppSettings(
            pausePredictions = true, irregularCyclesMode = true, pregnancyMode = true,
            pregnancyLmpDate = lmp, postpartumSince = birth, postpartumReturnDismissed = birth,
        )
        listOf(Situation.USUAL, Situation.UNSPECIFIED).forEach { situation ->
            val s = messy.withSituation(situation)
            assertEquals(situation, s.situation)
            assertFalse(s.pausePredictions)
            assertFalse(s.irregularCyclesMode)
            assertFalse(s.pregnancyMode)
            assertNull(s.pregnancyLmpDate)
            assertNull(s.postpartumSince)
            assertNull(s.postpartumReturnDismissed)
        }
    }

    @Test
    fun cyclesIrreguliersActiveLeModeIrregulierSansPause() {
        val s = AppSettings(pausePredictions = true).withSituation(Situation.IRREGULAR)
        assertTrue(s.irregularCyclesMode)
        assertFalse(s.pausePredictions)
        assertFalse(s.pregnancyMode)
    }

    @Test
    fun contraceptionEnContinuMetLesPrevisionsEnPause() {
        val s = AppSettings(irregularCyclesMode = true).withSituation(Situation.CONTINUOUS_CONTRACEPTION)
        assertTrue(s.pausePredictions)
        assertFalse(s.irregularCyclesMode)
        assertFalse(s.pregnancyMode)
        assertNull(s.postpartumSince)
    }

    @Test
    fun grossesseActiveLeModeAvecSaDateEtMetEnPause() {
        val s = AppSettings(postpartumSince = birth).withSituation(Situation.PREGNANT, pregnancyLmp = lmp)
        assertEquals(Situation.PREGNANT, s.situation)
        assertTrue(s.pregnancyMode)
        assertTrue(s.pausePredictions)
        assertEquals(lmp, s.pregnancyLmpDate)
        assertNull(s.postpartumSince)
    }

    @Test
    fun grossesseSansNouvelleDateGardeLaDateDejaEnregistree() {
        val s = AppSettings(pregnancyMode = true, pausePredictions = true, pregnancyLmpDate = lmp).withSituation(Situation.PREGNANT)
        assertEquals(lmp, s.pregnancyLmpDate)
    }

    @Test
    fun postPartumGardeLaPauseEtLaDateDeFinDeGrossesse() {
        val s = AppSettings(pregnancyMode = true, pausePredictions = true, pregnancyLmpDate = lmp)
            .withSituation(Situation.POSTPARTUM, postpartumSince = birth)
        assertEquals(Situation.POSTPARTUM, s.situation)
        assertTrue(s.pausePredictions)
        assertFalse(s.pregnancyMode)
        assertNull(s.pregnancyLmpDate)
        assertEquals(birth, s.postpartumSince)
    }

    @Test
    fun postPartumRechoisiSansDateGardeLaDateEtLeReportDuRetour() {
        val dismissed = LocalDate(2026, 11, 25)
        val before = AppSettings(situation = Situation.POSTPARTUM, pausePredictions = true, postpartumSince = birth, postpartumReturnDismissed = dismissed)
        val again = before.withSituation(Situation.POSTPARTUM)
        assertEquals(birth, again.postpartumSince)
        assertEquals(dismissed, again.postpartumReturnDismissed)
        // Une nouvelle date repart de zéro : le « Pas encore » ne vaut plus.
        val moved = before.withSituation(Situation.POSTPARTUM, postpartumSince = LocalDate(2026, 10, 21))
        assertNull(moved.postpartumReturnDismissed)
    }

    @Test
    fun deduireLaSituationDesDrapeauxExistants() {
        assertEquals(Situation.USUAL, AppSettings().inferredSituation())
        assertEquals(Situation.IRREGULAR, AppSettings(irregularCyclesMode = true).inferredSituation())
        assertEquals(Situation.CONTINUOUS_CONTRACEPTION, AppSettings(pausePredictions = true, irregularCyclesMode = true).inferredSituation())
        assertEquals(Situation.POSTPARTUM, AppSettings(pausePredictions = true, postpartumSince = birth).inferredSituation())
        assertEquals(Situation.PREGNANT, AppSettings(pausePredictions = true, pregnancyMode = true, pregnancyLmpDate = lmp).inferredSituation())
    }

    @Test
    fun uneLigneDeLaBaseSansSituationConnueEstDeduiteDesDrapeaux() {
        val entity = AppSettings(pausePredictions = true, postpartumSince = birth).toEntity()
        assertEquals(Situation.POSTPARTUM, entity.copy(situation = "").toModel().situation)
        assertEquals(Situation.POSTPARTUM, entity.copy(situation = "????").toModel().situation)
        // Une valeur valide n'est pas recalculée.
        assertEquals(Situation.UNSPECIFIED, entity.copy(situation = "UNSPECIFIED").toModel().situation)
    }

    @Test
    fun reconcilierSuitUnDrapeauModifieSeul() {
        val before = AppSettings(situation = Situation.USUAL)
        assertEquals(Situation.CONTINUOUS_CONTRACEPTION, before.copy(pausePredictions = true).reconcileSituation(before).situation)
        assertEquals(Situation.IRREGULAR, before.copy(irregularCyclesMode = true).reconcileSituation(before).situation)
    }

    @Test
    fun reconcilierNeToucheNiUnJePrefereNePasDireNiUnChoixFaitAvecLesDrapeaux() {
        val unspecified = AppSettings(situation = Situation.UNSPECIFIED)
        assertSame(unspecified, unspecified.reconcileSituation(unspecified))
        val changed = unspecified.withSituation(Situation.IRREGULAR)
        assertEquals(Situation.IRREGULAR, changed.reconcileSituation(unspecified).situation)
    }

    @Test
    fun reconcilierRetrouveLePostPartumQuandLaDateDeFinEstGardee() {
        val pregnant = AppSettings().withSituation(Situation.PREGNANT, pregnancyLmp = lmp)
        val ended = pregnant.copy(pregnancyMode = false, pregnancyLmpDate = null, postpartumSince = birth)
        assertEquals(Situation.POSTPARTUM, ended.reconcileSituation(pregnant).situation)
        // Reprise des prévisions à la première règle : pause levée, mode irrégulier, post-partum oublié.
        val resumed = ended.reconcileSituation(pregnant).copy(pausePredictions = false, irregularCyclesMode = true, postpartumSince = null)
        assertEquals(Situation.IRREGULAR, resumed.reconcileSituation(ended.reconcileSituation(pregnant)).situation)
    }
}
