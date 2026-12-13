package fr.lunaison.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Icônes vectorielles du guide et des applications compagnon, dessinées à la main
 * dans le même esprit que les pictogrammes de saisie (sans dépendance externe).
 */
internal object GuideIcons {
    /** Livre ouvert : onglet « Comprendre ». */
    val learnBook: ImageVector by lazy {
        strokeIcon("learnBook") {
            // Page gauche
            moveTo(12f, 6.5f)
            curveTo(10f, 4.8f, 6.5f, 4.5f, 3.5f, 5f)
            lineTo(3.5f, 18f)
            curveTo(6.5f, 17.5f, 10f, 17.8f, 12f, 19.5f)
            // Page droite
            moveTo(12f, 6.5f)
            curveTo(14f, 4.8f, 17.5f, 4.5f, 20.5f, 5f)
            lineTo(20.5f, 18f)
            curveTo(17.5f, 17.5f, 14f, 17.8f, 12f, 19.5f)
            // Reliure centrale
            moveTo(12f, 6.5f)
            lineTo(12f, 19.5f)
        }
    }

    /** Repère illustré avec courbe cyclique harmonieuse : encart des schémas interactifs. */
    val interactiveDiagrams: ImageVector by lazy {
        strokeIcon("interactiveDiagrams") {
            // Repère (axes)
            moveTo(3.5f, 4.5f)
            lineTo(3.5f, 19.5f)
            lineTo(20.5f, 19.5f)
            // Courbe cyclique / hormonale
            moveTo(6.5f, 15f)
            curveTo(8f, 6.5f, 11.5f, 6.5f, 13f, 12f)
            curveTo(14f, 15.5f, 15.5f, 15.5f, 16.5f, 12.5f)
            curveTo(17.5f, 9.5f, 19f, 9.5f, 20.5f, 13f)
        }
    }

    /** Feuille sobre : application compagnon Respire. */
    val respire: ImageVector by lazy {
        strokeIcon("respire") {
            // Limbe
            moveTo(6.5f, 17.5f)
            curveTo(5.5f, 10.5f, 10.5f, 5.5f, 19.5f, 4.5f)
            curveTo(18.5f, 13.5f, 13.5f, 18.5f, 6.5f, 17.5f)
            close()
            // Tige et nervure centrale
            moveTo(4.5f, 19.5f)
            lineTo(14.5f, 9.5f)
        }
    }

    /** Croissant de lune apaisant : application compagnon Sommelle. */
    val sommelle: ImageVector by lazy {
        strokeIcon("sommelle") {
            moveTo(20.2f, 14.2f)
            arcTo(8.5f, 8.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 9.8f, 3.8f)
            arcTo(7.5f, 7.5f, 0f, isMoreThanHalf = false, isPositiveArc = false, 20.2f, 14.2f)
            close()
        }
    }
}

private fun strokeIcon(name: String, draw: PathBuilder.() -> Unit): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
        .path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = draw,
        )
        .build()
