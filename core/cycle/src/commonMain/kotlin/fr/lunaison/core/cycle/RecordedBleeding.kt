package fr.lunaison.core.cycle

import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.minusMonths
import kotlinx.datetime.LocalDate

data class RecordedPeriod(val start: LocalDate, val intervalSincePreviousStart: Int?, val bleedingDays: Int, val heavyDays: Int)

/** Observations sur six mois. Un intervalle entre deux débuts saisis peut inclure des règles non notées. */
data class RecordedBleeding(
    val from: LocalDate,
    val to: LocalDate,
    val periods: List<RecordedPeriod>,
    val loggedDays: Int,
    val spottingDays: Int,
    val bothersomePainDays: Int,
) {
    /** Intervalles et durées du journal rapportés aux repères cliniques de l'âge, null sans intervalle noté. */
    fun markers(ageGroup: AgeGroup): CycleMarkers? = CycleMarkers.of(
        intervals = periods.mapNotNull { it.intervalSincePreviousStart },
        bleedingDays = periods.map { it.bleedingDays },
        ageGroup = ageGroup,
    )

    companion object {
        fun summarize(logs: List<DayLog>, today: LocalDate): RecordedBleeding {
            val from = today.minusMonths(6)
            val throughToday = logs.filter { it.date <= today }
            val entries = throughToday.filter { it.date >= from && !it.isEmpty }
            // Détecter avant de couper la période pour ne pas inventer un début de règles à la limite du bilan.
            val periods = PeriodDetector.detect(throughToday).periods.filter { it.start >= from }
            val recorded = periods.mapIndexed { index, period ->
                RecordedPeriod(
                    start = period.start,
                    intervalSincePreviousStart = periods.getOrNull(index - 1)?.let { daysBetween(it.start, period.start) },
                    bleedingDays = period.days.count { it.flow?.isBleeding == true },
                    heavyDays = period.heavyDays,
                )
            }
            return RecordedBleeding(
                from = from,
                to = today,
                periods = recorded,
                loggedDays = entries.count(),
                spottingDays = entries.count { it.flow == Flow.SPOTTING },
                bothersomePainDays = entries.count { it.pain == Pain.MODERATE || it.pain == Pain.SEVERE },
            )
        }
    }
}
