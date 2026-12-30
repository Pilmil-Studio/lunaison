package fr.lunaison.core.cycle

import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Symptom
import kotlinx.datetime.LocalDate
import kotlin.math.abs

/** Tendance descriptive des durées de cycle (jamais un diagnostic). */
enum class CycleTrendDirection {
    INSUFFICIENT_DATA,
    STABLE,
    LENGTHENING,
    SHORTENING,
    VARIABLE,
}

/**
 * Synthèse descriptive de la variabilité sur 6 ou 12 cycles complets (repère utile notamment en
 * périménopause ou avec des cycles irréguliers, sans diagnostic médical).
 */
data class CycleVariabilitySummary(
    val windowSize: Int,
    val lengths: List<Int>,
    val starts: List<LocalDate>,
    val usualRange: IntRange,
    val minLength: Int,
    val maxLength: Int,
    val medianLength: Int,
    val span: Int,
    val meanAbsoluteDiff: Double,
    val consecutiveShifts7Plus: Int,
    val shortCycleCount: Int,
    val longCycleCount: Int,
    val trendDirection: CycleTrendDirection,
    val vasomotorDaysCount: Int,
    val underReferenceSample: Boolean,
    val amenorrhea60PlusCount: Int = 0,
    val ongoingGapDays: Int? = null,
    val longestObservedInterval: Int = maxLength,
    val ageGroup: AgeGroup = AgeGroup.ADULT,
    val distinctShift7Episodes: Int = 0,
) {
    val cycleCount: Int get() = lengths.size
    /** Repère descriptif STRAW+10 stade -2 (adultes uniquement) : au moins 2 épisodes distincts d'écart >= 7 jours. */
    val hasStrawEarlyMarker: Boolean get() = ageGroup == AgeGroup.ADULT && distinctShift7Episodes >= 2
    /** Repère descriptif STRAW+10 stade -1 (adultes uniquement) : intervalle >= 60 jours sans règles notées (jamais un diagnostic). */
    val hasStrawLateMarker: Boolean get() = ageGroup == AgeGroup.ADULT && (amenorrhea60PlusCount >= 1 || (ongoingGapDays != null && ongoingGapDays >= 60))
}

object CycleVariabilityAnalyzer {
    const val MIN_CYCLES_TO_SHOW = 3
    const val RECOMMENDED_MIN_WINDOW = 6
    const val DEFAULT_WINDOW = 6
    const val EXTENDED_WINDOW = 12
    const val STRAW_LATE_GAP_DAYS = 60
    private const val MAX_OBSERVED_GAP_DAYS = 365

    private val vasomotorSymptoms = setOf(
        Symptom.HOT_FLASHES,
        Symptom.NIGHT_SWEATS,
        Symptom.SLEEP,
        Symptom.BRAIN_FOG,
    )

