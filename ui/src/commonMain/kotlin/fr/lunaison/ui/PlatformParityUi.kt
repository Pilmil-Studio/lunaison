package fr.lunaison.ui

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

enum class CapabilityStatus {
    AVAILABLE,
    PARTIAL,
    UNAVAILABLE,
    ;

    val label: String
        get() = when (this) {
            AVAILABLE -> tr6("DISPONIBLE", "AVAILABLE", "DOSTĘPNE", "ДОСТУПНО", "DISPONIBLE", "VERFÜGBAR")
            PARTIAL -> tr6("LIMITÉ", "LIMITED", "OGRANICZONE", "ОБМЕЖЕНО", "LIMITADO", "EINGESCHRÄNKT")
            UNAVAILABLE -> tr6("INDISPONIBLE", "UNAVAILABLE", "NIEDOSTĘPNE", "НЕДОСТУПНО", "NO DISPONIBLE", "NICHT VERFÜGBAR")
        }
}

data class PlatformCapability(
    val id: String,
    val title: String,
    val androidStatus: CapabilityStatus,
    val iosStatus: CapabilityStatus,
    val note: String,
)

object PlatformParityMatrix {
    fun rows(): List<PlatformCapability> = listOf(
        PlatformCapability(
            id = "core_profiles",
            title = tr6("Moteur du cycle et profils", "Cycle engine and profiles", "Silnik cyklu i profile", "Модуль циклу й профілі", "Motor del ciclo y perfiles", "Zyklusmodul und Profile"),
            androidStatus = CapabilityStatus.AVAILABLE,
            iosStatus = CapabilityStatus.AVAILABLE,
            note = tr6("Calcul local, multiprofil, mode démo en mémoire.", "Local calculation, multi-profile, in-memory demo.", "Obliczenia lokalne, wiele profili, demo w pamięci.", "Локальні розрахунки, мультипрофіль, демо в пам'яті.", "Cálculo local, multiperfil, demo en memoria.", "Lokale Berechnung, Mehrprofil, Demo im Speicher."),
        ),
        PlatformCapability(
            id = "pilmil_backup",
            title = tr6("Sauvegarde chiffrée .pilmil", "Encrypted .pilmil backup", "Zaszyfrowana kopia .pilmil", "Зашифрована копія .pilmil", "Copia cifrada .pilmil", "Verschlüsselte .pilmil-Sicherung"),
            androidStatus = CapabilityStatus.AVAILABLE,
            iosStatus = CapabilityStatus.AVAILABLE,
            note = tr6("Export et restauration manuels protégés par mot de passe (AES-256-GCM).", "Manual password-protected export and restore (AES-256-GCM).", "Ręczny eksport i odtwarzanie chronione hasłem (AES-256-GCM).", "Ручний експорт і відновлення під паролем (AES-256-GCM).", "Exportación y restauración manuales con contraseña (AES-256-GCM).", "Manueller passwortgeschützter Export und Wiederherstellung (AES-256-GCM)."),
        ),
        PlatformCapability(
            id = "auto_backup_folder",
            title = tr6("Sauvegarde auto vers dossier", "Automatic folder backup", "Autokopia do folderu", "Автокопія в теку", "Copia automática en carpeta", "Automatische Ordnersicherung"),
            androidStatus = CapabilityStatus.AVAILABLE,
            iosStatus = CapabilityStatus.UNAVAILABLE,
            note = tr6("Proposée uniquement sur Android. Sur iOS, utilisez l'export manuel .pilmil.", "Android only. On iOS, use manual .pilmil export.", "Tylko Android. Na iOS użyj ręcznego eksportu .pilmil.", "Лише Android. На iOS використовуйте ручний експорт .pilmil.", "Solo Android. En iOS usa la exportación manual .pilmil.", "Nur Android. Auf iOS den manuellen .pilmil-Export nutzen."),
        ),
        PlatformCapability(
            id = "pin_biometric",
            title = tr6("Code PIN et biométrie", "PIN lock and biometrics", "Kod PIN i biometria", "PIN-код і біометрія", "PIN y biometría", "PIN-Sperre und Biometrie"),
            androidStatus = CapabilityStatus.AVAILABLE,
            iosStatus = CapabilityStatus.PARTIAL,
            note = tr6("Code PIN sur les deux plateformes. Biométrie (empreinte, Face ID ou Touch ID) en option. Pas encore vérifié sur iPhone.", "PIN lock on both platforms. Optional biometrics (fingerprint, Face ID or Touch ID). Not yet verified on a physical iPhone.", "Kod PIN na obu platformach. Opcjonalna biometria (odcisk, Face ID lub Touch ID). Jeszcze niezweryfikowane na iPhonie.", "PIN-код на обох платформах. Біометрія (відбиток, Face ID або Touch ID) за бажанням. Ще не перевірено на iPhone.", "PIN en ambas plataformas. Biometría opcional (huella, Face ID o Touch ID). Aún no verificado en iPhone.", "PIN-Sperre auf beiden Plattformen. Biometrie (Fingerabdruck, Face ID oder Touch ID) optional. Auf dem iPhone noch nicht geprüft."),
        ),
        PlatformCapability(
            id = "reminders",
            title = tr6("Rappels locaux et pilule", "Local and pill reminders", "Przypomnienia lokalne i tabletka", "Локальні нагадування й таблетка", "Recordatorios locales y píldora", "Lokale Erinnerungen und Pille"),
            androidStatus = CapabilityStatus.AVAILABLE,
            iosStatus = CapabilityStatus.PARTIAL,
            note = tr6("Android propose le mode épinglé. iOS programme jusqu'à 6 relances par jour (~9 jours).", "Android supports pinned mode. iOS schedules up to 6 follow-ups/day (~9 days).", "Android ma tryb przypięty. iOS planuje do 6 ponowień dziennie (~9 dni).", "Android має закріплений режим. iOS планує до 6 повторів/день (~9 днів).", "Android incluye modo fijado. iOS programa hasta 6 avisos/día (~9 días).", "Android hat angehefteten Modus. iOS plant bis zu 6/Tag (~9 Tage)."),
        ),
        PlatformCapability(
            id = "qr_share",
            title = tr6("QR Code et partage local", "QR code and local sharing", "Kod QR i lokalne udostępnianie", "QR-код і локальний обмін", "Código QR y envío local", "QR-Code und lokales Teilen"),
            androidStatus = CapabilityStatus.AVAILABLE,
            iosStatus = CapabilityStatus.PARTIAL,
            note = tr6("Création et lecture locale de QR Code partenaire, sans serveur. Pas encore vérifié sur iPhone.", "Local partner QR code creation and scanning, with no server. Not yet verified on a physical iPhone.", "Lokalne tworzenie i skanowanie kodu QR partnera, bez serwera. Jeszcze niezweryfikowane na iPhonie.", "Локальне створення та сканування QR-коду партнера, без сервера. Ще не перевірено на iPhone.", "Creación y lectura local del código QR de pareja, sin servidor. Aún no verificado en iPhone.", "Lokale Erstellung und Scan des Partner-QR-Codes ohne Server. Auf dem iPhone noch nicht geprüft."),
        ),
        PlatformCapability(
            id = "pdf_report",
            title = tr6("Bilan de consultation PDF", "Consultation PDF report", "Raport PDF na wizytę", "PDF-звіт для візиту", "Informe PDF de consulta", "PDF-Arztbericht"),
            androidStatus = CapabilityStatus.AVAILABLE,
            iosStatus = CapabilityStatus.AVAILABLE,
            note = tr6("Partage système ; iOS propose directement l'enregistrement dans Fichiers.", "System share sheet; iOS supports direct Save to Files.", "Udostępnianie systemowe; iOS zapisuje w aplikacji Pliki.", "Системний обмін; на iOS доступне збереження у «Файли».", "Compartir del sistema; iOS permite guardar en Archivos.", "System-Teilen; iOS bietet direktes Sichern in Dateien."),
        ),
        PlatformCapability(
            id = "file_imports",
            title = tr6("Imports fichiers (Clue, Flo, CSV, XML)", "File imports (Clue, Flo, CSV, XML)", "Import plików (Clue, Flo, CSV, XML)", "Імпорт файлів (Clue, Flo, CSV, XML)", "Importación (Clue, Flo, CSV, XML)", "Dateiimport (Clue, Flo, CSV, XML)"),
            androidStatus = CapabilityStatus.AVAILABLE,
            iosStatus = CapabilityStatus.PARTIAL,
            note = tr6("ZIP et Calendrier des règles sur Android. Sur iOS, fichiers décompressés (64 Mo max).", "ZIP and Period Calendar on Android. On iOS, unzipped files (64 MB max).", "ZIP i Kalendarz na Androidzie. Na iOS pliki rozpakowane (maks. 64 MB).", "ZIP і Календар на Android. На iOS розпаковані файли (до 64 МБ).", "ZIP y Calendario en Android. En iOS archivos descomprimidos (64 MB).", "ZIP und Periodenkalender auf Android. Auf iOS entpackte Dateien (64 MB)."),
        ),
        PlatformCapability(
            id = "health_store",
            title = tr6("Données Santé (Health Connect / Apple Santé)", "Health app import (Health Connect / Apple Health)", "Dane zdrowotne (Health Connect / Apple Health)", "Дані здоров'я (Health Connect / Apple Health)", "Datos de salud (Health Connect / Apple Salud)", "Gesundheitsdaten (Health Connect / Apple Health)"),
            androidStatus = CapabilityStatus.AVAILABLE,
            iosStatus = CapabilityStatus.PARTIAL,
            note = tr6("Lecture seule à la demande depuis Health Connect (Android) ou HealthKit (iOS). Pas encore vérifié sur iPhone.", "Read-only on-demand import from Health Connect (Android) or HealthKit (iOS). Not yet verified on a physical iPhone.", "Import tylko do odczytu z Health Connect (Android) lub HealthKit (iOS). Jeszcze niezweryfikowane na iPhonie.", "Імпорт лише для читання з Health Connect (Android) або HealthKit (iOS). Ще не перевірено на iPhone.", "Importación de solo lectura desde Health Connect (Android) o HealthKit (iOS). Aún no verificado en iPhone.", "Schreibgeschützter Import auf Abruf aus Health Connect (Android) oder HealthKit (iOS). Auf dem iPhone noch nicht geprüft."),
        ),
        PlatformCapability(
            id = "widget",
            title = tr6("Widget d'écran d'accueil", "Home screen widget", "Widżet ekranu głównego", "Віджет головного екрана", "Widget de inicio", "Startbildschirm-Widget"),
            androidStatus = CapabilityStatus.AVAILABLE,
            iosStatus = CapabilityStatus.UNAVAILABLE,
            note = tr6("Widget Android discret avec saisie rapide. Non fourni sur iOS pour l'instant.", "Discreet Android widget with quick action. Not yet available on iOS.", "Dyskretny widżet Android z szybką akcją. Brak na iOS.", "Дискретний віджет Android зі швидкою дією. Поки немає на iOS.", "Widget discreto Android con acción rápida. Aún no en iOS.", "Diskretes Android-Widget mit Schnellaktion. Auf iOS noch nicht verfügbar."),
        ),
        PlatformCapability(
            id = "contacts_system_backup",
            title = tr6("Contacts et sauvegarde système", "Contacts and system backup", "Kontakty i kopia systemowa", "Контакти й системна копія", "Contactos y copia del sistema", "Kontakte und Systemsicherung"),
            androidStatus = CapabilityStatus.AVAILABLE,
            iosStatus = CapabilityStatus.AVAILABLE,
            note = tr6("Android : copie Google opt-in (.pilmil seul). iOS : iCloud excluable.", "Android: opt-in Google backup (.pilmil only). iOS: iCloud excludable.", "Android: kopia Google opt-in (tylko .pilmil). iOS: iCloud można wyłączyć.", "Android: копія Google opt-in (лише .pilmil). iOS: iCloud можна вимкнути.", "Android: Google opt-in (solo .pilmil). iOS: iCloud excluible.", "Android: Google-Opt-in (nur .pilmil). iOS: iCloud ausschließbar."),
        ),
    )
}

