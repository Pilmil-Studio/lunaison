package fr.lunaison

import android.os.Bundle
import android.content.Intent
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import fr.lunaison.reminders.ReminderWorker
import android.view.WindowManager
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.lunaison.core.data.ProfileManager
import fr.lunaison.core.designsystem.LunaColors
import fr.lunaison.core.designsystem.LunaisonTheme
import fr.lunaison.ui.LINK_MEDICATION
import fr.lunaison.ui.LunaisonApp
import fr.lunaison.ui.medicationLink
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** FragmentActivity plutôt que ComponentActivity : la demande d'empreinte du système en a besoin. */
class MainActivity : FragmentActivity() {

    /** Écran demandé par une notification, consommé une fois la navigation faite. */
    private var pendingLink by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Écran protégé avant tout rendu : la protection n'est levée qu'une fois les réglages lus, sans code PIN.
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        enableEdgeToEdge()
        if (savedInstanceState == null) pendingLink = linkOf(intent)
        val app = application as LunaisonApplication
        val biometric = AndroidBiometricUnlock(this)
        setContent {
            // Ouverture de la base chiffrée (Keystore + SQLCipher) hors du fil principal pour éviter tout ANR.
            val profiles by produceState<ProfileManager?>(initialValue = null, app) {
                value = withContext(Dispatchers.IO) { app.profiles }
            }
            val currentProfiles = profiles
            if (currentProfiles == null) {
                val color = if (isSystemInDarkTheme()) LunaColors.Night else LunaColors.Cream
                Box(Modifier.fillMaxSize().background(color))
                return@setContent
            }
            // Code PIN et thème sont des réglages globaux : toujours lus dans la base du profil principal.
            val settings by currentProfiles.main.settings.collectAsStateWithLifecycle(initialValue = null)
            val loaded = settings != null
            val active by currentProfiles.active.collectAsStateWithLifecycle()
            val hasPin = settings?.pinHash != null || !active.isMain
            LaunchedEffect(loaded, hasPin) {
                if (!loaded) return@LaunchedEffect
                if (hasPin) {
                    window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }
            // Tant que les réglages sont inconnus, LunaisonApp n'affiche qu'un voile uni : la palette de repli ne se voit pas.
            LunaisonTheme(palette = settings?.themePalette?.name ?: "PLUM") {
                LunaisonApp(
                    currentProfiles,
                    settings,
                    BuildConfig.VERSION_NAME,
                    link = pendingLink,
                    onLinkHandled = { pendingLink = null },
                    biometric = biometric,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingLink = linkOf(intent)
    }

    private fun linkOf(intent: Intent): String? {
        val open = intent.getStringExtra(ReminderWorker.EXTRA_OPEN)
        return if (open == LINK_MEDICATION) medicationLink(intent.getStringExtra(ReminderWorker.EXTRA_DATE)) else open
    }
}
