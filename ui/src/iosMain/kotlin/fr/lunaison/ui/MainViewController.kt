package fr.lunaison.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.ComposeUIViewController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.lunaison.core.data.ProfileManager
import fr.lunaison.core.data.create
import fr.lunaison.core.designsystem.LunaisonTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import platform.UIKit.UIViewController

private var requestedLink by mutableStateOf<String?>(null)

/** Point d'entrée appelé par la coque SwiftUI (`iosApp`) : toute l'appli est dans `:ui`. */
fun MainViewController(appVersion: String = "1.5.0"): UIViewController {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val profiles = ProfileManager.create(scope)
    scope.launch {
        try {
            profiles.cleanupOrphanedStores()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Reprise non bloquante : la prochaine restauration complète relancera le nettoyage.
        }
    }
    val biometric = IosBiometricUnlock()
    return ComposeUIViewController {
        // Code PIN et thème sont des réglages globaux : toujours lus dans la base du profil principal.
        val repo = remember { profiles.main }
        val settings by repo.settings.collectAsStateWithLifecycle(initialValue = null)
        LunaisonTheme(palette = settings?.themePalette?.name ?: "PLUM") {
            LunaisonApp(
                profiles = profiles,
                settings = settings,
                versionName = appVersion,
                link = requestedLink,
                onLinkHandled = { requestedLink = null },
                biometric = biometric,
            )
        }
    }
}

fun openLink(link: String) {
    requestedLink = link
}
