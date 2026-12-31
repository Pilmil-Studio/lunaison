package fr.lunaison.core.data

/**
 * Lit un fichier d'une autre appli de suivi (archive Zip, JSON ou CSV) et en fait un aperçu, SANS rien écrire.
 * L'écriture passe ensuite par [planImport] puis [applyImport] : les journées déjà notées ne sont jamais modifiées.
 *
 * Android et iOS : CSV Lunaison et drip. Android accepte aussi les archives Zip et JSON du Calendrier des règles.
 * Lève `PasswordRequiredException` ou `InvalidPasswordException` pour une archive chiffrée,
 * [UnsupportedEncryptionException], [UnreadableImportException] ou [NothingToImportException].
 */
expect fun previewAuto(bytes: ByteArray, password: String? = null): ImportPreview

internal fun previewCsv(content: String): ImportPreview {
    if (DripCsvImporter.isDripCsv(content)) {
        val (logs, skipped) = DripCsvImporter.parse(content)
        return ImportPreview.of(ImportSource.DRIP_CSV, logs, skippedCount = skipped)
    }
    if (FloImporter.isFloCsv(content)) {
        return FloImporter.toPreviewCsv(content)
    }
    return previewLunaisonCsv(content)
}
