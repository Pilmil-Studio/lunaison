package fr.lunaison.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.designsystem.nightSky
import fr.lunaison.core.designsystem.pageColor
import fr.lunaison.core.model.toEpochDay
import kotlin.math.abs

private const val MIN_LIT = 0.1f
private const val RESTING_LIT = 0.15f
private val SkyInk = Color(0xFFFFF7EC)
private val MoonLight = Color(0xFFFFEDCC)

/**
 * Part éclairée de la lune dessinée : fine au début du cycle, pleine au milieu. C'est un décor qui suit
 * l'avancée du cycle, pas la phase astronomique ni une indication de fertilité.
 */
internal fun moonLit(dayOfCycle: Int, cycleLength: Int): Float {
    if (cycleLength <= 0) return RESTING_LIT
    val progress = (dayOfCycle.toFloat() / cycleLength).coerceIn(0f, 1f)
    return (1f - abs(1f - 2f * progress)).coerceIn(MIN_LIT, 1f)
}

internal fun moonLit(cycle: CycleState): Float {
    val known = cycle as? CycleState.Known ?: return RESTING_LIT
    val daysLeft = (known.next.earliest.toEpochDay() - known.today.toEpochDay()).toInt().coerceAtLeast(0)
    return moonLit(known.dayOfCycle, known.dayOfCycle + daysLeft)
}

/** En-tête de l'accueil, bord à bord : ciel du soir aux couleurs de la palette, salut, date, lune et collines. */
@Composable
internal fun NightSkyHeader(greeting: String, date: String, lit: Float, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val sky = nightSky(colors)
    val ground = pageColor(colors)
    val farHill = lerp(sky.first(), colors.secondary, 0.35f)
    val nearHill = lerp(sky.first(), colors.primary, 0.25f)
    Box(modifier.bleed(horizontal = 20.dp, top = 16.dp).fillMaxWidth()) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(Brush.verticalGradient(sky))
            drawStars()
            val radius = 52.dp.toPx()
            val center = Offset(size.width / 2f, size.height - 126.dp.toPx())
            drawCircle(
                Brush.radialGradient(listOf(MoonLight.copy(alpha = 0.45f), Color.Transparent), center, radius * 2f),
                radius * 2f,
                center,
            )
            drawMoon(center, radius, lit, lerp(sky[1], MoonLight, 0.16f))
            drawHill(farHill, 82.dp.toPx(), 34.dp.toPx(), rising = true)
            drawHill(nearHill, 52.dp.toPx(), 28.dp.toPx(), rising = false)
            drawHill(ground, 22.dp.toPx(), 16.dp.toPx(), rising = true)
        }
        Column(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 28.dp)) {
            Text(greeting, style = MaterialTheme.typography.headlineSmall.copy(fontStyle = FontStyle.Italic), color = SkyInk)
            Text(
                date,
                style = MaterialTheme.typography.headlineMedium,
                color = SkyInk,
                modifier = Modifier.semantics { heading() },
            )
            // Place réservée à la lune et aux collines : le texte grandit au-dessus sans les recouvrir.
            Spacer(Modifier.height(196.dp))
        }
    }
}

/** Sort des marges de [Page] pour toucher les bords de l'écran. */
private fun Modifier.bleed(horizontal: Dp, top: Dp): Modifier = layout { measurable, constraints ->
    val side = horizontal.roundToPx()
    val up = top.roundToPx()
    val width = constraints.maxWidth + 2 * side
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    layout(constraints.maxWidth, placeable.height - up) { placeable.place(-side, -up) }
}

private fun DrawScope.drawStars() {
    val stars = listOf(0.08f to 0.40f, 0.21f to 0.55f, 0.84f to 0.46f, 0.92f to 0.30f, 0.71f to 0.08f, 0.13f to 0.68f, 0.90f to 0.63f, 0.33f to 0.36f)
    stars.forEachIndexed { index, (x, y) ->
        drawCircle(SkyInk.copy(alpha = 0.7f), (if (index % 3 == 0) 1.8f else 1.1f).dp.toPx(), Offset(size.width * x, size.height * y))
    }
}

/** Disque sombre, puis la partie éclairée entre le bord droit et le terminateur elliptique. */
private fun DrawScope.drawMoon(center: Offset, radius: Float, lit: Float, shadow: Color) {
    drawCircle(shadow, radius, center)
    val disc = Rect(center, radius)
    val half = abs(1f - 2f * lit) * radius
    val terminator = Rect(center.x - half, disc.top, center.x + half, disc.bottom)
    val path = Path().apply {
        arcTo(disc, -90f, 180f, forceMoveTo = true)
        if (half < 0.5f) {
            lineTo(center.x, disc.top)
        } else {
            arcTo(terminator, 90f, if (lit > 0.5f) 180f else -180f, forceMoveTo = false)
        }
        close()
    }
    drawPath(path, MoonLight)
}

private fun DrawScope.drawHill(color: Color, height: Float, swell: Float, rising: Boolean) {
    val base = size.height - height
    val (start, end) = if (rising) base + swell to base else base to base + swell
    val path = Path().apply {
        moveTo(0f, start)
        cubicTo(size.width * 0.3f, start - swell, size.width * 0.65f, end + swell, size.width, end)
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(path, color)
}
