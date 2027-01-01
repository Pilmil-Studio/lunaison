package fr.lunaison.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.lunaison.core.designsystem.ChoiceChips
import fr.lunaison.core.designsystem.LunaButton
import fr.lunaison.core.designsystem.LunaButtonStyle
import fr.lunaison.core.designsystem.SegmentedChoice
import fr.lunaison.core.designsystem.rememberHaptics
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.data.chosenLogSections
import fr.lunaison.core.data.logSectionsByUsage
import fr.lunaison.core.data.visibleLogSections
import fr.lunaison.core.model.LogSection
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.IntimacyKind
import fr.lunaison.core.model.Wellbeing
import fr.lunaison.core.model.rate
import fr.lunaison.core.model.DayTag
import fr.lunaison.core.model.PainDetailGroup
import fr.lunaison.core.model.togglePainDetail
import fr.lunaison.core.model.Libido
import fr.lunaison.core.model.MedicationKind
import fr.lunaison.core.model.Mood
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.PillStatus
import fr.lunaison.core.model.Symptom
import kotlinx.datetime.LocalDate
import kotlin.math.roundToInt
import fr.lunaison.core.model.tr
import fr.lunaison.core.model.isBefore
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.plusDays

/**
 * Saisie d'une journée : tout est facultatif et se fait sans clavier, sauf la note.
 * On peut remplir n'importe quel jour passé, sans reproche pour les oublis.
 */
