package fr.lunaison.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import fr.lunaison.core.cycle.ReminderPlanner
import fr.lunaison.core.cycle.ReminderSettings
import fr.lunaison.core.designsystem.LunaButton
import fr.lunaison.core.designsystem.LunaButtonStyle
import fr.lunaison.core.designsystem.LunaCard
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.tr
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/** Vrai si la carte de confirmation de prise quotidienne doit s'afficher sur l'accueil. */
internal fun shouldShowMedicationCard(
    remindersApply: Boolean,
    isDecoy: Boolean,
    reminders: ReminderSettings,
    now: LocalDateTime,
    todayLog: DayLog,
    highlightedFromNotification: Boolean = false,
): Boolean {
    if (!remindersApply || isDecoy || !reminders.medicationReminder) return false
    val answered = ReminderPlanner.isMedicationAnswered(todayLog.medicationTaken, todayLog.pillStatus != null)
    if (answered) return false
    return highlightedFromNotification || ReminderPlanner.isPersistentMedicationDue(reminders, now, answered)
}

/**
 * Jour sur lequel la carte écrit la réponse, ou `null` si elle ne s'affiche pas. La date de la notification ouverte
 * ([linkedDate]) passe d'abord ; sinon le rappel persistant de la veille resté sans réponse, puis le jour même.
 */
internal fun medicationCardDate(
    remindersApply: Boolean,
    isDecoy: Boolean,
    reminders: ReminderSettings,
    now: LocalDateTime,
    logFor: (LocalDate) -> DayLog,
    highlightedFromNotification: Boolean = false,
    linkedDate: LocalDate? = null,
): LocalDate? {
    if (!remindersApply || isDecoy || !reminders.medicationReminder) return null
    fun answered(date: LocalDate) = logFor(date).let { ReminderPlanner.isMedicationAnswered(it.medicationTaken, it.pillStatus != null) }
    val today = now.date
    if (linkedDate != null && linkedDate <= today && !answered(linkedDate)) return linkedDate
    val current = ReminderPlanner.currentReminderDate(reminders, now)
    if (reminders.medicationReminderPersistent && current != today && !answered(current)) return current
    val highlighted = highlightedFromNotification && (linkedDate == null || linkedDate == today)
    return today.takeIf { shouldShowMedicationCard(remindersApply, isDecoy, reminders, now, logFor(today), highlighted) }
}

/**
 * Carte d'accueil dédiée à la confirmation de la prise du jour (pilule ou traitement).
 * Trois réponses explicites en un geste, sans culpabilisation, compatibles grandes polices (`FlowRow`).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PersistentMedicationCard(
    reminders: ReminderSettings,
    onTaken: () -> Unit,
    onMissed: () -> Unit,
    onPlacebo: () -> Unit,
    /** Renseignée quand la réponse porte sur un jour passé. */
    pastDate: LocalDate? = null,
) {
    val name = reminders.medicationLabel.trim()
    val title = if (pastDate != null) {
        val day = Format.dayMonth(pastDate)
        val subject = name.ifEmpty { tr("Prise quotidienne", "Daily dose", pl = "Codzienna dawka", uk = "Щоденна доза", es = "Toma diaria", de = "Tägliche Einnahme") }
        tr("$subject : $day", "$subject: $day", pl = "$subject: $day", uk = "$subject: $day", es = "$subject: $day", de = "$subject: $day")
    } else if (name.isNotEmpty()) {
        tr(
            "Prise du jour : $name",
            "Today's dose: $name",
            pl = "Dzisiejsza dawka: $name",
            uk = "Сьогоднішня доза: $name",
            es = "Toma de hoy: $name",
            de = "Heutige Einnahme: $name",
        )
    } else {
        tr(
            "Prise quotidienne",
            "Daily dose",
            pl = "Codzienna dawka",
            uk = "Щоденна доза",
            es = "Toma diaria",
            de = "Tägliche Einnahme",
        )
    }
    LunaCard(container = MaterialTheme.colorScheme.secondaryContainer) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            if (pastDate != null) {
                val day = Format.dayMonth(pastDate)
                tr(
                    "Indiquez ce qu'il en a été le $day.",
                    "Record the status for $day.",
                    pl = "Zaznacz stan z dnia $day.",
                    uk = "Позначте стан за $day.",
                    es = "Indica el estado del $day.",
                    de = "Gib den Stand vom $day an.",
                )
            } else tr(
                "Indiquez ce qu'il en est aujourd'hui pour arrêter les rappels jusqu'à demain.",
                "Record today's status to stop reminders until tomorrow.",
                pl = "Zaznacz dzisiejszy stan, aby zatrzymać przypomnienia do jutra.",
                uk = "Позначте сьогоднішній стан, щоб зупинити нагадування до завтра.",
                es = "Indica el estado de hoy para detener los recordatorios hasta mañana.",
                de = "Gib den heutigen Stand an, um Erinnerungen bis morgen zu stoppen.",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LunaButton(
                tr("C'est pris", "Taken", pl = "Przyjęte", uk = "Прийнято", es = "Tomado", de = "Genommen"),
                onClick = onTaken,
                style = LunaButtonStyle.Accent,
            )
            LunaButton(
                tr("Pas prise", "Not taken", pl = "Nie przyjęto", uk = "Не прийнято", es = "No tomada", de = "Nicht genommen"),
                onClick = onMissed,
                style = LunaButtonStyle.Outlined,
            )
            LunaButton(
                tr("Pause / Placebo", "Break / Placebo", pl = "Przerwa / Placebo", uk = "Перерва / Плацебо", es = "Pausa / Placebo", de = "Pause / Placebo"),
                onClick = onPlacebo,
                style = LunaButtonStyle.Quiet,
            )
        }
    }
}
