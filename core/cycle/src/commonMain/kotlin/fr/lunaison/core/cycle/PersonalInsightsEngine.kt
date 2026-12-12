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

data class PersonalInsights(
    val start: LocalDate,
    val calendarDays: Int,
    val loggedDays: Int,
    val painEntries: Int,
    val disruptivePainDays: Int,
    val symptoms: Map<Symptom, Int>,
    val ratings: Map<Wellbeing, List<Int>>,
    val moods: Map<Mood, Int>,
)

/** Fenêtre glissante terminée aujourd'hui. Zéro mois désigne tout l'historique. */
object PersonalInsightsEngine {
    fun analyze(logs: List<DayLog>, today: LocalDate, months: Int): PersonalInsights {
        require(months in listOf(0, 3, 6, 12))
        val history = logs.filter { !it.isEmpty && it.date <= today }.associateBy { it.date }
        val start = if (months == 0) history.keys.minOrNull() ?: today else today.minusMonths(months.toLong()).plusDays(1)
        val days = history.values.filter { it.date >= start }
        return PersonalInsights(
            start = start,
            calendarDays = start.daysTo(today) + 1,
            loggedDays = days.size,
            painEntries = days.count { it.pain != null },
            disruptivePainDays = days.count { it.pain == Pain.MODERATE || it.pain == Pain.SEVERE },
            symptoms = days.flatMap { it.symptoms }.groupingBy { it }.eachCount(),
            ratings = Wellbeing.entries.associateWith { metric ->
                days.mapNotNull { it.wellbeing[metric] }
            }.filterValues { it.isNotEmpty() },
            moods = days.flatMap { it.moods }.groupingBy { it }.eachCount(),
        )
    }
}
