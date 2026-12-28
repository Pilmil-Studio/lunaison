package fr.lunaison.reminders

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import fr.lunaison.R
import fr.lunaison.core.cycle.CycleAnalyzer
import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.cycle.ReminderPlanner
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.data.LunaisonRepository
import fr.lunaison.core.data.LunaisonRepositoryProvider
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.of
import fr.lunaison.core.model.plusDays
import fr.lunaison.core.model.now
import fr.lunaison.core.model.toLocalDate
import fr.lunaison.core.model.tr
import fr.lunaison.ui.Format
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

enum class ReminderKind { PERIOD, LOG, MEDICATION }

/**
 * État local (hors sauvegarde et hors base de santé) du rappel de pilule persistant :
 * jour courant, échéance d'un report manuel (« +15 min ») et horodatage du dernier ré-affichage
 * après balayage (garde anti-boucle).
 */
internal object MedicationReminderState {
    private const val PREFS_NAME = "lunaison_med_reminder_state"
    private const val KEY_ACTIVE_DATE = "active_date"
    private const val KEY_SNOOZED_UNTIL_MS = "snoozed_until_ms"
    private const val KEY_LAST_REPOST_MS = "last_repost_elapsed_ms"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun snoozedUntil(context: Context, today: LocalDate, nowMs: Long = System.currentTimeMillis()): LocalDateTime? {
        val p = prefs(context)
        if (p.getString(KEY_ACTIVE_DATE, null) != today.toString()) return null
        val untilMs = p.getLong(KEY_SNOOZED_UNTIL_MS, 0L)
        if (untilMs <= 0L || untilMs <= nowMs) return null
        val dt = kotlinx.datetime.Instant.fromEpochMilliseconds(untilMs)
            .toLocalDateTime(TimeZone.currentSystemDefault())
        return dt.takeIf { it.date == today }
    }

    fun setSnoozedUntil(context: Context, today: LocalDate, until: LocalDateTime) {
        val ms = until.toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds()
        prefs(context).edit()
            .putString(KEY_ACTIVE_DATE, today.toString())
            .putLong(KEY_SNOOZED_UNTIL_MS, ms)
            .apply()
    }

    fun clearSnooze(context: Context) {
        prefs(context).edit().remove(KEY_SNOOZED_UNTIL_MS).apply()
    }

    fun clear(context: Context) {
        prefs(context).edit()
            .remove(KEY_ACTIVE_DATE)
            .remove(KEY_SNOOZED_UNTIL_MS)
            .remove(KEY_LAST_REPOST_MS)
            .apply()
    }

    /** Date du dernier rappel affiché et resté sans réponse : survit au redémarrage, contrairement à la notification. */
    fun activeDate(context: Context): LocalDate? =
        ReminderScheduler.parseReminderDate(prefs(context).getString(KEY_ACTIVE_DATE, null))

    fun markActiveDate(context: Context, today: LocalDate) {
        prefs(context).edit().putString(KEY_ACTIVE_DATE, today.toString()).apply()
    }

    fun allowRepostNow(context: Context, nowMs: Long = SystemClock.elapsedRealtime()): Boolean {
        val p = prefs(context)
        val last = p.getLong(KEY_LAST_REPOST_MS, 0L)
        if (p.contains(KEY_LAST_REPOST_MS) && !ReminderPlanner.isRepostAllowed(last, nowMs)) return false
        p.edit().putLong(KEY_LAST_REPOST_MS, nowMs).apply()
        return true
    }
}

/**
 * Rappels locaux, planifiés avec AlarmManager : une alarme par type de rappel,
 * replanifiée après chaque envoi, à chaque changement des données ou des réglages,
 * au redémarrage du téléphone et quand l'heure ou le fuseau changent.
 *
 * En mode persistant pour la pilule, l'alarme utilise `setAlarmClock` quand l'autorisation
 * « Alarmes et rappels » est accordée (fiabilité maximale hors Doze, aucune permission ajoutée),
 * sauf en mode discret (le système peut afficher l'heure de la prochaine alarme),
 * avec repli sur `setExactAndAllowWhileIdle` puis `setAndAllowWhileIdle`.
 */
object ReminderScheduler {

    private const val FOLLOW_UP_REQUEST_CODE = 101
    private const val DAY_CHANGE_REQUEST_CODE = 102

    /** Sérialise replanification, envois et actions. Non réentrant : sous verrou, appeler [rescheduleLocked]. */
    internal val mutex = Mutex()

    /** Anciens noms des tâches WorkManager, annulées pour ne pas doubler les rappels. */
    private fun legacyWorkName(kind: ReminderKind) = "rappel-${kind.name.lowercase()}"

    /** Les alarmes à l'heure exacte sont permises (toujours vrai avant Android 12). */
    fun canScheduleExact(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return false
        return alarms.canScheduleExactAlarms()
    }

