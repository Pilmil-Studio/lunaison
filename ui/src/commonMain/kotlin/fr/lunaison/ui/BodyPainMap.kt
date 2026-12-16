package fr.lunaison.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import fr.lunaison.core.model.DayTag

private data class Spot(val tag: DayTag, val x: Int, val y: Int)

// Face à la silhouette, son côté gauche est à droite de l'écran.
private fun spots(back: Boolean) = buildList {
    add(Spot(DayTag.LOCATION_HEAD, 110, 26))
    add(Spot(DayTag.LOCATION_LEFT, if (back) 60 else 160, 138))
    add(Spot(DayTag.LOCATION_RIGHT, if (back) 160 else 60, 138))
    add(Spot(DayTag.LOCATION_LEGS, 88, 302))
    if (back) {
        add(Spot(DayTag.LOCATION_BACK, 110, 158))
    } else {
        add(Spot(DayTag.LOCATION_CHEST, 110, 78))
        add(Spot(DayTag.LOCATION_ABDOMEN, 110, 126))
        add(Spot(DayTag.LOCATION_LOWER, 110, 174))
        add(Spot(DayTag.LOCATION_PELVIS, 110, 222))
    }
}

@Composable
internal fun BodyPainMap(selected: Set<DayTag>, onToggle: (DayTag) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var back by rememberSaveable { mutableStateOf(false) }
    TextButton(onClick = { expanded = !expanded }) {
        Text(if (expanded) {
            tr6("Masquer la carte", "Hide map", "Ukryj mapę", "Сховати карту", "Ocultar mapa", "Karte ausblenden")
        } else {
            tr6("Situer sur le corps", "Show body map", "Pokaż mapę ciała", "Показати карту тіла", "Mostrar mapa corporal", "Körperkarte anzeigen")
        })
    }
    if (!expanded) return
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // La silhouette a une taille fixe : trop à l'étroit, les puces suffisent et « Voir de dos » n'a plus d'objet.
        if (maxWidth < 220.dp) {
            Text(tr6("Utilisez la liste ci-dessous.", "Use the list below.", "Użyj listy poniżej.", "Скористайтеся списком нижче.", "Usa la lista inferior.", "Nutze die Liste unten."))
            return@BoxWithConstraints
        }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(220.dp, 398.dp)) {
                val body = MaterialTheme.colorScheme.secondaryContainer
                val ink = MaterialTheme.colorScheme.onSecondaryContainer
                val accent = MaterialTheme.colorScheme.primary
                val foreground = MaterialTheme.colorScheme.onPrimary
                Canvas(Modifier.fillMaxSize()) {
                    withTransform({ scale(size.width / 220f, size.height / 398f, Offset.Zero) }) {
                        drawCircle(body, 24f, Offset(110f, 27f))
                        drawLine(body, Offset(110f, 43f), Offset(110f, 72f), 24f)
                        for (side in listOf(-1f, 1f)) {
                            val shoulder = Offset(110 + side * 48, 77f)
                            drawLine(body, Offset(110f, 76f), shoulder, 38f, StrokeCap.Round)
                            drawLine(body, shoulder, Offset(110 + side * 85, 219f), 24f, StrokeCap.Round)
                            drawLine(body, Offset(110 + side * 24, 220f), Offset(110 + side * 21, 373f), 38f, StrokeCap.Round)
                        }
                        drawOval(body, Offset(57f, 51f), Size(106f, 181f))
                        drawOval(body, Offset(52f, 166f), Size(116f, 88f))
                        if (back) drawLine(ink, Offset(110f, 68f), Offset(110f, 197f), 1.5f)
                    }
                }
                spots(back).forEach { spot ->
                    val checked = spot.tag in selected
                    val label = spot.tag.label
                    Canvas(
                        Modifier.absoluteOffset((spot.x - 24).dp, (spot.y - 24).dp)
                            .size(48.dp)
                            .semantics { contentDescription = label }
                            .toggleable(checked, role = Role.Checkbox) { onToggle(spot.tag) },
                    ) {
                        drawCircle(if (checked) accent else body, 11.dp.toPx())
                        drawCircle(ink, 11.dp.toPx(), style = Stroke(1.5.dp.toPx()))
                        if (checked) {
                            drawLine(foreground, center + Offset(-5.dp.toPx(), 0f), center + Offset(-1.dp.toPx(), 4.dp.toPx()), 2.dp.toPx())
                            drawLine(foreground, center + Offset(-1.dp.toPx(), 4.dp.toPx()), center + Offset(6.dp.toPx(), -4.dp.toPx()), 2.dp.toPx())
                        }
                    }
                }
            }
            TextButton(onClick = { back = !back }) {
                Text(if (back) tr6("Voir de face", "Show front", "Pokaż przód", "Вид спереду", "Ver de frente", "Vorderansicht")
                else tr6("Voir de dos", "Show back", "Pokaż tył", "Вид ззаду", "Ver de espalda", "Rückansicht"))
            }
        }
    }
}
