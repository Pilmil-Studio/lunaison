package fr.lunaison.ui

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import fr.lunaison.core.cycle.Phase
import fr.lunaison.core.model.Language
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CosyGreetingTest {
    private data class ExpectedGreetings(
        val morning: String,
        val day: String,
        val evening: String,
        val night: String,
    )

    private fun expectedForCurrentLanguage(): ExpectedGreetings = when (Language.current()) {
        Language.FR -> ExpectedGreetings("Belle matinée", "Bonjour", "Bonsoir", "Douce nuit")
        Language.EN -> ExpectedGreetings("Good morning", "Hello", "Good evening", "Quiet night")
        Language.PL -> ExpectedGreetings("Dobrego poranka", "Dzień dobry", "Dobry wieczór", "Spokojnej nocy")
        Language.UK -> ExpectedGreetings("Доброго ранку", "Добрий день", "Доброго вечора", "Спокійної ночі")
        Language.ES -> ExpectedGreetings("Buenos días", "Hola", "Buenas tardes", "Noche tranquila")
        Language.DE -> ExpectedGreetings("Guten Morgen", "Guten Tag", "Guten Abend", "Ruhige Nacht")
    }

    @Test
    fun morningBandCoversFiveToElevenInclusive() {
        val expected = expectedForCurrentLanguage().morning
        assertEquals(expected, greetingForHour(5))
        assertEquals(expected, greetingForHour(8))
        assertEquals(expected, greetingForHour(11))
    }

    @Test
    fun daytimeBandCoversTwelveToSeventeenInclusive() {
        val expected = expectedForCurrentLanguage().day
        assertEquals(expected, greetingForHour(12))
        assertEquals(expected, greetingForHour(15))
        assertEquals(expected, greetingForHour(17))
    }

    @Test
    fun eveningBandCoversEighteenToTwentyOneInclusive() {
        val expected = expectedForCurrentLanguage().evening
        assertEquals(expected, greetingForHour(18))
        assertEquals(expected, greetingForHour(20))
        assertEquals(expected, greetingForHour(21))
    }

    @Test
    fun nightBandCoversLateEveningEarlyMorningAndOutOfRangeBounds() {
        val expected = expectedForCurrentLanguage().night
        assertEquals(expected, greetingForHour(22))
        assertEquals(expected, greetingForHour(23))
        assertEquals(expected, greetingForHour(0))
        assertEquals(expected, greetingForHour(4))
        assertEquals(expected, greetingForHour(-24))
        assertEquals(expected, greetingForHour(-1))
        assertEquals(expected, greetingForHour(24))
        assertEquals(expected, greetingForHour(25))
        assertEquals(expected, greetingForHour(99))
    }

    @Test
    fun allFourBandsAreNonBlankAndDistinct() {
        val bands = listOf(
            greetingForHour(5),
            greetingForHour(12),
            greetingForHour(18),
            greetingForHour(22),
        )
        assertTrue(bands.all { it.isNotBlank() })
        assertEquals(4, bands.toSet().size)
    }

    @Test
    fun phaseHaloColorMatchesActivePhaseRole() {
        val primary = Color(0xFF4A2C4F)
        val secondary = Color(0xFFA8473F)
        val tertiary = Color(0xFF2F6B6B)
        val scheme = lightColorScheme(primary = primary, secondary = secondary, tertiary = tertiary)

        assertEquals(secondary, phaseHaloColor(Phase.MENSTRUAL, scheme))
        assertEquals(tertiary, phaseHaloColor(Phase.OVULATION, scheme))
        assertEquals(primary, phaseHaloColor(Phase.FOLLICULAR, scheme))
        assertEquals(primary, phaseHaloColor(Phase.LUTEAL, scheme))
        assertEquals(primary, phaseHaloColor(Phase.LATE, scheme))
    }
}
