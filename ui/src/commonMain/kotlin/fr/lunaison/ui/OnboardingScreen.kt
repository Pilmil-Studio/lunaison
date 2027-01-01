package fr.lunaison.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import fr.lunaison.core.cycle.TermConvention
import fr.lunaison.core.designsystem.LunaButton
import fr.lunaison.core.designsystem.LunaButtonStyle
import fr.lunaison.core.designsystem.LunaCard
import fr.lunaison.core.designsystem.SectionTitle
import fr.lunaison.core.designsystem.rememberHaptics
import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.Baseline
import fr.lunaison.core.model.PartnerSnapshot
import fr.lunaison.core.model.Situation
import fr.lunaison.core.model.ofEpochDay
import fr.lunaison.core.model.toEpochDay
import fr.lunaison.core.model.tr
import fr.lunaison.ui.backup.RestoreOffer
import fr.lunaison.ui.backup.RestoreReason
import kotlinx.datetime.LocalDate

/**
 * Accueil du premier lancement, en six écrans courts (voir [OnboardingFlow]) :
 * bienvenue et confidentialité, âge, situation, cycle habituel, verrouillage, rappels. Tout est facultatif sauf l'âge.
 *
 * @param current réglage déjà connu quand l'accueil est rouvert depuis les réglages (null au premier lancement).
 * @param hasHistory un historique existe déjà (import) : l'écran du cycle est sauté (comme pour une grossesse ou une contraception en continu).
 * @param actions donne accès à l'import dès l'accueil ; sans elles, le bouton d'import n'est pas affiché.
 * @param onClose rouvert depuis les réglages : ferme l'accueil sans rien changer (null au premier lancement).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    today: LocalDate,
    onFinish: (OnboardingResult) -> Unit,
    onFinishAsPartner: (PartnerSnapshot) -> Unit = {},
    onFinishAndLog: (OnboardingResult) -> Unit = onFinish,
    current: Baseline? = null,
    hasHistory: Boolean = false,
    pinEnabled: Boolean = false,
    onPinChosen: (String) -> Unit = {},
    actions: Actions? = null,
    onClose: (() -> Unit)? = null,
    /** Quelque chose à restaurer au premier lancement : copie retrouvée sur le téléphone, ou base venue d'un autre téléphone. */
    restoreOffer: RestoreOffer? = null,
    /** Écran de départ : toujours le premier, sauf pour les captures d'écran de la documentation. */
    startStep: OnboardingStep = OnboardingStep.WELCOME,
    onDemo: (() -> Unit)? = null,
    onQuickStart: (() -> Unit)? = null,
) {
    var stepIndex by rememberSaveable { mutableIntStateOf(startStep.ordinal) }
    val step = OnboardingStep.entries[stepIndex]
    var ageGroup by rememberSaveable { mutableStateOf(current?.ageGroup) }
    var lastStart by rememberSaveable { mutableStateOf<String?>(null) }
    var usualLength by rememberSaveable { mutableStateOf<Int?>(null) }
    var periodLength by rememberSaveable { mutableStateOf<Int?>(null) }
    // Situation choisie (nom de Situation) et dates qui l'accompagnent (jours depuis l'époque).
    var situationName by rememberSaveable { mutableStateOf<String?>(null) }
    var pregnancyLmpDay by rememberSaveable { mutableStateOf<Long?>(null) }
    var postpartumDay by rememberSaveable { mutableStateOf<Long?>(null) }
    var showPregnancyDate by rememberSaveable { mutableStateOf(false) }
    var showPostpartumDate by rememberSaveable { mutableStateOf(false) }
    var showPrivacyDetails by rememberSaveable { mutableStateOf(false) }
    var showExistingData by rememberSaveable { mutableStateOf(false) }
    var showPartnerScanner by rememberSaveable { mutableStateOf(false) }
    var showImport by rememberSaveable { mutableStateOf(false) }
    var importMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var showPinSetup by rememberSaveable { mutableStateOf(false) }
    var notificationsAsked by rememberSaveable { mutableStateOf(false) }
    val notifications = rememberNotificationAccess(onAnswered = { notificationsAsked = true })
    val notificationsOn = notifications.allowed

    val situation = Situation.fromName(situationName)
    fun baseline() = OnboardingFlow.finalBaseline(current ?: Baseline(AgeGroup.UNDER_18), ageGroup, lastStart?.let { LocalDate.parse(it) }, usualLength, periodLength)
    fun result() = OnboardingResult(
        baseline = baseline(),
        situation = situation ?: Situation.UNSPECIFIED.takeIf { current == null },
        pregnancyLmp = pregnancyLmpDay?.let { LocalDate.ofEpochDay(it) }.takeIf { situation == Situation.PREGNANT },
        postpartumSince = postpartumDay?.let { LocalDate.ofEpochDay(it) }.takeIf { situation == Situation.POSTPARTUM },
    )
    fun goNext(configure: Boolean = false) {
        OnboardingFlow.next(step, hasHistory, situation, configure)?.let { stepIndex = it.ordinal }
            ?: onFinish(result())
    }
    fun goBack() {
        val before = OnboardingFlow.previous(step, hasHistory, situation)
        if (before != null) stepIndex = before.ordinal else onClose?.invoke()
    }
    fun chooseSituation(chosen: Situation) {
        situationName = chosen.name
        if (chosen != Situation.PREGNANT) pregnancyLmpDay = null
        if (chosen != Situation.POSTPARTUM) postpartumDay = null
    }
    val back: (() -> Unit)? = if (step != OnboardingStep.WELCOME || onClose != null) ::goBack else null
    BackHandler(enabled = back != null) { goBack() }

    val skip = tr("Passer", "Skip", pl = "Pomiń", uk = "Пропустити", es = "Omitir", de = "Überspringen")
    val later = tr("Plus tard", "Later", pl = "Później", uk = "Пізніше", es = "Más tarde", de = "Später")
    val continueLabel = tr("Continuer", "Continue", pl = "Dalej", uk = "Продовжити", es = "Continuar", de = "Weiter")

    OnboardingPage(step) {
        when (step) {
            OnboardingStep.WELCOME -> {
                PageTitle(tr("Bienvenue dans Lunaison", "Welcome to Lunaison", pl = "Witaj w Lunaison", uk = "Ласкаво просимо до Lunaison", es = "Te damos la bienvenida a Lunaison", de = "Willkommen bei Lunaison"), onBack = back)
                Text(tr("Un journal pour suivre vos règles, vos symptômes et ce que vous souhaitez garder en mémoire.", "A diary for your periods, symptoms, and anything you want to remember.", pl = "Dziennik miesiączek, objawów i tego, co chcesz zapamiętać.", uk = "Щоденник для місячних, симптомів і всього, що ви хочете запам’ятати.", es = "Un diario para tus reglas, tus síntomas y lo que quieras recordar.", de = "Ein Tagebuch für deine Periode, deine Symptome und alles, was du festhalten möchtest."), style = MaterialTheme.typography.bodyLarge)
                // Une phrase, puis le détail à la demande : les trois puces d'avant se déplient sous « En savoir plus ».
                Text(
                    tr6(
                        "Vos données restent sur ce téléphone : pas de compte, pas de serveur.",
                        "Your data stays on this phone: no account, no server.",
                        "Twoje dane zostają w tym telefonie: bez konta, bez serwera.",
                        "Ваші дані залишаються на цьому телефоні: без облікового запису, без сервера.",
                        "Tus datos se quedan en este teléfono: sin cuenta, sin servidor.",
                        "Deine Daten bleiben auf diesem Handy: kein Konto, kein Server.",
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
                TextButton(onClick = { showPrivacyDetails = !showPrivacyDetails }) {
                    Text(
                        if (showPrivacyDetails) {
                            tr6("Moins de détails", "Fewer details", "Mniej szczegółów", "Менше подробиць", "Menos detalles", "Weniger Details")
                        } else {
                            tr6("En savoir plus", "Learn more", "Dowiedz się więcej", "Дізнатися більше", "Saber más", "Mehr erfahren")
                        },
                    )
                }
                if (showPrivacyDetails) {
                    LunaCard {
                        Text(tr("Vos données restent sur ce téléphone", "Your data stays on this phone", pl = "Twoje dane zostają w tym telefonie", uk = "Ваші дані залишаються на цьому телефоні", es = "Tus datos se quedan en este teléfono", de = "Deine Daten bleiben auf diesem Handy"), style = MaterialTheme.typography.titleMedium)
                        Bullet(tr("Pas de compte, pas de serveur, pas de publicité, pas de traceur. Lunaison n'a même pas accès à Internet.", "No account, no server, no ads, no trackers. Lunaison does not even have Internet access.", pl = "Bez konta, bez serwera, bez reklam, bez śledzenia. Lunaison nie ma nawet dostępu do Internetu.", uk = "Без облікового запису, без сервера, без реклами, без трекерів. Lunaison навіть не має доступу до Інтернету.", es = "Sin cuenta, sin servidor, sin anuncios, sin rastreadores. Lunaison ni siquiera tiene acceso a Internet.", de = "Kein Konto, kein Server, keine Werbung, keine Tracker. Lunaison hat nicht einmal Internetzugriff."))
                        Bullet(tr("Aucune sauvegarde dans le nuage, sauf si vous l'activez vous-même. Rien n'est partagé sans que vous l'ayez choisi.", "No cloud backup unless you turn it on yourself. Nothing is shared unless you chose it.", pl = "Bez kopii zapasowej w chmurze, dopóki jej nie włączysz. Nic nie jest udostępniane bez Twojego wyboru.", uk = "Жодних копій у хмарі, доки ви самі їх не ввімкнете. Нічого не передається без вашого вибору.", es = "Sin copia en la nube salvo que tú la actives. No se comparte nada sin que lo elijas.", de = "Keine Cloud-Sicherung, solange du sie nicht selbst einschaltest. Nichts wird geteilt, was du nicht selbst gewählt hast."))
                        Bullet(tr("Un code à 4 chiffres facultatif verrouille l'appli. Vous pouvez tout effacer en un geste.", "An optional 4-digit PIN locks the app. You can erase everything in one tap.", pl = "Opcjonalny 4-cyfrowy kod blokuje aplikację. Możesz wszystko usunąć jednym dotknięciem.", uk = "Необов'язковий 4-значний код блокує застосунок. Ви можете стерти все одним дотиком.", es = "Un código opcional de 4 dígitos bloquea la aplicación. Puedes borrarlo todo con un toque.", de = "Ein optionaler 4-stelliger Code sperrt die App. Du kannst alles mit einem Tippen löschen."))
                    }
                }
                // Visible sans dépliage, en petit : jamais cachée derrière « En savoir plus ».
                Muted(tr("Lunaison est un outil de suivi : ses prévisions sont des estimations. Ce n'est ni un dispositif médical ni une méthode de contraception.", "Lunaison is a tracking tool: its predictions are estimates. It is neither a medical device nor a method of contraception.", pl = "Lunaison to narzędzie do śledzenia cyklu: jego prognozy to szacunki. Nie jest wyrobem medycznym ani metodą antykoncepcji.", uk = "Lunaison є інструментом для відстеження: його прогнози є оцінками. Це не медичний виріб і не метод контрацепції.", es = "Lunaison es una herramienta de seguimiento: sus previsiones son estimaciones. No es un dispositivo médico ni un método anticonceptivo.", de = "Lunaison ist ein Werkzeug zum Begleiten des Zyklus: Die Vorhersagen sind Schätzungen. Es ist weder ein Medizinprodukt noch eine Verhütungsmethode."))
                if (hasHistory) {
                    Muted(tr("Un historique est déjà présent : Lunaison l'utilisera pour ses estimations.", "A history is already here: Lunaison will use it for its estimates.", pl = "Historia jest już zapisana: Lunaison użyje jej do szacunków.", uk = "Історія вже є: Lunaison використає її для оцінок.", es = "Ya hay un historial: Lunaison lo usará para sus estimaciones.", de = "Ein Verlauf ist schon vorhanden: Lunaison nutzt ihn für die Schätzungen."))
                }
                importMessage?.let { Muted(it) }
                val canRestore = actions != null && encryptedBackupAvailable && onClose == null
                if (canRestore && restoreOffer != null) {
                    LunaCard { Text(restoreExplanation(restoreOffer.reason), style = MaterialTheme.typography.bodyMedium) }
                }
                // Une sauvegarde retrouvée sur le téléphone reste proposée d'emblée, avant la question.
                val found = restoreOffer?.file
                if (canRestore && actions != null && found != null) {
                    RestoreBackupButton(
                        label = tr(
                            "Restaurer la sauvegarde retrouvée",
                            "Restore the backup found",
                            pl = "Przywróć znalezioną kopię",
                            uk = "Відновити знайдену копію",
                            es = "Restaurar la copia encontrada",
                            de = "Gefundene Sicherung wiederherstellen",
                        ),
                        onRestore = { actions.restoreBackup(it) },
                        onResult = { importMessage = it },
                        preselected = found,
                        replacesData = false,
                        primary = true,
                    )
                }

                SectionTitle(tr("Quel âge avez-vous ?", "How old are you?", pl = "Ile masz lat?", uk = "Скільки вам років?", es = "¿Cuántos años tienes?", de = "Wie alt bist du?"))
                Text(
                    tr("Les repères d'un cycle normal ne sont pas les mêmes les premières années après les premières règles. Votre réponse reste sur ce téléphone.", "What counts as a normal cycle is different in the first years after your first period. Your answer stays on this phone.", pl = "To, co uznaje się za normalny cykl, wygląda inaczej w pierwszych latach po pierwszej miesiączce. Twoja odpowiedź zostaje w tym telefonie.", uk = "Те, що вважається нормальним циклом, відрізняється в перші роки після першої менструації. Ваша відповідь залишається на цьому телефоні.", es = "Lo que se considera un ciclo normal es distinto en los primeros años tras la primera regla. Tu respuesta se queda en este teléfono.", de = "Was als normaler Zyklus gilt, ist in den ersten Jahren nach der ersten Periode anders. Deine Antwort bleibt auf diesem Handy."),
                    style = MaterialTheme.typography.bodyLarge,
                )
                LunaButton(tr("Moins de 18 ans", "Under 18", pl = "Poniżej 18 lat", uk = "До 18 років", es = "Menos de 18 años", de = "Unter 18"), onClick = {
                    ageGroup = AgeGroup.UNDER_18
                    // Grossesse et post-partum ne sont pas proposés avant 18 ans à l'accueil : une réponse déjà donnée est oubliée.
                    val kept = situation?.takeIf { it in onboardingSituations(AgeGroup.UNDER_18) }
                    if (kept == null) {
                        situationName = null
                        pregnancyLmpDay = null
                        postpartumDay = null
                    }
                    goNext()
                }, style = LunaButtonStyle.Outlined)
                LunaButton(tr("18 ans ou plus", "18 or over", pl = "18 lat lub więcej", uk = "18 років або більше", es = "18 años o más", de = "18 oder älter"), onClick = { ageGroup = AgeGroup.ADULT; goNext() }, style = LunaButtonStyle.Outlined)
                if (OnboardingFlow.canSkip(step, ageAnswered = ageGroup != null)) {
                    LunaButton(skip, onClick = { goNext() }, style = LunaButtonStyle.Quiet)
                }
                SectionTitle(tr6("Que voulez-vous faire ?", "What would you like to do?", "Co chcesz zrobić?", "Що ви хочете зробити?", "¿Qué quieres hacer?", "Was möchtest du tun?"))
                if (onQuickStart != null && !hasHistory && restoreOffer == null) {
                    LunaButton(
                        tr6("Noter ma journée sans configuration", "Log today without setup", "Zapisz dzień bez konfiguracji", "Записати день без налаштування", "Registrar hoy sin configurar", "Heute ohne Einrichtung eintragen"),
                        onClick = onQuickStart,
                        style = LunaButtonStyle.Outlined,
                    )
                    Muted(tr6(
                        "Sans âge indiqué, les réglages pour les moins de 18 ans s’appliquent. Vous pouvez les modifier dans Ma situation.",
                        "Until you enter your age, under-18 settings apply. Change them in My situation.",
                        "Bez podania wieku obowiązują ustawienia dla osób poniżej 18 lat. Zmienisz je w sekcji Moja sytuacja.",
                        "Без віку діють налаштування для осіб до 18 років. Їх можна змінити в розділі Моя ситуація.",
                        "Sin edad se aplican los ajustes para menores de 18 años. Puedes cambiarlos en Mi situación.",
                        "Ohne Altersangabe gelten die Einstellungen für unter 18-Jährige. Ändere sie unter Meine Situation.",
                    ))
                }
                if (onDemo != null) LunaButton(demoLauncherLabel(), onClick = onDemo, style = LunaButtonStyle.Outlined)
                // « J'ai déjà des données » regroupe l'import depuis une autre appli et la restauration d'une sauvegarde Lunaison.
                val canImport = actions != null && importAvailable
                if (canImport || canRestore) {
                    LunaButton(
                        tr6("J'ai déjà des données", "I already have data", "Mam już dane", "Маю дані", "Ya tengo datos", "Ich habe schon Daten"),
                        onClick = { showExistingData = !showExistingData },
                        style = LunaButtonStyle.Outlined,
                    )
                    if (showExistingData) {
                        LunaCard {
                            if (canImport) {
                                LunaButton(
                                    tr6("Importer depuis une autre appli", "Import from another app", "Importuj z innej aplikacji", "Імпортувати з іншого застосунку", "Importar desde otra aplicación", "Aus einer anderen App importieren"),
                                    onClick = { showImport = true },
                                    style = LunaButtonStyle.Outlined,
                                )
                            }
                            if (canRestore && actions != null) {
                                RestoreBackupButton(
                                    label = if (found != null) {
                                        tr("Restaurer un autre fichier", "Restore another file", pl = "Przywróć z innego pliku", uk = "Відновити з іншого файлу", es = "Restaurar otro archivo", de = "Andere Datei wiederherstellen")
                                    } else {
                                        tr("Restaurer une sauvegarde", "Restore a backup", pl = "Przywróć kopię zapasową", uk = "Відновити резервну копію", es = "Restaurar una copia", de = "Sicherung wiederherstellen")
                                    },
                                    onRestore = { actions.restoreBackup(it) },
                                    onResult = { importMessage = it },
                                    replacesData = false,
                                )
                                RestoreBackupButton(
                                    label = tr6(
                                        "Restaurer une copie individuelle dans le profil principal",
                                        "Restore an individual backup to the main profile",
                                        "Przywróć kopię indywidualną w profilu głównym",
                                        "Відновити окрему копію в основному профілі",
                                        "Restaurar una copia individual en el perfil principal",
                                        "Einzelkopie im Hauptprofil wiederherstellen",
                                    ),
                                    onRestore = { actions.restoreIndividual(it, asNew = false) },
                                    onResult = { importMessage = it },
                                    replacesData = hasHistory,
                                )
                            }
                        }
                    }
                }
                LunaButton(
                    tr(
                        "Je suis partenaire",
                        "I am a partner",
                        pl = "Wspieram bliską osobę",
                        uk = "Підтримую близьку людину",
                        es = "Soy pareja",
                        de = "Ich begleite eine nahestehende Person",
                    ),
                    onClick = { showPartnerScanner = true },
                    style = LunaButtonStyle.Outlined,
                )
                if (showPartnerScanner) {
                    QrScannerDialog(
                        onScanned = { scanned ->
                            showPartnerScanner = false
                            onFinishAsPartner(scanned)
                        },
                        onDismiss = { showPartnerScanner = false },
                    )
                }
                if (actions != null) {
                    ImportDialogs(
                        showSource = showImport,
                        onDismiss = { showImport = false },
                        actions = actions,
                        onResult = { importMessage = it },
                    )
                }
            }
            OnboardingStep.SITUATION -> {
                PageTitle(tr6("Votre situation", "Your situation", "Twoja sytuacja", "Ваша ситуація", "Tu situación", "Deine Situation"), onBack = back)
                Text(
                    tr6(
                        "Facultatif. Cela adapte les prévisions et ce que Lunaison affiche. Vous pourrez le changer dans les réglages.",
                        "Optional. It adapts the predictions and what Lunaison shows. You can change it in the settings.",
                        "Opcjonalne. Dostosowuje prognozy i to, co pokazuje Lunaison. Możesz to zmienić w ustawieniach.",
                        "Необов'язково. Це підлаштовує прогнози та те, що показує Lunaison. Це можна змінити в налаштуваннях.",
                        "Opcional. Adapta las previsiones y lo que muestra Lunaison. Puedes cambiarlo en los ajustes.",
                        "Optional. Das passt die Vorhersagen und die Anzeige von Lunaison an. Du kannst es in den Einstellungen ändern.",
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                )
                if (ageGroup == AgeGroup.UNDER_18) {
                    // Même plage que le moteur pour les moins de 18 ans (CycleConfig.normalCycleRange).
                    LunaCard { Text(underEighteenReassurance(), style = MaterialTheme.typography.bodyMedium) }
                }
                onboardingSituations(ageGroup).forEach { option ->
                    LunaButton(
                        option.label,
                        onClick = {
                            when (option) {
                                // Ces deux situations demandent une date, comme sur l'accueil et dans les réglages.
                                Situation.PREGNANT -> showPregnancyDate = true
                                Situation.POSTPARTUM -> showPostpartumDate = true
                                else -> chooseSituation(option)
                            }
                        },
                        style = if (option == situation) LunaButtonStyle.Accent else LunaButtonStyle.Outlined,
                    )
                }
                LunaButton(
                    tr6("Terminer", "Finish", "Zakończ", "Завершити", "Terminar", "Fertig"),
                    onClick = { goNext() },
                    icon = Icons.Filled.Check,
                )
                LunaButton(
                    tr6("Personnaliser", "Customize", "Dostosuj", "Налаштувати", "Personalizar", "Anpassen"),
                    onClick = { goNext(configure = true) },
                    style = LunaButtonStyle.Outlined,
                )
                Muted(
                    tr6(
                        "Verrouillage et rappels facultatifs.",
                        "Optional lock and reminders.",
                        "Opcjonalna blokada i przypomnienia.",
                        "Блокування та нагадування за бажанням.",
                        "Bloqueo y recordatorios opcionales.",
                        "Optionale Sperre und Erinnerungen.",
                    ),
                )
                if (showPregnancyDate) {
                    PregnancyDateDialog(
                        today = today,
                        convention = TermConvention.forCurrentLanguage(),
                        current = null,
                        onConfirm = { lmp ->
                            showPregnancyDate = false
                            pregnancyLmpDay = lmp.toEpochDay()
                            chooseSituation(Situation.PREGNANT)
                        },
                        onDismiss = { showPregnancyDate = false },
                    )
                }
                if (showPostpartumDate) {
                    PregnancyEndDateDialog(
                        today = today,
                        lmp = null,
                        initial = today,
                        title = postpartumDateTitle(),
                        message = postpartumDateMessage(),
                        onConfirm = { since ->
                            showPostpartumDate = false
                            postpartumDay = since.toEpochDay()
                            chooseSituation(Situation.POSTPARTUM)
                        },
                        onDismiss = { showPostpartumDate = false },
                    )
                }
            }
            OnboardingStep.CYCLE -> {
                PageTitle(tr("Votre cycle habituel", "Your usual cycle", pl = "Twój zwykły cykl", uk = "Ваш звичайний цикл", es = "Tu ciclo habitual", de = "Dein üblicher Zyklus"), onBack = back)
                Text(
                    tr("Tout est facultatif. Une date approximative suffit. Lunaison apprendra de vos cycles.", "Everything is optional. An approximate date is enough. Lunaison will learn from your cycles.", pl = "Wszystko jest opcjonalne. Wystarczy przybliżona data. Lunaison nauczy się z Twoich cykli.", uk = "Усе необов'язково. Достатньо приблизної дати. Lunaison навчиться з ваших циклів.", es = "Todo es opcional. Basta con una fecha aproximada. Lunaison aprenderá de tus ciclos.", de = "Alles ist freiwillig. Ein ungefähres Datum reicht. Lunaison lernt aus deinen Zyklen."),
                    style = MaterialTheme.typography.bodyLarge,
                )
                SectionTitle(tr("Début de vos dernières règles", "Start of your last period", pl = "Początek ostatniej miesiączki", uk = "Початок останніх місячних", es = "Inicio de tu última regla", de = "Beginn deiner letzten Periode"))
                val pickerState = rememberDatePickerState(
                    initialSelectedDateMillis = lastStart?.let { LocalDate.parse(it).toUtcMillis() },
                    selectableDates = remember(today) {
                        object : SelectableDates {
                            override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                                OnboardingFlow.isSelectableLastPeriod(localDateFromUtcMillis(utcTimeMillis), today)
                        }
                    },
                )
                var showDatePicker by remember { mutableStateOf(false) }
                var dateBeforeOpen by remember { mutableStateOf<Long?>(null) }
                val selected = pickerState.selectedDateMillis?.let { localDateFromUtcMillis(it) }
                LunaButton(
                    if (selected != null) {
                        tr("Modifier la date", "Change date", pl = "Zmień datę", uk = "Змінити дату", es = "Cambiar fecha", de = "Datum ändern")
                    } else {
                        tr("Choisir une date", "Choose a date", pl = "Wybierz datę", uk = "Обрати дату", es = "Elegir una fecha", de = "Datum wählen")
                    },
                    onClick = {
                        dateBeforeOpen = pickerState.selectedDateMillis
                        showDatePicker = true
                    },
                    style = LunaButtonStyle.Outlined,
                )
                if (showDatePicker) {
                    val cancelPicker = {
                        pickerState.selectedDateMillis = dateBeforeOpen
                        showDatePicker = false
                    }
                    DatePickerDialog(
                        onDismissRequest = cancelPicker,
                        confirmButton = {
                            TextButton(onClick = { showDatePicker = false }) {
                                Text("OK")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = cancelPicker) {
                                Text(tr("Annuler", "Cancel", pl = "Anuluj", uk = "Скасувати", es = "Cancelar", de = "Abbrechen"))
                            }
                        },
                    ) {
                        DatePicker(state = pickerState, showModeToggle = true)
                    }
                }
                if (selected != null) {
                    Text(tr("Le ${Format.dayMonth(selected)}", "${Format.dayMonth(selected)}", pl = "${Format.dayMonth(selected)}", uk = "${Format.dayMonth(selected)}", es = "El ${Format.dayMonth(selected)}", de = "Am ${Format.dayMonth(selected)}"), style = MaterialTheme.typography.titleMedium)
                    LunaButton(tr("Je ne sais plus", "I don't remember", pl = "Nie pamiętam", uk = "Не пам’ятаю", es = "No me acuerdo", de = "Weiß ich nicht mehr"), onClick = { pickerState.selectedDateMillis = null }, style = LunaButtonStyle.Quiet)
                } else {
                    Muted(tr("Sans date, Lunaison commencera ses estimations à votre première règle notée.", "Without a date, Lunaison will start estimating from the first period you log.", pl = "Bez daty Lunaison zacznie szacować od pierwszej zanotowanej miesiączki.", uk = "Без дати Lunaison почне оцінювати з першої записаної менструації.", es = "Sin fecha, Lunaison empezará a estimar con la primera regla que anotes.", de = "Ohne Datum beginnt Lunaison mit den Schätzungen ab der ersten eingetragenen Periode."))
                    // Même effet que « Passer » : l'étape est quittée sans date, rien n'est enregistré.
                    LunaButton(
                        tr("Je ne m'en souviens pas", "I don't remember", pl = "Nie pamiętam", uk = "Я не пам'ятаю", es = "No me acuerdo", de = "Ich erinnere mich nicht"),
                        onClick = { goNext() },
                        style = LunaButtonStyle.Outlined,
                    )
                }

                SectionTitle(tr("Durée habituelle du cycle", "Usual cycle length", pl = "Zwykła długość cyklu", uk = "Звичайна тривалість циклу", es = "Duración habitual del ciclo", de = "Übliche Zykluslänge"))
                Muted(tr("Du début d'une règle au début de la suivante.", "From the start of one period to the start of the next.", pl = "Od początku jednej miesiączki do początku następnej.", uk = "Від початку одних місячних до початку наступних.", es = "Del inicio de una regla al inicio de la siguiente.", de = "Vom Beginn einer Periode bis zum Beginn der nächsten."))
                val cycleValue = usualLength ?: OnboardingFlow.DEFAULT_CYCLE_LENGTH
                Stepper(
                    label = if (usualLength != null) {
                        tr("$cycleValue jours", "$cycleValue days", pl = "$cycleValue dni", uk = "$cycleValue днів", es = "$cycleValue días", de = "$cycleValue Tage")
                    } else {
                        tr("$cycleValue jours (par défaut)", "$cycleValue days (default)", pl = "$cycleValue dni (domyślnie)", uk = "$cycleValue днів (за замовчуванням)", es = "$cycleValue días (por defecto)", de = "$cycleValue Tage (Standard)")
                    },
                    onMinus = { usualLength = OnboardingFlow.clampCycleLength(cycleValue - 1) },
                    onPlus = { usualLength = OnboardingFlow.clampCycleLength(cycleValue + 1) },
                    what = tr("durée du cycle", "cycle length", pl = "długość cyklu", uk = "тривалість циклу", es = "duración del ciclo", de = "Zykluslänge"),
                )
                if (usualLength != null) {
                    LunaButton(tr("Je ne sais pas", "I don't know", pl = "Nie wiem", uk = "Не знаю", es = "No lo sé", de = "Weiß ich nicht"), onClick = { usualLength = null }, style = LunaButtonStyle.Quiet)
                } else {
                    Muted(tr("Sans réponse, Lunaison part de ${OnboardingFlow.DEFAULT_CYCLE_LENGTH} jours puis apprend de vos cycles.", "Without an answer, Lunaison starts from ${OnboardingFlow.DEFAULT_CYCLE_LENGTH} days then learns from your cycles.", pl = "Bez odpowiedzi Lunaison zaczyna od ${OnboardingFlow.DEFAULT_CYCLE_LENGTH} dni, a potem uczy się z Twoich cykli.", uk = "Без відповіді Lunaison починає з ${OnboardingFlow.DEFAULT_CYCLE_LENGTH} днів, а потім навчається з ваших циклів.", es = "Sin respuesta, Lunaison parte de ${OnboardingFlow.DEFAULT_CYCLE_LENGTH} días y luego aprende de tus ciclos.", de = "Ohne Antwort startet Lunaison mit ${OnboardingFlow.DEFAULT_CYCLE_LENGTH} Tagen und lernt dann aus deinen Zyklen."))
                }

                SectionTitle(tr("Durée habituelle des règles", "Usual period length", pl = "Zwykła długość miesiączki", uk = "Звичайна тривалість місячних", es = "Duración habitual de la regla", de = "Übliche Periodendauer"))
                val periodValue = periodLength ?: OnboardingFlow.DEFAULT_PERIOD_LENGTH
                Stepper(
                    label = if (periodLength != null) {
                        tr("$periodValue jours", "$periodValue days", pl = "$periodValue dni", uk = "$periodValue днів", es = "$periodValue días", de = "$periodValue Tage")
                    } else {
                        tr("$periodValue jours (par défaut)", "$periodValue days (default)", pl = "$periodValue dni (domyślnie)", uk = "$periodValue днів (за замовчуванням)", es = "$periodValue días (por defecto)", de = "$periodValue Tage (Standard)")
                    },
                    onMinus = { periodLength = OnboardingFlow.clampPeriodLength(periodValue - 1) },
                    onPlus = { periodLength = OnboardingFlow.clampPeriodLength(periodValue + 1) },
                    what = tr("durée des règles", "period length", pl = "długość miesiączki", uk = "тривалість місячних", es = "duración de la regla", de = "Periodendauer"),
                )
                if (periodLength != null) {
                    LunaButton(tr("Je ne sais pas", "I don't know", pl = "Nie wiem", uk = "Не знаю", es = "No lo sé", de = "Weiß ich nicht"), onClick = { periodLength = null }, style = LunaButtonStyle.Quiet)
                } else {
                    Muted(tr("Sans réponse, Lunaison part de ${OnboardingFlow.DEFAULT_PERIOD_LENGTH} jours puis s'ajuste d'après vos règles.", "Without an answer, Lunaison starts from ${OnboardingFlow.DEFAULT_PERIOD_LENGTH} days then adjusts to your periods.", pl = "Bez odpowiedzi Lunaison zaczyna od ${OnboardingFlow.DEFAULT_PERIOD_LENGTH} dni, a potem dopasowuje się do Twoich miesiączek.", uk = "Без відповіді Lunaison починає з ${OnboardingFlow.DEFAULT_PERIOD_LENGTH} днів, а потім підлаштовується під ваші місячні.", es = "Sin respuesta, Lunaison parte de ${OnboardingFlow.DEFAULT_PERIOD_LENGTH} días y luego se ajusta a tus reglas.", de = "Ohne Antwort startet Lunaison mit ${OnboardingFlow.DEFAULT_PERIOD_LENGTH} Tagen und passt sich dann deinen Perioden an."))
                }

                LunaButton(
                    continueLabel,
                    onClick = {
                        lastStart = selected?.toString()
                        goNext()
                    },
                    icon = Icons.Filled.Check,
                )
                LunaButton(skip, onClick = { goNext() }, style = LunaButtonStyle.Quiet)
            }
            OnboardingStep.LOCK -> {
                PageTitle(tr("Verrouiller l'appli ?", "Lock the app?", pl = "Zablokować aplikację?", uk = "Заблокувати застосунок?", es = "¿Bloquear la aplicación?", de = "App sperren?"), onBack = back)
                Text(
                    tr("Facultatif. Un code à 4 chiffres est demandé à l'ouverture et l'aperçu est masqué dans les applications récentes. Vous pourrez le changer dans les réglages.", "Optional. A 4-digit PIN is asked when you open the app, and the preview is hidden in recent apps. You can change it in the settings.", pl = "Opcjonalne. Przy otwieraniu aplikacji wymagany jest 4-cyfrowy kod, a podgląd w ostatnio używanych aplikacjach jest ukryty. Możesz to zmienić w ustawieniach.", uk = "Необов'язково. Під час відкриття застосунку запитується 4-значний код, а попередній перегляд у нещодавніх застосунках приховано. Це можна змінити в налаштуваннях.", es = "Opcional. Se pide un código de 4 dígitos al abrir la aplicación y se oculta la vista previa en las aplicaciones recientes. Puedes cambiarlo en los ajustes.", de = "Optional. Beim Öffnen der App wird ein 4-stelliger Code abgefragt, und die Vorschau in den zuletzt verwendeten Apps wird ausgeblendet. Du kannst das in den Einstellungen ändern."),
                    style = MaterialTheme.typography.bodyLarge,
                )
                if (pinEnabled) {
                    LunaCard {
                        Bullet(tr("Le verrouillage par code est activé.", "The PIN lock is on.", pl = "Blokada kodem jest włączona.", uk = "Блокування кодом увімкнено.", es = "El bloqueo por código está activado.", de = "Die Codesperre ist aktiviert."))
                    }
                    LunaButton(continueLabel, onClick = { goNext() }, icon = Icons.Filled.Check)
                } else {
                    LunaButton(tr("Choisir un code", "Choose a PIN", pl = "Wybierz kod", uk = "Обрати код", es = "Elegir un código", de = "Code wählen"), onClick = { showPinSetup = true })
                    LunaButton(later, onClick = { goNext() }, style = LunaButtonStyle.Quiet)
                }
                if (showPinSetup) {
                    PinSetupDialog(
                        onSavePin = { pin ->
                            showPinSetup = false
                            onPinChosen(pin)
                        },
                        onDismiss = { showPinSetup = false },
                    )
                }
            }
            OnboardingStep.REMINDERS -> {
                PageTitle(tr("Les rappels", "Reminders", pl = "Przypomnienia", uk = "Нагадування", es = "Recordatorios", de = "Erinnerungen"), onBack = back)
                Text(
                    tr("Lunaison peut vous prévenir deux jours avant vos prochaines règles. Elle peut aussi vous rappeler de noter vos journées. Les notifications restent discrètes sur l'écran verrouillé.", "Lunaison can let you know two days before your next period. It can also remind you to log your days. Notifications stay discreet on the lock screen.", pl = "Lunaison może dać Ci znać dwa dni przed kolejną miesiączką. Może też przypominać o notowaniu dni. Powiadomienia są dyskretne na ekranie blokady.", uk = "Lunaison може попередити вас за два дні до наступних місячних. Також може нагадувати записувати дні. На заблокованому екрані сповіщення залишаються непомітними.", es = "Lunaison puede avisarte dos días antes de tu próxima regla. También puede recordarte que anotes tus días. Las notificaciones son discretas en la pantalla de bloqueo.", de = "Lunaison kann dich zwei Tage vor deiner nächsten Periode benachrichtigen. Es kann dich auch erinnern, deine Tage einzutragen. Auf dem Sperrbildschirm bleiben die Benachrichtigungen diskret."),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Muted(tr("Un rappel de prise (pilule, traitement) se règle dans les réglages. Vous pourrez tout changer plus tard.", "A reminder to take a pill or treatment can be set in the settings. You can change everything later.", pl = "Przypomnienie o tabletce lub leczeniu ustawisz w ustawieniach. Wszystko możesz zmienić później.", uk = "Нагадування про таблетку чи лікування налаштовується в налаштуваннях. Усе можна змінити пізніше.", es = "El recordatorio de la píldora o del tratamiento se configura en los ajustes. Puedes cambiarlo todo más tarde.", de = "Die Erinnerung an Pille oder Behandlung stellst du in den Einstellungen ein. Du kannst alles später ändern."))
                val finishButtons: @Composable () -> Unit = {
                    LunaButton(
                        tr("Découvrir l'accueil", "Go to the home screen", pl = "Przejdź do ekranu głównego", uk = "Перейти на головний екран", es = "Ir a la pantalla de inicio", de = "Zum Startbildschirm"),
                        onClick = { onFinish(result()) },
                        icon = Icons.Filled.Check,
                    )
                    LunaButton(
                        tr("Noter ma journée maintenant", "Log my day now", pl = "Zanotuj mój dzień teraz", uk = "Записати мій день зараз", es = "Anotar mi día ahora", de = "Meinen Tag jetzt eintragen"),
                        onClick = { onFinishAndLog(result()) },
                        style = LunaButtonStyle.Outlined,
                    )
                }
                when {
                    notificationsOn -> {
                        LunaCard {
                            Bullet(tr("Les notifications sont autorisées. Vous pourrez choisir vos rappels dans les réglages.", "Notifications are allowed. You can choose your reminders in the settings.", pl = "Powiadomienia są dozwolone. Przypomnienia wybierzesz w ustawieniach.", uk = "Сповіщення дозволено. Нагадування можна обрати в налаштуваннях.", es = "Las notificaciones están permitidas. Podrás elegir tus recordatorios en los ajustes.", de = "Benachrichtigungen sind erlaubt. Deine Erinnerungen wählst du in den Einstellungen."))
                        }
                        finishButtons()
                    }
                    notificationsAsked -> {
                        LunaCard {
                            Bullet(tr("Les notifications sont refusées : aucun rappel ne sera envoyé. Vous pouvez les autoriser à tout moment dans les réglages d'${platformName}.", "Notifications are blocked: no reminder will be sent. You can allow them at any time in ${platformName} settings.", pl = "Powiadomienia są zablokowane: żadne przypomnienie nie zostanie wysłane. Możesz je włączyć w dowolnej chwili w ustawieniach ${platformName}.", uk = "Сповіщення заблоковано: нагадування не надходитимуть. Ви можете дозволити їх будь-коли в налаштуваннях ${platformName}.", es = "Las notificaciones están bloqueadas: no se enviará ningún aviso. Puedes permitirlas en cualquier momento en los ajustes de ${platformName}.", de = "Benachrichtigungen sind blockiert: Es wird keine Erinnerung gesendet. Du kannst sie jederzeit in den ${platformName}-Einstellungen erlauben."))
                        }
                        LunaButton(
                            tr("Ouvrir les réglages d'${platformName}", "Open ${platformName} settings", pl = "Otwórz ustawienia ${platformName}", uk = "Відкрити налаштування ${platformName}", es = "Abrir los ajustes de ${platformName}", de = "${platformName}-Einstellungen öffnen"),
                            onClick = notifications.openSettings,
                            style = LunaButtonStyle.Outlined,
                        )
                        finishButtons()
                    }
                    else -> {
                        Muted(tr("Android va vous demander une autorisation : vous pouvez refuser, l'appli fonctionne sans.", "Android will ask for permission: you can say no, the app works without it.", pl = "Android poprosi o zgodę: możesz odmówić, aplikacja działa także bez niej.", uk = "Android попросить дозвіл: можна відмовити, застосунок працює й без нього.", es = "Android te pedirá permiso: puedes rechazar, la aplicación funciona sin él.", de = "Android fragt nach der Erlaubnis: Du kannst ablehnen, die App funktioniert auch ohne."))
                        LunaButton(
                            tr("Autoriser les notifications", "Allow notifications", pl = "Zezwól na powiadomienia", uk = "Дозволити сповіщення", es = "Permitir notificaciones", de = "Benachrichtigungen erlauben"),
                            onClick = notifications.request,
                        )
                        LunaButton(later, onClick = { onFinish(result()) }, style = LunaButtonStyle.Quiet)
                    }
                }
            }
        }
    }
}

/** Réglage d'une valeur avec deux gros boutons, sans clavier. [what] précise la valeur pour TalkBack. */
@Composable
fun Stepper(label: String, onMinus: () -> Unit, onPlus: () -> Unit, modifier: Modifier = Modifier, what: String = "") {
    val haptics = rememberHaptics()
    val minus = tr("Moins un", "Minus one", pl = "Minus jeden", uk = "Мінус один", es = "Menos uno", de = "Minus eins")
    val plus = tr("Plus un", "Plus one", pl = "Plus jeden", uk = "Плюс один", es = "Más uno", de = "Plus eins")
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilledTonalIconButton(
            onClick = {
                haptics.selection()
                onMinus()
            },
            modifier = Modifier.semantics { contentDescription = if (what.isEmpty()) minus else "$minus, $what" },
        ) {
            Text("−", style = MaterialTheme.typography.headlineMedium)
        }
        // Zone live : la nouvelle valeur est annoncée à chaque appui sur − ou +.
        Text(
            label,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
        )
        FilledTonalIconButton(
            onClick = {
                haptics.selection()
                onPlus()
            },
            modifier = Modifier.semantics { contentDescription = if (what.isEmpty()) plus else "$plus, $what" },
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
        }
    }
}

@Composable
private fun OnboardingPage(step: OnboardingStep, content: @Composable ColumnScope.() -> Unit) {
    val modifier = Modifier.fadeOnChange(step)
    // Chaque étape commence en haut, même après un défilement sur la précédente, et une seule reste exposée à TalkBack.
    key(step) { Page(modifier = modifier, safeDrawing = true, content = content) }
}

/** Pourquoi l'accueil propose de restaurer une sauvegarde avant de commencer. */
private fun restoreExplanation(reason: RestoreReason): String = when (reason) {
    RestoreReason.COPY_FOUND -> tr(
        "Une sauvegarde chiffrée a été retrouvée sur ce téléphone, sans doute copiée depuis votre ancien téléphone. Entrez la phrase secrète que vous aviez définie pour la restaurer.",
        "An encrypted backup was found on this phone, probably copied over from your old phone. Enter the secret phrase you set to restore it.",
        pl = "Na tym telefonie znaleziono zaszyfrowaną kopię, prawdopodobnie przeniesioną ze starego telefonu. Wpisz tajną frazę, którą ustawiono, aby ją przywrócić.",
        uk = "На цьому телефоні знайдено зашифровану копію, ймовірно перенесену зі старого телефона. Введіть таємну фразу, яку ви задали, щоб її відновити.",
        es = "Se ha encontrado una copia cifrada en este teléfono, probablemente copiada desde tu teléfono anterior. Introduce la frase secreta que definiste para restaurarla.",
        de = "Auf diesem Handy wurde eine verschlüsselte Sicherung gefunden, vermutlich von deinem alten Handy übertragen. Gib die geheime Phrase ein, die du festgelegt hast, um sie wiederherzustellen.",
    )
    RestoreReason.DATABASE_UNREADABLE -> tr(
        "Les données de ce téléphone ne peuvent pas être lues. Elles viennent sans doute d'un autre téléphone, et la clé qui les ouvre n'est pas passée avec elles. Elles ont été mises de côté, pas effacées. Si vous avez un fichier .pilmil, vous pouvez restaurer votre historique.",
        "The data on this phone cannot be read. It probably came from another phone, and the key that opens it did not come along. It was set aside, not deleted. If you have a .pilmil file, you can restore your history.",
        pl = "Danych na tym telefonie nie można odczytać. Prawdopodobnie pochodzą z innego telefonu, a klucz, który je otwiera, nie został przeniesiony. Odłożono je na bok, nie usunięto. Jeśli masz plik .pilmil, możesz przywrócić historię.",
        uk = "Дані на цьому телефоні неможливо прочитати. Вони, імовірно, з іншого телефона, а ключ, що їх відкриває, не перенісся. Їх відкладено, а не видалено. Якщо у вас є файл .pilmil, можна відновити історію.",
        es = "Los datos de este teléfono no se pueden leer. Probablemente vienen de otro teléfono y la clave que los abre no se ha transferido. Se han apartado, no borrado. Si tienes un archivo .pilmil, puedes restaurar tu historial.",
        de = "Die Daten auf diesem Handy lassen sich nicht lesen. Sie stammen wohl von einem anderen Handy, und der Schlüssel, der sie öffnet, ist nicht mitgekommen. Sie wurden beiseitegelegt, nicht gelöscht. Mit einer .pilmil-Datei kannst du deinen Verlauf wiederherstellen.",
    )
}
