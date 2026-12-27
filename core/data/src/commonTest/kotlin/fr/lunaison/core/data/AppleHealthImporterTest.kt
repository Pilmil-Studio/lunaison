package fr.lunaison.core.data

import fr.lunaison.core.model.CervicalMucus
import fr.lunaison.core.model.Flow
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppleHealthImporterTest {

    private val sampleXml = """
        <?xml version="1.0" encoding="UTF-8"?>
        <HealthData locale="fr_FR">
          <Record type="HKCategoryTypeIdentifierMenstrualFlow"
                  startDate="2026-03-01 08:00:00 +0100"
                  value="HKCategoryValueMenstrualFlowLight" />
          <Record type="HKCategoryTypeIdentifierMenstrualFlow"
                  startDate="2026-03-01 20:00:00 +0100"
                  value="HKCategoryValueMenstrualFlowHeavy" />
          <Record type="HKCategoryTypeIdentifierMenstrualFlow"
                  startDate="2026-03-02 09:00:00 +0100"
                  value="HKCategoryValueMenstrualFlowUnspecified" />
          <Record type="HKCategoryTypeIdentifierMenstrualFlow"
                  startDate="2026-03-03 09:00:00 +0100"
                  value="HKCategoryValueMenstrualFlowNone" />
          <Record type="HKCategoryTypeIdentifierIntermenstrualBleeding"
                  startDate="2026-03-14 11:00:00 +0100"
                  value="HKCategoryValueNotApplicable" />
          <Record type="HKQuantityTypeIdentifierBasalBodyTemperature"
                  startDate="2026-03-14 06:30:00 +0100"
                  unit="degC" value="36.64" />
          <Record type="HKQuantityTypeIdentifierBasalBodyTemperature"
                  startDate="2026-03-15 06:30:00 +0100"
                  unit="degF" value="98.24" />
          <Record type="HKCategoryTypeIdentifierCervicalMucusQuality"
                  startDate="2026-03-14 12:00:00 +0100"
                  value="HKCategoryValueCervicalMucusQualityEggWhite" />
          <Record type="HKCategoryTypeIdentifierCervicalMucusQuality"
                  startDate="2026-03-15 12:00:00 +0100"
                  value="HKCategoryValueCervicalMucusQualityCreamy" />
          <Record type="HKCategoryTypeIdentifierMenstrualFlow"
                  startDate="date-invalide"
                  value="HKCategoryValueMenstrualFlowMedium" />
          <Record type="HKQuantityTypeIdentifierBasalBodyTemperature"
                  startDate="2026-03-16 06:30:00 +0100"
                  unit="degC" value="49.0" />
          <Record type="HKQuantityTypeIdentifierStepCount"
                  startDate="2026-03-16 12:00:00 +0100"
                  unit="count" value="5400" />
        </HealthData>
    """.trimIndent()

    @Test
    fun `reconnait le XML Apple Sante`() {
        assertTrue(AppleHealthImporter.isAppleHealthXml(sampleXml))
        assertFalse(AppleHealthImporter.isAppleHealthXml("date;flow;pain\n2026-03-01;LIGHT;NONE"))
    }

    @Test
    fun `parse flux spotting temperatures C et F glaire et ignore les invalides`() {
        val (logs, skipped) = AppleHealthImporter.parse(sampleXml)
        assertEquals(2, skipped)
        val byDate = logs.associateBy { it.date }
        assertEquals(setOf(LocalDate(2026, 3, 1), LocalDate(2026, 3, 2), LocalDate(2026, 3, 14), LocalDate(2026, 3, 15)), byDate.keys)

        assertEquals(Flow.HEAVY, byDate.getValue(LocalDate(2026, 3, 1)).flow)
        assertEquals(Flow.MEDIUM, byDate.getValue(LocalDate(2026, 3, 2)).flow)

        val day14 = byDate.getValue(LocalDate(2026, 3, 14))
        assertEquals(Flow.SPOTTING, day14.flow)
        assertEquals(36.6f, day14.basalTemperature)
        assertEquals(CervicalMucus.EGG_WHITE, day14.mucus)

        val day15 = byDate.getValue(LocalDate(2026, 3, 15))
        assertEquals(null, day15.flow)
        assertEquals(36.8f, day15.basalTemperature)
        assertEquals(CervicalMucus.CREAMY, day15.mucus)
    }

    @Test
    fun `toPreview renvoie source APPLE_HEALTH et refuse les fichiers invalides ou vides`() {
        val preview = AppleHealthImporter.toPreview(sampleXml)
        assertEquals(ImportSource.APPLE_HEALTH, preview.source)
        assertEquals(4, preview.daysCount)
        assertEquals(1, preview.cyclesCount)

        assertFailsWith<UnreadableImportException> { AppleHealthImporter.toPreview("not xml") }
        assertFailsWith<NothingToImportException> { AppleHealthImporter.toPreview("<HealthData></HealthData>") }
    }

    /** Forme d'un vrai export : une DTD de plusieurs Ko précède `<HealthData`. */
    private val longDtd = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<!DOCTYPE HealthData [\n" +
        "<!ELEMENT Record ((MetadataEntry)*)>\n".repeat(300) + "]>\n"

    @Test
    fun `reconnait un export precede d une longue DTD`() {
        val xml = longDtd + sampleXml.substringAfter("?>")
        assertTrue(AppleHealthImporter.isAppleHealthXml(xml))
        assertEquals(AppleHealthImporter.parse(sampleXml), AppleHealthImporter.parse(xml))
    }

    @Test
    fun `la reduction en flux garde les memes journees quelle que soit la coupure`() {
        val xml = longDtd + sampleXml.substringAfter("?>")
        for (size in listOf(1, 7, 100, 65536)) {
            var position = 0
            val reduced = AppleHealthImporter.reduce(1_000_000L) { buffer ->
                if (position >= xml.length) return@reduce -1
                val count = minOf(size, buffer.size, xml.length - position)
                xml.toCharArray(buffer, 0, position, position + count)
                position += count
                count
            }
            assertFalse("StepCount" in reduced)
            assertEquals(AppleHealthImporter.parse(sampleXml), AppleHealthImporter.parse(reduced))
        }
    }

    @Test
    fun `la reduction en flux refuse un fichier au dela du plafond`() {
        assertFailsWith<ImportTooLargeException> { AppleHealthImporter.reduce(10L) { 11 } }
    }
}
