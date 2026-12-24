package fr.lunaison.reminders

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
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
import fr.lunaison.core.data.LunaisonRepository
import fr.lunaison.core.data.LunaisonRepositoryProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.model.tr
import fr.lunaison.core.model.now
import fr.lunaison.core.model.toLocalDate

enum class ReminderKind { PERIOD, LOG, MEDICATION }

/**
 * Rappels locaux, planifiés avec AlarmManager : une alarme par type de rappel,
 * replanifiée après chaque envoi, à chaque changement des données ou des réglages,
 * au redémarrage du téléphone et quand l'heure ou le fuseau changent.
 *
 * WorkManager servait auparavant, mais Android diffère ses tâches selon l'usage de l'appli
 * (veille, compartiments d'inactivité) : un rappel de pilule réglé à 9 h pouvait arriver l'après-midi.
 * Avec l'autorisation « Alarmes et rappels », l'heure est exacte ; sans elle, l'alarme reste
 * autorisée en veille mais Android peut la décaler de quelques minutes.
 */
object ReminderScheduler {

    /** Anciens noms des tâches WorkManager, annulées pour ne pas doubler les rappels. */
    private fun legacyWorkName(kind: ReminderKind) = "rappel-${kind.name.lowercase()}"

    /** Les alarmes à l'heure exacte sont permises (toujours vrai avant Android 12). */
    fun canScheduleExact(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return false
        return alarms.canScheduleExactAlarms()
    }

    suspend fun reschedule(context: Context, repository: LunaisonRepository) {
        val settings = repository.settingsOnce()
        val now = LocalDateTime.now()
        val workManager = WorkManager.getInstance(context)
        ReminderKind.entries.forEach { workManager.cancelUniqueWork(legacyWorkName(it)) }
        if (!settings.onboarded) {
            ReminderKind.entries.forEach { cancel(context, it) }
            return
        }
        val state = CycleAnalyzer.analyze(repository.logsOnce(), settings.baseline, now.toLocalDate(), settings.irregularCyclesMode)
        val periodAt = ReminderPlanner.nextPeriodReminder(state, settings.reminders, now, predictionsPaused = settings.pausePredictions)
        plan(context, ReminderKind.PERIOD, periodAt)
        plan(context, ReminderKind.LOG, ReminderPlanner.nextLogReminder(settings.reminders, now))
        plan(context, ReminderKind.MEDICATION, ReminderPlanner.nextMedicationReminder(settings.reminders, now))
    }

    private fun pendingIntent(context: Context, kind: ReminderKind): PendingIntent {
        val intent = Intent(context, ReminderAlarmReceiver::class.java)
            .setAction(ReminderAlarmReceiver.ACTION_FIRE)
            .putExtra(ReminderWorker.KIND, kind.name)
        return PendingIntent.getBroadcast(context, kind.ordinal, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    private fun cancel(context: Context, kind: ReminderKind) {
        context.getSystemService(AlarmManager::class.java)?.cancel(pendingIntent(context, kind))
    }

    // L'autorisation des alarmes exactes est vérifiée juste avant ; une SecurityException reste rattrapée.
    @SuppressLint("MissingPermission", "ScheduleExactAlarm")
    private fun plan(context: Context, kind: ReminderKind, at: LocalDateTime?) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        val pending = pendingIntent(context, kind)
        if (at == null) {
            alarms.cancel(pending)
            return
        }
        // Heure murale convertie dans le fuseau courant : un changement de fuseau replanifie (voir ReminderRescheduleReceiver).
        val triggerAt = at.toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds()
        val exact = canScheduleExact(context) && runCatching {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }.isSuccess
        if (!exact) alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
    }
}

/** Déclenché par AlarmManager : envoie le rappel puis replanifie le suivant. */
class ReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_FIRE) return
        val kind = intent.getStringExtra(ReminderWorker.KIND)
            ?.let { name -> ReminderKind.entries.firstOrNull { it.name == name } } ?: return
        val provider = context.applicationContext as? LunaisonRepositoryProvider ?: return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                ReminderNotifier.deliver(context.applicationContext, provider.repository, kind)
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
        const val OPEN_LOG = "log"

        fun notificationId(kind: ReminderKind) = kind.ordinal + 1

        fun ensureChannel(context: Context) = ReminderNotifier.ensureChannel(context)
    }
}

