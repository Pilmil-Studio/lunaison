package fr.lunaison.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import fr.lunaison.ui.backup.AutoBackupStatus
import fr.lunaison.ui.backup.BackupProblemCard
import fr.lunaison.ui.backup.BackupReminder
import fr.lunaison.ui.backup.BackupReminderCard
import fr.lunaison.ui.backup.rememberAutoBackupStatus
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.lunaison.core.content.Articles
import fr.lunaison.core.content.DailyTip
import fr.lunaison.core.content.InsightTexts
import fr.lunaison.core.content.PhaseGuides
import fr.lunaison.core.content.PhaseHormoneInfo
import fr.lunaison.core.content.ShareMessages
import fr.lunaison.core.cycle.AlertKind
import fr.lunaison.core.cycle.CycleRecap
import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.cycle.Phase
import fr.lunaison.core.cycle.PhasePatterns
import fr.lunaison.core.cycle.PregnancyCalculator
import fr.lunaison.core.cycle.TermConvention
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.designsystem.LunaButton
import fr.lunaison.core.designsystem.LunaButtonStyle
import fr.lunaison.core.designsystem.InfoPill
import fr.lunaison.core.designsystem.LunaCard
import fr.lunaison.core.designsystem.SegmentedTabs
import fr.lunaison.core.designsystem.rememberHaptics
import fr.lunaison.core.designsystem.SectionTitle
import fr.lunaison.core.data.chosenLogSections
import fr.lunaison.core.model.LogSection
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.PillStatus
import fr.lunaison.core.model.Situation
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import fr.lunaison.core.model.tr
import fr.lunaison.core.model.isAfter
import fr.lunaison.core.model.isBefore
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.now
import fr.lunaison.core.model.ofEpochDay
import fr.lunaison.core.model.toEpochDay

private const val DEFAULT_GREETING_HOUR = 12

/** Salutation douce selon l'heure locale (0..23), repliée sur la nuit hors plage. */
internal fun greetingForHour(hour: Int): String = when (hour) {
    in 5..11 -> tr(
        "Belle matinée",
        "Good morning",
        pl = "Dobrego poranka",
        uk = "Доброго ранку",
        es = "Buenos días",
        de = "Guten Morgen",
    )
    in 12..17 -> tr(
        "Bonjour",
        "Hello",
        pl = "Dzień dobry",
        uk = "Добрий день",
        es = "Hola",
        de = "Guten Tag",
    )
    in 18..21 -> tr(
        "Bonsoir",
        "Good evening",
        pl = "Dobry wieczór",
        uk = "Доброго вечора",
        es = "Buenas tardes",
        de = "Guten Abend",
    )
    else -> tr(
        "Douce nuit",
        "Quiet night",
        pl = "Spokojnej nocy",
        uk = "Спокійної ночі",
        es = "Noche tranquila",
        de = "Ruhige Nacht",
    )
}

