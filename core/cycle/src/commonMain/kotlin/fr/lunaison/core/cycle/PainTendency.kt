package fr.lunaison.core.cycle

import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.PainTendencyLevel
import fr.lunaison.core.model.PartnerPain
import fr.lunaison.core.model.plusDays
import fr.lunaison.core.model.isAfter
import kotlinx.datetime.LocalDate

/**
 * Tendance de douleur sur les règles passées : « parfois » ou « souvent douloureuses », et sur combien de premiers jours.
 * C'est un résumé de plusieurs règles, jamais une journée précise, pensé pour être partagé avec un ou une partenaire.
 */
data class PainTendency(
    val level: PainTendencyLevel,
    /** Nombre typique de premiers jours douloureux (médiane), de 1 à [PartnerPain.MAX_DAYS]. */
    val typicalDays: Int,
    /** Règles terminées pour lesquelles une douleur a été notée. */
    val periodsConsidered: Int,
    /** Parmi elles, celles qui ont été douloureuses (au moins gênantes). */
    val painfulPeriods: Int,
) {
    /** La version partageable : un niveau et un nombre de jours, rien d'autre. */
    fun toPartnerPain(): PartnerPain = PartnerPain(level, typicalDays)

    companion object {
        /** Nombre maximal de règles terminées examinées. */
        const val MAX_PERIODS = 6

        /** Nombre minimal de règles renseignées pour dégager une tendance. */
        const val MIN_PERIODS = 2

        /**
         * Calcule la tendance à partir des journées notées et des règles détectées.
         *
         * Seules les règles terminées comptent (celles en cours sont exclues) et, parmi elles, les [MAX_PERIODS] dernières
         * pour lesquelles une douleur a été notée un jour des règles ou la veille. Une règle est « douloureuse » si l'un de
         * ces jours a une douleur au moins [Pain.MODERATE]. Renvoie `null` s'il y a moins de [MIN_PERIODS] règles
         * renseignées ou aucune règle douloureuse.
         */
        fun compute(logs: List<DayLog>, periods: List<Period>, today: LocalDate): PainTendency? {
            val painByDate = logs.filter { it.pain != null && !it.date.isAfter(today) }.associateBy { it.date }
            val finished = periods.filter { daysBetween(it.end, today) > 1 }

            val observed = finished.mapNotNull { period ->
                // La douleur commence parfois la veille des règles.
                val days = (-1..daysBetween(period.start, period.end)).mapNotNull { offset ->
                    val date = period.start.plusDays(offset)
                    painByDate[date]?.let { offset to it.pain!! }
                }
                if (days.isEmpty()) null else period to days
            }.takeLast(MAX_PERIODS)
            if (observed.size < MIN_PERIODS) return null

            val lastPainfulIndex = observed.mapNotNull { (_, days) ->
                days.filter { (_, pain) -> pain >= Pain.MODERATE }
                    // Le jour 1 est le premier jour des règles ; la veille compte aussi pour 1.
                    .maxOfOrNull { (offset, _) -> (offset + 1).coerceAtLeast(1) }
            }
            val painful = lastPainfulIndex.size
            if (painful == 0) return null

            val level = when {
                painful * 2 >= observed.size -> PainTendencyLevel.OFTEN
                painful * 3 >= observed.size -> PainTendencyLevel.SOMETIMES
                else -> return null
            }
            val typicalDays = median(lastPainfulIndex).coerceIn(1, PartnerPain.MAX_DAYS)
            return PainTendency(level, typicalDays, observed.size, painful)
        }
    }
}
