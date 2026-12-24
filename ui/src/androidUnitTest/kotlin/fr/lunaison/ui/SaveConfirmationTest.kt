package fr.lunaison.ui

import fr.lunaison.core.data.ActiveProfile
import fr.lunaison.core.data.DayLogEntity
import fr.lunaison.core.data.LunaisonDao
import fr.lunaison.core.data.LunaisonRepository
import fr.lunaison.core.data.ProfileEntity
import fr.lunaison.core.data.ProfileManager
import fr.lunaison.core.data.SecondaryStore
import fr.lunaison.core.data.SecondaryStoreFactory
import fr.lunaison.core.data.SettingsEntity
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow as CoroutineFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private class FakeLunaisonDao : LunaisonDao {
    private val logsMap = MutableStateFlow<Map<String, DayLogEntity>>(emptyMap())
    private val settingsFlow = MutableStateFlow<SettingsEntity?>(null)
    private val profilesFlow = MutableStateFlow<List<ProfileEntity>>(emptyList())

    val upsertStarted = CompletableDeferred<Unit>()
    var upsertGate: CompletableDeferred<Unit>? = null
    var failure: Throwable? = null

    override fun logs(): CoroutineFlow<List<DayLogEntity>> =
        logsMap.map { it.values.sortedBy(DayLogEntity::date) }

    override suspend fun logsOnce(): List<DayLogEntity> =
        logsMap.value.values.sortedBy(DayLogEntity::date)

    override suspend fun upsertLog(log: DayLogEntity) {
        upsertStarted.complete(Unit)
        upsertGate?.await()
        failure?.let { throw it }
        logsMap.value = logsMap.value + (log.date to log)
    }

    override suspend fun insertLogsIfAbsent(logs: List<DayLogEntity>): List<Long> = emptyList()

    override suspend fun deleteLog(date: String) {
        upsertStarted.complete(Unit)
        upsertGate?.await()
        failure?.let { throw it }
        logsMap.value = logsMap.value - date
    }

    override fun settings(): CoroutineFlow<SettingsEntity?> = settingsFlow

    override suspend fun settingsOnce(): SettingsEntity? = settingsFlow.value

    override suspend fun upsertSettings(settings: SettingsEntity) {
        settingsFlow.value = settings
    }

    override suspend fun deleteLogs() {
        logsMap.value = emptyMap()
    }

    override suspend fun deleteSettings() {
        settingsFlow.value = null
    }

    override fun profiles(): CoroutineFlow<List<ProfileEntity>> = profilesFlow

    override suspend fun profilesOnce(): List<ProfileEntity> = profilesFlow.value

    override suspend fun upsertProfile(profile: ProfileEntity) {
        profilesFlow.value = profilesFlow.value.filterNot { it.id == profile.id } + profile
    }

    override suspend fun deleteProfile(id: String) {
        profilesFlow.value = profilesFlow.value.filterNot { it.id == id }
    }

    override suspend fun deleteProfiles() {
        profilesFlow.value = emptyList()
    }
}

private class UnusedSecondaryStoreFactory : SecondaryStoreFactory {
    override fun open(id: String): SecondaryStore = error("unused")
    override fun delete(id: String) = Unit
    override fun deleteAllExcept(retainedIds: Set<String>) = Unit
}

class SaveConfirmationTest {

    private val date = LocalDate(2026, 3, 15)

    private fun buildActions(dao: FakeLunaisonDao, scope: CoroutineScope): RepositoryActions {
        val repository = LunaisonRepository(dao)
        val profiles = ProfileManager(
            main = repository,
            factory = UnusedSecondaryStoreFactory(),
            scope = scope,
        )
        return RepositoryActions(profiles, ActiveProfile("main", repository), scope)
    }

