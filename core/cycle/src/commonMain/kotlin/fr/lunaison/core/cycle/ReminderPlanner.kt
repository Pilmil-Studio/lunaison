package fr.lunaison.core.cycle

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import fr.lunaison.core.model.isAfter
import fr.lunaison.core.model.isBefore
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.of
import fr.lunaison.core.model.plusDays
import fr.lunaison.core.model.toLocalDate

enum class LogReminderMode {
    OFF,

    /** Seulement pendant les règles et les jours où elles sont attendues. */
    AROUND_PERIOD,
    DAILY,
}

data class ReminderSettings(
    val periodReminder: Boolean = true,
    val periodReminderDaysBefore: Int = 2,
    val logReminder: LogReminderMode = LogReminderMode.AROUND_PERIOD,
    val logReminderTime: LocalTime = LocalTime.of(20, 0),
    val medicationReminder: Boolean = false,
    val medicationReminderTime: LocalTime = LocalTime.of(9, 0),
    val medicationLabel: String = "",
    /** Garde la notification épinglée et relance jusqu'à une réponse explicite (prise, oubliée ou pause). */
    val medicationReminderPersistent: Boolean = false,
    /** Intervalle de relance en minutes (0 : notification fixe sans relance sonore). */
    val medicationReminderRepeatMinutes: Int = ReminderPlanner.DEFAULT_SNOOZE_MINUTES,
)

/** Geste fait sur la notification de prise. */
enum class MedicationEvent { TAKEN, NOT_TAKEN, SNOOZE, SWIPE }

/** Suite à donner à un [MedicationEvent]. */
enum class MedicationOutcome {
    IGNORE,

    /** Écrire la réponse sur la date du rappel. */
    RECORD,

    /** Fermer le rappel du jour : notification, relance et report. */
    CLEAR,

    /** Le rappel suivant a pris le relais : retirer la notification sans toucher à ceux du jour. */
    DISMISS_STALE,
    SNOOZE,
    REPOST,
}

object ReminderPlanner {

    private const val MIN_REPOST_INTERVAL_MS = 1_000L

    /** Heure de l'annonce des règles : le matin, quelques jours avant la date estimée. */
    val PERIOD_REMINDER_TIME: LocalTime = LocalTime.of(9, 0)

    /** Intervalles de relance proposés dans les réglages, en minutes. */
    val MEDICATION_REPEAT_OPTIONS: List<Int> = listOf(0, 15, 30, 60)

    /** Délai de report par défaut (en minutes) lorsqu'aucun intervalle périodique n'est choisi. */
    const val DEFAULT_SNOOZE_MINUTES: Int = 15

    /** Durée maximale des relances automatiques après l'heure prévue, pour ne pas réveiller la nuit. */
    const val MAX_FOLLOW_UP_HOURS: Int = 6

    /** Nombre maximal de relances programmées par jour sur iOS, où elles sont posées à l'avance. */
    const val IOS_MAX_FOLLOW_UPS_PER_DAY: Int = 6

    /** Pas de report sur un rappel déjà reporté, ni sur celui d'un jour passé (il ne relancerait rien). */
    fun offersSnooze(reminderDate: LocalDate, today: LocalDate, snoozed: Boolean): Boolean =
        !snoozed && reminderDate == today

    /** Vrai si la prise du jour a reçu une réponse (marquée prise ou statut de pilule renseigné). */
    fun isMedicationAnswered(medicationTaken: Boolean, hasPillStatus: Boolean): Boolean =
        medicationTaken || hasPillStatus

    /**
     * Prochaines règles à annoncer, ou rien. Prévisions en pause ([predictionsPaused] : contraception en continu,
     * grossesse, post-partum) : aucune règle n'est attendue, donc jamais d'annonce.
     */
    fun periodToAnnounce(state: CycleState, predictionsPaused: Boolean): Prediction? =
        if (predictionsPaused) null else (state as? CycleState.Known)?.next

    /** Faut-il envoyer maintenant le rappel « règles bientôt » ? Jamais en pause, ni pendant les règles. */
    fun shouldAnnouncePeriod(state: CycleState, predictionsPaused: Boolean): Boolean =
        periodToAnnounce(state, predictionsPaused) != null && state is CycleState.Known && !state.inPeriod

    /** Prochain rappel « règles bientôt », ou rien s'il n'y a pas lieu (dont les prévisions en pause). */
    fun nextPeriodReminder(state: CycleState, settings: ReminderSettings, now: LocalDateTime, predictionsPaused: Boolean = false): LocalDateTime? {
        if (!settings.periodReminder || !shouldAnnouncePeriod(state, predictionsPaused) || state !is CycleState.Known || state.daysLate > 0) return null
        val day = state.next.start.minusDays(settings.periodReminderDaysBefore.coerceIn(0, 7).toLong())
        val at = LocalDateTime.of(day, PERIOD_REMINDER_TIME)
        return at.takeIf { it.isAfter(now) }
    }

