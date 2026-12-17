package fr.lunaison.core.model

/**
 * Situation de la personne, en choix unique. C'est ce que les écrans montrent : elle remplace trois interrupteurs
 * qui se recouvraient (cycles irréguliers, prévisions en pause, mode grossesse).
 *
 * Le moteur lit toujours les drapeaux existants ([SituationFlags]) : la situation les pilote ([toFlags]) et on la
 * retrouve à partir d'eux pour les données déjà enregistrées ([infer]).
 */
enum class Situation {
    /** Cycle habituel : prévisions normales. */
    USUAL,

    /** Cycles irréguliers (périménopause, SOPK, arrêt de pilule) : plages élargies, sans alertes de retard. */
    IRREGULAR,

    /** Contraception en continu : aucune règle attendue, prévisions en pause. */
    CONTINUOUS_CONTRACEPTION,

    /** Enceinte : suivi par semaines d'aménorrhée, prévisions en pause. */
    PREGNANT,

    /** Après une grossesse (naissance, allaitement ou grossesse arrêtée) : prévisions en pause jusqu'au retour des règles. */
    POSTPARTUM,

    /** « Je préfère ne pas dire » : se comporte exactement comme [USUAL]. */
    UNSPECIFIED,

    /** Journal seul, sans déduire une contraception ou une grossesse. */
    JOURNAL_ONLY,
    ;

    /** Les prévisions de règles sont en pause dans cette situation. */
    val pausesPredictions: Boolean get() = this == CONTINUOUS_CONTRACEPTION || this == PREGNANT || this == POSTPARTUM || this == JOURNAL_ONLY

    /** Drapeaux du moteur qui correspondent à cette situation. La date de grossesse ou de naissance se règle à part. */
    fun toFlags(): SituationFlags = SituationFlags(
        pregnancyMode = this == PREGNANT,
        pausePredictions = pausesPredictions,
        irregularCyclesMode = this == IRREGULAR,
    )

    companion object {
        /** Lit l'identifiant enregistré ; null s'il est absent ou inconnu (fichier plus récent, valeur abîmée). */
        fun fromName(name: String?): Situation? = entries.firstOrNull { it.name == name }

        /**
         * Situation déduite des drapeaux, pour les données écrites avant la notion de situation :
         * grossesse, puis pause, puis cycles irréguliers, puis cycle habituel.
         * Une pause sans grossesse est un post-partum si une date de fin de grossesse est gardée
         * ([hasPostpartumDate]), sinon une contraception en continu.
         */
        fun infer(
            pregnancyMode: Boolean,
            pausePredictions: Boolean,
            irregularCyclesMode: Boolean,
            hasPostpartumDate: Boolean,
        ): Situation = when {
            pregnancyMode -> PREGNANT
            pausePredictions -> if (hasPostpartumDate) POSTPARTUM else CONTINUOUS_CONTRACEPTION
            irregularCyclesMode -> IRREGULAR
            else -> USUAL
        }
    }
}

/** Les trois drapeaux que le moteur et les écrans lisent déjà, dérivés d'une [Situation]. */
data class SituationFlags(
    val pregnancyMode: Boolean,
    val pausePredictions: Boolean,
    val irregularCyclesMode: Boolean,
)
