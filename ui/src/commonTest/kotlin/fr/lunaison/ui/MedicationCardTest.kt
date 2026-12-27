package fr.lunaison.ui

import fr.lunaison.core.cycle.ReminderSettings
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.PillStatus
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.test.assertEquals
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MedicationCardTest {

    private val day = LocalDate(2026, 12, 25)
    private val persistent = ReminderSettings(
        medicationReminder = true,
        medicationReminderTime = LocalTime(9, 0),
        medicationReminderPersistent = true,
    )

    @Test
    fun `la carte apparait seulement pour le profil principal hors leurre quand le rappel est du`() {
        assertTrue(shouldShowMedicationCard(true, false, persistent, LocalDateTime(day, LocalTime(9, 0)), DayLog(day)))
        assertFalse(shouldShowMedicationCard(false, false, persistent, LocalDateTime(day, LocalTime(9, 0)), DayLog(day)))
        assertFalse(shouldShowMedicationCard(true, true, persistent, LocalDateTime(day, LocalTime(9, 0)), DayLog(day)))
        assertFalse(shouldShowMedicationCard(true, false, persistent, LocalDateTime(day, LocalTime(8, 59)), DayLog(day)))
        assertFalse(shouldShowMedicationCard(true, false, persistent, LocalDateTime(day, LocalTime(10, 0)), DayLog(day, medicationTaken = true)))
        assertFalse(shouldShowMedicationCard(true, false, persistent, LocalDateTime(day, LocalTime(10, 0)), DayLog(day, pillStatus = PillStatus.MISSED)))
        assertFalse(shouldShowMedicationCard(true, false, persistent, LocalDateTime(day, LocalTime(10, 0)), DayLog(day, pillStatus = PillStatus.PLACEBO)))
    }

    @Test
    fun `ouvrir depuis la notification affiche la carte meme en mode non persistant tant que non repondu`() {
        val standard = persistent.copy(medicationReminderPersistent = false)
        assertFalse(shouldShowMedicationCard(true, false, standard, LocalDateTime(day, LocalTime(10, 0)), DayLog(day)))
        assertTrue(shouldShowMedicationCard(true, false, standard, LocalDateTime(day, LocalTime(10, 0)), DayLog(day), highlightedFromNotification = true))
        assertFalse(shouldShowMedicationCard(true, false, standard, LocalDateTime(day, LocalTime(10, 0)), DayLog(day, pillStatus = PillStatus.TAKEN), highlightedFromNotification = true))
    }

    @Test
    fun `apres minuit la carte ecrit sur la date de la notification`() {
        val evening = persistent.copy(medicationReminderTime = LocalTime(22, 0))
        val nextDay = LocalDate(day.year, day.month, day.dayOfMonth + 1)
        val afterMidnight = LocalDateTime(nextDay, LocalTime(0, 30))
        fun cardDate(link: String?, reminders: ReminderSettings = evening, answered: Set<LocalDate> = emptySet()) =
            medicationCardDate(
                true, false, reminders, afterMidnight,
                logFor = { DayLog(it, medicationTaken = it in answered) },
                highlightedFromNotification = link != null,
                linkedDate = link?.let(::medicationLinkDate),
            )

        // Ouverture depuis la notification, avec ou sans code PIN : même lien.
        assertEquals(day, cardDate(medicationLink(day.toString())))
        assertEquals(day, cardDate(medicationLink(day.toString()), evening.copy(medicationReminderPersistent = false)))
        // Sans lien, la veille encore due est proposée.
        assertEquals(day, cardDate(null))
        assertEquals(null, cardDate(null, answered = setOf(day)))
        assertEquals(null, cardDate(medicationLink(day.toString()), answered = setOf(day)))
        assertEquals(null, medicationLinkDate(medicationLink(null)))
        assertTrue(isMedicationLink(medicationLink(null)))
    }
}
