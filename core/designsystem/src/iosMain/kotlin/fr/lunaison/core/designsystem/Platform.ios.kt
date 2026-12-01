package fr.lunaison.core.designsystem

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UINotificationFeedbackGenerator
import platform.UIKit.UINotificationFeedbackType
import platform.UIKit.UISelectionFeedbackGenerator

/** Pas de couleurs dynamiques sur iOS : le thème retombe sur Prune. */
actual val dynamicColorsSupported: Boolean = false

@Composable
internal actual fun dynamicColorScheme(dark: Boolean): ColorScheme? = null

private class IosHaptics : Haptics {
    private val selectionGenerator = UISelectionFeedbackGenerator()
    private val notificationGenerator = UINotificationFeedbackGenerator()

    override fun selection() {
        selectionGenerator.selectionChanged()
    }

    override fun confirm() {
        notificationGenerator.notificationOccurred(UINotificationFeedbackType.UINotificationFeedbackTypeSuccess)
    }
}

@Composable
actual fun rememberHaptics(): Haptics = remember { IosHaptics() }
