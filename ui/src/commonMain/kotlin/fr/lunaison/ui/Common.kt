package fr.lunaison.ui

import fr.lunaison.core.designsystem.pageColor
import androidx.compose.ui.graphics.Color
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import fr.lunaison.core.model.tr

/** Colonne de page défilante, avec les marges communes et un léger dégradé d'arrière-plan. */
@Composable
fun Page(
    modifier: Modifier = Modifier,
    safeDrawing: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val ground = pageColor(colors)
    // La surface fixe la couleur du texte, y compris hors de la barre de navigation (démarrage, thème sombre).
    Surface(color = colors.background) {
        PageColumn(modifier = modifier, safeDrawing = safeDrawing, ground = ground, content = content)
    }
}

@Composable
private fun PageColumn(
    modifier: Modifier,
    safeDrawing: Boolean,
    ground: Color,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ground)
            .then(modifier)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .then(if (safeDrawing) Modifier.safeDrawingPadding() else Modifier)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = {
            content()
            Spacer(Modifier.height(24.dp))
        },
    )
}

// Une seule page reste interactive et exposée aux lecteurs d’écran pendant le fondu.
@Composable
internal fun Modifier.fadeOnChange(target: Any): Modifier {
    if (LocalReduceMotion.current) return this
    val opacity = remember { Animatable(1f) }
    var previous by remember { mutableStateOf(target) }
    LaunchedEffect(target) {
        if (previous != target) {
            previous = target
            opacity.snapTo(0.7f)
            opacity.animateTo(1f, tween(durationMillis = 150))
        }
    }
    return graphicsLayer { alpha = opacity.value }
}

/** Titre de page, avec un retour libellé si la page n'est pas un onglet. */
@Composable
fun PageTitle(title: String, onBack: (() -> Unit)? = null, subtitle: String? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Retour", "Back", pl = "Wstecz", uk = "Назад", es = "Atrás", de = "Zurück"))
            }
            Spacer(Modifier.width(4.dp))
        }
        Column {
            Text(title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.semantics { heading() })
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun Bullet(text: String) {
    Row {
        Text("•", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(end = 10.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun Muted(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = modifier)
}

object Links {
    val PRIVACY: String
        get() = tr("https://lunaison.pilmil.org/confidentialite.html", "https://lunaison.pilmil.org/en/privacy.html")
    const val SOURCES = "https://lunaison.pilmil.org/references.html"

    /** Ancre de la fiche sur la page des sources, au format de documentation/sources.md. */
    fun sourcesOf(articleId: String) = "$SOURCES#fiche-$articleId"
    val WEBSITE: String
        get() = tr(
            "https://lunaison.pilmil.org/",
            "https://lunaison.pilmil.org/en/",
            pl = "https://lunaison.pilmil.org/pl/",
            uk = "https://lunaison.pilmil.org/uk/",
            es = "https://lunaison.pilmil.org/es/",
            de = "https://lunaison.pilmil.org/de/",
        )
    const val SOURCE = "https://github.com/Pilmil-Studio/lunaison"
    const val CONTACT = "mailto:contact@pilmil.org"
}
