package fr.lunaison.core.cycle

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PersistentMedicationReminderTest {

    private val day = LocalDate(2026, 12, 25)
    private fun at(hour: Int, minute: Int) = LocalDateTime(day, LocalTime(hour, minute))

    private val persistent = ReminderSettings(
        medicationReminder = true,
        medicationReminderTime = LocalTime(9, 0),
        medicationReminderPersistent = true,
        medicationReminderRepeatMinutes = 15,
    )

    @Test
    fun `isMedicationAnswered reconnait la prise comme tout statut de pilule`() {
        assertFalse(ReminderPlanner.isMedicationAnswered(medicationTaken = false, hasPillStatus = false))
        assertTrue(ReminderPlanner.isMedicationAnswered(medicationTaken = true, hasPillStatus = false))
        assertTrue(ReminderPlanner.isMedicationAnswered(medicationTaken = false, hasPillStatus = true))
        assertTrue(ReminderPlanner.isMedicationAnswered(medicationTaken = true, hasPillStatus = true))
    }

    @Test
    fun `isPersistentMedicationDue exige rappel actif mode persistant heure passee et absence de reponse`() {
        assertFalse(ReminderPlanner.isPersistentMedicationDue(persistent.copy(medicationReminder = false), at(10, 0), false))
        assertFalse(ReminderPlanner.isPersistentMedicationDue(persistent.copy(medicationReminderPersistent = false), at(10, 0), false))
        assertFalse(ReminderPlanner.isPersistentMedicationDue(persistent, at(8, 59), false))
        assertTrue(ReminderPlanner.isPersistentMedicationDue(persistent, at(9, 0), false))
        assertTrue(ReminderPlanner.isPersistentMedicationDue(persistent, at(14, 30), false))
        assertFalse(ReminderPlanner.isPersistentMedicationDue(persistent, at(10, 0), true))
    }

    @Test
    fun `nextMedicationFollowUp gere intervalles desactivation et plafond de 6 heures`() {
        assertNull(ReminderPlanner.nextMedicationFollowUp(persistent.copy(medicationReminder = false), at(9, 0)))
        assertNull(ReminderPlanner.nextMedicationFollowUp(persistent.copy(medicationReminderPersistent = false), at(9, 0)))
        assertNull(ReminderPlanner.nextMedicationFollowUp(persistent.copy(medicationReminderRepeatMinutes = 0), at(9, 0)))
        assertNull(ReminderPlanner.nextMedicationFollowUp(persistent, at(8, 59)))

        assertEquals(at(9, 15), ReminderPlanner.nextMedicationFollowUp(persistent, at(9, 0)))
        assertEquals(at(9, 30), ReminderPlanner.nextMedicationFollowUp(persistent.copy(medicationReminderRepeatMinutes = 30), at(9, 0)))
        assertEquals(at(10, 0), ReminderPlanner.nextMedicationFollowUp(persistent.copy(medicationReminderRepeatMinutes = 60), at(9, 0)))

        // Plafond à 6 heures après 9 h -> 15 h 00 inclus, 15 h 01 refusé.
        assertEquals(at(15, 0), ReminderPlanner.nextMedicationFollowUp(persistent, at(14, 45)))
        assertNull(ReminderPlanner.nextMedicationFollowUp(persistent, at(14, 46)))
        assertNull(ReminderPlanner.nextMedicationFollowUp(persistent, at(15, 0)))
    }

    @Test
    fun `nextMedicationFollowUp respecte le plafond de minuit`() {
        val late = persistent.copy(medicationReminderTime = LocalTime(23, 30), medicationReminderRepeatMinutes = 15)
        assertEquals(at(23, 45), ReminderPlanner.nextMedicationFollowUp(late, at(23, 30)))
        assertNull(ReminderPlanner.nextMedicationFollowUp(late, at(23, 45)))
    }

    @Test
    fun `un report explicite prime meme sans relance periodique`() {
        val fixedOnly = persistent.copy(medicationReminderRepeatMinutes = 0)
        assertEquals(at(9, 25), ReminderPlanner.nextMedicationFollowUp(fixedOnly, at(9, 10), snoozeUntil = at(9, 25)))
        // Report déjà passé ou sur un autre jour -> ignoré.
        assertNull(ReminderPlanner.nextMedicationFollowUp(fixedOnly, at(9, 30), snoozeUntil = at(9, 25)))
        assertNull(
            ReminderPlanner.nextMedicationFollowUp(
                fixedOnly,
                at(23, 50),
                snoozeUntil = LocalDateTime(LocalDate(2026, 12, 26), LocalTime(0, 5)),
            ),
        )
    }

    @Test
    fun `snoozeTargetToday borne a 23h59`() {
        assertEquals(at(10, 15), ReminderPlanner.snoozeTargetToday(at(10, 0), 15))
        assertNull(ReminderPlanner.snoozeTargetToday(at(23, 50), 15))
    }

    private val nextDay = LocalDate(2026, 12, 26)
    private val evening = persistent.copy(medicationReminderTime = LocalTime(22, 0))
    private val afterMidnight = LocalDateTime(nextDay, LocalTime(0, 30))

    private fun outcome(
        event: MedicationEvent,
        now: LocalDateTime,
        settings: ReminderSettings = evening,
        pinLocked: Boolean = false,
        answered: Boolean = false,
        snoozed: Boolean = false,
    ) = ReminderPlanner.medicationOutcome(event, settings, day, now, pinLocked, answered, snoozed)

    @Test
    fun `rappel 22 h, reponse 0 h 30 depuis la notification`() {
        // La notification de la veille reste épinglée ; la réponse s'écrit sur sa date.
        assertFalse(ReminderPlanner.shouldRemovePinnedReminder(evening, day, afterMidnight, false, false))
        assertEquals(day, ReminderPlanner.currentReminderDate(evening, afterMidnight))
        assertEquals(MedicationOutcome.RECORD, outcome(MedicationEvent.TAKEN, afterMidnight))
        assertEquals(MedicationOutcome.RECORD, outcome(MedicationEvent.NOT_TAKEN, afterMidnight))
        // Report et balayage la remettent, sans relance avant l'heure du jour.
        assertEquals(MedicationOutcome.REPOST, outcome(MedicationEvent.SNOOZE, afterMidnight))
        assertEquals(MedicationOutcome.REPOST, outcome(MedicationEvent.SWIPE, afterMidnight))
        assertNull(ReminderPlanner.nextMedicationFollowUp(evening, afterMidnight))
    }

    @Test
    fun `le rappel suivant remplace celui de la veille`() {
        val next = LocalDateTime(nextDay, LocalTime(22, 0))
        assertEquals(next, ReminderPlanner.medicationReminderExpiry(evening, day))
        assertEquals(nextDay, ReminderPlanner.currentReminderDate(evening, next))
        assertTrue(ReminderPlanner.shouldRemovePinnedReminder(evening, day, next, false, false))
        assertEquals(MedicationOutcome.DISMISS_STALE, outcome(MedicationEvent.SWIPE, next))
        assertEquals(MedicationOutcome.DISMISS_STALE, outcome(MedicationEvent.SNOOZE, next))
    }

    @Test
    fun `un code PIN bloque l'ecriture mais pas le report`() {
        assertEquals(MedicationOutcome.IGNORE, outcome(MedicationEvent.TAKEN, at(22, 5), pinLocked = true))
        assertEquals(MedicationOutcome.IGNORE, outcome(MedicationEvent.NOT_TAKEN, at(22, 5), pinLocked = true))
        assertEquals(MedicationOutcome.SNOOZE, outcome(MedicationEvent.SNOOZE, at(22, 5), pinLocked = true))
        assertEquals(MedicationOutcome.REPOST, outcome(MedicationEvent.SWIPE, at(22, 5), pinLocked = true))
    }

    @Test
    fun `balayage et report selon l'etat du jour`() {
        assertEquals(MedicationOutcome.REPOST, outcome(MedicationEvent.SWIPE, at(22, 5)))
        assertEquals(MedicationOutcome.IGNORE, outcome(MedicationEvent.SWIPE, at(22, 5), snoozed = true))
        assertEquals(MedicationOutcome.IGNORE, outcome(MedicationEvent.SWIPE, at(21, 0)))
        assertEquals(MedicationOutcome.CLEAR, outcome(MedicationEvent.SWIPE, at(22, 5), answered = true))
        assertEquals(MedicationOutcome.CLEAR, outcome(MedicationEvent.SNOOZE, at(22, 5), answered = true))
        assertEquals(
            MedicationOutcome.CLEAR,
            outcome(MedicationEvent.SWIPE, at(22, 5), settings = evening.copy(medicationReminderPersistent = false)),
        )
    }

    @Test
    fun `la notification epinglee est retiree quand elle n'a plus lieu d'etre`() {
        assertFalse(ReminderPlanner.shouldRemovePinnedReminder(evening, day, at(22, 5), false, false))
        assertFalse(ReminderPlanner.shouldRemovePinnedReminder(evening, day, at(21, 0), false, true))
        // Heure repoussée, mode persistant ou rappel coupé, réponse donnée.
        assertTrue(ReminderPlanner.shouldRemovePinnedReminder(evening, day, at(21, 0), false, false))
        assertTrue(ReminderPlanner.shouldRemovePinnedReminder(evening.copy(medicationReminderPersistent = false), day, at(22, 5), false, false))
        assertTrue(ReminderPlanner.shouldRemovePinnedReminder(evening.copy(medicationReminder = false), day, at(22, 5), false, false))
        assertTrue(ReminderPlanner.shouldRemovePinnedReminder(evening, day, at(22, 5), true, false))
    }

    @Test
    fun `la garde de re-affichage ne bloque pas sur un ecart negatif`() {
        assertFalse(ReminderPlanner.isRepostAllowed(lastMs = 5_000, nowMs = 5_500))
        assertTrue(ReminderPlanner.isRepostAllowed(lastMs = 5_000, nowMs = 6_000))
        assertTrue(ReminderPlanner.isRepostAllowed(lastMs = 5_000, nowMs = 100))
    }

    @Test
    fun `pas de report sur un rappel de la veille ou deja reporte`() {
        assertTrue(ReminderPlanner.offersSnooze(day, day, snoozed = false))
        assertFalse(ReminderPlanner.offersSnooze(day, nextDay, snoozed = false))
        assertFalse(ReminderPlanner.offersSnooze(day, day, snoozed = true))
    }
}
