package fr.lunaison.widget

import android.app.KeyguardManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import fr.lunaison.MainActivity
import fr.lunaison.R
import fr.lunaison.core.cycle.CycleAnalyzer
import fr.lunaison.core.data.LunaisonRepository
import fr.lunaison.core.data.LunaisonRepositoryProvider
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.now
import fr.lunaison.reminders.ReminderWorker
import fr.lunaison.ui.LINK_LOG
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

/**
 * Widget d'accueil sobre et discret : affiche le jour du cycle avec une action rapide en 1 appui,
 * ou reste strictement neutre (sans donnée intime ni écriture directe) dès que le code PIN,
 * les notifications discrètes ou le verrouillage système sont actifs.
 */
class LunaisonWidget : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_WIDGET_QUICK_PERIOD) {
            val provider = context.applicationContext as? LunaisonRepositoryProvider ?: return
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    handleQuickPeriod(context.applicationContext, provider.repository)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    android.util.Log.w("LunaisonWidget", "Échec saisie rapide widget", e)
                } finally {
                    pendingResult.finish()
                }
            }
            return
        }
        super.onReceive(context, intent)
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val provider = context.applicationContext as? LunaisonRepositoryProvider ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                renderWidgets(context, provider.repository, appWidgetManager, appWidgetIds)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.w("LunaisonWidget", "Échec mise à jour widget", e)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_WIDGET_QUICK_PERIOD = "fr.lunaison.widget.QUICK_PERIOD"

        suspend fun updateAll(context: Context, repository: LunaisonRepository) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, LunaisonWidget::class.java))
            if (ids.isNotEmpty()) {
                renderWidgets(context, repository, manager, ids)
            }
        }

        private fun isDeviceLocked(context: Context): Boolean {
            val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager ?: return false
            return keyguard.isKeyguardLocked
        }

        private suspend fun handleQuickPeriod(context: Context, repository: LunaisonRepository) {
            val settings = repository.settingsOnce()
            val today = LocalDate.now()
            val todayLog = repository.logsOnce().firstOrNull { it.date == today }
            val locked = isDeviceLocked(context)
            if (!canApplyQuickPeriodWrite(settings, todayLog, locked)) {
                val launchIntent = Intent(context, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
                context.startActivity(launchIntent)
                updateAll(context, repository)
                return
            }
            val updated = (todayLog ?: DayLog(today)).copy(flow = Flow.MEDIUM)
            repository.save(updated)
            updateAll(context, repository)
        }

        private suspend fun renderWidgets(
            context: Context,
            repository: LunaisonRepository,
            manager: AppWidgetManager,
            ids: IntArray,
        ) {
            val settings = repository.settingsOnce()
            val logs = repository.logsOnce()
            val today = LocalDate.now()
            val todayLog = logs.firstOrNull { it.date == today }
            val state = CycleAnalyzer.analyze(logs, settings.baseline, today, settings.irregularCyclesMode)
            val presentation = computeWidgetPresentation(
                settings = settings,
                state = state,
                todayLog = todayLog,
                isDeviceLocked = isDeviceLocked(context),
            )

            val openAppIntent = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            val logDayIntent = PendingIntent.getActivity(
                context,
                1,
                Intent(context, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    .putExtra(ReminderWorker.EXTRA_OPEN, LINK_LOG),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            val quickPeriodIntent = PendingIntent.getBroadcast(
                context,
                2,
                Intent(context, LunaisonWidget::class.java).setAction(ACTION_WIDGET_QUICK_PERIOD),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )

            for (id in ids) {
                val views = RemoteViews(context.packageName, R.layout.widget_lunaison).apply {
                    setTextViewText(R.id.widget_title, presentation.title)
                    setTextViewText(R.id.widget_subtitle, presentation.subtitle)
                    setOnClickPendingIntent(R.id.widget_root, openAppIntent)
                    val label = presentation.actionLabel
                    if (label == null) {
                        setViewVisibility(R.id.widget_action, View.GONE)
                    } else {
                        setViewVisibility(R.id.widget_action, View.VISIBLE)
                        setTextViewText(R.id.widget_action, label)
                        val actionIntent = when (presentation.actionKind) {
                            WidgetActionKind.QUICK_PERIOD -> quickPeriodIntent
                            WidgetActionKind.LOG_DAY -> logDayIntent
                            WidgetActionKind.OPEN_APP -> openAppIntent
                        }
                        setOnClickPendingIntent(R.id.widget_action, actionIntent)
                    }
                }
                manager.updateAppWidget(id, views)
            }
        }
    }
}
