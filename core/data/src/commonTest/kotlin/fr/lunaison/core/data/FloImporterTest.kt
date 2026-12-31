package fr.lunaison.core.data

import fr.lunaison.core.model.CervicalMucus
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.Mood
import fr.lunaison.core.model.Symptom
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FloImporterTest {

    @Test
    fun `detection JSON Flo ne capture ni PeriodCalendar ni Clue generique`() {
        assertTrue(FloImporter.isFloJson("""{"operational_data": []}"""))
        assertTrue(FloImporter.isFloJson("""{"period_start": "2026-01-01", "period_end": "2026-01-04"}"""))
        assertFalse(FloImporter.isFloJson("""{"entryList": [{"entrydatekey": 20250106, "flow": 3}]}"""))
        assertFalse(FloImporter.isFloJson("""{"2026-01-01": {"period": "heavy"}}"""))
        assertFalse(FloImporter.isFloJson("pas du json"))
    }

    @Test
    fun `detection CSV Flo distincte de drip et Lunaison`() {
        assertTrue(FloImporter.isFloCsv("Date,Cycle day,Flow,Symptoms,Notes\n2026-01-01,1,heavy,cramps,test"))
        assertTrue(FloImporter.isFloCsv("period_start,period_end,flow\n2026-01-01,2026-01-04,medium"))
        assertFalse(FloImporter.isFloCsv(LunaisonRepository.CSV_HEADER + "\n2026-01-01;HEAVY;;;;;;;;;;;;;"))
        assertFalse(FloImporter.isFloCsv("date,bleeding.value,bleeding.exclude\n2026-01-01,2,false"))
    }

    @Test
    fun `parse JSON Flo avec intervalles symptomes temperature Fahrenheit et valeurs inconnues`() {
        val json = """
            {
              "flo_version": "9.1",
              "operational_data": [
                {"period_start": "2026-03-01", "period_end": "2026-03-03", "flow": "heavy"},
                {"period_start": "2026-03-10", "period_end": "2026-03-08", "flow": "light"},
                {"date": "2026-03-02", "flow": "light", "symptoms": ["cramps", "inconnu_symptome"], "moods": ["calm"], "note": "Note Flo"},
                {"date": "2026-03-12", "basal_temperature": 97.7, "discharge": "egg_white"},
                {"date": "1850-01-01", "flow": "heavy"}
              ]
            }
        """.trimIndent()
        val preview = FloImporter.toPreviewJson(json)
        assertEquals(ImportSource.FLO, preview.source)
        assertEquals(4, preview.daysCount)
        assertEquals(2, preview.skippedCount)
        assertEquals(1, preview.unknownValues)

        val byDate = preview.dayLogs.associateBy { it.date }
        assertEquals(Flow.HEAVY, byDate.getValue(LocalDate(2026, 3, 2)).flow)
        assertEquals(setOf(Symptom.CRAMPS), byDate.getValue(LocalDate(2026, 3, 2)).symptoms)
        assertEquals(setOf(Mood.CALM), byDate.getValue(LocalDate(2026, 3, 2)).moods)
        assertEquals("Note Flo", byDate.getValue(LocalDate(2026, 3, 2)).note)
        assertEquals(36.5f, byDate.getValue(LocalDate(2026, 3, 12)).basalTemperature)
        assertEquals(CervicalMucus.EGG_WHITE, byDate.getValue(LocalDate(2026, 3, 12)).mucus)
    }

    @Test
    fun `parse CSV Flo avec fusion doublons et point virgule`() {
        val csv = """
            Date;Cycle day;Flow;Temperature;Discharge;Symptoms;Moods;Notes
            2026-04-01;1;light;36,4;;cramps;anxious;"Premiere note"
            2026-04-01;1;heavy;;sticky;headache;calm;"Seconde note"
            2026-04-02;2;none;;;;;
            bad-date;3;medium;;;;;
        """.trimIndent()
        val preview = FloImporter.toPreviewCsv(csv)
        assertEquals(ImportSource.FLO, preview.source)
        assertEquals(1, preview.daysCount)
        assertEquals(2, preview.skippedCount)
        val day = preview.dayLogs.single()
        assertEquals(Flow.HEAVY, day.flow)
        assertEquals(36.4f, day.basalTemperature)
        assertEquals(CervicalMucus.STICKY, day.mucus)
        assertEquals(setOf(Symptom.CRAMPS, Symptom.HEADACHE), day.symptoms)
        assertEquals(setOf(Mood.ANXIOUS, Mood.CALM), day.moods)
        assertEquals("Premiere note · Seconde note", day.note)
    }

    @Test
    fun `parse JSON Flo profond et erreurs typees`() {
        val deep = "[".repeat(120) + "]".repeat(120)
        assertTrue(FloImporter.parseJson(deep).dayLogs.isEmpty())
        assertFailsWith<UnreadableImportException> { FloImporter.toPreviewJson("{invalide") }
        assertFailsWith<NothingToImportException> { FloImporter.toPreviewJson("""{"flo_version": "9"}""") }
    }

    @Test
    fun `previewAuto preserve les anciens CSV Lunaison a 6 14 et 15 colonnes`() {
        val csv6 = "date;flow;pain;symptoms;moods;medication\n2026-01-01;HEAVY;STRONG;CRAMPS;CALM;true"
        val csv14 = "date;flow;pain;symptoms;moods;medication;mucus;temperature;pill;medications;weight;intimacy;libido;note\n" +
            "2026-01-02;MEDIUM;MODERATE;FATIGUE;TIRED;true;CREAMY;36.5;true;ibuprofene;62.4;true;LOW;note"
        val csv15 = LunaisonRepository.CSV_HEADER + "\n" +
            "2026-01-03;LIGHT;MILD;HEADACHE;ANXIOUS;false;DRY;36.3;false;;62.0;false;MEDIUM;essai;"

        listOf(csv6, csv14, csv15).forEach { content ->
            assertFalse(FloImporter.isFloCsv(content))
            val preview = previewCsv(content)
            assertEquals(ImportSource.LUNAISON_CSV, preview.source)
        }
        val day14 = previewCsv(csv14).dayLogs.single()
        assertEquals(62.4f, day14.weight)
        assertTrue(day14.medicationTaken)
        assertTrue(day14.pain != null)
        assertTrue(day14.libido != null)

        assertFalse(FloImporter.isFloCsv("\"date\",\"flow\",\"pain\",\"symptoms\",\"moods\",\"note\"\n\"2026-01-01\",\"HEAVY\",\"MILD\",\"\",\"\",\"\""))
    }

    @Test
    fun `n invente pas de regles pour objets non typiques flow none ou metadonnees`() {
        val json = """
            {
              "flo_version": "9.2",
              "operational_data": [
                {"type": "pregnancy", "start": "2026-01-01", "end": "2026-01-20"},
                {"type": "subscription", "start_date": "2026-02-01", "end_date": "2026-02-15"},
                {"period_start": "2026-03-01", "period_end": "2026-03-03", "flow": "none"},
                {"date": "2026-03-05", "type": "period", "value": "none"},
                {"created_at": "2026-03-06T12:00:00Z", "note": "meta"},
                {"timestamp": "2026-03-09", "flow": "heavy"},
                {"date": "2026-03-07", "category": "categorie_inconnue"},
                {"category": "symptom", "timestamp": "2026-03-08", "value": "cramps"}
              ]
            }
        """.trimIndent()
        val result = FloImporter.parseJson(json)
        assertEquals(1, result.dayLogs.size)
        assertEquals(LocalDate(2026, 3, 8), result.dayLogs.single().date)
        assertEquals(setOf(Symptom.CRAMPS), result.dayLogs.single().symptoms)
        assertTrue(result.unknownValues >= 1)
        assertTrue(result.skippedCount >= 1)

        val csvNone = """
            period_start,period_end,flow
            2026-04-01,2026-04-04,none
        """.trimIndent()
        val csvResult = FloImporter.parseCsv(csvNone)
        assertTrue(csvResult.dayLogs.isEmpty())
        assertEquals(1, csvResult.skippedCount)
    }
}
