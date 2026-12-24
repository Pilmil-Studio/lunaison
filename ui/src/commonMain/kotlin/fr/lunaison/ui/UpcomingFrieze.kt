package fr.lunaison.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.cycle.Phase
import fr.lunaison.core.cycle.UpcomingDayForecast
import fr.lunaison.core.designsystem.LunaCard
import fr.lunaison.core.designsystem.SectionTitle
import fr.lunaison.core.designsystem.rememberHaptics
import fr.lunaison.core.designsystem.tabular
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.toEpochDay
import fr.lunaison.core.model.tr
import kotlinx.datetime.LocalDate

/** Ce qui change dans les 7 prochains jours. La frise ne nomme que les changements, jamais les jours qui ne changent rien. */
internal sealed interface UpcomingChange {
    /** Les règles deviennent probables à partir de [from]. */
    data class PeriodLikely(val from: LocalDate) : UpcomingChange

    /** La phase estimée passe à [phase] à partir de [from] (hors règles probables). */
    data class PhaseChange(val from: LocalDate, val phase: Phase) : UpcomingChange

    /** Même phase tous les jours de la semaine. */
    data object NoChange : UpcomingChange
}

/**
 * Nature d'un jour dans la frise : fait observé (aujourd'hui, noté ou non) ou estimation (jours suivants).
 * Chaque valeur dispose d'un encodage redondant (fond, contour, motif, repère géométrique et libellé),
 * lisible sans couleur.
 */
internal enum class FriezeKind {
    /** Aujourd'hui, saignement noté (fait observé). */
    OBSERVED_BLEEDING,

    /** Aujourd'hui, journée notée sans saignement (fait observé). */
    OBSERVED_LOGGED,

    /** Aujourd'hui, pas encore noté (l'absence de saisie ne signifie pas l'absence de règles). */
    OBSERVED_EMPTY,

    /** Jour futur estimé dans la plage de règles probables. */
    ESTIMATED_LIKELY_PERIOD,

    /** Jour futur estimé hors règles probables. */
    ESTIMATED_PHASE,
}

/** Une case de la frise : date, jour du cycle, phase et nature observée ou estimée. */
internal data class FriezeDay(
    val date: LocalDate,
    val dayOfCycle: Int,
    val phase: Phase,
    val kind: FriezeKind,
) {
    val isObserved: Boolean
        get() = kind == FriezeKind.OBSERVED_BLEEDING ||
            kind == FriezeKind.OBSERVED_LOGGED ||
            kind == FriezeKind.OBSERVED_EMPTY

    val isLikelyPeriod: Boolean
        get() = kind == FriezeKind.ESTIMATED_LIKELY_PERIOD
}

/**
 * Construit les jours de la frise : aujourd'hui (fait observé ou pas encore noté), suivi des [upcomingCount]
 * jours estimés. Logique pure, partagée Android/iOS.
 */
internal fun buildFriezeDays(
    cycle: CycleState.Known,
    todayLog: DayLog?,
    upcomingCount: Int = 7,
): List<FriezeDay> {
    val todayKind = when {
        todayLog?.flow?.isBleeding == true -> FriezeKind.OBSERVED_BLEEDING
        todayLog != null && !todayLog.isEmpty -> FriezeKind.OBSERVED_LOGGED
        else -> FriezeKind.OBSERVED_EMPTY
    }
    val todayEntry = FriezeDay(
        date = cycle.today,
        dayOfCycle = cycle.dayOfCycle,
        phase = cycle.phase,
        kind = todayKind,
    )
    val estimated = cycle.upcomingDayForecasts(upcomingCount).map { forecast ->
        FriezeDay(
            date = forecast.date,
            dayOfCycle = forecast.dayOfCycle,
            phase = forecast.phase,
            kind = if (forecast.inLikelyPeriod) FriezeKind.ESTIMATED_LIKELY_PERIOD else FriezeKind.ESTIMATED_PHASE,
        )
    }
    return listOf(todayEntry) + estimated
}

/**
 * Premier changement dans [forecasts], par rapport à la phase d'aujourd'hui ([startPhase]) et au fait qu'aujourd'hui
 * soit déjà un jour de règles probables ([startLikelyPeriod]). Logique pure.
 */
