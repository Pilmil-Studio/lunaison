package fr.lunaison.core.cycle

import fr.lunaison.core.model.Baseline
import fr.lunaison.core.model.DayLog
import kotlinx.datetime.LocalDate
import fr.lunaison.core.model.isAfter
import fr.lunaison.core.model.isBefore
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.plusDays

/** Phase du cycle, toujours estimée : seules les règles sont observées directement. */
enum class Phase {
    MENSTRUAL,
    FOLLICULAR,
    OVULATION,
    LUTEAL,

    /** Les règles auraient dû commencer : la phase n'est plus estimable. */
    LATE,
}

/** Prédiction détaillée pour un jour à venir. */
data class UpcomingDayForecast(
    val date: LocalDate,
    val dayOfCycle: Int,
    val phase: Phase,
    val inLikelyPeriod: Boolean,
)

/** Fiabilité de la prévision, selon l'historique disponible. */
enum class Confidence {
    /** Aucun cycle complet noté : on s'appuie sur les réponses du démarrage. */
    PROVISIONAL,

    /** Historique court ou dispersion qui atteint le plafond de la plage. */
    LOW,

    /** Au moins trois cycles complets et dispersion en dessous du plafond. */
    GOOD,
}

/** Prochaines règles : une date estimée et une plage plausible autour. */
data class Prediction(
    val start: LocalDate,
    val earliest: LocalDate,
    val latest: LocalDate,
    val periodLength: Int,
) {
    operator fun contains(date: LocalDate): Boolean = !date.isBefore(earliest) && !date.isAfter(latest)

    /** Marge d'incertitude en jours autour de la date estimée (ex: ± 2 jours). */
    val uncertaintyDays: Int
        get() = maxOf(daysBetween(earliest, start), daysBetween(start, latest)).coerceAtLeast(0)

    /** Jours de règles probables si elles commencent à la date estimée. */
    fun likelyDays(): List<LocalDate> = (0 until periodLength).map { start.plusDays(it.toLong()) }
}

data class CycleStats(
    val cycleLength: Int,
    val periodLength: Int,
    val spread: Int,
    val completedCycles: Int,
    val confidence: Confidence,
    /** Vrai si la date des prochaines règles s'appuie sur une montée de température du cycle en cours. */
    val temperatureAnchored: Boolean = false,
    /** Marge issue de l'historique, sans l'ancrage propre au cycle en cours. */
    val historicalSpread: Int = spread,
    /** Nombre de cycles atypiques pondérés à la baisse dans la prévision. */
    val outlierCyclesCount: Int = 0,
    /** Vrai si un changement durable de durée de cycle (au moins 3 cycles consécutifs) a été détecté. */
    val sustainedShiftDetected: Boolean = false,
)

/** Pourquoi la fenêtre fertile est, ou n'est pas, proposée. */
enum class FertilityStatus {
    AVAILABLE,

    /** Moins de [CycleConfig.MIN_CYCLES_FOR_FERTILITY] cycles complets : l'estimation serait trop souvent fausse. */
    NEEDS_MORE_CYCLES,

    /** Règles en retard : l'estimation de ce cycle ne tient plus. */
    LATE,

    /** Mode irrégulier actif ou historique récent trop variable pour dater une fenêtre. */
    IRREGULAR_CYCLES,

    /** Montée de température détectée, indice rétrospectif. */
    THERMAL_SHIFT_DETECTED,
}

/** Tout ce que l'accueil, le calendrier et les rappels ont besoin de savoir. */
sealed interface CycleState {

    /** Rien n'est encore connu : ni règles notées, ni date déclarée. */
    data object Unknown : CycleState

