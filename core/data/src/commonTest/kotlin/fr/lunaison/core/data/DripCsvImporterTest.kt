package fr.lunaison.core.data

import fr.lunaison.core.model.CervicalMucus
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.IntimacyKind
import fr.lunaison.core.model.Libido
import fr.lunaison.core.model.Mood
import fr.lunaison.core.model.Symptom
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DripCsvImporterTest {

    private val dripHeader =
        "date,temperature.value,temperature.exclude,temperature.time,temperature.note," +
            "bleeding.value,bleeding.exclude,mucus.feeling,mucus.texture,mucus.value,mucus.exclude," +
            "cervix.opening,cervix.firmness,cervix.position,cervix.exclude,note.value,desire.value," +
            "sex.solo,sex.partner,sex.condom,sex.pill,sex.iud,sex.patch,sex.ring,sex.implant," +
            "sex.diaphragm,sex.none,sex.other,sex.note," +
            "pain.cramps,pain.ovulationPain,pain.headache,pain.backache,pain.nausea," +
            "pain.tenderBreasts,pain.migraine,pain.other,pain.note," +
            "mood.happy,mood.sad,mood.stressed,mood.balanced,mood.fine,mood.anxious," +
            "mood.energetic,mood.fatigue,mood.angry,mood.other,mood.note"

    @Test
    fun detectsDripCsvVsLunaisonCsv() {
        assertTrue(DripCsvImporter.isDripCsv(dripHeader))
        assertFalse(DripCsvImporter.isDripCsv(LunaisonRepository.CSV_HEADER))
        assertFalse(DripCsvImporter.isDripCsv(""))
    }

    @Test
    fun parsesSyntheticExportRow() {
        val csv = "$dripHeader\n" +
            "2025-01-03,36.6,false,15:43,,2,false,,,,,,,,,Note fictive,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,"

        val (logs, skipped) = DripCsvImporter.parse(csv)
        assertEquals(0, skipped)
        assertEquals(1, logs.size)

        val day = logs.single()
        assertEquals(LocalDate(2025, 1, 3), day.date)
        assertEquals(36.6f, day.basalTemperature)
        assertEquals(Flow.MEDIUM, day.flow)
        assertEquals("Note fictive", day.note)
    }

    @Test
    fun parsesRichSymptothermalAndSymptomsRowWithQuotedNote() {
        val csv = "$dripHeader\n" +
            "2026-12-01,36.4,false,07:00,,1,false,3,2,4,false,,,,,\"Note, avec \"\"guillemets\"\"\",2," +
            "false,true,true,true,false,false,false,false,false,false,false,," +
            "true,false,true,false,false,true,false,false,," +
            "true,false,false,true,false,true,false,true,false,false,\n" +
            "bad-date,36.5,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,\n" +
            "2026-12-03,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,"

        val (logs, skipped) = DripCsvImporter.parse(csv)
        assertEquals(2, skipped)
        assertEquals(1, logs.size)

        val day = logs.single()
        assertEquals(LocalDate(2026, 12, 1), day.date)
        assertEquals(Flow.LIGHT, day.flow)
        assertEquals(36.4f, day.basalTemperature)
        assertEquals(CervicalMucus.EGG_WHITE, day.mucus)
        assertEquals(Libido.HIGH, day.libido)
        assertEquals(setOf(IntimacyKind.PROTECTED), day.intimacy)
        assertFalse(day.medicationTaken)
        assertEquals(null, day.pillStatus)
        assertEquals(null, day.pain)
        assertEquals(
            setOf(Symptom.CRAMPS, Symptom.HEADACHE, Symptom.BREAST_TENDERNESS, Symptom.FATIGUE),
            day.symptoms,
        )
        assertEquals(
            setOf(Mood.HAPPY, Mood.CALM, Mood.ANXIOUS, Mood.LOW_ENERGY),
            day.moods,
        )
        assertEquals("Note, avec \"guillemets\"", day.note)
    }

    @Test
    fun skipsExcludedMeasurementsButKeepsOtherFields() {
        val csv = "date,bleeding.value,bleeding.exclude,temperature.value,temperature.exclude," +
            "mucus.feeling,mucus.texture,mucus.value,mucus.exclude,note.value\n" +
            "2025-01-01,3,true,36.6,true,3,2,4,true,Note fictive\n" +
            "2025-01-02,2,true,,,,,,,"

        val (logs, skipped) = DripCsvImporter.parse(csv)
        assertEquals(1, skipped)
        val day = logs.single()
        assertEquals("Note fictive", day.note)
        assertEquals(null, day.flow)
        assertEquals(null, day.basalTemperature)
        assertEquals(null, day.mucus)
    }

    @Test
    fun distinguishesCreamyMucusFromEggWhite() {
        val csv = "date,bleeding.value,bleeding.exclude,mucus.feeling,mucus.texture,mucus.value\n" +
            "2025-01-01,,,1,1,3\n" +
            "2025-01-02,,,1,2,4\n" +
            "2025-01-03,,,2,0,2"

        assertTrue(DripCsvImporter.isDripCsv(csv))
        val (logs, skipped) = DripCsvImporter.parse(csv)
        assertEquals(0, skipped)
        assertEquals(listOf(CervicalMucus.CREAMY, CervicalMucus.EGG_WHITE, CervicalMucus.DRY), logs.map { it.mucus })
    }

    @Test
    fun keepsDoubledQuotesInUnquotedDripNotes() {
        fun unquotedNote(value: String) = value.replace("\"", "\"\"")
        val notes = listOf("dit \"bonjour\"", "\"bonjour\"", "\"\"bonjour\"\"", "\"")
        val csv = "date,bleeding.value,bleeding.exclude,note.value\n" +
            notes.mapIndexed { index, note -> "2025-01-0${index + 1},,,${unquotedNote(note)}" }.joinToString("\n")

        val (logs, skipped) = DripCsvImporter.parse(csv)
        assertEquals(0, skipped)
        assertEquals(notes, logs.map { it.note })
    }
}
