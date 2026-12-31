package fr.lunaison.core.model

/**
 * Les sections de la saisie du jour que la personne peut afficher ou masquer (« Choisir ce que je note »).
 * Règles et Douleur sont toujours visibles : elles n'en font pas partie.
 *
 * Les identifiants ([id]) sont stables : ils sont écrits dans les réglages et dans la sauvegarde .pilmil.
 * L'ordre de déclaration est l'ordre d'affichage par défaut.
 */
enum class LogSection(val id: String) {
    SYMPTOMS("symptoms"),
    MOOD("mood"),
    MUCUS("mucus"),
    PILL("pill"),
    INTIMACY("intimacy"),
    MEDICATIONS("medications"),
    TEMPERATURE("temperature"),
    WEIGHT("weight"),
    CONTEXT("context"),
    NOTE("note"),
    ENERGY("energy"),
    SLEEP("sleep"),
    STRESS("stress"),
    MENTAL_LOAD("mental_load"),
    ;

    /** Vrai si [log] contient une valeur pour cette section : une telle section n'est jamais cachée. */
    fun hasData(log: DayLog): Boolean = when (this) {
        SYMPTOMS -> log.symptoms.isNotEmpty()
        MOOD -> log.moods.isNotEmpty()
        MUCUS -> log.mucus != null || log.mucusFeeling != null
        PILL -> log.pillStatus != null
        INTIMACY -> log.intimacy.isNotEmpty() || log.libido != null
        MEDICATIONS -> log.medications.isNotEmpty()
        TEMPERATURE -> log.basalTemperature != null
        WEIGHT -> log.weight != null
        CONTEXT -> log.tags.any { it.painGroup == null }
        NOTE -> log.note.isNotBlank()
        ENERGY, SLEEP, STRESS, MENTAL_LOAD -> Wellbeing.valueOf(name) in log.wellbeing
    }

    companion object {
        /** Le jeton enregistré pour une section masquée : son identifiant précédé d'un tiret. */
        private const val HIDDEN_PREFIX = "-"

        fun fromId(id: String): LogSection? = entries.firstOrNull { it.id == id }

        /**
         * Lit les choix enregistrés : « mucus,-weight,symptoms » donne Glaires affichées, Poids masqué, Symptômes affichés.
         * Une section absente de la liste suit les valeurs par défaut. Les jetons inconnus (fichier plus récent,
         * valeur abîmée) sont ignorés ; en cas de doublon, le dernier gagne. Une chaîne vide ne contient aucun choix.
         */
        fun parseChoices(raw: String?): Map<LogSection, Boolean> {
            val choices = LinkedHashMap<LogSection, Boolean>()
            raw.orEmpty().split(',').map { it.trim() }.filter { it.isNotEmpty() }.forEach { token ->
                val hidden = token.startsWith(HIDDEN_PREFIX)
                val section = fromId(token.removePrefix(HIDDEN_PREFIX)) ?: return@forEach
                choices[section] = !hidden
            }
            return choices
        }

        /** Écrit les choix dans l'ordre d'affichage par défaut, pour un texte toujours identique à choix égaux. */
        fun encodeChoices(choices: Map<LogSection, Boolean>): String =
            entries.filter { it in choices }.joinToString(",") { section ->
                if (choices.getValue(section)) section.id else HIDDEN_PREFIX + section.id
            }
    }
}