    /** Prochaine heure de rappel de saisie. Le rappel lui-même vérifie au dernier moment s'il est utile. */
    fun nextLogReminder(settings: ReminderSettings, now: LocalDateTime): LocalDateTime? {
        if (settings.logReminder == LogReminderMode.OFF) return null
        val today = LocalDateTime.of(now.toLocalDate(), settings.logReminderTime)
        return if (today.isAfter(now)) today else today.plusDays(1)
    }

    /** Prochaine heure de rappel de contraception ou traitement quotidien. */
    fun nextMedicationReminder(settings: ReminderSettings, now: LocalDateTime): LocalDateTime? {
        if (!settings.medicationReminder) return null
        val today = LocalDateTime.of(now.toLocalDate(), settings.medicationReminderTime)
        return if (today.isAfter(now)) today else today.plusDays(1)
    }

    /** Le rappel de saisie est-il utile ce jour-là ? Jamais si la journée est déjà remplie. */
    fun shouldRemindToLog(state: CycleState, settings: ReminderSettings, date: LocalDate, alreadyLogged: Boolean): Boolean {
        if (alreadyLogged) return false
        return when (settings.logReminder) {
            LogReminderMode.OFF -> false
            LogReminderMode.DAILY -> true
            LogReminderMode.AROUND_PERIOD -> state is CycleState.Known && (state.inPeriod || date in state.next || state.daysLate > 0)
        }
    }

    /** Le rappel de contraception ou traitement est-il utile ce jour-là ? Jamais si la prise est déjà notée. */
    fun shouldRemindMedication(settings: ReminderSettings, alreadyTaken: Boolean): Boolean =
        settings.medicationReminder && !alreadyTaken

    /** Vrai si le rappel persistant est actif, l'heure du jour est atteinte et aucune réponse n'a encore été donnée. */
    fun isPersistentMedicationDue(settings: ReminderSettings, now: LocalDateTime, alreadyAnswered: Boolean): Boolean {
        if (!settings.medicationReminder || !settings.medicationReminderPersistent || alreadyAnswered) return false
        return !now.isBefore(LocalDateTime.of(now.toLocalDate(), settings.medicationReminderTime))
    }

    /** Date du rappel en cours : la veille tant que l'heure du jour n'est pas atteinte. */
    fun currentReminderDate(settings: ReminderSettings, now: LocalDateTime): LocalDate {
        val today = now.toLocalDate()
        return if (now.isBefore(LocalDateTime.of(today, settings.medicationReminderTime))) today.minusDays(1L) else today
    }

    /** Heure du rappel suivant celui du [reminderDate] : sa notification reste épinglée jusque-là. */
    fun medicationReminderExpiry(settings: ReminderSettings, reminderDate: LocalDate): LocalDateTime =
        LocalDateTime.of(reminderDate.plusDays(1), settings.medicationReminderTime)

    /**
     * Décide de la suite d'un geste. [reminderDate] est la date portée par la notification ;
     * [answered] concerne cette date, [snoozed] le jour même.
     */
    fun medicationOutcome(
        event: MedicationEvent,
        settings: ReminderSettings,
        reminderDate: LocalDate,
        now: LocalDateTime,
        pinLocked: Boolean,
        answered: Boolean,
        snoozed: Boolean,
    ): MedicationOutcome {
        if (event == MedicationEvent.TAKEN || event == MedicationEvent.NOT_TAKEN) {
            return if (pinLocked) MedicationOutcome.IGNORE else MedicationOutcome.RECORD
        }
        return when {
            !now.isBefore(medicationReminderExpiry(settings, reminderDate)) -> MedicationOutcome.DISMISS_STALE
            !settings.medicationReminder || answered -> MedicationOutcome.CLEAR
            event == MedicationEvent.SWIPE && !settings.medicationReminderPersistent -> MedicationOutcome.CLEAR
            // Rappel de la veille avant l'heure du jour : remis tel quel, sans relance.
            reminderDate != now.toLocalDate() -> MedicationOutcome.REPOST
            event == MedicationEvent.SNOOZE -> MedicationOutcome.SNOOZE
            snoozed || !isPersistentMedicationDue(settings, now, answered) -> MedicationOutcome.IGNORE
            else -> MedicationOutcome.REPOST
        }
    }