internal fun upcomingChange(
    startPhase: Phase,
    startLikelyPeriod: Boolean,
    forecasts: List<UpcomingDayForecast>,
): UpcomingChange {
    var previousPhase = startPhase
    var previousLikely = startLikelyPeriod
    for (f in forecasts) {
        if (f.inLikelyPeriod && !previousLikely) return UpcomingChange.PeriodLikely(f.date)
        if (!f.inLikelyPeriod && f.phase != previousPhase) return UpcomingChange.PhaseChange(f.date, f.phase)
        previousPhase = f.phase
        previousLikely = f.inLikelyPeriod
    }
    return UpcomingChange.NoChange
}

/** La phrase qui accompagne la frise : « Règles probables à partir de jeudi » ou « Pas de changement de phase cette semaine ». */
internal fun upcomingChangeText(change: UpcomingChange): String = when (change) {
    is UpcomingChange.PeriodLikely -> {
        val day = Format.weekdayInSentence(change.from)
        tr(
            "Règles probables à partir de $day",
            "Period likely from $day",
            pl = "Miesiączka prawdopodobna od dnia: $day",
            uk = "Імовірні місячні з дня: $day",
            es = "Regla probable a partir del $day",
            de = "Periode wahrscheinlich ab $day",
        )
    }
    is UpcomingChange.PhaseChange -> {
        val day = Format.weekdayInSentence(change.from)
        val phase = Format.phaseShort(change.phase)
        tr(
            "À partir de $day : $phase",
            "From $day: $phase",
            pl = "Od dnia $day: $phase",
            uk = "З дня $day: $phase",
            es = "A partir del $day: $phase",
            de = "Ab $day: $phase",
        )
    }
    UpcomingChange.NoChange -> tr(
        "Pas de changement de phase cette semaine",
        "No change of phase this week",
        pl = "Brak zmiany fazy w tym tygodniu",
        uk = "Цього тижня фаза не змінюється",
        es = "Sin cambio de fase esta semana",
        de = "Kein Phasenwechsel diese Woche",
    )
}

/** Étiquette courte distinguant fait observé, journée non notée et estimation. */
internal fun friezeKindLabel(kind: FriezeKind): String = when (kind) {
    FriezeKind.OBSERVED_BLEEDING, FriezeKind.OBSERVED_LOGGED -> tr(
        "Observé",
        "Observed",
        pl = "Zapisane",
        uk = "Записано",
        es = "Observado",
        de = "Eingetragen",
    )
    FriezeKind.OBSERVED_EMPTY -> tr(
        "Aujourd'hui (non noté)",
        "Today (not logged)",
        pl = "Dziś (niezapisane)",
        uk = "Сьогодні (не записано)",
        es = "Hoy (sin anotar)",
        de = "Heute (nicht eingetragen)",
    )
    FriezeKind.ESTIMATED_LIKELY_PERIOD, FriezeKind.ESTIMATED_PHASE -> tr(
        "Estimé",
        "Estimated",
        pl = "Szacowane",
        uk = "Оцінка",
        es = "Estimado",
        de = "Geschätzt",
    )
}

