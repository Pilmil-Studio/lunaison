package fr.lunaison.core.model

/** Fréquence à laquelle les règles sont douloureuses, d'après l'historique : une tendance, jamais un jour précis. */
enum class PainTendencyLevel {
    /** Au moins un tiers des règles renseignées. */
    SOMETIMES,

    /** Au moins la moitié des règles renseignées. */
    OFTEN,
}

/**
 * Tendance de douleur partagée avec un ou une partenaire : un niveau et le nombre de premiers jours
 * typiquement douloureux (de 1 à [MAX_DAYS]). Aucune date, aucune note.
 */
data class PartnerPain(
    val level: PainTendencyLevel,
    val days: Int,
) {
    /** Le nombre de jours, ramené entre 1 et [MAX_DAYS]. */
    private val safeDays: Int get() = days.coerceIn(1, MAX_DAYS)

    /** Fragment du type « surtout les 2 premiers jours », sans majuscule ni point. */
    private fun mostlyPhrase(): String {
        val n = safeDays
        return if (n == 1) {
            tr(
                fr = "surtout le premier jour",
                en = "mostly on the first day",
                pl = "głównie pierwszego dnia",
                uk = "переважно в перший день",
                es = "sobre todo el primer día",
                de = "vor allem am ersten Tag",
            )
        } else {
            tr(
                fr = "surtout les $n premiers jours",
                en = "mostly in the first $n days",
                pl = "głównie w pierwszych $n dniach",
                uk = if (n < 5) "переважно в перші $n дні" else "переважно в перші $n днів",
                es = "sobre todo los primeros $n días",
                de = "vor allem an den ersten $n Tagen",
            )
        }
    }

    /** Phrase à la première personne, exactement celle qui sera partagée dans le QR Code. */
    fun ownSentence(): String = when (level) {
        PainTendencyLevel.OFTEN -> tr(
            fr = "Mes règles sont souvent douloureuses, ${mostlyPhrase()}.",
            en = "My periods are often painful, ${mostlyPhrase()}.",
            pl = "Moje miesiączki są często bolesne, ${mostlyPhrase()}.",
            uk = "Мої місячні часто болісні, ${mostlyPhrase()}.",
            es = "Mis reglas suelen ser dolorosas, ${mostlyPhrase()}.",
            de = "Meine Periode ist oft schmerzhaft, ${mostlyPhrase()}.",
        )
        PainTendencyLevel.SOMETIMES -> tr(
            fr = "Mes règles sont parfois douloureuses, ${mostlyPhrase()}.",
            en = "My periods are sometimes painful, ${mostlyPhrase()}.",
            pl = "Moje miesiączki bywają bolesne, ${mostlyPhrase()}.",
            uk = "Мої місячні іноді болісні, ${mostlyPhrase()}.",
            es = "Mis reglas son a veces dolorosas, ${mostlyPhrase()}.",
            de = "Meine Periode ist manchmal schmerzhaft, ${mostlyPhrase()}.",
        )
    }

    /** Phrase du point de vue de la personne qui suit le cycle, non genrée (le prénom reste neutre). */
    fun partnerSentence(name: String): String = when (level) {
        PainTendencyLevel.OFTEN -> tr(
            fr = "Les règles de $name sont souvent douloureuses, ${mostlyPhrase()}.",
            en = "$name's periods are often painful, ${mostlyPhrase()}.",
            pl = "Miesiączki osoby $name są często bolesne, ${mostlyPhrase()}.",
            uk = "Місячні в $name часто болісні, ${mostlyPhrase()}.",
            es = "Las reglas de $name suelen ser dolorosas, ${mostlyPhrase()}.",
            de = "Die Periode von $name ist oft schmerzhaft, ${mostlyPhrase()}.",
        )
        PainTendencyLevel.SOMETIMES -> tr(
            fr = "Les règles de $name sont parfois douloureuses, ${mostlyPhrase()}.",
            en = "$name's periods are sometimes painful, ${mostlyPhrase()}.",
            pl = "Miesiączki osoby $name bywają bolesne, ${mostlyPhrase()}.",
            uk = "Місячні в $name іноді болісні, ${mostlyPhrase()}.",
            es = "Las reglas de $name son a veces dolorosas, ${mostlyPhrase()}.",
            de = "Die Periode von $name ist manchmal schmerzhaft, ${mostlyPhrase()}.",
        )
    }

    /** Phrase générique ajoutée à un message SMS ou WhatsApp. Jamais une date précise de douleur passée. */
    fun messageSentence(): String = when (level) {
        PainTendencyLevel.OFTEN -> tr(
            fr = "Pour info, mes règles sont souvent douloureuses les premiers jours, donc ce sera sûrement le cas cette fois aussi.",
            en = "FYI, my periods are often painful in the first days, so it will probably be the case this time too.",
            pl = "Na wszelki wypadek: moje miesiączki są często bolesne w pierwszych dniach, więc pewnie tym razem też tak będzie.",
            uk = "До відома: мої місячні часто болісні в перші дні, тож, імовірно, цього разу теж так буде.",
            es = "Por si acaso: mis reglas suelen ser dolorosas los primeros días, así que seguramente esta vez también.",
            de = "Zur Info: Meine Periode ist in den ersten Tagen oft schmerzhaft, also wird es diesmal wahrscheinlich auch so sein.",
        )
        PainTendencyLevel.SOMETIMES -> tr(
            fr = "Pour info, mes règles sont parfois douloureuses les premiers jours, donc ça peut l'être cette fois aussi.",
            en = "FYI, my periods are sometimes painful in the first days, so they may be this time too.",
            pl = "Na wszelki wypadek: moje miesiączki bywają bolesne w pierwszych dniach, więc tym razem też mogą takie być.",
            uk = "До відома: мої місячні іноді болісні в перші дні, тож цього разу вони теж можуть такими бути.",
            es = "Por si acaso: mis reglas son a veces dolorosas los primeros días, así que esta vez también pueden serlo.",
            de = "Zur Info: Meine Periode ist in den ersten Tagen manchmal schmerzhaft, also kann es diesmal auch so sein.",
        )
    }

    /** Conseils concrets, non médicaux et non genrés, pour la personne qui suit le cycle. */
    fun supportTips(): List<String> = listOf(
        tr(
            fr = "Proposer une bouillotte, une boisson chaude ou un coin tranquille, sans attendre qu'on le demande.",
            en = "Offer a hot water bottle, a warm drink or a quiet corner, without waiting to be asked.",
            pl = "Zaproponować termofor, ciepły napój lub spokojny kąt, nie czekając na prośbę.",
            uk = "Запропонувати грілку, гарячий напій або тихий куточок, не чекаючи прохання.",
            es = "Ofrecer una bolsa de agua caliente, una bebida caliente o un rincón tranquilo, sin esperar a que lo pidan.",
            de = "Eine Wärmflasche, ein warmes Getränk oder einen ruhigen Rückzugsort anbieten, ohne dass man darum bitten muss.",
        ),
        tr(
            fr = "Alléger les tâches ces jours-là : repas, courses, ménage ou organisation de la soirée.",
            en = "Lighten the load on those days: meals, shopping, housework or planning the evening.",
            pl = "Odciążyć w te dni: posiłki, zakupy, sprzątanie lub plan wieczoru.",
            uk = "Полегшити справи в ці дні: їжа, покупки, прибирання чи планування вечора.",
            es = "Aligerar las tareas esos días: comidas, compras, limpieza o planes de la tarde.",
            de = "An diesen Tagen entlasten: Essen, Einkaufen, Haushalt oder die Planung des Abends.",
        ),
        tr(
            fr = "Ne pas minimiser (« ce ne sont que des règles ») : écouter, croire ce qui est dit et laisser décider du rythme.",
            en = "Do not downplay it (\"it is only a period\"): listen, believe what is said and let them set the pace.",
            pl = "Nie bagatelizować („to tylko miesiączka”): słuchać, wierzyć w to, co mówi druga osoba, i pozwolić jej decydować o tempie.",
            uk = "Не применшувати («це ж лише місячні»): слухати, вірити сказаному й дати самій людині обирати темп.",
            es = "No quitarle importancia («solo es la regla»): escuchar, creer lo que se dice y dejar que marque el ritmo.",
            de = "Nichts herunterspielen („ist ja nur die Periode“): zuhören, glauben, was gesagt wird, und das Tempo bestimmen lassen.",
        ),
    )

    /** Champ compact du code partagé : `S` ou `O` suivi du nombre de jours, par ex. `O2`. */
    internal fun encodeField(): String = (if (level == PainTendencyLevel.OFTEN) "O" else "S") + safeDays

    companion object {
        const val MAX_DAYS = 5

        /** Lit strictement un champ `S1`..`S5` ou `O1`..`O5` ; toute autre forme est refusée (entrée non fiable). */
        internal fun decodeField(field: String): PartnerPain? {
            if (field.length != 2) return null
            val level = when (field[0]) {
                'S' -> PainTendencyLevel.SOMETIMES
                'O' -> PainTendencyLevel.OFTEN
                else -> return null
            }
            // Uniquement les chiffres ASCII de 1 à 5 (digitToInt accepterait d'autres écritures).
            if (field[1] !in '1'..('0' + MAX_DAYS)) return null
            return PartnerPain(level, field[1] - '0')
        }
    }
}
