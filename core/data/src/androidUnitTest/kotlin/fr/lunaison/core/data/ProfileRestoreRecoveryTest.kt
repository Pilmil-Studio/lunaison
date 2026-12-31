package fr.lunaison.core.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ProfileRestoreRecoveryTest {

    private class RecoveryFakeDao : LunaisonDao {
        val logMap = linkedMapOf<String, DayLogEntity>()
        val logsFlow = MutableStateFlow<List<DayLogEntity>>(emptyList())
        val settingsFlow = MutableStateFlow<SettingsEntity?>(null)
        val profileMap = linkedMapOf<String, ProfileEntity>()
        val profilesFlow = MutableStateFlow<List<ProfileEntity>>(emptyList())
        var failOnReplace = false

        override fun profiles(): Flow<List<ProfileEntity>> = profilesFlow
        override suspend fun profilesOnce(): List<ProfileEntity> = profileMap.values.sortedWith(compareBy({ it.position }, { it.id }))
        override suspend fun upsertProfile(profile: ProfileEntity) {
            profileMap[profile.id] = profile
            profilesFlow.value = profilesOnce()
        }
        override suspend fun deleteProfile(id: String) {
            profileMap.remove(id)
            profilesFlow.value = profilesOnce()
        }
        override suspend fun deleteProfiles() {
            profileMap.clear()
            profilesFlow.value = emptyList()
        }

        override fun logs(): Flow<List<DayLogEntity>> = logsFlow
        override suspend fun logsOnce(): List<DayLogEntity> = logMap.values.sortedBy { it.date }
        override suspend fun upsertLog(log: DayLogEntity) {
            logMap[log.date] = log
            logsFlow.value = logsOnce()
        }
        override suspend fun insertLogsIfAbsent(logs: List<DayLogEntity>): List<Long> {
            return logs.mapIndexed { idx, log ->
                if (log.date in logMap) -1L else {
                    logMap[log.date] = log
                    (idx + 1).toLong()
                }
            }.also { logsFlow.value = logsOnce() }
        }
        override suspend fun deleteLog(date: String) {
            logMap.remove(date)
            logsFlow.value = logsOnce()
        }
        override fun settings(): Flow<SettingsEntity?> = settingsFlow
        override suspend fun settingsOnce(): SettingsEntity? = settingsFlow.value
        override suspend fun upsertSettings(settings: SettingsEntity) {
            settingsFlow.value = settings
        }
        override suspend fun deleteLogs() {
            logMap.clear()
            logsFlow.value = emptyList()
        }
        override suspend fun deleteSettings() {
            settingsFlow.value = null
        }
        override suspend fun eraseAll() {
            deleteLogs()
            deleteSettings()
        }
        override suspend fun replaceAll(logs: List<DayLogEntity>, settings: SettingsEntity?, profiles: List<ProfileEntity>?) {
            if (failOnReplace) error("Interruption simulee")
            deleteLogs()
            deleteSettings()
            logs.forEach { logMap[it.date] = it }
            logsFlow.value = logsOnce()
            settingsFlow.value = settings
            if (profiles != null) {
                profileMap.clear()
                profiles.forEach { profileMap[it.id] = it }
                profilesFlow.value = profilesOnce()
            }
        }
    }

    private class RecoveryFakeFactory : SecondaryStoreFactory {
        val stores = linkedMapOf<String, RecoveryFakeDao>()
        var failOnId: String? = null

        override fun open(id: String): SecondaryStore {
            if (id == failOnId) error("Echec staging simule")
            val dao = stores.getOrPut(id) { RecoveryFakeDao() }
            return object : SecondaryStore {
                override val dao: LunaisonDao get() = dao
                override fun close() = Unit
            }
        }

        override fun delete(id: String) {
            stores.remove(id)
        }

        override fun deleteAllExcept(retainedIds: Set<String>) {
            stores.keys.retainAll(retainedIds)
        }
    }

    @Test
    fun `nettoyage apres restauration interrompue supprime les orphelins et preserve les profils actifs et le PIN`() = runBlocking {
        val mainDao = RecoveryFakeDao()
        val factory = RecoveryFakeFactory()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val manager = ProfileManager(
            main = LunaisonRepository(mainDao),
            factory = factory,
            scope = scope,
            closeDelayMs = 0L,
            idGenerator = { "newprof1" },
        )
        val originalPin = "pbkdf2\$0011\$2233"
        val initialSettings = SettingsEntity(
            id = 0,
            onboarded = true,
            ageGroup = "ADULT",
            lastPeriodStart = "2026-01-01",
            usualCycleLength = 28,
            usualPeriodLength = 5,
            periodReminder = false,
            periodReminderDaysBefore = 2,
            logReminder = "OFF",
            logReminderTime = "20:00",
            partnerName = null,
            partnerPhone = null,
            partnerChannel = null,
            dismissedAlerts = "",
            pinHash = originalPin,
        )
        mainDao.upsertSettings(initialSettings)
        mainDao.upsertLog(DayLogEntity("2026-01-01", "HEAVY", null, "", "", "Initial"))
        mainDao.upsertProfile(ProfileEntity("kept01", "Claire", 1, 1))
        factory.open("kept01")
        // Simule un fichier orphelin laisse par un arret brutal avant commit du registre.
        factory.open("orphan99")

        assertTrue("orphan99" in factory.stores)
        manager.cleanupOrphanedStores()
        assertFalse("orphan99" in factory.stores)
        assertTrue("kept01" in factory.stores)

        val backupJson = LunaisonBackup.encode(
            BackupContent(
                logs = listOf(DayLogEntity("2026-02-01", "LIGHT", null, "", "", "Restaure")),
                settings = initialSettings.copy(pinHash = null),
                profiles = listOf(
                    BackupProfile("palpha1", "Nadia", 1, 1, listOf(DayLogEntity("2026-02-02", "MEDIUM", null, "", "", "")), null),
                    BackupProfile("pbeta02", "Maya", 2, 2, emptyList(), null),
                ),
            ),
        )

        // Premiere tentative interrompue pendant la preparation du second profil.
        factory.failOnId = "pbeta02"
        assertFailsWith<IllegalStateException> { manager.restoreBackupJson(backupJson) }
        assertEquals(listOf("kept01"), mainDao.profilesOnce().map { it.id })
        assertEquals(listOf("2026-01-01"), mainDao.logsOnce().map { it.date })
        assertEquals(originalPin, mainDao.settingsOnce()?.pinHash)
        assertFalse("palpha1" in factory.stores)

        // Un autre orphelin injecte juste avant reprise est nettoye automatiquement.
        factory.open("stale001")
        factory.failOnId = null
        val summary = manager.restoreBackupJson(backupJson)
        assertEquals(2, summary.profilesCount)
        assertEquals(2, summary.daysCount)
        assertEquals(setOf("palpha1", "pbeta02"), mainDao.profilesOnce().map { it.id }.toSet())
        assertEquals(setOf("palpha1", "pbeta02"), factory.stores.keys)
        assertEquals(originalPin, mainDao.settingsOnce()?.pinHash)
    }
}