@Composable
fun HomeScreen(
    state: AppState,
    actions: Actions,
    onLog: (date: LocalDate, periodStart: Boolean) -> Unit,
    onArticle: (String) -> Unit,
    onShare: () -> Unit,
    onCalendar: () -> Unit,
    onInsights: () -> Unit = {},
    onBreathe: () -> Unit = {},
    onBackupSettings: () -> Unit = {},
    greetingHour: Int? = null,
    medicationReminderHighlighted: Boolean = false,
    onMedicationReminderHandled: () -> Unit = {},
    medicationReminderDate: LocalDate? = null,
) {
    val cycle = state.cycle
    val todayLog = state.logFor(state.today)
    val editScope = rememberCoroutineScope()
    val paused = state.settings.pausePredictions
    val recordedBleeding = state.recordedBleeding
    val followedList = state.followedPartnerCycles
    var selectedProfileIndex by rememberSaveable { mutableStateOf(-1) }
    var showPartnerScanner by rememberSaveable { mutableStateOf(false) }
    var scannerTargetIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var showSetupOwnCycle by rememberSaveable { mutableStateOf(false) }
    var showPregnancyDate by rememberSaveable { mutableStateOf(false) }
    var showPregnancyEnd by rememberSaveable { mutableStateOf(false) }
    var showPregnancyAfterCare by rememberSaveable { mutableStateOf(false) }
    var showPostpartumOffer by rememberSaveable { mutableStateOf(false) }
    // Fin de grossesse : l'issue choisie (ordinal de PregnancyEnding) attend la date de fin, gardée jusqu'à la proposition de pause.
    var endingChoice by rememberSaveable { mutableStateOf<Int?>(null) }
    var endedOnDay by rememberSaveable { mutableStateOf<Long?>(null) }
    var showEditEndedOn by rememberSaveable { mutableStateOf(false) }
    var offerAfterBirth by rememberSaveable { mutableStateOf(false) }
    val platformContext = rememberPlatformContext()
    // Après la grossesse : tant que la date est gardée, l'accueil l'adapte ; un saignement noté ensuite ouvre la proposition de reprise.
    val postpartum = state.settings.postpartumSince != null && paused
    val postpartumReturn = remember(state.settings, state.logs) { postpartumReturnCandidate(state.settings, state.logs) }

    // Mode grossesse : la carte remplace « Prévisions en pause » (elle ferait doublon). Au-delà de 45 SA le calcul
    // s'arrête et l'accueil demande si la grossesse est terminée.
    val pregnancyConvention = TermConvention.forCurrentLanguage()
    val pregnancyLmp = state.settings.pregnancyLmpDate?.takeIf { state.settings.pregnancyMode }
    val pregnancyStatus = pregnancyLmp?.let { PregnancyCalculator.calculate(it, state.today, pregnancyConvention) }
    val pregnancyEnded = pregnancyLmp != null && pregnancyStatus == null && pregnancyLmp.isBefore(state.today)

    // Partenaire affiché(e) en grand : celui ou celle choisi(e) dans les pastilles, ou le premier ou la première
    // quand ce téléphone ne suit encore aucun cycle propre.
    val effectivePartnerIndex = when {
        followedList.isEmpty() -> null
        selectedProfileIndex in followedList.indices -> selectedProfileIndex
        !paused && cycle is CycleState.Unknown && todayLog.isEmpty -> 0
        else -> null
    }

    val effectiveGreetingHour = greetingHour ?: if (state.today == LocalDate.now()) LocalDateTime.now().hour else DEFAULT_GREETING_HOUR

    val mainCycle = (cycle as? CycleState.Known)?.takeIf {
        !paused && pregnancyStatus == null && !pregnancyEnded && recordedBleeding == null && effectivePartnerIndex == null
    }
    val showFertility = state.settings.showFertility && state.settings.isAdult
    Page {
        if (mainCycle == null) NightSkyHeader(greetingForHour(effectiveGreetingHour), Format.weekday(state.today), moonLit(cycle))
        ProfileSwitcher(state, actions)
        // Le jour du cycle est celui du profil actif : on ne l'affiche pas quand une personne suivie est montrée en grand.
        if (paused || effectivePartnerIndex == null) ActiveProfileDay(state)

        if (showPregnancyDate) {
            PregnancyDateDialog(
                today = state.today,
                convention = pregnancyConvention,
                current = pregnancyLmp,
                onConfirm = { lmp ->
                    showPregnancyDate = false
                    actions.updateSettings { it.startPregnancy(lmp) }
                    scheduleProtectionReminder(platformContext, null)
                },
                onDismiss = { showPregnancyDate = false },
            )
        }
        if (showPregnancyEnd) {
            PregnancyEndDialog(
                onChoose = { ending ->
                    showPregnancyEnd = false
                    endingChoice = ending.ordinal
                },
                onDismiss = { showPregnancyEnd = false },
            )
        }
        endingChoice?.let { choice ->
            // Tous les choix mettent fin au suivi ; rien n'est enregistré sur celui qui a été fait, seulement la date de fin.
            PregnancyEndDateDialog(
                today = state.today,
                lmp = state.settings.pregnancyLmpDate,
                initial = state.today,
                onConfirm = { endedOn ->
                    endingChoice = null
                    endedOnDay = endedOn.toEpochDay()
                    actions.updateSettings { it.endPregnancy() }
                    // Un rappel de protection déjà posé ne doit pas arriver après la fin du suivi.
                    scheduleProtectionReminder(platformContext, null)
                    val ending = PregnancyEnding.entries[choice]
                    offerAfterBirth = ending == PregnancyEnding.BORN
                    if (ending == PregnancyEnding.STOPPED) showPregnancyAfterCare = true else showPostpartumOffer = true
                },
                onDismiss = { endingChoice = null },
            )
        }
        if (showEditEndedOn) {
            val since = state.settings.postpartumSince
            if (since == null) {
                showEditEndedOn = false
            } else {
                // La date de départ est déjà effacée : pas de borne basse, seulement « pas dans le futur ».
                PregnancyEndDateDialog(
                    today = state.today,
                    lmp = null,
                    initial = since,
                    onConfirm = { endedOn ->
                        showEditEndedOn = false
                        actions.updateSettings { it.keepPostpartumPause(endedOn) }
                    },
                    onDismiss = { showEditEndedOn = false },
                )
            }
        }
        if (showPregnancyAfterCare) {
            PregnancyAfterCareDialog(
                onLearnMore = {
                    showPregnancyAfterCare = false
                    onArticle("consulter")
                },
                onDismiss = {
                    showPregnancyAfterCare = false
                    showPostpartumOffer = true
                },
            )
        }
        if (showPostpartumOffer) {
            PostpartumOfferDialog(
                // Le repère sur l'allaitement n'est donné qu'après « Mon bébé est né », jamais après un arrêt de grossesse.
                afterBirth = offerAfterBirth,
                onKeepPaused = {
                    showPostpartumOffer = false
                    val endedOn = endedOnDay?.let { LocalDate.ofEpochDay(it) } ?: state.today
                    actions.updateSettings { it.keepPostpartumPause(endedOn) }
                },
                onDismiss = { showPostpartumOffer = false },
            )
        }

        if (!paused && followedList.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (cycle !is CycleState.Unknown || !todayLog.isEmpty) {
                    FilterChip(
                        selected = effectivePartnerIndex == null,
                        onClick = { selectedProfileIndex = -1 },
                        label = { Text(tr("Mon cycle", "My cycle", pl = "Mój cykl", uk = "Мій цикл", es = "Mi ciclo", de = "Mein Zyklus")) },
                    )
                }
                followedList.forEachIndexed { index, (snap, _) ->
                    FilterChip(
                        selected = effectivePartnerIndex == index,
                        onClick = { selectedProfileIndex = index },
                        label = { Text(snap.partnerName.ifBlank { tr("Partenaire", "Partner", pl = "Partnerka", uk = "Партнерка", es = "Pareja", de = "Partnerin") }) },
                    )
                }
                FilterChip(
                    selected = false,
                    onClick = {
                        scannerTargetIndex = null
                        showPartnerScanner = true
                    },
                    label = { Text("+") },
                    modifier = Modifier.semantics {
                        contentDescription = tr("Ajouter un ou une partenaire", "Add a partner", pl = "Dodaj partnera lub partnerkę", uk = "Додати партнера або партнерку", es = "Añadir pareja", de = "Partnerin oder Partner hinzufügen")
                    },
                )
            }
        }

        // Une seule boîte de lecture du QR Code, pour ajouter un ou une partenaire ou remplacer celui ou celle affiché(e).
        if (showPartnerScanner) {
            val targetIdx = scannerTargetIndex
            val existing = targetIdx?.let { followedList.getOrNull(it)?.first }
            QrScannerDialog(
                existingPartner = existing,
                onScanned = { scanned ->
                    showPartnerScanner = false
                    actions.updateSettings { s ->
                        val updated = s.followedPartners.toMutableList()
                        val rawIdx = targetIdx?.let { state.rawPartnerIndex(it) }
                        if (rawIdx != null && rawIdx in updated.indices) {
                            updated[rawIdx] = scanned
                        } else {
                            updated.add(scanned)
                        }
                        s.copy(followedPartners = updated)
                    }
                    if (targetIdx == null) selectedProfileIndex = followedList.size
                },
                onDismiss = { showPartnerScanner = false },
            )
        }

        if (!paused && effectivePartnerIndex != null) {
            val (followed, followedCycle) = followedList[effectivePartnerIndex]
            PartnerSnapshotCard(
                snapshot = followed,
                cycle = followedCycle,
                today = state.today,
                onArticle = onArticle,
                onRescan = {
                    scannerTargetIndex = effectivePartnerIndex
                    showPartnerScanner = true
                },
                onRemove = {
                    val rawIdx = state.rawPartnerIndex(effectivePartnerIndex)
                    actions.updateSettings { s ->
                        s.copy(followedPartners = s.followedPartners.filterIndexed { i, _ -> i != rawIdx })
                    }
                    selectedProfileIndex = -1
                },
                showFertilityWindow = state.settings.isAdult,
            )
            // Phase détaillée seulement quand les règles passées sont transportées (v2/v3) : pas en plage seule, pause ou grossesse.
            if (followedCycle != null) {
                val guide = remember(followedCycle.phase) { ShareMessages.partnerGuide(followedCycle.phase) }
                SectionTitle(tr("Comprendre sa phase actuelle", "Understand their current phase", pl = "Zrozum jej obecną fazę", uk = "Зрозуміти поточну фазу партнерки", es = "Entender su fase actual", de = "Die aktuelle Phase verstehen"))
                LunaCard {
                    Text(guide.phaseTitle, style = MaterialTheme.typography.titleMedium)
                    Text(guide.whatPartnerShouldKnow, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        tr("Comment soutenir concrètement :", "Concrete ways to help:", pl = "Konkretne sposoby wsparcia:", uk = "Як конкретно підтримати:", es = "Formas concretas de ayudar:", de = "Konkrete Unterstützung:"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    guide.supportTips.forEach { Bullet(it) }
                    TextButton(onClick = { onArticle("entourage") }) {
                        Text(tr("Lire la fiche : accompagner un ou une proche", "Read the guide: supporting a partner", pl = "Przeczytaj poradnik: wspieranie partnerki", uk = "Прочитати довідку: як підтримати партнерку", es = "Leer la guía: acompañar a tu pareja", de = "Ratgeber lesen: Partnerin unterstützen"))
                    }
                }
            }
            if (cycle is CycleState.Unknown && todayLog.isEmpty) {
                LunaButton(
                    tr(
                        "Suivre aussi mon propre cycle",
                        "Also track my own cycle",
                        pl = "Śledź również mój własny cykl",
                        uk = "Стежити також за власним циклом",
                        es = "Seguir también mi propio ciclo",
                        de = "Auch meinen eigenen Zyklus begleiten",
                    ),
                    onClick = { showSetupOwnCycle = true },
                    style = LunaButtonStyle.Quiet,
                    icon = Icons.Filled.DateRange,
                )
            }
            if (showSetupOwnCycle) {
                SetupOwnCycleDialog(
                    today = state.today,
                    onConfirm = { startDate ->
                        showSetupOwnCycle = false
                        selectedProfileIndex = -1
                        actions.updateSettings { it.copy(baseline = it.baseline.copy(lastPeriodStart = startDate)) }
                    },
                    onOpenCalendar = {
                        showSetupOwnCycle = false
                        onCalendar()
                    },
                    onDismiss = { showSetupOwnCycle = false },
                )
            }
            return@Page
        }

        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            // Tant que la prise attend une réponse, elle passe avant le cycle : pas besoin de faire défiler.
            // Date simulée (captures, tests) : l'heure réelle ne doit pas faire remonter la veille.
            val medicationNow = LocalDateTime.now()
            val medicationDay = medicationCardDate(
                remindersApply = state.remindersApplyToActiveProfile,
                isDecoy = actions.isDecoy,
                reminders = state.settings.reminders,
                now = if (state.today == medicationNow.date) medicationNow else LocalDateTime(state.today, maxOf(medicationNow.time, state.settings.reminders.medicationReminderTime)),
                logFor = state::logFor,
                highlightedFromNotification = medicationReminderHighlighted,
                linkedDate = medicationReminderDate,
            )
            if (medicationDay != null) {
                val medicationLog = state.logFor(medicationDay)
                fun answer(taken: Boolean, status: PillStatus) {
                    onMedicationReminderHandled()
                    editScope.launch { actions.editDay(medicationLog) { it.copy(medicationTaken = taken, pillStatus = status) } }
                }
                PersistentMedicationCard(
                    reminders = state.settings.reminders,
                    onTaken = { answer(true, PillStatus.TAKEN) },
                    onMissed = { answer(false, PillStatus.MISSED) },
                    onPlacebo = { answer(false, PillStatus.PLACEBO) },
                    pastDate = medicationDay.takeIf { it != state.today },
                )
            }
            // Le cycle d'abord : l'anneau, puis une seule action principale pleine, la seconde au contour.
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when {
                    pregnancyStatus != null -> PregnancyCard(
                        status = pregnancyStatus,
                        milestone = PregnancyCalculator.nextMilestone(pregnancyStatus.lmpDate, pregnancyStatus.convention, state.today),
                        today = state.today,
                        onEditDate = { showPregnancyDate = true },
                        onEnd = { showPregnancyEnd = true },
                    )
                    pregnancyEnded -> PregnancyOverdueCard(
                        onEnd = { showPregnancyEnd = true },
                        onEditDate = { showPregnancyDate = true },
                    )
                    paused -> LunaCard {
                        EmptyCycleRing(
                            tr("En pause", "Paused", pl = "Wstrzymane", uk = "Призупинено", es = "En pausa", de = "Pausiert"),
                            Modifier.align(Alignment.CenterHorizontally),
                            maxSize = 216.dp,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            CalmHorizonMark()
                            Text(
                                tr("Prévisions en pause", "Predictions paused", pl = "Prognozy wstrzymane", uk = "Прогнози призупинено", es = "Previsiones en pausa", de = "Vorhersagen pausiert"),
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Text(
                            if (postpartum) {
                                tr(
                                    "Prévisions en pause jusqu'à vos prochaines règles. Après une grossesse, le retour des règles varie beaucoup. L'ovulation peut revenir avant les premières règles. Une grossesse est alors possible. Parlez contraception avec une sage-femme ou un médecin.",
                                    "Predictions paused until your next period. After a pregnancy, the return of periods varies a lot. Ovulation can return before the first period. Pregnancy is possible from then on. Talk about contraception with a midwife or doctor.",
                                    pl = "Prognozy wstrzymane do czasu następnej miesiączki. Po ciąży powrót miesiączek bardzo się różni. Owulacja może wrócić przed pierwszą miesiączką. Ciąża jest wtedy możliwa. Porozmawiaj o antykoncepcji z położną lub lekarzem.",
                                    uk = "Прогнози призупинено до наступних місячних. Після вагітності повернення місячних дуже різниться. Овуляція може відновитися ще до перших місячних. Вагітність тоді вже можлива. Поговоріть про контрацепцію з акушеркою або лікарем.",
                                    es = "Previsiones en pausa hasta tu próxima regla. Después de un embarazo, la vuelta de la regla varía mucho. La ovulación puede volver antes de la primera regla. El embarazo es posible desde entonces. Habla de anticoncepción con una matrona o un médico.",
                                    de = "Vorhersagen pausiert, bis deine nächste Periode kommt. Nach einer Schwangerschaft kehrt die Periode sehr unterschiedlich zurück. Der Eisprung kann vor der ersten Periode zurückkehren. Eine Schwangerschaft ist ab dann möglich. Sprich mit einer Hebamme oder Ärztin bzw. einem Arzt über Verhütung.",
                                )
                            } else if (state.settings.situation == Situation.JOURNAL_ONLY) {
                                Situation.JOURNAL_ONLY.explanation
                            } else tr("Les estimations de règles sont en pause (grossesse, allaitement ou contraception continue). Vous pouvez continuer à noter vos journées librement.", "Period estimates are paused (pregnancy, breastfeeding, or continuous contraception). You can keep logging your days freely.", pl = "Prognozy miesiączki są wstrzymane (ciąża, karmienie piersią lub antykoncepcja ciągła). Możesz dalej swobodnie notować swoje dni.", uk = "Прогнози місячних призупинено (вагітність, годування груддю або безперервна контрацепція). Ви можете й далі вільно записувати свої дні.", es = "Las estimaciones de la regla están en pausa (embarazo, lactancia o anticoncepción continua). Puedes seguir anotando tus días libremente.", de = "Die Periodenschätzungen sind pausiert (Schwangerschaft, Stillzeit oder durchgehende Verhütung). Du kannst deine Tage weiter frei eintragen."),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        HomeActions {
                            if (postpartum) {
                                TextButton(onClick = { showEditEndedOn = true }) {
                                    Text(tr("Modifier la date", "Change the date", pl = "Zmień datę", uk = "Змінити дату", es = "Cambiar la fecha", de = "Datum ändern"))
                                }
                            }
                            // Pendant le mode grossesse la pause ne se lève pas d'ici : la fin de grossesse passe par la carte dédiée.
                            if (!state.settings.pregnancyMode) {
                                TextButton(onClick = { actions.updateSettings { it.copy(pausePredictions = false, postpartumSince = null, postpartumReturnDismissed = null) } }) {
                                    Text(tr("Réactiver les prévisions", "Resume predictions", pl = "Wznów prognozy", uk = "Відновити прогнози", es = "Reanudar previsiones", de = "Vorhersagen fortsetzen"))
                                }
                            }
                        }
                    }
                    recordedBleeding != null -> RecordedBleedingCard(
                        recordedBleeding,
                        guide = state.irregularGuide,
                        adult = state.settings.isAdult,
                        onHistory = onInsights,
                    )
                    cycle is CycleState.Unknown -> LunaCard {
                        EmptyCycleRing(
                            tr("Pas de cycle noté", "No cycle yet", pl = "Brak cyklu", uk = "Цикл ще не записано", es = "Aún sin ciclo", de = "Noch kein Zyklus"),
                            Modifier.align(Alignment.CenterHorizontally),
                            maxSize = 216.dp,
                        )
                        Text(tr("Première saisie", "First entry", pl = "Pierwszy wpis", uk = "Перший запис", es = "Primera anotación", de = "Erster Eintrag"), style = MaterialTheme.typography.titleLarge)
                        Text(tr("Vous pouvez ajouter une date passée ou commencer avec la prochaine saisie.", "You can add a past date or start with your next entry.", pl = "Możesz dodać wcześniejszą datę albo zacząć od kolejnego wpisu.", uk = "Можна додати минулу дату або почати з наступного запису.", es = "Puedes añadir una fecha pasada o empezar con la próxima anotación.", de = "Du kannst ein früheres Datum hinzufügen oder mit dem nächsten Eintrag beginnen."), style = MaterialTheme.typography.bodyMedium)
                        LunaButton(tr("Ouvrir le calendrier", "Open the calendar", pl = "Otwórz kalendarz", uk = "Відкрити календар", es = "Abrir el calendario", de = "Kalender öffnen"), onClick = onCalendar)
                    }
                    mainCycle != null -> CycleOverview(
                        mainCycle, showFertility, state.settings.irregularCyclesMode,
                        onLog = { onLog(state.today, false) },
                        editing = !todayLog.isEmpty,
                    )
                }

                val known = cycle as? CycleState.Known
                val inPeriod = known?.inPeriod == true
                val canStartPeriod = !paused && !inPeriod && todayLog.flow?.isBleeding != true
                val haptics = rememberHaptics()
                val periodLabel = tr("Début des règles", "Period start", pl = "Początek miesiączki", uk = "Початок місячних", es = "Inicio del periodo", de = "Periodenbeginn")
                val logLabel = if (todayLog.isEmpty) tr("Noter ma journée", "Log my day", pl = "Zanotuj mój dzień", uk = "Записати мій день", es = "Anotar mi día", de = "Meinen Tag eintragen") else tr("Modifier ma journée", "Edit my day", pl = "Edytuj mój dzień", uk = "Змінити мій день", es = "Editar mi día", de = "Meinen Tag bearbeiten")
                if (mainCycle == null) {
                    LunaButton(logLabel, onClick = { onLog(state.today, false) }, style = LunaButtonStyle.Accent, icon = Icons.Filled.Edit)
                }
                var choosingFlow by rememberSaveable(state.today, state.activeProfileId) { mutableStateOf(false) }
                var change by remember(state.today, state.activeProfileId) { mutableStateOf<PeriodChange?>(null) }
                if (canStartPeriod) {
                    LunaButton(periodLabel, onClick = {
                        haptics.selection()
                        choosingFlow = true
                    }, style = LunaButtonStyle.Outlined, icon = Icons.Filled.Add)
                }
                if (choosingFlow) {
                    PeriodFlowDialog(
                        onSave = { flow ->
                            val saved = actions.editDay(todayLog) { current ->
                                current.takeIf { it.flow == todayLog.flow }?.copy(flow = flow)
                            }
                            if (saved) change = PeriodChange(todayLog.date, todayLog.flow, flow)
                            saved
                        },
                        onDismiss = { choosingFlow = false },
                    )
                }
                change?.let { edit ->
                    val timeout = LocalAccessibilityManager.current?.calculateRecommendedTimeoutMillis(
                        originalTimeoutMillis = 10_000L, containsControls = true, containsText = true,
                    ) ?: 10_000L
                    LaunchedEffect(edit, timeout) {
                        kotlinx.coroutines.delay(timeout)
                        change = null
                    }
                    if (todayLog.flow == edit.chosen) {
                        PeriodUndo(edit.chosen, onUndo = { actions.editDay(todayLog, edit::undo) }, onDone = { change = null })
                    }
                }
                QuickMoodRow(todayLog) { next ->
                    editScope.launch { actions.editDay(todayLog) { it.copy(moods = it.moods.applyDelta(todayLog.moods, next.moods)) } }
                }
                if (state.settings.quickSymptoms.isNotEmpty()) {
                    val sections = remember(state.settings, state.logs, state.today, state.activeProfileId) {
                        chosenLogSections(state.settings, state.logs, state.today, state.remindersApplyToActiveProfile)
                    }
                    if (LogSection.SYMPTOMS in sections) {
                        QuickSymptoms(state.settings.quickSymptoms, todayLog) { next ->
                            editScope.launch {
                                actions.editDay(todayLog) { it.copy(symptoms = it.symptoms.applyDelta(todayLog.symptoms, next.symptoms)) }
                            }
                        }
                    }
                }
                if (mainCycle != null) {
                    CycleDetails(mainCycle, showFertility, state.settings.irregularCyclesMode, onArticle)
                }
                if (!todayLog.isEmpty) TodaySummary(todayLog, state.settings.reminders.medicationLabel)
                // Discret, et seulement pour une personne en règles qui a activé ce rappel dans les réglages.
                if (state.settings.protectionReminder && !state.settings.pregnancyMode && (inPeriod || todayLog.flow?.isBleeding == true)) {
                    ProtectionTimer(state.settings)
                }
                // Le ruban des jours récents reste avec la saisie : il sert à noter ou corriger un jour proche.
                RecentDaysStrip(
                    today = state.today,
                    state = state,
                    onDayClick = { date -> onLog(date, false) },
                )
            }

            // Étage 3 : UNE seule carte contextuelle à la fois, choisie par pickContextCard (priorité et masquages).
            val backupStatus = if (actions.isDecoy) AutoBackupStatus.Unavailable else rememberAutoBackupStatus()
            var backupSnoozed by rememberSaveable { mutableStateOf(false) }
            val loggedDays = remember(state.logs) { state.logs.count { !it.isEmpty } }
            val contextCard = pickContextCard(
                alerts = state.alerts,
                difficultDay = shouldShowDifficultDayCard(todayLog),
                possiblePregnancy = recordedBleeding == null && !paused && (cycle as? CycleState.Known)?.possiblePregnancyHint == true,
                postpartumReturn = postpartumReturn,
                backupProblem = BackupReminder.problemToShow(backupStatus),
                recap = state.recap.takeIf { recordedBleeding == null },
                partnerUpdate = partnerUpdateDue(state.settings, cycle),
                backupReminder = !backupSnoozed && BackupReminder.shouldShowReminder(backupStatus, loggedDays, state.today),
                discoverGuide = recordedBleeding == null && state.settings.showReadingSuggestions,
            )
            when (contextCard) {
                is ContextCard.Alert -> AlertCard(
                    alert = contextCard.alert,
                    onRead = { onArticle(contextCard.alert.articleId) },
                    onDismiss = {
                        actions.updateSettings { it.copy(dismissedAlerts = it.dismissedAlerts + (contextCard.alert to state.today)) }
                    },
                )
                ContextCard.DifficultDay -> DifficultDayCard(
                    onBreathe = onBreathe,
                    onArticle = onArticle,
                    onLog = { onLog(state.today, false) },
                    onShare = if (state.settings.isAdult) onShare else null,
                )
                ContextCard.PossiblePregnancy -> PossiblePregnancyCard(
                    onPause = { actions.updateSettings { it.copy(pausePredictions = true) } },
                    onLearnMore = { onArticle("consulter") },
                )
                is ContextCard.PostpartumReturn -> PostpartumReturnCard(
                    onResume = { actions.updateSettings { it.resumeAfterPostpartum() } },
                    onLater = { actions.updateSettings { it.postponePostpartumReturn(contextCard.bleedingStart) } },
                )
                is ContextCard.BackupFailure -> BackupProblemCard(contextCard.problem, onOpenSettings = onBackupSettings)
                is ContextCard.Recap -> RecapCard(
                    recap = contextCard.recap,
                    onInsights = onInsights,
                    onDismiss = { actions.updateSettings { it.copy(recapSeen = contextCard.recap.record.start) } },
                )
                is ContextCard.PartnerUpdate -> PartnerUpdateCard(
                    sharedOn = contextCard.sharedOn,
                    onUpdate = onShare,
                    onLater = { actions.updateSettings { it.postponePartnerUpdate(state.today) } },
                )
                ContextCard.BackupReminder -> BackupReminderCard(
                    today = state.today,
                    onOpenSettings = onBackupSettings,
                    onSnooze = { backupSnoozed = true },
                )
                ContextCard.DiscoverGuide -> DiscoverGuideCard(state = state, actions = actions, onArticle = onArticle)
                null -> Unit
            }

            // Étage 4 : le contenu de la phase, puis le partage (réservé aux adultes).
            if (recordedBleeding == null && !paused && cycle is CycleState.Known) {
                val pages = listOf(
                    tr("Ma phase", "My phase", pl = "Moja faza", uk = "Моя фаза", es = "Mi fase", de = "Meine Phase"),
                    tr("À venir", "Coming up", pl = "Wkrótce", uk = "Незабаром", es = "Próximos días", de = "Demnächst"),
                    tr("Hormones", "Hormones", pl = "Hormony", uk = "Гормони", es = "Hormonas", de = "Hormone"),
                )
                val pagerState = rememberPagerState(pageCount = { pages.size })
                val scope = rememberCoroutineScope()

                SegmentedTabs(
                    tabs = pages,
                    selected = pages[pagerState.currentPage],
                    onSelect = { label -> scope.launch { pagerState.animateScrollToPage(pages.indexOf(label)) } },
                    label = { it },
                )

                HorizontalPager(
                    state = pagerState,
                    pageSpacing = 12.dp,
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth(),
                ) { page ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        when (page) {
                            0 -> PhaseCard(state, cycle, onArticle)
                            1 -> UpcomingFrieze(
                                cycle = cycle,
                                todayLog = todayLog,
                                onLogDay = { date -> onLog(date, false) },
                            )
                            else -> PhaseHormonesCard(cycle.phase, onArticle)
                        }
                    }
                }
            }

            // Réservé aux adultes ; « Respirer » reste dans la carte « Journée difficile » et dans Comprendre.
            if (state.settings.isAdult && contextCard != ContextCard.DifficultDay) {
                val partner = state.settings.partner
                val shareLabel = if (partner != null) tr("Prévenir ${partner.name}", "Let ${partner.name} know", pl = "Daj znać: ${partner.name}", uk = "Повідомити: ${partner.name}", es = "Avisar a ${partner.name}", de = "${partner.name} Bescheid geben") else tr("Partager", "Share", pl = "Udostępnij", uk = "Поділитися", es = "Compartir", de = "Teilen")
                LunaButton(
                    shareLabel,
                    onClick = onShare,
                    style = LunaButtonStyle.Outlined,
                    icon = Icons.Filled.Share,
                )
            }
        }
    }
}

/** Carte « Journée difficile » : douleur forte notée aujourd'hui. Seul point d'entrée de l'accueil vers la respiration. */
@Composable
private fun DifficultDayCard(
    onBreathe: () -> Unit,
    onArticle: (String) -> Unit,
    onLog: () -> Unit,
    onShare: (() -> Unit)?,
) {
    LunaCard(container = MaterialTheme.colorScheme.secondaryContainer) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            WarmCupMark()
            Text(
                tr("Douleur forte notée aujourd’hui", "Severe pain logged today", pl = "Dziś zapisano silny ból", uk = "Сьогодні записано сильний біль", es = "Dolor intenso anotado hoy", de = "Heute starke Schmerzen eingetragen"),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.weight(1f),
            )
        }
        HomeActions {
            TextButton(onClick = { onArticle("consulter") }) {
                Text(tr("Quand consulter ?", "When to seek care", "Kiedy szukać pomocy?", "Коли звернутися до лікаря?", "¿Cuándo consultar?", "Wann ärztliche Hilfe suchen?"))
            }
            TextButton(onClick = onLog) {
                Text(tr("Préciser ma douleur", "Add pain details", "Opisz ból", "Описати біль", "Describir mi dolor", "Schmerz beschreiben"))
            }
            TextButton(onClick = { onArticle("douleurs") }) {
                Text(tr("Soulager les douleurs", "Relieving pain", "Łagodzenie bólu", "Полегшення болю", "Aliviar el dolor", "Schmerzen lindern"))
            }
            if (onShare != null) {
                TextButton(onClick = onShare) {
                    Text(tr("Demander du soutien", "Ask for support", "Poproś o wsparcie", "Попросити підтримки", "Pedir apoyo", "Um Unterstützung bitten"))
                }
            }
        }
        LunaButton(
            tr("Exercice de respiration", "Breathing exercise", pl = "Ćwiczenie oddechowe", uk = "Дихальна вправа", es = "Ejercicio de respiración", de = "Atemübung"),
            onClick = onBreathe,
            style = LunaButtonStyle.Outlined,
        )
    }
}

