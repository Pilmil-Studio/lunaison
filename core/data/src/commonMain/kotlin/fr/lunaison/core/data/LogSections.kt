package fr.lunaison.core.data

import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.LogSection
import fr.lunaison.core.model.Situation
import fr.lunaison.core.model.isAfter
import fr.lunaison.core.model.isBefore
import fr.lunaison.core.model.minusDays
import kotlinx.datetime.LocalDate

/*
 * Quelles sections de la saisie du jour sont montrées, et dans quel ordre. Fonctions pures, testées sans interface.
 *
 * Règles et Douleur sont toujours visibles et en tête : elles ne passent pas par ici.
 * Pour les autres, chaque section suit une valeur par défaut dérivée des réglages et des journées déjà notées
 * ([defaultLogSections]) tant que la personne n'a pas fait de choix pour elle ([AppSettings.logSectionChoices]).
 */

/** Fenêtre, en jours jusqu'à aujourd'hui compris, des habitudes de saisie (ordre d'usage). */
const val LOG_SECTIONS_LOOKBACK_DAYS = 60

/** Vrai si [date] tombe dans les [LOG_SECTIONS_LOOKBACK_DAYS] derniers jours, aujourd'hui compris. */
private fun isRecent(date: LocalDate, today: LocalDate): Boolean =
    !date.isAfter(today) && !date.isBefore(today.minusDays(LOG_SECTIONS_LOOKBACK_DAYS - 1))

/**
 * Sections visibles par défaut, tant que la personne n'a rien choisi :
 * - Glaires / pertes : toujours visible (des pertes inhabituelles sont un repère de santé à ne pas perdre de vue) ;
 * - Température basale : si le suivi des signes d'ovulation est actif ;
 * - Contraception : en situation « contraception en continu », avec un rappel de pilule ou de traitement actif,
 *   ou si une contraception a déjà été notée ;
 * - Vie intime & désir : masquée avant 18 ans ;
 * - Poids : masqué ;
 * - toutes les autres : visibles.
 *
 * Les rappels sont ceux du profil principal : [remindersApply] est faux pour un autre profil, qui n'a pas de rappel à lui.
 */
// [today] est gardé pour une signature commune avec les autres fonctions de la saisie.
@Suppress("UnusedParameter")
fun defaultLogSections(
    settings: AppSettings,
    logs: List<DayLog>,
    today: LocalDate,
    remindersApply: Boolean = true,
): Set<LogSection> =
    LogSection.entries.filterTo(LinkedHashSet<LogSection>()) { section ->
        when (section) {
            // Toujours visible par défaut : des pertes inhabituelles sont un signal à repérer chaque jour.
            LogSection.MUCUS -> true
            LogSection.TEMPERATURE -> settings.trackOvulationSigns
            LogSection.PILL -> settings.situation == Situation.CONTINUOUS_CONTRACEPTION ||
                (remindersApply && settings.reminders.medicationReminder) ||
                logs.any { it.pillStatus != null }
            LogSection.INTIMACY -> settings.baseline.ageGroup != AgeGroup.UNDER_18
            LogSection.WEIGHT, LogSection.ENERGY, LogSection.SLEEP, LogSection.STRESS, LogSection.MENTAL_LOAD -> false
            else -> true
        }
    }

/** Sections choisies : la valeur par défaut, remplacée section par section par le choix de la personne. */
fun chosenLogSections(
    settings: AppSettings,
    logs: List<DayLog>,
    today: LocalDate,
    remindersApply: Boolean = true,
): Set<LogSection> {
    val defaults = defaultLogSections(settings, logs, today, remindersApply)
    return LogSection.entries.filterTo(LinkedHashSet<LogSection>()) { section ->
        settings.logSectionChoices[section] ?: (section in defaults)
    }
}

/**
 * Les sections activables dans l'ordre d'usage de la personne : celles qu'elle a le plus notées sur les 60 derniers
 * jours d'abord. À égalité (y compris quand rien n'est noté), l'ordre de déclaration de [LogSection] est conservé.
 */
fun logSectionsByUsage(logs: List<DayLog>, today: LocalDate): List<LogSection> {
    val recent = logs.filter { isRecent(it.date, today) }
    val counts = LogSection.entries.associateWith { section -> recent.count { section.hasData(it) } }
    // sortedByDescending est stable : l'ordre actuel départage les égalités.
    return LogSection.entries.sortedByDescending { counts.getValue(it) }
}

/**
 * Sections à montrer dans la saisie, dans l'ordre d'usage : les sections choisies, plus celles de [forced]
 * (une section qui a une valeur pour le jour affiché est toujours montrée, même masquée : une donnée existante
 * n'est jamais cachée).
 */
fun visibleLogSections(
    settings: AppSettings,
    logs: List<DayLog>,
    today: LocalDate,
    forced: Set<LogSection> = emptySet(),
    remindersApply: Boolean = true,
): List<LogSection> = visibleLogSections(
    order = logSectionsByUsage(logs, today),
    chosen = chosenLogSections(settings, logs, today, remindersApply),
    forced = forced,
)

/** Même règle à partir de l'ordre et des choix déjà calculés (l'écran les garde en mémoire entre deux frappes). */
fun visibleLogSections(order: List<LogSection>, chosen: Set<LogSection>, forced: Set<LogSection> = emptySet()): List<LogSection> =
    order.filter { it in chosen || it in forced }

/** Réglages après le choix d'afficher ou de masquer [section] : ce choix remplace la valeur par défaut. */
fun AppSettings.withLogSection(section: LogSection, visible: Boolean): AppSettings =
    copy(logSectionChoices = logSectionChoices + (section to visible))

/** Réglages revenus aux valeurs par défaut des sections de la saisie. */
fun AppSettings.withDefaultLogSections(): AppSettings = copy(logSectionChoices = emptyMap())
