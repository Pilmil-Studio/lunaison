package fr.lunaison.core.data

import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.Baseline
import fr.lunaison.core.model.tr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlin.random.Random

/*
 * Plusieurs personnes sur un même téléphone : UNE BASE ROOM PAR PROFIL.
 *
 * - Le profil principal (id « main ») garde `lunaison.db` : aucune migration de données.
 * - Chaque profil supplémentaire a sa base `lunaison-<id>.db`, même schéma, même moteur, et sa propre ligne
 *   `settings` (tranche d'âge, repères, partenaire, fertilité...).
 * - Le registre (table `profiles`) et les réglages globaux (code PIN, thème, rappels...) restent dans la base principale.
 */

/** Un profil affiché dans l'appli. [id] est « main » pour le profil principal, un identifiant court sinon. */
data class Profile(val id: String, val name: String, val colorIndex: Int, val position: Int) {
    val isMain: Boolean get() = id == MAIN_ID

    /** Initiale affichée dans la pastille. */
    val initial: String get() = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"

    companion object {
        const val MAIN_ID = "main"

        /** Profil principal compris. */
        const val MAX_PROFILES = 6
        const val MAX_NAME_LENGTH = 30

        /** Un identifiant sert de nom de fichier : lettres minuscules et chiffres seulement, jamais « main ». */
        fun isValidSecondaryId(id: String): Boolean =
            id != MAIN_ID && id.length in 1..16 && id.all { it in 'a'..'z' || it in '0'..'9' }

        /** Prénom nettoyé (espaces retirés, longueur bornée), ou null s'il est vide. */
        fun cleanName(raw: String): String? = raw.trim().take(MAX_NAME_LENGTH).trim().ifEmpty { null }

        fun defaultMainName(): String = tr(
            fr = "Moi",
            en = "Me",
            pl = "Ja",
            uk = "Я",
            es = "Yo",
            de = "Ich",
        )
    }
}

/** Le profil dont les données sont affichées : son dépôt et son identifiant. */
data class ActiveProfile(val id: String, val repository: LunaisonRepository) {
    val isMain: Boolean get() = id == Profile.MAIN_ID
}

/** Une base secondaire ouverte. */
interface SecondaryStore {
    val dao: LunaisonDao
    fun close()
}

/** Ouvre et supprime les fichiers des bases secondaires ; propre à chaque plateforme. */
interface SecondaryStoreFactory {
    /** Ouvre (en la créant au besoin) la base `lunaison-<id>.db`. */
    fun open(id: String): SecondaryStore

    /** Supprime la base de ce profil (fichier principal, -wal, -shm, -journal). */
    fun delete(id: String)

    /** Supprime les bases secondaires hors de [retainedIds], y compris les fichiers absents du registre. */
    fun deleteAllExcept(retainedIds: Set<String>)
}

/** Réglages communs à toute l'appli : lus et écrits dans la base principale, jamais dans celle d'un profil. */
fun AppSettings.withGlobalFrom(main: AppSettings): AppSettings = copy(
    reminders = main.reminders,
    pinHash = main.pinHash,
    decoyPinHash = main.decoyPinHash,
    wipePinHash = main.wipePinHash,
    biometricUnlock = main.biometricUnlock,
    discreetNotifications = main.discreetNotifications,
    country = main.country,
    themePalette = main.themePalette,
    reviewPromptDismissed = main.reviewPromptDismissed,
)

/**
 * Registre des profils et profil actif.
 *
 * Une seule base secondaire est utilisée à la fois : changer de profil rend l'ancienne inactive, puis la ferme
 * après un court délai (le temps que l'écran cesse d'observer ses flux). Au démarrage le profil actif est
 * toujours le principal : rien n'est mémorisé.
 */
/** Donne accès à tous les profils (Application Android) : la sauvegarde automatique les enregistre tous. */
interface ProfileManagerProvider {
    val profiles: ProfileManager
}

