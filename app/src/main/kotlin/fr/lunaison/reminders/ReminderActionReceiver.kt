package fr.lunaison.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import fr.lunaison.core.cycle.MedicationEvent
import fr.lunaison.core.cycle.MedicationOutcome
import fr.lunaison.core.cycle.ReminderPlanner
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.data.LunaisonRepository
import fr.lunaison.core.data.LunaisonRepositoryProvider
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.PillStatus
import fr.lunaison.core.model.now
import fr.lunaison.core.model.toLocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/**
 * Actions en un geste depuis une notification : règles commencées, prise faite / pas prise,
 * report (« +X min ») et ré-affichage si une notification persistante est balayée (Android 14–16).
 * Quand un code PIN est actif, aucune écriture en base n'a lieu sans déverrouillage ; seul le
 * report d'alarme (sans écriture de santé) et le ré-affichage restent actifs.
 * La réponse s'écrit sur la date portée par la notification, même donnée après minuit.
 */
class ReminderActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val provider = context.applicationContext as? LunaisonRepositoryProvider ?: return
        val action = intent.action ?: return
        val appContext = context.applicationContext
        val reminderDay = ReminderScheduler.parseReminderDate(intent.getStringExtra(ReminderWorker.EXTRA_DATE))
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                ReminderScheduler.mutex.withLock { handle(appContext, provider.repository, action, reminderDay) }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.w("ReminderActionReceiver", "Échec action notification", e)
            } finally {
                pending.finish()
            }
        }
    }

    private suspend fun handle(context: Context, repository: LunaisonRepository, action: String, reminderDay: LocalDate?) {
        val settings = repository.settingsOnce()
        val now = LocalDateTime.now()
        val today = now.toLocalDate()
        // Sans date : notification posée par une version précédente.
        val date = reminderDay ?: today
        val logs = repository.logsOnce()
        fun logOf(day: LocalDate) = logs.firstOrNull { it.date == day } ?: DayLog(day)

        if (action == ACTION_PERIOD_STARTED) {
            if (settings.pinHash != null) return
            val log = logOf(today)
            // Même règle que le bouton de l'accueil : flux moyen par défaut, modifiable ensuite.
            repository.save(log.copy(flow = log.flow?.takeIf { it.isBleeding } ?: Flow.MEDIUM))
            NotificationManagerCompat.from(context).cancel(ReminderWorker.notificationId(ReminderKind.PERIOD))
            return
        }
        val event = when (action) {
            ACTION_MEDICATION_TAKEN -> MedicationEvent.TAKEN
            ACTION_MEDICATION_SKIPPED -> MedicationEvent.NOT_TAKEN
            ACTION_MEDICATION_SNOOZE -> MedicationEvent.SNOOZE
            ACTION_MEDICATION_SWIPED -> MedicationEvent.SWIPE
            else -> return
        }
        val todayLog = logOf(today)
        val dateLog = logOf(date)
        val outcome = ReminderPlanner.medicationOutcome(
            event = event,
            settings = settings.reminders,
            reminderDate = date,
            now = now,
            pinLocked = settings.pinHash != null,
            answered = ReminderPlanner.isMedicationAnswered(dateLog.medicationTaken, dateLog.pillStatus != null),
            snoozed = MedicationReminderState.snoozedUntil(context, today) != null &&
                !ReminderPlanner.isMedicationAnswered(todayLog.medicationTaken, todayLog.pillStatus != null),
        )
        when (outcome) {
            MedicationOutcome.IGNORE -> Unit
            MedicationOutcome.RECORD -> {
                repository.save(
                    if (event == MedicationEvent.TAKEN) {
                        dateLog.copy(medicationTaken = true, pillStatus = PillStatus.TAKEN)
                    } else {
                        dateLog.copy(medicationTaken = false, pillStatus = dateLog.pillStatus ?: PillStatus.MISSED)
                    },
                )
                if (date == today || date == ReminderPlanner.currentReminderDate(settings.reminders, now)) {
                    clearMedicationReminder(context)
                } else {
                    dismissStaleReminder(context, date)
                }
            }
            MedicationOutcome.CLEAR -> clearMedicationReminder(context)
            MedicationOutcome.DISMISS_STALE -> dismissStaleReminder(context, date)
            MedicationOutcome.SNOOZE -> snooze(context, settings, now)
            MedicationOutcome.REPOST -> {
                if (event == MedicationEvent.SWIPE && !MedicationReminderState.allowRepostNow(context)) return
                ReminderNotifier.showMedication(context, settings, date, silent = true, snoozedUntil = null)
            }
        }
    }

    private fun snooze(context: Context, settings: AppSettings, now: LocalDateTime) {
        val today = now.toLocalDate()
        val snoozeMin = settings.reminders.medicationReminderRepeatMinutes.takeIf { it > 0 }
            ?: ReminderPlanner.DEFAULT_SNOOZE_MINUTES
        val target = ReminderPlanner.snoozeTargetToday(now, snoozeMin)
        if (target != null) {
            MedicationReminderState.setSnoozedUntil(context, today, target)
            ReminderScheduler.planMedicationFollowUp(context, target, settings)
            ReminderNotifier.showMedication(context, settings, today, silent = true, snoozedUntil = target.time)
        } else {
            ReminderScheduler.cancelMedicationFollowUp(context)
            MedicationReminderState.clearSnooze(context)
            if (settings.reminders.medicationReminderPersistent) {
                ReminderNotifier.showMedication(context, settings, today, silent = true, snoozedUntil = null)
            }
        }
    }

    private fun clearMedicationReminder(context: Context) {
        ReminderScheduler.cancelMedicationFollowUp(context)
        MedicationReminderState.clear(context)
        NotificationManagerCompat.from(context).cancel(ReminderWorker.notificationId(ReminderKind.MEDICATION))
    }

    /** Retire la notification d'un rappel dépassé, sans toucher à une plus récente ni à ses relances. */
    private fun dismissStaleReminder(context: Context, date: LocalDate) {
        val shown = ReminderScheduler.activeMedicationNotification(context) ?: return
        val shownDate = ReminderScheduler.reminderDate(shown)
        if (shownDate == null || shownDate == date) {
            NotificationManagerCompat.from(context).cancel(ReminderWorker.notificationId(ReminderKind.MEDICATION))
        }
    }

    companion object {
        const val ACTION_PERIOD_STARTED = "fr.lunaison.action.PERIOD_STARTED"
        const val ACTION_MEDICATION_TAKEN = "fr.lunaison.action.MEDICATION_TAKEN"
        const val ACTION_MEDICATION_SKIPPED = "fr.lunaison.action.MEDICATION_SKIPPED"
        const val ACTION_MEDICATION_SNOOZE = "fr.lunaison.action.MEDICATION_SNOOZE"
        const val ACTION_MEDICATION_SWIPED = "fr.lunaison.action.MEDICATION_SWIPED"
    }
}
