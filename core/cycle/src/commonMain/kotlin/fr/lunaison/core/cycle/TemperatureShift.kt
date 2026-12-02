package fr.lunaison.core.cycle

import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.isBefore
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate

/** Montée de température durable : premier relevé haut et ligne de couverture (plus haut des six relevés précédents). */
data class ThermalShift(val firstHighDay: LocalDate, val coverline: Float) {
    /** L'ovulation a lieu le plus souvent autour du dernier jour bas, la veille du premier relevé haut. */
    val ovulationDay: LocalDate get() = firstHighDay.minusDays(1)
}

/** Phase lutéale personnelle : [observedCycles] cycles ont servi à la mesurer (0 : valeur par défaut). */
data class LutealEstimate(val days: Int, val observedCycles: Int)

object TemperatureShift {

    /**
     * Cherche la montée de température dans `[cycleStart, endExclusive)` par la règle « 3 au-dessus de 6 » :
     * trois relevés de suite strictement au-dessus des six relevés précédents, le troisième d'au moins 0,2 °C
     * au-dessus du plus haut des six, les trois tenant dans cinq jours.
     *
     * Les relevés sont ceux qui existent : un jour sans relevé est absent, pas compté comme bas.
     * Les journées étiquetées comme perturbant la température ([fr.lunaison.core.model.DayTag.disturbsTemperature]) sont ignorées.
     * Volontairement conservateur : les règles d'exception de la symptothermie ne sont pas appliquées.
     * Mieux vaut ne rien détecter que détecter à tort.
     */
    fun detect(logs: List<DayLog>, cycleStart: LocalDate, endExclusive: LocalDate): ThermalShift? {
        val readings = logs
            .filter { !it.date.isBefore(cycleStart) && it.date.isBefore(endExclusive) }
            // Relevé écarté si la journée porte une étiquette qui fausse la température (fièvre, nuit courte, alcool…).
            .filter { log -> log.tags.none { it.disturbsTemperature } }
            .mapNotNull { log -> log.basalTemperature?.takeIf { it in CycleConfig.TEMP_MIN..CycleConfig.TEMP_MAX }?.let { log.date to it } }
            .sortedBy { it.first }
        val earliestOvulation = cycleStart.plusDays(CycleConfig.MIN_OVULATION_DAY_OFFSET)
        for (i in 6 until readings.size - 2) {
            val coverline = readings.subList(i - 6, i).maxOf { it.second }
            val high = readings.subList(i, i + 3)
            val rises = high.all { it.second > coverline } && high[2].second >= coverline + 0.2f - 0.001f
            val close = daysBetween(high[0].first, high[2].first) <= 4
            if (rises && close) {
                val shift = ThermalShift(high[0].first, coverline)
                if (!shift.ovulationDay.isBefore(earliestOvulation)) return shift
            }
        }
        return null
    }

    /**
     * Phase lutéale mesurée sur les derniers cycles complets où une montée est détectée :
     * jours entre l'ovulation estimée par la montée et les règles suivantes. Médiane si au moins
     * [CycleConfig.MIN_CYCLES_FOR_PERSONAL_LUTEAL] cycles, sinon [CycleConfig.LUTEAL_DAYS].
     */
    fun personalLuteal(logs: List<DayLog>, cycles: List<Cycle>): LutealEstimate {
        val observed = cycles
            .filter { it.isPlausible }
            .mapNotNull { cycle ->
                detect(logs, cycle.start, cycle.nextStart)?.let { daysBetween(it.ovulationDay, cycle.nextStart) }
            }
            .filter { it in CycleConfig.LUTEAL_PLAUSIBLE }
            .takeLast(CycleConfig.CYCLES_FOR_PREDICTION)
        return if (observed.size >= CycleConfig.MIN_CYCLES_FOR_PERSONAL_LUTEAL) {
            LutealEstimate(median(observed), observed.size)
        } else {
            LutealEstimate(CycleConfig.LUTEAL_DAYS, observed.size)
        }
    }
}
