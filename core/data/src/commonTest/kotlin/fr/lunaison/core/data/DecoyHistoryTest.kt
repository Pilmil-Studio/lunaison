package fr.lunaison.core.data

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class DecoyHistoryTest {
    private val today = LocalDate(2026, 12, 6)

    @Test
    fun theSameDecoyCodeAlwaysShowsTheSameHistory() {
        val hash = "pbkdf2:sel:empreinte"
        assertEquals(DecoyData.historyFor(hash), DecoyData.historyFor(hash))
        assertEquals(
            DecoyData.logs(today, DecoyData.historyFor(hash)),
            DecoyData.logs(today, DecoyData.historyFor(hash)),
        )
    }

    @Test
    fun differentDecoyCodesGiveDifferentPlausibleHistories() {
        val histories = (1..20).map { DecoyData.historyFor("empreinte-$it") }
        assertTrue(histories.distinct().size > 15)
        histories.forEach { history ->
            assertTrue(history.cycleLengths.all { it in 26..32 })
            assertTrue(history.daysSinceLastPeriod in 4..20)
            assertNotEquals(DecoyData.DEFAULT_HISTORY, history)
        }
    }

    @Test
    fun settingsFollowTheHistoryOfTheDecoyCode() {
        val global = AppSettings(pinHash = "vrai", decoyPinHash = "leurre")
        val history = DecoyData.historyFor("leurre")
        val settings = DecoyData.settings(today, global)
        assertEquals(DecoyData.periodStarts(today, history).last(), settings.baseline.lastPeriodStart)
        assertEquals(null, settings.decoyPinHash)
    }
}
