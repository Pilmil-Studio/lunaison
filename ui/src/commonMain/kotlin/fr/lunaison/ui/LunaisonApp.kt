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
import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.data.ActiveProfile
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.data.BackupRestoreSummary
import fr.lunaison.core.data.LunaisonRepository
import fr.lunaison.core.data.ProfileManager
import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.designsystem.LunaColors
import fr.lunaison.core.model.Baseline
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.tr
import fr.lunaison.ui.backup.RestoreOffer
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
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

/**
 * Libellé d'onglet toujours sur une seule ligne : si le mot ne tient pas (écran étroit, grande taille de police),
 * la police rétrécit par paliers au lieu de renvoyer la dernière lettre à la ligne.
 */
@Composable
private fun TabLabel(text: String) {
    val base = MaterialTheme.typography.labelMedium
    var scale by remember(text) { mutableStateOf(1f) }
    Text(
        text,
        style = base.copy(fontSize = base.fontSize * scale),
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { if (it.hasVisualOverflow && scale > 0.7f) scale -= 0.05f },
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
    /** Profils de la base ouverte par le code leurre ; null si la plateforme ne la propose pas. */
    decoyProfiles: (() -> ProfileManager)? = null,
    /** Déverrouillage par empreinte ou visage ; null si la plateforme ne le propose pas. */
    biometric: BiometricUnlock? = null,
) {
    val discretion = remember(biometric, decoyProfiles) {
        DiscretionSupport(biometric = biometric, decoyAvailable = decoyProfiles != null)
    }
    CompositionLocalProvider(LocalDiscretion provides discretion) {
        // Les contraintes de la fenêtre sont transmises telles quelles aux écrans.
        Box(Modifier.fillMaxSize(), propagateMinConstraints = true) {
            LunaisonScreens(profiles, settings, versionName, link, onLinkHandled, decoyProfiles, biometric)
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

/** L'écran à afficher : rien tant que les réglages manquent, puis code PIN, puis les écrans du profil actif. */
@Composable
private fun LunaisonScreens(
    profiles: ProfileManager,
    /** Code PIN, thème et rappels sont des réglages globaux : ils vivent dans la base du profil principal. */
    mainSettings: AppSettings?,
    versionName: String,
    link: String?,
    onLinkHandled: () -> Unit,
    decoyProfiles: (() -> ProfileManager)?,
    biometric: BiometricUnlock?,
) {
    // Ouverte par le code leurre : tout l'écran lit et écrit dans la seconde base.
    var decoyMode by rememberSaveable { mutableStateOf(false) }
    val decoy = decoyProfiles?.takeIf { decoyMode && mainSettings?.pinHash != null }?.invoke()
    val shown = decoy ?: profiles
    val active by shown.active.collectAsStateWithLifecycle()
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
                decoyMode = false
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
            onUnlocked = {
                decoyMode = false
                unlockedGeneration = lockGeneration
            },
            decoyHash = currentMainSettings.decoyPinHash.takeIf { decoyProfiles != null },
            onDecoy = {
                val openDecoy = decoyProfiles ?: return@PinUnlockScreen
                scope.launch {
                    openDecoy().main.prepareAsDecoyOf(currentMainSettings)
                    decoyMode = true
                    unlockedGeneration = lockGeneration
                }
            },
            biometric = biometric?.takeIf { currentMainSettings.biometricUnlock && it.available },
        )
        return
    }

    // Changer de profil repart d'un écran neuf : plus aucun état (navigation, saisie) ne traîne d'un profil à l'autre.
    key(active.id) {
        ProfileContent(
            profiles = shown,
            isDecoy = decoy != null,
            // « Tout effacer » dans la vraie base efface aussi le leurre.
            alsoErase = if (decoy != null) null else decoyProfiles,
            active = active,
            scope = scope,
            versionName = versionName,
            link = link,
            onLinkHandled = onLinkHandled,
            onUnlocked = { unlockedGeneration = lockGeneration },
        )
    }
}

/** Les écrans du profil actif : accueil de bienvenue (profil principal seulement) ou application. */
@Composable
private fun ProfileContent(
    profiles: ProfileManager,
    isDecoy: Boolean,
    alsoErase: (() -> ProfileManager)?,
    active: ActiveProfile,
    scope: kotlinx.coroutines.CoroutineScope,
    versionName: String,
    link: String?,
    onLinkHandled: () -> Unit,
    onUnlocked: () -> Unit,
) {
    val repository = active.repository
    val logs by repository.logs.collectAsStateWithLifecycle(initialValue = null)
    val settings by remember(active.id) { profiles.settingsOf(active) }.collectAsStateWithLifecycle(initialValue = null)
    val profileList by profiles.profiles.collectAsStateWithLifecycle(initialValue = emptyList())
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
    val actions = remember(profiles, active.id) { RepositoryActions(profiles, active, scope, alsoErase) }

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
            value = if (firstLaunch) readRestoreOffer(platformContext) else null
        }
        fun finish(baseline: Baseline, log: Boolean) {
            if (log) localLink = LINK_LOG
            replayWelcome = false
            actions.updateSettings { it.copy(onboarded = true, baseline = baseline) }
        }
        OnboardingScreen(
            today = today,
            onFinish = { baseline -> finish(baseline, log = false) },
            onFinishAndLog = { baseline -> finish(baseline, log = true) },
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
        )
        return
    }

    val state = remember(currentLogs, currentSettings, today, profileList, active.id) {
        AppState.compute(currentLogs, currentSettings, today, profileList, active.id)
    }
    val nextPrediction = (state.cycle as? CycleState.Known)?.next
    // Les rappels ne concernent que le profil principal : un autre profil ne les replanifie jamais.
    // Le leurre ne planifie rien.
    if (active.isMain && !isDecoy) {
        LaunchedEffect(currentSettings.reminders, nextPrediction?.start) {
            syncReminders(currentSettings, nextPrediction)
        }
    }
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
    )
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
     * Lit un fichier d'import (Calendrier des règles Zip ou JSON, CSV Lunaison) en mémoire sans rien écrire.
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
    /** Autre base à effacer avec celle-ci (le leurre, quand on efface la vraie). */
    private val alsoErase: (() -> ProfileManager)? = null,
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
        scope.launch {
            profiles.eraseEverything()
            alsoErase?.invoke()?.eraseEverything()
        }
    }

    override suspend fun exportCsv(): String = repository.exportCsv()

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
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = { navController.openTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { TabLabel(tab.label) },
                            alwaysShowLabel = true,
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
                LearnScreen(state = state, onArticle = openArticle)
            }
            composable(Tab.SETTINGS.route) {
                SettingsScreen(
                    state = state,
                    actions = actions,
                    versionName = versionName,
                    onArticle = openArticle,
                    onHealthReport = { navController.navigate("bilan") },
                    onReplayWelcome = onReplayWelcome,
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