    suspend fun reschedule(
        context: Context,
        repository: LunaisonRepository,
        repostPersistent: Boolean = true,
    ) = mutex.withLock { rescheduleLocked(context, repository, repostPersistent) }

    internal suspend fun rescheduleLocked(
        context: Context,
        repository: LunaisonRepository,
        repostPersistent: Boolean,
    ) {
        val settings = repository.settingsOnce()
        val now = LocalDateTime.now()
        val today = now.toLocalDate()
        val workManager = WorkManager.getInstance(context)
        ReminderKind.entries.forEach { workManager.cancelUniqueWork(legacyWorkName(it)) }
        if (!settings.onboarded) {
            ReminderKind.entries.forEach { cancel(context, it) }
            cancelMedicationFollowUp(context)
            NotificationManagerCompat.from(context).cancel(ReminderWorker.notificationId(ReminderKind.MEDICATION))
            MedicationReminderState.clear(context)
            return
        }
        val logs = repository.logsOnce()
        val state = CycleAnalyzer.analyze(logs, settings.baseline, today, settings.irregularCyclesMode)
        val periodAt = ReminderPlanner.nextPeriodReminder(state, settings.reminders, now, predictionsPaused = settings.pausePredictions)
        plan(context, ReminderKind.PERIOD, periodAt, useAlarmClock = false)
        plan(context, ReminderKind.LOG, ReminderPlanner.nextLogReminder(settings.reminders, now), useAlarmClock = false)
        val persistent = settings.reminders.medicationReminderPersistent
        plan(
            context,
            ReminderKind.MEDICATION,
            ReminderPlanner.nextMedicationReminder(settings.reminders, now),
            useAlarmClock = usesAlarmClock(settings),
        )

        if (!settings.reminders.medicationReminder) {
            cancelMedicationFollowUp(context)
            NotificationManagerCompat.from(context).cancel(ReminderWorker.notificationId(ReminderKind.MEDICATION))
            MedicationReminderState.clear(context)
            return
        }

        fun answered(date: LocalDate) = logs.firstOrNull { it.date == date }
            ?.let { ReminderPlanner.isMedicationAnswered(it.medicationTaken, it.pillStatus != null) } == true
        val answeredToday = answered(today)
        if (answeredToday) MedicationReminderState.clearSnooze(context)
        val snoozeUntil = MedicationReminderState.snoozedUntil(context, today)

        val shown = activeMedicationNotification(context)
        val shownDate = shown?.let { reminderDate(it) ?: today }
        // Pas de retrait depuis un envoi : la liste des actives peut encore montrer la notification remplacée.
        val removed = repostPersistent && shown != null && shownDate != null && (
            answered(shownDate) ||
                shown.flags and Notification.FLAG_ONGOING_EVENT != 0 &&
                ReminderPlanner.shouldRemovePinnedReminder(settings.reminders, shownDate, now, false, snoozeUntil != null)
            )
        if (removed) NotificationManagerCompat.from(context).cancel(ReminderWorker.notificationId(ReminderKind.MEDICATION))

        val persistentDue = ReminderPlanner.isPersistentMedicationDue(settings.reminders, now, answeredToday)
        val todayPending = !answeredToday && (persistentDue || snoozeUntil != null)
        if (todayPending) {
            val followUpAt = ReminderPlanner.nextMedicationFollowUp(settings.reminders, now, snoozeUntil)
            planMedicationFollowUp(context, followUpAt, settings)
        } else {
            cancelMedicationFollowUp(context)
        }

        // Après minuit ou un redémarrage, le rappel de la veille sans réponse reste dû jusqu'à l'heure du jour.
        val currentDate = ReminderPlanner.currentReminderDate(settings.reminders, now)
        val pendingDate = when {
            todayPending -> today
            persistent && currentDate != today && MedicationReminderState.activeDate(context) == currentDate &&
                !answered(currentDate) -> currentDate
            else -> null
        }
        // Le retrait est asynchrone : la notification retirée peut encore figurer parmi les actives.
        if (repostPersistent && pendingDate != null && (removed || shown == null)) {
            ReminderNotifier.showMedication(
                context = context,
                settings = settings,
                date = pendingDate,
                silent = true,
                snoozedUntil = snoozeUntil?.time?.takeIf { pendingDate == today },
            )
        }
    }

    /** À minuit : la notification affichée est reposée avec sa date, sans « +X min ». */
    fun planDayChange(context: Context, date: LocalDate) {
        val midnight = LocalDateTime.of(date.plusDays(1), LocalTime.of(0, 0))
        scheduleAlarm(context, dayChangePendingIntent(context), midnight, useAlarmClock = false)
    }

