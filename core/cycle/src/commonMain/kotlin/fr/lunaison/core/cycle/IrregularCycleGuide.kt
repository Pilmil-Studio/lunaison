package fr.lunaison.core.cycle

import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.minusMonths
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate

/**
 * Ce que les intervalles et durées notés montrent, rapporté aux repères cliniques : cycles de 24 à 38 jours, écart d'au
 * plus 9 jours entre le plus court et le plus long, règles d'au plus 8 jours (FIGO, 2018) ; 21 à 45 jours avant 18 ans,
 * âge où la variabilité est habituelle (ACOG, 2015). Lunaison décrit les données notées, sans poser de diagnostic.
 */
data class CycleMarkers(
    val intervalsCount: Int,
    val shortest: Int,
    val longest: Int,
    /** Repères de durée appliqués selon l'âge. */
    val usualRange: IntRange,
    /** Intervalles plus courts que les repères. */
    val shortIntervals: Int,
    /** Intervalles plus longs que les repères. */
    val longIntervals: Int,
    /** Règles de plus de 8 jours de saignement. */
    val longBleeds: Int,
    /** Faux avant 18 ans : la variabilité d'un cycle à l'autre y est habituelle. */
    val variationApplies: Boolean,
) {
    /** Écart entre l'intervalle le plus court et le plus long, seulement à partir de deux intervalles. */
    val variation: Int? get() = if (intervalsCount >= 2) longest - shortest else null

    val variationOutside: Boolean get() = variationApplies && (variation ?: 0) > CycleConfig.MAX_NORMAL_VARIATION

    /** Vrai si au moins une donnée notée sort des repères habituels. */
    val outsideUsualMarkers: Boolean
        get() = shortIntervals > 0 || longIntervals > 0 || longBleeds > 0 || variationOutside

    companion object {
        /** Règles plus longues que ce nombre de jours : hors repères (FIGO, 2018). */
        const val MAX_USUAL_BLEEDING_DAYS = 8

        fun of(intervals: List<Int>, bleedingDays: List<Int>, ageGroup: AgeGroup): CycleMarkers? {
            if (intervals.isEmpty()) return null
            val range = CycleConfig.normalCycleRange(ageGroup)
            return CycleMarkers(
                intervalsCount = intervals.size,
                shortest = intervals.min(),
                longest = intervals.max(),
                usualRange = range,
                shortIntervals = intervals.count { it < range.first },
                longIntervals = intervals.count { it > range.last },
                longBleeds = bleedingDays.count { it > MAX_USUAL_BLEEDING_DAYS },
                variationApplies = ageGroup != AgeGroup.UNDER_18,
            )
        }
    }
}

/** Où se situe aujourd'hui par rapport aux intervalles déjà vécus. */
enum class ObservedRangePosition { BEFORE, WITHIN, BEYOND }

/**
 * Plage tirée des intervalles notés par la personne : ce n'est pas une prévision, seulement ce qui s'est déjà produit.
 * [from] et [to] sont les dates qui donneraient le plus court et le plus long des intervalles observés.
 */
data class ObservedRange(val shortest: Int, val longest: Int, val from: LocalDate, val to: LocalDate, val position: ObservedRangePosition)

/**
 * Aide au quotidien pour des cycles irréguliers, quand un calendrier ne suffit pas : temps écoulé depuis les dernières
 * règles, plage tirée de ses propres intervalles et signes qui ont précédé ses règles.
 */
