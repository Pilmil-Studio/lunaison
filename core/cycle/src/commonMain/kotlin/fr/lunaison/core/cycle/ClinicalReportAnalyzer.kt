package fr.lunaison.core.cycle

import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.DayTag
import fr.lunaison.core.model.Mood
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.PainDetailGroup
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate

/**
 * Taux de complétude explicite du journal sur la fenêtre d'analyse.
 * Permet de lutter contre le biais de données manquantes : un jour non saisi n'est pas un jour sans symptôme.
 */
data class JournalCompleteness(
    val windowDays: Int,
    val loggedDays: Int,
    val bleedingDays: Int,
    val painLoggedDays: Int,
    val moodOrSymptomLoggedDays: Int,
) {
    val coveragePercent: Int
        get() = if (windowDays <= 0) 0 else ((loggedDays * 100) / windowDays).coerceIn(0, 100)
}

/** Synthèse structurée du retentissement fonctionnel de la douleur (ACOG 760, ESHRE 2022). */
data class FunctionalPainImpact(
    val impactedDays: Int,
    val severePainDays: Int,
    val impactTagCounts: List<Pair<DayTag, Int>>,
) {
    val hasImpact: Boolean get() = impactedDays > 0 || impactTagCounts.isNotEmpty()
}

/** Comparaison prospective d'un cycle complet : fenêtre prémenstruelle (J-7..J-1) vs folliculaire (J+4..J+10). */
data class PremenstrualCycleComparison(
    val cycleStart: LocalDate,
    val nextPeriodStart: LocalDate,
    val premenstrualLoggedDays: Int,
    val premenstrualAffectedDays: Int,
    val follicularLoggedDays: Int,
    val follicularAffectedDays: Int,
    val hasLutealContrast: Boolean,
)

/**
 * Synthèse prospective prémenstruelle sur au moins 2 cycles complets (repère inspiré du DSM-5 / C-PASS).
 * Strictement descriptive : ne pose jamais de diagnostic de SPM ou de TDPM.
 */
data class ProspectivePremenstrualSummary(
    val evaluatedCycles: Int,
    val cyclesWithLutealContrast: Int,
    val totalPremenstrualLoggedDays: Int,
    val totalPremenstrualAffectedDays: Int,
    val totalFollicularLoggedDays: Int,
    val totalFollicularAffectedDays: Int,
    val recurringMoods: List<Pair<Mood, Int>>,
    val recurringSymptoms: List<Pair<Symptom, Int>>,
    val meetsTwoCyclePattern: Boolean,
    val comparisons: List<PremenstrualCycleComparison> = emptyList(),
)

/**
 * Analyseurs PGHD (données générées par la patiente) destinés au bilan de consultation.
 * Calculs 100 % locaux, descriptifs et sans diagnostic.
 */
object ClinicalReportAnalyzer {
    const val MIN_LOGGED_DAYS_PER_WINDOW = 2
    const val MIN_CYCLES_FOR_PATTERN = 2
    const val MAX_EVALUATED_CYCLES = 6
    private const val PREMENSTRUAL_DAYS_BEFORE_PERIOD = 7
    private const val FOLLICULAR_START_OFFSET = 4
    private const val FOLLICULAR_END_OFFSET = 10
    private const val MIN_PREMENSTRUAL_RATE = 0.30
    private const val MIN_RATE_DIFFERENCE = 0.25
    private const val MIN_RELATIVE_RATIO = 2.0

    val affectiveMoods: Set<Mood> = setOf(
        Mood.SAD,
        Mood.ANXIOUS,
        Mood.IRRITABLE,
        Mood.SENSITIVE,
        Mood.STRESSED,
        Mood.LOW_ENERGY,
    )

    val premenstrualSymptoms: Set<Symptom> = setOf(
        Symptom.FATIGUE,
        Symptom.SLEEP,
        Symptom.BREAST_TENDERNESS,
        Symptom.BLOATING,
        Symptom.HEADACHE,
    )

    fun completeness(logs: List<DayLog>, today: LocalDate, windowDays: Int): JournalCompleteness {
        if (windowDays <= 0) {
            return JournalCompleteness(0, 0, 0, 0, 0)
        }
        val start = today.minusDays(windowDays - 1)
        val inWindow = logs.filter { it.date in start..today }.distinctBy { it.date }
        return JournalCompleteness(
            windowDays = windowDays,
            loggedDays = inWindow.count { !it.isEmpty },
            bleedingDays = inWindow.count { it.flow?.isBleeding == true },
            painLoggedDays = inWindow.count { it.pain != null && it.pain != Pain.NONE },
            moodOrSymptomLoggedDays = inWindow.count { it.moods.isNotEmpty() || it.symptoms.isNotEmpty() },
        )
    }

    fun functionalPainImpact(logs: List<DayLog>): FunctionalPainImpact {
        val byDate = logs.distinctBy { it.date }
        val tagCounts = mutableMapOf<DayTag, Int>()
        var impactedDays = 0
        var severePainDays = 0
        for (log in byDate) {
            val impacts = log.tags.filter { it.painGroup == PainDetailGroup.IMPACT && it != DayTag.IMPACT_NONE }
            val isSevere = log.pain == Pain.SEVERE
            if (isSevere) severePainDays++
            if (isSevere || impacts.isNotEmpty()) impactedDays++
            impacts.forEach { tag -> tagCounts[tag] = (tagCounts[tag] ?: 0) + 1 }
        }
        val sortedTags = tagCounts.entries
            .sortedWith(compareByDescending<Map.Entry<DayTag, Int>> { it.value }.thenBy { it.key.ordinal })
            .map { it.key to it.value }
        return FunctionalPainImpact(
            impactedDays = impactedDays,
            severePainDays = severePainDays,
            impactTagCounts = sortedTags,
        )
    }