    data class Known(
        val today: LocalDate,
        val lastStart: LocalDate,
        val dayOfCycle: Int,
        val phase: Phase,
        val inPeriod: Boolean,
        val next: Prediction,
        /** Jours de retard par rapport à la date estimée, si la plage est dépassée. */
        val daysLate: Int,
        val stats: CycleStats,
        val periods: List<Period>,
        val cycles: List<Cycle>,
        val spotting: List<LocalDate>,
        /** Phase lutéale utilisée : mesurée sur les cycles passés avec température, sinon 13 jours. */
        val lutealDays: Int = CycleConfig.LUTEAL_DAYS,
        /** Nombre de cycles passés qui ont servi à mesurer [lutealDays]. */
        val lutealCyclesObserved: Int = 0,
        /** Ovulation repérée par la température dans le cycle en cours. */
        val observedOvulation: LocalDate? = null,
        /** Mode « cycles irréguliers » choisi par la personne : aucune fenêtre fertile n'est alors datée. */
        val irregularMode: Boolean = false,
    ) : CycleState {
        val daysUntilNext: Int get() = daysBetween(today, next.start)

        /** Date estimée de l'ovulation : celle repérée par la température, sinon [lutealDays] avant les prochaines règles prévues. */
        val ovulationDate: LocalDate get() = observedOvulation ?: next.start.minusDays(lutealDays.toLong())

        /** Statut de la fenêtre fertile, qui tient compte du mode irrégulier passé à [CycleAnalyzer.analyze]. */
        val fertilityStatus: FertilityStatus get() = fertilityStatus(irregularCycles = false)

        /** [irregularCycles] s'ajoute au mode de l'analyse : il ne peut que masquer la fenêtre, jamais la rétablir. */
        fun fertilityStatus(irregularCycles: Boolean): FertilityStatus = when {
            daysLate > 0 -> FertilityStatus.LATE
            irregularCycles || irregularMode || hasVariableRecentCycles() -> FertilityStatus.IRREGULAR_CYCLES
            observedOvulation != null -> FertilityStatus.THERMAL_SHIFT_DETECTED
            stats.completedCycles < CycleConfig.MIN_CYCLES_FOR_FERTILITY -> FertilityStatus.NEEDS_MORE_CYCLES
            else -> FertilityStatus.AVAILABLE
        }

        private fun hasVariableRecentCycles(): Boolean {
            val recent = cycles.takeLast(CycleConfig.CYCLES_FOR_PREDICTION)
            if (recent.isEmpty()) return false
            return recent.any { !it.isPlausible } ||
                recent.maxOf { it.length } - recent.minOf { it.length } > CycleConfig.MAX_NORMAL_VARIATION
        }

        /** Phase d'un jour hors règles, autour de l'ovulation estimée ou observée. */
        fun phaseAt(date: LocalDate): Phase = CycleAnalyzer.phaseAround(date, ovulationDate)

        /**
         * Jours où l'ovulation est probable. Repérée par la température : ce seul jour. Sinon, la plage des prochaines
         * règles ([Prediction.earliest] à [Prediction.latest]) reculée de [lutealDays] : l'incertitude sur les règles
         * se reporte sur l'ovulation, au lieu d'un jour unique qui paraîtrait plus sûr qu'il ne l'est.
         */
        val ovulationRange: ClosedRange<LocalDate>
            get() = observedOvulation?.let { it..it }
                ?: next.earliest.minusDays(lutealDays.toLong())..next.latest.minusDays(lutealDays.toLong())

        /**
         * Fenêtre de calendrier, uniquement lorsque l'historique permet de l'estimer : de 5 jours avant le début de
         * [ovulationRange] jusqu'au lendemain de sa fin.
         */
        val fertileWindow: ClosedRange<LocalDate>?
            get() = if (fertilityStatus == FertilityStatus.AVAILABLE) {
                ovulationRange.start.minusDays(5)..ovulationRange.endInclusive.plusDays(1)
            } else {
                null
            }

        /** Vrai si aujourd'hui tombe dans une fenêtre estimable. */
        val inFertileWindow: Boolean get() = !inPeriod && fertileWindow?.contains(today) == true

        /** Retard significatif au-delà de la plage habituelle (au moins 5 jours après la date estimée). */
        val possiblePregnancyHint: Boolean get() = daysLate >= 5

        /** Prévisions détaillées jour par jour pour les prochains jours. */
        fun upcomingDayForecasts(count: Int = 7): List<UpcomingDayForecast> = (1..count).map { offset ->
            val targetDate = today.plusDays(offset.toLong())
            val targetDayOfCycle = dayOfCycle + offset
            val inLikelyPeriod = targetDate in next.likelyDays()
            val targetPhase = when {
                inLikelyPeriod -> Phase.MENSTRUAL
                daysLate > 0 -> Phase.LATE
                !today.isBefore(next.start) && !inPeriod ->
                    if (targetDate.isAfter(next.latest)) Phase.LATE else Phase.LUTEAL
                !targetDate.isBefore(next.start) ->
                    CycleAnalyzer.phaseAround(targetDate, next.start.plusDays((stats.cycleLength - lutealDays).toLong()))
                else -> phaseAt(targetDate)
            }
            UpcomingDayForecast(
                date = targetDate,
                dayOfCycle = targetDayOfCycle,
                phase = targetPhase,
                inLikelyPeriod = inLikelyPeriod,
            )
        }

        /** Prévisions suivantes, pour le calendrier. La marge s'élargit à chaque cycle. */
        fun upcoming(count: Int): List<Prediction> = (0 until count).map { index ->
            if (index == 0) return@map next
            val start = next.start.plusDays((index * stats.cycleLength).toLong())
            val spread = (stats.historicalSpread + index * 2).coerceAtMost(CycleConfig.MAX_SPREAD + 4).toLong()
            Prediction(start, start.minusDays(spread), start.plusDays(spread), stats.periodLength)
        }
    }
}

object CycleAnalyzer {

