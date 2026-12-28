package fr.lunaison.core.data

import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class AppleHealthFileImportTest {

    private val cacheDir: File = createTempDirectory("cache").toFile()

    @AfterTest
    fun cleanUp() {
        cacheDir.deleteRecursively()
    }

    private val flow = """<Record type="HKCategoryTypeIdentifierMenstrualFlow" startDate="2026-03-01 08:00:00 +0100" value="HKCategoryValueMenstrualFlowLight"/>"""
    private val steps = """<Record type="HKQuantityTypeIdentifierStepCount" startDate="2026-03-01 09:00:00 +0100" unit="count" value="12"/>"""

    /** `ZipOutputStream` écrit des descripteurs de données : les tailles ne sont pas dans l'en-tête local. */
    private fun zip(vararg entries: Pair<String, String>): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            entries.forEach { (name, content) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.toByteArray())
                zip.closeEntry()
            }
        }
        return out.toByteArray()
    }

    @Test
    fun `un export plus gros que la limite est reduit et le temporaire supprime`() {
        val xml = "<HealthData>" + steps.repeat(2_000) + flow + "</HealthData>"
        val archive = zip("apple_health_export/export_cda.xml" to "<ClinicalDocument/>", "apple_health_export/exportation.xml" to xml)

        for (file in listOf(xml.toByteArray(), archive)) {
            val bytes = file.inputStream().readImportBytes(cacheDir, maxBytes = 1_024)
            assertEquals(1, previewAuto(bytes).daysCount)
            assertEquals(emptyList(), cacheDir.list().orEmpty().toList())
        }
    }

    @Test
    fun `un autre fichier est renvoye tel quel`() {
        val csv = "date;flow\n2026-03-01;LIGHT".toByteArray()
        val archive = zip("donnees.json" to "{}")
        for (file in listOf(csv, archive)) {
            assertContentEquals(file, file.inputStream().readImportBytes(cacheDir, maxBytes = 1_024))
        }
        assertEquals(emptyList(), cacheDir.list().orEmpty().toList())
    }

    @Test
    fun `le nettoyage ne supprime que les temporaires d import`() {
        File(cacheDir, "import-123.tmp").writeText("x")
        File(cacheDir, "autre.tmp").writeText("x")
        deleteImportLeftovers(cacheDir)
        assertEquals(listOf("autre.tmp"), cacheDir.list().orEmpty().toList())
    }
}