    fun prospectivePremenstrual(logs: List<DayLog>, today: LocalDate): ProspectivePremenstrualSummary {
        val past = logs.filter { it.date <= today }
        val byDate = past.associateBy { it.date }
        val periods = PeriodDetector.detect(past).periods
        val cycles = periods.zipWithNext { current, next ->
            current.start to next.start
        }.filter { (start, nextStart) ->
            daysBetween(start, nextStart) in CycleConfig.MIN_PLAUSIBLE_CYCLE..CycleConfig.MAX_PLAUSIBLE_CYCLE
        }.takeLast(MAX_EVALUATED_CYCLES)

        val comparisons = mutableListOf<PremenstrualCycleComparison>()
        val moodCycleCounts = mutableMapOf<Mood, Int>()
        val symptomCycleCounts = mutableMapOf<Symptom, Int>()

        for ((start, nextStart) in cycles) {
            val preStart = nextStart.minusDays(PREMENSTRUAL_DAYS_BEFORE_PERIOD)
            val preEnd = nextStart.minusDays(1)
            val follStart = start.plusDays(FOLLICULAR_START_OFFSET)
            val follEnd = minOf(start.plusDays(FOLLICULAR_END_OFFSET), nextStart.minusDays(PREMENSTRUAL_DAYS_BEFORE_PERIOD + 1))
            if (follEnd < follStart) continue

            val preLogs = logsInRange(byDate, preStart, preEnd).filter(::hasObservation)
            val follLogs = logsInRange(byDate, follStart, follEnd).filter(::hasObservation)
            if (preLogs.size < MIN_LOGGED_DAYS_PER_WINDOW || follLogs.size < MIN_LOGGED_DAYS_PER_WINDOW) continue

            val preAffected = preLogs.count(::isPremenstruallyAffected)
            val preAffectiveMoodDays = preLogs.count { log -> log.moods.any { it in affectiveMoods } }
            val follAffected = follLogs.count(::isPremenstruallyAffected)
            val preRate = preAffected.toDouble() / preLogs.size
            val follRate = follAffected.toDouble() / follLogs.size
            val hasContrast = preAffectiveMoodDays >= 1 && preRate >= MIN_PREMENSTRUAL_RATE && (
                (follRate == 0.0 && preAffected >= 2) ||
                    (preRate >= follRate * MIN_RELATIVE_RATIO && preRate - follRate >= MIN_RATE_DIFFERENCE)
                )

            comparisons += PremenstrualCycleComparison(
                cycleStart = start,
                nextPeriodStart = nextStart,
                premenstrualLoggedDays = preLogs.size,
                premenstrualAffectedDays = preAffected,
                follicularLoggedDays = follLogs.size,
                follicularAffectedDays = follAffected,
                hasLutealContrast = hasContrast,
            )

            preLogs.flatMap { it.moods }.filter { it in affectiveMoods }.toSet().forEach { mood ->
                moodCycleCounts[mood] = (moodCycleCounts[mood] ?: 0) + 1
            }
            preLogs.flatMap { it.symptoms }.filter { it in premenstrualSymptoms }.toSet().forEach { symptom ->
                symptomCycleCounts[symptom] = (symptomCycleCounts[symptom] ?: 0) + 1
            }
        }

        val evaluated = comparisons.size
        val contrastCycles = comparisons.count { it.hasLutealContrast }
        val recurringMoods = moodCycleCounts.entries
            .filter { it.value >= MIN_CYCLES_FOR_PATTERN }
            .sortedWith(compareByDescending<Map.Entry<Mood, Int>> { it.value }.thenBy { it.key.ordinal })
            .take(5)
            .map { it.key to it.value }
        val recurringSymptoms = symptomCycleCounts.entries
            .filter { it.value >= MIN_CYCLES_FOR_PATTERN }
            .sortedWith(compareByDescending<Map.Entry<Symptom, Int>> { it.value }.thenBy { it.key.ordinal })
            .take(5)
            .map { it.key to it.value }

        return ProspectivePremenstrualSummary(
            evaluatedCycles = evaluated,
            cyclesWithLutealContrast = contrastCycles,
            totalPremenstrualLoggedDays = comparisons.sumOf { it.premenstrualLoggedDays },
            totalPremenstrualAffectedDays = comparisons.sumOf { it.premenstrualAffectedDays },
            totalFollicularLoggedDays = comparisons.sumOf { it.follicularLoggedDays },
            totalFollicularAffectedDays = comparisons.sumOf { it.follicularAffectedDays },
            recurringMoods = recurringMoods,
            recurringSymptoms = recurringSymptoms,
            meetsTwoCyclePattern = evaluated >= MIN_CYCLES_FOR_PATTERN && contrastCycles >= MIN_CYCLES_FOR_PATTERN,
            comparisons = comparisons,
        )
    }

    private fun logsInRange(byDate: Map<LocalDate, DayLog>, start: LocalDate, end: LocalDate): List<DayLog> {
        val result = mutableListOf<DayLog>()
        var cursor = start
        while (cursor <= end) {
            byDate[cursor]?.let(result::add)
            cursor = cursor.plusDays(1)
        }
        return result
    }

    private fun hasObservation(log: DayLog): Boolean =
        log.moods.isNotEmpty() || log.symptoms.isNotEmpty()

    private fun isPremenstruallyAffected(log: DayLog): Boolean =
        log.moods.any { it in affectiveMoods } || log.symptoms.any { it in premenstrualSymptoms }
}