@Composable
fun LogScreen(
    state: AppState,
    initialDate: LocalDate,
    periodStart: Boolean,
    onSave: (DayLog) -> Unit,
    onBack: () -> Unit,
    /** Enregistre sans quitter l'écran (changement de jour avec des modifications en cours). */
    onPersist: (DayLog) -> Unit = {},
    /** Modifie les réglages (choix des sections à noter). */
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit = {},
) {
    var dateIso by rememberSaveable(initialDate) { mutableStateOf(initialDate.toString()) }
    val date = remember(dateIso) { LocalDate.parse(dateIso) }
    // Une recréation conserve le jour consulté, mais exige une nouvelle demande d’effacement.
    var confirmClear by remember(date) { mutableStateOf(false) }
    val savedLog = state.logFor(date)
    // Cache bref des saisies juste persistées en changeant de jour, le temps que Room ré-émette le flux.
    val recentPersisted = remember { mutableMapOf<LocalDate, DayLog>() }
    val effectiveSaved = recentPersisted[date]?.also { if (it == savedLog) recentPersisted.remove(date) } ?: savedLog
    // Le brouillon repart de ce qui est enregistré à chaque changement de jour.
    val savedNow by rememberUpdatedState(effectiveSaved)
    val draftSaver = remember { dayLogSaver { it != savedNow } }
    var draft by rememberSaveable(date, stateSaver = draftSaver) {
        mutableStateOf(
            if (periodStart && date == initialDate && effectiveSaved.flow?.isBleeding != true) {
                effectiveSaved.copy(flow = Flow.MEDIUM)
            } else {
                effectiveSaved
            },
        )
    }

    // Modifications non enregistrées : on demande avant de les perdre (retour ou changement de jour).
    val dirty = draft != effectiveSaved
    var pendingLeave by remember { mutableStateOf<(() -> Unit)?>(null) }
    fun leave(then: () -> Unit) {
        if (dirty) pendingLeave = then else then()
    }
    BackHandler { leave(onBack) }

    val haptics = rememberHaptics()
    // Chaque « Reprendre comme hier » rouvre les sections qui reçoivent des données.
    var copyCount by remember(date) { mutableIntStateOf(0) }
    val dayKey = date.toString()

    // Sections montrées : les sections choisies, plus toute section qui a une valeur pour ce jour (on ne cache jamais
    // une donnée existante), dans l'ordre de ce que la personne note le plus.
    val dataSections = LogSection.entries.filter { it.hasData(draft) || it.hasData(savedLog) }.toSet()
    // Une section qui reçoit une valeur pendant la saisie reste affichée, même si on efface ensuite cette valeur.
    var revealed by remember(date) { mutableStateOf(dataSections) }
    LaunchedEffect(dataSections) { revealed = revealed + dataSections }
    val sectionOrder = remember(state.logs, state.today) { logSectionsByUsage(state.logs, state.today) }
    val chosenSections = remember(state.settings, state.logs, state.today, state.activeProfileId) {
        chosenLogSections(state.settings, state.logs, state.today, state.remindersApplyToActiveProfile)
    }
    val shownSections = visibleLogSections(sectionOrder, chosenSections, revealed + dataSections)
    var showSectionsChoice by rememberSaveable { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
    Box(Modifier.weight(1f)) {
    Page {
        PageTitle(logScreenTitle(state.logTitleName()), onBack = { leave(onBack) })
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { leave { dateIso = date.minusDays(1).toString() } }) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = tr("Jour précédent", "Previous day", pl = "Poprzedni dzień", uk = "Попередній день", es = "Día anterior", de = "Vorheriger Tag"),
                    )
                }
                Text(
                    Format.relativeDay(date, state.today),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                )
                IconButton(onClick = { leave { dateIso = date.plusDays(1).toString() } }, enabled = date.isBefore(state.today)) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = tr("Jour suivant", "Next day", pl = "Następny dzień", uk = "Наступний день", es = "Día siguiente", de = "Nächster Tag"),
                    )
                }
            }
        }

        val yesterdayLog = remember(date, state.logs) { state.logFor(date.minusDays(1)) }
        if (canCopyYesterdayLog(yesterdayLog = yesterdayLog, draft = draft)) {
            LunaButton(
                tr("Reprendre comme hier", "Same as yesterday", pl = "Tak jak wczoraj", uk = "Так само, як учора", es = "Igual que ayer", de = "Wie gestern"),
                onClick = {
                    draft = copyFromYesterday(draft = draft, yesterdayLog = yesterdayLog)
                    copyCount++
                },
                style = LunaButtonStyle.Outlined,
            )
        }

        // Règles et douleur sont toujours dépliées ; les autres s'ouvrent seulement si une donnée est déjà notée ce jour-là.
        @Composable
        fun Section(
            id: String,
            title: String,
            summary: String,
            hasData: Boolean,
            alwaysOpen: Boolean = false,
            content: @Composable ColumnScope.() -> Unit,
        ) {
            var expanded by rememberSaveable(dayKey, id, copyCount) { mutableStateOf(alwaysOpen || hasData) }
            val sectionState = if (expanded) tr("Déplié", "Expanded", pl = "Rozwinięte", uk = "Розгорнуто", es = "Desplegado", de = "Aufgeklappt")
            else tr("Replié", "Collapsed", pl = "Zwinięte", uk = "Згорнуто", es = "Plegado", de = "Zugeklappt")
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                Modifier.fillMaxWidth()
                    .clickable(role = Role.Button) {
                        haptics.selection()
                        expanded = !expanded
                    }
                    .semantics(mergeDescendants = true) {
                        heading()
                        stateDescription = sectionState
                    }
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    GroupTitle(title)
                    if (!expanded && summary.isNotBlank()) Muted(summary)
                }
                Icon(
                    if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                )
            }
            if (expanded) Column(verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
        }

        Section("flow", tr("Règles", "Period", pl = "Miesiączka", uk = "Місячні", es = "Regla", de = "Periode"), flowSummary(draft), draft.flow != null, alwaysOpen = true) {
            SegmentedChoice(
                options = Flow.entries,
                selected = draft.flow,
                onSelect = { draft = draft.copy(flow = it) },
                label = { it.label },
                leading = { FlowDrop(it.dropFill()) },
            )
            if (draft.flow == Flow.SPOTTING) Muted(tr("De simples traces ne marquent pas le début des règles.", "Spotting alone does not mark the start of a period.", pl = "Samo plamienie nie oznacza początku miesiączki.", uk = "Лише мажучі виділення не означають початку місячних.", es = "Un simple manchado no marca el inicio de la regla.", de = "Schmierblutung allein markiert nicht den Beginn der Periode."))
        }

        Section("pain", tr("Douleur", "Pain", pl = "Ból", uk = "Біль", es = "Dolor", de = "Schmerz"), painSummary(draft), draft.pain != null, alwaysOpen = true) {
            SegmentedChoice(
                options = Pain.entries,
                selected = draft.pain,
                onSelect = { rating ->
                    draft = draft.copy(
                        pain = rating,
                        tags = if (rating == null || rating == Pain.NONE) {
                            draft.tags.filterTo(mutableSetOf()) { it.painGroup == null }
                        } else draft.tags,
                    )
                },
                label = { it.label },
                leading = { PainGauge(it.gaugeLevel()) },
            )
            draft.pain?.let { Muted(it.description) }
            if (draft.pain != null && draft.pain != Pain.NONE) {
                var showLocation by rememberSaveable(date) {
                    mutableStateOf(draft.tags.any { it.painGroup == PainDetailGroup.LOCATION })
                }
                for (group in PainDetailGroup.entries) {
                    if (group == PainDetailGroup.LOCATION) {
                        TextButton(onClick = { showLocation = !showLocation }) {
                            Text(if (showLocation) {
                                tr6("Masquer la localisation", "Hide location", "Ukryj miejsce bólu", "Сховати місце болю", "Ocultar ubicación", "Ort ausblenden")
                            } else {
                                tr6("Préciser le lieu", "Specify location", "Wskaż miejsce bólu", "Вказати місце болю", "Indicar ubicación", "Ort angeben")
                            })
                        }
                        if (!showLocation) continue
                        BodyPainMap(draft.tags) { draft = draft.togglePainDetail(it) }
                    } else {
                        Muted(tr("Impact sur la journée", "Impact on your day", "Wpływ na dzień", "Вплив на день", "Impacto en el día", "Auswirkungen im Alltag"))
                    }
                    ChoiceChips(
                        options = DayTag.entries.filter { it.painGroup == group },
                        label = { it.label },
                        isSelected = { it in draft.tags },
                        onToggle = { draft = draft.togglePainDetail(it) },
                    )
                }
            }
        }

        var showAllSymptoms by remember(date) { mutableStateOf(false) }
        val extraSymptoms = setOf(
            Symptom.PELVIC_PAIN,
            Symptom.HOT_FLASHES,
            Symptom.NIGHT_SWEATS,
            Symptom.BRAIN_FOG,
            Symptom.DYSPAREUNIA,
            Symptom.DIGESTIVE_PAIN,
            Symptom.URINARY_PAIN,
            Symptom.RADIATING_PAIN,
        )
        val otherSymptoms = if (state.settings.irregularCyclesMode || showAllSymptoms || painOpensMoreSymptoms(draft.pain) || draft.symptoms.any { it in extraSymptoms }) {
            Symptom.entries
        } else {
            Symptom.entries.filterNot { it in extraSymptoms }
        }

        val visibleSymptoms = (state.settings.quickSymptoms + otherSymptoms).distinct()

        // Sections activables : celles que la personne a choisies, plus toute section qui a une valeur pour ce jour,
        // dans l'ordre de ce qu'elle note le plus. Température et poids forment un seul bloc « Mesures ».
        for (section in shownSections) {
            when (section) {
                LogSection.SYMPTOMS -> Section(
                    "symptoms", section.title, symptomsSummary(draft), draft.symptoms.isNotEmpty(),
                    alwaysOpen = state.settings.quickSymptoms.isNotEmpty(),
                ) {
                    IconChoiceChips(
                        options = visibleSymptoms,
                        label = { it.label },
                        icon = { it.glyph() },
                        isSelected = { it in draft.symptoms },
                        onToggle = { draft = draft.copy(symptoms = draft.symptoms.toggle(it)) },
                    )
                    if (visibleSymptoms.size < Symptom.entries.size) {
                        LunaButton(
                            tr("Plus de symptômes", "More symptoms", pl = "Więcej objawów", uk = "Більше симптомів", es = "Más síntomas", de = "Mehr Symptome"),
                            onClick = { showAllSymptoms = true },
                            style = LunaButtonStyle.Quiet,
                        )
                    }
                }

                LogSection.MOOD -> Section("mood", section.title, moodsSummary(draft), draft.moods.isNotEmpty()) {
                    ChoiceChips(
                        options = Mood.entries,
                        label = { it.label },
                        isSelected = { it in draft.moods },
                        onToggle = { draft = draft.copy(moods = draft.moods.toggle(it)) },
                    )
                }

                LogSection.ENERGY, LogSection.SLEEP, LogSection.STRESS, LogSection.MENTAL_LOAD -> {
                    val metric = Wellbeing.valueOf(section.name)
                    val value = draft.wellbeing[metric]
                    Section(section.id, section.title, value?.let { "$it / 5" }.orEmpty(), value != null) {
                        Muted(tr6("1 = très faible · 5 = très élevé", "1 = very low · 5 = very high", "1 = bardzo niski · 5 = bardzo wysoki", "1 = дуже низький · 5 = дуже високий", "1 = muy bajo · 5 = muy alto", "1 = sehr niedrig · 5 = sehr hoch"))
                        ChoiceChips(
                            options = (1..5).toList(),
                            label = { it.toString() },
                            isSelected = { value == it },
                            onToggle = { draft = draft.rate(metric, if (it == value) null else it) },
                        )
                    }
                }

                LogSection.MUCUS -> Section("mucus", section.title, mucusSummary(draft), draft.mucus != null || draft.mucusFeeling != null) {
                    CervicalMucusSection(
                        draft = draft,
                        showFeelingByDefault = state.settings.trackOvulationSigns,
                        onDraft = { draft = it },
                    )
                }

                LogSection.PILL -> {
                    val medName = state.settings.reminders.medicationLabel.trim()
                    val pillTitle = if (medName.isNotEmpty()) tr("Pilule & contraception ($medName)", "Pill & contraception ($medName)", pl = "Tabletka i antykoncepcja ($medName)", uk = "Таблетка й контрацепція ($medName)", es = "Píldora y anticoncepción ($medName)", de = "Pille & Verhütung ($medName)") else section.title
                    Section("pill", pillTitle, pillSummary(draft), draft.pillStatus != null) {
                        ChoiceChips(
                            options = PillStatus.entries,
                            label = { it.label },
                            isSelected = { draft.pillStatus == it },
                            onToggle = {
                                val next = if (draft.pillStatus == it) null else it
                                draft = draft.copy(
                                    pillStatus = next,
                                    medicationTaken = next == PillStatus.TAKEN,
                                )
                            },
                        )
                    }
                }

                LogSection.INTIMACY -> Section("intimacy", section.title, intimacySummary(draft), draft.intimacy.isNotEmpty() || draft.libido != null) {
                    ChoiceChips(
                        options = IntimacyKind.entries,
                        label = { it.label },
                        isSelected = { it in draft.intimacy },
                        onToggle = { draft = draft.copy(intimacy = draft.intimacy.toggle(it)) },
                    )
                    ChoiceChips(
                        options = Libido.entries,
                        label = { it.label },
                        isSelected = { draft.libido == it },
                        onToggle = { draft = draft.copy(libido = if (draft.libido == it) null else it) },
                    )
                }

                LogSection.MEDICATIONS -> Section("medications", section.title, medicationsSummary(draft), draft.medications.isNotEmpty()) {
                    ChoiceChips(
                        options = MedicationKind.entries,
                        label = { it.label },
                        isSelected = { it in draft.medications },
                        onToggle = { draft = draft.copy(medications = draft.medications.toggle(it)) },
                    )
                }

                // Le bloc « Mesures » prend la place de la première des deux mesures montrées.
                LogSection.TEMPERATURE, LogSection.WEIGHT -> if (section == measuresAnchor(shownSections)) {
                    Section("measures", measuresTitle(), measuresSummary(draft), hasMeasures(draft)) {
                        for (measure in shownMeasures(shownSections)) {
                            when (measure) {
                                LogSection.WEIGHT -> WeightLog(state, draft) { draft = it }
                                else -> TemperatureLog(state, draft) { draft = it }
                            }
                        }
                    }
                }

                LogSection.CONTEXT -> Section("context", section.title, tagsSummary(draft), draft.tags.any { it.painGroup == null }) {
                    ChoiceChips(
                        options = DayTag.entries.filter { it.painGroup == null },
                        label = { it.label },
                        isSelected = { it in draft.tags },
                        onToggle = { draft = draft.copy(tags = draft.tags.toggle(it)) },
                    )
                }

                LogSection.NOTE -> Section("note", section.title, noteSummary(draft), draft.note.isNotBlank()) {
                    OutlinedTextField(
                        value = draft.note,
                        onValueChange = { draft = draft.copy(note = it.take(500)) },
                        label = { Text(tr("Note personnelle (facultatif)", "Personal note (optional)", pl = "Notatka osobista (opcjonalnie)", uk = "Особиста нотатка (необов’язково)", es = "Nota personal (opcional)", de = "Persönliche Notiz (optional)")) },
                        placeholder = {
                            Text(
                                tr(
                                    "Un mot pour vous souvenir de cette journée…",
                                    "A short note to remember this day…",
                                    pl = "Krótka myśl, by zapamiętać ten dzień…",
                                    uk = "Кілька слів на згадку про цей день…",
                                    es = "Unas palabras para recordar este día…",
                                    de = "Ein paar Worte zur Erinnerung an diesen Tag…",
                                ),
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                    )
                }
            }
        }

        // Lien discret : choisir quelles sections s'affichent (aussi dans Réglages > Ma situation).
        LunaButton(
            chooseSectionsLabel(),
            onClick = { showSectionsChoice = true },
            style = LunaButtonStyle.Quiet,
        )

        if (!savedLog.isEmpty) {
            LunaButton(
                tr(
                    "Effacer cette journée",
                    "Clear this day",
                    pl = "Wyczyść ten dzień",
                    uk = "Очистити цей день",
                    es = "Borrar este día",
                    de = "Diesen Tag löschen",
                ),
                onClick = { confirmClear = true },
                style = LunaButtonStyle.Quiet,
                icon = Icons.Filled.Delete,
            )
        }
    }
    }
    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
    // Bouton fixe : enregistrer sans avoir à descendre en bas d'un long formulaire.
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 0.dp, tonalElevation = 0.dp) {
        LunaButton(
            tr("Enregistrer", "Save", pl = "Zapisz", uk = "Зберегти", es = "Guardar", de = "Speichern"),
            onClick = {
                haptics.confirm()
                onSave(draft)
            },
            icon = Icons.Filled.Check,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
        )
    }
    }

    if (showSectionsChoice) {
        LogSectionsDialog(
            state = state,
            onUpdateSettings = onUpdateSettings,
            onDismiss = { showSectionsChoice = false },
            forcedByData = dataSections,
        )
    }

    pendingLeave?.let { then ->
        AlertDialog(
            onDismissRequest = { pendingLeave = null },
            title = { Text(tr("Enregistrer les modifications ?", "Save your changes?", pl = "Zapisać zmiany?", uk = "Зберегти зміни?", es = "¿Guardar los cambios?", de = "Änderungen speichern?")) },
            text = { Text(Format.dayMonthYear(date)) },
            confirmButton = {
                TextButton(onClick = {
                    haptics.confirm()
                    pendingLeave = null
                    recentPersisted[date] = draft
                    onPersist(draft)
                    then()
                }) { Text(tr("Enregistrer", "Save", pl = "Zapisz", uk = "Зберегти", es = "Guardar", de = "Speichern")) }
            },
            dismissButton = {
                TextButton(onClick = {
                    pendingLeave = null
                    then()
                }) { Text(tr("Ne pas enregistrer", "Discard", pl = "Odrzuć", uk = "Не зберігати", es = "Descartar", de = "Verwerfen")) }
            },
        )
    }

    if (confirmClear && !savedLog.isEmpty) {
        val day = Format.dayMonthYear(date)
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = {
                Text(
                    tr(
                        "Effacer la saisie du $day ?",
                        "Clear the log for $day?",
                        pl = "Wyczyścić wpis z dnia $day?",
                        uk = "Очистити запис за $day?",
                        es = "¿Borrar el registro del $day?",
                        de = "Eintrag für den $day löschen?",
                    ),
                )
            },
            text = {
                Text(
                    tr(
                        "Les règles, douleurs, symptômes et notes enregistrés pour cette date seront supprimés de vos cycles.",
                        "The period, pain, symptoms and notes recorded for this date will be removed from your cycles.",
                        pl = "Miesiączka, ból, objawy i notatki zapisane na ten dzień zostaną usunięte z Twoich cykli.",
                        uk = "Менструацію, біль, симптоми та нотатки, записані на цю дату, буде видалено з ваших циклів.",
                        es = "La menstruación, dolores, síntomas y notas registrados para esta fecha se eliminarán de tus ciclos.",
                        de = "Periode, Schmerzen, Symptome und Notizen für dieses Datum werden aus deinen Zyklen gelöscht.",
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmClear = false
                        recentPersisted.remove(date)
                        onSave(DayLog(date))
                    },
                ) {
                    Text(
                        tr("Effacer", "Clear", pl = "Wyczyść", uk = "Очистити", es = "Borrar", de = "Löschen"),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text(tr("Annuler", "Cancel", pl = "Anuluj", uk = "Скасувати", es = "Cancelar", de = "Abbrechen"))
                }
            },
        )
    }
}