    fun analyze(
        logs: List<DayLog>,
        ageGroup: AgeGroup,
        today: LocalDate,
        windowSize: Int = DEFAULT_WINDOW,
    ): CycleVariabilitySummary? {
        val past = logs.filter { it.date <= today }
        val periods = PeriodDetector.detect(past).periods
        val allPairs = periods.zipWithNext { current, next ->
            current.start to daysBetween(current.start, next.start)
        }
        val rawIntervals = allPairs.map { it.second }.filter { it in CycleConfig.MIN_PLAUSIBLE_CYCLE..MAX_OBSERVED_GAP_DAYS }
        val cycles = allPairs.filter { (_, len) -> len in CycleConfig.MIN_PLAUSIBLE_CYCLE..CycleConfig.MAX_PLAUSIBLE_CYCLE }

        if (cycles.size < MIN_CYCLES_TO_SHOW) return null

        val clampedWindow = if (windowSize >= EXTENDED_WINDOW) EXTENDED_WINDOW else RECOMMENDED_MIN_WINDOW
        val selected = cycles.takeLast(clampedWindow)
        val lengths = selected.map { it.second }
        val starts = selected.map { it.first }
        val range = CycleConfig.normalCycleRange(ageGroup)

        val minLen = lengths.min()
        val maxLen = lengths.max()
        val span = maxLen - minLen

        // Écarts calculés uniquement entre débuts réellement consécutifs et plausibles (pas à travers un trou de saisie).
        val recentPairs = allPairs.takeLast(clampedWindow)
        val consecutiveRuns = buildList<List<Int>> {
            val current = mutableListOf<Int>()
            for ((_, len) in recentPairs) {
                if (len in CycleConfig.MIN_PLAUSIBLE_CYCLE..CycleConfig.MAX_PLAUSIBLE_CYCLE) {
                    current += len
                } else if (current.isNotEmpty()) {
                    add(current.toList())
                    current.clear()
                }
            }
            if (current.isNotEmpty()) add(current.toList())
        }
        val consecutiveDiffs = consecutiveRuns.flatMap { run -> run.zipWithNext { a, b -> abs(b - a) } }
        val mad = if (consecutiveDiffs.isEmpty()) 0.0 else consecutiveDiffs.average()
        val shifts7 = consecutiveDiffs.count { it >= 7 }
        val distinctEpisodes = countDistinctShiftEpisodes(consecutiveRuns)

        val recentRawIntervals = rawIntervals.takeLast(clampedWindow)
        val amenorrhea60 = recentRawIntervals.count { it >= STRAW_LATE_GAP_DAYS }
        val ongoingGap = periods.lastOrNull()
            ?.let { daysBetween(it.start, today) }
            ?.takeIf { it in STRAW_LATE_GAP_DAYS..MAX_OBSERVED_GAP_DAYS }
        val longestObserved = maxOf(
            maxLen,
            recentRawIntervals.maxOrNull() ?: 0,
            ongoingGap ?: 0,
        )

        val firstStart = starts.first()
        val vasomotorDays = past.count { log ->
            log.date >= firstStart && log.symptoms.any { it in vasomotorSymptoms }
        }

        return CycleVariabilitySummary(
            windowSize = clampedWindow,
            lengths = lengths,
            starts = starts,
            usualRange = range,
            minLength = minLen,
            maxLength = maxLen,
            medianLength = median(lengths),
            span = span,
            meanAbsoluteDiff = mad,
            consecutiveShifts7Plus = shifts7,
            shortCycleCount = lengths.count { it < range.first },
            longCycleCount = lengths.count { it > range.last },
            trendDirection = computeTrend(lengths, shifts7),
            vasomotorDaysCount = vasomotorDays,
            underReferenceSample = lengths.size < RECOMMENDED_MIN_WINDOW,
            amenorrhea60PlusCount = amenorrhea60,
            ongoingGapDays = ongoingGap,
            longestObservedInterval = longestObserved,
            ageGroup = ageGroup,
            distinctShift7Episodes = distinctEpisodes,
        )
    }

    /** Un unique cycle atypique isolé (ex. 28, 36, 28) crée deux écarts opposés mais compte pour 1 seul épisode. */
    private fun countDistinctShiftEpisodes(runs: List<List<Int>>): Int {
        var episodes = 0
        for (run in runs) {
            var i = 1
            while (i < run.size) {
                val prev = run[i - 1]
                val cur = run[i]
                if (abs(cur - prev) >= 7) {
                    episodes++
                    if (i + 1 < run.size && abs(run[i + 1] - prev) < 7 && abs(run[i + 1] - cur) >= 7) {
                        i += 2
                        continue
                    }
                }
                i++
            }
        }
        return episodes
    }

    private fun computeTrend(lengths: List<Int>, shifts7: Int): CycleTrendDirection {
        if (lengths.size < RECOMMENDED_MIN_WINDOW) return CycleTrendDirection.INSUFFICIENT_DATA
        val span = lengths.max() - lengths.min()
        val half = lengths.size / 2
        val firstMedian = medianDouble(lengths.take(half))
        val secondMedian = medianDouble(lengths.takeLast(half))
        val delta = secondMedian - firstMedian
        return when {
            shifts7 >= 2 && abs(delta) < 4.0 -> CycleTrendDirection.VARIABLE
            delta >= 4.0 -> CycleTrendDirection.LENGTHENING
            delta <= -4.0 -> CycleTrendDirection.SHORTENING
            span > CycleConfig.MAX_NORMAL_VARIATION -> CycleTrendDirection.VARIABLE
            else -> CycleTrendDirection.STABLE
        }
    }

    private fun medianDouble(values: List<Int>): Double {
        val sorted = values.sorted()
        val mid = sorted.size / 2
        return if (sorted.size % 2 == 1) {
            sorted[mid].toDouble()
        } else {
            (sorted[mid - 1] + sorted[mid]) / 2.0
        }
    }
}