    fun analyze(logs: List<DayLog>, baseline: Baseline?, today: LocalDate, irregularMode: Boolean = false): CycleState {
        val detection = PeriodDetector.detect(logs.filter { !it.date.isAfter(today) })
        val periods = detection.periods

        // La date déclarée au démarrage ne sert que si aucune règle notée n'est proche d'elle.
        val declared = baseline?.lastPeriodStart?.takeIf { date ->
            !date.isAfter(today) && periods.none { kotlin.math.abs(daysBetween(it.start, date)) <= 10 }
        }
        val starts = (periods.map { it.start } + listOfNotNull(declared)).sorted()
        val lastStart = starts.lastOrNull() ?: return CycleState.Unknown

        val cycles = starts.zipWithNext { a, b -> Cycle(a, b) }
        val recent = cycles.filter { it.isPlausible }.takeLast(CycleConfig.CYCLES_FOR_PREDICTION).map { it.length }
        val usual = baseline?.usualCycleLength?.takeIf { it in CycleConfig.MIN_PLAUSIBLE_CYCLE..CycleConfig.MAX_PLAUSIBLE_CYCLE }

        val lastPeriod = periods.lastOrNull()?.takeIf { it.start == lastStart }
        // Les règles en cours ne comptent pas dans la durée habituelle : elles ne sont pas finies.
        val finished = periods.filter { it !== lastPeriod || daysBetween(it.end, today) > 1 }
        val periodLength = finished.takeLast(CycleConfig.CYCLES_FOR_PREDICTION).map { it.length }.takeIf { it.isNotEmpty() }?.let(::median)?.coerceIn(1, 10)
            ?: baseline?.usualPeriodLength?.coerceIn(1, 10)
            ?: CycleConfig.DEFAULT_PERIOD_LENGTH

        val dayOfCycle = (daysBetween(lastStart, today).toLong() + 1L).coerceIn(1L, 3650L).toInt()
        val inPeriod = when {
            lastPeriod != null -> daysBetween(lastPeriod.end, today) <= 1 && dayOfCycle <= maxOf(periodLength, lastPeriod.length) + 1
            else -> dayOfCycle <= periodLength
        }

        val observedLogs = logs.filter { !it.date.isAfter(today) }
        val luteal = TemperatureShift.personalLuteal(observedLogs, cycles)
        // La montée de température du cycle en cours ancre la prévision sur l'ovulation ; aucune montée n'est cherchée pendant les règles.
        val shift = if (inPeriod) null else TemperatureShift.detect(observedLogs, lastStart, today.plusDays(1))
        val observedOvulation = shift?.ovulationDay
        val forecast = AdaptiveCyclePredictor.predict(
            lastStart = lastStart,
            completedCycles = cycles,
            usualCycleLength = usual,
            observedOvulationInCurrentCycle = observedOvulation,
            lutealDays = luteal.days,
        )
        val nextStart = forecast.start
        val next = Prediction(nextStart, forecast.earliest, forecast.latest, periodLength)
        val daysLate = if (today.isAfter(next.latest)) daysBetween(nextStart, today) else 0

        val phase = when {
            inPeriod -> Phase.MENSTRUAL
            daysLate > 0 -> Phase.LATE
            else -> phaseAround(today, observedOvulation ?: nextStart.minusDays(luteal.days.toLong()))
        }

        return CycleState.Known(
            today = today,
            lastStart = lastStart,
            dayOfCycle = dayOfCycle,
            phase = phase,
            inPeriod = inPeriod,
            next = next,
            daysLate = daysLate,
            stats = CycleStats(
                forecast.historicalCycleLength, periodLength, forecast.spreadDays, recent.size, forecast.confidence,
                temperatureAnchored = forecast.usedLutealAnchor,
                historicalSpread = forecast.historicalSpreadDays,
                outlierCyclesCount = forecast.outlierCyclesCount,
                sustainedShiftDetected = forecast.sustainedShiftDetected,
            ),
            periods = periods,
            cycles = cycles,
            spotting = detection.spotting,
            lutealDays = luteal.days,
            lutealCyclesObserved = luteal.observedCycles,
            observedOvulation = observedOvulation,
            irregularMode = irregularMode,
        )
    }

    /** Phase d'un jour hors règles, d'après le début des règles suivantes (réelles ou prévues). */
    internal fun phaseBefore(date: LocalDate, nextStart: LocalDate, lutealDays: Int = CycleConfig.LUTEAL_DAYS): Phase =
        phaseAround(date, nextStart.minusDays(lutealDays.toLong()))

    /** Phase d'un jour hors règles, autour d'une date d'ovulation (estimée ou observée). */
    internal fun phaseAround(date: LocalDate, ovulation: LocalDate): Phase {
        val offset = daysBetween(ovulation, date)
        return when {
            offset < -CycleConfig.OVULATION_WINDOW -> Phase.FOLLICULAR
            offset <= CycleConfig.OVULATION_WINDOW -> Phase.OVULATION
            else -> Phase.LUTEAL
        }
    }

    /** Phase d'un jour passé, dans un cycle terminé dont on connaît les règles. [ovulation] : celle repérée par la température, si elle l'a été. */
    fun phaseInCycle(date: LocalDate, cycle: Cycle, period: Period?, ovulation: LocalDate? = null): Phase? = when {
        date.isBefore(cycle.start) || !date.isBefore(cycle.nextStart) -> null
        period != null && date in period -> Phase.MENSTRUAL
        period == null && daysBetween(cycle.start, date) < CycleConfig.DEFAULT_PERIOD_LENGTH -> Phase.MENSTRUAL
        ovulation != null -> phaseAround(date, ovulation)
        else -> phaseBefore(date, cycle.nextStart)
    }
}
