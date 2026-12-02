package fr.lunaison.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import fr.lunaison.core.content.Articles
import fr.lunaison.core.content.DailyTip
import fr.lunaison.core.content.InsightTexts
import fr.lunaison.core.content.PhaseGuides
import fr.lunaison.core.content.PhaseHormoneInfo
import fr.lunaison.core.content.ShareMessages
import fr.lunaison.core.cycle.AlertKind
import fr.lunaison.core.cycle.CycleConfig
import fr.lunaison.core.cycle.CycleRecap
import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.cycle.Phase
import fr.lunaison.core.cycle.PhasePatterns
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.designsystem.LunaButton
import fr.lunaison.core.designsystem.LunaButtonStyle
import fr.lunaison.core.designsystem.LunaCard
import fr.lunaison.core.designsystem.SectionTitle
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.daysTo
import kotlinx.datetime.LocalDate
import fr.lunaison.core.model.tr
import fr.lunaison.ui.backup.BackupHomeCards
import fr.lunaison.core.model.isAfter
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.plusDays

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
) {
    val cycle = state.cycle
    val todayLog = state.logFor(state.today)
    val paused = state.settings.pausePredictions
    val followedList = state.followedPartnerCycles
    var selectedProfileIndex by rememberSaveable { mutableStateOf(-1) }
    var showPartnerScanner by rememberSaveable { mutableStateOf(false) }
    var scannerTargetIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var showSetupOwnCycle by rememberSaveable { mutableStateOf(false) }

    val effectivePartnerIndex = when {
        followedList.isEmpty() -> null
        selectedProfileIndex in followedList.indices -> selectedProfileIndex
        !paused && cycle is CycleState.Unknown && todayLog.isEmpty -> 0
        else -> null
    }

    Page {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                PageTitle(Format.weekday(state.today))
            }
            if (state.settings.isAdult) {
                androidx.compose.material3.IconButton(onClick = onShare) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = tr("Partager", "Share", pl = "Udostępnij", uk = "Поділитися", es = "Compartir", de = "Teilen"),
                    )
                }
            }
        }

        if (!paused && followedList.isNotEmpty()) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(androidx.compose.foundation.rememberScrollState()),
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
                )
            }
        }

        if (!paused && effectivePartnerIndex != null) {
            val (followed, followedCycle) = followedList[effectivePartnerIndex]
            PartnerSnapshotCard(
                snapshot = followed,
                cycle = followedCycle,
                onRescan = {
                    scannerTargetIndex = effectivePartnerIndex
                    showPartnerScanner = true
                },
                onRemove = {
                    actions.updateSettings { s ->
                        s.copy(followedPartners = s.followedPartners.filterIndexed { i, _ -> i != effectivePartnerIndex })
                    }
                    selectedProfileIndex = -1
                },
                showFertilityWindow = state.settings.isAdult,
            )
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

        RecentDaysStrip(
            today = state.today,
            state = state,
            onDayClick = { date -> onLog(date, false) },
        )

        val lastLoggedDate = remember(state.logs, state.today) {
            state.logs.filter { !it.isEmpty && !it.date.isAfter(state.today) }.maxOfOrNull { it.date }
        }
        val daysSinceLastLog = lastLoggedDate?.daysTo(state.today)
        if (shouldShowReturnWelcomeCard(paused = paused, todayLog = todayLog, daysSinceLastLog = daysSinceLastLog)) {
            LunaCard {
                Text(
                    tr("Ravie de vous revoir", "Good to see you again", pl = "Miło Cię znowu widzieć", uk = "Раді знову вас бачити", es = "Me alegra verte de nuevo", de = "Schön, dich wiederzusehen"),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    tr(
                        "Aucune saisie depuis quelques jours : c'est tout à fait normal. Notez simplement vos dernières règles si vous souhaitez recalibrer vos repères.",
                        "No entries for a few days: that's completely fine. Just log your last period if you'd like to recalibrate your estimates.",
                        pl = "Brak wpisów od kilku dni: to zupełnie normalne. Zanotuj po prostu ostatnią miesiączkę, jeśli chcesz zaktualizować prognozy.",
                        uk = "Кілька днів без записів: це цілком нормально. Просто позначте останню менструацію, якщо хочете уточнити прогнози.",
                        es = "Varios días sin anotar: es totalmente normal. Anota simplemente tu última regla si quieres reajustar tus previsiones.",
                        de = "Seit ein paar Tagen keine Einträge: Das ist völlig in Ordnung. Trag einfach deine letzte Periode ein, wenn du die Vorhersagen anpassen möchtest.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onCalendar) {
                        Text(tr("Mettre à jour au calendrier", "Update in calendar", pl = "Zaktualizuj w kalendarzu", uk = "Оновити в календарі", es = "Actualizar en el calendario", de = "Im Kalender aktualisieren"))
                    }
                }
            }
        }

        when {
            paused -> LunaCard(container = MaterialTheme.colorScheme.primaryContainer) {
                Text(
                    tr("Prévisions en pause", "Predictions paused", pl = "Prognozy wstrzymane", uk = "Прогнози призупинено", es = "Previsiones en pausa", de = "Vorhersagen pausiert"),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    tr("Les estimations de règles sont en pause (grossesse, allaitement ou contraception continue). Vous pouvez continuer à noter vos journées librement.", "Period estimates are paused (pregnancy, breastfeeding, or continuous contraception). You can keep logging your days freely.", pl = "Prognozy miesiączki są wstrzymane (ciąża, karmienie piersią lub antykoncepcja ciągła). Możesz dalej swobodnie notować swoje dni.", uk = "Прогнози місячних призупинено (вагітність, годування груддю або безперервна контрацепція). Ви можете й далі вільно записувати свої дні.", es = "Las estimaciones de la regla están en pausa (embarazo, lactancia o anticoncepción continua). Puedes seguir anotando tus días libremente.", de = "Die Periodenschätzungen sind pausiert (Schwangerschaft, Stillzeit oder durchgehende Verhütung). Du kannst deine Tage weiter frei eintragen."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                TextButton(onClick = { actions.updateSettings { it.copy(pausePredictions = false) } }) {
                    Text(tr("Réactiver les prévisions", "Resume predictions", pl = "Wznów prognozy", uk = "Відновити прогнози", es = "Reanudar previsiones", de = "Vorhersagen fortsetzen"), color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            cycle is CycleState.Unknown -> LunaCard {
                Text(tr("Notez vos dernières règles pour commencer", "Log your last period to get started", pl = "Zanotuj ostatnią miesiączkę, aby zacząć", uk = "Запишіть останні місячні, щоб почати", es = "Anota tu última regla para empezar", de = "Trag deine letzte Periode ein, um zu beginnen"), style = MaterialTheme.typography.titleLarge)
                Text(tr("Dès que Lunaison connaît le début de vos dernières règles, il estime les suivantes.", "As soon as Lunaison knows when your last period started, it estimates the next ones.", pl = "Gdy tylko Lunaison pozna początek ostatniej miesiączki, oszacuje kolejne.", uk = "Щойно Lunaison дізнається, коли почалися останні місячні, він оцінить наступні.", es = "En cuanto Lunaison sepa cuándo empezó tu última regla, estimará las siguientes.", de = "Sobald Lunaison weiß, wann deine letzte Periode begann, schätzt es die nächsten."), style = MaterialTheme.typography.bodyMedium)
                LunaButton(tr("Ouvrir le calendrier", "Open the calendar", pl = "Otwórz kalendarz", uk = "Відкрити календар", es = "Abrir el calendario", de = "Kalender öffnen"), onClick = onCalendar)
            }
            cycle is CycleState.Known -> CycleCard(
                cycle,
                // Fenêtre fertile estimée : adultes seulement, et seulement si la personne l'a activée.
                showFertility = state.settings.showFertility && state.settings.isAdult,
                onArticle = onArticle,
            )
        }

        // Actions du jour.
        val inPeriod = (cycle as? CycleState.Known)?.inPeriod == true
        if (!paused && !inPeriod && todayLog.flow?.isBleeding != true) {
            LunaButton(
                tr("Mes règles ont commencé", "My period has started", pl = "Zaczęła się miesiączka", uk = "Місячні почалися", es = "Me ha venido la regla", de = "Meine Periode hat begonnen"),
                onClick = {
                    actions.startPeriod(todayLog)
                    onLog(state.today, true)
                },
                style = LunaButtonStyle.Accent,
                icon = Icons.Filled.Add,
            )
        }
        LunaButton(
            if (todayLog.isEmpty) tr("Noter ma journée", "Log my day", pl = "Zanotuj mój dzień", uk = "Записати мій день", es = "Anotar mi día", de = "Meinen Tag eintragen") else tr("Modifier ma journée", "Edit my day", pl = "Edytuj mój dzień", uk = "Змінити мій день", es = "Editar mi día", de = "Meinen Tag bearbeiten"),
            onClick = { onLog(state.today, false) },
            style = LunaButtonStyle.Primary,
            icon = Icons.Filled.Edit,
        )
        if (!todayLog.isEmpty) TodaySummary(todayLog, state.settings.reminders.medicationLabel)
        if (shouldShowDifficultDayCard(todayLog)) {
            LunaCard(container = MaterialTheme.colorScheme.secondaryContainer) {
                Text(
                    tr("Journée difficile", "Tough day", pl = "Trudny dzień", uk = "Важкий день", es = "Día difícil", de = "Schwieriger Tag"),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                    tr(
                        "Prenez soin de vous aujourd'hui. Vous pouvez souffler un instant ou prévenir un proche.",
                        "Take care of yourself today. You can take a breathing break or let someone close know.",
                        pl = "Zadbaj dziś o siebie. Możesz chwilę odetchnąć albo dać znać bliskiej osobie.",
                        uk = "Подбайте сьогодні про себе. Можна трохи перепочити або повідомити близьку людину.",
                        es = "Cuídate hoy. Puedes tomarte un respiro o avisar a alguien cercano.",
                        de = "Pass heute gut auf dich auf. Du kannst kurz durchatmen oder einer nahestehenden Person Bescheid geben.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }

        // Ce qui demande une attention (retard, alerte, récap) passe avant le partage et le contenu éducatif.
        if (!paused && (cycle as? CycleState.Known)?.possiblePregnancyHint == true) {
            LunaCard {
                Text(tr("Retard prolongé : à savoir", "Extended delay: good to know", pl = "Dłuższe opóźnienie: warto wiedzieć", uk = "Тривала затримка: варто знати", es = "Retraso prolongado: conviene saberlo", de = "Längere Verspätung: gut zu wissen"), style = MaterialTheme.typography.titleMedium)
                Text(
                    tr("Un retard peut venir du stress, d'un changement de rythme, d'une maladie ou d'une grossesse. En cas de rapport susceptible d'entraîner une grossesse, un test urinaire est fiable dès le premier jour de retard présumé (ou 3 semaines après le rapport).", "A delay can be caused by stress, a change in routine, illness, or pregnancy. If pregnancy is possible, a home urine test is reliable from the first day of a missed period (or 3 weeks after intercourse).", pl = "Opóźnienie może wynikać ze stresu, zmiany rytmu dnia, choroby lub ciąży. Jeśli ciąża jest możliwa, test z moczu jest wiarygodny od pierwszego dnia spodziewanej miesiączki (lub 3 tygodnie po stosunku).", uk = "Затримка може бути спричинена стресом, зміною режиму, хворобою або вагітністю. Якщо вагітність можлива, тест на сечу надійний з першого дня очікуваних місячних (або через 3 тижні після статевого акту).", es = "Un retraso puede deberse al estrés, a un cambio de rutina, a una enfermedad o a un embarazo. Si es posible un embarazo, un test de orina es fiable desde el primer día de retraso (o 3 semanas después de la relación).", de = "Eine Verspätung kann durch Stress, einen veränderten Alltag, Krankheit oder eine Schwangerschaft entstehen. Ist eine Schwangerschaft möglich, ist ein Urintest ab dem ersten Tag der ausgebliebenen Periode zuverlässig (oder 3 Wochen nach dem Geschlechtsverkehr)."),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { actions.updateSettings { it.copy(pausePredictions = true) } }) {
                        Text(tr("Mettre les prévisions en pause", "Pause predictions", pl = "Wstrzymaj prognozy", uk = "Призупинити прогнози", es = "Pausar previsiones", de = "Vorhersagen pausieren"))
                    }
                    TextButton(onClick = { onArticle("consulter") }) {
                        Text(tr("En savoir plus", "Learn more", pl = "Dowiedz się więcej", uk = "Докладніше", es = "Saber más", de = "Mehr erfahren"))
                    }
                }
            }
        }

        state.alerts.forEach { alert ->
            AlertCard(
                alert = alert,
                onRead = { onArticle(alert.articleId) },
                onDismiss = {
                    actions.updateSettings { it.copy(dismissedAlerts = it.dismissedAlerts + (alert to state.today)) }
                },
            )
        }

        state.recap?.let { recap ->
            RecapCard(
                recap = recap,
                onInsights = onInsights,
                onDismiss = { actions.updateSettings { it.copy(recapSeen = recap.record.start) } },
            )
        }

        BackupHomeCards(
            loggedDays = state.logs.count { !it.isEmpty },
            today = state.today,
            onOpenSettings = onBackupSettings,
        )

        if (state.settings.isAdult) {
            val partner = state.settings.partner
            val shareLabel = if (partner != null) tr("Prévenir ${partner.name}", "Let ${partner.name} know", pl = "Daj znać: ${partner.name}", uk = "Повідомити: ${partner.name}", es = "Avisar a ${partner.name}", de = "${partner.name} Bescheid geben") else tr("Partager", "Share", pl = "Udostępnij", uk = "Поділитися", es = "Compartir", de = "Teilen")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LunaButton(
                    tr("Respirer", "Breathe", pl = "Oddychaj", uk = "Дихати", es = "Respirar", de = "Atmen"),
                    onClick = onBreathe,
                    style = LunaButtonStyle.Outlined,
                    modifier = Modifier.weight(1f),
                )
                LunaButton(
                    shareLabel,
                    onClick = onShare,
                    style = LunaButtonStyle.Outlined,
                    icon = Icons.Filled.Share,
                    modifier = Modifier.weight(1f),
                )
            }
            if (followedList.isEmpty()) {
                LunaButton(
                    tr("Suivre un cycle partenaire", "Follow a partner's cycle", pl = "Śledź cykl partnerki", uk = "Стежити за циклом партнерки", es = "Seguir el ciclo de tu pareja", de = "Zyklus der Partnerin verfolgen"),
                    onClick = {
                        scannerTargetIndex = null
                        showPartnerScanner = true
                    },
                    style = LunaButtonStyle.Quiet,
                    icon = Icons.Filled.Favorite,
                )
            }
            if (showPartnerScanner) {
                val targetIdx = scannerTargetIndex
                val existing = targetIdx?.let { followedList.getOrNull(it)?.first }
                QrScannerDialog(
                    existingPartner = existing,
                    onScanned = { scanned ->
                        showPartnerScanner = false
                        actions.updateSettings { s ->
                            val updated = s.followedPartners.toMutableList()
                            if (targetIdx != null && targetIdx in updated.indices) {
                                updated[targetIdx] = scanned
                            } else {
                                updated.add(scanned)
                            }
                            s.copy(followedPartners = updated)
                        }
                        if (targetIdx == null) {
                            selectedProfileIndex = followedList.size
                        }
                    },
                    onDismiss = { showPartnerScanner = false },
                )
            }
        } else {
            LunaButton(
                tr("Respirer", "Breathe", pl = "Oddychaj", uk = "Дихати", es = "Respirar", de = "Atmen"),
                onClick = onBreathe,
                style = LunaButtonStyle.Outlined,
            )
        }

        if (!paused && cycle is CycleState.Known) {
            val pages = listOf(
                tr("Aujourd'hui", "Today", pl = "Dziś", uk = "Сьогодні", es = "Hoy", de = "Heute"),
                tr("7 prochains jours", "Next 7 days", pl = "Kolejne 7 dni", uk = "Наступні 7 днів", es = "Próximos 7 días", de = "Nächste 7 Tage"),
                tr("Hormones", "Hormones", pl = "Hormony", uk = "Гормони", es = "Hormonas", de = "Hormone"),
            )
            val pagerState = rememberPagerState(pageCount = { pages.size })
            val scope = rememberCoroutineScope()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f, fill = false)) {
                    pages.forEachIndexed { idx, label ->
                        val selected = pagerState.currentPage == idx
                        // Rôle Tab et cible de 48 dp : un lecteur d'écran annonce « onglet, sélectionné ».
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .selectable(selected = selected, role = Role.Tab) { scope.launch { pagerState.animateScrollToPage(idx) } },
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    pages.indices.forEach { idx ->
                        val selected = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (selected) 16.dp else 6.dp)
                                .background(
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = CircleShape,
                                ),
                        )
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                pageSpacing = 12.dp,
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth(),
            ) { page ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    when (page) {
                        0 -> PhaseCard(state, cycle, onArticle)
                        1 -> UpcomingForecastCard(cycle)
                        else -> PhaseHormonesCard(cycle.phase, onArticle)
                    }
                }
            }
            if (cycle.stats.completedCycles >= CycleConfig.MIN_CYCLES_FOR_STATS) {
                LunaButton(tr("Mes cycles", "My cycles", pl = "Moje cykle", uk = "Мої цикли", es = "Mis ciclos", de = "Meine Zyklen"), onClick = onInsights, style = LunaButtonStyle.Quiet, icon = Icons.Filled.DateRange)
            }
        }

        DiscoverGuideCard(state = state, actions = actions, onArticle = onArticle)
    }
}

internal data class DiscoverGuidePick(val id: String, val isContextual: Boolean)

internal fun shouldShowReturnWelcomeCard(paused: Boolean, todayLog: DayLog, daysSinceLastLog: Int?): Boolean =
    !paused && todayLog.isEmpty && daysSinceLastLog != null && daysSinceLastLog >= 10

internal fun shouldShowDifficultDayCard(todayLog: DayLog): Boolean =
    todayLog.pain == Pain.SEVERE

internal fun pickDiscoverGuide(
    today: LocalDate,
    recentStrongPain: Boolean,
    irregularCyclesMode: Boolean,
    todayPain: Pain?,
    knownPhase: Phase?,
    articleLastShown: Map<String, LocalDate>,
    cooldownDays: Long = AppSettings.ARTICLE_COOLDOWN_DAYS,
): DiscoverGuidePick {
    fun isEligible(id: String): Boolean {
        val last = articleLastShown[id] ?: return true
        if (last == today || last.isAfter(today)) return true
        return last.plusDays(cooldownDays) <= today
    }

    val contextualIds = buildList {
        if (recentStrongPain) add("endometriose")
        if (irregularCyclesMode) add("perimenopause")
        if (todayPain == Pain.MODERATE || todayPain == Pain.SEVERE) add("douleurs")
        if (knownPhase == Phase.LUTEAL) add("spm")
        if (knownPhase == Phase.MENSTRUAL) add("protections")
    }
    contextualIds.firstOrNull(::isEligible)?.let { return DiscoverGuidePick(it, isContextual = true) }

    val featuredIds = listOf("cycle", "protections", "douleurs", "spm", "symptothermie", "transitions", "alimentation", "entourage")
    val startIndex = ((today.toEpochDays() % featuredIds.size) + featuredIds.size).toInt() % featuredIds.size
    val rotated = featuredIds.indices.map { offset -> featuredIds[(startIndex + offset) % featuredIds.size] }
    rotated.firstOrNull(::isEligible)?.let { return DiscoverGuidePick(it, isContextual = false) }

    val oldest = (contextualIds + rotated).distinct().minByOrNull { articleLastShown[it] ?: LocalDate(1970, 1, 1) }
        ?: featuredIds.first()
    return DiscoverGuidePick(oldest, isContextual = oldest in contextualIds)
}

@Composable
private fun DiscoverGuideCard(state: AppState, actions: Actions, onArticle: (String) -> Unit) {
    val todayLog = state.logFor(state.today)
    val recentStrongPain = state.logs.takeLast(14).count { it.pain == Pain.MODERATE || it.pain == Pain.SEVERE } >= 3
    val knownPhase = (state.cycle as? CycleState.Known)?.phase
    val pick = pickDiscoverGuide(
        today = state.today,
        recentStrongPain = recentStrongPain,
        irregularCyclesMode = state.settings.irregularCyclesMode,
        todayPain = todayLog.pain,
        knownPhase = knownPhase,
        articleLastShown = state.settings.articleLastShown,
    )

    LaunchedEffect(pick.id, state.today) {
        if (state.settings.articleLastShown[pick.id] != state.today) {
            actions.updateSettings { it.copy(articleLastShown = it.articleLastShown + (pick.id to state.today)) }
        }
    }

    val label = if (pick.isContextual) {
        tr("Lecture recommandée", "Recommended reading", pl = "Polecana lektura", uk = "Рекомендоване читання", es = "Lectura recomendada", de = "Leseempfehlung")
    } else {
        tr("À découvrir", "Good to know", pl = "Warto wiedzieć", uk = "Варто знати", es = "Para descubrir", de = "Gut zu wissen")
    }

    when (pick.id) {
        "endometriose" -> LunaCard(modifier = Modifier.clickable { onArticle("endometriose") }) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
            Text(tr("Comprendre l'endométriose", "Understanding endometriosis", pl = "Zrozumieć endometriozę", uk = "Розуміння ендометріозу", es = "Entender la endometriosis", de = "Endometriose verstehen"), style = MaterialTheme.typography.titleMedium)
            Text(
                tr("Repères sur les douleurs pelviennes intenses et quand en parler à un soignant.", "Key facts on intense pelvic pain and when to talk to a clinician.", pl = "Najważniejsze informacje o silnym bólu miednicy i o tym, kiedy porozmawiać z lekarzem.", uk = "Орієнтири щодо сильного тазового болю і коли звернутися до лікаря.", es = "Claves sobre el dolor pélvico intenso y cuándo hablarlo con un profesional.", de = "Wichtiges zu starken Beckenschmerzen und wann du mit Fachpersonal sprechen solltest."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        "perimenopause" -> LunaCard(modifier = Modifier.clickable { onArticle("perimenopause") }) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
            Text(tr("Cycles irréguliers et périménopause", "Irregular cycles and perimenopause", pl = "Nieregularne cykle i perimenopauza", uk = "Нерегулярні цикли та перименопауза", es = "Ciclos irregulares y perimenopausia", de = "Unregelmäßige Zyklen und Perimenopause"), style = MaterialTheme.typography.titleMedium)
            Text(
                tr("Pourquoi les cycles varient et comment lire les signaux hormonaux.", "Why cycles vary and how to read hormonal shifts.", pl = "Dlaczego cykle się różnią i jak odczytywać sygnały hormonalne.", uk = "Чому цикли змінюються і як читати гормональні сигнали.", es = "Por qué varían los ciclos y cómo leer las señales hormonales.", de = "Warum Zyklen schwanken und wie man hormonelle Signale liest."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        else -> {
            val article = Articles.byId(pick.id) ?: return
            LunaCard(modifier = Modifier.clickable { onArticle(article.id) }) {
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
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onDismiss) { Text(tr("Masquer", "Hide", pl = "Ukryj", uk = "Сховати", es = "Ocultar", de = "Ausblenden")) }
            TextButton(onClick = onInsights) { Text(tr("Mes cycles", "My cycles", pl = "Moje cykle", uk = "Мої цикли", es = "Mis ciclos", de = "Meine Zyklen")) }
        }
    }
}

@Composable
private fun CycleCard(cycle: CycleState.Known, showFertility: Boolean, onArticle: (String) -> Unit) {
    val phaseName = Format.phaseName(cycle.phase)
    LunaCard(container = MaterialTheme.colorScheme.primaryContainer) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.defaultMinSize(minWidth = 84.dp, minHeight = 84.dp)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(8.dp).clearAndSetSemantics { contentDescription = tr("Jour ${cycle.dayOfCycle} du cycle", "Cycle day ${cycle.dayOfCycle}", pl = "Dzień cyklu ${cycle.dayOfCycle}", uk = "День циклу ${cycle.dayOfCycle}", es = "Día ${cycle.dayOfCycle} del ciclo", de = "Zyklustag ${cycle.dayOfCycle}") },
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(tr("Jour", "Day", pl = "Dzień", uk = "День", es = "Día", de = "Tag"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimary)
                        Text("${cycle.dayOfCycle}", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
            Column {
                Text(phaseName, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                if (!cycle.inPeriod && cycle.stats.completedCycles < 2) {
                    Text(tr("Phase estimée", "Estimated phase", pl = "Szacowana faza", uk = "Орієнтовна фаза", es = "Fase estimada", de = "Geschätzte Phase"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
        Text(Format.nextPeriod(cycle), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
        if (!cycle.inPeriod && cycle.daysLate == 0) {
            Text(Format.range(cycle), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            if (showFertility) {
                Text(Format.fertileWindow(cycle), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }

        // Affichée en permanence dès que la fenêtre fertile est visible, quel que soit le nombre de cycles.
        if (showFertility) {
            Text(
                tr("Repère de calendrier : ne remplace pas une contraception.", "Calendar estimate: does not replace contraception.", pl = "Szacunek kalendarzowy: nie zastępuje antykoncepcji.", uk = "Календарна оцінка: не замінює контрацепцію.", es = "Estimación de calendario: no sustituye a un anticonceptivo.", de = "Kalenderschätzung: ersetzt keine Verhütung."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Text(Format.confidence(cycle.stats.confidence), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
        if (!cycle.inPeriod && cycle.daysLate == 0) {
            TextButton(onClick = { onArticle("previsions") }) {
                Text(tr("Pourquoi cette plage ?", "Why this range?", pl = "Skąd ten przedział?", uk = "Чому такий діапазон?", es = "¿Por qué este intervalo?", de = "Warum dieser Zeitraum?"), color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
    }
}

@Composable
private fun UpcomingForecastCard(cycle: CycleState.Known) {
    val forecasts = remember(cycle) { cycle.upcomingDayForecasts(7) }
    SectionTitle(tr("Dans les 7 prochains jours", "In the next 7 days", pl = "W ciągu najbliższych 7 dni", uk = "Протягом наступних 7 днів", es = "En los próximos 7 días", de = "In den nächsten 7 Tagen"))
    LunaCard {
        Text(
            tr("Phases estimées à partir de vos cycles notés ; elles peuvent varier.", "Phases estimated from the cycles you logged; they may vary.", pl = "Fazy szacowane na podstawie zapisanych cykli; mogą się zmieniać.", uk = "Фази оцінено за записаними циклами; вони можуть відрізнятися.", es = "Fases estimadas a partir de los ciclos anotados; pueden variar.", de = "Phasen geschätzt aus den eingetragenen Zyklen; sie können abweichen."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        // Largeur identique pour les 7 jours (elle suit la taille de police), hauteur commune : la rangée reste alignée et aucun texte n'est coupé.
        val itemWidth = (140 * LocalDensity.current.fontScale.coerceIn(1f, 2f)).dp
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .height(IntrinsicSize.Max)
                .horizontalScroll(rememberScrollState()),
        ) {
            forecasts.forEach { f ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (f.inLikelyPeriod) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .width(itemWidth)
                        .fillMaxHeight()
                        .semantics(mergeDescendants = true) {
                            contentDescription = forecastDescription(f.date, f.dayOfCycle, f.inLikelyPeriod, Format.phaseName(f.phase))
                        },
                ) {
                    Column(
                        Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(Format.dayOfWeek(f.date), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                        Text(Format.dayMonth(f.date), style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                        Text(
                            tr("Jour ${f.dayOfCycle} du cycle", "Cycle day ${f.dayOfCycle}", pl = "Dzień cyklu ${f.dayOfCycle}", uk = "День циклу ${f.dayOfCycle}", es = "Día ${f.dayOfCycle} del ciclo", de = "Zyklustag ${f.dayOfCycle}"),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                        )
                        Text(forecastStateLabel(f.inLikelyPeriod, Format.phaseName(f.phase)), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@Composable
private fun PhaseHormonesCard(phase: Phase, onArticle: (String) -> Unit = {}) {
    val profile = remember(phase) { PhaseHormoneInfo.profile(phase) }
    var expanded by rememberSaveable { mutableStateOf(false) }

    SectionTitle(tr("Hormones & dynamique du corps", "Hormones & body dynamics", pl = "Hormony i dynamika ciała", uk = "Гормони та динаміка тіла", es = "Hormonas y dinámica del cuerpo", de = "Hormone & Körperdynamik"))
    LunaCard {
        Text(profile.title, style = MaterialTheme.typography.titleMedium)
        Text(profile.hormones.summary, style = MaterialTheme.typography.bodyMedium)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) {
                Text(tr("Œstrogènes :", "Estrogen:", pl = "Estrogeny:", uk = "Естрогени:", es = "Estrógenos:", de = "Östrogene:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                Text(profile.hormones.estrogen.label, style = MaterialTheme.typography.bodySmall)
            }
            Column(Modifier.weight(1f)) {
                Text(tr("Progestérone :", "Progesterone:", pl = "Progesteron:", uk = "Прогестерон:", es = "Progesterona:", de = "Progesteron:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                Text(profile.hormones.progesterone.label, style = MaterialTheme.typography.bodySmall)
            }
            Column(Modifier.weight(1f)) {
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
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = { expanded = !expanded }, modifier = Modifier.weight(1f, fill = false)) {
                Text(if (expanded) tr("Moins de détails", "Show less", pl = "Mniej szczegółów", uk = "Менше деталей", es = "Menos detalles", de = "Weniger anzeigen") else tr("Observations & conseils", "Observations & advice", pl = "Obserwacje i porady", uk = "Спостереження й поради", es = "Observaciones y consejos", de = "Beobachtungen & Tipps"))
            }
            TextButton(onClick = { onArticle("cycle") }, modifier = Modifier.weight(1f, fill = false)) {
                Text(tr("Courbe des hormones", "Hormone curve", pl = "Krzywa hormonów", uk = "Крива гормонів", es = "Curva de hormonas", de = "Hormonkurve"))
            }
        }
    }
}

@Composable
private fun TodaySummary(log: DayLog, medicationLabel: String = "") {
    val parts = buildList {
        log.flow?.let { add(tr("Flux : ${it.label.lowercase()}", "Flow: ${it.label.lowercase()}", pl = "Krwawienie: ${it.label.lowercase()}", uk = "Виділення: ${it.label.lowercase()}", es = "Flujo: ${it.label.lowercase()}", de = "Blutung: ${it.label.lowercase()}")) }
        log.pain?.let { add(tr("Douleur : ${it.label.lowercase()}", "Pain: ${it.label.lowercase()}", pl = "Ból: ${it.label.lowercase()}", uk = "Біль: ${it.label.lowercase()}", es = "Dolor: ${it.label.lowercase()}", de = "Schmerz: ${it.label.lowercase()}")) }
        if (log.symptoms.isNotEmpty()) add(log.symptoms.joinToString(", ") { it.label.lowercase() })
        if (log.moods.isNotEmpty()) add(tr("Humeur : ", "Mood: ", pl = "Nastrój: ", uk = "Настрій: ", es = "Estado de ánimo: ", de = "Stimmung: ") + log.moods.joinToString(", ") { it.label.lowercase() })
        val pill = log.pillStatus
        if (pill != null) {
            add(tr("Pilule : ${pill.label.lowercase()}", "Pill: ${pill.label.lowercase()}", pl = "Tabletka: ${pill.label.lowercase()}", uk = "Таблетка: ${pill.label.lowercase()}", es = "Píldora: ${pill.label.lowercase()}", de = "Pille: ${pill.label.lowercase()}"))
        } else if (log.medicationTaken) {
            val label = medicationLabel.trim().ifBlank { tr("contraception ou traitement", "contraception or medication", pl = "antykoncepcja lub lek", uk = "контрацепція або ліки", es = "anticonceptivo o tratamiento", de = "Verhütung oder Medikament") }
            add(tr("Pris aujourd'hui : $label", "Taken today: $label", pl = "Przyjęte dziś: $label", uk = "Прийнято сьогодні: $label", es = "Tomado hoy: $label", de = "Heute genommen: $label"))
        }
        if (log.medications.isNotEmpty()) add(tr("Médicaments : ", "Medications: ", pl = "Leki: ", uk = "Ліки: ", es = "Medicamentos: ", de = "Medikamente: ") + log.medications.joinToString(", ") { it.label.lowercase() })
        log.weight?.let { add(tr("Poids : ${ReportText.decimal(it.toDouble())} kg", "Weight: ${ReportText.decimal(it.toDouble())} kg", pl = "Waga: ${ReportText.decimal(it.toDouble())} kg", uk = "Вага: ${ReportText.decimal(it.toDouble())} кг", es = "Peso: ${ReportText.decimal(it.toDouble())} kg", de = "Gewicht: ${ReportText.decimal(it.toDouble())} kg")) }
        if (log.intimacy.isNotEmpty()) add(tr("Intimité : ", "Intimacy: ", pl = "Intymność: ", uk = "Інтимність: ", es = "Intimidad: ", de = "Intimität: ") + log.intimacy.joinToString(", ") { it.label.lowercase() })
        log.libido?.let { add(tr("Désir : ${it.label.lowercase()}", "Desire: ${it.label.lowercase()}", pl = "Pożądanie: ${it.label.lowercase()}", uk = "Бажання: ${it.label.lowercase()}", es = "Deseo: ${it.label.lowercase()}", de = "Lust: ${it.label.lowercase()}")) }
        log.mucus?.let { add(tr("Glaire : ${it.label.lowercase()}", "Mucus: ${it.label.lowercase()}", pl = "Śluz: ${it.label.lowercase()}", uk = "Слиз: ${it.label.lowercase()}", es = "Flujo cervical: ${it.label.lowercase()}", de = "Zervixschleim: ${it.label.lowercase()}")) }
        log.basalTemperature?.let { add(tr("Température : ${ReportText.decimal(it.toDouble())} °C", "Temperature: ${ReportText.decimal(it.toDouble())} °C", pl = "Temperatura: ${ReportText.decimal(it.toDouble())} °C", uk = "Температура: ${ReportText.decimal(it.toDouble())} °C", es = "Temperatura: ${ReportText.decimal(it.toDouble())} °C", de = "Temperatur: ${ReportText.decimal(it.toDouble())} °C")) }
    }
    LunaCard {
        Text(tr("Noté aujourd'hui", "Logged today", pl = "Zanotowane dziś", uk = "Записано сьогодні", es = "Anotado hoy", de = "Heute eingetragen"), style = MaterialTheme.typography.titleMedium)
        parts.forEach { Bullet(it.replaceFirstChar { c -> c.uppercase() }) }
        if (log.note.isNotBlank()) Muted(log.note)
    }
}

@Composable
private fun AlertCard(alert: AlertKind, onRead: () -> Unit, onDismiss: () -> Unit) {
    LunaCard(container = MaterialTheme.colorScheme.secondaryContainer) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
            Text(alert.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
        }
        Text(alert.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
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
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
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
    var selectedDate by remember { mutableStateOf(today) }
    var showDatePicker by remember { mutableStateOf(false) }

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
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    tr(
                        "Vous suivez actuellement le cycle de votre partenaire. Vous pouvez également activer le suivi de votre propre cycle à tout moment.",
                        "You are currently following your partner's cycle. You can also activate tracking for your own cycle at any time.",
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
                            selectedDate = localDateFromUtcMillis(millis)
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

/** Ruban des jours récents sur l'accueil permettant de visualiser et noter les jours en 1 tap avec swipe par semaine. */
@Composable
private fun RecentDaysStrip(
    today: LocalDate,
    state: AppState,
    onDayClick: (LocalDate) -> Unit,
) {
    var weekOffset by rememberSaveable { mutableIntStateOf(0) }
    var totalDrag by remember { mutableFloatStateOf(0f) }
    val startOffset = 6 + weekOffset * 7
    val endOffset = weekOffset * 7
    val days = remember(today, weekOffset) { (startOffset downTo endOffset).map { today.minusDays(it.toLong()) } }
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(weekOffset) {
                detectHorizontalDragGestures(
                    onDragStart = { totalDrag = 0f },
                    onDragEnd = {
                        if (totalDrag < -50f && weekOffset > 0) {
                            weekOffset--
                        } else if (totalDrag > 50f && weekOffset < 8) {
                            weekOffset++
                        }
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        totalDrag += dragAmount
                    }
                )
            }
            .padding(vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Les boutons doublent le balayage, qui n'est pas possible à tous les doigts ni avec un lecteur d'écran.
            IconButton(onClick = { if (weekOffset < 8) weekOffset++ }, enabled = weekOffset < 8) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = tr("Semaine précédente", "Previous week", pl = "Poprzedni tydzień", uk = "Попередній тиждень", es = "Semana anterior", de = "Vorherige Woche"),
                )
            }
            Text(
                if (weekOffset == 0) {
                    tr("7 derniers jours", "Last 7 days", pl = "Ostatnie 7 dni", uk = "Останні 7 днів", es = "Últimos 7 días", de = "Letzte 7 Tage")
                } else {
                    "${Format.dayMonth(days.first())} – ${Format.dayMonth(days.last())}"
                },
                style = MaterialTheme.typography.labelMedium,
                color = colors.primary,
                modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
                textAlign = TextAlign.Center,
            )
            if (weekOffset > 0) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .widthIn(min = 48.dp)
                        .clickable(role = Role.Button) { weekOffset = 0 },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        tr("Aujourd'hui", "Today", pl = "Dzisiaj", uk = "Сьогодні", es = "Hoy", de = "Heute"),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.secondary,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                }
            }
            IconButton(onClick = { if (weekOffset > 0) weekOffset-- }, enabled = weekOffset > 0) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = tr("Semaine suivante", "Next week", pl = "Następny tydzień", uk = "Наступний тиждень", es = "Semana siguiente", de = "Nächste Woche"),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            days.forEach { date ->
                val isToday = date == today
                val log = state.logFor(date)
                val hasBleeding = log.flow?.isBleeding == true
                val hasOtherLog = !log.isEmpty && !hasBleeding

                val shortWeekday = Format.narrowWeekday(date)

                val containerColor = when {
                    isToday -> colors.primaryContainer
                    hasBleeding -> colors.secondaryContainer.copy(alpha = 0.7f)
                    hasOtherLog -> colors.surfaceVariant.copy(alpha = 0.7f)
                    else -> colors.surfaceVariant.copy(alpha = 0.35f)
                }
                val contentColor = when {
                    isToday -> colors.onPrimaryContainer
                    hasBleeding -> colors.onSecondaryContainer
                    else -> colors.onSurfaceVariant
                }

                Surface(
                    onClick = { onDayClick(date) },
                    shape = RoundedCornerShape(12.dp),
                    color = containerColor,
                    border = if (isToday) BorderStroke(1.5.dp, colors.primary) else null,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .minimumInteractiveComponentSize()
                        .semantics { contentDescription = dayDescription(date, hasBleeding, !log.isEmpty) },
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        Text(
                            shortWeekday,
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor.copy(alpha = 0.75f),
                        )
                        Text(
                            date.dayOfMonth.toString(),
                            style = MaterialTheme.typography.titleSmall,
                            color = contentColor,
                        )
                        // Deux formes, pas seulement deux couleurs : disque = règles, carré = journée notée.
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(
                                    color = when {
                                        hasBleeding -> colors.secondary
                                        hasOtherLog -> colors.primary
                                        else -> Color.Transparent
                                    },
                                    shape = if (hasBleeding) CircleShape else RoundedCornerShape(1.dp),
                                ),
                        )
                    }
                }
            }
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

/** Libellé affiché sur la carte de prévision : « Règles probables » les jours de règles attendues, sinon le nom de la phase. */
internal fun forecastStateLabel(likelyPeriod: Boolean, phaseName: String): String =
    if (likelyPeriod) tr("Règles probables", "Period likely", pl = "Miesiączka prawdopodobna", uk = "Імовірні місячні", es = "Regla probable", de = "Periode wahrscheinlich") else phaseName

/** « Mardi 17 novembre, jour 12, règles probables » : une seule phrase par carte de prévision. */
internal fun forecastDescription(date: LocalDate, dayOfCycle: Int, likelyPeriod: Boolean, phaseName: String): String {
    val state = if (likelyPeriod) tr("règles probables", "period likely", pl = "miesiączka prawdopodobna", uk = "імовірні місячні", es = "regla probable", de = "Periode wahrscheinlich") else phaseName
    val day = tr("jour $dayOfCycle", "day $dayOfCycle", pl = "dzień $dayOfCycle", uk = "день $dayOfCycle", es = "día $dayOfCycle", de = "Tag $dayOfCycle")
    return listOf(Format.weekday(date), day, state).filter { it.isNotBlank() }.joinToString(", ")
}
