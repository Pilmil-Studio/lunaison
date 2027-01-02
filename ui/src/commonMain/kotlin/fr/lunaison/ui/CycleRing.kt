package fr.lunaison.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.cycle.Phase
import fr.lunaison.core.designsystem.numberLarge
import fr.lunaison.core.model.daysTo
import fr.lunaison.core.model.tr
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Vrai pour dessiner l'anneau tout de suite, sans animation d'apparition (captures d'écran, tests).
 * Sur Android, Compose applique déjà seul l'échelle de durée des animations du système : la réduction
 * des animations de l'appareil rend donc l'apparition instantanée.
 */
val LocalReduceMotion = staticCompositionLocalOf { false }

/** Un arc de phase, en fraction du tour (0 = haut, sens horaire). */
internal data class RingArc(val phase: Phase, val start: Float, val end: Float)

/** Géométrie de l'anneau en fractions du tour : arcs de phase, repère d'aujourd'hui et plage probable des prochaines règles. */
internal data class RingGeometry(
    val arcs: List<RingArc>,
    val today: Float,
    val rangeStart: Float,
    val rangeSweep: Float,
)

/** Découpe le cycle estimé en arcs. L'arc « ovulation » n'existe que si la fenêtre fertile est affichée. */
internal fun ringGeometry(cycle: CycleState.Known, showFertility: Boolean): RingGeometry {
    val periodDays = cycle.stats.periodLength
    val length = maxOf(cycle.lastStart.daysTo(cycle.next.start), periodDays + 2)
    val period = periodDays.coerceIn(1, length - 1)
    val ovulationDay = (cycle.lastStart.daysTo(cycle.ovulationDate) + 1).coerceIn(period + 1, length)
    fun frac(day: Int) = day.toFloat() / length

    val fertileStart = maxOf(period + 1, ovulationDay - 5)
    val fertileEnd = minOf(length, ovulationDay + 1)
    val arcs = buildList {
        add(RingArc(Phase.MENSTRUAL, 0f, frac(period)))
        if (showFertility && fertileStart <= fertileEnd) {
            if (fertileStart > period + 1) add(RingArc(Phase.FOLLICULAR, frac(period), frac(fertileStart - 1)))
            add(RingArc(Phase.OVULATION, frac(fertileStart - 1), frac(fertileEnd)))
            if (fertileEnd < length) add(RingArc(Phase.LUTEAL, frac(fertileEnd), 1f))
        } else {
            add(RingArc(Phase.FOLLICULAR, frac(period), frac(ovulationDay)))
            if (ovulationDay < length) add(RingArc(Phase.LUTEAL, frac(ovulationDay), 1f))
        }
    }
    val rangeStart = cycle.lastStart.daysTo(cycle.next.earliest).toFloat() / length
    val rangeEnd = (cycle.lastStart.daysTo(cycle.next.latest) + 1).toFloat() / length
    // En retard, le repère reste au bout de la plage plutôt que de tourner indéfiniment.
    val today = min((cycle.dayOfCycle - 0.5f) / length, rangeEnd).coerceAtLeast(0f)
    return RingGeometry(arcs, today, rangeStart, (rangeEnd - rangeStart).coerceAtLeast(1f / length))
}

internal fun phaseColor(phase: Phase, colors: ColorScheme): Color = when (phase) {
    Phase.MENSTRUAL, Phase.LATE -> colors.secondary
    // Teinte adoucie de la couleur principale, contrastée (>= 3,7:1 sur les 8 palettes) et plus pâle que la phase lutéale.
    Phase.FOLLICULAR -> lerp(colors.primary, colors.primaryContainer, 0.35f)
    // Couleur tertiaire dédiée du thème (contrastée en clair comme en sombre).
    Phase.OVULATION -> colors.tertiary
    Phase.LUTEAL -> colors.primary
}

/** Teinte du halo radial derrière l'anneau : chaleureuse pendant les règles, brume apaisée à l'ovulation, douce ailleurs. */
internal fun phaseHaloColor(phase: Phase, colors: ColorScheme): Color = when (phase) {
    Phase.MENSTRUAL -> colors.secondary
    Phase.OVULATION -> colors.tertiary
    Phase.FOLLICULAR, Phase.LUTEAL, Phase.LATE -> colors.primary
}

/** Légende compacte de l'anneau : une pastille de couleur et le nom de chaque phase, la phase en cours en gras. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CycleRingLegend(current: Phase, showFertility: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val phases = if (showFertility) {
        listOf(Phase.MENSTRUAL, Phase.FOLLICULAR, Phase.OVULATION, Phase.LUTEAL)
    } else {
        listOf(Phase.MENSTRUAL, Phase.FOLLICULAR, Phase.LUTEAL)
    }
    // Les arcs sont décrits par la description de l'anneau : la légende est redondante pour un lecteur d'écran.
    FlowRow(
        modifier = modifier.fillMaxWidth().clearAndSetSemantics { },
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        phases.forEach { phase ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(phaseColor(phase, colors)))
                val style = MaterialTheme.typography.labelSmall
                Text(
                    Format.phaseShort(phase),
                    style = if (phase == current) style.copy(fontWeight = FontWeight.ExtraBold) else style,
                )
            }
        }
    }
}

/** « Prochaines règles probablement entre le 3 mars et le 7 mars » : la plage, jamais une date unique et sûre. */
internal fun rangeSentence(cycle: CycleState.Known): String {
    val from = Format.dayMonth(cycle.next.earliest)
    val to = Format.dayMonth(cycle.next.latest)
    return if (cycle.next.earliest == cycle.next.latest) {
        tr(
            "Prochaines règles probablement vers le $from",
            "Next period likely around $from",
            pl = "Następna miesiączka prawdopodobnie około $from",
            uk = "Наступні місячні, ймовірно, близько $from",
            es = "Próxima regla probablemente hacia el $from",
            de = "Nächste Periode wahrscheinlich um den $from",
        )
    } else {
        tr(
            "Prochaines règles probablement entre le $from et le $to",
            "Next period likely between $from and $to",
            pl = "Następna miesiączka prawdopodobnie między $from a $to",
            uk = "Наступні місячні, ймовірно, між $from і $to",
            es = "Próxima regla probablemente entre el $from y el $to",
            de = "Nächste Periode wahrscheinlich zwischen dem $from und dem $to",
        )
    }
}

/** Description complète pour un lecteur d'écran : jour, phase, plage probable en toutes lettres. */
internal fun ringDescription(cycle: CycleState.Known, showFertility: Boolean, irregular: Boolean): String {
    val day = tr(
        "Jour ${cycle.dayOfCycle} du cycle",
        "Cycle day ${cycle.dayOfCycle}",
        pl = "Dzień cyklu ${cycle.dayOfCycle}",
        uk = "День циклу ${cycle.dayOfCycle}",
        es = "Día ${cycle.dayOfCycle} del ciclo",
        de = "Zyklustag ${cycle.dayOfCycle}",
    )
    val parts = mutableListOf(day, Format.phaseShort(cycle.phase))
    when {
        cycle.inPeriod -> Unit
        cycle.daysLate > 0 -> parts += Format.nextPeriod(cycle)
        else -> {
            parts += rangeSentence(cycle)
            if (showFertility) Format.fertileWindow(cycle)?.let { parts += it }
        }
    }
    if (irregular) {
        parts += tr(
            "Cycles irréguliers : repères indicatifs",
            "Irregular cycles: approximate guide only",
            pl = "Nieregularne cykle: wartości orientacyjne",
            uk = "Нерегулярні цикли: орієнтовні межі",
            es = "Ciclos irregulares: referencias orientativas",
            de = "Unregelmäßige Zyklen: nur Richtwerte",
        )
    }
    return parts.joinToString(". ") { it.trimEnd('.') } + "."
}

/**
 * Anneau du cycle : un arc par phase, le repère d'aujourd'hui, et la plage probable des prochaines règles
 * dessinée comme un halo flou (jamais un trait net, pour que l'incertitude se voie). Au centre, le jour du cycle
 * en gros chiffres et la phase. À poser sur une carte `primaryContainer` (`LunaCard(featured = true)`).
 */
@Composable
fun CycleRing(
    cycle: CycleState.Known,
    showFertility: Boolean,
    irregular: Boolean,
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.primaryContainer,
) {
    val geometry = remember(cycle, showFertility) { ringGeometry(cycle, showFertility) }
    val description = ringDescription(cycle, showFertility, irregular)
    val progress = rememberRingProgress()
    val colors = MaterialTheme.colorScheme
    val content = LocalContentColor.current
    val track = content.copy(alpha = 0.12f)
    // Plage probable : cachée pendant les règles, estompée quand elles sont déjà en retard.
    val bandAlpha = when {
        cycle.inPeriod -> 0f
        cycle.daysLate > 0 -> 0.6f
        else -> 1f
    }
    val haloColor = phaseHaloColor(cycle.phase, colors)
    val largeText = LocalDensity.current.fontScale >= 1.5f
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        RingBox(modifier, description) {
            Canvas(Modifier.fillMaxSize()) {
                val haloRadius = size.minDimension / 2f
                if (haloRadius > 0f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            0f to haloColor.copy(alpha = 0.11f),
                            0.65f to haloColor.copy(alpha = 0.05f),
                            1f to Color.Transparent,
                            center = center,
                            radius = haloRadius,
                        ),
                        radius = haloRadius,
                        center = center,
                    )
                }
                val stroke = RING_STROKE.toPx()
                val radius = size.minDimension / 2f - stroke * 1.4f
                if (radius <= 0f) return@Canvas
                val topLeft = Offset(center.x - radius, center.y - radius)
                val arcSize = Size(radius * 2f, radius * 2f)
                drawCircle(track, radius, style = Stroke(stroke))
                if (bandAlpha > 0f) {
                    val band = colors.secondary
                    val a = progress * bandAlpha
                    drawBand(geometry, band, 0.12f * a, stroke * 2.6f, topLeft, arcSize)
                    drawBand(geometry, band, 0.18f * a, stroke * 1.9f, topLeft, arcSize)
                }
                drawPhaseArcs(geometry, colors, cycle.phase, irregular, progress, stroke, radius, topLeft, arcSize)
                if (bandAlpha > 0f) drawBand(geometry, colors.secondary, 0.38f * progress * bandAlpha, stroke, topLeft, arcSize)
                drawTodayMarker(geometry.today, progress, content, container, stroke, radius)
            }
            if (largeText) {
                Text("${cycle.dayOfCycle}", style = MaterialTheme.typography.numberLarge.copy(fontSize = 32.sp), maxLines = 1)
            }
            if (!largeText) BoxWithConstraints(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                val density = LocalDensity.current
                val innerWidth = (maxWidth - RING_STROKE * 4).coerceAtLeast(80.dp)
                val maxNumberSp = with(density) { (innerWidth * 0.34f).toSp() }
                val maxLabelSp = with(density) { (innerWidth * 0.11f).toSp() }
                val maxPhaseSp = with(density) { (innerWidth * 0.14f).toSp() }
                val labelStyle = MaterialTheme.typography.labelMedium.let {
                    if (it.fontSize.value > maxLabelSp.value) it.copy(fontSize = maxLabelSp) else it
                }
                val numberStyle = MaterialTheme.typography.numberLarge.let {
                    if (it.fontSize.value > maxNumberSp.value) it.copy(fontSize = maxNumberSp) else it
                }
                val phaseStyle = MaterialTheme.typography.titleMedium.let {
                    if (it.fontSize.value > maxPhaseSp.value) it.copy(fontSize = maxPhaseSp) else it
                }
                Column(
                    Modifier.widthIn(max = innerWidth).padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        tr("Jour", "Day", pl = "Dzień", uk = "День", es = "Día", de = "Tag"),
                        style = labelStyle.copy(lineHeight = 1.2.em),
                        maxLines = 1,
                    )
                    Text("${cycle.dayOfCycle}", style = numberStyle.copy(lineHeight = 1.1.em), maxLines = 1)
                    Text(
                        Format.phaseShort(cycle.phase),
                        style = phaseStyle.copy(lineHeight = 1.15.em),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                    )
                }
            }
        }
        if (largeText) {
            Text(
                tr("Jour ${cycle.dayOfCycle}", "Day ${cycle.dayOfCycle}", pl = "Dzień ${cycle.dayOfCycle}", uk = "День ${cycle.dayOfCycle}", es = "Día ${cycle.dayOfCycle}", de = "Tag ${cycle.dayOfCycle}") + " · " + Format.phaseShort(cycle.phase),
                modifier = Modifier.clearAndSetSemantics { },
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Anneau sans cycle à montrer (rien de noté, ou prévisions en pause) : juste la piste et un mot au centre. */
@Composable
fun EmptyCycleRing(label: String, modifier: Modifier = Modifier, maxSize: Dp = 220.dp) {
    val track = LocalContentColor.current.copy(alpha = 0.12f)
    RingBox(modifier, label, maxSize) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = RING_STROKE.toPx()
            drawCircle(track, size.minDimension / 2f - stroke * 1.4f, style = Stroke(stroke))
        }
        Text(
            label,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 40.dp),
        )
    }
}

