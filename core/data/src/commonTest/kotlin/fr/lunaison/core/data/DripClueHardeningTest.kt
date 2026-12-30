package fr.lunaison.core.data

import fr.lunaison.core.model.CervicalMucus
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.MucusFeeling
import fr.lunaison.core.model.Symptom
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DripClueHardeningTest {

    @Test
    fun `drip mappe les deux criteres de glaire et exclut les deux si mucus exclude`() {
        val csv = "date,bleeding.value,bleeding.exclude,mucus.feeling,mucus.texture,mucus.exclude,note.value\n" +
            "2026-06-01,,,2,1,false,\n" +
            "2026-06-02,,,3,2,false,\n" +
            "2026-06-03,,,0,0,false,\n" +
            "2026-06-04,,,1,,false,\n" +
            "2026-06-05,,,3,2,true,Note conservee\n"

        val (logs, skipped) = DripCsvImporter.parse(csv)
        assertEquals(0, skipped)
        val byDate = logs.associateBy { it.date }
        assertEquals(MucusFeeling.MOIST, byDate.getValue(LocalDate(2026, 6, 1)).mucusFeeling)
        assertEquals(CervicalMucus.CREAMY, byDate.getValue(LocalDate(2026, 6, 1)).mucus)
        assertEquals(MucusFeeling.SLIPPERY, byDate.getValue(LocalDate(2026, 6, 2)).mucusFeeling)
        assertEquals(CervicalMucus.EGG_WHITE, byDate.getValue(LocalDate(2026, 6, 2)).mucus)
        assertEquals(MucusFeeling.DRY, byDate.getValue(LocalDate(2026, 6, 3)).mucusFeeling)
        assertEquals(MucusFeeling.NOTHING, byDate.getValue(LocalDate(2026, 6, 4)).mucusFeeling)
        assertNull(byDate.getValue(LocalDate(2026, 6, 5)).mucusFeeling)
        assertNull(byDate.getValue(LocalDate(2026, 6, 5)).mucus)
    }

    @Test
    fun `drip supporte point virgule fahrenheit dates hors borne et fusion de doublons`() {
        val csv = "date;bleeding.value;bleeding.exclude;temperature.value;pain.cramps;note.value\n" +
            "2026-06-10;1;false;97.7;true;Premiere\n" +
            "2026-06-10;3;false;;false;Seconde\n" +
            "1899-12-31;2;false;;;Trop tot\n"

        assertTrue(DripCsvImporter.isDripCsv(csv))
        val (logs, skipped) = DripCsvImporter.parse(csv)
        assertEquals(1, skipped)
        val day = logs.single()
        assertEquals(Flow.HEAVY, day.flow)
        assertEquals(36.5f, day.basalTemperature)
        assertEquals(setOf(Symptom.CRAMPS), day.symptoms)
        assertEquals("Premiere · Seconde", day.note)
    }

    @Test
    fun `clue accepte synonymes intensite intervalle epoch et garde NaN`() {
        assertEquals(Flow.HEAVY, ClueKeyMapping.intensityOf("super_heavy"))
        assertEquals(Flow.HEAVY, ClueKeyMapping.intensityOf("medium_heavy"))
        assertEquals(Flow.LIGHT, ClueKeyMapping.intensityOf("very_light"))
        assertEquals(Flow.SPOTTING, ClueKeyMapping.intensityOf("trace"))
        assertNull(ClueKeyMapping.intensityOfNumber(Double.NaN))
        assertNull(ClueKeyMapping.intensityOfNumber(Double.POSITIVE_INFINITY))

        // 2026-01-01 = 1767225600, 2026-01-03 = 1767398400
        val json = """{"period": [{"start": 1767225600, "end": 1767398400}]}"""
        val result = ClueImporter.parse(json)
        assertEquals(
            listOf(LocalDate(2026, 1, 1), LocalDate(2026, 1, 2), LocalDate(2026, 1, 3)),
            result.dayLogs.map { it.date },
        )
    }
}
