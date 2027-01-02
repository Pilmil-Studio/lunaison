package fr.lunaison.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import fr.lunaison.core.cycle.ReminderPlanner
import kotlinx.coroutines.CancellationException
import fr.lunaison.core.data.ActiveProfile
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.data.BackupRestoreSummary
import fr.lunaison.core.data.DecoySession
import fr.lunaison.core.data.LunaisonRepository
import fr.lunaison.core.data.Profile
import fr.lunaison.core.data.ProfileManager
import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.designsystem.LunaColors
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.tr
import fr.lunaison.ui.backup.RestoreOffer
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import fr.lunaison.core.model.now
import fr.lunaison.core.data.ImportMerger
import fr.lunaison.core.data.ImportPlan
import fr.lunaison.core.data.ImportPreview
import fr.lunaison.core.data.UnreadableImportException
import fr.lunaison.core.data.applyImport
import fr.lunaison.core.data.previewAuto
import fr.lunaison.core.data.planImport
import fr.lunaison.core.data.previewClueFile

private enum class Tab(
    val route: String,
    private val fr: String,
    private val en: String,
    private val pl: String,
    private val uk: String,
    private val es: String,
    private val de: String,
    val icon: ImageVector,
) {
    HOME("accueil", "Aujourd'hui", "Today", "Dzisiaj", "Сьогодні", "Hoy", "Heute", Icons.Filled.Home),
    CALENDAR("calendrier", "Calendrier", "Calendar", "Kalendarz", "Календар", "Calendario", "Kalender", Icons.Filled.DateRange),
    LEARN("comprendre", "Comprendre", "Learn", "Wiedza", "Довідник", "Aprender", "Wissen", GuideIcons.learnBook),
    SETTINGS("reglages", "Réglages", "Settings", "Ustawienia", "Налаштування", "Ajustes", "Einstellungen", Icons.Filled.Settings),
    ;

    val label: String get() = tr(fr, en, pl, uk, es, de)
}

/** Échelle de police à partir de laquelle seuls les libellés de l'onglet actif restent affichés. */
private const val LARGE_FONT_SCALE = 1.3f

/** Respecte la taille de police choisie, avec deux lignes si nécessaire. */
@Composable
private fun TabLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun LunaisonApp(
    profiles: ProfileManager,
    /**
     * Réglages du profil principal lus par l'hôte, `null` tant qu'ils ne sont pas connus. La même valeur sert au
     * thème et à la décision de verrouillage : l'écran ne peut pas s'afficher avant sa palette.
     */
    settings: AppSettings?,
    versionName: String,
    /** « log » : ouvrir la saisie du jour (rappel du soir), une fois l'appli déverrouillée. */
    link: String? = null,
    onLinkHandled: () -> Unit = {},
    /** Déverrouillage par empreinte ou visage ; null si la plateforme ne le propose pas. */
    biometric: BiometricUnlock? = null,
) {
    val discretion = remember(biometric) { DiscretionSupport(biometric = biometric) }
    // « ou » : un appelant (tests, captures) peut imposer la réduction, le système ne la retire pas.
    val systemReduceMotion = rememberSystemReduceMotion()
    val reduceMotion = LocalReduceMotion.current || systemReduceMotion
    CompositionLocalProvider(LocalDiscretion provides discretion, LocalReduceMotion provides reduceMotion) {
        // Les contraintes de la fenêtre sont transmises telles quelles aux écrans.
        Box(Modifier.fillMaxSize(), propagateMinConstraints = true) {
            LunaisonScreens(profiles, settings, versionName, link, onLinkHandled, biometric)
            StartupVeil(ready = settings != null)
        }
    }
}

/**
 * Voile uni, de la couleur du fond de fenêtre, tant que les données ne sont pas lues ; il s'efface ensuite en fondu.
 * Il ne fait que recouvrir l'écran déjà choisi (code PIN, accueil ou onglets) : au verrouillage, le changement
 * d'écran reste immédiat et rien de l'écran précédent n'est conservé.
 */
@Composable
private fun StartupVeil(ready: Boolean) {
    val reduceMotion = LocalReduceMotion.current
    val veilAlpha by animateFloatAsState(
        if (ready) 0f else 1f,
        tween(durationMillis = if (reduceMotion) 0 else 250),
        label = "startup-veil",
    )
    if (veilAlpha > 0f) {
        val color = if (isSystemInDarkTheme()) LunaColors.Night else LunaColors.Cream
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = veilAlpha }.background(color))
    }
}

