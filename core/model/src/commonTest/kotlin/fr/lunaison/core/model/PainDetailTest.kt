package fr.lunaison.core.model

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class PainDetailTest {
    @Test
    fun impactAndAbsenceAreExclusiveAndPreserveLocation() {
        val log = DayLog(LocalDate(2025, 1, 1), pain = Pain.MILD, tags = setOf(DayTag.STRESS))
            .togglePainDetail(DayTag.LOCATION_BACK)
            .togglePainDetail(DayTag.IMPACT_WORK)
            .togglePainDetail(DayTag.IMPACT_SLEEP)
            .togglePainDetail(DayTag.IMPACT_NONE)
        assertEquals(setOf(DayTag.STRESS, DayTag.LOCATION_BACK, DayTag.IMPACT_NONE), log.tags)
        val changed = log.togglePainDetail(DayTag.IMPACT_DAILY)
        assertFalse(DayTag.IMPACT_NONE in changed.tags)
        assertEquals(setOf(DayTag.STRESS, DayTag.LOCATION_BACK), changed.togglePainDetail(DayTag.IMPACT_DAILY).tags)
    }
}
