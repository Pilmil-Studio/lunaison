package fr.lunaison.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.foundation.focusable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.lunaison.core.designsystem.InfoPill
import fr.lunaison.core.designsystem.LunaCard
import fr.lunaison.core.designsystem.rememberHaptics
import fr.lunaison.core.designsystem.tabular
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.tr
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

/** « Noté aujourd'hui » : une pastille par information notée (flux, douleur, symptômes, humeurs, glaires, etc.), la note libre en texte discret. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TodaySummary(log: DayLog, medicationLabel: String = "") {
    val parts = buildList {
        log.flow?.let { add(tr("Flux : ${it.label.lowercase()}", "Flow: ${it.label.lowercase()}", pl = "Krwawienie: ${it.label.lowercase()}", uk = "Виділення: ${it.label.lowercase()}", es = "Flujo: ${it.label.lowercase()}", de = "Blutung: ${it.label.lowercase()}")) }
        log.pain?.let { add(tr("Douleur : ${it.label.lowercase()}", "Pain: ${it.label.lowercase()}", pl = "Ból: ${it.label.lowercase()}", uk = "Біль: ${it.label.lowercase()}", es = "Dolor: ${it.label.lowercase()}", de = "Schmerz: ${it.label.lowercase()}")) }
        log.symptoms.forEach { add(it.label) }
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
        log.mucusFeeling?.let { add(tr("Sensation : ${it.label.lowercase()}", "Feeling: ${it.label.lowercase()}", pl = "Odczucie: ${it.label.lowercase()}", uk = "Відчуття: ${it.label.lowercase()}", es = "Sensación: ${it.label.lowercase()}", de = "Gefühl: ${it.label.lowercase()}")) }
        log.mucus?.let { add(tr("Glaire : ${it.label.lowercase()}", "Mucus: ${it.label.lowercase()}", pl = "Śluz: ${it.label.lowercase()}", uk = "Слиз: ${it.label.lowercase()}", es = "Flujo cervical: ${it.label.lowercase()}", de = "Zervixschleim: ${it.label.lowercase()}")) }
        log.basalTemperature?.let { add(tr("Température : ${ReportText.decimal(it.toDouble())} °C", "Temperature: ${ReportText.decimal(it.toDouble())} °C", pl = "Temperatura: ${ReportText.decimal(it.toDouble())} °C", uk = "Температура: ${ReportText.decimal(it.toDouble())} °C", es = "Temperatura: ${ReportText.decimal(it.toDouble())} °C", de = "Temperatur: ${ReportText.decimal(it.toDouble())} °C")) }
    }
    LunaCard {
        Text(tr("Noté aujourd'hui", "Logged today", pl = "Zanotowane dziś", uk = "Записано сьогодні", es = "Anotado hoy", de = "Heute eingetragen"), style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            parts.forEach { InfoPill(it.replaceFirstChar { c -> c.uppercase() }) }
        }
        if (log.note.isNotBlank()) Muted(log.note)
    }
}

/**
 * Ruban des jours récents : pastilles tonales, aujourd'hui en couleur primaire, un point coloré sous les jours de règles
 * (disque) et un petit carré sous les autres jours notés. Un balayage ou les flèches changent de semaine.
 */