/**
 * Numéro du déverrouillage en cours, gardé en mémoire seulement : il change à chaque verrouillage et repart d'une
 * valeur au hasard avec chaque processus. Un état restauré ne suffit donc pas à déverrouiller, y compris avant
 * Android 9 où il est enregistré avant l'arrêt de l'écran.
 */
private var lockGeneration by mutableLongStateOf(Random.nextLong())

/**
 * Session du code PIN leurre : jeu de données factice EN MÉMOIRE, valable pour un seul déverrouillage
 * ([generation]). Gardée hors de l'état sauvegardé, comme [lockGeneration] : elle ne survit ni au verrouillage
 * suivant ni à l'arrêt du processus, et une rotation de l'écran ne la perd pas (sinon les vraies données s'ouvriraient).
 */
private class DecoyState(val generation: Long, val session: DecoySession)

private var decoyState by mutableStateOf<DecoyState?>(null)

/** Délai avant de fermer la base en mémoire : le temps que l'écran cesse d'observer ses flux. */
private const val DECOY_CLOSE_DELAY_MS = 1_000L

/** Oublie la session de leurre (tout ce qu'elle contient disparaît) et ferme sa base après un court délai. */
private fun releaseDecoy(scope: kotlinx.coroutines.CoroutineScope) {
    val previous = decoyState ?: return
    decoyState = null
    scope.launch {
        delay(DECOY_CLOSE_DELAY_MS)
        runCatching { previous.session.close() }
    }
}

