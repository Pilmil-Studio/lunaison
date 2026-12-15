package fr.lunaison.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import fr.lunaison.core.data.ActiveProfile
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.data.BackupRestoreSummary
import fr.lunaison.core.data.DecoySession
import fr.lunaison.core.data.LunaisonRepository
import fr.lunaison.core.data.Profile
import fr.lunaison.core.data.ProfileManager
import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.designsystem.LunaColors
import fr.lunaison.core.designsystem.LunaisonTheme
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.tr
import fr.lunaison.ui.backup.RestoreOffer
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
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
    LEARN("comprendre", "Comprendre", "Learn", "Wiedza", "Довідник", "Aprender", "Wissen", Icons.Filled.Info),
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
    CompositionLocalProvider(LocalDiscretion provides discretion) {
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
    val veilAlpha by animateFloatAsState(if (ready) 0f else 1f, tween(durationMillis = 250), label = "startup-veil")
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
private var demoState by mutableStateOf<DecoyState?>(null)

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

/** Ferme la session de démonstration en mémoire et rend la main aux données précédentes. */
private fun releaseDemo(scope: kotlinx.coroutines.CoroutineScope) {
    val previous = demoState ?: return
    demoState = null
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
    val lifecycleOwner = LocalLifecycleOwner.current
    val pinActive = mainSettings?.pinHash != null
    DisposableEffect(lifecycleOwner, pinActive) {
        if (!pinActive) return@DisposableEffect onDispose {}
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                lockGeneration++
                releaseDecoy(scope)
                releaseDemo(scope)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val platformContext = rememberPlatformContext()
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
                    AppSettings.PinMatchResult.DECOY -> scope.launch {
                        val session = runCatching { profiles.openDecoy(LocalDate.now(), currentMainSettings) }.getOrNull()
                        if (session != null) {
                            releaseDecoy(scope)
                            decoyState = DecoyState(lockGeneration, session)
                            unlockedGeneration = lockGeneration
                        }
                    }
                    // Même effacement que « Tout effacer » des réglages, tous profils compris : l'appli redevient neuve.
                    AppSettings.PinMatchResult.WIPE -> {
                        RepositoryActions(profiles, active, scope).eraseAll()
                        onAllDataErased(platformContext)
                    }
                    AppSettings.PinMatchResult.INVALID -> Unit
                }
            },
        )
        return
    }

    val enterDemo: () -> Unit = {
        scope.launch {
            val session = runCatching { profiles.openDemo(LocalDate.now(), currentMainSettings) }.getOrNull()
            if (session != null) {
                releaseDemo(scope)
                demoState = DecoyState(lockGeneration, session)
            }
        }
    }

    // Avec le mode démo ou le code leurre, les écrans reposent sur le dépôt en mémoire : une seule personne, aucun autre profil.
    val demo = demoState?.takeIf { !pinActive || (unlocked && it.generation == lockGeneration) }
    val decoy = decoyState?.takeIf { unlocked && it.generation == lockGeneration }
    val shown = when {
        demo != null -> ActiveProfile(Profile.MAIN_ID, demo.session.repository)
        decoy != null -> ActiveProfile(Profile.MAIN_ID, decoy.session.repository)
        else -> active
    }
    val contentKey = when {
        demo != null -> "demo"
        decoy != null -> "decoy"
        else -> active.id
    }
    // Changer de profil ou entrer/sortir de la démo repart d'un écran neuf : aucun état ne traîne.
    key(contentKey) {
        ProfileContent(
            profiles = profiles,
            active = shown,
            decoy = decoy != null && demo == null,
            demo = demo != null,
            mainOnboarded = currentMainSettings.onboarded,
            scope = scope,
            versionName = versionName,
            link = link,
            onLinkHandled = onLinkHandled,
            onUnlocked = { unlockedGeneration = lockGeneration },
            onEnterDemo = enterDemo,
            onExitDemo = { releaseDemo(scope) },
        )
    }
}

