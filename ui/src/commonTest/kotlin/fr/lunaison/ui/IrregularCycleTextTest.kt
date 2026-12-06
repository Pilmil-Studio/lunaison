package fr.lunaison.ui

import fr.lunaison.core.cycle.CycleMarkers
import fr.lunaison.core.cycle.IrregularCycleGuide
import fr.lunaison.core.cycle.ObservedRange
import fr.lunaison.core.cycle.ObservedRangePosition
import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.Symptom
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class IrregularCycleTextTest {
    private val start = LocalDate(2026, 10, 1)

    private fun guide(position: ObservedRangePosition, recent: List<Symptom> = emptyList()) = IrregularCycleGuide(
        lastStart = start,
        dayOfCycle = 40,
        inPeriod = false,
        observedRange = ObservedRange(26, 44, LocalDate(2026, 10, 27), LocalDate(2026, 11, 14), position),
        warningSigns = listOf(Symptom.BREAST_TENDERNESS),
        recentWarningSigns = recent,
    )

    @Test
    fun homeShowsDayRangeAndOneSignLine() {
        val lines = IrregularCycleText.homeLines(guide(ObservedRangePosition.WITHIN), adult = true)
        assertEquals(3, lines.size)
        val recent = IrregularCycleText.homeLines(guide(ObservedRangePosition.WITHIN, listOf(Symptom.BREAST_TENDERNESS)), adult = true)
        assertEquals(3, recent.size)
        assertTrue(recent.last() != lines.last())
    }

    @Test
    fun pregnancyTestIsOnlyMentionedToAdultsPastTheirLongestInterval() {
        val adult = IrregularCycleText.range(guide(ObservedRangePosition.BEYOND).observedRange!!, adult = true)
        val teen = IrregularCycleText.range(guide(ObservedRangePosition.BEYOND).observedRange!!, adult = false)
        assertTrue(adult.length > teen.length)
        assertTrue(adult.startsWith(teen))
    }

    @Test
    fun adviceAppearsOnlyOutsideReferencePoints() {
        val usual = CycleMarkers.of(listOf(27, 31, 29), listOf(5, 5, 5), AgeGroup.ADULT)!!
        val outside = CycleMarkers.of(listOf(27, 52, 29), listOf(5, 5, 5), AgeGroup.ADULT)!!
        assertFalse(IrregularCycleText.markerBlock(usual).contains(IrregularCycleText.outsideAdvice()))
        assertTrue(IrregularCycleText.markerBlock(outside).contains(IrregularCycleText.outsideAdvice()))
    }
}
