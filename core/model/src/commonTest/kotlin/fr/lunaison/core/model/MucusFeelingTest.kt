package fr.lunaison.core.model

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MucusFeelingTest {

    @Test
    fun `valeurs stables et six libelles renseignes`() {
        assertEquals(
            listOf("DRY", "NOTHING", "MOIST", "SLIPPERY"),
            MucusFeeling.entries.map { it.name },
        )
        MucusFeeling.entries.forEach { feeling ->
            assertEquals(6, feeling.allLabels.size)
            assertTrue(feeling.allLabels.all { it.isNotBlank() && '\u2014' !in it })
        }
    }

    @Test
    fun `sensation fertile et sommet correctement classes`() {
        assertEquals(listOf(MucusFeeling.SLIPPERY), MucusFeeling.entries.filter { it.isPeakFeeling })
        assertEquals(listOf(MucusFeeling.MOIST, MucusFeeling.SLIPPERY), MucusFeeling.entries.filter { it.isFertileFeeling })
    }

    @Test
    fun `journee avec sensation seule n est pas vide et compte pour la section glaire`() {
        val log = DayLog(LocalDate(2026, 4, 10), mucusFeeling = MucusFeeling.MOIST)
        assertFalse(log.isEmpty)
        assertTrue(LogSection.MUCUS.hasData(log))
    }
}