/** Carte « Retard prolongé » : un retard a plusieurs causes, dont une grossesse ; test, pause des prévisions, article. */
@Composable
private fun PossiblePregnancyCard(onPause: () -> Unit, onLearnMore: () -> Unit) {
    LunaCard {
        Text(tr("Retard prolongé : à savoir", "Extended delay: good to know", pl = "Dłuższe opóźnienie: warto wiedzieć", uk = "Тривала затримка: варто знати", es = "Retraso prolongado: conviene saberlo", de = "Längere Verspätung: gut zu wissen"), style = MaterialTheme.typography.titleMedium)
        Text(
            tr("Un retard peut venir du stress, d'un changement de rythme, d'une maladie ou d'une grossesse. Si une grossesse est possible, un test urinaire est fiable dès le premier jour de retard présumé, ou 3 semaines après le rapport.", "A delay can be caused by stress, a change in routine, illness, or pregnancy. If pregnancy is possible, a home urine test is reliable from the first day of a missed period (or 3 weeks after intercourse).", pl = "Opóźnienie może wynikać ze stresu, zmiany rytmu dnia, choroby lub ciąży. Jeśli ciąża jest możliwa, test z moczu jest wiarygodny od pierwszego dnia spodziewanej miesiączki (lub 3 tygodnie po stosunku).", uk = "Затримка може бути спричинена стресом, зміною режиму, хворобою або вагітністю. Якщо вагітність можлива, тест на сечу надійний з першого дня очікуваних місячних (або через 3 тижні після статевого акту).", es = "Un retraso puede deberse al estrés, a un cambio de rutina, a una enfermedad o a un embarazo. Si es posible un embarazo, un test de orina es fiable desde el primer día de retraso (o 3 semanas después de la relación).", de = "Eine Verspätung kann durch Stress, einen veränderten Alltag, Krankheit oder eine Schwangerschaft entstehen. Ist eine Schwangerschaft möglich, ist ein Urintest ab dem ersten Tag der ausgebliebenen Periode zuverlässig (oder 3 Wochen nach dem Geschlechtsverkehr)."),
            style = MaterialTheme.typography.bodyMedium,
        )
        HomeActions {
            TextButton(onClick = onPause) {
                Text(tr("Mettre les prévisions en pause", "Pause predictions", pl = "Wstrzymaj prognozy", uk = "Призупинити прогнози", es = "Pausar previsiones", de = "Vorhersagen pausieren"))
            }
            TextButton(onClick = onLearnMore) {
                Text(tr("En savoir plus", "Learn more", pl = "Dowiedz się więcej", uk = "Докладніше", es = "Saber más", de = "Mehr erfahren"))
            }
        }
    }
}