    private fun dayChangePendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, ReminderAlarmReceiver::class.java)
            .setAction(ReminderAlarmReceiver.ACTION_MEDICATION_DAY_CHANGE)
        return PendingIntent.getBroadcast(context, DAY_CHANGE_REQUEST_CODE, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    internal fun activeMedicationNotification(context: Context): Notification? {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return null
        val id = ReminderWorker.notificationId(ReminderKind.MEDICATION)
        return runCatching { manager.activeNotifications.firstOrNull { it.id == id }?.notification }.getOrNull()
    }

    internal fun reminderDate(notification: Notification): LocalDate? =
        parseReminderDate(notification.extras.getString(ReminderWorker.EXTRA_DATE))

    internal fun parseReminderDate(value: String?): LocalDate? =
        value?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

    /** `setAlarmClock` peut afficher l'heure de la prochaine alarme dans le système : jamais en mode discret. */
    private fun usesAlarmClock(settings: AppSettings) =
        settings.reminders.medicationReminderPersistent && !settings.discreetNotifications

    private fun pendingIntent(context: Context, kind: ReminderKind): PendingIntent {
        val intent = Intent(context, ReminderAlarmReceiver::class.java)
            .setAction(ReminderAlarmReceiver.ACTION_FIRE)
            .putExtra(ReminderWorker.KIND, kind.name)
        return PendingIntent.getBroadcast(context, kind.ordinal, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    private fun followUpPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, ReminderAlarmReceiver::class.java)
            .setAction(ReminderAlarmReceiver.ACTION_MEDICATION_FOLLOW_UP)
        return PendingIntent.getBroadcast(context, FOLLOW_UP_REQUEST_CODE, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    private fun showIntent(context: Context, openExtra: String): PendingIntent? {
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            ?.putExtra(ReminderWorker.EXTRA_OPEN, openExtra)
            ?: return null
        return PendingIntent.getActivity(context, FOLLOW_UP_REQUEST_CODE, launch, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    private fun cancel(context: Context, kind: ReminderKind) {
        context.getSystemService(AlarmManager::class.java)?.cancel(pendingIntent(context, kind))
    }

    fun cancelMedicationFollowUp(context: Context) {
        context.getSystemService(AlarmManager::class.java)?.cancel(followUpPendingIntent(context))
    }

    fun planMedicationFollowUp(context: Context, at: LocalDateTime?, settings: AppSettings) {
        scheduleAlarm(context, followUpPendingIntent(context), at, usesAlarmClock(settings))
    }

    private fun plan(context: Context, kind: ReminderKind, at: LocalDateTime?, useAlarmClock: Boolean) {
        scheduleAlarm(context, pendingIntent(context, kind), at, useAlarmClock)
    }

    // L'autorisation des alarmes exactes est vérifiée juste avant ; une SecurityException reste rattrapée.
    @SuppressLint("MissingPermission", "ScheduleExactAlarm")
    private fun scheduleAlarm(context: Context, pending: PendingIntent, at: LocalDateTime?, useAlarmClock: Boolean) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        if (at == null) {
            alarms.cancel(pending)
            return
        }
        // Heure murale convertie dans le fuseau courant : un changement de fuseau replanifie (voir ReminderRescheduleReceiver).
        val triggerAt = at.toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds()
        val exactAllowed = canScheduleExact(context)
        if (useAlarmClock && exactAllowed) {
            val show = showIntent(context, ReminderWorker.OPEN_MEDICATION)
            val alarmClockSet = runCatching {
                alarms.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAt, show), pending)
            }.isSuccess
            if (alarmClockSet) return
        }
        val exact = exactAllowed && runCatching {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }.isSuccess
        if (!exact) alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
    }
}

/** Déclenché par AlarmManager : envoie le rappel ou une relance persistante, puis replanifie. */
class ReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val provider = context.applicationContext as? LunaisonRepositoryProvider ?: return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    ACTION_FIRE -> {
                        val kind = intent.getStringExtra(ReminderWorker.KIND)
                            ?.let { name -> ReminderKind.entries.firstOrNull { it.name == name } } ?: return@launch
                        ReminderNotifier.deliver(context.applicationContext, provider.repository, kind)
                    }
                    ACTION_MEDICATION_FOLLOW_UP -> {
                        ReminderNotifier.deliverMedicationFollowUp(context.applicationContext, provider.repository)
                    }
                    ACTION_MEDICATION_DAY_CHANGE -> {
                        ReminderNotifier.relabelPastReminder(context.applicationContext, provider.repository)
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.w("ReminderAlarmReceiver", "Échec rappel", e)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_FIRE = "fr.lunaison.action.REMINDER"
        const val ACTION_MEDICATION_FOLLOW_UP = "fr.lunaison.action.MEDICATION_FOLLOW_UP"
        const val ACTION_MEDICATION_DAY_CHANGE = "fr.lunaison.action.MEDICATION_DAY_CHANGE"
    }
}