/** Description complète lue par TalkBack / VoiceOver pour chaque case de la frise. */
internal fun friezeDayDescription(day: FriezeDay, phaseName: String): String {
    val dateLabel = Format.weekday(day.date)
    val cycleDay = tr(
        "jour ${day.dayOfCycle}",
        "day ${day.dayOfCycle}",
        pl = "dzień ${day.dayOfCycle}",
        uk = "день ${day.dayOfCycle}",
        es = "día ${day.dayOfCycle}",
        de = "Tag ${day.dayOfCycle}",
    )
    val nature = when (day.kind) {
        FriezeKind.OBSERVED_BLEEDING -> tr(
            "fait observé, règles notées",
            "observed fact, period logged",
            pl = "fakt zapisany, miesiączka zapisana",
            uk = "записаний факт, відмічено місячні",
            es = "hecho observado, regla anotada",
            de = "eingetragene Beobachtung, Periode eingetragen",
        )
        FriezeKind.OBSERVED_LOGGED -> tr(
            "fait observé, journée notée",
            "observed fact, day logged",
            pl = "fakt zapisany, dzień zapisany",
            uk = "записаний факт, день записано",
            es = "hecho observado, día anotado",
            de = "eingetragene Beobachtung, Tag eingetragen",
        )
        FriezeKind.OBSERVED_EMPTY -> tr(
            "aujourd'hui, pas encore noté",
            "today, not logged yet",
            pl = "dzisiaj, jeszcze niezapisane",
            uk = "сьогодні, ще не записано",
            es = "hoy, aún sin anotar",
            de = "heute, noch nicht eingetragen",
        )
        FriezeKind.ESTIMATED_LIKELY_PERIOD -> tr(
            "estimation, règles probables",
            "estimate, period likely",
            pl = "szacunek, miesiączka prawdopodobna",
            uk = "оцінка, імовірні місячні",
            es = "estimación, regla probable",
            de = "Schätzung, Periode wahrscheinlich",
        )
        FriezeKind.ESTIMATED_PHASE -> tr(
            "estimation, $phaseName",
            "estimate, $phaseName",
            pl = "szacunek, $phaseName",
            uk = "оцінка, $phaseName",
            es = "estimación, $phaseName",
            de = "Schätzung, $phaseName",
        )
    }
    return listOf(dateLabel, cycleDay, nature).filter { it.isNotBlank() }.joinToString(", ")
}

/**
 * Résumé sobre affiché à la demande dans le panneau de détail (dévoilement progressif).
 * N'expose jamais de note libre ni de symptôme intime.
 */
internal fun friezeDetailSummary(day: FriezeDay, phaseName: String): String = when (day.kind) {
    FriezeKind.OBSERVED_BLEEDING -> tr(
        "Règles notées aujourd'hui (fait observé).",
        "Period logged today (observed fact).",
        pl = "Dziś zapisano miesiączkę (fakt zapisany).",
        uk = "Сьогодні відмічено місячні (записаний факт).",
        es = "Regla anotada hoy (hecho observado).",
        de = "Periode heute eingetragen (Beobachtung).",
    )
    FriezeKind.OBSERVED_LOGGED -> tr(
        "Journée notée aujourd'hui (fait observé).",
        "Day logged today (observed fact).",
        pl = "Dziś zapisano dzień (fakt zapisany).",
        uk = "Сьогодні день записано (записаний факт).",
        es = "Día anotado hoy (hecho observado).",
        de = "Tag heute eingetragen (Beobachtung).",
    )
    FriezeKind.OBSERVED_EMPTY -> tr(
        "Pas encore noté aujourd'hui. L'absence de saisie ne signifie pas l'absence de règles.",
        "Not logged yet today. No entry does not mean no period.",
        pl = "Dzisiaj jeszcze nic nie zapisano. Brak wpisu nie oznacza braku miesiączki.",
        uk = "Сьогодні ще нічого не записано. Відсутність запису не означає відсутність місячних.",
        es = "Aún sin anotar hoy. No haber anotado nada no significa que no haya regla.",
        de = "Heute noch nichts eingetragen. Kein Eintrag bedeutet nicht, dass keine Periode vorliegt.",
    )
    FriezeKind.ESTIMATED_LIKELY_PERIOD -> tr(
        "Règles probables (estimation). Calculé d'après vos cycles notés ; cela peut varier.",
        "Period likely (estimate). Calculated from the cycles you logged; it may vary.",
        pl = "Miesiączka prawdopodobna (szacunek). Obliczono na podstawie zapisanych cykli; może się zmieniać.",
        uk = "Імовірні місячні (оцінка). Розраховано за записаними циклами; можливі відхилення.",
        es = "Regla probable (estimación). Calculado a partir de tus ciclos anotados; puede variar.",
        de = "Periode wahrscheinlich (Schätzung). Berechnet aus den eingetragenen Zyklen; kann abweichen.",
    )
    FriezeKind.ESTIMATED_PHASE -> tr(
        "Phase estimée : $phaseName. Calculé d'après vos cycles notés ; cela peut varier.",
        "Estimated phase: $phaseName. Calculated from the cycles you logged; it may vary.",
        pl = "Szacowana faza: $phaseName. Obliczono na podstawie zapisanych cykli; może się zmieniać.",
        uk = "Орієнтовна фаза: $phaseName. Розраховано за записаними циклами; можливі відхилення.",
        es = "Fase estimada: $phaseName. Calculado a partir de tus ciclos anotados; puede variar.",
        de = "Geschätzte Phase: $phaseName. Berechnet aus den eingetragenen Zyklen; kann abweichen.",
    )
}