/** Les écrans du profil actif : accueil de bienvenue (profil principal seulement) ou application. */
@Composable
private fun ProfileContent(
    profiles: ProfileManager,
    active: ActiveProfile,
    /** Vrai avec le code PIN leurre : [active] est alors le dépôt factice en mémoire, sans lien avec les profils. */
    decoy: Boolean,
    /** Vrai en mode « Données fictives » : toute l'appli tourne sur une base en mémoire avec bandeau de sortie. */
    demo: Boolean = false,
    mainOnboarded: Boolean = true,
    scope: kotlinx.coroutines.CoroutineScope,
    versionName: String,
    link: String?,
    onLinkHandled: () -> Unit,
    onUnlocked: () -> Unit,
    onEnterDemo: (() -> Unit)? = null,
    onExitDemo: () -> Unit = {},
) {
    val repository = active.repository
    val logs by repository.logs.collectAsStateWithLifecycle(initialValue = null)
    val settings by remember(active.id, decoy, demo) {
        if (decoy || demo) repository.settings else profiles.settingsOf(active)
    }.collectAsStateWithLifecycle(initialValue = null)
    // Le leurre et la démo ne montrent qu'une personne : pas de sélecteur ni de section de profils.
    val profileList by remember(decoy, demo) {
        if (decoy || demo) flowOf(emptyList<Profile>()) else profiles.profiles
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
    val actions = remember(profiles, active.id, decoy, demo) {
        when {
            demo -> DemoActions(repository, scope)
            decoy -> DecoyActions(repository, scope)
            else -> RepositoryActions(profiles, active, scope)
        }
    }

    val currentLogs = logs
    val currentSettings = settings
    if (currentLogs == null || currentSettings == null) {
        Box(Modifier.fillMaxSize())
        return
    }

    // Les profils supplémentaires sont créés déjà configurés : seul le profil principal passe par l'accueil.
    if (active.isMain && (OnboardingFlow.shouldShow(currentSettings.onboarded) || replayWelcome)) {
        val firstLaunch = !currentSettings.onboarded
        val platformContext = rememberPlatformContext()
        val restoreOffer by produceState<RestoreOffer?>(null, firstLaunch) {
            // Le leurre et la démo ne proposent jamais la restauration d'une vraie copie.
            value = if (firstLaunch && !decoy && !demo) readRestoreOffer(platformContext) else null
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
            onDemo = if (decoy || demo) null else onEnterDemo,
        )
        return
    }

    val state = remember(currentLogs, currentSettings, today, profileList, active.id) {
        AppState.compute(currentLogs, currentSettings, today, profileList, active.id)
    }
    // Les rappels ne concernent que le profil principal : ni un autre profil, ni le leurre, ni la démo.
    // Pause des prévisions (contraception en continu, grossesse, post-partum) : plus de rappel de règles prévues.
    if (active.isMain && !decoy && !demo) {
        val predictedPeriod = ReminderPlanner.periodToAnnounce(state.cycle, currentSettings.pausePredictions)
        LaunchedEffect(currentSettings.reminders, predictedPeriod?.start) {
            syncReminders(currentSettings, predictedPeriod)
        }
    }
    val scaffoldContent: @Composable () -> Unit = {
        MainScaffold(
            state,
            actions,
            versionName,
            onReplayWelcome = { replayWelcome = true },
            link = link ?: localLink,
            onLinkHandled = {
                localLink = null
                onLinkHandled()
            },
            demoBanner = if (demo) ({ DemoBanner(mainOnboarded = mainOnboarded, onExit = onExitDemo) }) else null,
            onEnterDemo = if (demo) null else onEnterDemo,
        )
    }
    if (demo) {
        LunaisonTheme(palette = currentSettings.themePalette.name) {
            scaffoldContent()
        }
    } else {
        scaffoldContent()
    }
}

const val LINK_LOG = "log"

/** Raccourci « Mes règles ont commencé » : ouvre la journée du jour avec le début des règles déjà coché. */
const val LINK_PERIOD = "regles"

/** Ce que les écrans peuvent faire. Une interface, pour afficher les écrans sans base de données dans les captures. */
interface Actions {
    fun save(log: DayLog)

    /** « Mes règles ont commencé » : un flux moyen par défaut, modifiable ensuite. */
    fun startPeriod(existing: DayLog) {
        save(existing.copy(flow = existing.flow?.takeIf { it.isBleeding } ?: Flow.MEDIUM))
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings)
    fun eraseAll()

    /** Vrai avec le code PIN leurre : données factices en mémoire, sans réglages de codes ni sauvegarde automatique. */
    val isDecoy: Boolean get() = false

    /** Vrai en mode « Données fictives » : session en mémoire isolée avec bandeau permanent de sortie. */
    val isDemo: Boolean get() = false
    suspend fun exportCsv(): String

    /** Document JSON de la sauvegarde complète (sans le code PIN). */
    suspend fun exportBackup(): String = ""

    /** Remplace toutes les données par celles du document ; lève [fr.lunaison.core.data.BackupFormatException] sans rien modifier s'il est refusé. */
    suspend fun restoreBackup(json: String): BackupRestoreSummary = BackupRestoreSummary(0, false)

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

    override fun save(log: DayLog) {
        scope.launch { repository.save(log) }
    }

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
    override suspend fun exportBackup(): String = profiles.exportBackupJson()
    override suspend fun restoreBackup(json: String): BackupRestoreSummary = profiles.restoreBackupJson(json)

    override fun switchProfile(id: String) {
        scope.launch { profiles.switchTo(id) }
    }

    override fun addProfile(name: String, ageGroup: AgeGroup, lastPeriodStart: LocalDate?, onRefused: () -> Unit) {
        scope.launch {
            val id = runCatching { profiles.addProfile(name, ageGroup, lastPeriodStart) }.getOrNull()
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
    override fun save(log: DayLog) {
        scope.launch { runCatching { repository.save(log) } }
    }

    override fun updateSettings(transform: (AppSettings) -> AppSettings) {
        scope.launch { runCatching { repository.updateSettings(transform) } }
    }

    override fun eraseAll() {
        scope.launch { runCatching { repository.eraseAll() } }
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

/**
 * Les actions du mode « Données fictives » : tout passe par le dépôt EN MÉMOIRE, jamais par le gestionnaire
 * de profils ni par le disque. Les réglages de verrouillage restent toujours désactivés.
 */
private class DemoActions(
    private val repository: LunaisonRepository,
    private val scope: kotlinx.coroutines.CoroutineScope,
) : Actions {
    override val isDemo: Boolean get() = true

    override fun save(log: DayLog) {
        scope.launch { runCatching { repository.save(log) } }
    }

    override fun updateSettings(transform: (AppSettings) -> AppSettings) {
        scope.launch {
            runCatching {
                repository.updateSettings { current ->
                    transform(current).copy(
                        pinHash = null,
                        decoyPinHash = null,
                        wipePinHash = null,
                        biometricUnlock = false,
                    )
                }
            }
        }
    }

    override fun eraseAll() {
        scope.launch { runCatching { repository.eraseAll() } }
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

@Composable
private fun MainScaffold(
    state: AppState,
    actions: Actions,
    versionName: String,
    onReplayWelcome: () -> Unit,
    link: String? = null,
    onLinkHandled: () -> Unit = {},
    demoBanner: (@Composable () -> Unit)? = null,
    onEnterDemo: (() -> Unit)? = null,
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val showBar = Tab.entries.any { it.route == route }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    // Lien de notification : la navigation n'est prête qu'une fois la première destination affichée.
    LaunchedEffect(link, route == null) {
        if (link == null || route == null) return@LaunchedEffect
        when (link) {
            LINK_LOG -> navController.navigate("jour/${state.today}") { launchSingleTop = true }
            LINK_PERIOD -> navController.navigate("jour/${state.today}?debut=true") { launchSingleTop = true }
        }
        onLinkHandled()
    }
    val savedMessage = tr("Journée enregistrée", "Day saved", pl = "Dzień zapisany", uk = "День збережено", es = "Día guardado", de = "Tag gespeichert")

    val openArticle: (String) -> Unit = { id ->
        if (state.settings.articleLastShown[id] != state.today) {
            actions.updateSettings { it.copy(articleLastShown = it.articleLastShown + (id to state.today)) }
        }
        navController.navigate("fiche/$id")
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { demoBanner?.invoke() },
        snackbarHost = { SnackbarHost(snackbar) },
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
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.semantics { contentDescription = navLabel },
                ) {
                    // La barre garde une hauteur fixe : à très grande police, deux lignes sous chaque icône seraient
                    // coupées. Seul l'onglet actif garde alors son libellé ; les autres gardent un nom pour les lecteurs d'écran.
                    val largeText = LocalDensity.current.fontScale >= LARGE_FONT_SCALE
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = { navController.openTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = if (largeText) tab.label else null) },
                            label = { TabLabel(tab.label) },
                            alwaysShowLabel = !largeText,
                        )
                    }
                }
            }
        },
    ) { padding ->
        // Bord à bord : le Scaffold gère barres système ; imePadding ne retient que la part du clavier non déjà couverte.
        NavHost(
            navController,
            startDestination = Tab.HOME.route,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding).imePadding(),
            enterTransition = { fadeIn(tween(ENTER_MS, delayMillis = FADE_DELAY_MS)) + slideInHorizontally(tween(ENTER_MS)) { it / SLIDE_FRACTION } },
            exitTransition = { fadeOut(tween(EXIT_MS)) + slideOutHorizontally(tween(ENTER_MS)) { -it / SLIDE_FRACTION } },
            popEnterTransition = { fadeIn(tween(ENTER_MS, delayMillis = FADE_DELAY_MS)) + slideInHorizontally(tween(ENTER_MS)) { -it / SLIDE_FRACTION } },
            popExitTransition = { fadeOut(tween(EXIT_MS)) + slideOutHorizontally(tween(ENTER_MS)) { it / SLIDE_FRACTION } },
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
                    onEnterDemo = onEnterDemo,
                )
            }
            composable(
                "jour/{date}?debut={debut}",
                arguments = listOf(navArgument("debut") { type = NavType.BoolType; defaultValue = false }),
            ) { entry ->
                val date = entry.arguments?.getString("date")?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: state.today
                LogScreen(
                    state = state,
                    initialDate = date,
                    periodStart = entry.arguments?.getBoolean("debut") == true,
                    onSave = { log ->
                        actions.save(log)
                        navController.popBackStack()
                        // Confirmation discrète : la saisie est bien prise en compte.
                        scope.launch { snackbar.showSnackbar(savedMessage) }
                    },
                    onBack = { navController.popBackStack() },
                    onPersist = { log -> actions.save(log) },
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
