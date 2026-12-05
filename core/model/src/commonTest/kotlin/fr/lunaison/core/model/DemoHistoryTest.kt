package fr.lunaison.core.model

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DemoHistoryTest {
    @Test fun deterministicUniquePastDates() {
        val today = LocalDate(2026, 12, 5)
        val logs = DemoHistory.create(today)
        assertEquals(15, logs.size)
        assertEquals(15, logs.map { it.date }.distinct().size)
        assertTrue(logs.all { it.date < today && !it.isEmpty })
        assertEquals(logs, DemoHistory.create(today))
    }
}
