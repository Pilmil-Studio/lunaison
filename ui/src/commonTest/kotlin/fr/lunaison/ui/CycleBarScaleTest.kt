package fr.lunaison.ui

import kotlin.test.Test
import kotlin.test.assertEquals

class CycleBarScaleTest {
    @Test
    fun shortHistoryKeepsTheWholeBandVisible() {
        val scale = CycleBarScale(18)
        assertEquals(21f / 35f, scale.bandStart)
        assertEquals(1f, scale.bandEnd)
        assertEquals(18f / 35f, scale.fraction(18))
    }

    @Test
    fun longerCyclesAndBandShareTheSameScale() {
        val scale = CycleBarScale(42)
        assertEquals(0.5f, scale.bandStart)
        assertEquals(scale.fraction(21), scale.bandStart)
        assertEquals(scale.fraction(35), scale.bandEnd)
        assertEquals(1f, scale.fraction(42))
    }
}
