package fr.lunaison.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import fr.lunaison.core.designsystem.rememberHaptics
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.Symptom

/**
 * Pictogrammes de la saisie du jour, dessinés à la main (aucune dépendance d'icônes en plus) :
 * gouttes de plus en plus pleines pour le flux, jauge à traits pour la douleur, glyphes de symptômes.
 */

private const val DROP_FILL_TOP = 0.04f
private const val DROP_FILL_BOTTOM = 0.96f

/** Part de la goutte remplie : un quart pour les traces, jusqu'à la goutte pleine pour un flux abondant. */
internal fun Flow.dropFill(): Float = (ordinal + 1) / Flow.entries.size.toFloat()

/** Nombre de traits allumés de la jauge : 0 (aucune) à 3 (forte). */
internal fun Pain.gaugeLevel(): Int = ordinal.coerceIn(0, GAUGE_BARS)

private const val GAUGE_BARS = 3

/** Goutte dont le remplissage monte avec [fill] (0 à 1) ; le contour reste toujours visible. */
@Composable
internal fun FlowDrop(fill: Float, modifier: Modifier = Modifier) {
    val color = LocalContentColor.current
    Canvas(modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val drop = Path().apply {
            moveTo(w * 0.5f, h * DROP_FILL_TOP)
            cubicTo(w * 0.5f, h * DROP_FILL_TOP, w * 0.88f, h * 0.45f, w * 0.88f, h * 0.64f)
            cubicTo(w * 0.88f, h * 0.84f, w * 0.7f, h * DROP_FILL_BOTTOM, w * 0.5f, h * DROP_FILL_BOTTOM)
            cubicTo(w * 0.3f, h * DROP_FILL_BOTTOM, w * 0.12f, h * 0.84f, w * 0.12f, h * 0.64f)
            cubicTo(w * 0.12f, h * 0.45f, w * 0.5f, h * DROP_FILL_TOP, w * 0.5f, h * DROP_FILL_TOP)
            close()
        }
        val top = h * (DROP_FILL_BOTTOM - (DROP_FILL_BOTTOM - DROP_FILL_TOP) * fill.coerceIn(0f, 1f))
        clipRect(top = top) { drawPath(drop, color) }
        drawPath(drop, color, style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Round))
    }
}

/** Jauge de douleur : trois traits de hauteur croissante, [level] d'entre eux allumés. */
@Composable
internal fun PainGauge(level: Int, modifier: Modifier = Modifier) {
    val color = LocalContentColor.current
    Canvas(modifier.size(20.dp)) {
        val barWidth = size.width * 0.22f
        val gap = (size.width - GAUGE_BARS * barWidth) / (GAUGE_BARS - 1)
        for (i in 0 until GAUGE_BARS) {
            val barHeight = size.height * (0.4f + 0.3f * i)
            drawRoundRect(
                color = if (i < level) color else color.copy(alpha = 0.3f),
                topLeft = Offset(i * (barWidth + gap), size.height - barHeight),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2),
            )
        }
    }
}

private fun PathBuilder.circle(cx: Float, cy: Float, r: Float) {
    moveTo(cx - r, cy)
    arcTo(r, r, 0f, true, true, cx + r, cy)
    arcTo(r, r, 0f, true, true, cx - r, cy)
}

private fun glyph(name: String, draw: PathBuilder.() -> Unit): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
        .path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = draw,
        )
        .build()

