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
}
