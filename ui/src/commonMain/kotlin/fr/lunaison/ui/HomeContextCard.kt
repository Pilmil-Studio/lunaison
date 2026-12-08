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

    /** De nouvelles règles depuis le dernier code donné au ou à la partenaire : ses dates sont dépassées. */
    data class PartnerUpdate(val sharedOn: LocalDate) : ContextCard

    /** Simple rappel : les données ne sont que sur ce téléphone. */
    data object BackupReminder : ContextCard

    /** Fiche à découvrir (ou lecture recommandée). */
    data object DiscoverGuide : ContextCard
}

/**
 * Choisit l'unique carte contextuelle à afficher, ou `null` si rien n'est à montrer. Logique pure.
 *
 * Priorité : alerte de santé, journée difficile, grossesse possible (retard prolongé), retour post-partum,
 * sauvegarde en échec, bilan du cycle, mise à jour du ou de la partenaire, rappel de sauvegarde, fiche à découvrir.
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
    discoverGuide: Boolean = false,
    partnerUpdate: LocalDate? = null,
): ContextCard? = when {
    alerts.isNotEmpty() -> ContextCard.Alert(alerts.first())
    difficultDay -> ContextCard.DifficultDay
    possiblePregnancy -> ContextCard.PossiblePregnancy
    postpartumReturn != null -> ContextCard.PostpartumReturn(postpartumReturn)
    backupProblem != null -> ContextCard.BackupFailure(backupProblem)
    recap != null -> ContextCard.Recap(recap)
    partnerUpdate != null -> ContextCard.PartnerUpdate(partnerUpdate)
    backupReminder -> ContextCard.BackupReminder
    discoverGuide -> ContextCard.DiscoverGuide
    else -> null
}
