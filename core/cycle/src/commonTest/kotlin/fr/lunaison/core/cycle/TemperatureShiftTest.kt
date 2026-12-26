package fr.lunaison.core.cycle

import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.DayTag
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import fr.lunaison.core.model.of
import fr.lunaison.core.model.plusDays

private val START: LocalDate = LocalDate.of(2026, 3, 2)

/** Relevés consécutifs, un par jour, à partir de [offset] jours après [START]. */
private fun readings(offset: Int, vararg values: Float): List<DayLog> =
    values.mapIndexed { i, value -> DayLog(START.plusDays((offset + i).toLong()), basalTemperature = value) }

private val LOWS = floatArrayOf(36.4f, 36.5f, 36.4f, 36.5f, 36.4f, 36.5f)

/** Six relevés bas qui finissent le jour [ovulationOffset], puis trois relevés hauts. */
private fun cycleWithShift(cycleStart: LocalDate, ovulationOffset: Int): List<DayLog> {
    val lows = LOWS.mapIndexed { i, value -> DayLog(cycleStart.plusDays((ovulationOffset - 5 + i).toLong()), basalTemperature = value) }
    val highs = listOf(36.7f, 36.8f, 36.8f).mapIndexed { i, value -> DayLog(cycleStart.plusDays((ovulationOffset + 1 + i).toLong()), basalTemperature = value) }
    return lows + highs
}

class TemperatureShiftTest {

    private val end = START.plusDays(60)

    @Test
    fun `une montee nette est detectee au bon jour`() {
        val logs = readings(4, *LOWS) + readings(10, 36.7f, 36.8f, 36.8f)
        val shift = assertNotNull(TemperatureShift.detect(logs, START, end))
        assertEquals(START.plusDays(10), shift.firstHighDay)
        assertEquals(36.5f, shift.coverline)
        assertEquals(START.plusDays(9), shift.ovulationDay)
    }

    @Test
    fun `un releve de fievre etiquete est ecarte et ne masque pas la montee`() {
        val fever = DayLog(START.plusDays(10), basalTemperature = 37.3f, tags = setOf(DayTag.ILLNESS))
        val logs = readings(4, *LOWS) + fever + readings(11, 36.7f, 36.8f, 36.8f)
        val shift = assertNotNull(TemperatureShift.detect(logs, START, end))
        assertEquals(START.plusDays(11), shift.firstHighDay)
    }

    @Test
    fun `une fausse montee faite de releves etiquetes n est pas detectee`() {
        val disturbed = readings(10, 36.7f, 36.8f, 36.8f).map { it.copy(tags = setOf(DayTag.SHORT_NIGHT)) }
        assertNull(TemperatureShift.detect(readings(4, *LOWS) + disturbed, START, end))
    }

    @Test
    fun `le stress seul n ecarte pas le releve`() {
        val stressed = readings(10, 36.7f, 36.8f, 36.8f).map { it.copy(tags = setOf(DayTag.STRESS)) }
        assertNotNull(TemperatureShift.detect(readings(4, *LOWS) + stressed, START, end))
    }

    @Test
    fun `un troisieme releve haut a plus 0 15 seulement ne suffit pas`() {
        val logs = readings(4, *LOWS) + readings(10, 36.7f, 36.8f, 36.65f)
        assertNull(TemperatureShift.detect(logs, START, end))
    }

    @Test
    fun `des releves trop espaces ne forment pas une montee`() {
        val logs = readings(4, *LOWS) +
            listOf(10, 12, 15).map { DayLog(START.plusDays(it.toLong()), basalTemperature = 36.8f) }
        assertNull(TemperatureShift.detect(logs, START, end))
    }

    @Test
    fun `un releve hors plage est ignore`() {
        val logs = readings(4, *LOWS) +
            readings(10, 36.7f, 38.5f, 36.8f, 36.8f)
        val shift = assertNotNull(TemperatureShift.detect(logs, START, end))
        assertEquals(START.plusDays(10), shift.firstHighDay)
    }

    @Test
    fun `une montee seulement faite de releves hors plage n est pas detectee`() {
        val logs = readings(4, *LOWS) + readings(10, 38.5f, 38.6f, 38.7f)
        assertNull(TemperatureShift.detect(logs, START, end))
    }

    @Test
    fun `une montee trop tot dans le cycle est ignoree`() {
        // Six releves des jours 0 a 5, montee au jour 6 : ovulation au jour 5, avant le jour 6.
        val logs = readings(0, *LOWS) + readings(6, 36.7f, 36.8f, 36.8f)
        assertNull(TemperatureShift.detect(logs, START, end))
    }

    @Test
    fun `moins de six releves avant la montee ne suffisent pas`() {
        val logs = readings(8, 36.4f, 36.5f, 36.4f, 36.5f, 36.4f) + readings(13, 36.7f, 36.8f, 36.8f)
        assertNull(TemperatureShift.detect(logs, START, end))
    }

    @Test
    fun `les releves apres la fin demandee ne comptent pas`() {
        val logs = readings(4, *LOWS) + readings(10, 36.7f, 36.8f, 36.8f)
        assertNull(TemperatureShift.detect(logs, START, START.plusDays(12)))
    }

    @Test
    fun `la phase luteale personnelle est la mediane de deux cycles avec montee`() {
        val second = START.plusDays(28)
        val logs = cycleWithShift(START, 15) + cycleWithShift(second, 17)
        val cycles = listOf(Cycle(START, second), Cycle(second, START.plusDays(56)))
        // Lutéales observées : 28 - 15 = 13 et 28 - 17 = 11 -> médiane 12.
        assertEquals(LutealEstimate(12, 2), TemperatureShift.personalLuteal(logs, cycles))
    }

    @Test
    fun `un seul cycle avec montee garde la valeur par defaut`() {
        val second = START.plusDays(28)
        val logs = cycleWithShift(START, 15)
        val cycles = listOf(Cycle(START, second), Cycle(second, START.plusDays(56)))
        assertEquals(LutealEstimate(CycleConfig.LUTEAL_DAYS, 1), TemperatureShift.personalLuteal(logs, cycles))
    }

    @Test
    fun `une phase luteale de 6 jours est rejetee`() {
        val second = START.plusDays(28)
        val logs = cycleWithShift(START, 22) + cycleWithShift(second, 22)
        val cycles = listOf(Cycle(START, second), Cycle(second, START.plusDays(56)))
        assertEquals(LutealEstimate(CycleConfig.LUTEAL_DAYS, 0), TemperatureShift.personalLuteal(logs, cycles))
    }
}
