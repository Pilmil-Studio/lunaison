package fr.lunaison.core.designsystem

import androidx.compose.runtime.Composable

/** Retour tactile discret. Sur les plateformes sans vibreur, les appels ne font rien. */
interface Haptics {
    /** Un léger « tic » quand une sélection change (pastille, segment, onglet, section dépliée). */
    fun selection()

    /** Un retour un peu plus net pour une action aboutie (enregistrement, validation). */
    fun confirm()
}

/**
 * Retour tactile lié à la vue courante. Android : `performHapticFeedback` (CONTEXT_CLICK, CONFIRM dès Android 11).
 * iOS : UISelectionFeedbackGenerator et UINotificationFeedbackGenerator.
 * À appeler dans la composition, puis `haptics.selection()` dans le gestionnaire de clic.
 */
@Composable
expect fun rememberHaptics(): Haptics