/** Les alarmes ne survivent pas à un redémarrage, et l'heure murale bouge avec le fuseau : on replanifie. */
class ReminderRescheduleReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val provider = context.applicationContext as? LunaisonRepositoryProvider ?: return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                ReminderScheduler.reschedule(context.applicationContext, provider.repository)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.w("ReminderReschedule", "Échec replanification", e)
            } finally {
                pending.finish()
            }
        }
    }
}

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    /** Conservé pour les tâches planifiées par une ancienne version : elles sont annulées à la première replanification. */
    override suspend fun doWork(): Result {
        val repository = (applicationContext as? LunaisonRepositoryProvider)?.repository ?: return Result.failure()
        val kind = inputData.getString(KIND)?.let { name -> ReminderKind.entries.firstOrNull { it.name == name } } ?: return Result.failure()
        ReminderNotifier.deliver(applicationContext, repository, kind)
        return Result.success()
    }

    companion object {
        const val KIND = "kind"
        const val EXTRA_OPEN = "fr.lunaison.OPEN"
        const val EXTRA_DATE = "fr.lunaison.REMINDER_DATE"
        const val OPEN_LOG = "log"
        const val OPEN_MEDICATION = "medication"

        fun notificationId(kind: ReminderKind) = kind.ordinal + 1

        fun ensureChannel(context: Context) = ReminderNotifier.ensureChannel(context)
    }
}

object ReminderNotifier {

    const val PERSISTENT_MEDICATION_CHANNEL_ID = "rappel-medication-persistent"

    private const val LEGACY_CHANNEL_ID = "rappels"

    private fun isAnsweredToday(logs: List<DayLog>, today: LocalDate): Boolean {
        val todayLog = logs.firstOrNull { it.date == today } ?: return false
        return ReminderPlanner.isMedicationAnswered(todayLog.medicationTaken, todayLog.pillStatus != null)
    }

    /** Envoie le rappel s'il est encore utile, puis planifie le suivant. */
    suspend fun deliver(context: Context, repository: LunaisonRepository, kind: ReminderKind) =
        ReminderScheduler.mutex.withLock { deliverLocked(context, repository, kind) }

    private suspend fun deliverLocked(context: Context, repository: LunaisonRepository, kind: ReminderKind) {
        val settings = repository.settingsOnce()
        val logs = repository.logsOnce()
        val today = LocalDate.now()
        val state = CycleAnalyzer.analyze(logs, settings.baseline, today, settings.irregularCyclesMode)

        when (kind) {
            // Prévisions en pause (contraception en continu, grossesse, post-partum) : jamais de rappel de règles prévues.
            ReminderKind.PERIOD -> if (ReminderPlanner.shouldAnnouncePeriod(state, settings.pausePredictions) && state is CycleState.Known) {
                val days = state.daysUntilNext
                val text = when {
                    days <= 0 -> tr("Vos règles peuvent arriver d'un jour à l'autre.", "Your period may arrive any day now.", pl = "Miesiączka może pojawić się lada dzień.", uk = "Місячні можуть початися будь-якого дня.", es = "Tu regla puede llegar en cualquier momento.", de = "Deine Periode kann jeden Tag kommen.")
                    days == 1 -> tr("Vos règles devraient arriver demain.", "Your period should arrive tomorrow.", pl = "Miesiączka powinna pojawić się jutro.", uk = "Місячні мають початися завтра.", es = "Tu regla debería llegar mañana.", de = "Deine Periode sollte morgen kommen.")
                    else -> tr("Vos règles devraient arriver dans $days jours environ.", "Your period should arrive in about $days days.", pl = "Miesiączka powinna pojawić się za około $days dni.", uk = "Місячні мають початися приблизно через $days днів.", es = "Tu regla debería llegar en unos $days días.", de = "Deine Periode sollte in etwa $days Tagen kommen.")
                }
                notify(context, kind, settings, tr("Bientôt vos règles", "Period coming soon", pl = "Wkrótce miesiączka", uk = "Скоро місячні", es = "Pronto tu regla", de = "Periode bald"), text)
            }
            ReminderKind.LOG -> {
                val logged = logs.any { it.date == today }
                val predictedState = if (settings.pausePredictions) CycleState.Unknown else state
                if (ReminderPlanner.shouldRemindToLog(predictedState, settings.reminders, today, logged)) {
                    notify(context, kind, settings, tr("Un petit point sur votre journée ?", "A quick check-in on your day?", pl = "Krótko o Twoim dniu?", uk = "Коротко про ваш день?", es = "¿Un momento para tu día?", de = "Kurz zu deinem Tag?"), tr("Quelques secondes pour noter comment vous allez.", "A few seconds to note how you are doing.", pl = "Kilka sekund, by zanotować, jak się czujesz.", uk = "Кілька секунд, щоб записати, як ви почуваєтеся.", es = "Unos segundos para anotar cómo estás.", de = "Ein paar Sekunden, um festzuhalten, wie es dir geht."))
                }
            }
            ReminderKind.MEDICATION -> {
                val answeredToday = isAnsweredToday(logs, today)
                if (ReminderPlanner.shouldRemindMedication(settings.reminders, answeredToday)) {
                    MedicationReminderState.clearSnooze(context)
                    MedicationReminderState.markActiveDate(context, today)
                    showMedication(context, settings, today, silent = false, snoozedUntil = null)
                    val followUp = ReminderPlanner.nextMedicationFollowUp(settings.reminders, LocalDateTime.now())
                    ReminderScheduler.planMedicationFollowUp(context, followUp, settings)
                }
            }
        }
        ReminderScheduler.rescheduleLocked(context, repository, repostPersistent = false)
    }

