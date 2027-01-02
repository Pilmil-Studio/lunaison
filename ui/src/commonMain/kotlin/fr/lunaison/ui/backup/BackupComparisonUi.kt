package fr.lunaison.ui.backup

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import fr.lunaison.ui.platformName
import fr.lunaison.ui.tr6

private data class BackupModeRow(
    val code: String,
    val title: String,
    val protection: String,
    val scope: String,
    val portability: String,
)

@Composable
internal fun BackupComparisonButton() {
    var open by rememberSaveable { mutableStateOf(false) }
    OutlinedButton(
        onClick = { open = true },
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
    ) {
        Text(
            tr6("Comparer", "Compare", "Porównaj", "Порівняти", "Comparar", "Vergleichen"),
            style = MaterialTheme.typography.labelLarge,
        )
    }
    if (open) {
        AlertDialog(
            onDismissRequest = { open = false },
            shape = RoundedCornerShape(4.dp),
            tonalElevation = 0.dp,
            title = {
                Text(
                    tr6(
                        "Choisir sa sauvegarde",
                        "Compare backup options",
                        "Porównanie kopii",
                        "Порівняння копій",
                        "Comparar copias",
                        "Sicherungen vergleichen",
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { heading() },
                )
            },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    BackupComparisonContent(isIos = platformName == "iOS")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { open = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(tr6("Fermer", "Close", "Zamknij", "Закрити", "Cerrar", "Schließen"))
                }
            },
        )
    }
}