private object SymptomGlyphs {
    val headache by lazy {
        glyph("headache") {
            circle(12f, 12f, 8f)
            moveTo(13f, 8f); lineTo(10.5f, 12.5f); lineTo(13.5f, 12.5f); lineTo(11f, 16.5f)
        }
    }
    val backPain by lazy {
        glyph("backPain") {
            moveTo(12f, 3f); lineTo(12f, 21f)
            moveTo(8f, 7f); lineTo(16f, 7f)
            moveTo(9f, 12f); lineTo(15f, 12f)
            moveTo(8f, 17f); lineTo(16f, 17f)
        }
    }
    val bloating by lazy {
        glyph("bloating") {
            circle(12f, 12f, 8.5f)
            moveTo(8f, 13f); curveTo(9.5f, 16f, 14.5f, 16f, 16f, 13f)
        }
    }
    val nausea by lazy {
        glyph("nausea") {
            moveTo(3f, 9f); curveTo(5f, 6f, 7f, 6f, 9f, 9f); reflectiveCurveTo(13f, 12f, 15f, 9f); reflectiveCurveTo(19f, 6f, 21f, 9f)
            moveTo(3f, 16f); curveTo(5f, 13f, 7f, 13f, 9f, 16f); reflectiveCurveTo(13f, 19f, 15f, 16f); reflectiveCurveTo(19f, 13f, 21f, 16f)
        }
    }
    val fatigue by lazy {
        glyph("fatigue") {
            moveTo(3f, 8f); lineTo(18f, 8f); lineTo(18f, 16f); lineTo(3f, 16f); close()
            moveTo(21f, 11f); lineTo(21f, 13f)
            moveTo(7f, 12f); lineTo(7.5f, 12f)
        }
    }
    val sleep by lazy {
        glyph("sleep") {
            moveTo(20f, 14.5f)
            arcTo(8f, 8f, 0f, true, true, 9.5f, 4f)
            arcTo(6.5f, 6.5f, 0f, false, false, 20f, 14.5f)
            close()
        }
    }
    val cramps by lazy {
        glyph("cramps") {
            moveTo(2.5f, 12f); lineTo(6f, 6f); lineTo(10f, 18f); lineTo(14f, 6f); lineTo(18f, 18f); lineTo(21.5f, 12f)
        }
    }
    val digestive by lazy {
        glyph("digestive") {
            moveTo(5f, 6f); lineTo(19f, 6f); curveTo(19f, 12f, 5f, 10f, 5f, 16f); curveTo(5f, 19f, 8f, 19f, 10f, 19f); lineTo(16f, 19f)
        }
    }
}

/** Pictogramme des symptômes les plus fréquents ; les autres restent en texte seul. */
internal fun Symptom.glyph(): ImageVector? = when (this) {
    Symptom.HEADACHE -> SymptomGlyphs.headache
    Symptom.BACK_PAIN -> SymptomGlyphs.backPain
    Symptom.BLOATING -> SymptomGlyphs.bloating
    Symptom.NAUSEA -> SymptomGlyphs.nausea
    Symptom.FATIGUE -> SymptomGlyphs.fatigue
    Symptom.SLEEP -> SymptomGlyphs.sleep
    Symptom.CRAMPS -> SymptomGlyphs.cramps
    Symptom.DIGESTIVE -> SymptomGlyphs.digestive
    else -> null
}

/** Pastilles à choix multiple avec pictogramme facultatif ; une coche remplace le pictogramme quand la pastille est choisie. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun <T> IconChoiceChips(
    options: List<T>,
    label: (T) -> String,
    icon: (T) -> ImageVector?,
    isSelected: (T) -> Boolean,
    onToggle: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberHaptics()
    val colors = MaterialTheme.colorScheme
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { option ->
            val selected = isSelected(option)
            val glyph = icon(option)
            FilterChip(
                selected = selected,
                onClick = {
                    haptics.selection()
                    onToggle(option)
                },
                label = { Text(label(option), style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(vertical = 10.dp)) },
                leadingIcon = when {
                    selected -> {
                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    }
                    glyph != null -> {
                        { Icon(glyph, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    }
                    else -> null
                },
                shape = RoundedCornerShape(16.dp),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = colors.outlineVariant.copy(alpha = 0.45f),
                    selectedBorderColor = colors.primary,
                    borderWidth = 1.dp,
                    selectedBorderWidth = 1.5.dp,
                ),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = colors.surfaceContainer,
                    labelColor = colors.onSurface,
                    iconColor = colors.onSurfaceVariant,
                    selectedContainerColor = colors.primaryContainer,
                    selectedLabelColor = colors.onPrimaryContainer,
                    selectedLeadingIconColor = colors.onPrimaryContainer,
                ),
            )
        }
    }
}
