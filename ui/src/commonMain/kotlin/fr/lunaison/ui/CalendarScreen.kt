package fr.lunaison.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.semantics.selected
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.lunaison.core.designsystem.CalendarColors
import fr.lunaison.core.designsystem.SegmentedTabs
import fr.lunaison.core.designsystem.rememberHaptics
import fr.lunaison.core.designsystem.tabular
import kotlinx.datetime.LocalDate
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.tr
import fr.lunaison.core.model.isAfter
import fr.lunaison.core.model.minusMonths
import fr.lunaison.core.model.plusDays
import fr.lunaison.core.model.plusMonths
import kotlinx.datetime.isoDayNumber

/** Un mois du calendrier, sérialisable en « 2026-11 » pour survivre à la rotation de l'écran. */
private data class YearMonth(val year: Int, val month: Int) {
    fun atDay(day: Int): LocalDate = LocalDate(year, month, day)

    fun lengthOfMonth(): Int {
        val first = atDay(1)
        return first.daysUntil(first.plus(1, DateTimeUnit.MONTH))
    }

    fun plusMonths(count: Int): YearMonth {
        val total = year * 12 + (month - 1) + count
        return YearMonth(total.floorDiv(12), total.mod(12) + 1)
    }

    fun minusMonths(count: Int): YearMonth = plusMonths(-count)

    override fun toString(): String = "${year.toString().padStart(4, '0')}-${month.toString().padStart(2, '0')}"

    companion object {
        fun from(date: LocalDate) = YearMonth(date.year, date.monthNumber)

        fun parse(text: String): YearMonth {
            val (year, month) = text.split('-')
            return YearMonth(year.toInt(), month.toInt())
        }
    }
}

internal enum class DayMark { PERIOD, SPOTTING, PREDICTED, NONE }

internal fun calendarMark(date: LocalDate, today: LocalDate, flow: Flow?, predicted: Boolean): DayMark = when {
    flow?.isBleeding == true -> DayMark.PERIOD
    flow != null -> DayMark.SPOTTING
    date >= today && predicted -> DayMark.PREDICTED
    else -> DayMark.NONE
}

/** Les trois onglets de l'écran : seul « Calendrier » est affiché ici, les deux autres ouvrent les écrans existants. */
private enum class CalendarTab { CALENDAR, INSIGHTS, REPORT }

/** Hauteur d'une case de jour (zone tactile) et de la bande qui relie les jours de règles. */
private val CellHeight = 48.dp
private val BandHeight = 36.dp

internal fun openCalendarEntry(date: LocalDate, selection: LocalDate?, logged: Boolean): Boolean =
    !logged || date == selection