object ReminderNotifier {

    /** Envoie le rappel s'il est encore utile, puis planifie le suivant. */
    suspend fun deliver(context: Context, repository: LunaisonRepository, kind: ReminderKind) {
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
                val takenToday = logs.any { it.date == today && it.medicationTaken }
                if (ReminderPlanner.shouldRemindMedication(settings.reminders, takenToday)) {
                    val label = settings.reminders.medicationLabel.trim()
                    val title = if (label.isNotEmpty()) tr("Rappel : $label", "Reminder: $label", pl = "Przypomnienie: $label", uk = "Нагадування: $label", es = "Recordatorio: $label", de = "Erinnerung: $label") else tr("Rappel quotidien", "Daily reminder", pl = "Codzienne przypomnienie", uk = "Щоденне нагадування", es = "Recordatorio diario", de = "Tägliche Erinnerung")
                    val text = tr("Pensez à votre prise du jour et à la noter dans Lunaison.", "Remember your daily dose and log it in Lunaison.", pl = "Pamiętaj o dzisiejszej dawce i zanotuj ją w Lunaison.", uk = "Не забудьте про сьогоднішню дозу й запишіть її в Lunaison.", es = "Recuerda tu toma de hoy y anótala en Lunaison.", de = "Denk an deine heutige Einnahme und trag sie in Lunaison ein.")
                    notify(context, kind, settings, title, text)
                }
            }
        }
        ReminderScheduler.reschedule(context, repository)
    }

    // L'autorisation est vérifiée au début de la fonction.
    @SuppressLint("MissingPermission")
    private fun notify(context: Context, kind: ReminderKind, settings: AppSettings, fullTitle: String, fullText: String) {
        val locked = settings.pinHash != null
        // Mode discret : aucun mot sur le cycle ni sur le traitement, même téléphone déverrouillé.
        val discreet = settings.discreetNotifications
        val title = if (discreet) context.getString(R.string.app_name) else fullTitle
        val text = if (discreet) {
            tr("Vous avez un rappel.", "You have a reminder.", pl = "Masz przypomnienie.", uk = "У вас є нагадування.", es = "Tienes un recordatorio.", de = "Du hast eine Erinnerung.")
        } else {
            fullText
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        ensureChannel(context)
        // Le rappel de saisie ouvre directement la journée ; le code PIN reste demandé à l'ouverture.
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            ?.apply { if (kind == ReminderKind.LOG) putExtra(ReminderWorker.EXTRA_OPEN, ReminderWorker.OPEN_LOG) }
        val pending = launch?.let {
            PendingIntent.getActivity(context, kind.ordinal, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }
        // Sur l'écran verrouillé, seule une version neutre s'affiche.
        val public = NotificationCompat.Builder(context, channelFor(kind))
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.app_name))
            .build()
        val builder = NotificationCompat.Builder(context, channelFor(kind))
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(public)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        // Action en un geste depuis la notification. Pas d'action si un code PIN protège l'appli :
        // on n'écrit rien sans passer par le déverrouillage.
        if (!locked && !discreet) {
            val action = when (kind) {
                ReminderKind.PERIOD -> ReminderActionReceiver.ACTION_PERIOD_STARTED to
                    tr("Mes règles ont commencé", "My period has started", pl = "Zaczęła się miesiączka", uk = "Місячні почалися", es = "Me ha venido la regla", de = "Meine Periode hat begonnen")
                ReminderKind.MEDICATION -> ReminderActionReceiver.ACTION_MEDICATION_TAKEN to
                    tr("C'est pris", "Taken", pl = "Przyjęte", uk = "Прийнято", es = "Tomado", de = "Genommen")
                ReminderKind.LOG -> null
            }
            action?.let { (name, label) ->
                val intent = Intent(context, ReminderActionReceiver::class.java).setAction(name)
                val actionPending = PendingIntent.getBroadcast(context, kind.ordinal, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
                builder.addAction(0, label, actionPending)
            }
        }
        NotificationManagerCompat.from(context).notify(ReminderWorker.notificationId(kind), builder.build())
    }

    /** Ancien canal unique : remplacé par un canal par type, pour couper un rappel sans les autres. */
    private const val LEGACY_CHANNEL_ID = "rappels"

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
