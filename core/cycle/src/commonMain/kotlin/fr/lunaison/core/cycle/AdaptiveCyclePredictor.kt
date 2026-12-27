package fr.lunaison.core.cycle

import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Résultat détaillé de la prédiction adaptative locale (bayésienne hiérarchique).
 * Tous les calculs restent en mémoire vive dans le coffre chiffré de l'utilisatrice.
 */
data class AdaptiveCyclePrediction(
    val predictedCycleLength: Int,
    val start: LocalDate,
    val earliest: LocalDate,
    val latest: LocalDate,
    val spreadDays: Int,
    val personalMean: Double,
    val personalStdDev: Double,
    val confidence: Confidence,
    val outlierCyclesCount: Int,
    val usedLutealAnchor: Boolean,
    val historicalCycleLength: Int = predictedCycleLength,
    val historicalSpreadDays: Int = spreadDays,
    val sustainedShiftDetected: Boolean = false,
)

/**
 * Modèle bayésien hiérarchique léger pour la prévision locale des cycles, utilisé par [CycleAnalyzer.analyze].
 *
 * - A priori populational doux (`priorMean`, `priorWeight = 1.5`) : évite les prédictions
 *   aberrantes lorsque seuls 1 ou 2 cycles sont enregistrés.
 * - Décroissance exponentielle (`RECENCY_DECAY = 0.82`) : les cycles récents pèsent davantage.
 * - Détection robuste des cycles atypiques (> 2,5 écarts à la médiane via MAD) : pondérés à
 *   la baisse (`OUTLIER_WEIGHT = 0.2`) pour qu'un cycle exceptionnellement long/court ne fausse
 *   pas les 3 mois suivants.
 * - Ancrage sur la phase lutéale : lorsqu'une date d'ovulation est observée sur le cycle en
 *   cours, la fenêtre probable se resserre autour de `ovulationDate + lutealDays`.
 */
object AdaptiveCyclePredictor {

    private const val PRIOR_WEIGHT = 1.5
    private const val RECENCY_DECAY = 0.82
    private const val OUTLIER_Z_THRESHOLD = 2.5
    private const val OUTLIER_WEIGHT = 0.2
    private const val MIN_ROBUST_SCALE = 2.5

    fun predict(
        lastStart: LocalDate,
        completedCycles: List<Cycle>,
        usualCycleLength: Int? = null,
        observedOvulationInCurrentCycle: LocalDate? = null,
        lutealDays: Int = CycleConfig.LUTEAL_DAYS,
    ): AdaptiveCyclePrediction {
        val plausible = completedCycles
            .filter { it.isPlausible }
            .takeLast(12)
            .map { it.length.toDouble() }

        val priorMean = usualCycleLength
            ?.takeIf { it in CycleConfig.MIN_PLAUSIBLE_CYCLE..CycleConfig.MAX_PLAUSIBLE_CYCLE }
            ?.toDouble()
            ?: CycleConfig.DEFAULT_CYCLE_LENGTH.toDouble()

        if (plausible.isEmpty()) {
            val len = priorMean.roundToInt()
            val spread = CycleConfig.PROVISIONAL_SPREAD
            val anchorStart = validAnchor(lastStart, observedOvulationInCurrentCycle, lutealDays)
            val start = anchorStart ?: lastStart.plusDays(len.toLong())
            val effectiveSpread = if (anchorStart != null) CycleConfig.MIN_SPREAD else spread
            return AdaptiveCyclePrediction(
                predictedCycleLength = daysBetween(lastStart, start),
                historicalCycleLength = len,
                historicalSpreadDays = spread,
                start = start,
                earliest = start.plusDays((-effectiveSpread).toLong()),
                latest = start.plusDays(effectiveSpread.toLong()),
                spreadDays = effectiveSpread,
                personalMean = priorMean,
                personalStdDev = spread.toDouble(),
                confidence = Confidence.PROVISIONAL,
                outlierCyclesCount = 0,
                usedLutealAnchor = anchorStart != null,
            )
        }

        val med = medianDouble(plausible)
        val mad = medianDouble(plausible.map { abs(it - med) }) * 1.4826
        val robustScale = max(mad, MIN_ROBUST_SCALE)

        val sustainedShift = detectSustainedShift(plausible)
        val activeSeries = if (sustainedShift) {
            val tail = plausible.takeLast(SHIFT_TAIL_CYCLES)
            val tailMed = medianDouble(tail)
            val headMed = medianDouble(plausible.dropLast(SHIFT_TAIL_CYCLES))
            // Conserver les derniers cycles plus proches du nouveau régime que de l'ancien, jamais moins que ceux de la détection.
            val recent = plausible.takeLastWhile { abs(it - tailMed) < abs(it - headMed) }.size
            plausible.takeLast(max(recent, SHIFT_TAIL_CYCLES))
        } else {
            plausible
        }

        var outlierCount = 0
        val n = activeSeries.size
        val weights = DoubleArray(n) { idx ->
            val age = (n - 1) - idx
            val recencyW = RECENCY_DECAY.pow(age)
            val isOutlier = !sustainedShift && n >= 4 && abs(activeSeries[idx] - med) > OUTLIER_Z_THRESHOLD * robustScale
            if (isOutlier) {
                outlierCount++
                recencyW * OUTLIER_WEIGHT
            } else {
                recencyW
            }
        }

        val effectivePriorWeight = if (sustainedShift) SHIFT_PRIOR_WEIGHT else PRIOR_WEIGHT
        val totalDataWeight = weights.sum()
        val weightedSum = activeSeries.indices.sumOf { activeSeries[it] * weights[it] }
        val posteriorMean = (effectivePriorWeight * priorMean + weightedSum) / (effectivePriorWeight + totalDataWeight)

        val variance = if (n >= 2) {
            val num = activeSeries.indices.sumOf { weights[it] * (activeSeries[it] - posteriorMean).pow(2) }
            (num + effectivePriorWeight * 2.6 * 2.6) / (totalDataWeight + effectivePriorWeight)
        } else {
            CycleConfig.PROVISIONAL_SPREAD.toDouble().pow(2)
        }
        val stdDev = sqrt(variance)

        val predictedLen = posteriorMean.roundToInt()
            .coerceIn(CycleConfig.MIN_PLAUSIBLE_CYCLE, CycleConfig.MAX_PLAUSIBLE_CYCLE)

        val anchor = validAnchor(lastStart, observedOvulationInCurrentCycle, lutealDays)
        val usedLuteal = anchor != null

        val start = if (usedLuteal) {
            requireNotNull(anchor)
        } else {
            lastStart.plusDays(predictedLen.toLong())
        }

        val historicalSpread = when {
            n >= 3 -> ceil(1.28 * stdDev).toInt().coerceIn(CycleConfig.MIN_SPREAD, CycleConfig.MAX_SPREAD)
            n == 2 -> ceil(1.28 * stdDev).toInt().coerceIn(3, CycleConfig.MAX_SPREAD)
            else -> CycleConfig.PROVISIONAL_SPREAD
        }
        val spread = if (usedLuteal) CycleConfig.MIN_SPREAD else historicalSpread
        val confidence = if (plausible.size >= 3 && historicalSpread < CycleConfig.MAX_SPREAD) Confidence.GOOD else Confidence.LOW

        return AdaptiveCyclePrediction(
            predictedCycleLength = daysBetween(lastStart, start),
            historicalCycleLength = predictedLen,
            historicalSpreadDays = historicalSpread,
            start = start,
            earliest = start.plusDays((-spread).toLong()),
            latest = start.plusDays(spread.toLong()),
            spreadDays = spread,
            personalMean = posteriorMean,
            personalStdDev = stdDev,
            confidence = confidence,
            outlierCyclesCount = outlierCount,
            usedLutealAnchor = usedLuteal,
            sustainedShiftDetected = sustainedShift,
        )
    }