@Composable
fun CalendarScreen(
    state: AppState,
    onDay: (LocalDate) -> Unit,
    onInsights: () -> Unit = {},
    onHealthReport: (() -> Unit)? = {},
) {
    var monthText by rememberSaveable { mutableStateOf(YearMonth.from(state.today).toString()) }
    val month = YearMonth.parse(monthText)
    var selectedText by rememberSaveable { mutableStateOf(state.today.toString()) }
    val selection = LocalDate.parse(selectedText).takeIf { YearMonth.from(it) == month && it <= state.today }
    // Pause des prévisions (grossesse, attente du retour des règles) : ni règles prévues ni fenêtre fertile.
    val projected = state.predictedKnown
    val predictions = remember(projected) { projected?.upcoming(3).orEmpty() }
    val predicted = remember(predictions) { predictions.flatMap { it.likelyDays() }.toSet() }
    val showFertility = state.settings.showFertility && state.settings.isAdult
    // Même condition que l'accueil : pas de fenêtre tant que l'estimation n'est pas disponible, ni en cycles irréguliers.
    val showWindow = projected != null && Format.showsFertileWindow(projected, showFertility, state.settings.irregularCyclesMode)
    val fertile = if (showWindow) projected?.fertileWindow else null
    val loggedDates = remember(state.logs) { state.logs.associateBy { it.date } }

    fun markOf(date: LocalDate) = calendarMark(date, state.today, loggedDates[date]?.flow, date in predicted)

    Page {
        PageTitle(tr("Calendrier", "Calendar", pl = "Kalendarz", uk = "Календар", es = "Calendario", de = "Kalender"))
        // Les deux autres onglets mènent aux écrans « cycles » (Analyse) et « bilan » (Bilan, avec PDF) : c'est leur seul point d'entrée, avec le rappel de l'écran Analyse.
        SegmentedTabs(
            tabs = if (onHealthReport == null) CalendarTab.entries.filterNot { it == CalendarTab.REPORT } else CalendarTab.entries,
            selected = CalendarTab.CALENDAR,
            onSelect = { tab ->
                when (tab) {
                    CalendarTab.INSIGHTS -> onInsights()
                    CalendarTab.REPORT -> onHealthReport?.invoke() ?: Unit
                    CalendarTab.CALENDAR -> Unit
                }
            },
            label = { tab ->
                when (tab) {
                    CalendarTab.CALENDAR -> tr("Calendrier", "Calendar", pl = "Kalendarz", uk = "Календар", es = "Calendario", de = "Kalender")
                    CalendarTab.INSIGHTS -> tr("Analyse", "Insights", pl = "Analiza", uk = "Аналіз", es = "Análisis", de = "Analyse")
                    CalendarTab.REPORT -> tr("Bilan", "Report", pl = "Raport", uk = "Звіт", es = "Informe", de = "Bericht")
                }
            },
        )
        val haptics = rememberHaptics()
        fun selectMonth(next: YearMonth) {
            haptics.selection()
            monthText = next.toString()
        }
        MonthHeader(month, ::selectMonth)
        val gridScrolls = LocalDensity.current.fontScale > 2f
        var totalDrag by remember { mutableFloatStateOf(0f) }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fadeOnChange(month)
                .pointerInput(monthText, gridScrolls) {
                    if (gridScrolls) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = { totalDrag = 0f },
                        onDragEnd = {
                            if (totalDrag < -60f) {
                                selectMonth(month.plusMonths(1))
                            } else if (totalDrag > 60f) {
                                selectMonth(month.minusMonths(1))
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            totalDrag += dragAmount
                        }
                    )
                }
        ) {
            key(month) {
                MonthGrid(month, state.today, ::markOf, loggedDates.keys, fertile, selection) { date ->
                    haptics.selection()
                    selectedText = date.toString()
                    if (openCalendarEntry(date, selection, date in loggedDates)) onDay(date)
                }
            }
        }
        if (selection != null) {
            val log = loggedDates[selection]
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
                    Text(Format.dayMonthYear(selection), style = MaterialTheme.typography.labelLarge.tabular())
                    val summary = log?.let {
                        listOf(flowSummary(it), painSummary(it), symptomsSummary(it), moodsSummary(it))
                            .filterNot { value -> value == nothingLogged() }
                            .joinToString(" · ")
                    }
                    Text(
                        when {
                            summary == null -> nothingLogged()
                            summary.isEmpty() -> tr("Jour noté", "Logged", pl = "Zapisano", uk = "Записано", es = "Registrado", de = "Eingetragen")
                            else -> summary
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                TextButton(onClick = { haptics.selection(); onDay(selection) }) {
                    Text(
                        if (log == null) tr("Noter", "Log", pl = "Zapisz", uk = "Записати", es = "Anotar", de = "Eintragen")
                        else tr("Modifier", "Edit", pl = "Edytuj", uk = "Змінити", es = "Editar", de = "Bearbeiten"),
                    )
                }
            }
        }
        Legend(showWindow)
    }
}

@Composable
private fun MonthHeader(month: YearMonth, onChange: (YearMonth) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { onChange(month.minusMonths(1)) }) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = tr("Mois précédent", "Previous month", pl = "Poprzedni miesiąc", uk = "Попередній місяць", es = "Mes anterior", de = "Vorheriger Monat"))
        }
        Text(
            Format.monthYear(month.atDay(1)),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
        )
        IconButton(onClick = { onChange(month.plusMonths(1)) }) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = tr("Mois suivant", "Next month", pl = "Następny miesiąc", uk = "Наступний місяць", es = "Mes siguiente", de = "Nächster Monat"))
        }
    }
}

