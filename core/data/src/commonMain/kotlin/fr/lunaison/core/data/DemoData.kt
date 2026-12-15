package fr.lunaison.core.data

import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.Baseline
import fr.lunaison.core.model.CervicalMucus
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.IntimacyKind
import fr.lunaison.core.model.Libido
import fr.lunaison.core.model.MedicationKind
import fr.lunaison.core.model.Mood
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.plusDays
import fr.lunaison.core.model.tr
import kotlinx.datetime.LocalDate

/**
 * Jeu de données fictives complet pour explorer toute l'application en mémoire (estimations, analyse,
 * graphiques, bilan PDF, saisie, partage).
 *
 * Ses durées de cycle (5 cycles terminés) restent volontairement distinctes de [DecoyData] (4 cycles)
 * afin qu'une démonstration publique ne puisse jamais être rapprochée d'un code PIN leurre.
 */
object DemoData {
    internal val DEMO_HISTORY = SyntheticHistory(
        cycleLengths = listOf(28, 29, 27, 30, 28),
        daysSinceLastPeriod = 14,
    )

    private const val PERIOD_DAYS = 5
    private val periodFlows = listOf(Flow.MEDIUM, Flow.HEAVY, Flow.MEDIUM, Flow.LIGHT, Flow.LIGHT)
    private val sampleWeights = listOf(61.4f, 61.1f, 61.5f, 61.2f, 61.0f, 61.3f)

    internal fun periodStarts(today: LocalDate): List<LocalDate> =
        DecoyData.periodStarts(today, DEMO_HISTORY)

    fun logs(today: LocalDate): List<DayLog> {
        val starts = periodStarts(today)
        val byDate = mutableMapOf<LocalDate, DayLog>()

        fun merge(date: LocalDate, transform: (DayLog) -> DayLog) {
            if (date > today) return
            val current = byDate[date] ?: DayLog(date = date)
            byDate[date] = transform(current)
        }

        starts.forEachIndexed { cycleIndex, start ->
            val nextStart = starts.getOrNull(cycleIndex + 1)
            // Règles + douleurs + traitements ponctuels
            for (day in 0 until PERIOD_DAYS) {
                val date = start.plusDays(day)
                val pain = when (day) {
                    0 -> if (cycleIndex % 2 == 0) Pain.MODERATE else Pain.MILD
                    1 -> if (cycleIndex >= 2) Pain.MODERATE else Pain.MILD
                    2 -> Pain.MILD
                    else -> null
                }
                val symptoms = when (day) {
                    0, 1 -> setOf(Symptom.CRAMPS, Symptom.FATIGUE)
                    2 -> setOf(Symptom.BACK_PAIN)
                    else -> emptySet()
                }
                val meds = if (day == 1 && cycleIndex % 2 == 1) {
                    setOf(MedicationKind.PAINKILLER)
                } else if (day == 0 && cycleIndex == 4) {
                    setOf(MedicationKind.ANTI_INFLAMMATORY)
                } else {
                    emptySet()
                }
                merge(date) {
                    it.copy(
                        flow = periodFlows[day],
                        pain = pain,
                        symptoms = it.symptoms + symptoms,
                        medicationTaken = meds.isNotEmpty(),
                        medications = it.medications + meds,
                    )
                }
            }
            if (cycleIndex == 3) {
                merge(start.plusDays(PERIOD_DAYS)) { it.copy(flow = Flow.SPOTTING) }
            }

            // Poids du cycle
            merge(start.plusDays(6)) { it.copy(weight = sampleWeights[cycleIndex]) }

            // Phase folliculaire et signes d'ovulation sur les 3 derniers cycles
            if (cycleIndex >= starts.size - 3) {
                merge(start.plusDays(9)) {
                    it.copy(
                        moods = it.moods + setOf(Mood.CALM, Mood.ENERGETIC),
                        mucus = CervicalMucus.CREAMY,
                        basalTemperature = 36.35f,
                    )
                }
                merge(start.plusDays(11)) {
                    it.copy(
                        moods = it.moods + Mood.HAPPY,
                        mucus = CervicalMucus.EGG_WHITE,
                        basalTemperature = 36.30f,
                        libido = Libido.HIGH,
                        intimacy = setOf(IntimacyKind.PROTECTED),
                    )
                }
                merge(start.plusDays(13)) {
                    it.copy(
                        mucus = CervicalMucus.EGG_WHITE,
                        basalTemperature = 36.45f,
                        moods = it.moods + Mood.MOTIVATED,
                    )
                }
            }

            // Phase lutéale + syndrome prémenstruel sur les cycles terminés
            if (nextStart != null) {
                if (cycleIndex >= starts.size - 3) {
                    merge(start.plusDays(16)) {
                        it.copy(
                            mucus = CervicalMucus.DRY,
                            basalTemperature = 36.75f,
                            intimacy = setOf(IntimacyKind.NON_PENETRATIVE),
                            libido = Libido.NORMAL,
                        )
                    }
                    merge(start.plusDays(19)) {
                        it.copy(basalTemperature = 36.80f)
                    }
                }
                merge(nextStart.minusDays(3)) {
                    it.copy(
                        symptoms = it.symptoms + setOf(Symptom.BLOATING, Symptom.BREAST_TENDERNESS),
                        moods = it.moods + Mood.SENSITIVE,
                    )
                }
                merge(nextStart.minusDays(2)) {
                    it.copy(
                        symptoms = it.symptoms + setOf(Symptom.HEADACHE, Symptom.FATIGUE),
                        moods = it.moods + Mood.LOW_ENERGY,
                    )
                }
            }
        }

        // Quelques notes courtes sur des journées récentes
        merge(today.minusDays(14)) {
            it.copy(
                note = tr(
                    "Début des règles, bouillotte le soir.",
                    "Period started, hot water bottle in the evening.",
                    pl = "Początek okresu, termofor wieczorem.",
                    uk = "Початок менструації, грілка ввечері.",
                    es = "Inicio de la regla, bolsa de agua caliente por la noche.",
                    de = "Beginn der Periode, abends Wärmflasche.",
                ),
            )
        }
        merge(today.minusDays(3)) {
            it.copy(
                note = tr(
                    "Bonne énergie aujourd'hui.",
                    "Good energy today.",
                    pl = "Dobra energia dzisiaj.",
                    uk = "Хороша енергія сьогодні.",
                    es = "Buena energía hoy.",
                    de = "Heute viel Energie.",
                ),
            )
        }

        return byDate.values.filterNot { it.isEmpty }.sortedBy { it.date }
    }

    fun settings(today: LocalDate, global: AppSettings): AppSettings = AppSettings(
        onboarded = true,
        baseline = Baseline(
            ageGroup = AgeGroup.ADULT,
            lastPeriodStart = periodStarts(today).last(),
            usualCycleLength = 28,
            usualPeriodLength = PERIOD_DAYS,
        ),
        showFertility = true,
        trackOvulationSigns = true,
        themePalette = global.themePalette,
        myShareName = "Camille",
    )

    suspend fun seed(repository: LunaisonRepository, today: LocalDate, global: AppSettings) {
        logs(today).forEach { repository.save(it) }
        repository.updateSettings { settings(today, global) }
    }
}
