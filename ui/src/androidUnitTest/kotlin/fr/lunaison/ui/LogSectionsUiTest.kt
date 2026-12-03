package fr.lunaison.ui

import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.data.Profile
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.LogSection
import fr.lunaison.core.model.MedicationKind
import kotlinx.datetime.LocalDate
import java.util.Locale
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LogSectionsUiTest {
    private val initial = Locale.getDefault()
    private val today = LocalDate(2026, 12, 3)

    @AfterTest
    fun restore() = Locale.setDefault(initial)

    private fun stateOf(
        profiles: List<Profile>,
        activeId: String = Profile.MAIN_ID,
        settings: AppSettings = AppSettings(onboarded = true),
    ) = AppState.compute(emptyList(), settings, today, profiles, activeId)

    private val main = Profile(Profile.MAIN_ID, "Moi", 0, -1)
    private val lea = Profile("lea1", "Léa", 1, 1)

    // Titre de la saisie

    @Test
    fun `le titre devient Journee de prenom avec au moins deux profils`() {
        Locale.setDefault(Locale.forLanguageTag("fr"))
        assertEquals("Ma journée", logScreenTitle(null))
        assertEquals("Ma journée", logScreenTitle("  "))
        assertEquals("Journée de Léa", logScreenTitle("Léa"))
        Locale.setDefault(Locale.forLanguageTag("en"))
        assertEquals("My day", logScreenTitle(null))
        assertEquals("Lea's day", logScreenTitle("Lea"))
        Locale.setDefault(Locale.forLanguageTag("es"))
        assertEquals("Día de Lea", logScreenTitle("Lea"))
        Locale.setDefault(Locale.forLanguageTag("de"))
        assertEquals("Tag von Lea", logScreenTitle("Lea"))
    }

    @Test
    fun `avec un seul profil le titre reste Ma journee`() {
        assertNull(stateOf(listOf(main)).logTitleName())
        assertNull(stateOf(emptyList()).logTitleName())
    }

    @Test
    fun `avec deux profils le prenom du profil actif est dans le titre`() {
        val settings = AppSettings(onboarded = true, myShareName = "Camille")
        val namedMain = Profile(Profile.MAIN_ID, "Camille", 0, -1)
        assertEquals("Léa", stateOf(listOf(namedMain, lea), activeId = "lea1").logTitleName())
        assertEquals("Camille", stateOf(listOf(namedMain, lea), settings = settings).logTitleName())
    }

    @Test
    fun `le profil principal sans prenom garde Ma journee meme avec deux profils`() {
        // Sans prénom, le profil principal s'appelle « Moi » faute de mieux : « Journée de Moi » serait étrange.
        assertNull(stateOf(listOf(main, lea)).logTitleName())
        assertEquals("Léa", stateOf(listOf(main, lea), activeId = "lea1").logTitleName())
    }

    @Test
    fun `les rappels de pilule ne comptent que pour le profil principal`() {
        assertTrue(stateOf(listOf(main, lea)).remindersApplyToActiveProfile)
        assertFalse(stateOf(listOf(main, lea), activeId = "lea1").remindersApplyToActiveProfile)
    }

    // Bloc Mesures

    @Test
    fun `temperature et poids forment un seul bloc place a la premiere des deux`() {
        val shown = listOf(LogSection.SYMPTOMS, LogSection.WEIGHT, LogSection.MOOD, LogSection.TEMPERATURE, LogSection.NOTE)
        assertEquals(LogSection.WEIGHT, measuresAnchor(shown))
        assertEquals(listOf(LogSection.WEIGHT, LogSection.TEMPERATURE), shownMeasures(shown))
        // Une seule mesure montrée : le bloc existe avec elle seule.
        assertEquals(LogSection.TEMPERATURE, measuresAnchor(listOf(LogSection.MOOD, LogSection.TEMPERATURE)))
        assertEquals(listOf(LogSection.TEMPERATURE), shownMeasures(listOf(LogSection.MOOD, LogSection.TEMPERATURE)))
        // Aucune mesure : pas de bloc.
        assertNull(measuresAnchor(listOf(LogSection.MOOD, LogSection.NOTE)))
        assertEquals(emptyList(), shownMeasures(listOf(LogSection.MOOD, LogSection.NOTE)))
    }

    @Test
    fun `seules la temperature et le poids sont des mesures`() {
        assertEquals(setOf(LogSection.TEMPERATURE, LogSection.WEIGHT), LogSection.entries.filter { isMeasure(it) }.toSet())
    }

    @Test
    fun `les medicaments ne sont plus dans les mesures`() {
        val day = DayLog(today, medications = setOf(MedicationKind.entries.first()))
        assertFalse(hasMeasures(day))
        assertEquals(nothingLogged(), measuresSummary(day))
        assertEquals(MedicationKind.entries.first().label, medicationsSummary(day))
        assertEquals(nothingLogged(), medicationsSummary(DayLog(today)))
        val both = DayLog(today, weight = 61.5f, basalTemperature = 36.6f, medications = setOf(MedicationKind.entries.first()))
        assertTrue(hasMeasures(both))
        assertTrue(measuresSummary(both).contains("kg"))
        assertTrue(measuresSummary(both).contains("°C"))
        assertFalse(measuresSummary(both).contains(MedicationKind.entries.first().label))
    }

    // Textes

    @Test
    fun `chaque section a un titre dans les six langues`() {
        val titles = listOf("fr", "en", "pl", "uk", "es", "de").map { code ->
            Locale.setDefault(Locale.forLanguageTag(code))
            LogSection.entries.map { it.title }.also { list ->
                list.forEach { assertTrue(it.isNotBlank(), "$code : titre vide") }
                assertEquals(list.size, list.toSet().size, "$code : titres en double")
            }
        }
        // Les six langues sont bien distinctes (aucun repli sur l'anglais par oubli).
        assertNotEquals(titles[0], titles[1])
        assertNotEquals(titles[1], titles[2])
        assertNotEquals(titles[1], titles[3])
        assertNotEquals(titles[1], titles[4])
        assertNotEquals(titles[1], titles[5])
    }

    @Test
    fun `la saisie utilise Medicaments et Mesures comme titres distincts`() {
        Locale.setDefault(Locale.forLanguageTag("fr"))
        assertEquals("Médicaments", LogSection.MEDICATIONS.title)
        assertEquals("Mesures", measuresTitle())
        assertEquals("Choisir ce que je note", chooseSectionsLabel())
        Locale.setDefault(Locale.forLanguageTag("en"))
        assertEquals("Choose what I log", chooseSectionsLabel())
    }

    @Test
    fun `les textes ajoutes ne contiennent aucun tiret cadratin`() {
        listOf("fr", "en", "pl", "uk", "es", "de").forEach { code ->
            Locale.setDefault(Locale.forLanguageTag(code))
            val texts = LogSection.entries.map { it.title } + listOf(
                measuresTitle(), chooseSectionsLabel(), chooseSectionsExplanation(), shownBecauseOfDataLabel(),
                restoreDefaultSectionsLabel(), logScreenTitle(null), logScreenTitle("Léa"),
            )
            texts.forEach { assertFalse(it.contains('\u2014'), "$code : $it") }
        }
    }
}