/** Ce qu'une case de jour doit savoir de son entourage pour dessiner la bande continue. */
private data class CellInfo(
    val mark: DayMark,
    val logged: Boolean,
    val fertile: Boolean,
    val joinStart: Boolean,
    val joinEnd: Boolean,
    val column: Int,
)

@Composable
private fun MonthGrid(
    month: YearMonth,
    today: LocalDate,
    markOf: (LocalDate) -> DayMark,
    logged: Set<LocalDate>,
    fertile: ClosedRange<LocalDate>?,
    selection: LocalDate?,
    onDay: (LocalDate) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val gridWidth = maxWidth * (scale / 2f).coerceAtLeast(1f)
        Column(Modifier.horizontalScroll(rememberScrollState()).width(gridWidth), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth()) {
                tr("LMMJVSD", "MTWTFSS", pl = "PWŚCPSN", uk = "ПВСЧПСН", es = "LMXJVSD", de = "MDMDFSS").map { it.toString() }.forEach {
                    Text(
                        it,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f).clearAndSetSemantics { },
                    )
                }
            }
            val first = month.atDay(1)
            val offset = first.dayOfWeek.isoDayNumber - 1
            val length = month.lengthOfMonth()
            val rows = (offset + length + 6) / 7
            for (row in 0 until rows) {
                // Pas d'espace entre les colonnes : la bande doit se prolonger d'une case à l'autre.
                Row(Modifier.fillMaxWidth()) {
                    for (column in 0 until 7) {
                        val index = row * 7 + column - offset
                        Box(Modifier.weight(1f).height(CellHeight * scale), contentAlignment = Alignment.Center) {
                            if (index in 0 until length) {
                                val date = first.plusDays(index.toLong())
                                val mark = markOf(date)
                                val banded = mark != DayMark.NONE
                                val info = CellInfo(
                                    mark = mark,
                                    logged = date in logged,
                                    fertile = fertile?.contains(date) == true,
                                    joinStart = banded && column > 0 && index > 0 && markOf(first.plusDays((index - 1).toLong())) == mark,
                                    joinEnd = banded && column < 6 && index < length - 1 && markOf(first.plusDays((index + 1).toLong())) == mark,
                                    column = column,
                                )
                                DayCell(date, today, info, date == selection, onDay)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Forme de la bande : arrondie aux extrémités de la série, droite là où elle se prolonge sur la case voisine. */
private fun bandShape(joinStart: Boolean, joinEnd: Boolean): Shape {
    val radius = BandHeight / 2
    return RoundedCornerShape(
        topStart = if (joinStart) 0.dp else radius,
        bottomStart = if (joinStart) 0.dp else radius,
        topEnd = if (joinEnd) 0.dp else radius,
        bottomEnd = if (joinEnd) 0.dp else radius,
    )
}

/** Règles prévues : fond translucide hachuré et deux filets en pointillés, distincts d'une bande pleine. */
private fun Modifier.predictedBand(color: Color, shape: Shape, column: Int): Modifier = drawBehind {
    val spacing = 7.dp.toPx()
    // Le décalage garde les hachures alignées d'une case à l'autre sur la même ligne.
    val phase = (column * size.width) % spacing
    val clip = Path().apply {
        when (val outline = shape.createOutline(size, LayoutDirection.Ltr, this@drawBehind)) {
            is Outline.Rounded -> addRoundRect(outline.roundRect)
            is Outline.Rectangle -> addRect(outline.rect)
            is Outline.Generic -> addPath(outline.path)
        }
    }
    clipPath(clip) {
        drawRect(color.copy(alpha = 0.10f))
        var x = -size.height - phase
        while (x < size.width) {
            drawLine(color.copy(alpha = 0.35f), Offset(x, size.height), Offset(x + size.height, 0f), strokeWidth = 1.5.dp.toPx())
            x += spacing
        }
        drawDashedEdges(color, size.width, size.height, column)
    }
}

private fun DrawScope.drawDashedEdges(color: Color, width: Float, height: Float, column: Int) {
    val dash = 4.dp.toPx()
    val effect = PathEffect.dashPathEffect(floatArrayOf(dash, dash), (column * width) % (2 * dash))
    val stroke = 1.5.dp.toPx()
    drawLine(color, Offset(0f, stroke / 2), Offset(width, stroke / 2), strokeWidth = stroke, pathEffect = effect)
    drawLine(color, Offset(0f, height - stroke / 2), Offset(width, height - stroke / 2), strokeWidth = stroke, pathEffect = effect)
}

/** Traces : fond doux cerné d'un contour (≥ 3:1 avec le fond), pour ne pas dépendre du seul fond pâle. */
@Composable
private fun Modifier.spottingBand(shape: Shape): Modifier =
    background(CalendarColors.spotting, shape).border(CalendarColors.SpottingOutlineWidth, CalendarColors.spottingOutline, shape)

@Composable
private fun DayBand(info: CellInfo) {
    val shape = bandShape(info.joinStart, info.joinEnd)
    val base = Modifier.fillMaxWidth().height(BandHeight * LocalDensity.current.fontScale.coerceAtLeast(1f))
    when (info.mark) {
        DayMark.PERIOD -> Box(base.background(CalendarColors.period, shape))
        DayMark.SPOTTING -> Box(base.spottingBand(shape))
        DayMark.PREDICTED -> Box(base.predictedBand(CalendarColors.predicted, shape, info.column))
        DayMark.NONE -> Unit
    }
}

private fun describeDay(date: LocalDate, today: LocalDate, info: CellInfo): String = buildString {
    append(Format.weekday(date))
    when (info.mark) {
        DayMark.PERIOD -> append(tr(", règles", ", period", pl = ", miesiączka", uk = ", менструація", es = ", regla", de = ", Periode"))
        DayMark.SPOTTING -> append(tr(", traces", ", spotting", pl = ", plamienie", uk = ", мажучі виділення", es = ", manchado", de = ", Schmierblutung"))
        DayMark.PREDICTED -> append(tr(", règles probables", ", likely period", pl = ", prawdopodobna miesiączka", uk = ", ймовірна менструація", es = ", regla probable", de = ", voraussichtliche Periode"))
        DayMark.NONE -> Unit
    }
    if (info.fertile) append(tr(", fenêtre fertile estimée", ", estimated fertile window", pl = ", szacowane dni płodne", uk = ", орієнтовне фертильне вікно", es = ", ventana fértil estimada", de = ", geschätztes fruchtbares Fenster"))
    if (info.logged) append(tr(", journée notée", ", day logged", pl = ", dzień zapisany", uk = ", день записано", es = ", día anotado", de = ", Tag eingetragen"))
    if (date == today) append(tr(", aujourd'hui", ", today", pl = ", dzisiaj", uk = ", сьогодні", es = ", hoy", de = ", heute"))
}

@Composable
private fun DayCell(date: LocalDate, today: LocalDate, info: CellInfo, isSelected: Boolean, onDay: (LocalDate) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val clickable = !date.isAfter(today)
    val isToday = date == today
    val foreground = when {
        info.mark == DayMark.PERIOD -> CalendarColors.onPeriod
        info.mark == DayMark.SPOTTING -> CalendarColors.onSpotting
        clickable || info.mark == DayMark.PREDICTED -> colors.onSurface
        else -> colors.onSurfaceVariant
    }
    val description = describeDay(date, today, info)
    var modifier = Modifier.fillMaxSize()
    // Zone tactile : toute la case (48 dp de haut, pleine largeur de colonne), sans espace entre voisines.
    if (clickable) modifier = modifier.minimumInteractiveComponentSize().clickable { onDay(date) }
    modifier = modifier.clearAndSetSemantics {
        contentDescription = description
        selected = isSelected
        if (clickable) {
            role = Role.Button
            onClick { onDay(date); true }
        }
    }
    Box(modifier, contentAlignment = Alignment.Center) {
        DayBand(info)
        if (isSelected) Box(Modifier.fillMaxSize().border(1.dp, colors.primary))
        if (isToday) {
            val ringColor = CalendarColors.today
            val haloColor = colors.background
            // Le cercle grandit avec le texte pour ne pas barrer le numéro, sans dépasser la case.
            val ringSize = (BandHeight * LocalDensity.current.fontScale).coerceIn(BandHeight, CellHeight * LocalDensity.current.fontScale.coerceAtLeast(1f))
            Box(
                Modifier
                    .size(ringSize)
                    .drawBehind {
                        val strokePx = 2.dp.toPx()
                        val haloPx = 5.dp.toPx()
                        val radius = (size.minDimension - haloPx) / 2f
                        if (info.mark != DayMark.NONE) {
                            drawCircle(color = haloColor, radius = radius, style = Stroke(width = haloPx))
                        }
                        drawCircle(color = ringColor, radius = radius, style = Stroke(width = strokePx))
                    },
            )
        }
        Text("${date.dayOfMonth}", style = MaterialTheme.typography.bodyMedium.tabular(), color = foreground, maxLines = 1, softWrap = false)
        if (info.fertile) {
            // Fenêtre fertile : simple filet sous la bande, volontairement discret et visible aussi aujourd'hui.
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 2.dp)
                    .width(14.dp)
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(CalendarColors.fertile),
            )
        }
        // Jour noté : petit point dans la marge haute de la case, hors de la bande. Il apparaît avec un léger rebond
        // quand la journée vient d'être notée (retour visuel de l'enregistrement, vocabulaire Pilmil « confirm »).
        val reduceMotion = LocalReduceMotion.current
        AnimatedVisibility(
            visible = info.logged,
            enter = if (reduceMotion) EnterTransition.None else scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
            exit = if (reduceMotion) ExitTransition.None else scaleOut() + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 1.dp),
        ) {
            Box(
                Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(CalendarColors.logged),
            )
        }
    }
}

@Composable
private fun Legend(showFertility: Boolean) {
    @OptIn(ExperimentalLayoutApi::class)
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val swatch = Modifier.width(28.dp).height(14.dp)
        val pill = RoundedCornerShape(7.dp)
        LegendItem(tr("Règles", "Period", pl = "Miesiączka", uk = "Менструація", es = "Regla", de = "Periode")) { Box(swatch.background(CalendarColors.period, pill)) }
        LegendItem(tr("Traces", "Spotting", pl = "Plamienie", uk = "Мажучі виділення", es = "Manchado", de = "Schmierblutung")) { Box(swatch.spottingBand(pill)) }
        LegendItem(tr("Prévues", "Predicted", pl = "Prognozowane", uk = "Прогнозовані", es = "Previstas", de = "Vorhergesagt")) { Box(swatch.predictedBand(CalendarColors.predicted, pill, 0)) }
        if (showFertility) {
            LegendItem(tr("Fenêtre fertile", "Fertile window", pl = "Dni płodne", uk = "Фертильне вікно", es = "Ventana fértil", de = "Fruchtbares Fenster")) {
                Box(Modifier.width(14.dp).height(2.dp).clip(CircleShape).background(CalendarColors.fertile))
            }
        }
        LegendItem(tr("Aujourd'hui", "Today", pl = "Dzisiaj", uk = "Сьогодні", es = "Hoy", de = "Heute")) { Box(Modifier.size(16.dp).border(2.dp, CalendarColors.today, CircleShape)) }
        LegendItem(tr("Jour noté", "Day logged", pl = "Dzień zapisany", uk = "День записано", es = "Día anotado", de = "Tag eingetragen")) { Box(Modifier.size(4.dp).clip(CircleShape).background(CalendarColors.logged)) }
    }
}

@Composable
private fun LegendItem(label: String, swatch: @Composable () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        swatch()
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}
