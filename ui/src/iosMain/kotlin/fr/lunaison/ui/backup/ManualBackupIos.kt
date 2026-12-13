@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package fr.lunaison.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import fr.lunaison.core.data.BackupRestoreSummary
import fr.lunaison.core.designsystem.LunaButton
import fr.lunaison.core.designsystem.LunaButtonStyle
import fr.pilmil.core.platform.backup.InvalidPassphraseException
import fr.pilmil.core.platform.backup.IosBackupVault
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSFileManager
import platform.Foundation.NSObject
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUUID
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIModalPresentationOverFullScreen
import platform.UniformTypeIdentifiers.UTTypeData
import platform.posix.fclose
import platform.posix.ferror
import platform.posix.fopen
import platform.posix.fread

actual val encryptedBackupAvailable: Boolean = true

private val saveError
    get() = tr6("Impossible d’enregistrer la sauvegarde.", "Could not save the backup.", "Nie udało się zapisać kopii.", "Не вдалося зберегти копію.", "No se pudo guardar la copia.", "Die Sicherung konnte nicht gespeichert werden.")
private val restoreError
    get() = tr6("Impossible de restaurer cette sauvegarde.", "Could not restore this backup.", "Nie udało się przywrócić kopii.", "Не вдалося відновити копію.", "No se pudo restaurar esta copia.", "Diese Sicherung konnte nicht wiederhergestellt werden.")