    /** Relance d'un rappel persistant ou fin d'un report (« +15 min »). */
    suspend fun deliverMedicationFollowUp(context: Context, repository: LunaisonRepository) =
        ReminderScheduler.mutex.withLock { deliverMedicationFollowUpLocked(context, repository) }

    private suspend fun deliverMedicationFollowUpLocked(context: Context, repository: LunaisonRepository) {
        val settings = repository.settingsOnce()
        val logs = repository.logsOnce()
        val now = LocalDateTime.now()
        val today = now.toLocalDate()
        val answeredToday = isAnsweredToday(logs, today)
        val enabled = settings.onboarded && settings.reminders.medicationReminder
        val wasSnoozed = MedicationReminderState.snoozedUntil(context, today, nowMs = Long.MIN_VALUE) != null
        // Relance livrée après minuit : rien avant l'heure du jour, la notification de la veille reste en place.
        if (enabled && !wasSnoozed && ReminderPlanner.currentReminderDate(settings.reminders, now) != today) return
        if (!enabled || answeredToday) {
            NotificationManagerCompat.from(context).cancel(ReminderWorker.notificationId(ReminderKind.MEDICATION))
            ReminderScheduler.cancelMedicationFollowUp(context)
            MedicationReminderState.clear(context)
            return
        }
        MedicationReminderState.clearSnooze(context)
        if (!wasSnoozed && !ReminderPlanner.isPersistentMedicationDue(settings.reminders, now, answeredToday)) return
        MedicationReminderState.markActiveDate(context, today)
        showMedication(context, settings, today, silent = false, snoozedUntil = null)
        val next = ReminderPlanner.nextMedicationFollowUp(settings.reminders, now)
        ReminderScheduler.planMedicationFollowUp(context, next, settings)
    }

    suspend fun relabelPastReminder(context: Context, repository: LunaisonRepository) = ReminderScheduler.mutex.withLock {
        val shown = ReminderScheduler.activeMedicationNotification(context) ?: return@withLock
        val date = ReminderScheduler.reminderDate(shown) ?: return@withLock
        val now = LocalDateTime.now()
        if (date == now.toLocalDate()) return@withLock
        val settings = repository.settingsOnce()
        val log = repository.logsOnce().firstOrNull { it.date == date }
        val answered = log != null && ReminderPlanner.isMedicationAnswered(log.medicationTaken, log.pillStatus != null)
        val pinned = shown.flags and Notification.FLAG_ONGOING_EVENT != 0
        if (!settings.reminders.medicationReminder || answered ||
            pinned && ReminderPlanner.shouldRemovePinnedReminder(settings.reminders, date, now, answered, false)
        ) {
            NotificationManagerCompat.from(context).cancel(ReminderWorker.notificationId(ReminderKind.MEDICATION))
        } else {
            showMedication(context, settings, date, silent = true, snoozedUntil = null)
        }
    }

