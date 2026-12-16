package fr.lunaison.ui

import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Mood
import fr.lunaison.core.model.now
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NightSkyTest {
    @Test
    fun moonGrowsThenWanesAlongTheCycle() {
        assertTrue(moonLit(2, 28) < moonLit(8, 28))
        assertEquals(1f, moonLit(14, 28))
        assertTrue(moonLit(26, 28) < moonLit(20, 28))
    }

    @Test
    fun moonStaysVisibleOutOfBounds() {
        assertEquals(0.1f, moonLit(40, 28))
        assertEquals(0.15f, moonLit(3, 0))
    }

    @Test
    fun quickMoodTogglesWithoutTouchingOtherMoods() {
        val log = DayLog(LocalDate.now(), moods = setOf(Mood.CALM))
        assertEquals(setOf(Mood.CALM, Mood.HAPPY), log.toggleMood(Mood.HAPPY).moods)
        assertEquals(emptySet(), log.toggleMood(Mood.CALM).moods)
    }
}
