package fr.lunaison.core.model

import kotlinx.datetime.LocalDate

/** Synthetic history only. No repository, profile, clock or platform side effects. */
object DemoHistory {
    fun create(today: LocalDate): List<DayLog> =
        listOf(68, 40, 12).flatMap { offset ->
            (0..4).map { day ->
                DayLog(
                    date = today.minusDays(offset - day),
                    flow = when (day) {
                        0, 3, 4 -> Flow.LIGHT
                        else -> Flow.MEDIUM
                    },
                    pain = if (day == 1) Pain.MODERATE else Pain.NONE,
                )
            }
        }
}