data class IrregularCycleGuide(
    val lastStart: LocalDate?,
    /** Jour du cycle en cours (1 le premier jour des règles), null sans début noté. */
    val dayOfCycle: Int?,
    val inPeriod: Boolean,
    val observedRange: ObservedRange?,
    /** Signes qui reviennent dans les jours précédant les règles, du plus fréquent au moins fréquent. */
    val warningSigns: List<Symptom>,
    /** Parmi [warningSigns], ceux notés ces derniers jours, hors règles. */
    val recentWarningSigns: List<Symptom>,
) {
    companion object {
        /** Fenêtre d'observation des intervalles. */
        const val HISTORY_MONTHS = 12L

        /** Intervalles récents retenus pour la plage. */
        const val MAX_INTERVALS = 8

        /** Intervalles minimum pour proposer une plage ou des signes. */
        const val MIN_INTERVALS = 2

        /** Jours qui précèdent un début de règles, examinés pour les signes annonciateurs. */
        const val SIGN_WINDOW_DAYS = 5

        /** Jours récents examinés pour signaler un signe annonciateur. */
        const val RECENT_DAYS = 3

        /** Jours notés hors fenêtres nécessaires pour comparer avec le reste du cycle. */
        private const val MIN_BASELINE_DAYS = 10

        fun build(logs: List<DayLog>, today: LocalDate): IrregularCycleGuide {
            val past = logs.filter { it.date <= today }
            val periods = PeriodDetector.detect(past).periods
            val last = periods.lastOrNull()
            val inPeriod = last != null && today <= last.end.plusDays(1) && today >= last.start
            val since = today.minusMonths(HISTORY_MONTHS)
            val recentStarts = periods.map { it.start }.filter { it >= since }
            val intervals = recentStarts.zipWithNext { a, b -> daysBetween(a, b) }
                .filter { it in CycleConfig.MIN_PLAUSIBLE_CYCLE..MAX_INTERVAL }
                .takeLast(MAX_INTERVALS)
            val lastStart = last?.start
            val range = if (lastStart != null && intervals.size >= MIN_INTERVALS && !inPeriod) {
                val from = lastStart.plusDays(intervals.min().toLong())
                val to = lastStart.plusDays(intervals.max().toLong())
                val position = when {
                    today < from -> ObservedRangePosition.BEFORE
                    today <= to -> ObservedRangePosition.WITHIN
                    else -> ObservedRangePosition.BEYOND
                }
                ObservedRange(intervals.min(), intervals.max(), from, to, position)
            } else {
                null
            }
            val signs = warningSigns(past, periods, recentStarts, since)
            val recent = if (inPeriod) {
                emptyList()
            } else {
                val recentLogs = past.filter { it.date > today.minusDays(RECENT_DAYS.toLong()) && it.flow?.isBleeding != true }
                signs.filter { sign -> recentLogs.any { sign in it.symptoms } }
            }
            return IrregularCycleGuide(
                lastStart = lastStart,
                dayOfCycle = lastStart?.let { daysBetween(it, today) + 1 },
                inPeriod = inPeriod,
                observedRange = range,
                warningSigns = signs,
                recentWarningSigns = recent,
            )
        }

        /**
         * Un signe est retenu s'il précède au moins la moitié des débuts de règles observés (et au moins deux), et s'il
         * y est au moins deux fois plus fréquent que le reste du temps : un symptôme présent tous les jours n'annonce rien.
         */
        private fun warningSigns(
            logs: List<DayLog>,
            periods: List<Period>,
            starts: List<LocalDate>,
            since: LocalDate,
        ): List<Symptom> {
            val byDate = logs.associateBy { it.date }
            val windows = starts.map { start -> (1..SIGN_WINDOW_DAYS).mapNotNull { byDate[start.minusDays(it.toLong())] } }
                .filter { window -> window.any { it.isTracked } }
            if (windows.size < MIN_INTERVALS) return emptyList()
            val windowDays = windows.flatten().filter { it.isTracked }
            val windowDates = starts.flatMap { start -> (1..SIGN_WINDOW_DAYS).map { start.minusDays(it.toLong()) } }.toSet()
            val baseline = logs.filter { log ->
                log.isTracked && log.date >= since && log.date !in windowDates && periods.none { log.date in it }
            }
            return Symptom.entries
                .map { symptom -> symptom to windows.count { window -> window.any { symptom in it.symptoms } } }
                .filter { (symptom, count) ->
                    val windowRate = count.toDouble() / windows.size
                    val windowDayRate = windowDays.count { symptom in it.symptoms }.toDouble() / windowDays.size
                    val baselineRate = if (baseline.size >= MIN_BASELINE_DAYS) {
                        baseline.count { symptom in it.symptoms }.toDouble() / baseline.size
                    } else {
                        0.0
                    }
                    count >= MIN_INTERVALS && windowRate >= 0.5 && windowDayRate >= CycleConfig.PATTERN_ENRICHMENT * baselineRate
                }
                .sortedByDescending { it.second }
                .take(MAX_SIGNS)
                .map { it.first }
        }

        private const val MAX_INTERVAL = 120
        private const val MAX_SIGNS = 3
    }
}