/**
 * Frise lisible sans couleur : aujourd'hui (fait observé, pastille pleine ou contour plein) suivi des 7 prochains
 * jours (estimations, contour en pointillés et hachures diagonales pour les règles probables). Chaque case est
 * cliquable (≥ 48 dp) pour dévoiler progressivement le détail du jour sans exposer d'information intime par défaut.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UpcomingFrieze(
    cycle: CycleState.Known,
    todayLog: DayLog? = null,
    onLogDay: ((LocalDate) -> Unit)? = null,
    initialSelectedDate: LocalDate? = null,
) {
    val forecasts = remember(cycle) { cycle.upcomingDayForecasts(7) }
    val days = remember(cycle, todayLog) { buildFriezeDays(cycle, todayLog, upcomingCount = 7) }
    val change = remember(cycle, forecasts) {
        upcomingChange(cycle.phase, cycle.today in cycle.next.likelyDays(), forecasts)
    }
    var selectedEpochDay by rememberSaveable(cycle.today.toEpochDay(), initialSelectedDate?.toEpochDay()) {
        mutableStateOf(initialSelectedDate?.toEpochDay())
    }
    val selectedDay = days.firstOrNull { it.date.toEpochDay() == selectedEpochDay }
    val colors = MaterialTheme.colorScheme
    val fontScale = LocalDensity.current.fontScale
    val reduceMotion = LocalReduceMotion.current
    val haptics = rememberHaptics()
    val circleSize = (40f * fontScale.coerceIn(1f, 1.6f)).dp
    val minItemWidth = maxOf(52.dp, (52f * fontScale.coerceIn(1f, 1.8f)).dp)

    SectionTitle(
        tr(
            "Dans les 7 prochains jours",
            "In the next 7 days",
            pl = "W ciągu najbliższych 7 dni",
            uk = "Протягом наступних 7 днів",
            es = "En los próximos 7 días",
            de = "In den nächsten 7 Tagen",
        ),
    )
    LunaCard(
        modifier = if (reduceMotion) Modifier else Modifier.animateContentSize(),
    ) {
        Text(upcomingChangeText(change), style = MaterialTheme.typography.titleMedium)

        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val spacing = 4.dp
            val fitsAll = maxWidth >= minItemWidth * days.size + spacing * (days.size - 1)
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (fitsAll) Modifier else Modifier.horizontalScroll(rememberScrollState()))
                    .padding(vertical = 4.dp),
            ) {
                days.forEach { day ->
                    val isSelected = selectedDay?.date == day.date
                    val phaseName = Format.phaseShort(day.phase)
                    val toggleLabel = if (isSelected) {
                        tr("Masquer le détail", "Hide details", pl = "Ukryj szczegóły", uk = "Сховати деталі", es = "Ocultar detalle", de = "Details ausblenden")
                    } else {
                        tr("Afficher le détail", "Show details", pl = "Pokaż szczegóły", uk = "Показати деталі", es = "Mostrar detalle", de = "Details anzeigen")
                    }
                    val stateText = if (isSelected) {
                        tr("Détail affiché", "Details shown", pl = "Szczegóły widoczne", uk = "Деталі показано", es = "Detalle visible", de = "Details sichtbar")
                    } else {
                        tr("Détail masqué", "Details hidden", pl = "Szczegóły ukryte", uk = "Деталі приховано", es = "Detalle oculto", de = "Details ausgeblendet")
                    }
                    val itemModifier = (if (fitsAll) Modifier.weight(1f) else Modifier.width(minItemWidth))
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .then(
                            if (isSelected) {
                                Modifier
                                    .background(colors.surfaceContainerHigh)
                                    .border(2.dp, colors.primary, RoundedCornerShape(16.dp))
                            } else {
                                Modifier
                            },
                        )
                        .clickable(role = Role.Button, onClickLabel = toggleLabel) {
                            haptics.selection()
                            val epoch = day.date.toEpochDay()
                            selectedEpochDay = if (selectedEpochDay == epoch) null else epoch
                        }
                        .clearAndSetSemantics {
                            selected = isSelected
                            stateDescription = stateText
                            contentDescription = friezeDayDescription(day, phaseName)
                        }
                        .padding(vertical = 6.dp, horizontal = 2.dp)

                    Column(
                        modifier = itemModifier,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            if (day.isObserved) {
                                tr("Auj.", "Tod.", pl = "Dziś", uk = "Сьог.", es = "Hoy", de = "Heu.")
                            } else {
                                Format.shortWeekday(day.date)
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (day.isObserved) FontWeight.Bold else FontWeight.Normal,
                            ),
                            color = if (day.isObserved) colors.primary else colors.onSurfaceVariant,
                            maxLines = 1,
                            textAlign = TextAlign.Center,
                        )
                        FriezeDayCircle(day = day, circleSize = circleSize)
                        FriezeDayMarker(kind = day.kind)
                    }
                }
            }
        }

        if (selectedDay != null) {
            FriezeDetailPanel(
                day = selectedDay,
                onLogDay = onLogDay,
                onClose = { selectedEpochDay = null },
            )
        } else {
            Text(
                tr(
                    "Appuyez sur un jour pour afficher son détail.",
                    "Tap a day to view its details.",
                    pl = "Dotknij dnia, aby zobaczyć szczegóły.",
                    uk = "Торкніться дня, щоб переглянути деталі.",
                    es = "Pulsa un día para ver su detalle.",
                    de = "Tippe auf einen Tag, um Details anzuzeigen.",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }

        FriezeLegend()

        Text(
            tr(
                "Les jours estimés sont calculés d'après vos cycles notés et peuvent varier.",
                "Estimated days are calculated from the cycles you logged and may vary.",
                pl = "Szacowane dni są obliczane na podstawie zapisanych cykli i mogą się zmieniać.",
                uk = "Орієнтовні дні розраховано за записаними циклами; вони можуть відрізнятися.",
                es = "Los días estimados se calculan a partir de tus ciclos anotados y pueden variar.",
                de = "Geschätzte Tage werden aus den eingetragenen Zyklen berechnet und können abweichen.",
            ),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
    }
}

/** Pastille du jour : pleine pour fait observé, contour plein pour aujourd'hui non noté, pointillés (et hachures) pour estimation. */
@Composable
private fun FriezeDayCircle(day: FriezeDay, circleSize: Dp) {
    val colors = MaterialTheme.colorScheme
    val innerFill = when (day.kind) {
        FriezeKind.OBSERVED_BLEEDING -> colors.secondary
        FriezeKind.OBSERVED_LOGGED -> colors.primary
        FriezeKind.OBSERVED_EMPTY,
        FriezeKind.ESTIMATED_LIKELY_PERIOD,
        FriezeKind.ESTIMATED_PHASE,
        -> colors.surfaceContainerLowest
    }
    val textColor = when (day.kind) {
        FriezeKind.OBSERVED_BLEEDING -> colors.onSecondary
        FriezeKind.OBSERVED_LOGGED -> colors.onPrimary
        FriezeKind.OBSERVED_EMPTY,
        FriezeKind.ESTIMATED_LIKELY_PERIOD,
        FriezeKind.ESTIMATED_PHASE,
        -> colors.onSurface
    }
    val ringColor = when (day.kind) {
        FriezeKind.OBSERVED_BLEEDING -> colors.secondary
        FriezeKind.OBSERVED_LOGGED, FriezeKind.OBSERVED_EMPTY -> colors.primary
        FriezeKind.ESTIMATED_LIKELY_PERIOD -> colors.secondary
        FriezeKind.ESTIMATED_PHASE -> colors.onSurfaceVariant
    }
    val hatchColor = colors.secondary.copy(alpha = 0.18f)

    Box(
        modifier = Modifier
            .size(circleSize)
            .drawBehind {
                val strokeWidth = when (day.kind) {
                    FriezeKind.ESTIMATED_LIKELY_PERIOD -> 2.5.dp.toPx()
                    FriezeKind.OBSERVED_BLEEDING,
                    FriezeKind.OBSERVED_LOGGED,
                    FriezeKind.OBSERVED_EMPTY,
                    -> 2.dp.toPx()
                    FriezeKind.ESTIMATED_PHASE -> 1.5.dp.toPx()
                }
                val pathEffect = when (day.kind) {
                    FriezeKind.ESTIMATED_LIKELY_PERIOD -> PathEffect.dashPathEffect(floatArrayOf(8f, 5f))
                    FriezeKind.ESTIMATED_PHASE -> PathEffect.dashPathEffect(floatArrayOf(6f, 5f))
                    else -> null
                }
                drawCircle(
                    color = ringColor,
                    radius = size.minDimension / 2f - strokeWidth / 2f,
                    style = Stroke(width = strokeWidth, pathEffect = pathEffect),
                )
            }
            .padding(4.dp)
            .clip(CircleShape)
            .background(innerFill)
            .drawBehind {
                if (day.isLikelyPeriod) {
                    val step = 6.dp.toPx()
                    val stroke = 1.5.dp.toPx()
                    var x = -size.height
                    while (x < size.width + size.height) {
                        drawLine(
                            color = hatchColor,
                            start = Offset(x, size.height),
                            end = Offset(x + size.height, 0f),
                            strokeWidth = stroke,
                        )
                        x += step
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            day.date.dayOfMonth.toString(),
            style = MaterialTheme.typography.labelLarge.tabular().copy(
                fontWeight = if (day.isObserved || day.isLikelyPeriod) FontWeight.Bold else FontWeight.Medium,
            ),
            color = textColor,
        )
    }
}

/** Repère géométrique sous la pastille, redondant avec le contour pour la lecture sans couleur. */
@Composable
private fun FriezeDayMarker(kind: FriezeKind) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier.height(10.dp).clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        when (kind) {
            FriezeKind.OBSERVED_BLEEDING -> Box(
                Modifier.size(7.dp).clip(CircleShape).background(colors.secondary),
            )
            FriezeKind.OBSERVED_LOGGED -> Box(
                Modifier.size(7.dp).clip(RoundedCornerShape(1.5.dp)).background(colors.primary),
            )
            FriezeKind.OBSERVED_EMPTY -> Box(
                Modifier.size(7.dp).border(1.5.dp, colors.primary, CircleShape),
            )
            FriezeKind.ESTIMATED_LIKELY_PERIOD -> Box(
                Modifier.size(6.dp).rotate(45f).background(colors.secondary),
            )
            FriezeKind.ESTIMATED_PHASE -> Box(
                Modifier.width(8.dp).height(2.dp).clip(CircleShape).background(colors.onSurfaceVariant),
            )
        }
    }
}

