package fr.lunaison.core.data

import fr.lunaison.core.model.tr

private val PILMIL_MAGIC = "PILMIL".encodeToByteArray()

actual fun previewAuto(bytes: ByteArray, password: String?): ImportPreview {
    require(!(bytes.size >= PILMIL_MAGIC.size && PILMIL_MAGIC.indices.all { bytes[it] == PILMIL_MAGIC[it] })) {
        tr(
            "Ce fichier est une sauvegarde .pilmil : utilisez « Restaurer une sauvegarde ».",
            "This file is a .pilmil backup: use \"Restore a backup\".",
            pl = "To jest kopia .pilmil: użyj „Przywróć kopię zapasową”.",
            uk = "Це резервна копія .pilmil: скористайтеся «Відновити резервну копію».",
            es = "Este archivo es una copia .pilmil: usa «Restaurar una copia».",
            de = "Diese Datei ist eine .pilmil-Sicherung: nutze „Sicherung wiederherstellen“.",
        )
    }
    val text = bytes.decodeToString().trimStart('\uFEFF').trim()
    if (text.startsWith("<") || AppleHealthImporter.isAppleHealthXml(text)) return AppleHealthImporter.toPreview(text)
    if (text.startsWith("{") || text.startsWith("[")) {
        return if (FloImporter.isFloJson(text)) FloImporter.toPreviewJson(text) else ClueImporter.toPreview(listOf(text))
    }
    return previewCsv(text)
}
