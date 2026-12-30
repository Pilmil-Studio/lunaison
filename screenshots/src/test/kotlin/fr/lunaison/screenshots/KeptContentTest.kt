package fr.lunaison.screenshots

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import fr.lunaison.ui.KeptContent
import kotlinx.coroutines.awaitCancellation
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class KeptContentTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    /** Replier ne doit ni annuler une opération en cours, ni figer un état synchronisé avec les réglages. */
    @Test
    fun replierGardeLeContenuVivant() {
        var visible by mutableStateOf(true)
        var setting by mutableStateOf("A")
        var shown = ""
        var disposed = 0
        var cancelled = 0
        var collapsedFrames = 0

        val view = ComposeView(paparazzi.context)
        view.setContent {
            KeptContent(visible) {
                var label by remember { mutableStateOf(setting) }
                LaunchedEffect(setting) { label = setting }
                shown = label
                DisposableEffect(Unit) { onDispose { disposed++ } }
                LaunchedEffect(Unit) {
                    try {
                        awaitCancellation()
                    } finally {
                        cancelled++
                    }
                }
            }
            LaunchedEffect(Unit) {
                withFrameNanos {}
                visible = false
                withFrameNanos {}
                setting = "B"
                repeat(3) { withFrameNanos {} }
                // Relevé avant que la capture ne détache la vue.
                if (disposed == 0 && cancelled == 0 && shown == "B") collapsedFrames++
            }
        }
        paparazzi.gif(view, name = "repli", end = 500L, fps = 20)

        assertEquals(1, collapsedFrames)
    }

    @Test
    fun replierLibereLeFocus() {
        var visible by mutableStateOf(true)
        var focused = false
        val history = mutableListOf<Boolean>()
        val requester = FocusRequester()

        val view = ComposeView(paparazzi.context)
        view.setContent {
            KeptContent(visible) {
                Box(Modifier.size(48.dp).focusRequester(requester).onFocusChanged { focused = it.isFocused }.focusable())
            }
            LaunchedEffect(Unit) {
                withFrameNanos {}
                requester.requestFocus()
                withFrameNanos {}
                history += focused
                visible = false
                repeat(3) { withFrameNanos {} }
                history += focused
                requester.requestFocus()
                withFrameNanos {}
                history += focused
            }
        }
        paparazzi.gif(view, name = "focus", end = 500L, fps = 20)

        assertEquals(listOf(true, false, false), history.take(3))
    }
}
