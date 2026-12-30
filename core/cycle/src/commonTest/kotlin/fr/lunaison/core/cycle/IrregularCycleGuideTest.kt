package fr.lunaison.core.cycle

import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IrregularCycleGuideTest {
    private val first = LocalDate(2026, 1, 3)

    /** Débuts de règles fabriqués à partir d'intervalles, avec 4 jours de saignement chacun. */
    private fun starts(intervals: List<Int>): List<LocalDate> = intervals.runningFold(first) { d, n -> d.plusDays(n.toLong()) }

    private fun bleeding(starts: List<LocalDate>, days: Int = 4): List<DayLog> =
        starts.flatMap { s -> (0 until days).map { DayLog(s.plusDays(it.toLong()), flow = Flow.MEDIUM) } }

    @Test
    fun rangeComesFromTheRecordedIntervalsOnly() {
        val s = starts(listOf(25, 41, 30))
        val today = s.last().plusDays(20)
        val guide = IrregularCycleGuide.build(bleeding(s), today)

        assertEquals(s.last(), guide.lastStart)
        assertEquals(21, guide.dayOfCycle)
        assertFalse(guide.inPeriod)
        val range = assertNotNull(guide.observedRange)
        assertEquals(25, range.shortest)
        assertEquals(41, range.longest)
        assertEquals(s.last().plusDays(25), range.from)
        assertEquals(s.last().plusDays(41), range.to)
        assertEquals(ObservedRangePosition.BEFORE, range.position)
        assertEquals(ObservedRangePosition.WITHIN, IrregularCycleGuide.build(bleeding(s), s.last().plusDays(30)).observedRange?.position)
        assertEquals(ObservedRangePosition.BEYOND, IrregularCycleGuide.build(bleeding(s), s.last().plusDays(50)).observedRange?.position)
    }

    @Test
    fun noRangeWithASingleIntervalOrDuringAPeriod() {
        val s = starts(listOf(33))
        assertNull(IrregularCycleGuide.build(bleeding(s), s.last().plusDays(10)).observedRange)
        val more = starts(listOf(33, 28))
        val during = IrregularCycleGuide.build(bleeding(more), more.last().plusDays(1))
        assertTrue(during.inPeriod)
        assertNull(during.observedRange)
    }

    @Test
    fun aSignThatPrecedesPeriodsIsRecognisedAndFlaggedWhenItReturns() {
        val s = starts(listOf(29, 40, 34))
        val signs = s.drop(1).map { DayLog(it.minusDays(2), symptoms = setOf(Symptom.BREAST_TENDERNESS)) }
        val today = s.last().plusDays(36)
        val recent = DayLog(today.minusDays(1), symptoms = setOf(Symptom.BREAST_TENDERNESS))
        val guide = IrregularCycleGuide.build(bleeding(s) + signs + recent, today)

        assertEquals(listOf(Symptom.BREAST_TENDERNESS), guide.warningSigns)
        assertEquals(listOf(Symptom.BREAST_TENDERNESS), guide.recentWarningSigns)
    }

    @Test
    fun anEverydaySymptomIsNotAWarningSign() {
        val s = starts(listOf(30, 30, 30))
        val everyday = (0 until 95).map { DayLog(first.plusDays(it.toLong()), symptoms = setOf(Symptom.FATIGUE)) }
            .filter { log -> s.none { start -> log.date >= start && log.date < start.plusDays(4) } }
        val guide = IrregularCycleGuide.build(bleeding(s) + everyday, s.last().plusDays(10))

        assertTrue(guide.warningSigns.isEmpty())
    }

    @Test
    fun markersFollowAdultAndTeenReferences() {
        val s = starts(listOf(22, 47, 30))
        val logs = bleeding(s.dropLast(1)) + bleeding(listOf(s.last()), days = 9)
        val history = RecordedBleeding.summarize(logs, s.last().plusDays(12))

        val adult = assertNotNull(history.markers(AgeGroup.ADULT))
        assertEquals(3, adult.intervalsCount)
        assertEquals(1, adult.shortIntervals)
        assertEquals(1, adult.longIntervals)
        assertEquals(1, adult.longBleeds)
        assertEquals(25, adult.variation)
        assertTrue(adult.variationOutside)
        assertTrue(adult.outsideUsualMarkers)

        val teen = assertNotNull(history.markers(AgeGroup.UNDER_18))
        assertEquals(0, teen.shortIntervals)
        assertEquals(1, teen.longIntervals)
        assertFalse(teen.variationOutside)
    }

    @Test
    fun usualDataStaysWithinMarkers() {
        val s = starts(listOf(27, 31, 29))
        val markers = assertNotNull(RecordedBleeding.summarize(bleeding(s), s.last().plusDays(5)).markers(AgeGroup.ADULT))
        assertFalse(markers.outsideUsualMarkers)
    }

    @Test
    fun uniformSymptomOneInThreeDaysIsNotAWarningSign() {
        val s = starts(listOf(30, 33, 30))
        val first = s.first()
        val last = s.last().plusDays(10)
        val logs = mutableListOf<DayLog>()
        var d = first
        var idx = 0
        while (d <= last) {
            val isBleed = s.any { d >= it && d < it.plusDays(4) }
            logs += DayLog(
                date = d,
                flow = if (isBleed) Flow.MEDIUM else null,
                symptoms = if (idx % 3 == 0) setOf(Symptom.HEADACHE) else emptySet(),
            )
            d = d.plusDays(1)
            idx++
        }
        val guide = IrregularCycleGuide.build(logs, last)
        assertFalse(Symptom.HEADACHE in guide.warningSigns)
    }
}
