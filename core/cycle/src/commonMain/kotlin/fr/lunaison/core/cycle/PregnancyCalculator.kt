package fr.lunaison.core.cycle

import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

/**
 * État calculé d'une grossesse à partir de la date des dernières règles (DDR).
 * Repères cliniques standards (CNGOF / HAS) : terme théorique à 40 SA (280 jours).
 */
data class PregnancyStatus(
    val weeksSA: Int,
    val daysSA: Int,
    val weeksSG: Int,
    val trimester: Int,
    val estimatedDueDate: LocalDate,
    val daysUntilDue: Int,
)

object PregnancyCalculator {
    const val GESTATION_DAYS = 280L
    const val MAX_TRACKED_DAYS = 300L

    fun calculate(lmpDate: LocalDate, today: LocalDate): PregnancyStatus? {
        val elapsed = lmpDate.daysUntil(today).toLong()
        if (elapsed < 0 || elapsed > MAX_TRACKED_DAYS) return null

        val weeksSA = (elapsed / 7).toInt()
        val daysSA = (elapsed % 7).toInt()
        val weeksSG = (weeksSA - 2).coerceAtLeast(0)
        val trimester = when {
            weeksSA < 15 -> 1
            weeksSA < 29 -> 2
            else -> 3
        }
        val dueDate = lmpDate.plusDays(GESTATION_DAYS)
        val daysUntilDue = today.daysUntil(dueDate).coerceAtLeast(0)

        return PregnancyStatus(
            weeksSA = weeksSA,
            daysSA = daysSA,
            weeksSG = weeksSG,
            trimester = trimester,
            estimatedDueDate = dueDate,
            daysUntilDue = daysUntilDue,
        )
    }

    fun lmpFromDueDate(dueDate: LocalDate): LocalDate = dueDate.minusDays(GESTATION_DAYS)
}
