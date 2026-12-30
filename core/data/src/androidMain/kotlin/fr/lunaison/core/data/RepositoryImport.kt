package fr.lunaison.core.data

import java.io.File
import java.io.InputStream
import java.util.zip.ZipException
import java.util.zip.ZipFile

/*
 * Lecture des sauvegardes d'autres applis (archive Zip, JSON, CSV). Elle s'appuie sur le décompresseur de la JVM :
 * elle reste donc propre à Android, l'application d'origine (Period Calendar) n'existant pas sur iOS.
 *
 * Aucune de ces fonctions n'écrit : elles produisent un [ImportPreview]. L'écriture passe par [planImport] puis
 * [applyImport], qui conservent toujours les journées déjà notées.
 */

private fun PeriodCalendarImportResult.toPreview(): ImportPreview =
    ImportPreview.of(
        source = ImportSource.PERIOD_CALENDAR,
        dayLogs = dayLogs.filter { !it.isEmpty },
        baseline = baseline,
    ).copy(cyclesCount = cyclesCount)

/** Aperçu d'une archive Zip du Calendrier des règles (Period Calendar), avec mot de passe optionnel. */
fun previewPeriodCalendarZip(bytes: ByteArray, password: String? = null): ImportPreview =
    PeriodCalendarImporter.importFromZip(bytes, password).toPreview()

/** Aperçu d'un export JSON brut du Calendrier des règles (Period Calendar). */
fun previewPeriodCalendarJson(jsonContent: String): ImportPreview =
    PeriodCalendarImporter.importFromTexts(dayEntriesJson = jsonContent).toPreview()

/** Reconnaît le format (Zip Apple Santé, Flo ou Calendrier, XML Apple Santé, JSON Flo ou Calendrier, CSV Lunaison, drip. ou Flo) et en fait un aperçu, sans rien écrire. */
actual fun previewAuto(bytes: ByteArray, password: String?): ImportPreview {
    if (PeriodCalendarImporter.isZip(bytes)) {
        val entries = PeriodCalendarImporter.extractZip(bytes, password)
        val appleXml = entries.values.firstOrNull { AppleHealthImporter.isAppleHealthXml(it) }
        if (appleXml != null) return AppleHealthImporter.toPreview(appleXml)
        val floJson = entries.values.firstOrNull { FloImporter.isFloJson(it) }
        if (floJson != null) return FloImporter.toPreviewJson(floJson)
        val floCsv = entries.values.firstOrNull { FloImporter.isFloCsv(it) }
        if (floCsv != null) return FloImporter.toPreviewCsv(floCsv)
        return previewPeriodCalendarZip(bytes, password)
    }
    val text = String(bytes, Charsets.UTF_8).trimStart('\uFEFF').trim()
    if (text.startsWith("<") || AppleHealthImporter.isAppleHealthXml(text)) return AppleHealthImporter.toPreview(text)
    if (text.startsWith("{") || text.startsWith("[")) {
        return if (FloImporter.isFloJson(text)) FloImporter.toPreviewJson(text) else previewPeriodCalendarJson(text)
    }
    return previewCsv(text)
}

/** Limites d'un export Apple Santé : toutes les mesures de santé y sont, pas seulement le cycle. */
private const val MAX_APPLE_ZIP_BYTES = 1024L * 1024 * 1024
private const val MAX_APPLE_XML_CHARS = 4L * 1024 * 1024 * 1024
private const val TEMP_PREFIX = "import-"
private const val TEMP_SUFFIX = ".tmp"

/** Supprime les copies temporaires laissées par un import interrompu. */
fun deleteImportLeftovers(cacheDir: File) {
    cacheDir.listFiles { _, name -> name.startsWith(TEMP_PREFIX) && name.endsWith(TEMP_SUFFIX) }?.forEach { it.delete() }
}

/**
 * Lit un fichier choisi pour l'import. Un export Apple Santé (XML ou ZIP) est parcouru en flux et réduit à ses
 * enregistrements du cycle ; tout autre fichier est renvoyé tel quel, dans la limite de [maxBytes].
 * Un ZIP passe par une copie temporaire dans [cacheDir] (stockage privé), supprimée avant le retour.
 */
fun InputStream.readImportBytes(cacheDir: File, maxBytes: Int): ByteArray {
    val input = buffered(AppleHealthImporter.HEAD_CHARS)
    input.mark(AppleHealthImporter.HEAD_CHARS)
    val head = input.readAtMost(AppleHealthImporter.HEAD_CHARS)
    input.reset()

    if (!PeriodCalendarImporter.isZip(head)) {
        val text = String(head, Charsets.UTF_8).trimStart('\uFEFF').trimStart()
        if (text.startsWith("<") && AppleHealthImporter.isAppleHealthXml(text)) return reduceAppleXml(input)
        return input.readWithin(maxBytes)
    }
    // Une archive chiffrée n'est pas un export Apple Santé : inutile de la copier.
    if (PeriodCalendarImporter.isEncryptedZip(head)) return input.readWithin(maxBytes)

    // Restes éventuels d'un import interrompu par l'arrêt de l'appli.
    deleteImportLeftovers(cacheDir)
    val temp = File.createTempFile(TEMP_PREFIX, TEMP_SUFFIX, cacheDir)
    try {
        temp.outputStream().use { out ->
            val buffer = ByteArray(64 * 1024)
            var total = 0L
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                total += count
                if (total > MAX_APPLE_ZIP_BYTES) throw ImportTooLargeException()
                out.write(buffer, 0, count)
            }
        }
        return reduceAppleZip(temp) ?: temp.inputStream().use { it.readWithin(maxBytes) }
    } finally {
        temp.delete()
    }
}

/** `null` si l'archive ne contient pas d'export Apple Santé. L'entrée est reconnue à son contenu, pas à son nom. */
private fun reduceAppleZip(file: File): ByteArray? = try {
    ZipFile(file).use { zip ->
        val entry = zip.entries().asSequence()
            .filter { !it.isDirectory && it.name.endsWith(".xml", ignoreCase = true) }
            .firstOrNull { candidate ->
                val head = zip.getInputStream(candidate).use { it.readAtMost(AppleHealthImporter.HEAD_CHARS) }
                val text = String(head, Charsets.UTF_8)
                "<HealthData" in text || "<!DOCTYPE HealthData" in text
            }
        entry?.let { found -> zip.getInputStream(found).use { reduceAppleXml(it) } }
    }
} catch (e: ZipException) {
    // Répertoire central illisible : les importeurs habituels diront ce qu'ils en font.
    null
}

private fun reduceAppleXml(input: InputStream): ByteArray {
    val reader = input.reader(Charsets.UTF_8)
    return AppleHealthImporter.reduce(MAX_APPLE_XML_CHARS) { reader.read(it) }.toByteArray(Charsets.UTF_8)
}

private fun InputStream.readAtMost(count: Int): ByteArray {
    val bytes = ByteArray(count)
    var size = 0
    while (size < count) {
        val read = read(bytes, size, count - size)
        if (read < 0) break
        size += read
    }
    return bytes.copyOf(size)
}

private fun InputStream.readWithin(maxBytes: Int): ByteArray {
    val bytes = readAtMost(maxBytes + 1)
    if (bytes.size > maxBytes) throw ImportTooLargeException()
    return bytes
}
