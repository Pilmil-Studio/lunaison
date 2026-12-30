package fr.lunaison.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.clearAndSetSemantics
import kotlin.math.roundToInt

/**
 * Replie [content] sans le retirer de la composition : les copies en cours, les sélecteurs de fichiers et les
 * dialogues survivent au repli. Replié, rien n'est placé à l'écran, annoncé par le lecteur d'écran ni focalisable.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun KeptContent(visible: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val fraction by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (LocalReduceMotion.current) snap() else spring(),
    )
    // Un champ masqué qui garde le focus continuerait d'enregistrer les frappes.
    val focusManager = LocalFocusManager.current
    var hasFocus by remember { mutableStateOf(false) }
    LaunchedEffect(visible) { if (!visible && hasFocus) focusManager.clearFocus() }
    Column(
        modifier
            .onFocusChanged { hasFocus = it.hasFocus }
            .focusProperties { if (!visible) enter = { FocusRequester.Cancel } }
            .focusGroup()
            .then(if (visible) Modifier else Modifier.clearAndSetSemantics {})
            .clipToBounds()
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                val height = (placeable.height * fraction).roundToInt()
                layout(placeable.width, height) { if (height > 0) placeable.place(0, 0) }
            },
    ) { content() }
}
