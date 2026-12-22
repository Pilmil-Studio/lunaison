package fr.lunaison.ui.backup

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BackupPassphraseBoundaryTest {

    private val today = LocalDate(2026, 11, 17)

    @Test
    fun `bornes de longueur et de caracteres distincts et espaces de bordure`() {
        assertEquals(PassphraseStrength.TOO_SHORT, PassphraseRules.strength("abcdaabbccdd"))
        assertEquals(PassphraseStrength.FAIR, PassphraseRules.strength("abcde1234567"))
        assertEquals(PassphraseStrength.TOO_SHORT, PassphraseRules.strength("   abcde12345   "))
        assertEquals(PassphraseStrength.FAIR, PassphraseRules.strength("abcde12345678901234"))
        assertEquals(PassphraseStrength.STRONG, PassphraseRules.strength("abcde123456789012345"))
    }

    @Test
    fun `verification de la confirmation sur phrase trop courte ou divergente`() {
        val shortMatch = PassphraseRules.check("abcde", "abcde")
        assertEquals(PassphraseStrength.TOO_SHORT, shortMatch.strength)
        assertFalse(shortMatch.mismatch)
        assertFalse(shortMatch.valid)

        val validMismatch = PassphraseRules.check("abcde1234567", "abcde1234568")
        assertEquals(PassphraseStrength.FAIR, validMismatch.strength)
        assertTrue(validMismatch.mismatch)
        assertFalse(validMismatch.valid)

        val strongMatch = PassphraseRules.check("abcde123456789012345", "abcde123456789012345")
        assertEquals(PassphraseStrength.STRONG, strongMatch.strength)
        assertFalse(strongMatch.mismatch)
        assertTrue(strongMatch.valid)
    }

    @Test
    fun `chaque type de probleme de sauvegarde remonte sur l accueil`() {
        BackupProblem.entries.forEach { problem ->
            val configured = AutoBackupStatus.Configured("Documents", 1L, problem)
            assertEquals(problem, BackupReminder.problemToShow(configured))
        }
        assertNull(BackupReminder.problemToShow(AutoBackupStatus.Configured("Documents", 1L)))
        assertNull(BackupReminder.problemToShow(AutoBackupStatus.NotConfigured()))
        assertNull(BackupReminder.problemToShow(AutoBackupStatus.Unavailable))
    }

    @Test
    fun `le rappel reapparait exactement a la date de fin de masquage`() {
        val until = BackupReminder.hiddenUntilAfterLater(today)
        val hidden = AutoBackupStatus.NotConfigured(cardHiddenUntil = until)
        assertFalse(BackupReminder.shouldShowReminder(hidden, BackupReminder.MIN_LOGGED_DAYS, LocalDate(2026, 12, 16)))
        assertTrue(BackupReminder.shouldShowReminder(hidden, BackupReminder.MIN_LOGGED_DAYS, LocalDate(2026, 12, 17)))
        assertFalse(BackupReminder.shouldShowReminder(hidden, BackupReminder.MIN_LOGGED_DAYS - 1, LocalDate(2026, 12, 17)))
    }
}