    /**
     * Faut-il retirer la notification épinglée affichée ? Oui si le mode persistant ou le rappel est coupé,
     * si la réponse est donnée, si le rappel suivant est atteint, ou si l'heure du jour a été repoussée.
     */
    fun shouldRemovePinnedReminder(
        settings: ReminderSettings,
        reminderDate: LocalDate,
        now: LocalDateTime,
        answered: Boolean,
        snoozed: Boolean,
    ): Boolean {
        if (!settings.medicationReminder || !settings.medicationReminderPersistent || answered) return true
        if (!now.isBefore(medicationReminderExpiry(settings, reminderDate))) return true
        return reminderDate == now.toLocalDate() && !snoozed && !isPersistentMedicationDue(settings, now, answered)
    }

    /** Garde anti-boucle du ré-affichage. Un écart négatif (horloge repartie de zéro) ne bloque pas. */
    fun isRepostAllowed(lastMs: Long, nowMs: Long): Boolean = nowMs - lastMs !in 0 until MIN_REPOST_INTERVAL_MS

    /**
     * Prochaine relance du rappel de contraception/traitement le même jour, ou `null` si aucune relance n'est prévue.
     * Un report explicite ([snoozeUntil]) prend priorité même si les relances périodiques sont désactivées.
     * Les relances périodiques s'arrêtent après [MAX_FOLLOW_UP_HOURS] heures ou avant minuit pour ne pas réveiller la nuit.
     */
    fun nextMedicationFollowUp(
        settings: ReminderSettings,
        now: LocalDateTime,
        snoozeUntil: LocalDateTime? = null,
    ): LocalDateTime? {
        if (!settings.medicationReminder) return null
        val today = now.toLocalDate()
        if (snoozeUntil != null && snoozeUntil.isAfter(now) && snoozeUntil.toLocalDate() == today) {
            return snoozeUntil
        }
        if (!settings.medicationReminderPersistent) return null
        val repeatMinutes = settings.medicationReminderRepeatMinutes.coerceIn(0, 120)
        if (repeatMinutes <= 0) return null
        val scheduledToday = LocalDateTime.of(today, settings.medicationReminderTime)
        if (now.isBefore(scheduledToday)) return null

        val nowMinutes = now.hour * 60 + now.minute
        val scheduledMinutes = scheduledToday.hour * 60 + scheduledToday.minute
        val candidateMinutes = nowMinutes + repeatMinutes
        val maxMinutes = minOf(23 * 60 + 59, scheduledMinutes + MAX_FOLLOW_UP_HOURS * 60)
        if (candidateMinutes > maxMinutes) return null
        return LocalDateTime.of(today, LocalTime.of(candidateMinutes / 60, candidateMinutes % 60))
    }

    /**
     * Relances à programmer d'avance sur plusieurs jours (iOS ne relance rien tout seul), de la plus proche à la plus
     * lointaine : [perDay] au plus par jour, [budget] au total, sur [days] jours au plus. Mêmes bornes horaires que
     * [nextMedicationFollowUp]. Une réponse du jour ([answeredToday]) écarte les relances d'aujourd'hui.
     */
    fun upcomingMedicationFollowUps(
        settings: ReminderSettings,
        now: LocalDateTime,
        answeredToday: Boolean,
        perDay: Int,
        budget: Int,
        days: Int = 14,
    ): List<LocalDateTime> {
        if (!settings.medicationReminder || !settings.medicationReminderPersistent) return emptyList()
        val repeatMinutes = settings.medicationReminderRepeatMinutes.coerceIn(0, 120)
        if (repeatMinutes <= 0) return emptyList()
        val scheduledMinutes = settings.medicationReminderTime.hour * 60 + settings.medicationReminderTime.minute
        val maxMinutes = minOf(23 * 60 + 59, scheduledMinutes + MAX_FOLLOW_UP_HOURS * 60)
        val today = now.toLocalDate()
        return ((if (answeredToday) 1 else 0) until days).asSequence()
            .flatMap { offset ->
                val day = today.plusDays(offset.toLong())
                (1..perDay).asSequence()
                    .map { scheduledMinutes + it * repeatMinutes }
                    .takeWhile { it <= maxMinutes }
                    .map { LocalDateTime.of(day, LocalTime.of(it / 60, it % 60)) }
            }
            .filter { it.isAfter(now) }
            .take(budget)
            .toList()
    }

    /** Ajoute [minutes] minutes à [now] en restant sur le même jour (plafonné à 23:59). */
    fun snoozeTargetToday(now: LocalDateTime, minutes: Int): LocalDateTime? {
        val safeMinutes = minutes.coerceAtLeast(1)
        val total = now.hour * 60 + now.minute + safeMinutes
        if (total > 23 * 60 + 59) return null
        return LocalDateTime.of(now.toLocalDate(), LocalTime.of(total / 60, total % 60))
    }
}