/** Sous-titre d'un groupe à l'intérieur d'une section. */
@Composable
private fun GroupTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, modifier = Modifier.semantics { heading() })
}

/** Poids du jour : bouton pour le noter, puis − et +, saisie directe et effacement. */
@Composable
private fun WeightLog(state: AppState, draft: DayLog, onDraft: (DayLog) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GroupTitle(tr("Poids du jour", "Today's weight", pl = "Dzisiejsza waga", uk = "Вага сьогодні", es = "Peso de hoy", de = "Heutiges Gewicht"))
        val w = draft.weight
        if (w == null) {
            LunaButton(
                tr("Noter mon poids (kg)", "Log weight (kg)", pl = "Zanotuj wagę (kg)", uk = "Записати вагу (кг)", es = "Anotar el peso (kg)", de = "Gewicht eintragen (kg)"),
                onClick = { onDraft(draft.copy(weight = state.logs.lastOrNull { it.weight != null }?.weight ?: DEFAULT_WEIGHT)) },
                style = LunaButtonStyle.Outlined,
            )
        } else {
            Stepper(
                label = tr("Poids : ${ReportText.decimal(w.toDouble())} kg", "Weight: ${ReportText.decimal(w.toDouble())} kg", pl = "Waga: ${ReportText.decimal(w.toDouble())} kg", uk = "Вага: ${ReportText.decimal(w.toDouble())} кг", es = "Peso: ${ReportText.decimal(w.toDouble())} kg", de = "Gewicht: ${ReportText.decimal(w.toDouble())} kg"),
                onMinus = {
                    val next = ((w * 10).roundToInt() - 5).coerceAtLeast(300) / 10f
                    onDraft(draft.copy(weight = next))
                },
                onPlus = {
                    val next = ((w * 10).roundToInt() + 5).coerceAtMost(2500) / 10f
                    onDraft(draft.copy(weight = next))
                },
                what = tr("le poids", "weight", pl = "wagę", uk = "вагу", es = "el peso", de = "das Gewicht"),
            )
            MeasureActions(
                dayKey = draft.date.toString(),
                value = w,
                min = 30f,
                max = 250f,
                label = tr("Poids en kg (30 à 250)", "Weight in kg (30 to 250)", pl = "Waga w kg (30–250)", uk = "Вага, кг (30–250)", es = "Peso en kg (30 a 250)", de = "Gewicht in kg (30 bis 250)"),
                clearLabel = tr("Effacer le poids", "Clear weight", pl = "Usuń wagę", uk = "Видалити вагу", es = "Borrar el peso", de = "Gewicht löschen"),
                onValue = { onDraft(draft.copy(weight = it)) },
            )
        }
    }
}

