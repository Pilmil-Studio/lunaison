package fr.lunaison.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/**
 * Micro-illustrations organiques et sobres tracées au pinceau vectoriel, sans aucune dépendance externe.
 * Purement décoratives : aucun nœud sémantique n'est exposé à TalkBack.
 */

/** Fin croissant de lune accompagné d'un point lumineux discret, posé à côté du salut sur l'accueil. */
@Composable
fun LunaCrescentMark(modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    Canvas(modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val crescent = Path().apply {
            moveTo(w * 0.60f, h * 0.14f)
            cubicTo(w * 0.14f, h * 0.18f, w * 0.12f, h * 0.78f, w * 0.74f, h * 0.84f)
            cubicTo(w * 0.34f, h * 0.74f, w * 0.34f, h * 0.32f, w * 0.60f, h * 0.14f)
            close()
        }
        drawPath(crescent, color = primary.copy(alpha = 0.16f))
        drawPath(
            crescent,
            color = primary,
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        val star = Offset(w * 0.77f, h * 0.34f)
        drawCircle(color = secondary.copy(alpha = 0.22f), radius = 3.1.dp.toPx(), center = star)
        drawCircle(color = secondary, radius = 1.6.dp.toPx(), center = star)
    }
}

/** Petite tasse chaude aux deux volutes de vapeur organiques, pour adoucir la carte des jours douloureux. */
@Composable
fun WarmCupMark(modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    Canvas(modifier.size(36.dp)) {
        val w = size.width
        val h = size.height
        val cupStroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val steamStroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

        val steam = Path().apply {
            moveTo(w * 0.39f, h * 0.39f)
            cubicTo(w * 0.33f, h * 0.30f, w * 0.45f, h * 0.21f, w * 0.38f, h * 0.12f)
            moveTo(w * 0.55f, h * 0.39f)
            cubicTo(w * 0.49f, h * 0.31f, w * 0.61f, h * 0.23f, w * 0.54f, h * 0.15f)
        }
        drawPath(steam, color = secondary.copy(alpha = 0.85f), style = steamStroke)

        val bowl = Path().apply {
            moveTo(w * 0.20f, h * 0.48f)
            lineTo(w * 0.72f, h * 0.48f)
            cubicTo(w * 0.72f, h * 0.74f, w * 0.59f, h * 0.84f, w * 0.46f, h * 0.84f)
            cubicTo(w * 0.33f, h * 0.84f, w * 0.20f, h * 0.74f, w * 0.20f, h * 0.48f)
            close()
        }
        drawPath(bowl, color = primary.copy(alpha = 0.10f))
        drawPath(bowl, color = primary, style = cupStroke)

        val handle = Path().apply {
            moveTo(w * 0.72f, h * 0.54f)
            cubicTo(w * 0.88f, h * 0.54f, w * 0.88f, h * 0.74f, w * 0.69f, h * 0.74f)
        }
        drawPath(handle, color = primary, style = cupStroke)

        drawLine(
            color = primary.copy(alpha = 0.55f),
            start = Offset(w * 0.26f, h * 0.91f),
            end = Offset(w * 0.66f, h * 0.91f),
            strokeWidth = 1.7.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

/** Courbe lunaire posée sur un horizon calme, pour les cartes de pause et d'apaisement. */
@Composable
fun CalmHorizonMark(modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    Canvas(modifier.size(32.dp)) {
        val w = size.width
        val h = size.height

        val dome = Path().apply {
            moveTo(w * 0.26f, h * 0.61f)
            cubicTo(w * 0.30f, h * 0.26f, w * 0.70f, h * 0.26f, w * 0.74f, h * 0.61f)
        }
        drawPath(dome, color = secondary.copy(alpha = 0.14f))
        drawPath(
            dome,
            color = secondary.copy(alpha = 0.85f),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        val horizon = Path().apply {
            moveTo(w * 0.10f, h * 0.68f)
            cubicTo(w * 0.36f, h * 0.62f, w * 0.64f, h * 0.74f, w * 0.90f, h * 0.68f)
        }
        drawPath(
            horizon,
            color = primary,
            style = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        drawLine(
            color = primary.copy(alpha = 0.45f),
            start = Offset(w * 0.30f, h * 0.81f),
            end = Offset(w * 0.70f, h * 0.81f),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}
