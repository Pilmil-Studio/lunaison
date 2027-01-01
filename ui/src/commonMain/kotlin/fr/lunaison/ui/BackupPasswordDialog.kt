package fr.lunaison.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

private val cancelBackup
    get() = tr6("Annuler", "Cancel", "Anuluj", "Скасувати", "Cancelar", "Abbrechen")
private val backupPassword
    get() = tr6("Mot de passe de la sauvegarde", "Backup password", "Hasło kopii zapasowej", "Пароль резервної копії", "Contraseña de la copia", "Sicherungspasswort")

@Composable
internal fun BackupPasswordDialog(
    creating: Boolean,
    action: String,
    onDismiss: () -> Unit,
    onConfirm: (CharArray) -> Unit,
    message: String? = null,
    error: String? = null,
    busy: Boolean = false,
) {
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    AlertDialog(
        title = { Text(backupPassword) },
        onDismissRequest = { if (!busy) onDismiss() },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (creating) Text(
                    tr6(
                        "Choisissez un mot de passe et gardez-le séparément. Il vous sera demandé pour ouvrir la copie.",
                        "Choose a password and keep it separately. You’ll need it to open the backup.",
                        "Wybierz hasło i zachowaj je osobno. Będzie potrzebne do otwarcia kopii.",
                        "Виберіть пароль і збережіть його окремо. Він знадобиться, щоб відкрити копію.",
                        "Elige una contraseña y guárdala por separado. La necesitarás para abrir la copia.",
                        "Wähle ein Passwort und bewahre es getrennt auf. Du brauchst es, um die Sicherung zu öffnen.",
                    ),
                )
                message?.let { Text(it) }
                BackupPasswordField(password, { password = it }, backupPassword, error, enabled = !busy)
                if (creating) BackupPasswordField(
                    confirmation,
                    { confirmation = it },
                    tr6("Confirmer le mot de passe", "Confirm password", "Potwierdź hasło", "Підтвердьте пароль", "Confirma la contraseña", "Passwort bestätigen"),
                    if (confirmation.isNotEmpty() && password != confirmation) tr6(
                        "Les mots de passe diffèrent.", "Passwords differ.", "Hasła się różnią.", "Паролі різняться.", "Las contraseñas no coinciden.", "Die Passwörter stimmen nicht überein.",
                    ) else null,
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !busy && password.isNotEmpty() && (!creating || password.isNotBlank() && password == confirmation),
                onClick = { onConfirm(password.toCharArray()) },
            ) { Text(action) }
        },
        dismissButton = { TextButton(enabled = !busy, onClick = onDismiss) { Text(cancelBackup) } },
    )
}

@Composable
private fun BackupPasswordField(value: String, onChange: (String) -> Unit, label: String, error: String?, enabled: Boolean = true) {
    OutlinedTextField(
        value = value,
        enabled = enabled,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        isError = error != null,
        supportingText = if (error == null) null else ({ Text(error) }),
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
    )
}
