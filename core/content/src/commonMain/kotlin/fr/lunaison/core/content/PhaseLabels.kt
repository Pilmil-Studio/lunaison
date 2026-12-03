package fr.lunaison.core.content

import fr.lunaison.core.cycle.Phase
import fr.lunaison.core.model.tr

/**
 * Noms des phases du cycle en langage courant, au même endroit pour toute l'appli.
 *
 * - [short] : forme courte, pour les endroits serrés (centre de l'anneau, légende, pastilles, calendrier).
 * - [title] : forme complète, pour les titres de fiches et de cartes. Elle ajoute le terme médical entre
 *   parenthèses, pour que la personne le reconnaisse si elle le croise ailleurs.
 *
 * Le terme médical seul n'apparaît pas dans l'interface. Le bilan pour un soignant garde son propre
 * vocabulaire médical (voir `Format.phaseName` dans le module ui).
 */
object PhaseLabels {

    fun short(phase: Phase): String = when (phase) {
        Phase.MENSTRUAL -> tr(
            fr = "Règles",
            en = "Period",
            pl = "Miesiączka",
            uk = "Менструація",
            es = "Regla",
            de = "Periode",
        )
        Phase.FOLLICULAR -> tr(
            fr = "Après les règles",
            en = "After your period",
            pl = "Po miesiączce",
            uk = "Після менструації",
            es = "Después de la regla",
            de = "Nach der Periode",
        )
        Phase.OVULATION -> tr(
            fr = "Ovulation",
            en = "Ovulation",
            pl = "Owulacja",
            uk = "Овуляція",
            es = "Ovulación",
            de = "Eisprung",
        )
        Phase.LUTEAL -> tr(
            fr = "Avant les règles",
            en = "Before your period",
            pl = "Przed miesiączką",
            uk = "Перед менструацією",
            es = "Antes de la regla",
            de = "Vor der Periode",
        )
        Phase.LATE -> tr(
            fr = "Règles en retard",
            en = "Period late",
            pl = "Spóźniona miesiączka",
            uk = "Затримка менструації",
            es = "Retraso de la regla",
            de = "Periode verspätet",
        )
    }

    fun title(phase: Phase): String = when (phase) {
        Phase.MENSTRUAL -> tr(
            fr = "Pendant les règles",
            en = "During your period",
            pl = "Podczas miesiączki",
            uk = "Під час менструації",
            es = "Durante la regla",
            de = "Während der Periode",
        )
        Phase.FOLLICULAR -> tr(
            fr = "Après les règles (phase folliculaire)",
            en = "After your period (follicular phase)",
            pl = "Po miesiączce (faza folikularna)",
            uk = "Після менструації (фолікулярна фаза)",
            es = "Después de la regla (fase folicular)",
            de = "Nach der Periode (Follikelphase)",
        )
        Phase.OVULATION -> tr(
            fr = "Autour de l'ovulation (phase ovulatoire)",
            en = "Around ovulation (ovulatory phase)",
            pl = "Wokół owulacji (faza owulacyjna)",
            uk = "Навколо овуляції (овуляторна фаза)",
            es = "En torno a la ovulación (fase ovulatoria)",
            de = "Rund um den Eisprung (Ovulationsphase)",
        )
        Phase.LUTEAL -> tr(
            fr = "Avant les règles (phase lutéale)",
            en = "Before your period (luteal phase)",
            pl = "Przed miesiączką (faza lutealna)",
            uk = "Перед менструацією (лютеїнова фаза)",
            es = "Antes de la regla (fase lútea)",
            de = "Vor der Periode (Lutealphase)",
        )
        Phase.LATE -> short(Phase.LATE)
    }
}
