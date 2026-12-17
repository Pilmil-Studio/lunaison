package fr.lunaison.core.cycle

import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Wellbeing
import fr.lunaison.core.model.Mood
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.daysTo
import fr.lunaison.core.model.minusMonths
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate

data class PainCount(val disruptive: Int, val rated: Int)

data class PersonalInsights(
    val start: LocalDate,
    val calendarDays: Int,
    val loggedDays: Int,
    val monthlyPain: Map<LocalDate, PainCount>,
    val recurringPain: PainCount?,
    val painEntries: Int,
    val disruptivePainDays: Int,
    val symptoms: Map<Symptom, Int>,
    val ratings: Map<Wellbeing, List<Int>>,
    val moods: Map<Mood, Int>,
)

/** Fenêtre glissante terminée aujourd'hui. Zéro mois désigne tout l'historique. */
object PersonalInsightsEngine {
    private fun disruptive(day: DayLog) = day.pain == Pain.MODERATE || day.pain == Pain.SEVERE

    fun analyze(logs: List<DayLog>, today: LocalDate, months: Int, cycles: List<Cycle> = emptyList()): PersonalInsights {
        require(months in listOf(0, 3, 6, 12))
        val history = logs.filter { !it.isEmpty && it.date <= today }.associateBy { it.date }
        val start = if (months == 0) history.keys.minOrNull() ?: today else today.minusMonths(months.toLong()).plusDays(1)
        val days = history.values.filter { it.date >= start }
        val rated = days.filter { it.pain != null }.sortedBy { it.date }
        val byMonth = rated.groupBy { LocalDate(it.date.year, it.date.monthNumber, 1) }
        val recent = cycles.filter { it.start >= start && it.nextStart <= today }.takeLast(6)
            .takeLastWhile { it.isPlausible }
        val observations = recent.mapNotNull { cycle ->
            val entries = rated.filter { it.date >= cycle.start && it.date < cycle.nextStart }
            entries.takeIf { it.isNotEmpty() }?.any(::disruptive)
        }
        val recurring = observations.count { it }
        return PersonalInsights(
            start = start,
            calendarDays = start.daysTo(today) + 1,
            loggedDays = days.size,
            monthlyPain = byMonth.mapValues { (_, entries) -> PainCount(entries.count(::disruptive), entries.size) },
            recurringPain = if (observations.size >= 3 && recurring >= 2) PainCount(recurring, observations.size) else null,
            painEntries = rated.size,
            disruptivePainDays = rated.count(::disruptive),
            symptoms = days.flatMap { it.symptoms }.groupingBy { it }.eachCount(),
            ratings = Wellbeing.entries.associateWith { metric ->
                days.mapNotNull { it.wellbeing[metric] }
            }.filterValues { it.isNotEmpty() },
            moods = days.flatMap { it.moods }.groupingBy { it }.eachCount(),
        )
    }
}