class ProfileManager(
    val main: LunaisonRepository,
    private val factory: SecondaryStoreFactory,
    private val scope: CoroutineScope,
    private val closeDelayMs: Long = CLOSE_DELAY_MS,
    private val idGenerator: () -> String = ::randomProfileId,
    /** Ouvre une base EN MÉMOIRE pour le code PIN leurre ; null quand la plateforme n'en fournit pas. */
    private val decoyFactory: (() -> SecondaryStore)? = null,
) {
    private val registry = main.profileRegistry
    private val lock = Mutex()
    private val open = mutableMapOf<String, SecondaryStore>()
    private val repositories = mutableMapOf<String, LunaisonRepository>()
    private val pendingClose = mutableMapOf<String, Job>()

    private val _active = MutableStateFlow(ActiveProfile(Profile.MAIN_ID, main))
    val active: StateFlow<ActiveProfile> = _active.asStateFlow()

    /** Profil principal en tête, puis les autres dans l'ordre du registre. Le prénom du principal vient de `myShareName`. */
    val profiles: Flow<List<Profile>> = combine(registry.profiles(), main.settings) { rows, mainSettings ->
        val mainName = Profile.cleanName(mainSettings.myShareName) ?: Profile.defaultMainName()
        listOf(Profile(Profile.MAIN_ID, mainName, MAIN_COLOR_INDEX, -1)) +
            rows.map { Profile(it.id, it.name, it.colorIndex, it.position) }
    }

    suspend fun profilesOnce(): List<Profile> = profiles.first()

    /** Ouvre le profil [id] et en fait le profil actif. Un identifiant inconnu est ignoré. */
    suspend fun switchTo(id: String) {
        lock.withLock {
            val previous = _active.value
            if (previous.id == id) return
            val target = if (id == Profile.MAIN_ID) {
                ActiveProfile(Profile.MAIN_ID, main)
            } else {
                if (registry.profilesOnce().none { it.id == id }) return
                ActiveProfile(id, repositoryLocked(id))
            }
            _active.value = target
            if (!previous.isMain) scheduleClose(previous.id)
        }
    }

    /**
     * Ajoute un profil avec son prénom, sa tranche d'âge et, si elle est connue, la date de ses dernières règles.
     * Renvoie son identifiant, ou null si la limite est atteinte ou si le prénom est vide.
     */
    suspend fun addProfile(name: String, ageGroup: AgeGroup, lastPeriodStart: LocalDate? = null): String? {
        val cleaned = Profile.cleanName(name) ?: return null
        return lock.withLock {
            val rows = registry.profilesOnce()
            if (rows.size + 1 >= Profile.MAX_PROFILES) return null
            var id = idGenerator()
            while (!Profile.isValidSecondaryId(id) || rows.any { it.id == id }) id = idGenerator()
            val store = factory.open(id)
            try {
                LunaisonRepository(store.dao).updateSettings {
                    AppSettings(
                        onboarded = true,
                        baseline = Baseline(ageGroup = ageGroup, lastPeriodStart = lastPeriodStart),
                        myShareName = cleaned,
                    )
                }
            } finally {
                store.close()
            }
            val usedColors = rows.map { it.colorIndex }.toSet() + MAIN_COLOR_INDEX
            val color = generateSequence(0) { it + 1 }.first { it !in usedColors }
            registry.upsertProfile(ProfileEntity(id, cleaned, color, (rows.maxOfOrNull { it.position } ?: 0) + 1))
            id
        }
    }

    /** Change le prénom. Pour le profil principal, c'est `myShareName` qui sert de nom. */
    suspend fun renameProfile(id: String, name: String) {
        val cleaned = Profile.cleanName(name) ?: return
        if (id == Profile.MAIN_ID) {
            main.updateSettings { it.copy(myShareName = cleaned) }
            return
        }
        lock.withLock {
            val row = registry.profilesOnce().firstOrNull { it.id == id } ?: return
            registry.upsertProfile(row.copy(name = cleaned))
        }
    }

    /** Supprime le profil et son fichier de base. Le profil principal ne peut pas être supprimé. */
    suspend fun deleteProfile(id: String) {
        if (id == Profile.MAIN_ID) return
        lock.withLock {
            val wasActive = _active.value.id == id
            if (wasActive) _active.value = ActiveProfile(Profile.MAIN_ID, main)
            registry.deleteProfile(id)
            if (wasActive) {
                scheduleClose(id, deleteFile = true)
            } else {
                closeLocked(id)
                factory.delete(id)
            }
        }
    }

    /**
     * Ouvre un jeu de données factice en mémoire (code PIN leurre), rempli à la date [today], ou null si la plateforme
     * n'en fournit pas. Jamais écrit sur le disque, sans lien avec les profils : l'appelant le ferme au verrouillage.
     * [global] sert à reprendre le thème et l'état du verrouillage, pour que les réglages paraissent inchangés.
     */
    suspend fun openDecoy(today: LocalDate, global: AppSettings): DecoySession? {
        val create = decoyFactory ?: return null
        val store = create()
        val repository = LunaisonRepository(store.dao)
        try {
            DecoyData.seed(repository, today, global)
        } catch (e: Exception) {
            store.close()
            throw e
        }
        return DecoySession(repository, store)
    }

    /** Efface tout : bases secondaires, registre, puis profil principal. */
    suspend fun eraseEverything() {
        lock.withLock {
            val previousId = _active.value.id.takeIf { it != Profile.MAIN_ID }
            _active.value = ActiveProfile(Profile.MAIN_ID, main)
            registry.deleteProfiles()
            open.keys.toList().forEach { id ->
                if (id == previousId) {
                    scheduleClose(id, deleteFile = true)
                } else {
                    closeLocked(id)
                }
            }
            factory.deleteAllExcept(setOfNotNull(previousId))
        }
        main.eraseAll()
    }

    /**
     * Réglages vus par l'écran pour [profile] : ceux de son propre profil, sauf les réglages globaux (code PIN,
     * thème, rappels...) qui viennent toujours de la base principale.
     */
    fun settingsOf(profile: ActiveProfile): Flow<AppSettings> =
        if (profile.isMain) {
            main.settings
        } else {
            combine(profile.repository.settings, main.settings) { own, global -> own.withGlobalFrom(global) }
        }

    /**
     * Modifie les réglages vus par l'écran : la part globale est écrite dans la base principale, le reste dans
     * celle du profil. Dans la base d'un profil secondaire, les champs globaux ne sont jamais modifiés.
     */
    suspend fun updateSettings(profile: ActiveProfile, transform: (AppSettings) -> AppSettings) {
        if (profile.isMain) {
            main.updateSettings(transform)
            return
        }
        val globalBefore = main.settingsOnce()
        var ownBefore: AppSettings? = null
        var ownAfter: AppSettings? = null
        profile.repository.updateSettings { own ->
            ownBefore = own
            val merged = transform(own.withGlobalFrom(globalBefore))
            ownAfter = merged
            merged.withGlobalFrom(own)
        }
        val before = ownBefore ?: return
        val after = ownAfter ?: return
        if (after.withGlobalFrom(globalBefore) != after) {
            main.updateSettings { latestGlobal ->
                latestGlobal.withGlobalFrom(transform(before.withGlobalFrom(latestGlobal)))
            }
        }
    }

    /** Le champ local des bases secondaires est distinct du PIN global présenté par settingsOf. */
    suspend fun setProfilePin(expected: ActiveProfile, hash: String?) = lock.withLock {
        if (expected !== _active.value || expected.isMain) return@withLock
        expected.repository.updateSettings { it.copy(pinHash = hash) }
    }

    private suspend fun hasProfilePinLocked(): Boolean = registry.profilesOnce().any { row ->
        val existing = open[row.id]
        val store = existing ?: factory.open(row.id)
        try {
            store.dao.settingsOnce()?.pinHash != null
        } finally {
            if (existing == null) store.close()
        }
    }

    suspend fun hasProfilePin(): Boolean = lock.withLock { hasProfilePinLocked() }

    suspend fun exportIndividual(expected: ActiveProfile): String = lock.withLock {
        check(expected === _active.value)
        val content = expected.repository.backupContent()
        val settings = content.settings?.toModel() ?: AppSettings()
        val name = if (expected.isMain) settings.myShareName else registry.profilesOnce().single { it.id == expected.id }.name
        val own = settings.withGlobalFrom(AppSettings()).copy(
            myShareName = name,
            partner = null,
            followedPartners = emptyList(),
            partnerSharedOn = null,
            partnerUpdateDismissed = null,
        ).toEntity()
        LunaisonBackup.encodeProfile(content.copy(settings = own))
    }

    /** Un fichier individuel ne passe jamais par la restauration globale. */
    suspend fun restoreIndividual(json: String, expected: ActiveProfile, asNew: Boolean): BackupRestoreSummary {
        val content = LunaisonBackup.decodeProfile(json)
        return lock.withLock {
            check(expected === _active.value)
            val imported = (content.settings?.toModel() ?: AppSettings()).copy(onboarded = true)
            if (!asNew) {
                val current = expected.repository.settingsOnce()
                val settings = imported.withGlobalFrom(current).copy(
                    myShareName = current.myShareName,
                    partner = current.partner,
                    followedPartners = current.followedPartners,
                    partnerSharedOn = current.partnerSharedOn,
                    partnerUpdateDismissed = current.partnerUpdateDismissed,
                )
                return@withLock expected.repository.restoreContent(content.copy(settings = settings.toEntity()))
            }
            val rows = registry.profilesOnce()
            check(rows.size + 1 < Profile.MAX_PROFILES)
            var id = idGenerator()
            while (!Profile.isValidSecondaryId(id) || rows.any { it.id == id }) id = idGenerator()
            val name = Profile.cleanName(imported.myShareName) ?: Profile.defaultMainName()
            val used = rows.map { it.colorIndex }.toSet() + MAIN_COLOR_INDEX
            val color = generateSequence(0) { it + 1 }.first { it !in used }
            val position = (rows.maxOfOrNull { it.position } ?: 0) + 1
            var committed = false
            try {
                val store = factory.open(id)
                try {
                    store.dao.replaceAll(content.logs, imported.withGlobalFrom(AppSettings()).toEntity())
                } finally {
                    store.close()
                }
                currentCoroutineContext().ensureActive()
                withContext(NonCancellable) {
                    registry.upsertProfile(ProfileEntity(id, name, color, position))
                    committed = true
                }
                BackupRestoreSummary(content.logs.size, true, profilesCount = 1)
            } finally {
                if (!committed) runCatching { factory.delete(id) }
            }
        }
    }

    /** Sauvegarde de tous les profils (voir [LunaisonBackup]). */
    suspend fun exportBackupJson(automatic: Boolean = false): String = lock.withLock {
        val rows = registry.profilesOnce()
        val others = rows.map { row ->
            val existing = open[row.id]
            val store = existing ?: factory.open(row.id)
            try {
                val settings = store.dao.settingsOnce()
                check(automatic || settings?.pinHash == null)
                BackupProfile(row.id, row.name, row.colorIndex, row.position, store.dao.logsOnce(), settings)
            } finally {
                if (existing == null) store.close()
            }
        }
        LunaisonBackup.encode(main.backupContent().copy(profiles = others))
    }

    /** Supprime les bases secondaires laissées hors du registre (restauration ou création interrompue). */
    suspend fun cleanupOrphanedStores() {
        lock.withLock {
            val registered = registry.profilesOnce().map { it.id }.toSet()
            val activeSecondary = _active.value.id.takeIf { it != Profile.MAIN_ID }
            val retained = registered + open.keys + setOfNotNull(activeSecondary)
            factory.deleteAllExcept(retained)
        }
    }

    /**
     * Restaure une sauvegarde. Le document est vérifié en entier avant tout changement.
     * Une sauvegarde au format sans profils (anciennes versions) remplace seulement le profil principal et laisse
     * les autres profils intacts ; une sauvegarde avec profils remplace aussi tous les profils supplémentaires.
     */
    suspend fun restoreBackupJson(json: String): BackupRestoreSummary {
        val content = LunaisonBackup.decode(json)
        val profiles = content.profiles
        if (profiles == null) return main.restoreContent(content)
        return lock.withLock {
            check(!hasProfilePinLocked())
            val previousIds = registry.profilesOnce().map { it.id }
            val activeSecondary = _active.value.id.takeIf { it != Profile.MAIN_ID }
            val initialRetained = previousIds.toSet() + open.keys + setOfNotNull(activeSecondary)
            runCatching { factory.deleteAllExcept(initialRetained) }
            val reservedIds = (previousIds + profiles.map { it.id }).toMutableSet()
            val staged = mutableListOf<ProfileEntity>()
            var committed = false
            try {
                for (profile in profiles) {
                    // Si l'identifiant existe sur ce téléphone, préparer un autre fichier sans toucher à l'ancien.
                    var id = profile.id
                    if (id in previousIds) {
                        do { id = idGenerator() } while (!Profile.isValidSecondaryId(id) || !reservedIds.add(id))
                    }
                    staged += ProfileEntity(id, profile.name, profile.colorIndex, profile.position)
                    val store = factory.open(id)
                    try {
                        store.dao.replaceAll(profile.logs, profile.settings?.copy(pinHash = null, decoyPinHash = null, wipePinHash = null, biometricUnlock = false))
                    } finally {
                        store.close()
                    }
                }
                currentCoroutineContext().ensureActive()
                // Publier le registre et le profil principal ensemble, puis basculer le profil affiché.
                withContext(NonCancellable) {
                    val summary = main.restoreContent(content, staged)
                    committed = true
                    val previousId = _active.value.id.takeIf { it != Profile.MAIN_ID }
                    _active.value = ActiveProfile(Profile.MAIN_ID, main)
                    open.keys.toList().forEach { id ->
                        if (id == previousId) {
                            runCatching { scheduleClose(id, deleteFile = true) }
                        } else {
                            runCatching { closeLocked(id) }
                        }
                    }
                    val retained = staged.map { it.id }.toSet() + setOfNotNull(previousId)
                    runCatching { factory.deleteAllExcept(retained) }
                    summary.copy(daysCount = summary.daysCount + profiles.sumOf { it.logs.size }, profilesCount = profiles.size)
                }
            } finally {
                if (!committed) staged.forEach { profile -> runCatching { factory.delete(profile.id) } }
            }
        }
    }

    /** Attend la fermeture des bases devenues inactives (tests). */
    internal suspend fun settle() {
        val jobs = lock.withLock { pendingClose.values.toList() }
        jobs.forEach { it.join() }
    }

    internal fun openCount(): Int = open.size

    private fun repositoryLocked(id: String): LunaisonRepository {
        pendingClose.remove(id)?.cancel()
        return repositories.getOrPut(id) {
            val store = open.getOrPut(id) { factory.open(id) }
            LunaisonRepository(store.dao)
        }
    }

    private fun scheduleClose(id: String, deleteFile: Boolean = false) {
        pendingClose.remove(id)?.cancel()
        pendingClose[id] = scope.launch {
            delay(closeDelayMs)
            lock.withLock {
                if (_active.value.id != id) {
                    closeLocked(id)
                    if (deleteFile) runCatching { factory.delete(id) }
                }
                pendingClose.remove(id)
            }
        }
    }

    private fun closeLocked(id: String) {
        pendingClose.remove(id)?.cancel()
        repositories.remove(id)
        open.remove(id)?.close()
    }

    companion object {
        const val CLOSE_DELAY_MS = 1_000L
        const val MAIN_COLOR_INDEX = 0
    }
}

internal fun randomProfileId(): String {
    val alphabet = "abcdefghijklmnopqrstuvwxyz0123456789"
    return buildString { repeat(8) { append(alphabet[Random.nextInt(alphabet.length)]) } }
}
