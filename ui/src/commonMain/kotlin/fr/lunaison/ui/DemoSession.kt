package fr.lunaison.ui

import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.data.DecoyData
import fr.lunaison.core.data.SyntheticHistory
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.LogSection
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.tr
import kotlinx.datetime.LocalDate

internal enum class DemoScenario {
    REGULAR, IRREGULAR, SYMPTOMS;

    val label: String get() = when (this) {
        REGULAR -> tr("Cycles réguliers", "Regular cycles", pl = "Regularne cykle", uk = "Регулярні цикли", es = "Ciclos regulares", de = "Regelmäßige Zyklen")
        IRREGULAR -> tr("Cycles irréguliers", "Irregular cycles", pl = "Nieregularne cykle", uk = "Нерегулярні цикли", es = "Ciclos irregulares", de = "Unregelmäßige Zyklen")
        SYMPTOMS -> tr("Suivi des symptômes", "Symptom tracking", pl = "Śledzenie objawów", uk = "Відстеження симптомів", es = "Seguimiento de síntomas", de = "Symptome erfassen")
    }
}

/** Une session éphémère créée à partir d'une date et d'un scénario fictif. */
internal class DemoSession private constructor(
    private val today: LocalDate,
    private val scenario: DemoScenario,
    private val logs: Map<LocalDate, DayLog>,
    private val logSectionChoices: Map<LogSection, Boolean> = emptyMap(),
) {
    fun save(log: DayLog): DemoSession {
        val updated = if (log.isEmpty) logs - log.date else logs + (log.date to log)
        return DemoSession(today, scenario, updated, logSectionChoices)
    }

    fun updateLogSections(transform: (AppSettings) -> AppSettings): DemoSession =
        DemoSession(today, scenario, logs, transform(settings()).logSectionChoices)

    fun appState(): AppState = AppState.compute(logs.values.sortedBy { it.date }, settings(), today)

    private fun settings(): AppSettings = AppSettings(
        onboarded = true,
        irregularCyclesMode = scenario == DemoScenario.IRREGULAR,
        logSectionChoices = logSectionChoices,
    )

    companion object {
        /**
         * Formes propres à la démonstration. Elles ne reprennent jamais celle du leurre, qui dépend du code leurre
         * de chaque appareil : avoir vu la démonstration ne permet pas de reconnaître un leurre.
         */
        internal val REGULAR_HISTORY = SyntheticHistory(listOf(27, 31, 26, 30), daysSinceLastPeriod = 18)
        internal val IRREGULAR_HISTORY = SyntheticHistory(listOf(25, 39, 27, 38), daysSinceLastPeriod = 9)

        fun create(today: LocalDate, scenario: DemoScenario): DemoSession {
            val logs = when (scenario) {
                DemoScenario.REGULAR -> DecoyData.logs(today, REGULAR_HISTORY)
                DemoScenario.IRREGULAR -> DecoyData.logs(today, IRREGULAR_HISTORY)
                DemoScenario.SYMPTOMS -> DecoyData.logs(today, REGULAR_HISTORY).mapIndexed { index, log ->
                    when (index % 5) {
                        0 -> log.copy(pain = Pain.MODERATE, symptoms = setOf(Symptom.CRAMPS))
                        1 -> log.copy(symptoms = setOf(Symptom.HEADACHE))
                        else -> log
                    }
                }
            }
            return DemoSession(today, scenario, logs.associateBy { it.date })
        }
    }
}
