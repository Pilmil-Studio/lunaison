package fr.lunaison.core.data

import fr.lunaison.core.model.Situation
import kotlinx.datetime.LocalDate

/*
 * Passage de la situation (ce que la personne choisit) aux drapeaux du moteur (ce que le code lit), et retour.
 * Fonctions pures, testées sans base de données.
 */

/**
 * Réglages après le choix d'une situation : les drapeaux sont dérivés de la situation ([Situation.toFlags]).
 *
 * - [Situation.PREGNANT] : le mode grossesse a besoin d'une date de départ. [pregnancyLmp] la donne ; sans elle, la date
 *   déjà enregistrée est gardée. Les prévisions sont mises en pause et un éventuel post-partum est oublié.
 * - [Situation.POSTPARTUM] : prévisions en pause jusqu'au retour des règles. [postpartumSince] est la date de fin de
 *   grossesse ; sans elle, celle déjà enregistrée est gardée. À la première règle notée, l'accueil propose de reprendre
 *   les prévisions avec le mode cycles irréguliers (voir `resumeAfterPostpartum` dans l'interface).
 * - Les autres situations effacent la date de grossesse et le post-partum.
 */
fun AppSettings.withSituation(
    situation: Situation,
    pregnancyLmp: LocalDate? = null,
    postpartumSince: LocalDate? = null,
): AppSettings {
    val flags = situation.toFlags()
    val newPostpartumSince = if (situation == Situation.POSTPARTUM) postpartumSince ?: this.postpartumSince else null
    return copy(
        situation = situation,
        pregnancyMode = flags.pregnancyMode,
        pausePredictions = flags.pausePredictions,
        irregularCyclesMode = flags.irregularCyclesMode,
        pregnancyLmpDate = if (situation == Situation.PREGNANT) pregnancyLmp ?: pregnancyLmpDate else null,
        postpartumSince = newPostpartumSince,
        postpartumReturnDismissed = if (newPostpartumSince != null && newPostpartumSince == this.postpartumSince) postpartumReturnDismissed else null,
    )
}

/** Situation que disent les drapeaux actuels : grossesse, puis pause, puis cycles irréguliers, puis cycle habituel. */
fun AppSettings.inferredSituation(): Situation =
    Situation.infer(pregnancyMode, pausePredictions, irregularCyclesMode, hasPostpartumDate = postpartumSince != null)

/**
 * Remet la situation d'accord avec les drapeaux quand une modification a changé les drapeaux sans toucher à la situation
 * (la pause réactivée depuis l'accueil, la fin d'une grossesse, la reprise après un post-partum). Si la situation a été
 * changée en même temps, ou si les drapeaux n'ont pas bougé, rien n'est modifié : un « Je préfère ne pas dire » reste tel quel.
 */
fun AppSettings.reconcileSituation(previous: AppSettings): AppSettings {
    if (situation != previous.situation) return this
    val unchanged = pregnancyMode == previous.pregnancyMode &&
        pausePredictions == previous.pausePredictions &&
        irregularCyclesMode == previous.irregularCyclesMode &&
        (postpartumSince != null) == (previous.postpartumSince != null)
    if (unchanged) return this
    return copy(situation = inferredSituation())
}

/** Même déduction pour une ligne de la base (colonne absente d'une sauvegarde ancienne, valeur inconnue). */
internal fun SettingsEntity.inferredSituation(): Situation =
    Situation.infer(pregnancyMode, pausePredictions, irregularCyclesMode, hasPostpartumDate = postpartumSince != null)
