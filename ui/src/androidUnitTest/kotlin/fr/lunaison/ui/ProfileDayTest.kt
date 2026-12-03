package fr.lunaison.ui

import java.util.Locale
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ProfileDayTest {
    private val initial = Locale.getDefault()

    @AfterTest
    fun restore() = Locale.setDefault(initial)

    @Test
    fun `le prénom et le jour du cycle sont réunis`() {
        Locale.setDefault(Locale.forLanguageTag("fr"))
        assertEquals("Léa · jour 12", profileDayLabel("Léa", 12))
        assertEquals("Léa, jour 12 du cycle", profileDayDescription("Léa", 12))
    }

    @Test
    fun `version anglaise`() {
        Locale.setDefault(Locale.forLanguageTag("en"))
        assertEquals("Lea · day 3", profileDayLabel("Lea", 3))
    }
}
