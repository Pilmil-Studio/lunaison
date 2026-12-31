package fr.lunaison.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PlatformParityTest {

    @Test
    fun `la matrice couvre tous les domaines attendus sans identifiant duplique`() {
        val rows = PlatformParityMatrix.rows()
        assertEquals(11, rows.size)
        assertEquals(rows.size, rows.map { it.id }.toSet().size)
        assertTrue(rows.all { it.title.isNotBlank() && it.note.isNotBlank() })
    }

    @Test
    fun `les fonctions indisponibles sur iOS sont explicitement signalees`() {
        val byId = PlatformParityMatrix.rows().associateBy { it.id }
        assertEquals(CapabilityStatus.UNAVAILABLE, byId.getValue("auto_backup_folder").iosStatus)
        assertEquals(CapabilityStatus.UNAVAILABLE, byId.getValue("widget").iosStatus)
        assertEquals(CapabilityStatus.AVAILABLE, byId.getValue("auto_backup_folder").androidStatus)
        assertEquals(CapabilityStatus.AVAILABLE, byId.getValue("widget").androidStatus)
    }
}
