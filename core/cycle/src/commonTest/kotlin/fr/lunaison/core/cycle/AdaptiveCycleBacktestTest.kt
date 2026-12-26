package fr.lunaison.core.cycle

import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.DayTag
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AdaptiveCycleBacktestTest {

    @Test
    fun `les etats en pause suspendent toujours l annonce des regles`() {
        val lastStart = LocalDate(2026, 1, 1)
        val state = CycleAnalyzer.analyze(
            listOf(DayLog(lastStart, flow = Flow.MEDIUM), DayLog(lastStart.plusDays(1), flow = Flow.LIGHT)),
            baseline = null,
            today = lastStart.plusDays(25),
        )
        val settings = ReminderSettings(periodReminder = true, periodReminderDaysBefore = 2)
        val now = LocalDateTime(lastStart.plusDays(25), LocalTime(8, 0))
        assertEquals(null, ReminderPlanner.periodToAnnounce(state, predictionsPaused = true))
        assertEquals(false, ReminderPlanner.shouldAnnouncePeriod(state, predictionsPaused = true))
        assertEquals(null, ReminderPlanner.nextPeriodReminder(state, settings, now, predictionsPaused = true))
    }

    @Test
    fun `l ancrage thermique ameliore la precision et ignore les releves perturbes`() {
        val lastStart = LocalDate(2026, 1, 1)
        val lows = listOf(36.3f, 36.4f, 36.3f, 36.4f, 36.3f, 36.4f)
        val cleanTemps = lows.mapIndexed { i, t -> DayLog(lastStart.plusDays(8 + i), basalTemperature = t) } +
            listOf(36.7f, 36.8f, 36.8f).mapIndexed { i, t -> DayLog(lastStart.plusDays(14 + i), basalTemperature = t) }
        val cleanLogs = listOf(DayLog(lastStart, flow = Flow.MEDIUM)) + cleanTemps
        val cleanState = CycleAnalyzer.analyze(cleanLogs, null, lastStart.plusDays(17)) as CycleState.Known
        assertTrue(cleanState.stats.temperatureAnchored)
        assertEquals(CycleConfig.MIN_SPREAD, cleanState.stats.spread)

        // Relevés hauts étiquetés comme perturbés (fièvre / alcool) -> aucun faux ancrage.
        val disturbedLogs = listOf(DayLog(lastStart, flow = Flow.MEDIUM)) +
            lows.mapIndexed { i, t -> DayLog(lastStart.plusDays(8 + i), basalTemperature = t) } +
            listOf(36.9f, 37.0f, 37.1f).mapIndexed { i, t ->
                DayLog(lastStart.plusDays(14 + i), basalTemperature = t, tags = setOf(DayTag.ILLNESS))
            }
        val disturbedState = CycleAnalyzer.analyze(disturbedLogs, null, lastStart.plusDays(17)) as CycleState.Known
        assertEquals(false, disturbedState.stats.temperatureAnchored)
    }

    @Test
    fun `le rejeu masque les debuts non saisis et predit avant de lire la cible`() {
        val samples = replay(listOf(35, 28, 29, 28), missingStarts = setOf(1))

        assertEquals(3, samples.size)
        val firstStart = LocalDate(2025, 1, 1)
        val firstPrediction = AdaptiveCyclePredictor.predict(firstStart, emptyList())
        val actual = firstStart.plusDays(35)
        assertEquals(daysBetween(actual, firstPrediction.start), samples.first().signedError)
        assertEquals(actual in firstPrediction.earliest..firstPrediction.latest, samples.first().covered)

        val nextRecordedStart = firstStart.plusDays(63)
        val prediction = AdaptiveCyclePredictor.predict(nextRecordedStart, listOf(Cycle(firstStart, nextRecordedStart)))
        assertEquals(daysBetween(nextRecordedStart.plusDays(29), prediction.start), samples[1].signedError)
        assertEquals(daysBetween(firstPrediction.earliest, firstPrediction.latest), samples.first().intervalWidth)
    }

    @Test
    fun `le bilan calcule erreur biais couverture et largeur`() {
        val score = summarize(listOf(Sample(-4, false, 8), Sample(1, true, 6), Sample(3, true, 4), Sample(-2, true, 2)))
        assertEquals(Score(2.5, 2.5, -0.5, 0.75, 5.0), score)
    }

    @Test
    fun `mesure les previsions chronologiques sur des historiques synthetiques`() {
        val datasets = mapOf("réglage" to 20261205, "validation" to 20261206)
        for ((dataset, seed) in datasets) {
            for (scenario in Scenario.entries) {
                val random = Random(seed)
                val samples = (0 until 8).flatMap {
                    val typicalLength = random.nextInt(26, 33)
                    val lengths = List(32) { index -> scenario.length(typicalLength, index, random) }
                    replay(lengths, scenario.missingStarts)
                }
                assertEquals(8 * (32 - scenario.missingStarts.size), samples.size)
                val score = summarize(samples)
                println("$dataset / ${scenario.description} / n=${samples.size} / $score")
                // Seuils fixés sur le jeu de réglage avec une marge ; vérifiés sur le jeu de validation seulement.
                // Ce sont des garde-fous contre les régressions, pas une validation clinique.
                if (dataset == "validation") {
                    assertTrue(score.meanAbsoluteError <= scenario.maxMeanAbsoluteError, "${scenario.description} : MAE $score")
                    assertTrue(score.coverage >= scenario.minCoverage, "${scenario.description} : couverture $score")
                    assertTrue(score.meanIntervalWidth <= scenario.maxMeanWidth, "${scenario.description} : largeur $score")
                }
            }
        }
    }

    private fun replay(lengths: List<Int>, missingStarts: Set<Int>): List<Sample> {
        val starts = lengths.runningFold(LocalDate(2025, 1, 1)) { start, length -> start.plusDays(length.toLong()) }
        val completedCycles = mutableListOf<Cycle>()
        val samples = mutableListOf<Sample>()
        var previousRecordedStart: LocalDate? = null
        for (index in lengths.indices) {
            if (index in missingStarts) continue
            val start = starts[index]
            previousRecordedStart?.let { completedCycles += Cycle(it, start) }
            val prediction = AdaptiveCyclePredictor.predict(start, completedCycles)
            val actual = starts[index + 1]
            samples += Sample(
                signedError = daysBetween(actual, prediction.start),
                covered = actual >= prediction.earliest && actual <= prediction.latest,
                intervalWidth = daysBetween(prediction.earliest, prediction.latest),
            )
            previousRecordedStart = start
        }
        return samples
    }

    private fun summarize(samples: List<Sample>): Score {
        val absoluteErrors = samples.map { abs(it.signedError) }.sorted()
        val middle = absoluteErrors.size / 2
        val median = if (absoluteErrors.size % 2 == 0) {
            (absoluteErrors[middle - 1] + absoluteErrors[middle]) / 2.0
        } else {
            absoluteErrors[middle].toDouble()
        }
        return Score(
            meanAbsoluteError = absoluteErrors.average(),
            medianAbsoluteError = median,
            signedBias = samples.map { it.signedError }.average(),
            coverage = samples.count { it.covered }.toDouble() / samples.size,
            meanIntervalWidth = samples.map { it.intervalWidth }.average(),
        )
    }

    private data class Sample(val signedError: Int, val covered: Boolean, val intervalWidth: Int)

    private data class Score(
        val meanAbsoluteError: Double,
        val medianAbsoluteError: Double,
        val signedBias: Double,
        val coverage: Double,
        val meanIntervalWidth: Double,
    )

    private enum class Scenario(
        val description: String,
        val maxMeanAbsoluteError: Double,
        val minCoverage: Double,
        val maxMeanWidth: Double,
        val missingStarts: Set<Int> = emptySet(),
    ) {
        REGULAR("régulier", maxMeanAbsoluteError = 1.6, minCoverage = 0.95, maxMeanWidth = 7.0),
        IRREGULAR("irrégulier", maxMeanAbsoluteError = 5.5, minCoverage = 0.55, maxMeanWidth = 13.0),
        SUSTAINED_CHANGE("rupture durable", maxMeanAbsoluteError = 3.5, minCoverage = 0.7, maxMeanWidth = 9.0),
        ISOLATED_OUTLIER("atypique isolé", maxMeanAbsoluteError = 2.2, minCoverage = 0.9, maxMeanWidth = 8.0),
        MISSING_STARTS("données manquantes", maxMeanAbsoluteError = 1.8, minCoverage = 0.95, maxMeanWidth = 13.0, missingStarts = setOf(7, 14, 21, 28));

        fun length(typicalLength: Int, index: Int, random: Random): Int = when (this) {
            REGULAR, MISSING_STARTS -> typicalLength + random.nextInt(-2, 3)
            IRREGULAR -> typicalLength + random.nextInt(-9, 10)
            SUSTAINED_CHANGE -> typicalLength + random.nextInt(-2, 3) + if (index >= 12) 9 else 0
            ISOLATED_OUTLIER -> typicalLength + random.nextInt(-2, 3) + if (index == 12) 18 else 0
        }
    }
}
