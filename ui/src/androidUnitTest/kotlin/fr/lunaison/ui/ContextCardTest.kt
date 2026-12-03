package fr.lunaison.ui

import fr.lunaison.core.cycle.AlertKind
import fr.lunaison.core.cycle.CycleRecap
import fr.lunaison.core.cycle.CycleRecord
import fr.lunaison.ui.backup.BackupProblem
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ContextCardTest {

    private val recap = CycleRecap(
        record = CycleRecord(start = LocalDate(2026, 10, 1), length = 28, periodLength = 5, painDays = 1, expectedLength = 28),
        usualLength = 28,
        withinReferences = true,
        usualPainDays = null,
    )
    private val bleeding = LocalDate(2026, 11, 10)

    /** Tout est présent : seule la carte la plus prioritaire sort. */
    private fun everything(
        alerts: List<AlertKind> = listOf(AlertKind.SEVERE_PAIN),
        difficultDay: Boolean = true,
        possiblePregnancy: Boolean = true,
        postpartumReturn: LocalDate? = bleeding,
        backupProblem: BackupProblem? = BackupProblem.WRITE_FAILED,
        recap: CycleRecap? = this.recap,
        backupReminder: Boolean = true,
        returnWelcome: Boolean = true,
        discoverGuide: Boolean = true,
    ) = pickContextCard(
        alerts, difficultDay, possiblePregnancy, postpartumReturn, backupProblem, recap, backupReminder, returnWelcome, discoverGuide,
    )

    @Test
    fun `l'alerte de santé passe avant tout`() {
        assertEquals(ContextCard.Alert(AlertKind.SEVERE_PAIN), everything())
    }

    @Test
    fun `plusieurs alertes : la première seule, la suivante après masquage`() {
        val two = listOf(AlertKind.HEAVY_FLOW, AlertKind.LONG_PERIOD)
        assertEquals(ContextCard.Alert(AlertKind.HEAVY_FLOW), everything(alerts = two))
        assertEquals(ContextCard.Alert(AlertKind.LONG_PERIOD), everything(alerts = two.drop(1)))
    }

    @Test
    fun `journée difficile après les alertes`() {
        assertEquals(ContextCard.DifficultDay, everything(alerts = emptyList()))
    }

    @Test
    fun `grossesse possible après la journée difficile`() {
        assertEquals(ContextCard.PossiblePregnancy, everything(alerts = emptyList(), difficultDay = false))
    }

    @Test
    fun `retour post-partum après la grossesse possible`() {
        assertEquals(
            ContextCard.PostpartumReturn(bleeding),
            everything(alerts = emptyList(), difficultDay = false, possiblePregnancy = false),
        )
    }

    @Test
    fun `sauvegarde en échec avant le bilan du cycle`() {
        assertEquals(
            ContextCard.BackupFailure(BackupProblem.WRITE_FAILED),
            everything(alerts = emptyList(), difficultDay = false, possiblePregnancy = false, postpartumReturn = null),
        )
    }

    @Test
    fun `bilan du cycle avant le simple rappel de sauvegarde`() {
        assertEquals(
            ContextCard.Recap(recap),
            everything(alerts = emptyList(), difficultDay = false, possiblePregnancy = false, postpartumReturn = null, backupProblem = null),
        )
    }

    @Test
    fun `rappel de sauvegarde avant le retour après absence`() {
        assertEquals(
            ContextCard.BackupReminder,
            everything(alerts = emptyList(), difficultDay = false, possiblePregnancy = false, postpartumReturn = null, backupProblem = null, recap = null),
        )
    }

    @Test
    fun `retour après absence avant la fiche à découvrir`() {
        assertEquals(
            ContextCard.ReturnWelcome,
            everything(
                alerts = emptyList(), difficultDay = false, possiblePregnancy = false, postpartumReturn = null,
                backupProblem = null, recap = null, backupReminder = false,
            ),
        )
    }

    @Test
    fun `la fiche à découvrir vient en dernier`() {
        assertEquals(
            ContextCard.DiscoverGuide,
            everything(
                alerts = emptyList(), difficultDay = false, possiblePregnancy = false, postpartumReturn = null,
                backupProblem = null, recap = null, backupReminder = false, returnWelcome = false,
            ),
        )
    }

    @Test
    fun `tout masqué : aucune carte`() {
        assertNull(pickContextCard())
        assertNull(
            everything(
                alerts = emptyList(), difficultDay = false, possiblePregnancy = false, postpartumReturn = null,
                backupProblem = null, recap = null, backupReminder = false, returnWelcome = false, discoverGuide = false,
            ),
        )
    }

    @Test
    fun `une carte masquée laisse la place à la suivante`() {
        // Bilan lu (recap = null) et rappel reporté (backupReminder = false) : le retour après absence prend la place.
        assertEquals(
            ContextCard.ReturnWelcome,
            pickContextCard(recap = null, backupReminder = false, returnWelcome = true, discoverGuide = true),
        )
    }
}
