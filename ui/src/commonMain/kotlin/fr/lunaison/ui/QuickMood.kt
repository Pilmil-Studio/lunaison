package fr.lunaison.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.lunaison.core.designsystem.SectionTitle
import fr.lunaison.core.designsystem.rememberHaptics
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Mood
import fr.lunaison.core.model.tr

private val QUICK_MOODS = listOf(Mood.CALM, Mood.HAPPY, Mood.SENSITIVE, Mood.IRRITABLE)

internal fun DayLog.toggleMood(mood: Mood): DayLog = copy(moods = if (mood in moods) moods - mood else moods + mood)

/** Le ressenti du jour en un geste, depuis l'accueil. La saisie complète reste dans « Ma journée ». */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun QuickMoodRow(log: DayLog, onChange: (DayLog) -> Unit) {
    val haptics = rememberHaptics()
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle(tr("Comment vous sentez-vous ?", "How are you feeling?", pl = "Jak się czujesz?", uk = "Як ви почуваєтеся?", es = "¿Cómo te sientes?", de = "Wie fühlst du dich?"))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QUICK_MOODS.forEach { mood ->
                val selected = mood in log.moods
                Column(
                    modifier = Modifier
                        .widthIn(min = 64.dp)
                        .toggleable(value = selected, role = Role.Checkbox) {
                            haptics.selection()
                            onChange(log.toggleMood(mood))
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (selected) colors.secondaryContainer else colors.surface,
                        shadowElevation = 3.dp,
                        border = if (selected) BorderStroke(2.dp, colors.secondary) else null,
                    ) {
                        val ink = if (selected) colors.onSecondaryContainer else colors.onSurface
                        Canvas(Modifier.size(60.dp)) { drawFace(mood, ink) }
                    }
                    Text(mood.label, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

private fun DrawScope.drawFace(mood: Mood, ink: Color) {
    val w = size.width
    val h = size.height
    val line = 2.4.dp.toPx()
    drawCircle(ink, 2.4.dp.toPx(), Offset(w * 0.37f, h * 0.42f))
    drawCircle(ink, 2.4.dp.toPx(), Offset(w * 0.63f, h * 0.42f))
    val mouth = Size(w * 0.34f, h * 0.22f)
    val stroke = Stroke(line, cap = StrokeCap.Round)
    when (mood) {
        Mood.HAPPY -> drawArc(ink, 0f, 180f, false, Offset(w * 0.33f, h * 0.50f), mouth, style = stroke)
        Mood.CALM -> drawArc(ink, 25f, 130f, false, Offset(w * 0.33f, h * 0.48f), mouth, style = stroke)
        Mood.IRRITABLE -> drawLine(ink, Offset(w * 0.35f, h * 0.66f), Offset(w * 0.65f, h * 0.66f), line, StrokeCap.Round)
        else -> drawArc(ink, 205f, 130f, false, Offset(w * 0.33f, h * 0.62f), mouth, style = stroke)
    }
}