/** L'écran à afficher : rien tant que les réglages manquent, puis code PIN, puis les écrans du profil actif. */
@Composable
private fun LunaisonScreens(
    profiles: ProfileManager,
    /** Code PIN, thème et rappels sont des réglages globaux : ils vivent dans la base du profil principal. */
    mainSettings: AppSettings?,
    versionName: String,
    link: String?,
    onLinkHandled: () -> Unit,
    biometric: BiometricUnlock?,
) {
    val active by profiles.active.collectAsStateWithLifecycle()
    // Ce scope survit au changement de profil : supprimer le profil affiché ne doit pas interrompre sa propre suppression.
    val scope = rememberCoroutineScope()
    var unlockedGeneration by rememberSaveable { mutableStateOf<Long?>(null) }
    val unlocked = unlockedGeneration == lockGeneration
    // Change à chaque effacement par code : les états restaurés de l'ancien écran ne correspondent plus.
    var wipeGeneration by rememberSaveable { mutableIntStateOf(0) }
    val platformContext = rememberPlatformContext()
    var openingDecoy by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val pinActive = mainSettings?.pinHash != null || !active.isMain
    DisposableEffect(lifecycleOwner, pinActive) {
        if (!pinActive) return@DisposableEffect onDispose {}
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> if (shouldLockOnStop(platformContext)) {
                    lockGeneration++
                    releaseDecoy(scope)
                }
                Lifecycle.Event.ON_RESUME -> onActivityResumed(platformContext)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val currentMainSettings = mainSettings
    // Une fois l'accueil passé (restauration faite ou « Commencer »), le message sur une base mise de côté n'a plus lieu d'être.
    LaunchedEffect(currentMainSettings?.onboarded) {
        if (currentMainSettings?.onboarded == true) acknowledgeRestoreOffer(platformContext)
    }
    if (currentMainSettings == null) {
        return
    }

    val expectedPinHash = currentMainSettings.pinHash
    if (expectedPinHash != null && !unlocked) {
        PinUnlockScreen(
            expectedHash = expectedPinHash,
            decoyHash = currentMainSettings.decoyPinHash,
            wipeHash = currentMainSettings.wipePinHash,
            biometric = biometric?.takeIf { currentMainSettings.biometricUnlock && it.available },
            onResult = { result ->
                when (result) {
                    AppSettings.PinMatchResult.PRIMARY -> {
                        releaseDecoy(scope)
                        unlockedGeneration = lockGeneration
                    }
                    // Le leurre ouvre l'appli sur des données factices en mémoire : jamais les vraies données.
                    AppSettings.PinMatchResult.DECOY -> {
                        if (openingDecoy) return@PinUnlockScreen
                        openingDecoy = true
                        val attemptGeneration = lockGeneration
                        scope.launch {
                            try {
                                val session = runCatchingCancellable {
                                    profiles.openDecoy(LocalDate.now(), currentMainSettings)
                                }.getOrNull() ?: return@launch
                                if (attemptGeneration != lockGeneration) {
                                    runCatchingCancellable { session.close() }
                                    return@launch
                                }
                                releaseDecoy(scope)
                                decoyState = DecoyState(attemptGeneration, session)
                                unlockedGeneration = attemptGeneration
                            } finally {
                                openingDecoy = false
                            }
                        }
                    }
                    // Même effacement que « Tout effacer » des réglages, tous profils compris : l'appli redevient neuve.
                    AppSettings.PinMatchResult.WIPE -> {
                        RepositoryActions(profiles, active, scope).eraseAll()
                        onAllDataErased(platformContext)
                        // Aucun brouillon ni écran restauré après la mort du processus ne doit survivre à l'effacement.
                        wipeGeneration++
                    }
                    AppSettings.PinMatchResult.INVALID -> Unit
                }
            },
        )
        return
    }

    // Avec le code leurre, les écrans reposent sur le dépôt en mémoire : une seule personne, aucun autre profil.
    val decoy = decoyState?.takeIf { unlocked && it.generation == lockGeneration }
    val shown = if (decoy != null) ActiveProfile(Profile.MAIN_ID, decoy.session.repository) else active
    // Changer de profil repart d'un écran neuf : plus aucun état (navigation, saisie) ne traîne d'un profil à l'autre.
    key(if (decoy != null) "decoy" else active.id, shown.repository, wipeGeneration) {
        val own by shown.repository.settings.collectAsStateWithLifecycle(initialValue = null)
        if (shown.isMain || own != null) {
            val profileHash = if (shown.isMain) null else own?.pinHash
            val generation = lockGeneration
            var profileUnlockedGeneration by rememberSaveable(profileHash) { mutableStateOf<Long?>(null) }
            if (profileHash != null && profileUnlockedGeneration != generation) {
                key(profileHash, generation) {
                    PinUnlockScreen(
                        expectedHash = profileHash,
                        decoyHash = null,
                        wipeHash = null,
                        profileId = shown.id,
                        onResult = { result ->
                            if (result == AppSettings.PinMatchResult.PRIMARY) profileUnlockedGeneration = generation
                        },
                        onCancel = { scope.launch { profiles.switchTo(Profile.MAIN_ID) } },
                    )
                }
            } else {
                ProfileContent(
                    profiles = profiles,
                    active = shown,
                    profileLocked = profileHash != null,
                    decoy = decoy != null,
                    scope = scope,
                    versionName = versionName,
                    link = link,
                    onLinkHandled = onLinkHandled,
                    onUnlocked = { unlockedGeneration = lockGeneration },
                )
            }
        }
    }
}

/** Les écrans du profil actif : accueil de bienvenue (profil principal seulement) ou application. */
@Composable
private fun ProfileContent(
    profiles: ProfileManager,
    active: ActiveProfile,
    profileLocked: Boolean,
    /** Vrai avec le code PIN leurre : [active] est alors le dépôt factice en mémoire, sans lien avec les profils. */
    decoy: Boolean,
    scope: kotlinx.coroutines.CoroutineScope,
    versionName: String,
    link: String?,
    onLinkHandled: () -> Unit,
    onUnlocked: () -> Unit,
) {
    val repository = active.repository
    val logs by repository.logs.collectAsStateWithLifecycle(initialValue = null)
    val settings by remember(active.id, decoy) {
        if (decoy) repository.settings else profiles.settingsOf(active)
    }.collectAsStateWithLifecycle(initialValue = null)
    // Le leurre ne montre qu'une personne : pas de sélecteur ni de section de profils.
    val profileList by remember(decoy) {
        if (decoy) flowOf(emptyList<Profile>()) else profiles.profiles
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    // La date change à minuit sans redémarrer l'appli.
    val today by produceState(LocalDate.now()) {
        while (true) {
            delay(60_000)
            value = LocalDate.now()
        }
    }
    // Fin d'onboarding avec « Noter ma journée maintenant » : même chemin qu'un lien de notification.
    var localLink by rememberSaveable { mutableStateOf<String?>(null) }
    // Accueil rouvert depuis les réglages : il se ferme sans rien effacer.
    var replayWelcome by rememberSaveable { mutableStateOf(false) }
    val actions = remember(profiles, active.id, decoy) {
        if (decoy) DecoyActions(repository, scope) else RepositoryActions(profiles, active, scope)
    }

    val currentLogs = logs
    val currentSettings = settings
    if (currentLogs == null || currentSettings == null) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {}
        return
    }

    // Les profils supplémentaires sont créés déjà configurés : seul le profil principal passe par l'accueil.
    if (active.isMain && (OnboardingFlow.shouldShow(currentSettings.onboarded) || replayWelcome)) {
        val firstLaunch = !currentSettings.onboarded
        var showDemo by remember { mutableStateOf(false) }
        val platformContext = rememberPlatformContext()
        val restoreOffer by produceState<RestoreOffer?>(null, firstLaunch) {
            // Le leurre ne propose jamais la restauration d'une vraie copie.
            value = if (firstLaunch && !decoy) readRestoreOffer(platformContext) else null
        }
        fun finish(result: OnboardingResult, log: Boolean) {
            if (log) localLink = LINK_LOG
            replayWelcome = false
            // Réglage de départ, puis situation : elle pilote la pause, le mode irrégulier et le mode grossesse.
            actions.updateSettings { OnboardingFlow.finalSettings(it, result) }
        }
        OnboardingScreen(
            today = today,
            onFinish = { result -> finish(result, log = false) },
            onFinishAndLog = { result -> finish(result, log = true) },
            onQuickStart = if (!firstLaunch) null else ({
                localLink = LINK_LOG
                actions.updateSettings { it.copy(onboarded = true) }
            }),
            onFinishAsPartner = { snapshot ->
                replayWelcome = false
                actions.updateSettings {
                    it.copy(
                        onboarded = true,
                        followedPartners = listOf(snapshot),
                    )
                }
            },
            current = if (firstLaunch) null else currentSettings.baseline,
            hasHistory = currentLogs.isNotEmpty(),
            pinEnabled = currentSettings.pinHash != null,
            // Le code choisi pendant l'accueil ne doit pas redemander le déverrouillage tout de suite.
            onPinChosen = { pin ->
                onUnlocked()
                actions.updateSettings { it.copy(pinHash = AppSettings.hashPin(pin)) }
            },
            actions = actions,
            onClose = if (firstLaunch) null else ({ replayWelcome = false }),
            restoreOffer = restoreOffer,
            onDemo = if (decoy) null else ({ showDemo = true }),
        )
        if (showDemo && !decoy) DemoPreviewDialog(today, onDismiss = { showDemo = false })
        return
    }

    val state = remember(currentLogs, currentSettings, today, profileList, active.id, profileLocked) {
        AppState.compute(currentLogs, currentSettings, today, profileList, active.id)
            .copy(profileLocked = profileLocked)
    }
    // Les rappels ne concernent que le profil principal : un autre profil ne les replanifie jamais, ni le leurre.
    // Pause des prévisions (contraception en continu, grossesse, post-partum) : plus de rappel de règles prévues.
    if (active.isMain && !decoy) {
        val predictedPeriod = ReminderPlanner.periodToAnnounce(state.cycle, currentSettings.pausePredictions)
        val todayLog = state.logFor(today)
        val medicationAnsweredToday = ReminderPlanner.isMedicationAnswered(
            todayLog.medicationTaken,
            todayLog.pillStatus != null,
        )
        LaunchedEffect(currentSettings.reminders, currentSettings.discreetNotifications, predictedPeriod?.start, medicationAnsweredToday, today) {
            syncReminders(currentSettings, predictedPeriod, medicationAnsweredToday)
        }
    }
    MainScaffold(
        state,
        actions,
        versionName,
        onReplayWelcome = { replayWelcome = true },
        onUnlocked = onUnlocked,
        link = link ?: localLink,
        onLinkHandled = {
            localLink = null
            onLinkHandled()
        },
    )
}

const val LINK_LOG = "log"

/** Raccourci « Mes règles ont commencé » : ouvre la saisie du flux sans présélection. */
const val LINK_PERIOD = "regles"

/** Rappel pilule : ouvre l'accueil avec la carte de confirmation mise en avant. */
const val LINK_MEDICATION = "medication"

/** Lien du rappel pilule avec la date portée par la notification (AAAA-MM-JJ), s'il y en a une. */
fun medicationLink(date: String?): String = if (date == null) LINK_MEDICATION else "$LINK_MEDICATION/$date"

internal fun isMedicationLink(link: String): Boolean = link == LINK_MEDICATION || link.startsWith("$LINK_MEDICATION/")

internal fun medicationLinkDate(link: String): LocalDate? =
    runCatching { LocalDate.parse(link.removePrefix("$LINK_MEDICATION/")) }.getOrNull()

/** Sérialise les saisies rapides du profil tant que Room n’a pas réémis la journée. */
internal class JournalEdits(
    private val load: suspend (LocalDate) -> DayLog,
    private val save: suspend (DayLog) -> Unit,
) {
    private val mutex = Mutex()

    suspend fun apply(date: LocalDate, transform: (DayLog) -> DayLog?): Boolean = mutex.withLock {
        val updated = transform(load(date)) ?: return@withLock false
        save(updated)
        true
    }
}

private fun LunaisonRepository.journalEdits() = JournalEdits(
    load = { date -> withContext(Dispatchers.Default) { logsOnce().firstOrNull { it.date == date } ?: DayLog(date) } },
    save = ::save,
)

interface Actions {
    suspend fun editDay(displayed: DayLog, transform: (DayLog) -> DayLog?): Boolean =
        transform(displayed)?.let { saveConfirmed(it) } ?: false

    fun save(log: DayLog)

    /** Enregistre [log] et attend la confirmation du stockage local. Renvoie faux en cas d'échec. */
    suspend fun saveConfirmed(log: DayLog): Boolean {
        save(log)
        return true
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings)
    fun eraseAll()

    /** Vrai avec le code PIN leurre : données factices en mémoire, sans réglages de codes ni sauvegarde automatique. */
    val isDecoy: Boolean get() = false
    suspend fun exportCsv(): String

    /** Faux dès qu'un profil a son propre code : il ne sort alors qu'en copie individuelle. */
    suspend fun fullBackupAllowed(): Boolean = true

    /** Document JSON de la sauvegarde complète (sans le code PIN). */
    suspend fun exportBackup(): String = ""
    suspend fun exportIndividual(): String = error("Profil indisponible")
    suspend fun restoreIndividual(json: String, asNew: Boolean): BackupRestoreSummary = error("Profil indisponible")

    /** Remplace toutes les données par celles du document ; lève [fr.lunaison.core.data.BackupFormatException] sans rien modifier s'il est refusé. */
    suspend fun restoreBackup(json: String): BackupRestoreSummary = BackupRestoreSummary(0, false)

    /** Code propre au profil affiché ; null pour le retirer. Sans effet sur le profil principal. */
    fun setProfilePin(pin: String?) {}

    /** Passe au profil [id] : l'écran repart du profil choisi. */
    fun switchProfile(id: String) {}

    /** Ajoute un profil puis l'ouvre. [onRefused] est appelé si la limite est atteinte ou si le prénom est vide. */
    fun addProfile(name: String, ageGroup: AgeGroup, lastPeriodStart: LocalDate?, onRefused: () -> Unit = {}) {}
    fun renameProfile(id: String, name: String) {}

    /** Supprime le profil et son fichier de base. Sans effet sur le profil principal. */
    fun deleteProfile(id: String) {}

    /**
     * Lit un fichier d'import (Calendrier des règles Zip ou JSON, CSV Lunaison ou drip.) en mémoire sans rien écrire.
     * Il n'existe aucune action qui écrive un import sans passer par [planImport] puis [applyImport].
     */
    suspend fun previewFile(bytes: ByteArray, password: String? = null): ImportPreview =
        throw UnreadableImportException()

    /** Lit un export Clue en mémoire sans rien écrire (expérimental). */
    suspend fun previewClue(bytes: ByteArray, password: String? = null): ImportPreview =
        throw UnreadableImportException()

    /** Fusion prévue d'un aperçu avec les journées existantes, sans rien écrire. */
    suspend fun planImport(preview: ImportPreview): ImportPlan = ImportMerger.plan(preview, emptyList())

    /** Écrit la fusion confirmée (les journées déjà saisies sont conservées). Renvoie le nombre de journées écrites. */
    suspend fun applyImport(plan: ImportPlan): Int = 0
}

/**
 * Les actions réelles, toutes enregistrées localement, liées au profil [active].
 * Les réglages globaux (code PIN, thème, rappels) sont écrits dans la base principale, le reste dans celle du profil.
 */
class RepositoryActions(
    private val profiles: ProfileManager,
    private val active: ActiveProfile,
    private val scope: kotlinx.coroutines.CoroutineScope,
) : Actions {
    private val repository: LunaisonRepository get() = active.repository

    private val edits = repository.journalEdits()

    override suspend fun editDay(displayed: DayLog, transform: (DayLog) -> DayLog?): Boolean =
        scope.async { runCatchingCancellable { edits.apply(displayed.date, transform) }.getOrDefault(false) }.await()

    override fun save(log: DayLog) {
        scope.launch { repository.save(log) }
    }

    override suspend fun saveConfirmed(log: DayLog): Boolean =
        scope.async { runCatchingCancellable { repository.save(log) } }.await().isSuccess

    override fun updateSettings(transform: (AppSettings) -> AppSettings) {
        scope.launch { profiles.updateSettings(active, transform) }
    }

    /** Efface tout, tous profils compris. */
    override fun eraseAll() {
        scope.launch { profiles.eraseEverything() }
    }

    override suspend fun exportCsv(): String = repository.exportCsv()

    override suspend fun previewFile(bytes: ByteArray, password: String?): ImportPreview =
        withContext(Dispatchers.Default) { previewAuto(bytes, password) }
    override suspend fun previewClue(bytes: ByteArray, password: String?): ImportPreview = previewClueFile(bytes, password)
    override suspend fun planImport(preview: ImportPreview): ImportPlan = repository.planImport(preview)
    override suspend fun applyImport(plan: ImportPlan): Int = repository.applyImport(plan)

    /** La sauvegarde contient tous les profils. */
    override suspend fun fullBackupAllowed(): Boolean = withContext(Dispatchers.Default) {
        !profiles.hasProfilePin()
    }

    override suspend fun exportBackup(): String = profiles.exportBackupJson()
    override suspend fun exportIndividual(): String = profiles.exportIndividual(active)
    override suspend fun restoreIndividual(json: String, asNew: Boolean): BackupRestoreSummary =
        profiles.restoreIndividual(json, active, asNew)
    override suspend fun restoreBackup(json: String): BackupRestoreSummary = profiles.restoreBackupJson(json)

    override fun setProfilePin(pin: String?) {
        scope.launch(Dispatchers.Default) {
            profiles.setProfilePin(active, pin?.let { AppSettings.hashPin(it) })
        }
    }

    override fun switchProfile(id: String) {
        scope.launch { profiles.switchTo(id) }
    }

    override fun addProfile(name: String, ageGroup: AgeGroup, lastPeriodStart: LocalDate?, onRefused: () -> Unit) {
        scope.launch {
            val id = runCatchingCancellable { profiles.addProfile(name, ageGroup, lastPeriodStart) }.getOrNull()
            if (id == null) onRefused() else profiles.switchTo(id)
        }
    }

    override fun renameProfile(id: String, name: String) {
        scope.launch { profiles.renameProfile(id, name) }
    }

    override fun deleteProfile(id: String) {
        scope.launch { profiles.deleteProfile(id) }
    }
}

/**
 * Les actions du code PIN leurre : tout passe par le dépôt EN MÉMOIRE, jamais par le gestionnaire de profils
 * (aucune vraie base, aucun autre profil). « Tout effacer » n'efface donc que les données factices.
 */
private class DecoyActions(
    private val repository: LunaisonRepository,
    private val scope: kotlinx.coroutines.CoroutineScope,
) : Actions {
    override val isDecoy: Boolean get() = true

    // Une écriture qui arrive après la fermeture de la base en mémoire est ignorée, sans interrompre l'appli.
    private val edits = repository.journalEdits()

    override suspend fun editDay(displayed: DayLog, transform: (DayLog) -> DayLog?): Boolean =
        scope.async { runCatchingCancellable { edits.apply(displayed.date, transform) }.getOrDefault(false) }.await()

    override fun save(log: DayLog) {
        scope.launch { runCatchingCancellable { repository.save(log) } }
    }

    override suspend fun saveConfirmed(log: DayLog): Boolean =
        scope.async { runCatchingCancellable { repository.save(log) } }.await().isSuccess

    override fun updateSettings(transform: (AppSettings) -> AppSettings) {
        scope.launch { runCatchingCancellable { repository.updateSettings(transform) } }
    }

    override fun eraseAll() {
        scope.launch { runCatchingCancellable { repository.eraseAll() } }
    }

    override suspend fun exportCsv(): String = repository.exportCsv()
    override suspend fun exportBackup(): String = repository.exportBackupJson()
    override suspend fun restoreBackup(json: String): BackupRestoreSummary = repository.restoreBackupJson(json)
    override suspend fun previewFile(bytes: ByteArray, password: String?): ImportPreview =
        withContext(Dispatchers.Default) { previewAuto(bytes, password) }
    override suspend fun previewClue(bytes: ByteArray, password: String?): ImportPreview = previewClueFile(bytes, password)
    override suspend fun planImport(preview: ImportPreview): ImportPlan = repository.planImport(preview)
    override suspend fun applyImport(plan: ImportPlan): Int = repository.applyImport(plan)
}

private inline fun <T> runCatchingCancellable(block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Result.failure(e)
    }

/**
 * Enregistre [log] et attend la confirmation du stockage avant de fermer l'écran et d'afficher le message.
 * En cas d'échec, l'écran reste ouvert et le message d'erreur est affiché.
 */
internal suspend fun persistDayLogAndConfirm(
    log: DayLog,
    saveConfirmed: suspend (DayLog) -> Boolean,
    isSameRoute: () -> Boolean,
    onCloseScreen: () -> Unit,
    onShowMessage: suspend (String) -> Unit,
    savedMessage: String,
    clearedMessage: String,
    errorMessage: String,
    onWriteFinished: () -> Unit = {},
) {
    val saved = try {
        saveConfirmed(log)
    } finally {
        onWriteFinished()
    }
    if (saved) {
        if (isSameRoute()) onCloseScreen()
        val msg = if (log.isEmpty) clearedMessage else savedMessage
        onShowMessage(msg)
    } else {
        onShowMessage(errorMessage)
    }
}

@Composable
private fun MainScaffold(
    state: AppState,
    actions: Actions,
    versionName: String,
    onReplayWelcome: () -> Unit,
    onUnlocked: () -> Unit,
    link: String? = null,
    onLinkHandled: () -> Unit = {},
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val showBar = Tab.entries.any { it.route == route }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var medicationHighlighted by rememberSaveable { mutableStateOf(false) }
    var medicationDate by rememberSaveable { mutableStateOf<String?>(null) }
    // Lien de notification : la navigation n'est prête qu'une fois la première destination affichée.
    LaunchedEffect(link, route == null) {
        if (link == null || route == null) return@LaunchedEffect
        when {
            link == LINK_LOG -> navController.navigate("jour/${state.today}") { launchSingleTop = true }
            link == LINK_PERIOD -> navController.navigate("jour/${state.today}?debut=true") { launchSingleTop = true }
            isMedicationLink(link) -> {
                medicationHighlighted = true
                medicationDate = medicationLinkDate(link)?.toString()
                navController.openTab(Tab.HOME.route)
            }
        }
        onLinkHandled()
    }
    val savedMessage = tr("Journée enregistrée", "Day saved", pl = "Dzień zapisany", uk = "День збережено", es = "Día guardado", de = "Tag gespeichert")
    val clearedMessage = tr("Journée effacée", "Day cleared", pl = "Wyczyszczono dzień", uk = "День очищено", es = "Día borrado", de = "Tag gelöscht")
    val saveErrorMessage = tr(
        "Enregistrement impossible sur cet appareil",
        "Could not save on this device",
        pl = "Nie można zapisać na tym urządzeniu",
        uk = "Не вдалося зберегти на цьому пристрої",
        es = "No se pudo guardar en este dispositivo",
        de = "Speichern auf diesem Gerät fehlgeschlagen",
    )

    val openArticle: (String) -> Unit = { id ->
        if (state.settings.articleLastShown[id] != state.today) {
            actions.updateSettings { it.copy(articleLastShown = it.articleLastShown + (id to state.today)) }
        }
        navController.navigate("fiche/$id")
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(snackbar) { data ->
                SavedNoticeSnackbar(data.visuals.message)
            }
        },
        bottomBar = {
            if (showBar) {
                val navLabel = tr(
                    "Navigation principale",
                    "Main navigation",
                    pl = "Główna nawigacja",
                    uk = "Основна навігація",
                    es = "Navegación principal",
                    de = "Hauptnavigation",
                )
                BoxWithConstraints {
                    val largeText = LocalDensity.current.fontScale >= LARGE_FONT_SCALE
                    Column {
                        if (largeText) {
                            Tab.entries.firstOrNull { it.route == route }?.let { selected ->
                                HorizontalDivider()
                                Text(
                                    selected.label,
                                    modifier = Modifier.fillMaxWidth().clearAndSetSemantics { }.background(MaterialTheme.colorScheme.surface).padding(horizontal = 16.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.semantics { contentDescription = navLabel },
                        ) {
                            Tab.entries.forEach { tab ->
                                NavigationBarItem(
                                    selected = route == tab.route,
                                    onClick = { navController.openTab(tab.route) },
                                    icon = { Icon(tab.icon, contentDescription = if (largeText) tab.label else null) },
                                    label = if (largeText) null else ({ TabLabel(tab.label) }),
                                    alwaysShowLabel = !largeText,
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { padding ->
        val reduceMotion = LocalReduceMotion.current
        // Bord à bord : le Scaffold gère barres système ; imePadding ne retient que la part du clavier non déjà couverte.
        NavHost(
            navController,
            startDestination = Tab.HOME.route,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding).imePadding(),
            enterTransition = {
                if (reduceMotion) EnterTransition.None
                else fadeIn(tween(ENTER_MS, delayMillis = FADE_DELAY_MS)) + slideInHorizontally(tween(ENTER_MS)) { it / SLIDE_FRACTION }
            },
            exitTransition = {
                if (reduceMotion) ExitTransition.None
                else fadeOut(tween(EXIT_MS)) + slideOutHorizontally(tween(ENTER_MS)) { -it / SLIDE_FRACTION }
            },
            popEnterTransition = {
                if (reduceMotion) EnterTransition.None
                else fadeIn(tween(ENTER_MS, delayMillis = FADE_DELAY_MS)) + slideInHorizontally(tween(ENTER_MS)) { -it / SLIDE_FRACTION }
            },
            popExitTransition = {
                if (reduceMotion) ExitTransition.None
                else fadeOut(tween(EXIT_MS)) + slideOutHorizontally(tween(ENTER_MS)) { it / SLIDE_FRACTION }
            },
        ) {
            composable(Tab.HOME.route) {
                HomeScreen(
                    state = state,
                    actions = actions,
                    onLog = { date, periodStart -> navController.navigate("jour/$date?debut=$periodStart") },
                    onArticle = openArticle,
                    onShare = { navController.navigate("partage") },
                    onCalendar = { navController.openTab(Tab.CALENDAR.route) },
                    onInsights = { navController.navigate("cycles") },
                    onBreathe = { navController.navigate("respirer") },
                    onBackupSettings = { navController.openTab(Tab.SETTINGS.route) },
                    medicationReminderHighlighted = medicationHighlighted,
                    onMedicationReminderHandled = {
                        medicationHighlighted = false
                        medicationDate = null
                    },
                    medicationReminderDate = medicationDate?.let(LocalDate::parse),
                )
            }
            composable(Tab.CALENDAR.route) {
                CalendarScreen(
                    state = state,
                    onDay = { navController.navigate("jour/$it") },
                    onInsights = { navController.navigate("cycles") },
                    onHealthReport = { navController.navigate("bilan") },
                )
            }
            composable(Tab.LEARN.route) {
                LearnScreen(state = state, onArticle = openArticle, actions = actions, onBreathe = { navController.navigate("respirer") })
            }
            composable(Tab.SETTINGS.route) {
                SettingsScreen(
                    state = state,
                    actions = actions,
                    versionName = versionName,
                    onArticle = openArticle,
                    onReplayWelcome = onReplayWelcome,
                    onUnlocked = onUnlocked,
                )
            }
            composable(
                "jour/{date}?debut={debut}",
                arguments = listOf(navArgument("debut") { type = NavType.BoolType; defaultValue = false }),
            ) { entry ->
                val date = entry.arguments?.getString("date")?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: state.today
                var saving by remember(entry.id) { mutableStateOf(false) }
                LogScreen(
                    state = state,
                    initialDate = date,
                    periodStart = entry.arguments?.getBoolean("debut") == true,
                    onSave = { log ->
                        if (!saving) {
                            saving = true
                            scope.launch {
                                persistDayLogAndConfirm(
                                    log = log,
                                    saveConfirmed = actions::saveConfirmed,
                                    isSameRoute = { navController.currentBackStackEntry?.id == entry.id },
                                    onCloseScreen = { navController.popBackStack() },
                                    onShowMessage = { snackbar.showSnackbar(it) },
                                    savedMessage = savedMessage,
                                    clearedMessage = clearedMessage,
                                    errorMessage = saveErrorMessage,
                                    onWriteFinished = { saving = false },
                                )
                            }
                        }
                    },
                    onBack = { navController.popBackStack() },
                    onPersist = { log ->
                        scope.launch {
                            if (!actions.saveConfirmed(log)) {
                                snackbar.showSnackbar(saveErrorMessage)
                            }
                        }
                    },
                    onUpdateSettings = { transform -> actions.updateSettings(transform) },
                )
            }
            composable("fiche/{id}") { entry ->
                ArticleScreen(id = entry.arguments?.getString("id").orEmpty(), onBack = { navController.popBackStack() })
            }
            composable("cycles") {
                InsightsScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onArticle = openArticle,
                    onHealthReport = { navController.navigate("bilan") },
                )
            }
            composable("bilan") {
                HealthReportScreen(
                    state = state,
                    onSaveDraft = { draft -> actions.updateSettings { it.copy(consultation = draft) } },
                    onBack = { navController.popBackStack() },
                )
            }
            composable("respirer") {
                BreathingScreen(onBack = { navController.popBackStack() })
            }
            composable("partage") {
                ShareScreen(
                    state = state,
                    actions = actions,
                    onBack = { navController.popBackStack() },
                    onArticle = openArticle,
                )
            }
        }
    }
}

@Composable
private fun SavedNoticeSnackbar(message: String) {
    Surface(
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                Icons.Filled.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/** Transitions de navigation : fondu et glissement léger (un huitième de la largeur). */
private const val ENTER_MS = 300
private const val EXIT_MS = 150
private const val FADE_DELAY_MS = 60
private const val SLIDE_FRACTION = 8

private fun NavHostController.openTab(route: String) {
    navigate(route) {
        popUpTo(graph.startDestinationRoute ?: Tab.HOME.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