    @Test
    fun `la confirmation attend la fin de l'ecriture avant de fermer et d'afficher le succes`() = runBlocking {
        val dao = FakeLunaisonDao()
        val gate = CompletableDeferred<Unit>()
        dao.upsertGate = gate
        val scope = CoroutineScope(Job())
        val actions = buildActions(dao, scope)

        var closed = false
        val messages = mutableListOf<String>()

        val job = async {
            persistDayLogAndConfirm(
                log = DayLog(date = date, flow = Flow.MEDIUM),
                saveConfirmed = actions::saveConfirmed,
                isSameRoute = { true },
                onCloseScreen = { closed = true },
                onShowMessage = { messages += it },
                savedMessage = "Journée enregistrée",
                clearedMessage = "Journée effacée",
                errorMessage = "Erreur",
            )
        }
        dao.upsertStarted.await()

        assertFalse(closed)
        assertTrue(messages.isEmpty())
        assertTrue(dao.logsOnce().isEmpty())

        gate.complete(Unit)
        job.await()

        assertTrue(closed)
        assertEquals(listOf("Journée enregistrée"), messages)
        assertEquals(listOf(date.toString()), dao.logsOnce().map(DayLogEntity::date))
    }

    @Test
    fun `un echec de stockage garde l'ecran ouvert, preserve le scope et permet de reessayer`() = runBlocking {
        val dao = FakeLunaisonDao().apply {
            failure = IllegalStateException("Disque plein")
        }
        // Scope avec Job ordinaire (comme rememberCoroutineScope) : l'erreur ne doit pas l'annuler.
        val scope = CoroutineScope(Job())
        val actions = buildActions(dao, scope)

        var closed = false
        var writeFinishedBeforeMessage = false
        var writeFinished = false
        val messages = mutableListOf<String>()

        scope.async {
            persistDayLogAndConfirm(
                log = DayLog(date = date, flow = Flow.LIGHT),
                saveConfirmed = actions::saveConfirmed,
                isSameRoute = { true },
                onCloseScreen = { closed = true },
                onShowMessage = {
                    writeFinishedBeforeMessage = writeFinished
                    messages += it
                },
                savedMessage = "Journée enregistrée",
                clearedMessage = "Journée effacée",
                errorMessage = "Erreur",
                onWriteFinished = { writeFinished = true },
            )
        }.await()

        assertFalse(closed)
        assertTrue(writeFinished)
        assertTrue(writeFinishedBeforeMessage)
        assertEquals(listOf("Erreur"), messages)
        assertTrue(dao.logsOnce().isEmpty())
        assertTrue(scope.isActive)

        dao.failure = null
        assertTrue(actions.saveConfirmed(DayLog(date = date, flow = Flow.MEDIUM)))
        assertEquals(listOf(date.toString()), dao.logsOnce().map(DayLogEntity::date))
    }

    @Test
    fun `l'effacement reussi affiche le message d'effacement sans fermer si l'utilisateur a deja quitte`() = runBlocking {
        val dao = FakeLunaisonDao()
        val scope = CoroutineScope(Job())
        val actions = buildActions(dao, scope)
        assertTrue(actions.saveConfirmed(DayLog(date = date, flow = Flow.MEDIUM)))
        assertEquals(1, dao.logsOnce().size)

        var closed = false
        val messages = mutableListOf<String>()

        persistDayLogAndConfirm(
            log = DayLog(date = date),
            saveConfirmed = actions::saveConfirmed,
            isSameRoute = { false },
            onCloseScreen = { closed = true },
            onShowMessage = { messages += it },
            savedMessage = "Journée enregistrée",
            clearedMessage = "Journée effacée",
            errorMessage = "Erreur",
        )

        assertFalse(closed)
        assertEquals(listOf("Journée effacée"), messages)
        assertTrue(dao.logsOnce().isEmpty())
    }

    @Test
    fun `une annulation de l'appelant n'interrompt pas l'ecriture en cours dans le scope des actions`() = runBlocking {
        val dao = FakeLunaisonDao()
        val gate = CompletableDeferred<Unit>()
        dao.upsertGate = gate
        val actionScope = CoroutineScope(Job())
        val actions = buildActions(dao, actionScope)

        val callerJob = async {
            actions.saveConfirmed(DayLog(date = date, flow = Flow.HEAVY))
        }
        dao.upsertStarted.await()
        callerJob.cancel()

        assertFailsWith<CancellationException> {
            callerJob.await()
        }

        gate.complete(Unit)
        while (dao.logsOnce().isEmpty()) {
            yield()
        }
        assertEquals(listOf(date.toString()), dao.logsOnce().map(DayLogEntity::date))
    }
}