@Composable
internal fun PlatformUnavailableNotice(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                tr6("PLATEFORME", "PLATFORM", "PLATFORMA", "ПЛАТФОРМА", "PLATAFORMA", "PLATTFORM"),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    letterSpacing = 0.08.em,
                    fontWeight = FontWeight.Medium,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(message, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
internal fun PlatformParityButton() {
    var open by rememberSaveable { mutableStateOf(false) }
    OutlinedButton(
        onClick = { open = true },
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
    ) {
        Text(
            tr6("Parité", "Parity", "Zgodność", "Паритет", "Paridad", "Parität"),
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
                        "Parité Android et iOS",
                        "Android and iOS parity",
                        "Zgodność Android i iOS",
                        "Паритет Android та iOS",
                        "Paridad Android e iOS",
                        "Android- und iOS-Parität",
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { heading() },
                )
            },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    PlatformParityContent(isIos = platformName == "iOS")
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
fun PlatformParityContent(isIos: Boolean) {
    val rows = PlatformParityMatrix.rows()
    val monoLabel = MaterialTheme.typography.labelSmall.copy(
        fontFamily = FontFamily.Monospace,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.08.em,
        fontWeight = FontWeight.Medium,
    )
    val largeFont = LocalDensity.current.fontScale >= 1.3f
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            if (isIos) {
                tr6("APPAREIL ACTUEL : IOS", "CURRENT DEVICE: IOS", "URZĄDZENIE: IOS", "ПРИСТРІЙ: IOS", "DISPOSITIVO: IOS", "GERÄT: IOS")
            } else {
                tr6("APPAREIL ACTUEL : ANDROID", "CURRENT DEVICE: ANDROID", "URZĄDZENIE: ANDROID", "ПРИСТРІЙ: ANDROID", "DISPOSITIVO: ANDROID", "GERÄT: ANDROID")
            },
            style = monoLabel,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        rows.forEachIndexed { index, row ->
            if (index > 0) {
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            }
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(row.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.semantics { heading() })
                if (largeFont) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("ANDROID: ${row.androidStatus.label}", style = monoLabel, color = statusColor(row.androidStatus))
                        Text("IOS: ${row.iosStatus.label}", style = monoLabel, color = statusColor(row.iosStatus))
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "ANDROID: ${row.androidStatus.label}",
                            style = monoLabel,
                            color = statusColor(row.androidStatus),
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            "IOS: ${row.iosStatus.label}",
                            style = monoLabel,
                            color = statusColor(row.iosStatus),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Text(row.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun statusColor(status: CapabilityStatus) = when (status) {
    CapabilityStatus.AVAILABLE -> MaterialTheme.colorScheme.primary
    CapabilityStatus.PARTIAL -> MaterialTheme.colorScheme.onSurface
    CapabilityStatus.UNAVAILABLE -> MaterialTheme.colorScheme.onSurfaceVariant
}