internal fun shouldShowDifficultDayCard(todayLog: DayLog): Boolean =
    todayLog.pain == Pain.SEVERE

private const val SUGGESTION_WINDOW_DAYS = 7L
private const val SUGGESTIONS_PER_WINDOW = 2
private const val SUGGESTION_REPEAT_DAYS = 28L

internal fun pickDiscoverGuide(
    today: LocalDate,
    settings: AppSettings,
    recentStrongPain: Boolean,
    todayPain: Pain?,
    knownPhase: Phase?,
): String? {
    if (!settings.showReadingSuggestions) return null

    val situation = settings.situation
    val ageGroup = settings.baseline.ageGroup
    val candidates = buildList {
        if (recentStrongPain) add("endometriose")
        situationGuideId(situation, ageGroup)?.let { add(it) }
        if (settings.irregularCyclesMode && situation != Situation.IRREGULAR) {
            situationGuideId(Situation.IRREGULAR, ageGroup)?.let { add(it) }
        }
        if (todayPain == Pain.MODERATE || todayPain == Pain.SEVERE) add("douleurs")
        when (knownPhase) {
            Phase.MENSTRUAL -> add("protections")
            Phase.LUTEAL -> add("spm")
            Phase.FOLLICULAR, Phase.OVULATION -> add("cycle")
            Phase.LATE -> add("previsions")
            null -> Unit
        }
        if (settings.trackOvulationSigns) add("symptothermie")
    }

    val shown = settings.suggestionLastShown
    // Une seule nouvelle fiche par jour, même si les données changent après son affichage.
    val shownToday = shown.filterValues { it == today }.keys
    if (shownToday.isNotEmpty()) return candidates.firstOrNull { it in shownToday }

    val startOfWindow = today.minusDays(SUGGESTION_WINDOW_DAYS - 1)
    if (shown.values.count { it in startOfWindow..today } >= SUGGESTIONS_PER_WINDOW) return null

    val repeatCutoff = today.minusDays(SUGGESTION_REPEAT_DAYS)
    return candidates.firstOrNull { id ->
        listOfNotNull(shown[id], settings.articleLastShown[id]).none { it > repeatCutoff && it <= today }
    }
}