    private const val SHIFT_MIN_CYCLES = 6
    private const val SHIFT_TAIL_CYCLES = 3
    private const val SHIFT_TAIL_MAX_SPAN = 5.0
    private const val SHIFT_MAX_HEAD_MAD = 4.0
    private const val SHIFT_MIN_DELTA = 4.5
    private const val SHIFT_PRIOR_WEIGHT = 0.25

    /**
     * Distingue un changement durable de rythme (au moins 3 cycles consécutifs cohérents décalés dans le même sens)
     * d'un cycle atypique isolé ou d'un oubli de saisie.
     */
    private fun detectSustainedShift(plausible: List<Double>): Boolean {
        if (plausible.size < SHIFT_MIN_CYCLES) return false
        val tail = plausible.takeLast(SHIFT_TAIL_CYCLES)
        val head = plausible.dropLast(SHIFT_TAIL_CYCLES)
        val tailSpan = tail.max() - tail.min()
        if (tailSpan > SHIFT_TAIL_MAX_SPAN) return false
        val headMed = medianDouble(head)
        val headMad = max(medianDouble(head.map { abs(it - headMed) }) * 1.4826, MIN_ROBUST_SCALE)
        if (headMad > SHIFT_MAX_HEAD_MAD) return false
        val threshold = max(SHIFT_MIN_DELTA, 1.5 * headMad)
        return tail.all { it - headMed >= threshold } || tail.all { headMed - it >= threshold }
    }

    private fun validAnchor(lastStart: LocalDate, ovulation: LocalDate?, lutealDays: Int): LocalDate? {
        if (ovulation == null || lutealDays !in CycleConfig.LUTEAL_PLAUSIBLE) return null
        if (daysBetween(lastStart, ovulation) < CycleConfig.MIN_OVULATION_DAY_OFFSET) return null
        val start = ovulation.plusDays(lutealDays.toLong())
        return start.takeIf { daysBetween(lastStart, it) in CycleConfig.MIN_PLAUSIBLE_CYCLE..CycleConfig.MAX_PLAUSIBLE_CYCLE }
    }

    private fun medianDouble(values: List<Double>): Double {
        val sorted = values.sorted()
        val m = sorted.size / 2
        return if (sorted.size % 2 == 1) sorted[m] else (sorted[m - 1] + sorted[m]) / 2.0
    }
}