/** Panneau de détail déroulé à la demande lorsqu'un jour de la frise est sélectionné. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FriezeDetailPanel(
    day: FriezeDay,
    onLogDay: ((LocalDate) -> Unit)?,
    onClose: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val phaseName = Format.phaseShort(day.phase)
    val badgeBorderColor = if (day.isLikelyPeriod) colors.secondary else if (day.isObserved) colors.primary else colors.onSurfaceVariant

    Surface(
        color = colors.surfaceContainerHigh,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    Format.weekday(day.date),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                )
                Surface(
                    color = if (day.kind == FriezeKind.OBSERVED_BLEEDING) {
                        colors.secondary
                    } else if (day.kind == FriezeKind.OBSERVED_LOGGED) {
                        colors.primary
                    } else {
                        colors.surfaceContainerLowest
                    },
                    contentColor = if (day.kind == FriezeKind.OBSERVED_BLEEDING) {
                        colors.onSecondary
                    } else if (day.kind == FriezeKind.OBSERVED_LOGGED) {
                        colors.onPrimary
                    } else {
                        colors.onSurface
                    },
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, badgeBorderColor),
                ) {
                    Text(
                        friezeKindLabel(day.kind),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
            Text(
                tr(
                    "Jour ${day.dayOfCycle} du cycle",
                    "Cycle day ${day.dayOfCycle}",
                    pl = "Dzień ${day.dayOfCycle} cyklu",
                    uk = "День ${day.dayOfCycle} циклу",
                    es = "Día ${day.dayOfCycle} del ciclo",
                    de = "Zyklustag ${day.dayOfCycle}",
                ),
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
            )
            Text(
                friezeDetailSummary(day, phaseName),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (day.isObserved && onLogDay != null) {
                    TextButton(
                        onClick = { onLogDay(day.date) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(
                            if (day.kind == FriezeKind.OBSERVED_EMPTY) {
                                tr("Noter aujourd'hui", "Log today", pl = "Zanotuj dziś", uk = "Записати сьогодні", es = "Anotar hoy", de = "Heute eintragen")
                            } else {
                                tr("Modifier aujourd'hui", "Edit today", pl = "Edytuj dziś", uk = "Змінити сьогодні", es = "Editar hoy", de = "Heute bearbeiten")
                            },
                        )
                    }
                }
                TextButton(
                    onClick = onClose,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(tr("Fermer", "Close", pl = "Zamknij", uk = "Закрити", es = "Cerrar", de = "Schließen"))
                }
            }
        }
    }
}

/** Légende compacte en FlowRow reprenant les mêmes codes graphiques (plein, pointillés, hachures) sans couleur seule. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FriezeLegend() {
    val colors = MaterialTheme.colorScheme
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        FriezeLegendItem(
            label = tr("Observé (plein)", "Observed (solid)", pl = "Zapisane (pełne)", uk = "Записано (суцільне)", es = "Observado (relleno)", de = "Eingetragen (gefüllt)"),
            swatch = {
                Box(
                    Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(colors.primary),
                )
            },
        )
        FriezeLegendItem(
            label = tr("Estimé (pointillés)", "Estimated (dashed)", pl = "Szacowane (przerywane)", uk = "Оцінка (пунктир)", es = "Estimado (discontinuo)", de = "Geschätzt (gestrichelt)"),
            swatch = {
                Box(
                    Modifier
                        .size(14.dp)
                        .drawBehind {
                            val stroke = 1.5.dp.toPx()
                            drawCircle(
                                color = colors.onSurfaceVariant,
                                radius = size.minDimension / 2f - stroke / 2f,
                                style = Stroke(width = stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 3f))),
                            )
                        },
                )
            },
        )
        FriezeLegendItem(
            label = tr("Règles probables (hachuré)", "Period likely (hatched)", pl = "Miesiączka prawdopodobna (kreskowane)", uk = "Імовірні місячні (штриховка)", es = "Regla probable (rayado)", de = "Periode wahrscheinlich (schraffiert)"),
            swatch = {
                val hatchColor = colors.secondary.copy(alpha = 0.28f)
                Box(
                    Modifier
                        .size(14.dp)
                        .drawBehind {
                            val stroke = 2.dp.toPx()
                            drawCircle(
                                color = colors.secondary,
                                radius = size.minDimension / 2f - stroke / 2f,
                                style = Stroke(width = stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 3f))),
                            )
                        }
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceContainerLowest)
                        .drawBehind {
                            val step = 4.dp.toPx()
                            var x = -size.height
                            while (x < size.width + size.height) {
                                drawLine(
                                    color = hatchColor,
                                    start = Offset(x, size.height),
                                    end = Offset(x + size.height, 0f),
                                    strokeWidth = 1.dp.toPx(),
                                )
                                x += step
                            }
                        },
                )
            },
        )
    }
}

@Composable
private fun FriezeLegendItem(label: String, swatch: @Composable () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.semantics(mergeDescendants = true) { },
    ) {
        Box(Modifier.clearAndSetSemantics { }) { swatch() }
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
