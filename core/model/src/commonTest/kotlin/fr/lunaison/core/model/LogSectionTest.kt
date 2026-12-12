package fr.lunaison.core.model

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LogSectionTest {

    private val day = LocalDate(2026, 11, 4)

    @Test
    fun `les identifiants sont stables et uniques`() {
        assertEquals(
            listOf("symptoms", "mood", "mucus", "pill", "intimacy", "medications", "temperature", "weight", "context", "note", "energy", "sleep", "stress", "mental_load"),
            LogSection.entries.map { it.id },
        )
        assertEquals(LogSection.entries.size, LogSection.entries.map { it.id }.toSet().size)
        LogSection.entries.forEach { assertEquals(it, LogSection.fromId(it.id)) }
        assertNull(LogSection.fromId("flow"))
        assertNull(LogSection.fromId("pain"))
    }

    @Test
    fun `une chaine vide ou absente ne contient aucun choix`() {
        assertEquals(emptyMap(), LogSection.parseChoices(""))
        assertEquals(emptyMap(), LogSection.parseChoices(null))
        assertEquals("", LogSection.encodeChoices(emptyMap()))
    }

    @Test
    fun `les choix s'ecrivent avec un tiret pour une section masquee et se relisent`() {
        val choices = mapOf(LogSection.WEIGHT to true, LogSection.MOOD to false, LogSection.MUCUS to true)
        // Toujours dans l'ordre d'affichage par défaut, quel que soit l'ordre d'insertion.
        val raw = LogSection.encodeChoices(choices)
        assertEquals("-mood,mucus,weight", raw)
        assertEquals(choices, LogSection.parseChoices(raw))
    }

    @Test
    fun `les jetons inconnus ou abimes sont ignores et le dernier doublon gagne`() {
        assertEquals(
            mapOf(LogSection.NOTE to false, LogSection.CONTEXT to true),
            LogSection.parseChoices(" inconnue , ,-flow,context,-,note,-note,,pain"),
        )
        assertEquals(mapOf(LogSection.NOTE to true), LogSection.parseChoices("-note,note"))
    }

    @Test
    fun `chaque section reconnait sa donnee dans une journee`() {
        val empty = DayLog(day)
        LogSection.entries.forEach { assertFalse(it.hasData(empty), it.id) }
        assertTrue(LogSection.SYMPTOMS.hasData(empty.copy(symptoms = setOf(Symptom.FATIGUE))))
        assertTrue(LogSection.MOOD.hasData(empty.copy(moods = setOf(Mood.CALM))))
        assertTrue(LogSection.MUCUS.hasData(empty.copy(mucus = CervicalMucus.DRY)))
        assertTrue(LogSection.PILL.hasData(empty.copy(pillStatus = PillStatus.TAKEN)))
        assertTrue(LogSection.INTIMACY.hasData(empty.copy(libido = Libido.entries.first())))
        assertTrue(LogSection.INTIMACY.hasData(empty.copy(intimacy = setOf(IntimacyKind.entries.first()))))
        assertTrue(LogSection.MEDICATIONS.hasData(empty.copy(medications = setOf(MedicationKind.entries.first()))))
        assertTrue(LogSection.TEMPERATURE.hasData(empty.copy(basalTemperature = 36.5f)))
        assertTrue(LogSection.WEIGHT.hasData(empty.copy(weight = 60f)))
        assertTrue(LogSection.CONTEXT.hasData(empty.copy(tags = setOf(DayTag.entries.first()))))
        assertTrue(LogSection.NOTE.hasData(empty.copy(note = "bonjour")))
        // Une note faite d'espaces n'est pas une donnée, comme dans DayLog.isEmpty.
        assertFalse(LogSection.NOTE.hasData(empty.copy(note = "   ")))
    }

    @Test
    fun `toute donnee d'une journee non vide est reconnue par une section ou par regles et douleur`() {
        // Règles et douleur sont toujours visibles ; le reste de la journée doit appartenir à une section activable.
        val onlyOptional = DayLog(
            day,
            symptoms = setOf(Symptom.FATIGUE), moods = setOf(Mood.CALM), note = "n", pillStatus = PillStatus.TAKEN,
            medications = setOf(MedicationKind.entries.first()), weight = 60f, intimacy = setOf(IntimacyKind.entries.first()),
            libido = Libido.entries.first(), mucus = CervicalMucus.DRY, basalTemperature = 36.5f, tags = setOf(DayTag.entries.first()),
            wellbeing = Wellbeing.entries.associateWith { 3 },
        )
        assertEquals(LogSection.entries.toSet(), LogSection.entries.filter { it.hasData(onlyOptional) }.toSet())
    }
}
