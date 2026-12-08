package fr.lunaison.tiles

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import fr.lunaison.MainActivity
import fr.lunaison.R
import fr.lunaison.core.data.LunaisonRepositoryProvider
import fr.lunaison.reminders.ReminderWorker
import fr.lunaison.ui.LINK_LOG
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Tuile des réglages rapides « Noter ma journée ». Comme les raccourcis de l'icône, elle ne fait qu'ouvrir Lunaison
 * sur la journée du jour : rien n'est lu ni écrit ici, et le code est demandé comme d'habitude.
 * Téléphone verrouillé, Android demande d'abord le déverrouillage. En mode discret, la tuile ne s'appelle que « Lunaison ».
 */
class LogTileService : TileService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onStartListening() {
        super.onStartListening()
        val repository = (applicationContext as? LunaisonRepositoryProvider)?.repository
        scope.launch {
            val discreet = repository?.let { withContext(Dispatchers.IO) { it.settingsOnce().discreetNotifications } } ?: false
            val tile = qsTile ?: return@launch
            tile.label = getString(if (discreet) R.string.app_name else R.string.tile_log)
            tile.state = Tile.STATE_INACTIVE
            tile.updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        if (isLocked) unlockAndRun { openLog() } else openLog()
    }

    // Les deux formes de startActivityAndCollapse : PendingIntent à partir d'Android 14, Intent avant.
    @SuppressLint("StartActivityAndCollapseDeprecated")
    private fun openLog() {
        val intent = Intent(this, MainActivity::class.java)
            .setAction(Intent.ACTION_VIEW)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            .putExtra(ReminderWorker.EXTRA_OPEN, LINK_LOG)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startActivityAndCollapse(PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
