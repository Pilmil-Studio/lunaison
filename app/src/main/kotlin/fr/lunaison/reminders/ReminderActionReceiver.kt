package fr.lunaison.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import fr.lunaison.core.cycle.ReminderPlanner
import fr.lunaison.core.data.LunaisonRepositoryProvider
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.PillStatus
import fr.lunaison.core.model.now
import fr.lunaison.core.model.toLocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/**
 * Actions en un geste depuis une notification : règles commencées, prise faite / pas prise,
 * report (« +X min ») et ré-affichage si une notification persistante est balayée (Android 14–16).
 * Quand un code PIN est actif, aucune écriture en base n'a lieu sans déverrouillage ; seul le
 * report d'alarme (sans écriture de santé) et le ré-affichage restent actifs.
 */
class ReminderActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val provider = context.applicationContext as? LunaisonRepositoryProvider ?: return
        val action = intent.action ?: return
        val appContext = context.applicationContext
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repository = provider.repository
                val settings = repository.settingsOnce()
                val now = LocalDateTime.now()
                val today = now.toLocalDate()
                val logs = repository.logsOnce()
                val todayLog = logs.firstOrNull { it.date == today } ?: DayLog(today)
                val answeredToday = ReminderPlanner.isMedicationAnswered(
                    todayLog.medicationTaken,
                    todayLog.pillStatus != null,
                )
                when (action) {
                    ACTION_PERIOD_STARTED -> {
                        if (settings.pinHash != null) return@launch
                        // Même règle que le bouton de l'accueil : flux moyen par défaut, modifiable ensuite.
                        repository.save(todayLog.copy(flow = todayLog.flow?.takeIf { it.isBleeding } ?: Flow.MEDIUM))
                        NotificationManagerCompat.from(appContext).cancel(ReminderWorker.notificationId(ReminderKind.PERIOD))
                    }
                    ACTION_MEDICATION_TAKEN -> {
                        if (settings.pinHash != null) return@launch
                        repository.save(todayLog.copy(medicationTaken = true, pillStatus = PillStatus.TAKEN))
                        clearMedicationReminder(appContext)
                    }
                    ACTION_MEDICATION_SKIPPED -> {
                        if (settings.pinHash != null) return@launch
                        repository.save(todayLog.copy(medicationTaken = false, pillStatus = todayLog.pillStatus ?: PillStatus.MISSED))
                        clearMedicationReminder(appContext)
                    }
                    ACTION_MEDICATION_SNOOZE -> {
                        if (!settings.reminders.medicationReminder || answeredToday) {
                            clearMedicationReminder(appContext)
                            return@launch
                        }
                        val snoozeMin = settings.reminders.medicationReminderRepeatMinutes.takeIf { it > 0 }
                            ?: ReminderPlanner.DEFAULT_SNOOZE_MINUTES
                        val target = ReminderPlanner.snoozeTargetToday(now, snoozeMin)
                        if (target != null) {
                            MedicationReminderState.setSnoozedUntil(appContext, today, target)
                            ReminderScheduler.planMedicationFollowUp(appContext, target, settings.reminders.medicationReminderPersistent)
                            ReminderNotifier.showMedication(appContext, settings, silent = true, snoozedUntil = target.time)
                        } else {
                            ReminderScheduler.cancelMedicationFollowUp(appContext)
                            MedicationReminderState.clearSnooze(appContext)
                            if (settings.reminders.medicationReminderPersistent) {
                                ReminderNotifier.showMedication(appContext, settings, silent = true, snoozedUntil = null)
                            }
                        }
                    }
                    ACTION_MEDICATION_SWIPED -> {
                        if (!settings.reminders.medicationReminder ||
                            !settings.reminders.medicationReminderPersistent ||
                            answeredToday
                        ) {
                            clearMedicationReminder(appContext)
                            return@launch
                        }
                        if (MedicationReminderState.snoozedUntil(appContext, today) != null) return@launch
                        if (!MedicationReminderState.allowRepostNow(appContext)) return@launch
                        ReminderNotifier.showMedication(appContext, settings, silent = true, snoozedUntil = null)
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.w("ReminderActionReceiver", "Échec action notification", e)
            } finally {
                pending.finish()
            }
        }
    }

    private fun clearMedicationReminder(context: Context) {
        ReminderScheduler.cancelMedicationFollowUp(context)
        MedicationReminderState.clear(context)
        NotificationManagerCompat.from(context).cancel(ReminderWorker.notificationId(ReminderKind.MEDICATION))
    }

    companion object {
        const val ACTION_PERIOD_STARTED = "fr.lunaison.action.PERIOD_STARTED"
        const val ACTION_MEDICATION_TAKEN = "fr.lunaison.action.MEDICATION_TAKEN"
        const val ACTION_MEDICATION_SKIPPED = "fr.lunaison.action.MEDICATION_SKIPPED"
        const val ACTION_MEDICATION_SNOOZE = "fr.lunaison.action.MEDICATION_SNOOZE"
        const val ACTION_MEDICATION_SWIPED = "fr.lunaison.action.MEDICATION_SWIPED"
    }
}
