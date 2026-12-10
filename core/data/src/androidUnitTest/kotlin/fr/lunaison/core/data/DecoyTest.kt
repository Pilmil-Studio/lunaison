package fr.lunaison.core.data

import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.of
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DecoyTest {

    private val today = LocalDate.of(2026, 4, 1)

    private fun manager(scope: CoroutineScope, mainDao: InMemoryLunaisonDao, decoy: (() -> SecondaryStore)?) = ProfileManager(
        main = LunaisonRepository(mainDao),
        factory = FakeStoreFactory(),
        scope = scope,
        closeDelayMs = 0,
        decoyFactory = decoy,
    )

    @Test
    fun `le jeu factice compte quatre cycles reguliers sans note ni poids`() {
        val logs = DecoyData.logs(today)
        assertEquals(25, logs.size)
        assertTrue(logs.all { it.note.isEmpty() && it.weight == null })
        val starts = DecoyData.periodStarts(today)
        assertEquals(listOf(28, 30, 29, 28), starts.zipWithNext().map { (a, b) -> a.daysUntil(b) })
        assertEquals(today.minusDays(12), starts.last())
    }

    @Test
    fun `les reglages factices sont passes et reprennent le theme et le verrou`() {
        val settings = DecoyData.settings(today, AppSettings(pinHash = "hash", themePalette = fr.lunaison.core.model.ThemePalette.SAGE))
        assertTrue(settings.onboarded)
        assertEquals("hash", settings.pinHash)
        assertEquals(fr.lunaison.core.model.ThemePalette.SAGE, settings.themePalette)
        assertNull(settings.decoyPinHash)
        assertNull(settings.wipePinHash)
        assertTrue(!settings.pregnancyMode)
    }

    @Test
    fun `le leurre remplit une base a part sans toucher aux donnees reelles`() = runBlocking {
        val mainDao = InMemoryLunaisonDao()
        val decoyDao = InMemoryLunaisonDao()
        var closed = false
        val manager = manager(this, mainDao) {
            object : SecondaryStore {
                override val dao: LunaisonDao = decoyDao
                override fun close() {
                    closed = true
                }
            }
        }
        manager.main.save(DayLog(today, note = "donnee de test"))

        val session = assertNotNull(manager.openDecoy(today, AppSettings(pinHash = "hash")))
        assertEquals(25, session.repository.logsOnce().size)
        assertTrue(session.repository.settingsOnce().onboarded)
        // Les écritures du leurre restent dans sa base.
        session.repository.save(DayLog(today, note = "ecriture du leurre"))
        assertEquals(listOf("donnee de test"), manager.main.logsOnce().map { it.note })

        session.close()
        assertTrue(closed)
    }

    @Test
    fun `une session temporaire est separee du profil principal et du leurre`() = runBlocking {
        var closed = 0
        val manager = manager(this, InMemoryLunaisonDao()) {
            object : SecondaryStore {
                override val dao: LunaisonDao = InMemoryLunaisonDao()
                override fun close() { closed++ }
            }
        }
        manager.main.save(DayLog(today, note = "profil"))
        val decoy = assertNotNull(manager.openDecoy(today, AppSettings()))
        val demo = assertNotNull(manager.openTemporarySession { it.save(DayLog(today, note = "demo")) })

        demo.repository.eraseAll()
        assertTrue(demo.repository.logsOnce().isEmpty())
        assertEquals(25, decoy.repository.logsOnce().size)
        assertEquals("profil", manager.main.logsOnce().single().note)
        demo.close()
        decoy.close()
        assertEquals(2, closed)
    }

    @Test
    fun `sans fabrique de leurre aucune session n'est ouverte`() = runBlocking {
        val manager = manager(this, InMemoryLunaisonDao(), null)
        assertNull(manager.openDecoy(today, AppSettings()))
    }
}
