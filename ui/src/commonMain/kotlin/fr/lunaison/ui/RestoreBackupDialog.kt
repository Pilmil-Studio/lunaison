package fr.lunaison.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import fr.lunaison.core.data.BackupFailure
import fr.lunaison.core.data.BackupFormatException
import fr.lunaison.core.data.BackupOverview
import fr.lunaison.core.data.BackupRestoreSummary
import fr.lunaison.core.data.LunaisonBackup
import fr.pilmil.core.platform.backup.BackupException
import fr.pilmil.core.platform.backup.InvalidPassphraseException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private class PendingRestore(
    val json: String,
    val overview: BackupOverview,
    val targets: List<RestoreTarget>,
)

private class RestoreTarget(
    val destination: String,
    val replacesData: Boolean,
    val replacementName: String?,
    val apply: suspend (String) -> BackupRestoreSummary,
)

@Composable
internal fun RestoreBackupDialog(
    decrypt: (CharArray) -> String,
    replacesData: Boolean,
    allowFull: Boolean,
    restoreIndividual: (suspend (String, Boolean) -> BackupRestoreSummary)?,
    allowNewProfile: Boolean,
    destinationName: String?,
    onRestore: suspend (String) -> BackupRestoreSummary,
    onResult: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var pending by remember { mutableStateOf<PendingRestore?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val preview = pending
    if (preview == null) {
        BackupPasswordDialog(
            creating = false,
            action = tr6("Voir l’aperçu", "Preview", "Pokaż podgląd", "Переглянути", "Ver vista previa", "Vorschau öffnen"),
            error = error,
            busy = busy,
            onDismiss = onDismiss,
            onConfirm = { password ->
                busy = true
                error = null
                scope.launch {
                    try {
                        val (json, overview) = withContext(Dispatchers.Default) {
                            val json = decrypt(password)
                            json to LunaisonBackup.overview(json)
                        }
                        val targets = buildList {
                            if (overview.individual && restoreIndividual != null) {
                                if (destinationName != null) add(RestoreTarget(
                                    restoreDestination(true, replacesData, destinationName, overview),
                                    replacesData,
                                    destinationName,
                                    { restoreIndividual(it, false) },
                                ))
                                if (allowNewProfile) add(RestoreTarget(
                                    restoreDestination(true, false, null, overview),
                                    false,
                                    null,
                                    { restoreIndividual(it, true) },
                                ))
                            } else if (!overview.individual && allowFull) {
                                add(RestoreTarget(restoreDestination(false, replacesData, null, overview), replacesData, null, onRestore))
                            }
                        }
                        pending = PendingRestore(json, overview, targets)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: InvalidPassphraseException) {
                        error = tr6(
                            "Mot de passe incorrect ou fichier modifié.",
                            "Wrong password or modified file.",
                            "Błędne hasło lub zmieniony plik.",
                            "Неправильний пароль або змінений файл.",
                            "Contraseña incorrecta o archivo modificado.",
                            "Falsches Passwort oder veränderte Datei.",
                        )
                    } catch (e: BackupFormatException) {
                        error = if (e.failure == BackupFailure.UNSUPPORTED_VERSION) tr6(
                            "Mettez Lunaison à jour pour ouvrir cette sauvegarde.",
                            "Update Lunaison to open this backup.",
                            "Zaktualizuj Lunaison, aby otworzyć tę kopię.",
                            "Оновіть Lunaison, щоб відкрити цю копію.",
                            "Actualiza Lunaison para abrir esta copia.",
                            "Aktualisiere Lunaison, um diese Sicherung zu öffnen.",
                        ) else invalidBackupMessage()
                    } catch (_: BackupException) {
                        error = invalidBackupMessage()
                    } finally {
                        password.fill('\u0000')
                        busy = false
                    }
                }
            },
        )
        return
    }

    var target by remember(preview) { mutableStateOf(preview.targets.singleOrNull()) }
    val selectedTarget = target
    val profiles = preview.overview.profiles.map { "${it.name} · ${Format.days(it.daysCount)}" }
    AlertDialog(
        shape = RoundedCornerShape(4.dp),
        tonalElevation = 0.dp,
        title = { Text(tr6("Aperçu de la sauvegarde", "Backup preview", "Podgląd kopii", "Перегляд копії", "Vista previa de la copia", "Sicherungsvorschau")) },
        onDismissRequest = { if (!busy) onDismiss() },
        text = {
            Column(
                Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(tr6("Dans le fichier", "In the file", "W pliku", "У файлі", "En el archivo", "In der Datei"))
                preview.overview.profiles.forEach { profile ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(profile.name, Modifier.weight(1f))
                        Text(Format.days(profile.daysCount), fontFamily = FontFamily.Monospace)
                    }
                }
                HorizontalDivider()
                when (preview.targets.size) {
                    0 -> Text(tr6(
                        "Cette copie ne peut pas être restaurée ici.",
                        "This backup cannot be restored here.",
                        "Tej kopii nie można tutaj przywrócić.",
                        "Цю копію тут неможливо відновити.",
                        "Esta copia no se puede restaurar aquí.",
                        "Diese Sicherung kann hier nicht wiederhergestellt werden.",
                    ))
                    1 -> Text(preview.targets.single().destination)
                    else -> Column(Modifier.selectableGroup()) {
                        preview.targets.forEach { option ->
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                    .selectable(
                                        selected = target === option,
                                        enabled = !busy,
                                        role = Role.RadioButton,
                                        onClick = { target = option },
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(selected = target === option, onClick = null, enabled = !busy)
                                Text(option.destination, Modifier.padding(start = 8.dp))
                            }
                        }
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            if (selectedTarget != null) TextButton(
                enabled = !busy,
                onClick = {
                    busy = true
                    error = null
                    scope.launch {
                        try {
                            val summary = selectedTarget.apply(preview.json)
                            val restoredProfiles = selectedTarget.replacementName?.let { listOf("$it · ${Format.days(summary.daysCount)}") } ?: profiles
                            onDismiss()
                            onResult(tr6("Sauvegarde restaurée", "Backup restored", "Kopia przywrócona", "Копію відновлено", "Copia restaurada", "Sicherung wiederhergestellt") +
                                "\n" + restoredProfiles.joinToString("\n"))
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            error = tr6(
                                "La restauration a échoué.",
                                "Restore failed.",
                                "Przywracanie nie powiodło się.",
                                "Не вдалося відновити дані.",
                                "No se pudo restaurar.",
                                "Die Wiederherstellung ist fehlgeschlagen.",
                            )
                        } finally {
                            busy = false
                        }
                    }
                },
            ) {
                Text(if (selectedTarget.replacesData) {
                    tr6("Remplacer", "Replace", "Zastąp", "Замінити", "Reemplazar", "Ersetzen")
                } else {
                    tr6("Restaurer", "Restore", "Przywróć", "Відновити", "Restaurar", "Wiederherstellen")
                })
            }
        },
        dismissButton = {
            TextButton(enabled = !busy, onClick = onDismiss) {
                Text(tr6("Annuler", "Cancel", "Anuluj", "Скасувати", "Cancelar", "Abbrechen"))
            }
        },
    )
}

private fun restoreDestination(individual: Boolean, replacesData: Boolean, name: String?, overview: BackupOverview): String = when {
    individual && !replacesData && name == null ->
        tr6("Un nouveau profil sera créé.", "A new profile will be created.", "Powstanie nowy profil.", "Буде створено новий профіль.", "Se creará un perfil nuevo.", "Ein neues Profil wird erstellt.")
    individual && name != null ->
        tr6("Profil de destination · $name", "Destination profile · $name", "Profil docelowy · $name", "Профіль призначення · $name", "Perfil de destino · $name", "Zielprofil · $name")
    overview.replacesAllProfiles && replacesData ->
        tr6("Tous les profils de ce téléphone seront remplacés.", "All profiles on this phone will be replaced.", "Wszystkie profile na tym telefonie zostaną zastąpione.", "Усі профілі на цьому телефоні буде замінено.", "Se reemplazarán todos los perfiles de este teléfono.", "Alle Profile auf diesem Telefon werden ersetzt.")
    overview.replacesAllProfiles ->
        tr6("Tous les profils du fichier seront restaurés.", "All profiles in the file will be restored.", "Wszystkie profile z pliku zostaną przywrócone.", "Усі профілі з файлу буде відновлено.", "Se restaurarán todos los perfiles del archivo.", "Alle Profile aus der Datei werden wiederhergestellt.")
    else ->
        tr6(
            "La restauration concerne le profil principal. Les autres profils sont conservés.",
            "This restores the main profile. Other profiles are kept.",
            "Przywrócony zostanie profil główny. Pozostałe profile zostaną zachowane.",
            "Буде відновлено основний профіль. Інші профілі буде збережено.",
            "Se restaura el perfil principal. Los demás perfiles se conservan.",
            "Das Hauptprofil wird wiederhergestellt. Die anderen Profile bleiben erhalten.",
        )
}

internal fun invalidBackupMessage(): String = tr6(
    "Ce fichier est illisible ou n’est pas une sauvegarde compatible.",
    "This file is unreadable or is not a compatible backup.",
    "Plik jest nieczytelny lub nie jest zgodną kopią zapasową.",
    "Файл неможливо прочитати або це несумісна копія.",
    "El archivo no se puede leer o no es una copia compatible.",
    "Die Datei ist unlesbar oder keine kompatible Sicherung.",
)

internal fun restoreBackupLabel() = tr6(
    "Restaurer une sauvegarde", "Restore a backup", "Przywróć kopię zapasową",
    "Відновити резервну копію", "Restaurar una copia", "Sicherung wiederherstellen",
)
