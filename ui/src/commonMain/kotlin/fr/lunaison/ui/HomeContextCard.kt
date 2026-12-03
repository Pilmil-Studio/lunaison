package fr.lunaison.ui

import fr.lunaison.core.cycle.AlertKind
import fr.lunaison.core.cycle.CycleRecap
import fr.lunaison.ui.backup.BackupProblem
import kotlinx.datetime.LocalDate

/**
 * Les cartes contextuelles de l'accueil. Une seule s'affiche à la fois (étage 3) : [pickContextCard] choisit.
 * Les cartes qui ont leur propre logique de masquage (« Masquer », lue, 7 jours, « Plus tard ») ne sont pas
 * candidates quand elles sont masquées : la suivante prend leur place.
 */
internal sealed interface ContextCard {
    /** Alerte de santé non masquée. */
    data class Alert(val alert: AlertKind) : ContextCard

    /** Journée difficile (douleur forte notée aujourd'hui). */
    data object DifficultDay : ContextCard

    /** Retard prolongé : grossesse possible, test et pause des prévisions proposés. */
    data object PossiblePregnancy : ContextCard

    /** Saignement noté après une grossesse : proposition de reprise des prévisions. */
    data class PostpartumReturn(val bleedingStart: LocalDate) : ContextCard

    /** Sauvegarde automatique en échec : urgent, avant le bilan du cycle. */
    data class BackupFailure(val problem: BackupProblem) : ContextCard

    /** Bilan du cycle qui vient de finir. */
    data class Recap(val recap: CycleRecap) : ContextCard

    /** Simple rappel : les données ne sont que sur ce téléphone. */
    data object BackupReminder : ContextCard

    /** Retour après quelques jours sans saisie. */
    data object ReturnWelcome : ContextCard

    /** Fiche à découvrir (ou lecture recommandée). */
    data object DiscoverGuide : ContextCard
}

/**
 * Choisit l'unique carte contextuelle à afficher, ou `null` si rien n'est à montrer. Logique pure.
 *
 * Priorité : alerte de santé, journée difficile, grossesse possible (retard prolongé), retour post-partum,
 * sauvegarde en échec, bilan du cycle, rappel de sauvegarde, retour après absence, fiche à découvrir.
 * Chaque paramètre est déjà filtré par la logique de masquage de sa carte : `alerts` ne contient que les alertes
 * non masquées, `recap` est `null` une fois lu, `backupProblem` et `backupReminder` tiennent compte du « Plus tard ».
 */
internal fun pickContextCard(
    alerts: List<AlertKind> = emptyList(),
    difficultDay: Boolean = false,
    possiblePregnancy: Boolean = false,
    postpartumReturn: LocalDate? = null,
    backupProblem: BackupProblem? = null,
    recap: CycleRecap? = null,
    backupReminder: Boolean = false,
    returnWelcome: Boolean = false,
    discoverGuide: Boolean = false,
): ContextCard? = when {
    alerts.isNotEmpty() -> ContextCard.Alert(alerts.first())
    difficultDay -> ContextCard.DifficultDay
    possiblePregnancy -> ContextCard.PossiblePregnancy
    postpartumReturn != null -> ContextCard.PostpartumReturn(postpartumReturn)
    backupProblem != null -> ContextCard.BackupFailure(backupProblem)
    recap != null -> ContextCard.Recap(recap)
    backupReminder -> ContextCard.BackupReminder
    returnWelcome -> ContextCard.ReturnWelcome
    discoverGuide -> ContextCard.DiscoverGuide
    else -> null
}