@Composable
private fun DiscoverGuideCard(state: AppState, actions: Actions, onArticle: (String) -> Unit) {
    val today = state.today
    val todayPain = state.logFor(today).pain
    val recentDates = today.minusDays(13)..today
    val recentStrongPain = state.logs.count {
        it.date in recentDates && (it.pain == Pain.MODERATE || it.pain == Pain.SEVERE)
    } >= 3
    val knownPhase = state.predictedKnown?.phase.takeIf { state.recordedBleeding == null }
    val id = pickDiscoverGuide(today, state.settings, recentStrongPain, todayPain, knownPhase) ?: return

    var visible by remember(state.activeProfileId, id, today) { mutableStateOf(false) }
    LaunchedEffect(state.activeProfileId, id, today, visible) {
        if (visible && state.settings.suggestionLastShown[id] != today) {
            actions.updateSettings { current ->
                if (pickDiscoverGuide(today, current, recentStrongPain, todayPain, knownPhase) == id) {
                    current.copy(suggestionLastShown = current.suggestionLastShown + (id to today))
                } else {
                    current
                }
            }
        }
    }

    val modifier = Modifier
        .onGloballyPositioned { if (!it.boundsInWindow().isEmpty) visible = true }
        .clickable(role = Role.Button) { onArticle(id) }
    val label = tr("À découvrir", "Good to know", pl = "Warto wiedzieć", uk = "Варто знати", es = "Para descubrir", de = "Gut zu wissen")

    when (id) {
        "contraception" -> LunaCard(modifier = modifier) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
            Text(contraceptionGuideTitle(), style = MaterialTheme.typography.titleMedium)
            Text(
                contraceptionGuideSummary(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        "endometriose" -> LunaCard(modifier = modifier) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
            Text(tr("Comprendre l'endométriose", "Understanding endometriosis", pl = "Zrozumieć endometriozę", uk = "Розуміння ендометріозу", es = "Entender la endometriosis", de = "Endometriose verstehen"), style = MaterialTheme.typography.titleMedium)
            Text(
                tr("Repères sur les douleurs pelviennes intenses et quand en parler à un soignant.", "Key facts on intense pelvic pain and when to talk to a clinician.", pl = "Najważniejsze informacje o silnym bólu miednicy i o tym, kiedy porozmawiać z lekarzem.", uk = "Орієнтири щодо сильного тазового болю і коли звернутися до лікаря.", es = "Claves sobre el dolor pélvico intenso y cuándo hablarlo con un profesional.", de = "Wichtiges zu starken Beckenschmerzen und wann du mit Fachpersonal sprechen solltest."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        else -> {
            val article = Articles.byId(id) ?: return
            LunaCard(modifier = modifier) {
                Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                Text(article.title, style = MaterialTheme.typography.titleMedium)
                Text(article.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun RecapCard(recap: CycleRecap, onInsights: () -> Unit, onDismiss: () -> Unit) {
    LunaCard {
        Text(tr("Votre cycle qui vient de finir", "Your cycle that just ended", pl = "Cykl, który właśnie się skończył", uk = "Цикл, що щойно завершився", es = "Tu ciclo que acaba de terminar", de = "Dein gerade beendeter Zyklus"), style = MaterialTheme.typography.titleMedium)
        InsightTexts.recapLines(recap).forEach { Bullet(it) }
        HomeActions {
            TextButton(onClick = onDismiss) { Text(tr("Masquer", "Hide", pl = "Ukryj", uk = "Сховати", es = "Ocultar", de = "Ausblenden")) }
            TextButton(onClick = onInsights) { Text(tr("Mes cycles", "My cycles", pl = "Moje cykle", uk = "Мої цикли", es = "Mis ciclos", de = "Meine Zyklen")) }
        }
    }
}

private fun cycleSummary(cycle: CycleState.Known): String {
    if (cycle.inPeriod || cycle.daysLate > 0) return Format.nextPeriod(cycle)
    if (cycle.next.earliest == cycle.next.latest) return "${rangeSentence(cycle)}."
    val from = Format.dayMonth(cycle.next.earliest)
    val to = Format.dayMonth(cycle.next.latest)
    val sameMonth = cycle.next.earliest.year == cycle.next.latest.year &&
        cycle.next.earliest.monthNumber == cycle.next.latest.monthNumber
    val startDay = if (sameMonth) cycle.next.earliest.dayOfMonth.toString() else from
    return tr(
        "Règles probables du $startDay au $to.",
        "Period likely from $from to $to.",
        pl = "Przewidywana miesiączka od $startDay do $to.",
        uk = "Ймовірна менструація з $startDay до $to.",
        es = "Regla probable del $startDay al $to.",
        de = "Periode voraussichtlich $from – $to.",
    )
}

@Composable
private fun CycleOverview(
    cycle: CycleState.Known,
    showFertility: Boolean,
    irregular: Boolean,
    onLog: () -> Unit,
    editing: Boolean,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        CycleRing(
            cycle,
            showFertility = Format.showsFertileWindow(cycle, showFertility, irregular),
            irregular = irregular,
            modifier = Modifier.widthIn(max = 210.dp),
            container = MaterialTheme.colorScheme.background,
        )
        Text(
            cycleSummary(cycle),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        // Affichée en permanence dès que la fenêtre fertile est visible, quel que soit le nombre de cycles.
        if (showFertility) {
            Text(
                tr("Repère de calendrier : ne remplace pas une contraception.", "Calendar estimate: does not replace contraception.", pl = "Szacunek kalendarzowy: nie zastępuje antykoncepcji.", uk = "Календарна оцінка: не замінює контрацепцію.", es = "Estimación de calendario: no sustituye a un anticonceptivo.", de = "Kalenderschätzung: ersetzt keine Verhütung."),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
            )
        }
        LunaButton(
            if (editing) tr("Modifier", "Edit", pl = "Edytuj", uk = "Змінити", es = "Editar", de = "Bearbeiten")
            else tr("Noter", "Log", pl = "Zapisz", uk = "Записати", es = "Anotar", de = "Eintragen"),
            onClick = onLog,
            style = LunaButtonStyle.Accent,
            icon = Icons.Filled.Edit,
        )
    }
}

@Composable
private fun CycleDetails(cycle: CycleState.Known, showFertility: Boolean, irregular: Boolean, onArticle: (String) -> Unit) {
    val predicting = !cycle.inPeriod && cycle.daysLate == 0
    val showWindow = Format.showsFertileWindow(cycle, showFertility, irregular)
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        var expanded by rememberSaveable { mutableStateOf(false) }
        val haptics = rememberHaptics()
        when {
            irregular -> InfoPill(tr("Cycles irréguliers : repères indicatifs", "Irregular cycles: approximate guide only", pl = "Nieregularne cykle: wartości orientacyjne", uk = "Нерегулярні цикли: орієнтовні межі", es = "Ciclos irregulares: referencias orientativas", de = "Unregelmäßige Zyklen: nur Richtwerte"))
            !cycle.inPeriod && cycle.stats.completedCycles < 2 -> InfoPill(tr("Phase estimée", "Estimated phase", pl = "Szacowana faza", uk = "Орієнтовна фаза", es = "Fase estimada", de = "Geschätzte Phase"))
        }
        if (showWindow) {
            Format.fertileWindow(cycle)?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            }
        } else if (showFertility) {
            Format.fertilityNote(cycle, irregular)?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            }
        }
        Text(Format.reliability(cycle.stats.confidence, cycle.stats.completedCycles), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        TextButton(onClick = {
            haptics.selection()
            expanded = !expanded
        }) {
            Text(
                if (expanded) tr("Réduire", "Show less", "Zwiń", "Згорнути", "Mostrar menos", "Einklappen")
                else tr("Détails", "Details", "Szczegóły", "Деталі", "Detalles", "Details"),
            )
        }
        if (!expanded) return@Column
        if (predicting && !irregular && cycle.stats.completedCycles >= 2) {
            val count = cycle.stats.completedCycles
            Muted(tr(
                "Cycles complets enregistrés : $count",
                "Completed cycles recorded: $count",
                "Zapisane pełne cykle: $count",
                "Записано повних циклів: $count",
                "Ciclos completos registrados: $count",
                "Erfasste vollständige Zyklen: $count",
            ))
        }
        CycleRingLegend(cycle.phase, showWindow)
        TextButton(
            onClick = { onArticle("previsions") },
            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
        ) {
            Text(
                tr("Prévisions", "Predictions", "Prognozy", "Прогнози", "Predicciones", "Vorhersagen"),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Format.forecastBasis(cycle)?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeActions(
    arrangement: Arrangement.Horizontal = Arrangement.End,
    content: @Composable () -> Unit,
) {
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = arrangement) { content() }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PhaseHormonesCard(phase: Phase, onArticle: (String) -> Unit = {}) {
    val profile = remember(phase) { PhaseHormoneInfo.profile(phase) }
    var expanded by rememberSaveable { mutableStateOf(false) }

    SectionTitle(tr("Hormones & dynamique du corps", "Hormones & body dynamics", pl = "Hormony i dynamika ciała", uk = "Гормони та динаміка тіла", es = "Hormonas y dinámica del cuerpo", de = "Hormone & Körperdynamik"))
    LunaCard {
        Text(profile.title, style = MaterialTheme.typography.titleMedium)
        Text(profile.hormones.summary, style = MaterialTheme.typography.bodyMedium)
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column {
                Text(tr("Œstrogènes :", "Estrogen:", pl = "Estrogeny:", uk = "Естрогени:", es = "Estrógenos:", de = "Östrogene:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                Text(profile.hormones.estrogen.label, style = MaterialTheme.typography.bodySmall)
            }
            Column {
                Text(tr("Progestérone :", "Progesterone:", pl = "Progesteron:", uk = "Прогестерон:", es = "Progesterona:", de = "Progesteron:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                Text(profile.hormones.progesterone.label, style = MaterialTheme.typography.bodySmall)
            }
            Column {
                Text(tr("LH / FSH :", "LH / FSH:", pl = "LH / FSH:", uk = "ЛГ / ФСГ:", es = "LH / FSH:", de = "LH / FSH:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                Text("${profile.hormones.lh.label} / ${profile.hormones.fsh.label}", style = MaterialTheme.typography.bodySmall)
            }
        }
        if (expanded) {
            Text(tr("Ce que certaines personnes observent :", "What some people notice:", pl = "Co zauważają niektóre osoby:", uk = "Що помічають деякі люди:", es = "Lo que observan algunas personas:", de = "Was manche Menschen beobachten:"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            profile.strengths.forEach { Bullet(it) }
            Text(tr("Défis & ce qui peut gêner :", "Possible challenges:", pl = "Możliwe trudności:", uk = "Можливі труднощі:", es = "Posibles dificultades:", de = "Mögliche Herausforderungen:"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
            profile.challenges.forEach { Bullet(it) }
            Text(tr("Ce qui vous soutient :", "What supports you:", pl = "Co Cię wspiera:", uk = "Що вас підтримує:", es = "Lo que te ayuda:", de = "Was dich unterstützt:"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
            profile.supportAdvice.forEach { Bullet(it) }
        }
        HomeActions(Arrangement.SpaceBetween) {
            TextButton(onClick = { expanded = !expanded }) {
                Text(if (expanded) tr("Moins de détails", "Show less", pl = "Mniej szczegółów", uk = "Менше деталей", es = "Menos detalles", de = "Weniger anzeigen") else tr("Observations & conseils", "Observations & advice", pl = "Obserwacje i porady", uk = "Спостереження й поради", es = "Observaciones y consejos", de = "Beobachtungen & Tipps"))
            }
            TextButton(onClick = { onArticle("cycle") }) {
                Text(tr("Courbe des hormones", "Hormone curve", pl = "Krzywa hormonów", uk = "Крива гормонів", es = "Curva de hormonas", de = "Hormonkurve"))
            }
        }
    }
}

@Composable
private fun AlertCard(alert: AlertKind, onRead: () -> Unit, onDismiss: () -> Unit) {
    LunaCard(container = MaterialTheme.colorScheme.secondaryContainer) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(
                Icons.Filled.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(alert.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
        }
        Text(alert.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
        HomeActions {
            TextButton(onClick = onDismiss) { Text(tr("Masquer", "Hide", pl = "Ukryj", uk = "Сховати", es = "Ocultar", de = "Ausblenden")) }
            TextButton(onClick = onRead) { Text(tr("Quand consulter", "When to see a doctor", pl = "Kiedy iść do lekarza", uk = "Коли звернутися до лікаря", es = "Cuándo consultar", de = "Wann zum Arzt")) }
        }
    }
}

@Composable
private fun PhaseCard(state: AppState, cycle: CycleState.Known, onArticle: (String) -> Unit) {
    val guide = PhaseGuides.forPhase(cycle.phase)
    val pattern = PhasePatterns.compute(state.logs, cycle, cycle.phase)
    var tipOffset by rememberSaveable(cycle.phase, state.today) { mutableStateOf(0) }
    val seenTips = remember(cycle.phase, state.today) { androidx.compose.runtime.mutableStateListOf<String>() }
    val tip = DailyTip.pick(
        guide = guide,
        date = state.today,
        today = state.logs.firstOrNull { it.date == state.today },
        offset = tipOffset,
        excludeTexts = seenTips.toSet(),
    )
    SectionTitle(tr("Ce qui se passe en ce moment", "What is happening right now", pl = "Co się teraz dzieje", uk = "Що відбувається зараз", es = "Lo que está pasando ahora", de = "Was gerade passiert"))
    // Ce qui est propre à la personne passe avant les conseils généraux.
    if (!pattern.isEmpty) {
        LunaCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Filled.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Text(tr("Ce qui revient chez vous", "What comes back for you", pl = "Co u Ciebie powraca", uk = "Що у вас повторюється", es = "Lo que se repite en ti", de = "Was bei dir wiederkehrt"), style = MaterialTheme.typography.titleMedium)
            }
            Text(
                tr("Pendant cette phase, lors de vos cycles précédents, vous avez souvent noté :", "During this phase, in your previous cycles, you often logged:", pl = "W tej fazie, w poprzednich cyklach, często notowałaś:", uk = "У цій фазі в попередніх циклах ви часто записували:", es = "En esta fase, en tus ciclos anteriores, anotaste a menudo:", de = "In dieser Phase hast du in früheren Zyklen oft eingetragen:"),
                style = MaterialTheme.typography.bodyMedium,
            )
            pattern.symptoms.forEach { (symptom, count) -> Bullet(tr("${symptom.label} (${Format.cyclesFr(count)} sur ${pattern.cycles})", "${symptom.label} (${count} of ${pattern.cycles} cycles)", pl = "${symptom.label} (${count} z ${pattern.cycles} cykli)", uk = "${symptom.label} (${count} з ${pattern.cycles} циклів)", es = "${symptom.label} (${count} de ${pattern.cycles} ciclos)", de = "${symptom.label} (${count} von ${pattern.cycles} Zyklen)")) }
            pattern.moods.forEach { (mood, count) -> Bullet(tr("${mood.label} (${Format.cyclesFr(count)} sur ${pattern.cycles})", "${mood.label} (${count} of ${pattern.cycles} cycles)", pl = "${mood.label} (${count} z ${pattern.cycles} cykli)", uk = "${mood.label} (${count} з ${pattern.cycles} циклів)", es = "${mood.label} (${count} de ${pattern.cycles} ciclos)", de = "${mood.label} (${count} von ${pattern.cycles} Zyklen)")) }
        }
    }
    LunaCard {
        Text(guide.name, style = MaterialTheme.typography.titleMedium)
        Text(guide.whatHappens, style = MaterialTheme.typography.bodyMedium)
        if (tip != null) {
            Text(tr("Le conseil du jour", "Tip of the day", pl = "Wskazówka dnia", uk = "Порада дня", es = "Consejo del día", de = "Tipp des Tages"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
            Text(tip.text, style = MaterialTheme.typography.bodyMedium)
        }
        HomeActions(Arrangement.SpaceBetween) {
            if (tip != null && guide.tips.size > 1) {
                TextButton(
                    onClick = {
                        if (tip.fr !in seenTips) {
                            if (seenTips.size >= 4) seenTips.removeAt(0)
                            seenTips.add(tip.fr)
                        }
                        tipOffset += 1
                    },
                ) {
                    Text(tr("Autre repère", "Another tip", pl = "Inna wskazówka", uk = "Інша порада", es = "Otro consejo", de = "Noch ein Tipp"))
                }
            }
            TextButton(onClick = { onArticle(guide.articleId) }) { Text(tr("En savoir plus", "Learn more", pl = "Dowiedz się więcej", uk = "Докладніше", es = "Saber más", de = "Mehr erfahren")) }
        }
    }
    state.anticipation?.let { coming ->
        Muted(InsightTexts.anticipationLine(coming))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SetupOwnCycleDialog(
    today: LocalDate,
    onConfirm: (LocalDate) -> Unit,
    onOpenCalendar: () -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedDay by rememberSaveable { mutableStateOf(today.toEpochDay()) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    val selectedDate = LocalDate.ofEpochDay(selectedDay)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                tr(
                    "Suivre aussi mon propre cycle",
                    "Also track my own cycle",
                    pl = "Śledź również mój własny cykl",
                    uk = "Стежити також за власним циклом",
                    es = "Seguir también mi propio ciclo",
                    de = "Auch meinen eigenen Zyklus begleiten",
                ),
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    tr(
                        "Vous suivez le cycle de votre partenaire. Vous pouvez aussi activer le suivi de votre propre cycle à tout moment.",
                        "You are following your partner's cycle. You can also turn on tracking for your own cycle at any time.",
                        pl = "Obecnie śledzisz cykl partnera. W każdej chwili możesz włączyć śledzenie własnego cyklu.",
                        uk = "Зараз ви стежите за циклом партнера. Ви також можете в будь-який момент увімкнути відстеження власного циклу.",
                        es = "Actualmente sigues el ciclo de tu pareja. También puedes activar el seguimiento de tu propio ciclo en cualquier momento.",
                        de = "Du begleitest aktuell den Zyklus deines Partners. Du kannst die Begleitung deines eigenen Zyklus jederzeit aktivieren.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    tr(
                        "Quel jour ont commencé vos dernières règles ?",
                        "When did your last period start?",
                        pl = "Kiedy rozpoczęła się Twoja ostatnia miesiączka?",
                        uk = "Коли почалася ваша остання менструація?",
                        es = "¿Cuándo empezó tu última menstruación?",
                        de = "Wann hat deine letzte Periode begonnen?",
                    ),
                    style = MaterialTheme.typography.labelLarge,
                )
                LunaButton(
                    tr(
                        "Le ${Format.dayMonth(selectedDate)} (changer)",
                        "${Format.dayMonth(selectedDate)} (change)",
                        pl = "${Format.dayMonth(selectedDate)} (zmień)",
                        uk = "${Format.dayMonth(selectedDate)} (змінити)",
                        es = "${Format.dayMonth(selectedDate)} (cambiar)",
                        de = "${Format.dayMonth(selectedDate)} (ändern)",
                    ),
                    onClick = { showDatePicker = true },
                    style = LunaButtonStyle.Outlined,
                    icon = Icons.Filled.DateRange,
                )
                TextButton(onClick = onOpenCalendar) {
                    Text(
                        tr(
                            "Ouvrir le calendrier complet",
                            "Open full calendar",
                            pl = "Otwórz pełny kalendarz",
                            uk = "Відкрити повний календар",
                            es = "Abrir el calendario completo",
                            de = "Vollständigen Kalender öffnen",
                        ),
                    )
                }
            }
        },
        confirmButton = {
            LunaButton(
                tr(
                    "Activer mon cycle",
                    "Activate my cycle",
                    pl = "Włącz mój cykl",
                    uk = "Увімкнути мій цикл",
                    es = "Activar mi ciclo",
                    de = "Meinen Zyklus aktivieren",
                ),
                onClick = { onConfirm(selectedDate) },
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    tr("Annuler", "Cancel", pl = "Anuluj", uk = "Скасувати", es = "Cancelar", de = "Abbrechen"),
                )
            }
        },
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate.toUtcMillis(),
            selectableDates = remember(today) {
                object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                        val date = localDateFromUtcMillis(utcTimeMillis)
                        return !date.isAfter(today) && date.isAfter(today.minusDays(120))
                    }
                }
            },
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDay = localDateFromUtcMillis(millis).toEpochDay()
                        }
                        showDatePicker = false
                    },
                ) {
                    Text(tr("Valider", "OK", pl = "OK", uk = "OK", es = "Aceptar", de = "OK"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(tr("Annuler", "Cancel", pl = "Anuluj", uk = "Скасувати", es = "Cancelar", de = "Abbrechen"))
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

/** « Mardi 18 novembre, règles, journée notée » : ce que le ruban montre, dit en toutes lettres. */
internal fun dayDescription(date: LocalDate, bleeding: Boolean, logged: Boolean): String {
    val parts = mutableListOf(Format.weekday(date))
    if (bleeding) parts += tr("règles", "period", pl = "miesiączka", uk = "місячні", es = "regla", de = "Periode")
    if (logged) parts += tr("journée notée", "day logged", pl = "dzień zapisany", uk = "день записано", es = "día anotado", de = "Tag eingetragen")
    return parts.joinToString(", ")
}

/** « Mardi 17 novembre, jour 12, règles probables » : une seule phrase par carte de prévision. */
internal fun forecastDescription(date: LocalDate, dayOfCycle: Int, likelyPeriod: Boolean, phaseName: String): String {
    val state = if (likelyPeriod) tr("règles probables", "period likely", pl = "miesiączka prawdopodobna", uk = "імовірні місячні", es = "regla probable", de = "Periode wahrscheinlich") else phaseName
    val day = tr("jour $dayOfCycle", "day $dayOfCycle", pl = "dzień $dayOfCycle", uk = "день $dayOfCycle", es = "día $dayOfCycle", de = "Tag $dayOfCycle")
    return listOf(Format.weekday(date), day, state).filter { it.isNotBlank() }.joinToString(", ")
}