    internal fun showMedication(
        context: Context,
        settings: AppSettings,
        date: LocalDate,
        silent: Boolean,
        snoozedUntil: LocalTime?,
    ) {
        val label = settings.reminders.medicationLabel.trim()
        val title = if (label.isNotEmpty()) {
            tr("Rappel : $label", "Reminder: $label", pl = "Przypomnienie: $label", uk = "Нагадування: $label", es = "Recordatorio: $label", de = "Erinnerung: $label")
        } else {
            tr("Rappel quotidien", "Daily reminder", pl = "Codzienne przypomnienie", uk = "Щоденне нагадування", es = "Recordatorio diario", de = "Tägliche Erinnerung")
        }
        val persistent = settings.reminders.medicationReminderPersistent
        val planned = formatClock(settings.reminders.medicationReminderTime)
        val text = when {
            date != LocalDate.now() -> tr(
                "Prise prévue à $planned, sans réponse.",
                "Scheduled for $planned, not answered.",
                pl = "Zaplanowano na $planned, brak odpowiedzi.",
                uk = "Заплановано на $planned, без відповіді.",
                es = "Prevista a las $planned, sin respuesta.",
                de = "Geplant für $planned, ohne Antwort.",
            )
            snoozedUntil != null -> {
                val until = formatClock(snoozedUntil)
                tr(
                    "Reporté jusqu'à $until. Appuyez sur « C'est pris » dès que c'est fait.",
                    "Snoozed until $until. Tap \"Taken\" once done.",
                    pl = "Odłożono do $until. Dotknij „Przyjęte”, gdy to zrobisz.",
                    uk = "Відкладено до $until. Натисніть «Прийнято», коли зробите це.",
                    es = "Pospuesto hasta las $until. Pulsa «Tomado» cuando lo hagas.",
                    de = "Bis $until verschoben. Tippe auf „Genommen“, sobald es erledigt ist.",
                )
            }
            persistent -> tr(
                "Prise prévue à $planned. Cette notification reste affichée tant que vous n'avez pas répondu.",
                "Scheduled for $planned. This notification stays until you respond.",
                pl = "Zaplanowano na $planned. To powiadomienie zostanie, dopóki nie odpowiesz.",
                uk = "Заплановано на $planned. Це сповіщення залишатиметься, доки ви не відповісте.",
                es = "Previsto a las $planned. Esta notificación sigue visible hasta que respondas.",
                de = "Geplant für $planned. Diese Benachrichtigung bleibt, bis du antwortest.",
            )
            else -> tr(
                "Pensez à votre prise du jour et à la noter dans Lunaison.",
                "Remember your daily dose and log it in Lunaison.",
                pl = "Pamiętaj o dzisiejszej dawce i zanotuj ją w Lunaison.",
                uk = "Не забудьте про сьогоднішню дозу й запишіть її в Lunaison.",
                es = "Recuerda tu toma de hoy y anótala en Lunaison.",
                de = "Denk an deine heutige Einnahme und trag sie in Lunaison ein.",
            )
        }
        notify(
            context = context,
            kind = ReminderKind.MEDICATION,
            settings = settings,
            fullTitle = title,
            fullText = text,
            persistent = persistent,
            silent = silent,
            snoozedUntil = snoozedUntil,
            date = date,
        )
        if (date == LocalDate.now()) ReminderScheduler.planDayChange(context, date)
    }

    private fun formatClock(time: LocalTime): String =
        "${time.hour.toString().padStart(2, '0')}:${time.minute.toString().padStart(2, '0')}"