@Composable
fun BackupComparisonContent(isIos: Boolean) {
    val rows = listOf(
        BackupModeRow(
            code = "PILMIL V1",
            title = tr6(
                "Sauvegarde chiffrée (.pilmil)",
                "Encrypted backup (.pilmil)",
                "Kopia zaszyfrowana (.pilmil)",
                "Зашифрована копія (.pilmil)",
                "Copia cifrada (.pilmil)",
                "Verschlüsselte Sicherung (.pilmil)",
            ),
            protection = tr6(
                "Protégée par mot de passe (chiffrement AES-256-GCM). Illisible sans lui.",
                "Password-protected (AES-256-GCM encryption). Unreadable without it.",
                "Zabezpieczona hasłem (szyfrowanie AES-256-GCM). Nieczytelna bez niego.",
                "Захищена паролем (шифрування AES-256-GCM). Нечитабельна без нього.",
                "Protegida con contraseña (cifrado AES-256-GCM). Ilegible sin ella.",
                "Passwortgeschützt (AES-256-GCM-Verschlüsselung). Ohne Passwort nicht lesbar.",
            ),
            scope = tr6(
                "Tous les profils, journées et réglages (sauf codes PIN et biométrie).",
                "All profiles, days and settings (excluding PINs and biometrics).",
                "Wszystkie profile, dni i ustawienia (bez kodów PIN i biometrii).",
                "Усі профілі, дні й налаштування (без PIN і біометрії).",
                "Todos los perfiles, días y ajustes (sin PIN ni biometría).",
                "Alle Profile, Tage und Einstellungen (ohne PINs und Biometrie).",
            ),
            portability = tr6(
                "Compatible Android et iOS dans les deux sens.",
                "Compatible both ways between Android and iOS.",
                "Zgodna w obie strony między Androidem i iOS.",
                "Сумісна в обидва боки між Android та iOS.",
                "Compatible en ambos sentidos entre Android e iOS.",
                "In beide Richtungen kompatibel zwischen Android und iOS.",
            ),
        ),
        BackupModeRow(
            code = "CSV",
            title = tr6(
                "Fichier tableur CSV (non protégé)",
                "CSV spreadsheet (unprotected)",
                "Arkusz CSV (niezabezpieczony)",
                "Таблиця CSV (без пароля)",
                "Tabla CSV (sin proteger)",
                "CSV-Tabelle (ungeschützt)",
            ),
            protection = tr6(
                "Aucun chiffrement ni mot de passe. Lisible par toute application.",
                "No encryption or password. Readable by any app.",
                "Brak szyfrowania i hasła. Czytelna dla każdej aplikacji.",
                "Без шифрування й пароля. Читається будь-яким застосунком.",
                "Sin cifrado ni contraseña. Legible por cualquier aplicación.",
                "Keine Verschlüsselung, kein Passwort. Von jeder App lesbar.",
            ),
            scope = tr6(
                "Profil actif uniquement, format tableur.",
                "Active profile only, spreadsheet format.",
                "Tylko aktywny profil, format arkusza.",
                "Лише активний профіль, формат таблиці.",
                "Solo perfil activo, formato hoja de cálculo.",
                "Nur aktives Profil, Tabellenformat.",
            ),
            portability = tr6(
                "Ouverture dans un tableur et réimport sans écrasement.",
                "Opens in a spreadsheet and re-imports without overwriting.",
                "Do otwarcia w arkuszu i ponownego importu bez nadpisywania.",
                "Для табличного редактора та повторного імпорту без перезапису.",
                "Se abre en hoja de cálculo y se reimporta sin sobrescribir.",
                "In Tabellenkalkulation öffenbar, Reimport ohne Überschreiben.",
            ),
        ),
        BackupModeRow(
            code = if (isIos) "ICLOUD" else "ANDROID",
            title = tr6(
                "Sauvegarde système",
                "System backup",
                "Kopia systemowa",
                "Системна копія",
                "Copia del sistema",
                "Systemsicherung",
            ),
            protection = if (isIos) tr6(
                "Incluse dans la sauvegarde iCloud si activée sur l'iPhone ; excluable dans les réglages.",
                "Included in iCloud backup if enabled on the iPhone; can be excluded in settings.",
                "Uwzględniana w iCloud, jeśli włączona na iPhonie; można ją wyłączyć w ustawieniach.",
                "Входить до iCloud, якщо він увімкнений на iPhone; можна вимкнути в налаштуваннях.",
                "Incluida en iCloud si está activo en el iPhone; excluible en ajustes.",
                "In iCloud enthalten, falls auf dem iPhone aktiv; in den Einstellungen ausschließbar.",
            ) else tr6(
                "Copie Google désactivée par défaut (opt-in). Seul le fichier .pilmil chiffré est envoyé.",
                "Google backup off by default (opt-in). Only the encrypted .pilmil file is included.",
                "Kopia Google wyłączona domyślnie (opt-in). Obejmuje tylko zaszyfrowany plik .pilmil.",
                "Копія Google вимкнена за замовчуванням. Передається лише зашифрований .pilmil.",
                "Copia de Google desactivada por defecto. Solo incluye el archivo .pilmil cifrado.",
                "Google-Sicherung standardmäßig aus (Opt-in). Nur die verschlüsselte .pilmil-Datei.",
            ),
            scope = if (isIos) tr6(
                "Dossier interne de l'application sous contrôle du compte Apple.",
                "App internal folder managed under your Apple account.",
                "Wewnętrzny folder aplikacji pod kontrolą konta Apple.",
                "Внутрішня тека застосунку під контролем облікового запису Apple.",
                "Carpeta interna gestionada por tu cuenta de Apple.",
                "Interner App-Ordner unter Kontrolle deines Apple-Kontos.",
            ) else tr6(
                "Dernière copie chiffrée uniquement, jamais la base ni les clés Keystore.",
                "Latest encrypted copy only, never the database or Keystore keys.",
                "Tylko ostatnia zaszyfrowana kopia, nigdy baza ani klucze Keystore.",
                "Лише остання зашифрована копія, ніколи база чи ключі Keystore.",
                "Solo la última copia cifrada, nunca la base ni las claves Keystore.",
                "Nur letzte verschlüsselte Kopie, niemals Datenbank oder Keystore-Schlüssel.",
            ),
            portability = if (isIos) tr6(
                "Restauration liée à votre compte Apple sur iPhone.",
                "Restore tied to your Apple account on iPhone.",
                "Przywracanie powiązane z kontem Apple na iPhonie.",
                "Відновлення прив'язане до облікового запису Apple на iPhone.",
                "Restauración ligada a tu cuenta de Apple en iPhone.",
                "Wiederherstellung an dein Apple-Konto auf dem iPhone gebunden.",
            ) else tr6(
                "Changement de téléphone Android. Pour changer de système, exportez un .pilmil.",
                "Android phone transfer. To switch platforms, export a .pilmil file.",
                "Przenosiny między Androidami. Przy zmianie systemu wyeksportuj .pilmil.",
                "Перехід між Android. Для іншої системи експортуйте .pilmil.",
                "Cambio entre teléfonos Android. Para cambiar de sistema, exporta un .pilmil.",
                "Android-Wechsel. Für einen Systemwechsel eine .pilmil-Datei exportieren.",
            ),
        ),
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        val monoLabelStyle = MaterialTheme.typography.labelSmall.copy(
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.08.em,
            fontWeight = FontWeight.Medium,
        )
        rows.forEachIndexed { index, row ->
            if (index > 0) {
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            }
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        row.code,
                        style = monoLabelStyle,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(row.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.semantics { heading() })
                ComparisonField(
                    label = tr6("PROTECTION", "PROTECTION", "OCHRONA", "ЗАХИСТ", "PROTECCIÓN", "SCHUTZ"),
                    value = row.protection,
                )
                ComparisonField(
                    label = tr6("CONTENU", "SCOPE", "ZAKRES", "ВМІСТ", "CONTENIDO", "UMFANG"),
                    value = row.scope,
                )
                ComparisonField(
                    label = tr6("TRANSFERT", "TRANSFER", "PRZENOSZENIE", "ПЕРЕНЕСЕННЯ", "TRASLADO", "WECHSEL"),
                    value = row.portability,
                )
            }
        }
        Surface(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            shape = RoundedCornerShape(4.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Text(
                tr6(
                    "Règle simple : utilisez .pilmil pour sauvegarder ou changer de téléphone. Utilisez CSV seulement pour un tableur.",
                    "Simple rule: use .pilmil to back up or switch phones. Use CSV only for a spreadsheet.",
                    "Prosta zasada: używaj .pilmil do kopii i zmiany telefonu. CSV używaj tylko do arkusza.",
                    "Просте правило: використовуйте .pilmil для копій і зміни телефона. CSV лише для таблиць.",
                    "Regla simple: usa .pilmil para copiar o cambiar de teléfono. Usa CSV solo para una tabla.",
                    "Einfache Regel: Nutze .pilmil zum Sichern oder Wechseln. CSV nur für Tabellen.",
                ),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(12.dp),
            )
        }
    }
}

@Composable
private fun ComparisonField(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                letterSpacing = 0.08.em,
                fontWeight = FontWeight.Medium,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(value, style = MaterialTheme.typography.bodySmall)
    }
}