/** Température basale au réveil : bouton pour la noter, puis − et +, saisie directe et effacement. */
@Composable
private fun TemperatureLog(state: AppState, draft: DayLog, onDraft: (DayLog) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GroupTitle(tr("Température basale", "Basal temperature", pl = "Podstawowa temperatura ciała", uk = "Базальна температура", es = "Temperatura basal", de = "Basaltemperatur"))
        val temp = draft.basalTemperature
        if (temp == null) {
            LunaButton(
                tr("Noter ma température au réveil", "Log waking basal temperature", pl = "Zanotuj temperaturę po przebudzeniu", uk = "Записати базальну температуру після пробудження", es = "Anotar la temperatura basal al despertar", de = "Aufwachtemperatur eintragen"),
                onClick = { onDraft(draft.copy(basalTemperature = state.logs.lastOrNull { it.basalTemperature != null }?.basalTemperature ?: DEFAULT_TEMPERATURE)) },
                style = LunaButtonStyle.Outlined,
            )
        } else {
            Stepper(
                label = tr("Température : ${ReportText.decimal(temp.toDouble())} °C", "Temperature: ${ReportText.decimal(temp.toDouble())} °C", pl = "Temperatura: ${ReportText.decimal(temp.toDouble())} °C", uk = "Температура: ${ReportText.decimal(temp.toDouble())} °C", es = "Temperatura: ${ReportText.decimal(temp.toDouble())} °C", de = "Temperatur: ${ReportText.decimal(temp.toDouble())} °C"),
                onMinus = {
                    val next = ((temp * 10).roundToInt() - 1).coerceAtLeast(355) / 10f
                    onDraft(draft.copy(basalTemperature = next))
                },
                onPlus = {
                    val next = ((temp * 10).roundToInt() + 1).coerceAtMost(385) / 10f
                    onDraft(draft.copy(basalTemperature = next))
                },
                what = tr("la température", "temperature", pl = "temperaturę", uk = "температуру", es = "la temperatura", de = "die Temperatur"),
            )
            MeasureActions(
                dayKey = draft.date.toString(),
                value = temp,
                min = 35.5f,
                max = 38.5f,
                label = tr("Température en °C (35,5 à 38,5)", "Temperature in °C (35.5 to 38.5)", pl = "Temperatura w °C (35,5–38,5)", uk = "Температура, °C (35,5–38,5)", es = "Temperatura en °C (35,5 a 38,5)", de = "Temperatur in °C (35,5 bis 38,5)"),
                clearLabel = tr("Effacer la température", "Clear temperature", pl = "Usuń temperaturę", uk = "Видалити температуру", es = "Borrar la temperatura", de = "Temperatur löschen"),
                onValue = { onDraft(draft.copy(basalTemperature = it)) },
            )
            if (draft.tags.any { it.disturbsTemperature }) {
                Text(
                    tr(
                        "Ce relevé sera écarté de l'analyse de température.",
                        "This reading will be left out of the temperature analysis.",
                        pl = "Ten pomiar zostanie pominięty w analizie temperatury.",
                        uk = "Цей вимір буде виключено з аналізу температури.",
                        es = "Esta medición se dejará fuera del análisis de temperatura.",
                        de = "Diese Messung wird aus der Temperaturanalyse ausgeschlossen.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

private fun <T> Set<T>.toggle(item: T): Set<T> = if (item in this) this - item else this + item

internal fun canCopyYesterdayLog(yesterdayLog: DayLog, draft: DayLog): Boolean =
    !yesterdayLog.isEmpty && draft.isEmpty

internal fun copyFromYesterday(draft: DayLog, yesterdayLog: DayLog): DayLog = draft.copy(
    flow = yesterdayLog.flow,
    pain = yesterdayLog.pain,
    symptoms = yesterdayLog.symptoms,
    moods = yesterdayLog.moods,
    medicationTaken = yesterdayLog.medicationTaken,
    pillStatus = yesterdayLog.pillStatus,
    medications = yesterdayLog.medications,
    weight = yesterdayLog.weight,
    intimacy = yesterdayLog.intimacy,
    libido = yesterdayLog.libido,
    mucus = yesterdayLog.mucus,
    mucusFeeling = yesterdayLog.mucusFeeling,
    basalTemperature = yesterdayLog.basalTemperature,
)

/** Une douleur gênante ou forte ouvre d'office les symptômes moins fréquents (pelvien, rapports, digestif, urinaire, irradiant). */
internal fun painOpensMoreSymptoms(pain: Pain?): Boolean = pain == Pain.MODERATE || pain == Pain.SEVERE

private const val DEFAULT_WEIGHT = 60.0f
private const val DEFAULT_TEMPERATURE = 36.5f

/** Vérifie la plage avant de ramener la mesure au dixième affiché. */
internal fun parseDecimalInRange(text: String, min: Float, max: Float): Float? =
    text.trim().replace(',', '.').toFloatOrNull()
        ?.takeIf { it in min..max }
        ?.let { (it * 10).roundToInt() / 10f }

@Composable
private fun MeasureActions(
    dayKey: String,
    value: Float,
    min: Float,
    max: Float,
    label: String,
    clearLabel: String,
    onValue: (Float?) -> Unit,
) {
    // La saisie en cours ne doit pas passer d'un jour à l'autre.
    var editing by remember(dayKey) { mutableStateOf(false) }
    val actionLabel = tr(
        "Saisir au clavier", "Type a value", pl = "Wpisz wartość",
        uk = "Ввести значення", es = "Introducir un valor", de = "Wert eingeben",
    )
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(
            onClick = { editing = true },
            modifier = Modifier
                .weight(1f, fill = false)
                .semantics { contentDescription = "$actionLabel, $label" },
        ) {
            Text(actionLabel)
        }
        IconButton(onClick = { onValue(null) }) {
            Icon(Icons.Filled.Delete, contentDescription = clearLabel)
        }
    }
    if (!editing) return

    val focus = remember { FocusRequester() }
    var input by remember(dayKey, value) {
        val text = ReportText.decimal(value.toDouble())
        mutableStateOf(TextFieldValue(text, selection = TextRange(0, text.length)))
    }
    val parsed = parseDecimalInRange(input.text, min, max)
    AlertDialog(
        onDismissRequest = { editing = false },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(label, style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    singleLine = true,
                    isError = parsed == null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth().focusRequester(focus).semantics { contentDescription = label },
                )
            }
            LaunchedEffect(focus) { focus.requestFocus() }
        },
        confirmButton = {
            TextButton(
                enabled = parsed != null,
                onClick = {
                    if (parsed != null) {
                        onValue(parsed)
                        editing = false
                    }
                },
            ) {
                Text(tr("Valider", "Apply", pl = "Zatwierdź", uk = "Підтвердити", es = "Confirmar", de = "Übernehmen"))
            }
        },
        dismissButton = {
            TextButton(onClick = { editing = false }) {
                Text(tr("Annuler", "Cancel", pl = "Anuluj", uk = "Скасувати", es = "Cancelar", de = "Abbrechen"))
            }
        },
    )
}