private val RING_STROKE = 18.dp

@Composable
private fun RingBox(modifier: Modifier, description: String, maxSize: Dp = 300.dp, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .widthIn(max = maxSize)
            .fillMaxWidth()
            .aspectRatio(1f)
            .clearAndSetSemantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) { content() }
}

/** Avancement de l'apparition (0 à 1). Immédiat si [LocalReduceMotion] est vrai. */
@Composable
private fun rememberRingProgress(): Float {
    val reduce = LocalReduceMotion.current
    var started by remember { mutableStateOf(reduce) }
    LaunchedEffect(Unit) { started = true }
    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = if (reduce) 0 else 900, easing = FastOutSlowInEasing),
        label = "cycleRing",
    )
    return progress
}

private fun DrawScope.drawPhaseArcs(
    geometry: RingGeometry,
    colors: ColorScheme,
    current: Phase,
    irregular: Boolean,
    progress: Float,
    stroke: Float,
    radius: Float,
    topLeft: Offset,
    arcSize: Size,
) {
    // Un petit vide entre deux arcs, en tenant compte du bout arrondi du trait.
    val gap = 2.5f + (stroke / 2f / radius) * 180f / PI.toFloat()
    val dashEffect = if (irregular) PathEffect.dashPathEffect(floatArrayOf(stroke * 1.6f, stroke * 1.2f), 0f) else null
    geometry.arcs.forEach { arc ->
        val from = arc.start * 360f
        val to = min(arc.end, progress) * 360f
        if (to <= from) return@forEach
        var start = from + gap
        var end = if (arc.end <= progress) to - gap else to
        if (end < start) {
            start = (from + to) / 2f
            end = start + 0.01f
        }
        drawArc(
            color = phaseColor(arc.phase, colors),
            startAngle = -90f + start,
            sweepAngle = end - start,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(
                width = if (arc.phase == current) stroke * 1.3f else stroke,
                cap = if (irregular) StrokeCap.Butt else StrokeCap.Round,
                pathEffect = dashEffect,
            ),
        )
    }
}

