package fr.lunaison.ui

import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.data.DecoyData
import fr.lunaison.core.data.SyntheticHistory
import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.Baseline
import fr.lunaison.core.model.DayLog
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

/** Le jeu de données de départ d'un scénario. */
internal class DemoSession private constructor(val logs: List<DayLog>, val settings: AppSettings) {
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
            val settings = AppSettings(
                baseline = Baseline(AgeGroup.ADULT),
                onboarded = true,
                irregularCyclesMode = scenario == DemoScenario.IRREGULAR,
            )
            return DemoSession(logs, settings)
        }
    }
}
