package fr.lunaison.core.data

import kotlinx.coroutines.flow.Flow as CoroutineFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal class InMemoryProfileDao : ProfileDao {
    private val rows = MutableStateFlow<List<ProfileEntity>>(emptyList())

    override fun profiles(): CoroutineFlow<List<ProfileEntity>> =
        kotlinx.coroutines.flow.flow { rows.collect { emit(it.sortedWith(compareBy({ p -> p.position }, { p -> p.id }))) } }

    override suspend fun profilesOnce(): List<ProfileEntity> = rows.value.sortedWith(compareBy({ it.position }, { it.id }))

    override suspend fun upsertProfile(profile: ProfileEntity) {
        rows.value = rows.value.filterNot { it.id == profile.id } + profile
    }

    override suspend fun deleteProfile(id: String) {
        rows.value = rows.value.filterNot { it.id == id }
    }

    override suspend fun deleteProfiles() {
        rows.value = emptyList()
    }
}

internal class InMemoryLunaisonDao : LunaisonDao, ProfileDao by InMemoryProfileDao() {
    private val logsMap = MutableStateFlow<Map<String, DayLogEntity>>(emptyMap())
    private val settingsFlow = MutableStateFlow<SettingsEntity?>(null)

    override fun logs(): CoroutineFlow<List<DayLogEntity>> =
        logsMap.map { it.values.sortedBy { entity -> entity.date } }

    override suspend fun logsOnce(): List<DayLogEntity> =
        logsMap.value.values.sortedBy { it.date }

    override suspend fun upsertLog(log: DayLogEntity) {
        logsMap.value = logsMap.value + (log.date to log)
    }

    override suspend fun insertLogsIfAbsent(logs: List<DayLogEntity>): List<Long> {
        val next = logsMap.value.toMutableMap()
        val rowIds = logs.map { log ->
            if (log.date in next) -1L else {
                next[log.date] = log
                next.size.toLong()
            }
        }
        logsMap.value = next
        return rowIds
    }

    override suspend fun deleteLog(date: String) {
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
}

/** Les « fichiers » des bases secondaires, gardés en mémoire : un profil rouvert retrouve ses données. */
internal class FakeStoreFactory : SecondaryStoreFactory {
    val files = mutableMapOf<String, InMemoryLunaisonDao>()
    val opened = mutableListOf<String>()
    val closed = mutableListOf<String>()
    var beforeOpen: (String) -> Unit = {}

    override fun open(id: String): SecondaryStore {
        require(Profile.isValidSecondaryId(id)) { "Identifiant invalide : $id" }
        beforeOpen(id)
        opened += id
        val dao = files.getOrPut(id) { InMemoryLunaisonDao() }
        return object : SecondaryStore {
            override val dao: LunaisonDao = dao
            override fun close() {
                closed += id
            }
        }
    }

    override fun delete(id: String) {
        files.remove(id)
    }

    override fun deleteAllExcept(retainedIds: Set<String>) {
        files.keys.retainAll(retainedIds)
    }
}