/** Halo de la plage probable : dégradé qui s'estompe aux deux bouts, tracé en couches de largeurs différentes. */
private fun DrawScope.drawBand(
    geometry: RingGeometry,
    color: Color,
    alpha: Float,
    width: Float,
    topLeft: Offset,
    arcSize: Size,
) {
    if (alpha <= 0f) return
    val sweepFraction = geometry.rangeSweep.coerceAtMost(0.95f)
    val brush = Brush.sweepGradient(
        0f to Color.Transparent,
        sweepFraction / 2f to color.copy(alpha = alpha),
        sweepFraction to Color.Transparent,
        1f to Color.Transparent,
        center = center,
    )
    rotate(degrees = -90f + geometry.rangeStart * 360f, pivot = center) {
        drawArc(
            brush = brush,
            startAngle = 0f,
            sweepAngle = sweepFraction * 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width),
        )
    }
}

private fun DrawScope.drawTodayMarker(
    fraction: Float,
    progress: Float,
    ring: Color,
    container: Color,
    stroke: Float,
    radius: Float,
) {
    val visible = ((progress - fraction.coerceAtMost(0.95f)) / 0.05f).coerceIn(0f, 1f)
    if (visible <= 0f) return
    val angle = (-90f + fraction * 360f) * PI.toFloat() / 180f
    val position = Offset(center.x + radius * cos(angle), center.y + radius * sin(angle))
    drawCircle(ring, stroke * 0.85f * visible, position)
    drawCircle(container, stroke * 0.4f * visible, position)
}