@Composable
internal fun RecentDaysStrip(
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

    Surface(
        color = colors.surfaceContainerLow,
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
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
                        },
                    )
                }
                .padding(horizontal = 8.dp, vertical = 8.dp),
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
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
                    textAlign = TextAlign.Center,
                )
                IconButton(onClick = { if (weekOffset > 0) weekOffset-- }, enabled = weekOffset > 0) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = tr("Semaine suivante", "Next week", pl = "Następny tydzień", uk = "Наступний тиждень", es = "Semana siguiente", de = "Nächste Woche"),
                    )
                }
            }
            if (weekOffset > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .heightIn(min = 48.dp)
                        .widthIn(min = 48.dp)
                        .clickable(role = Role.Button) { weekOffset = 0 },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        tr("Aujourd'hui", "Today", pl = "Dzisiaj", uk = "Сьогодні", es = "Hoy", de = "Heute"),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primary,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                days.forEach { date ->
                    val isToday = date == today
                    val log = state.logFor(date)
                    val hasBleeding = log.flow?.isBleeding == true
                    val hasOtherLog = !log.isEmpty && !hasBleeding
                    val circle = when {
                        isToday -> colors.primary
                        hasBleeding -> colors.secondaryContainer
                        hasOtherLog -> colors.surfaceContainerHighest
                        else -> Color.Transparent
                    }
                    val onCircle = when {
                        isToday -> colors.onPrimary
                        hasBleeding -> colors.onSecondaryContainer
                        else -> colors.onSurface
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .clickable(role = Role.Button) { onDayClick(date) }
                            .semantics { contentDescription = dayDescription(date, hasBleeding, !log.isEmpty) }
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(Format.narrowWeekday(date), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                        Box(
                            modifier = Modifier.size(38.dp).clip(CircleShape).background(circle),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(date.dayOfMonth.toString(), style = MaterialTheme.typography.titleSmall.tabular(), color = onCircle)
                        }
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

@Composable
internal fun PeriodFlowDialog(onSave: suspend (Flow) -> Boolean, onDismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    val haptics = rememberHaptics()
    var saving by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        shape = RoundedCornerShape(4.dp),
        tonalElevation = 0.dp,
        title = {
            Text(tr("Intensité du flux", "Flow intensity", "Intensywność krwawienia", "Інтенсивність виділень", "Intensidad del flujo", "Blutungsstärke"))
        },
        text = {
            Column {
                Flow.entries.filter { it.isBleeding }.forEach { flow ->
                    TextButton(
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !saving,
                        onClick = {
                            if (saving) return@TextButton
                            saving = true
                            failed = false
                            haptics.confirm()
                            scope.launch {
                                if (onSave(flow)) {
                                    onDismiss()
                                } else {
                                    saving = false
                                    failed = true
                                }
                            }
                        },
                    ) { Text(flow.label) }
                }
                if (failed) {
                    val errorFocus = remember { FocusRequester() }
                    Text(
                        tr("Enregistrement impossible.", "Could not save.", "Nie udało się zapisać.", "Не вдалося зберегти.", "No se pudo guardar.", "Speichern fehlgeschlagen."),
                        modifier = Modifier.focusRequester(errorFocus).focusable()
                            .semantics { liveRegion = LiveRegionMode.Assertive },
                    )
                    LaunchedEffect(errorFocus) { errorFocus.requestFocus() }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) {
                Text(tr("Annuler", "Cancel", "Anuluj", "Скасувати", "Cancelar", "Abbrechen"))
            }
        },
    )
}

internal fun <T> Set<T>.applyDelta(before: Set<T>, after: Set<T>): Set<T> =
    (this - (before - after)) + (after - before)

internal data class PeriodChange(val date: LocalDate, val previous: Flow?, val chosen: Flow) {
    fun undo(current: DayLog): DayLog? =
        current.takeIf { it.date == date && it.flow == chosen }?.copy(flow = previous)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PeriodUndo(flow: Flow, onUndo: suspend () -> Boolean, onDone: () -> Unit) {
    val scope = rememberCoroutineScope()
    val haptics = rememberHaptics()
    var saving by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val undoFocus = remember { FocusRequester() }
    val message = if (failed) tr("Annulation impossible.", "Could not undo.", "Nie udało się cofnąć.", "Не вдалося скасувати.", "No se pudo deshacer.", "Rückgängig machen fehlgeschlagen.")
            else tr("Flux enregistré", "Flow saved", "Zapisano krwawienie", "Інтенсивність збережено", "Flujo guardado", "Blutung gespeichert") + " · " + flow.label
    LaunchedEffect(undoFocus) { undoFocus.requestFocus() }
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            message,
            modifier = Modifier.align(Alignment.CenterVertically).semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.bodyMedium,
        )
        TextButton(
            modifier = Modifier.focusRequester(undoFocus).semantics { stateDescription = message },
            enabled = !saving,
            onClick = {
                if (saving) return@TextButton
                haptics.selection()
                saving = true
                scope.launch {
                    if (onUndo()) onDone() else {
                        failed = true
                        saving = false
                    }
                }
            },
        ) { Text(tr("Annuler", "Undo", "Cofnij", "Скасувати", "Deshacer", "Rückgängig")) }
    }
}
