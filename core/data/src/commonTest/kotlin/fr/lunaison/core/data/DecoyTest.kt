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
import kotlin.test.assertFailsWith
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
        val factory = FakeStoreFactory()
        val manager = ProfileManager(
            main = LunaisonRepository(mainDao),
            factory = factory,
            scope = this,
            closeDelayMs = 0,
            decoyFactory = {
                object : SecondaryStore {
                    override val dao: LunaisonDao = decoyDao
                    override fun close() {
                        closed = true
                    }
                }
            },
        )
        manager.main.save(DayLog(today, note = "donnee de test"))

        val session = assertNotNull(manager.openDecoy(today, AppSettings(pinHash = "hash")))
        assertEquals(25, session.repository.logsOnce().size)
        assertTrue(session.repository.settingsOnce().onboarded)
        // Les écritures du leurre restent dans sa base.
        session.repository.save(DayLog(today, note = "ecriture du leurre"))
        assertEquals(listOf("donnee de test"), manager.main.logsOnce().map { it.note })
        // Ni le registre des profils ni les bases secondaires ne sont sollicités.
        assertEquals(listOf(Profile.MAIN_ID), manager.profilesOnce().map { it.id })
        assertTrue(factory.opened.isEmpty())

        session.close()
        assertTrue(closed)
    }

    @Test
    fun `sans fabrique de leurre aucune session n'est ouverte`() = runBlocking {
        val manager = manager(this, InMemoryLunaisonDao(), null)
        assertNull(manager.openDecoy(today, AppSettings()))
    }

    @Test
    fun `un remplissage du leurre en echec ferme sa base en memoire et laisse tout intact`() = runBlocking {
        val mainDao = InMemoryLunaisonDao()
        val factory = FakeStoreFactory()
        var closed = false
        val failingDao = object : LunaisonDao by InMemoryLunaisonDao() {
            override suspend fun upsertLog(log: DayLogEntity) {
                throw IllegalStateException("écriture refusée")
            }
        }
        val manager = ProfileManager(
            main = LunaisonRepository(mainDao),
            factory = factory,
            scope = this,
            closeDelayMs = 0,
            decoyFactory = {
                object : SecondaryStore {
                    override val dao: LunaisonDao = failingDao
                    override fun close() {
                        closed = true
                    }
                }
            },
        )
        manager.main.save(DayLog(today, note = "donnee de test"))
        val before = manager.main.logsOnce()
        val profilesBefore = manager.profilesOnce()

        val failure = assertFailsWith<IllegalStateException> { manager.openDecoy(today, AppSettings(pinHash = "hash")) }

        assertEquals("écriture refusée", failure.message)
        assertTrue(closed)
        assertEquals(before, manager.main.logsOnce())
        assertEquals(profilesBefore, manager.profilesOnce())
        assertTrue(factory.opened.isEmpty())
    }
}
