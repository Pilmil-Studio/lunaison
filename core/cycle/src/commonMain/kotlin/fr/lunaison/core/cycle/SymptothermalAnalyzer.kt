package fr.lunaison.core.cycle

import fr.lunaison.core.model.CervicalMucus
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.MucusFeeling
import fr.lunaison.core.model.isBefore
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate

/** Qualité combinée sensation + aspect (méthode symptothermique), sans valeur contraceptive. */
enum class MucusQuality(val rank: Int) {
    NONE_OR_DRY(0),
    LOW(1),
    HIGH(2),
    PEAK(3),
    UNUSUAL(-1),
}

/** Point journalier pour l'instrument symptothermique. */
data class SymptothermalDayPoint(
    val date: LocalDate,
    val temperature: Float?,
    val temperatureExcluded: Boolean,
    val mucusQuality: MucusQuality?,
    val isPeakDay: Boolean,
)

/** Synthèse descriptive d'un cycle à partir des signes observés (température + glaire 2 critères). */
data class SymptothermalCycleSummary(
    val cycleStart: LocalDate,
    val endExclusive: LocalDate,
    val thermalShift: ThermalShift?,
    val mucusPeakDay: LocalDate?,
    val peakConfirmed: Boolean,
    val doubleCheckObserved: Boolean,
    val validTemperatureDays: Int,
    val excludedTemperatureDays: Int,
    val mucusObservedDays: Int,
    val unusualMucusDays: Int,
    val points: List<SymptothermalDayPoint>,
)

object SymptothermalAnalyzer {
    private const val PEAK_CONFIRMATION_DAYS = 3

    /**
     * Combine sensation vulvaire et aspect de la glaire selon la règle de prudence :
     * le critère le plus fertile l'emporte. [CervicalMucus.UNUSUAL] reste un repère santé, jamais fertile.
     */
    fun combineMucus(aspect: CervicalMucus?, feeling: MucusFeeling?): MucusQuality? {
        if (aspect == null && feeling == null) return null
        if (aspect == CervicalMucus.UNUSUAL) return MucusQuality.UNUSUAL
        val aspectQuality = when (aspect) {
            CervicalMucus.DRY -> MucusQuality.NONE_OR_DRY
            CervicalMucus.STICKY -> MucusQuality.LOW
            CervicalMucus.CREAMY -> MucusQuality.HIGH
            CervicalMucus.EGG_WHITE -> MucusQuality.PEAK
            CervicalMucus.UNUSUAL -> MucusQuality.UNUSUAL
            null -> null
        }
        val feelingQuality = when (feeling) {
            MucusFeeling.DRY, MucusFeeling.NOTHING -> MucusQuality.NONE_OR_DRY
            MucusFeeling.MOIST -> MucusQuality.HIGH
            MucusFeeling.SLIPPERY -> MucusQuality.PEAK
            null -> null
        }
        return listOfNotNull(aspectQuality, feelingQuality).maxByOrNull { it.rank }
    }

    /**
     * Analyse le cycle `[cycleStart, endExclusive)`. Ne pose aucun diagnostic et n'assure aucune contraception :
     * indique uniquement si une montée thermique et un jour sommet de glaire confirmé (3 jours non-sommet après)
     * ont été observés dans les données saisies.
     */
    fun analyzeCycle(
        logs: List<DayLog>,
        cycleStart: LocalDate,
        endExclusive: LocalDate,
    ): SymptothermalCycleSummary {
        val inCycle = logs
            .filter { !it.date.isBefore(cycleStart) && it.date.isBefore(endExclusive) }
            .sortedBy { it.date }

        val thermalShift = TemperatureShift.detect(inCycle, cycleStart, endExclusive)
        val mucusEntries = inCycle.mapNotNull { log ->
            val quality = combineMucus(log.mucus, log.mucusFeeling) ?: return@mapNotNull null
            log.date to quality
        }
        val (peakDay, peakConfirmed) = detectPeakDay(mucusEntries)

        val validTemps = inCycle.count { log ->
            log.basalTemperature?.let { it in CycleConfig.TEMP_MIN..CycleConfig.TEMP_MAX } == true &&
                log.tags.none { it.disturbsTemperature }
        }
        val excludedTemps = inCycle.count { log ->
            val temp = log.basalTemperature
            temp != null && (temp !in CycleConfig.TEMP_MIN..CycleConfig.TEMP_MAX || log.tags.any { it.disturbsTemperature })
        }
        val unusualCount = mucusEntries.count { it.second == MucusQuality.UNUSUAL }

        val points = inCycle.mapNotNull { log ->
            val quality = combineMucus(log.mucus, log.mucusFeeling)
            val temp = log.basalTemperature
            if (temp == null && quality == null) return@mapNotNull null
            val tempValid = temp != null && temp in CycleConfig.TEMP_MIN..CycleConfig.TEMP_MAX &&
                log.tags.none { it.disturbsTemperature }
            SymptothermalDayPoint(
                date = log.date,
                temperature = temp,
                temperatureExcluded = temp != null && !tempValid,
                mucusQuality = quality,
                isPeakDay = peakDay != null && log.date == peakDay,
            )
        }

        val doubleCheck = thermalShift != null && peakConfirmed
        return SymptothermalCycleSummary(
            cycleStart = cycleStart,
            endExclusive = endExclusive,
            thermalShift = thermalShift,
            mucusPeakDay = peakDay,
            peakConfirmed = peakConfirmed,
            doubleCheckObserved = doubleCheck,
            validTemperatureDays = validTemps,
            excludedTemperatureDays = excludedTemps,
            mucusObservedDays = mucusEntries.size,
            unusualMucusDays = unusualCount,
            points = points,
        )
    }

    /**
     * Dernier jour de qualité [MucusQuality.PEAK] (ou à défaut [MucusQuality.HIGH]) suivi d'au moins
     * 3 jours consécutifs observés de qualité strictement inférieure (hors [MucusQuality.UNUSUAL]).
     */
    private fun detectPeakDay(entries: List<Pair<LocalDate, MucusQuality>>): Pair<LocalDate?, Boolean> {
        val fertilityEntries = entries.filter { it.second != MucusQuality.UNUSUAL }
        if (fertilityEntries.isEmpty()) return null to false
        val byDate = fertilityEntries.associate { it.first to it.second }
        val peakCandidates = fertilityEntries.filter { it.second == MucusQuality.PEAK }
        val candidates = if (peakCandidates.isNotEmpty()) peakCandidates else fertilityEntries.filter { it.second == MucusQuality.HIGH }
        if (candidates.isEmpty()) return null to false

        for ((date, quality) in candidates.asReversed()) {
            val confirmed = (1..PEAK_CONFIRMATION_DAYS).all { offset ->
                val next = byDate[date.plusDays(offset)]
                next != null && next.rank < quality.rank
            }
            if (confirmed) return date to true
        }
        return candidates.last().first to false
    }
}
