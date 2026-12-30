package fr.lunaison.ui.backup

import fr.pilmil.core.platform.backup.BackupVault

internal const val PILMIL_HEADER_LENGTH = 39
internal const val PILMIL_VERSION_BYTE: Byte = 1
internal val PILMIL_MAGIC_BYTES: ByteArray = "PILMIL".encodeToByteArray()

internal expect fun platformBackupVault(iterations: Int = 2_000): BackupVault

internal fun isPilmilV1Container(bytes: ByteArray): Boolean =
    bytes.size > PILMIL_HEADER_LENGTH &&
        PILMIL_MAGIC_BYTES.indices.all { bytes[it] == PILMIL_MAGIC_BYTES[it] } &&
        bytes[PILMIL_MAGIC_BYTES.size] == PILMIL_VERSION_BYTE