    // L'autorisation est vérifiée au début de la fonction.
    @SuppressLint("MissingPermission")
    private fun notify(
        context: Context,
        kind: ReminderKind,
        settings: AppSettings,
        fullTitle: String,
        fullText: String,
        persistent: Boolean = false,
        silent: Boolean = false,
        snoozedUntil: LocalTime? = null,
        date: LocalDate? = null,
    ) {
        val locked = settings.pinHash != null
        // Mode discret : aucun mot sur le cycle ni sur le traitement, même téléphone déverrouillé.
        val discreet = settings.discreetNotifications
        val title = if (discreet) context.getString(R.string.app_name) else fullTitle
        // Un rappel d'un autre jour le dit en clair, sans rien révéler de plus en mode discret.
        val pastDay = date?.takeIf { it != LocalDate.now() }?.let { Format.dayMonth(it) }
        val dated = pastDay?.let {
            tr("Rappel du $it.", "Reminder from $it.", pl = "Przypomnienie z $it.", uk = "Нагадування за $it.", es = "Recordatorio del $it.", de = "Erinnerung vom $it.")
        }
        val text = if (discreet) {
            if (dated != null) {
                dated
            } else if (snoozedUntil != null) {
                val until = formatClock(snoozedUntil)
                tr("Rappel reporté à $until.", "Reminder snoozed until $until.", pl = "Przypomnienie odłożone do $until.", uk = "Нагадування відкладено до $until.", es = "Recordatorio pospuesto a las $until.", de = "Erinnerung bis $until verschoben.")
            } else {
                tr("Vous avez un rappel.", "You have a reminder.", pl = "Masz przypomnienie.", uk = "У вас є нагадування.", es = "Tienes un recordatorio.", de = "Du hast eine Erinnerung.")
            }
        } else if (dated != null) {
            "$dated $fullText"
        } else {
            fullText
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        ensureChannel(context)
        val channelId = if (kind == ReminderKind.MEDICATION && persistent) {
            PERSISTENT_MEDICATION_CHANNEL_ID
        } else {
            channelFor(kind)
        }
        val openExtra = when (kind) {
            ReminderKind.LOG -> ReminderWorker.OPEN_LOG
            ReminderKind.MEDICATION -> ReminderWorker.OPEN_MEDICATION
            ReminderKind.PERIOD -> null
        }
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            ?.apply {
                if (openExtra != null) putExtra(ReminderWorker.EXTRA_OPEN, openExtra)
                // « Ouvrir Lunaison » (seule réponse avec un code PIN) écrit sur cette date.
                if (date != null) putExtra(ReminderWorker.EXTRA_DATE, date.toString())
            }
        val pending = launch?.let {
            PendingIntent.getActivity(context, kind.ordinal, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }
        // Sur l'écran verrouillé, seule une version neutre s'affiche.
        val public = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.app_name))
            .build()
        val isOngoing = kind == ReminderKind.MEDICATION && persistent
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pending)
            .setAutoCancel(!isOngoing)
            .setOngoing(isOngoing)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(public)
            .setPriority(if (isOngoing) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(if (isOngoing) NotificationCompat.CATEGORY_REMINDER else NotificationCompat.CATEGORY_STATUS)
            .setSilent(silent)
        if (date != null) {
            builder.addExtras(Bundle().apply { putString(ReminderWorker.EXTRA_DATE, date.toString()) })
            // La notification épinglée reste jusqu'au rappel suivant.
            if (isOngoing) builder.setTimeoutAfter(millisUntil(ReminderPlanner.medicationReminderExpiry(settings.reminders, date)))
        }

        if (isOngoing && snoozedUntil == null) {
            val swipeIntent = Intent(context, ReminderActionReceiver::class.java)
                .setAction(ReminderActionReceiver.ACTION_MEDICATION_SWIPED)
                .putExtra(ReminderWorker.EXTRA_DATE, date?.toString())
            val deletePending = PendingIntent.getBroadcast(
                context,
                ACTION_REQUEST_SWIPED,
                swipeIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            builder.setDeleteIntent(deletePending)
        }

        if (kind == ReminderKind.MEDICATION && persistent) {
            val snoozeMin = settings.reminders.medicationReminderRepeatMinutes.takeIf { it > 0 }
                ?: ReminderPlanner.DEFAULT_SNOOZE_MINUTES
            val snoozeLabel = tr("+$snoozeMin min", "+$snoozeMin min", pl = "+$snoozeMin min", uk = "+$snoozeMin хв", es = "+$snoozeMin min", de = "+$snoozeMin Min.")
            val today = LocalDate.now()
            val offersSnooze = ReminderPlanner.offersSnooze(date ?: today, today, snoozedUntil != null)
            val snoozePending = actionBroadcast(context, ACTION_REQUEST_SNOOZE, ReminderActionReceiver.ACTION_MEDICATION_SNOOZE, date)
            if (locked) {
                // Code PIN actif : aucune écriture en base sans déverrouillage.
                if (pending != null) {
                    builder.addAction(0, tr("Ouvrir Lunaison", "Open Lunaison", pl = "Otwórz Lunaison", uk = "Відкрити Lunaison", es = "Abrir Lunaison", de = "Lunaison öffnen"), pending)
                }
                if (offersSnooze) {
                    builder.addAction(0, snoozeLabel, snoozePending)
                }
            } else {
                val takenLabel = if (discreet) {
                    tr("Fait", "Done", pl = "Gotowe", uk = "Готово", es = "Hecho", de = "Erledigt")
                } else {
                    tr("C'est pris", "Taken", pl = "Przyjęte", uk = "Прийнято", es = "Tomado", de = "Genommen")
                }
                val skippedLabel = if (discreet) {
                    tr("Non fait", "Not done", pl = "Nie zrobione", uk = "Не зроблено", es = "No hecho", de = "Nicht erledigt")
                } else {
                    tr("Pas prise", "Not taken", pl = "Nie przyjęto", uk = "Не прийнято", es = "No tomada", de = "Nicht genommen")
                }
                builder.addAction(0, takenLabel, actionBroadcast(context, ACTION_REQUEST_TAKEN, ReminderActionReceiver.ACTION_MEDICATION_TAKEN, date))
                if (offersSnooze) {
                    builder.addAction(0, snoozeLabel, snoozePending)
                }
                builder.addAction(0, skippedLabel, actionBroadcast(context, ACTION_REQUEST_SKIPPED, ReminderActionReceiver.ACTION_MEDICATION_SKIPPED, date))
            }
        } else if (!locked && !discreet) {
            // Action en un geste depuis la notification. Pas d'action si un code PIN protège l'appli :
            // on n'écrit rien sans passer par le déverrouillage.
            val action = when (kind) {
                ReminderKind.PERIOD -> ReminderActionReceiver.ACTION_PERIOD_STARTED to
                    tr("Mes règles ont commencé", "My period has started", pl = "Zaczęła się miesiączka", uk = "Місячні почалися", es = "Me ha venido la regla", de = "Meine Periode hat begonnen")
                ReminderKind.MEDICATION -> ReminderActionReceiver.ACTION_MEDICATION_TAKEN to
                    tr("C'est pris", "Taken", pl = "Przyjęte", uk = "Прийнято", es = "Tomado", de = "Genommen")
                ReminderKind.LOG -> null
            }
            action?.let { (name, label) ->
                builder.addAction(0, label, actionBroadcast(context, kind.ordinal, name, date))
            }
        }
        NotificationManagerCompat.from(context).notify(ReminderWorker.notificationId(kind), builder.build())
    }

    // Zéro désactiverait l'expiration.
    private fun millisUntil(at: LocalDateTime): Long =
        (at.toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds() - System.currentTimeMillis()).coerceAtLeast(1L)

    private fun actionBroadcast(context: Context, requestCode: Int, action: String, date: LocalDate?): PendingIntent {
        val intent = Intent(context, ReminderActionReceiver::class.java)
            .setAction(action)
            .putExtra(ReminderWorker.EXTRA_DATE, date?.toString())
        return PendingIntent.getBroadcast(context, requestCode, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    private const val ACTION_REQUEST_TAKEN = 201
    private const val ACTION_REQUEST_SNOOZE = 202
    private const val ACTION_REQUEST_SKIPPED = 203
    private const val ACTION_REQUEST_SWIPED = 204

    private fun channelFor(kind: ReminderKind) = "rappel-${kind.name.lowercase()}"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.deleteNotificationChannel(LEGACY_CHANNEL_ID)
        val names = mapOf(
            ReminderKind.PERIOD to tr("Annonce des règles", "Period coming", pl = "Zapowiedź miesiączki", uk = "Попередження про місячні", es = "Aviso de la regla", de = "Periodenankündigung"),
            ReminderKind.LOG to tr("Noter ma journée", "Log my day", pl = "Zanotuj mój dzień", uk = "Записати мій день", es = "Anotar mi día", de = "Meinen Tag eintragen"),
            ReminderKind.MEDICATION to tr("Prise quotidienne", "Daily dose", pl = "Codzienna dawka", uk = "Щоденна доза", es = "Toma diaria", de = "Tägliche Einnahme"),
        )
        names.forEach { (kind, name) ->
            val channel = NotificationChannel(channelFor(kind), name, NotificationManager.IMPORTANCE_DEFAULT)
            channel.description = context.getString(R.string.reminders_channel_description)
            channel.lockscreenVisibility = android.app.Notification.VISIBILITY_PRIVATE
            manager.createNotificationChannel(channel)
        }
        val persistentChannel = NotificationChannel(
            PERSISTENT_MEDICATION_CHANNEL_ID,
            tr(
                "Prise quotidienne (persistant)",
                "Daily dose (persistent)",
                pl = "Codzienna dawka (stałe)",
                uk = "Щоденна доза (постійне)",
                es = "Toma diaria (persistente)",
                de = "Tägliche Einnahme (dauerhaft)",
            ),
            NotificationManager.IMPORTANCE_HIGH,
        )
        persistentChannel.description = tr(
            "Rappel prioritaire qui reste affiché jusqu'à une réponse explicite",
            "Priority reminder that stays visible until you respond",
            pl = "Priorytetowe przypomnienie widoczne do czasu odpowiedzi",
            uk = "Пріоритетне нагадування, видиме до вашої відповіді",
            es = "Recordatorio prioritario visible hasta que respondas",
            de = "Prioritätserinnerung, die bis zu deiner Antwort sichtbar bleibt",
        )
        persistentChannel.enableVibration(true)
        persistentChannel.lockscreenVisibility = android.app.Notification.VISIBILITY_PRIVATE
        manager.createNotificationChannel(persistentChannel)
    }
}

/**
 * Rappel unique de changement de protection, posé à la main depuis l'accueil (voir `scheduleProtectionReminder`).
 * La notification est toujours neutre, même téléphone déverrouillé : aucun mot sur les règles ni sur la protection.
 * Une alarme posée n'est pas replanifiée au redémarrage du téléphone : le rappel est alors perdu.
 */
class ProtectionReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val provider = context.applicationContext as? LunaisonRepositoryProvider ?: return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Réglage coupé ou grossesse en cours entre-temps : rien à envoyer.
                val settings = provider.repository.settingsOnce()
                if (settings.protectionReminder && !settings.pregnancyMode) notify(context.applicationContext)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.w("ProtectionReminder", "Échec rappel protection", e)
            } finally {
                pending.finish()
            }
        }
    }

    // L'autorisation est vérifiée au début de la fonction.
    @SuppressLint("MissingPermission")
    private fun notify(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            tr("Changer de protection", "Change protection", pl = "Zmiana środka higienicznego", uk = "Зміна засобу гігієни", es = "Cambio de protección", de = "Schutz wechseln"),
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        channel.description = context.getString(R.string.reminders_channel_description)
        channel.lockscreenVisibility = android.app.Notification.VISIBILITY_PRIVATE
        manager.createNotificationChannel(channel)
        val text = tr("Vous avez un rappel.", "You have a reminder.", pl = "Masz przypomnienie.", uk = "У вас є нагадування.", es = "Tienes un recordatorio.", de = "Du hast eine Erinnerung.")
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val open = launch?.let {
            PendingIntent.getActivity(context, NOTIFICATION_ID, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }
        val public = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.app_name))
            .build()
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.app_name))
            .setContentText(text)
            .setContentIntent(open)
            .setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(public)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    private companion object {
        const val CHANNEL_ID = "rappel-protection"
        const val NOTIFICATION_ID = 100
    }
}
