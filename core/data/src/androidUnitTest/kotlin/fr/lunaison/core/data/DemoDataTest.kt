package fr.lunaison.core.data

import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.of
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DemoDataTest {

    private val today = LocalDate.of(2026, 4, 1)

    private fun manager(scope: CoroutineScope, mainDao: InMemoryLunaisonDao, demo: (() -> SecondaryStore)?) = ProfileManager(
        main = LunaisonRepository(mainDao),
        factory = FakeStoreFactory(),
        scope = scope,
        closeDelayMs = 0,
        decoyFactory = demo,
    )

    @Test
    fun `le jeu de demonstration est riche et distinct du leurre`() {
        val demoLogs = DemoData.logs(today)
        assertNotEquals(DecoyData.logs(today), demoLogs)
        assertTrue(demoLogs.any { it.pain != null })
        assertTrue(demoLogs.any { it.symptoms.isNotEmpty() })
        assertTrue(demoLogs.any { it.moods.isNotEmpty() })
        assertTrue(demoLogs.any { it.medications.isNotEmpty() })
        assertTrue(demoLogs.any { it.weight != null })
        assertTrue(demoLogs.any { it.mucus != null })
        assertTrue(demoLogs.any { it.basalTemperature != null })
        assertTrue(demoLogs.any { it.intimacy.isNotEmpty() })
        assertTrue(demoLogs.any { it.note.isNotBlank() })
    }

    @Test
    fun `les reglages de demonstration activent les estimations sans code PIN`() {
        val settings = DemoData.settings(today, AppSettings(pinHash = "hash", decoyPinHash = "decoy", themePalette = fr.lunaison.core.model.ThemePalette.SAGE))
        assertTrue(settings.onboarded)
        assertTrue(settings.showFertility)
        assertTrue(settings.trackOvulationSigns)
        assertEquals(fr.lunaison.core.model.ThemePalette.SAGE, settings.themePalette)
        assertNull(settings.pinHash)
        assertNull(settings.decoyPinHash)
        assertNull(settings.wipePinHash)
    }

    @Test
    fun `openDemo remplit une base en memoire sans toucher aux donnees reelles`() = runBlocking {
        val mainDao = InMemoryLunaisonDao()
        val demoDao = InMemoryLunaisonDao()
        var closed = false
        val manager = manager(this, mainDao) {
            object : SecondaryStore {
                override val dao: LunaisonDao = demoDao
                override fun close() {
                    closed = true
                }
            }
        }
        manager.main.save(DayLog(today, note = "vraie donnee"))

        val session = assertNotNull(manager.openDemo(today, AppSettings(pinHash = "hash")))
        assertEquals(DemoData.logs(today).size, session.repository.logsOnce().size)
        assertTrue(session.repository.settingsOnce().onboarded)

        // Les écritures et l'effacement en démo n'affectent jamais le profil principal.
        session.repository.save(DayLog(today, note = "ecriture demo"))
        session.repository.eraseAll()
        assertEquals(listOf("vraie donnee"), manager.main.logsOnce().map { it.note })

        session.close()
        assertTrue(closed)
    }
}