@Composable
actual fun EncryptedBackupButton(
    label: String,
    fileName: String,
    onProducePayload: suspend () -> String,
    onResult: (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var asking by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    LunaButton(label, onClick = { asking = true }, style = LunaButtonStyle.Outlined, enabled = !busy)
    if (asking) BackupPasswordDialog(
        creating = true,
        action = tr6("Choisir où enregistrer", "Choose where to save", "Wybierz miejsce zapisu", "Вибрати місце збереження", "Elegir dónde guardar", "Speicherort auswählen"),
        onDismiss = { asking = false },
        onConfirm = { password ->
            asking = false
            busy = true
            scope.launch {
                try {
                    val payload = onProducePayload()
                    val encrypted = withContext(Dispatchers.Default) {
                        check(payload.encodeToByteArray().size <= IosBackupVault.MAX_DECOMPRESSED_SIZE)
                        IosBackupVault().encrypt(payload, password)
                    }
                    check(encrypted.size <= MAX_BACKUP_SIZE)
                    val directory = NSTemporaryDirectory() + NSUUID().UUIDString
                    val files = NSFileManager.defaultManager
                    check(files.createDirectoryAtPath(directory, false, null, null))
                    val path = "$directory/$fileName"
                    try {
                        check(files.createFileAtPath(path, contents = encrypted.toNSData(), attributes = null))
                        val picker = UIDocumentPickerViewController(forExportingURLs = listOf(NSURL.fileURLWithPath(path)), asCopy = true)
                        presentBackupPicker(picker) { destination ->
                            files.removeItemAtPath(directory, error = null)
                            busy = false
                            if (destination != null) onResult(
                                tr6("Sauvegarde enregistrée.", "Backup saved.", "Zapisano kopię.", "Копію збережено.", "Copia guardada.", "Sicherung gespeichert."),
                            )
                        }
                    } catch (e: Exception) {
                        files.removeItemAtPath(directory, error = null)
                        throw e
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    busy = false
                    onResult(saveError)
                } finally {
                    password.fill('\u0000')
                }
            }
        },
    )
}

@Composable
actual fun RestoreBackupButton(
    label: String,
    onRestore: suspend (json: String) -> BackupRestoreSummary,
    onResult: (String) -> Unit,
    preselected: ByteArray?,
    replacesData: Boolean,
    primary: Boolean,
) {
    val scope = rememberCoroutineScope()
    var encrypted by remember { mutableStateOf<ByteArray?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val startRestore: (ByteArray?) -> Unit = { bytes ->
        if (bytes != null && isPilmilV1(bytes)) {
            error = null
            encrypted = bytes
        } else {
            onResult(restoreError)
        }
    }
    LunaButton(
        label,
        style = if (primary) LunaButtonStyle.Primary else LunaButtonStyle.Quiet,
        enabled = !busy,
        onClick = {
            if (preselected != null) {
                startRestore(preselected)
            } else {
                busy = true
                try {
                    val picker = UIDocumentPickerViewController(forOpeningContentTypes = listOf(UTTypeData), asCopy = true)
                    picker.allowsMultipleSelection = false
                    presentBackupPicker(picker) { url ->
                        if (url == null) {
                            busy = false
                        } else {
                            scope.launch {
                                val bytes = withContext(Dispatchers.Default) { readBackupCopy(url) }
                                busy = false
                                startRestore(bytes)
                            }
                        }
                    }
                } catch (_: Exception) {
                    busy = false
                    onResult(restoreError)
                }
            }
        },
    )
    val bytes = encrypted ?: return
    if (!busy) BackupPasswordDialog(
        creating = false,
        action = if (replacesData) {
            tr6("Remplacer mes données", "Replace my data", "Zastąp moje dane", "Замінити мої дані", "Reemplazar mis datos", "Meine Daten ersetzen")
        } else {
            tr6("Restaurer", "Restore", "Przywróć", "Відновити", "Restaurar", "Wiederherstellen")
        },
        message = if (replacesData) tr6(
            "Cette sauvegarde remplacera vos données actuelles.",
            "This backup will replace your current data.",
            "Ta kopia zastąpi obecne dane.",
            "Ця копія замінить поточні дані.",
            "Esta copia reemplazará tus datos actuales.",
            "Diese Sicherung ersetzt deine aktuellen Daten.",
        ) else null,
        error = error,
        onDismiss = { encrypted = null },
        onConfirm = { password ->
            busy = true
            scope.launch {
                try {
                    val payload = withContext(Dispatchers.Default) { IosBackupVault().decrypt(bytes, password) }
                    onRestore(payload)
                    encrypted = null
                    onResult(tr6("Sauvegarde restaurée.", "Backup restored.", "Przywrócono kopię.", "Копію відновлено.", "Copia restaurada.", "Sicherung wiederhergestellt."))
                } catch (e: CancellationException) {
                    throw e
                } catch (_: InvalidPassphraseException) {
                    error = tr6("Mot de passe incorrect ou fichier modifié.", "Wrong password or modified file.", "Błędne hasło lub zmieniony plik.", "Неправильний пароль або змінений файл.", "Contraseña incorrecta o archivo modificado.", "Falsches Passwort oder veränderte Datei.")
                } catch (_: Exception) {
                    encrypted = null
                    onResult(restoreError)
                } finally {
                    busy = false
                    password.fill('\u0000')
                }
            }
        },
    )
}

// UIKit conserve le sélecteur présenté, mais sa référence au délégué est faible.
private var backupPickerDelegate: NSObject? = null

private fun presentBackupPicker(picker: UIDocumentPickerViewController, onDone: (NSURL?) -> Unit) {
    val presenter = checkNotNull(topViewController())
    check(backupPickerDelegate == null)
    val delegate = object : NSObject(), UIDocumentPickerDelegateProtocol {
        override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) =
            complete(didPickDocumentsAtURLs.firstOrNull() as? NSURL)

        override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) = complete(null)

        private fun complete(url: NSURL?) {
            backupPickerDelegate = null
            onDone(url)
        }
    }
    backupPickerDelegate = delegate
    picker.delegate = delegate
    // La sélection de fichiers reste dans Lunaison et ne doit pas masquer la vue hôte.
    picker.modalPresentationStyle = UIModalPresentationOverFullScreen
    presenter.presentViewController(picker, animated = true, completion = null)
}

private val pilmilMagic = IosBackupVault.MAGIC

internal fun isPilmilV1(bytes: ByteArray): Boolean =
    bytes.size > IosBackupVault.HEADER_LENGTH && pilmilMagic.indices.all { bytes[it] == pilmilMagic[it] } &&
        bytes[pilmilMagic.size] == IosBackupVault.VERSION

private const val READ_CHUNK_SIZE = 64 * 1024
private const val MAX_BACKUP_SIZE = 52 * 1024 * 1024

private fun readBackupCopy(url: NSURL): ByteArray? {
    val path = url.path ?: return null
    val stream = fopen(path, "rb") ?: return null
    try {
        val chunks = mutableListOf<ByteArray>()
        var total = 0
        do {
            val chunk = ByteArray(READ_CHUNK_SIZE)
            val read = chunk.usePinned { fread(it.addressOf(0), 1uL, READ_CHUNK_SIZE.toULong(), stream).toInt() }
            total += read
            if (total > MAX_BACKUP_SIZE || ferror(stream) != 0) return null
            if (read > 0) chunks.add(if (read == chunk.size) chunk else chunk.copyOf(read))
        } while (read == READ_CHUNK_SIZE)

        val bytes = ByteArray(total)
        var offset = 0
        for (chunk in chunks) {
            chunk.copyInto(bytes, offset)
            offset += chunk.size
        }
        return bytes
    } finally {
        fclose(stream)
    }
}
