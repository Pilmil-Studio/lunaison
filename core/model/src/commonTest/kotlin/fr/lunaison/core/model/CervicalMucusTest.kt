package fr.lunaison.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CervicalMucusTest {

    @Test
    fun `seule la glaire filante est un signe de fertilite et jamais les pertes inhabituelles`() {
        assertEquals(listOf(CervicalMucus.EGG_WHITE), CervicalMucus.entries.filter { it.isFertilitySign })
        assertFalse(CervicalMucus.UNUSUAL.isFertilitySign)
    }

    @Test
    fun `les noms stockes restent stables et chaque valeur a six libelles`() {
        assertEquals(
            listOf("DRY", "STICKY", "CREAMY", "EGG_WHITE", "UNUSUAL"),
            CervicalMucus.entries.map { it.name },
        )
        CervicalMucus.entries.forEach { mucus ->
            assertEquals(6, mucus.allLabels.size)
            assertTrue(mucus.allLabels.all { it.isNotBlank() && '\u2014' !in it })
        }
    }
}
