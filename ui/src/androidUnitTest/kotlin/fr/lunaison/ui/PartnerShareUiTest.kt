package fr.lunaison.ui

import fr.lunaison.core.cycle.CycleAnalyzer
import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.Baseline
import fr.lunaison.core.model.PartnerMode
import fr.lunaison.core.model.PartnerSnapshot
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.of
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PartnerShareUiTest {

    // Données fabriquées : règles le 1er mai 2026, cycle de 28 jours.
    private val lastStart = LocalDate.of(2026, 5, 1)
    private val baseline = Baseline(AgeGroup.ADULT, lastPeriodStart = lastStart, usualCycleLength = 28, usualPeriodLength = 5)
    private val cycle: CycleState = CycleAnalyzer.analyze(emptyList(), baseline, lastStart.plusDays(3))
    private val adult = AppSettings(onboarded = true, baseline = baseline)

    @Test
    fun `aucun rappel tant qu'aucun code n'a ete donne`() {
        assertNull(partnerUpdateDue(adult, cycle))
    }

    @Test
    fun `rappel quand des regles ont commence apres le dernier code`() {
        val sharedOn = lastStart.minusDays(20)
        assertEquals(sharedOn, partnerUpdateDue(adult.copy(partnerSharedOn = sharedOn), cycle))
    }

    @Test
    fun `pas de rappel si le code date de ce cycle`() {
        assertNull(partnerUpdateDue(adult.copy(partnerSharedOn = lastStart), cycle))
        assertNull(partnerUpdateDue(adult.copy(partnerSharedOn = lastStart.plusDays(2)), cycle))
    }

    @Test
    fun `plus tard fait taire le rappel jusqu'aux regles suivantes`() {
        val shared = adult.copy(partnerSharedOn = lastStart.minusDays(20))
        val later = shared.postponePartnerUpdate(lastStart.plusDays(2))
        assertNull(partnerUpdateDue(later, cycle))
        // Le cycle suivant : de nouvelles règles après le « Plus tard », le rappel revient.
        val nextCycle = CycleAnalyzer.analyze(emptyList(), baseline.copy(lastPeriodStart = lastStart.plusDays(28)), lastStart.plusDays(30))
        assertEquals(shared.partnerSharedOn, partnerUpdateDue(later, nextCycle))
    }

    @Test
    fun `jamais de rappel en pause ni pour un profil mineur`() {
        val shared = adult.copy(partnerSharedOn = lastStart.minusDays(20))
        assertNull(partnerUpdateDue(shared.copy(pausePredictions = true), cycle))
        assertNull(partnerUpdateDue(shared.copy(baseline = baseline.copy(ageGroup = AgeGroup.UNDER_18)), cycle))
        assertNull(partnerUpdateDue(shared, CycleState.Unknown))
    }

    @Test
    fun `donner un code remet le rappel a zero`() {
        val today = lastStart.plusDays(3)
        val marked = adult.copy(partnerSharedOn = lastStart.minusDays(20), partnerUpdateDismissed = lastStart)
            .markPartnerShared(today)
        assertEquals(today, marked.partnerSharedOn)
        assertNull(marked.partnerUpdateDismissed)
        assertNull(partnerUpdateDue(marked, cycle))
    }

    @Test
    fun `la carte de mise a jour passe apres le bilan et avant le rappel de sauvegarde`() {
        val sharedOn = lastStart.minusDays(20)
        assertEquals(ContextCard.PartnerUpdate(sharedOn), pickContextCard(partnerUpdate = sharedOn, backupReminder = true, discoverGuide = true))
    }

    @Test
    fun `rawPartnerIndex retrouve l indice brut apres filtrage d un partenaire invalide`() {
        val today = lastStart.plusDays(3)
        val invalid = PartnerSnapshot(
            partnerName = "Futur",
            mode = PartnerMode.CYCLE,
            lastPeriodStart = today.plusDays(10),
            cycleLength = 28,
            periodLength = 5,
            generatedOn = today,
        )
        val valid = PartnerSnapshot(
            partnerName = "Camille",
            mode = PartnerMode.PAUSED,
            generatedOn = today,
        )
        val state = AppState.compute(
            logs = emptyList(),
            settings = adult.copy(followedPartners = listOf(invalid, valid)),
            today = today,
        )
        assertEquals(1, state.followedPartnerCycles.size)
        assertEquals("Camille", state.followedPartnerCycles.first().first.partnerName)
        assertEquals(1, state.rawPartnerIndex(0))
    }
}
