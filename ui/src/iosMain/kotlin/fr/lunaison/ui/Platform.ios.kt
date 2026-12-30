@file:OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)

package fr.lunaison.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import fr.lunaison.core.data.HealthAvailability
import fr.lunaison.core.data.HealthReadResult
import fr.lunaison.core.data.HealthRecordsMapper
import fr.lunaison.core.data.ImportSource
import fr.lunaison.core.data.platformHealthDataSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import androidx.lifecycle.compose.LifecycleResumeEffect
import fr.lunaison.core.cycle.HealthReport
import fr.lunaison.core.cycle.LogReminderMode
import fr.lunaison.core.cycle.Prediction
import fr.lunaison.core.cycle.ReminderPlanner
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.data.ImportPlan
import fr.lunaison.core.data.Partner
import fr.lunaison.core.data.PartnerChannel
import fr.lunaison.core.data.PinThrottleState
import fr.lunaison.core.data.isBackupExcluded
import fr.lunaison.core.data.setBackupExcluded
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.PartnerSnapshot
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.now
import fr.lunaison.core.model.tr
import fr.lunaison.ui.backup.AutoBackupStatus
import fr.lunaison.ui.backup.RestoreOffer
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.launch
import platform.AVFoundation.AVAuthorizationStatusAuthorized
import platform.AVFoundation.AVCaptureConnection
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVCaptureDeviceInput
import platform.AVFoundation.AVCaptureMetadataOutput
import platform.AVFoundation.AVCaptureMetadataOutputObjectsDelegateProtocol
import platform.AVFoundation.AVCaptureSession
import platform.AVFoundation.AVCaptureVideoPreviewLayer
import platform.AVFoundation.AVLayerVideoGravityResizeAspectFill
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.AVMetadataMachineReadableCodeObject
import platform.AVFoundation.AVMetadataObjectTypeQRCode
import platform.AVFoundation.authorizationStatusForMediaType
import platform.AVFoundation.requestAccessForMediaType
import platform.Contacts.CNContact
import platform.Contacts.CNLabeledValue
import platform.Contacts.CNPhoneNumber
import platform.ContactsUI.CNContactPickerDelegateProtocol
import platform.ContactsUI.CNContactPickerViewController
import platform.CoreGraphics.CGBitmapContextCreate
import platform.CoreGraphics.CGColorSpaceCreateDeviceGray
import platform.CoreGraphics.CGColorSpaceRelease
import platform.CoreGraphics.CGContextRelease
import platform.CoreGraphics.CGImageAlphaInfo
import platform.CoreGraphics.CGImageRelease
import platform.CoreGraphics.CGRectMake
import platform.CoreImage.CIContext
import platform.CoreImage.CIFilter
import platform.CoreImage.createCGImage
import platform.CoreImage.filterWithName
import platform.Foundation.NSDateComponents
import platform.Foundation.NSString
import platform.Foundation.setValue
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSNumber
import platform.Foundation.NSFileSize
import platform.Foundation.pathExtension
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.create
import platform.Foundation.dataWithContentsOfURL
import platform.UIKit.NSFontAttributeName
import platform.UIKit.NSForegroundColorAttributeName
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIAlertAction
import platform.UIKit.UIAlertActionStyleDefault
import platform.UIKit.UIAlertController
import platform.UIKit.UIAlertControllerStyleAlert
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UIKit.UIColor
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIFont
import platform.UniformTypeIdentifiers.UTTypeData
import platform.UniformTypeIdentifiers.UTTypeItem
import platform.UIKit.UIGraphicsPDFRenderer
import platform.UIKit.UIGraphicsPDFRendererFormat
import platform.UIKit.UIView
import platform.UIKit.UIViewController
import platform.UIKit.drawInRect
import platform.UIKit.popoverPresentationController
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

actual abstract class PlatformContext

private object IosContext : PlatformContext()

@Composable
actual fun rememberPlatformContext(): PlatformContext = IosContext

actual fun openLink(context: PlatformContext, url: String) {
    val target = NSURL.URLWithString(url) ?: return
    UIApplication.sharedApplication.openURL(target, options = emptyMap<Any?, Any>(), completionHandler = null)
}

// À renseigner avec l'identifiant App Store une fois la fiche créée.
actual fun openStore(context: PlatformContext) = Unit

actual val storePageAvailable: Boolean = false

@Composable
actual fun BackHandler(enabled: Boolean, onBack: () -> Unit) = Unit

actual val platformName: String = "iOS"

@Composable
actual fun rememberSystemReduceMotion(): Boolean {
    var reduce by remember { mutableStateOf(UIAccessibilityIsReduceMotionEnabled()) }
    LifecycleResumeEffect(Unit) {
        reduce = UIAccessibilityIsReduceMotionEnabled()
        onPauseOrDispose { }
    }
    return reduce
}

private fun onMain(block: () -> Unit) {
    dispatch_async(dispatch_get_main_queue()) { block() }
}

internal fun topViewController(): UIViewController? {
    var top = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return null
    while (true) top = top.presentedViewController ?: return top
}

private fun presentAlert(message: String) {
    val alert = UIAlertController.alertControllerWithTitle(title = null, message = message, preferredStyle = UIAlertControllerStyleAlert)
    alert.addAction(UIAlertAction.actionWithTitle(title = "OK", style = UIAlertActionStyleDefault, handler = null))
    topViewController()?.presentViewController(alert, animated = true, completion = null)
}

/** Feuille de partage du système, avec son point d'ancrage sur iPad. */
internal fun presentShareSheet(items: List<Any>) {
    val top = topViewController() ?: return
    val controller = UIActivityViewController(activityItems = items, applicationActivities = null)
    controller.popoverPresentationController?.let { popover ->
        popover.sourceView = top.view
        val (width, height) = top.view.bounds.useContents { size.width to size.height }
        popover.sourceRect = CGRectMake(width / 2, height / 2, 0.0, 0.0)
    }
    top.presentViewController(controller, animated = true, completion = null)
}

internal fun ByteArray.toNSData(): NSData =
    if (isEmpty()) NSData() else usePinned { NSData.create(bytes = it.addressOf(0), length = size.toULong()) }

actual fun showToast(context: PlatformContext, message: String) = onMain { presentAlert(message) }

/** Les notifications locales d'iOS arrivent à l'heure prévue sans autorisation supplémentaire. */
@Composable
actual fun rememberExactAlarmAccess(): ExactAlarmAccess? = null

@Composable
actual fun rememberNotificationAccess(onAnswered: (granted: Boolean) -> Unit): NotificationAccess {
    var allowed by remember { mutableStateOf(false) }
    val answered by rememberUpdatedState(onAnswered)
    val center = UNUserNotificationCenter.currentNotificationCenter()

    // Au retour des réglages d'iOS, l'état des notifications peut avoir changé.
    LifecycleResumeEffect(Unit) {
        center.getNotificationSettingsWithCompletionHandler { settings ->
            val status = settings?.authorizationStatus
            val granted = status == UNAuthorizationStatusAuthorized || status == UNAuthorizationStatusProvisional
            onMain { allowed = granted }
        }
        onPauseOrDispose { }
    }
    return NotificationAccess(
        allowed = allowed,
        request = {
            center.requestAuthorizationWithOptions(UNAuthorizationOptionAlert or UNAuthorizationOptionSound) { granted, _ ->
                onMain {
                    allowed = granted
                    answered(granted)
                }
            }
        },
        openSettings = {
            NSURL.URLWithString(UIApplicationOpenSettingsURLString)?.let {
                UIApplication.sharedApplication.openURL(it, options = emptyMap<Any?, Any>(), completionHandler = null)
            }
        },
    )
}

@Composable
actual fun rememberFileExporter(mimeType: String, content: suspend () -> String): (fileName: String) -> Unit {
    val scope = rememberCoroutineScope()
    val produce by rememberUpdatedState(content)
    return { fileName ->
        scope.launch {
            val path = NSTemporaryDirectory() + fileName
            NSFileManager.defaultManager.createFileAtPath(path, contents = produce().encodeToByteArray().toNSData(), attributes = null)
            presentShareSheet(listOf(NSURL.fileURLWithPath(path)))
        }
    }
}

private class ContactPickerDelegate(
    private val onPicked: (String, String) -> Unit,
    private val onDone: () -> Unit,
) : NSObject(), CNContactPickerDelegateProtocol {
    override fun contactPicker(picker: CNContactPickerViewController, didSelectContact: CNContact) {
        val name = "${didSelectContact.givenName} ${didSelectContact.familyName}".trim()
        val firstPhone = (didSelectContact.phoneNumbers.firstOrNull() as? CNLabeledValue)?.value as? CNPhoneNumber
        onPicked(name, firstPhone?.stringValue.orEmpty())
        onDone()
    }

    override fun contactPickerDidCancel(picker: CNContactPickerViewController) {
        onDone()
    }
}

@Composable
actual fun rememberContactPicker(onPicked: (name: String, phone: String) -> Unit): (() -> Unit)? {
    val latestOnPicked by rememberUpdatedState(onPicked)
    var activeDelegate by remember { mutableStateOf<ContactPickerDelegate?>(null) }
    return {
        val top = topViewController()
        if (top != null) {
            val picker = CNContactPickerViewController()
            val delegate = ContactPickerDelegate(
                onPicked = { name, phone -> latestOnPicked(name, phone) },
                onDone = { activeDelegate = null },
            )
            activeDelegate = delegate
            picker.delegate = delegate
            top.presentViewController(picker, animated = true, completion = null)
        }
    }
}

private fun percentEncoded(text: String): String = buildString {
    for (byte in text.encodeToByteArray()) {
        val value = byte.toInt() and 0xFF
        val char = value.toChar()
        if (char in 'A'..'Z' || char in 'a'..'z' || char in '0'..'9' || char in "-._~") {
            append(char)
        } else {
            append('%').append(value.toString(16).uppercase().padStart(2, '0'))
        }
    }
}

actual object ShareLauncher {
    actual fun send(context: PlatformContext, partner: Partner, text: String) {
        val phone = partner.phone.orEmpty().filter { it.isDigit() || it == '+' }
        when {
            partner.channel == PartnerChannel.SMS && phone.isNotEmpty() ->
                openLink(context, "sms:$phone&body=${percentEncoded(text)}")
            partner.channel == PartnerChannel.WHATSAPP && phone.any { it.isDigit() } ->
                openLink(context, "https://wa.me/${phone.filter { it.isDigit() }}?text=${percentEncoded(text)}")
            else -> shareAny(context, text)
        }
    }

    actual fun shareAny(context: PlatformContext, text: String) {
        presentShareSheet(listOf(text))
    }
}

actual val pdfReportAvailable: Boolean = true

actual suspend fun shareHealthReportPdf(
    context: PlatformContext,
    report: HealthReport,
    medicationLabel: String,
    logs: List<DayLog>,
    sections: Set<ReportSection>,
    profileName: String?,
    ageGroup: fr.lunaison.core.model.AgeGroup,
) {
    val document = buildReportDocument(report, medicationLabel, logs, sections, profileName, ageGroup)
    val pdfData = HealthReportPdfIos.render(document)
    val path = NSTemporaryDirectory() + "bilan-lunaison.pdf"
    NSFileManager.defaultManager.createFileAtPath(path, contents = pdfData, attributes = null)
    onMain { presentShareSheet(listOf(NSURL.fileURLWithPath(path))) }
}

// iOS : la feuille de partage propose déjà « Enregistrer dans Fichiers », pas de second bouton.
@Composable
actual fun rememberHealthReportPdfSaver(
    onDone: (success: Boolean) -> Unit,
): ((report: HealthReport, medicationLabel: String, logs: List<DayLog>, sections: Set<ReportSection>, profileName: String?, ageGroup: fr.lunaison.core.model.AgeGroup) -> Unit)? = null

actual val importAvailable: Boolean = true

// Le fichier est tenu en mémoire en entier, puis converti en texte.
private const val MAX_IOS_IMPORT_BYTES = 64 * 1024 * 1024

@Composable
actual fun ImportDialogs(showSource: Boolean, onDismiss: () -> Unit, actions: Actions, onResult: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    // Même contrat qu'Android : source -> aperçu -> confirmation -> fusion. Rien n'est écrit avant la confirmation.
    var pendingPlan by remember { mutableStateOf<ImportPlan?>(null) }
    var activePickerDelegate by remember { mutableStateOf<NSObject?>(null) }
    val health = remember { platformHealthDataSource(null) }

    fun preview(bytes: ByteArray) {
        scope.launch {
            try {
                val found = actions.previewFile(bytes, null)
                if (found.daysCount == 0) onResult(importNothingFoundMessage(found)) else pendingPlan = actions.planImport(found)
            } catch (err: Exception) {
                onResult(
                    importPreviewErrorMessage(err)
                        ?: tr(
                            fr = "Import impossible : ${err.message ?: "format non reconnu"}",
                            en = "Import failed: ${err.message ?: "unrecognized format"}",
                            pl = "Import nie powiódł się: ${err.message ?: "nierozpoznany format"}",
                            uk = "Не вдалося імпортувати: ${err.message ?: "невідомий формат"}",
                            es = "No se pudo importar: ${err.message ?: "formato no reconocido"}",
                            de = "Import nicht möglich: ${err.message ?: "Format nicht erkannt"}",
                        ),
                )
            }
        }
    }

    fun openFilePicker() {
        val picker = UIDocumentPickerViewController(
            forOpeningContentTypes = listOf(UTTypeData, UTTypeItem),
        )
        picker.allowsMultipleSelection = false
        val delegate = object : NSObject(), UIDocumentPickerDelegateProtocol {
            override fun documentPicker(
                controller: UIDocumentPickerViewController,
                didPickDocumentsAtURLs: List<*>,
            ) {
                activePickerDelegate = null
                val url = didPickDocumentsAtURLs.firstOrNull() as? NSURL ?: return
                val accessed = url.startAccessingSecurityScopedResource()
                var tooLarge = false
                val bytes = try {
                    // La taille est lue avant le contenu : un export trop gros épuiserait la mémoire.
                    val size = url.path?.let { NSFileManager.defaultManager.attributesOfItemAtPath(it, error = null)?.get(NSFileSize) } as? NSNumber
                    tooLarge = size != null && size.longLongValue > MAX_IOS_IMPORT_BYTES
                    if (tooLarge || url.pathExtension?.lowercase() == "zip") null else NSData.dataWithContentsOfURL(url)?.toByteArray()
                } finally {
                    if (accessed) url.stopAccessingSecurityScopedResource()
                }
                val zip = url.pathExtension?.lowercase() == "zip" || (bytes != null && bytes.size >= 2 && bytes[0] == 'P'.code.toByte() && bytes[1] == 'K'.code.toByte())
                if (zip) {
                    onResult(
                        tr(
                            "Les archives ZIP ne sont pas prises en charge sur iPhone. Décompressez le fichier dans Fichiers, puis choisissez le fichier extrait (export.xml pour Apple Santé).",
                            "ZIP archives are not supported on iPhone. Unzip the file in Files, then pick the extracted file (export.xml for Apple Health).",
                            pl = "Archiwa ZIP nie są obsługiwane na iPhonie. Rozpakuj plik w aplikacji Pliki, a następnie wybierz wypakowany plik (export.xml dla Apple Zdrowie).",
                            uk = "Архіви ZIP на iPhone не підтримуються. Розпакуйте файл у програмі «Файли», а потім виберіть розпакований файл (export.xml для Apple Здоров'я).",
                            es = "Los archivos ZIP no son compatibles en iPhone. Descomprímelo en Archivos y elige el archivo extraído (export.xml para Salud de Apple).",
                            de = "ZIP-Archive werden auf dem iPhone nicht unterstützt. Entpacke die Datei in der App „Dateien“ und wähle dann die entpackte Datei (export.xml für Apple Health).",
                        ),
                    )
                } else if (tooLarge || (bytes != null && bytes.size > MAX_IOS_IMPORT_BYTES)) {
                    val megabytes = MAX_IOS_IMPORT_BYTES / (1024 * 1024)
                    onResult(
                        tr(
                            "Fichier trop volumineux : la limite est de $megabytes Mo.",
                            "File too large: the limit is $megabytes MB.",
                            pl = "Plik jest zbyt duży: limit to $megabytes MB.",
                            uk = "Файл завеликий: обмеження — $megabytes МБ.",
                            es = "Archivo demasiado grande: el límite es de $megabytes MB.",
                            de = "Datei zu groß: Die Grenze liegt bei $megabytes MB.",
                        ),
                    )
                } else if (bytes == null || bytes.isEmpty()) {
                    onResult(tr("Fichier vide ou illisible.", "Empty or unreadable file.", pl = "Plik jest pusty lub nieczytelny.", uk = "Файл порожній або нечитабельний.", es = "Archivo vacío o ilegible.", de = "Datei leer oder nicht lesbar."))
                } else {
                    preview(bytes)
                }
            }

            override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
                activePickerDelegate = null
            }
        }
        activePickerDelegate = delegate
        picker.delegate = delegate
        val presenter = topViewController()
        if (presenter != null) {
            presenter.presentViewController(picker, animated = true, completion = null)
        } else {
            activePickerDelegate = null
        }
    }

    fun startHealthKitImport() {
        scope.launch {
            if (health.availability() != HealthAvailability.AVAILABLE) {
                onResult(
                    tr(
                        "Apple Santé n'est pas disponible sur cet appareil.",
                        "Apple Health is not available on this device.",
                        pl = "Apple Zdrowie nie jest dostępne na tym urządzeniu.",
                        uk = "Apple Здоров'я недоступне на цьому пристрої.",
                        es = "Salud de Apple no está disponible en este dispositivo.",
                        de = "Apple Health ist auf diesem Gerät nicht verfügbar.",
                    ),
                )
                return@launch
            }
            if (!health.hasPermission() && !health.requestPermission()) {
                onResult(
                    tr(
                        "Autorisation Apple Santé refusée.",
                        "Apple Health permission denied.",
                        pl = "Odmowa dostępu do Apple Zdrowie.",
                        uk = "Доступ до Apple Здоров'я не надано.",
                        es = "Permiso de Salud de Apple denegado.",
                        de = "Zugriff auf Apple Health verweigert.",
                    ),
                )
                return@launch
            }
            when (val result = health.read()) {
                is HealthReadResult.Data -> {
                    val found = HealthRecordsMapper.toPreview(result.data, ImportSource.APPLE_HEALTH)
                    if (found.daysCount == 0) {
                        onResult(
                            tr(
                                "Aucune donnée de cycle trouvée dans Apple Santé.",
                                "No cycle data found in Apple Health.",
                                pl = "Nie znaleziono danych cyklu w Apple Zdrowie.",
                                uk = "В Apple Здоров'я не знайдено даних циклу.",
                                es = "No se encontraron datos del ciclo en Salud de Apple.",
                                de = "In Apple Health wurden keine Zyklusdaten gefunden.",
                            ),
                        )
                    } else {
                        pendingPlan = actions.planImport(found)
                    }
                }
                HealthReadResult.PermissionDenied -> onResult(
                    tr(
                        "Autorisation Apple Santé refusée.",
                        "Apple Health permission denied.",
                        pl = "Odmowa dostępu do Apple Zdrowie.",
                        uk = "Доступ до Apple Здоров'я не надано.",
                        es = "Permiso de Salud de Apple denegado.",
                        de = "Zugriff auf Apple Health verweigert.",
                    ),
                )
                is HealthReadResult.Unavailable -> onResult(
                    tr(
                        "Apple Santé n'est pas disponible sur cet appareil.",
                        "Apple Health is not available on this device.",
                        pl = "Apple Zdrowie nie jest dostępne na tym urządzeniu.",
                        uk = "Apple Здоров'я недоступне на цьому пристрої.",
                        es = "Salud de Apple no está disponible en este dispositivo.",
                        de = "Apple Health ist auf diesem Gerät nicht verfügbar.",
                    ),
                )
                is HealthReadResult.Failure -> onResult(
                    tr(
                        "Lecture d'Apple Santé impossible : ${result.message ?: "erreur inconnue"}",
                        "Could not read Apple Health: ${result.message ?: "unknown error"}",
                        pl = "Nie można odczytać Apple Zdrowie: ${result.message ?: "nieznany błąd"}",
                        uk = "Не вдалося прочитати Apple Здоров'я: ${result.message ?: "невідома помилка"}",
                        es = "No se pudo leer Salud de Apple: ${result.message ?: "error desconocido"}",
                        de = "Apple Health konnte nicht gelesen werden: ${result.message ?: "unbekannter Fehler"}",
                    ),
                )
            }
        }
    }

    if (showSource) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(tr("Importer des données", "Import data", pl = "Importuj dane", uk = "Імпорт даних", es = "Importar datos", de = "Daten importieren")) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        onClick = {
                            onDismiss()
                            startHealthKitImport()
                        },
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 0.dp,
                        tonalElevation = 0.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).semantics { role = Role.Button },
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                tr("Apple Santé (HealthKit)", "Apple Health (HealthKit)", pl = "Apple Zdrowie (HealthKit)", uk = "Apple Здоров'я (HealthKit)", es = "Salud de Apple (HealthKit)", de = "Apple Health (HealthKit)"),
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                tr(
                                    "Lecture seule du flux, des traces et de la température basale. Rien n'est écrit ni envoyé.",
                                    "Read-only access to flow, spotting and basal temperature. Nothing is written or sent.",
                                    pl = "Tylko odczyt krwawienia, plamienia i temperatury podstawowej. Nic nie jest zapisywane ani wysyłane.",
                                    uk = "Лише читання виділень, мазання та базальної температури. Нічого не записується й не надсилається.",
                                    es = "Solo lectura de flujo, manchado y temperatura basal. No se escribe ni se envía nada.",
                                    de = "Nur Lesen von Blutung, Schmierblutung und Basaltemperatur. Nichts wird geschrieben oder gesendet.",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Surface(
                        onClick = {
                            onDismiss()
                            openFilePicker()
                        },
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 0.dp,
                        tonalElevation = 0.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).semantics { role = Role.Button },
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                tr("Fichier (Apple Santé, Clue, Flo, CSV)", "File (Apple Health, Clue, Flo, CSV)", pl = "Plik (Apple Zdrowie, Clue, Flo, CSV)", uk = "Файл (Apple Здоров'я, Clue, Flo, CSV)", es = "Archivo (Salud de Apple, Clue, Flo, CSV)", de = "Datei (Apple Health, Clue, Flo, CSV)"),
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                tr(
                                    "Export XML Apple Santé, JSON Clue, JSON ou CSV Flo, ou CSV Lunaison / drip.",
                                    "Apple Health XML export, Clue JSON, Flo JSON or CSV, or Lunaison / drip. CSV.",
                                    pl = "Eksport XML Apple Zdrowie, JSON Clue, JSON lub CSV Flo albo CSV Lunaison / drip.",
                                    uk = "Експорт XML Apple Здоров'я, JSON Clue, JSON або CSV Flo чи CSV Lunaison / drip.",
                                    es = "Exportación XML de Salud de Apple, JSON de Clue, JSON o CSV de Flo, o CSV de Lunaison / drip.",
                                    de = "Apple-Health-XML-Export, Clue-JSON, Flo-JSON oder -CSV oder Lunaison-/drip.-CSV.",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(tr("Annuler", "Cancel", pl = "Anuluj", uk = "Скасувати", es = "Cancelar", de = "Abbrechen"))
                }
            },
        )
    }

    pendingPlan?.let { plan ->
        ImportPlanDialog(
            plan = plan,
            onDismiss = { pendingPlan = null },
            onConfirm = {
                pendingPlan = null
                scope.launch {
                    runCatching { actions.applyImport(plan) }
                        .onSuccess { written -> onResult(importAppliedMessage(written, plan.keptExisting)) }
                        .onFailure { err ->
                            onResult(
                                tr(
                                    fr = "Import impossible : ${err.message ?: "erreur inconnue"}",
                                    en = "Import failed: ${err.message ?: "unknown error"}",
                                    pl = "Import nie powiódł się: ${err.message ?: "nieznany błąd"}",
                                    uk = "Не вдалося імпортувати: ${err.message ?: "невідома помилка"}",
                                    es = "No se pudo importar: ${err.message ?: "error desconocido"}",
                                    de = "Import nicht möglich: ${err.message ?: "unbekannter Fehler"}",
                                ),
                            )
                        }
                }
            },
        )
    }
}

/*
 * Sauvegarde automatique vers un dossier : Android seulement dans cette étape. Sur iOS, la section est masquée
 * et rien n'est proposé à la restauration.
 */
actual val autoBackupAvailable: Boolean = false

@Composable
actual fun AutoBackupSettings(allowChanges: Boolean) = Unit

actual suspend fun readAutoBackupStatus(context: PlatformContext): AutoBackupStatus = AutoBackupStatus.Unavailable

actual fun hideBackupCardUntil(context: PlatformContext, date: LocalDate) = Unit

// Les relances sont posées plusieurs jours à l'avance : elles ne doivent pas survivre à « Tout effacer ».
actual fun onAllDataErased(context: PlatformContext) {
    val center = UNUserNotificationCenter.currentNotificationCenter()
    center.removeAllPendingNotificationRequests()
    center.removeAllDeliveredNotifications()
}

actual suspend fun readRestoreOffer(context: PlatformContext): RestoreOffer? = null

actual fun acknowledgeRestoreOffer(context: PlatformContext) = Unit

private fun NSData.toByteArray(): ByteArray {
    val size = length.toInt()
    if (size <= 0) return ByteArray(0)
    val out = ByteArray(size)
    out.usePinned { pinned ->
        platform.posix.memcpy(pinned.addressOf(0), bytes, length)
    }
    return out
}

actual val cloudBackupControllable: Boolean = true

actual val cloudBackupOptIn: Boolean = false

actual fun isCloudBackupEnabled(context: PlatformContext): Boolean = !isBackupExcluded()

actual fun setCloudBackupEnabled(context: PlatformContext, enabled: Boolean) = setBackupExcluded(!enabled)

actual fun encodeQr(content: String): QrMatrix? {
    val filter = CIFilter.filterWithName("CIQRCodeGenerator") ?: return null
    val data = content.encodeToByteArray().toNSData()
    filter.setValue(data, forKey = "inputMessage")
    filter.setValue("M", forKey = "inputCorrectionLevel")
    val output = filter.outputImage ?: return null
    val (width, height) = output.extent.useContents { size.width.toInt() to size.height.toInt() }
    if (width <= 0 || height <= 0) return null
    val ciContext = CIContext.context()
    val cgImage = ciContext.createCGImage(output, fromRect = output.extent) ?: return null
    return try {
        val pixels = ByteArray(width * height)
        val colorSpace = CGColorSpaceCreateDeviceGray() ?: return null
        try {
            pixels.usePinned { pinned ->
                val cgContext = CGBitmapContextCreate(
                    data = pinned.addressOf(0),
                    width = width.toULong(),
                    height = height.toULong(),
                    bitsPerComponent = 8u,
                    bytesPerRow = width.toULong(),
                    space = colorSpace,
                    bitmapInfo = CGImageAlphaInfo.kCGImageAlphaNone.value,
                ) ?: return null
                try {
                    platform.CoreGraphics.CGContextDrawImage(
                        cgContext,
                        CGRectMake(0.0, 0.0, width.toDouble(), height.toDouble()),
                        cgImage,
                    )
                } finally {
                    CGContextRelease(cgContext)
                }
            }
        } finally {
            CGColorSpaceRelease(colorSpace)
        }
        val modules = BooleanArray(width * height) { i -> (pixels[i].toInt() and 0xFF) < 128 }
        QrMatrix(width = width, height = height, modules = modules)
    } finally {
        CGImageRelease(cgImage)
    }
}

private class QrMetadataDelegate(
    private val onScanned: (PartnerSnapshot) -> Unit,
) : NSObject(), AVCaptureMetadataOutputObjectsDelegateProtocol {
    private var handled = false

    override fun captureOutput(
        output: platform.AVFoundation.AVCaptureOutput,
        didOutputMetadataObjects: List<*>,
        fromConnection: AVCaptureConnection,
    ) {
        if (handled) return
        val raw = didOutputMetadataObjects
            .filterIsInstance<AVMetadataMachineReadableCodeObject>()
            .firstOrNull { it.type == AVMetadataObjectTypeQRCode }
            ?.stringValue ?: return
        val snapshot = PartnerSnapshot.decode(raw) ?: return
        handled = true
        onMain { onScanned(snapshot) }
    }
}

@Composable
actual fun rememberScanner(onSnapshot: (PartnerSnapshot) -> Unit): ScannerState {
    val latestOnSnapshot by rememberUpdatedState(onSnapshot)
    var authorized by remember {
        mutableStateOf(AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo) == AVAuthorizationStatusAuthorized)
    }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (!authorized) {
            AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { granted ->
                onMain { authorized = granted }
            }
        }
    }
    val hasHardware = remember { AVCaptureDevice.defaultDeviceWithMediaType(AVMediaTypeVideo) != null }
    return ScannerState(
        hasCamera = hasHardware && authorized,
        preview = {
            if (!hasHardware || !authorized) return@ScannerState
            val delegate = remember { QrMetadataDelegate { latestOnSnapshot(it) } }
            val session = remember {
                AVCaptureSession().apply {
                    val device = AVCaptureDevice.defaultDeviceWithMediaType(AVMediaTypeVideo)
                    val input = device?.let { runCatching { AVCaptureDeviceInput.deviceInputWithDevice(it, null) }.getOrNull() }
                    if (input != null && canAddInput(input)) addInput(input)
                    val metadataOutput = AVCaptureMetadataOutput()
                    if (canAddOutput(metadataOutput)) {
                        addOutput(metadataOutput)
                        metadataOutput.setMetadataObjectsDelegate(delegate, queue = dispatch_get_main_queue())
                        if (metadataOutput.availableMetadataObjectTypes.contains(AVMetadataObjectTypeQRCode)) {
                            metadataOutput.metadataObjectTypes = listOf(AVMetadataObjectTypeQRCode)
                        }
                    }
                }
            }
            DisposableEffect(session) {
                session.startRunning()
                onDispose { if (session.isRunning()) session.stopRunning() }
            }
            UIKitView(
                modifier = Modifier.fillMaxSize(),
                factory = {
                    val previewLayer = AVCaptureVideoPreviewLayer(session = session).apply {
                        videoGravity = AVLayerVideoGravityResizeAspectFill
                    }
                    object : UIView(frame = CGRectMake(0.0, 0.0, 320.0, 320.0)) {
                        init {
                            layer.addSublayer(previewLayer)
                        }

                        override fun layoutSubviews() {
                            super.layoutSubviews()
                            previewLayer.frame = bounds
                        }
                    }
                },
            )
        },
    )
}

private const val ID_LOG_REMINDER = "lunaison.reminder.log"
private const val ID_MED_REMINDER = "lunaison.reminder.medication"
private const val ID_PERIOD_REMINDER = "lunaison.reminder.period"

// iOS ne garde que 64 notifications en attente : le reste est laissé aux rappels quotidien, de saisie, de règles et de protection.
private const val MAX_IOS_MED_FOLLOW_UPS = 56
private val ID_MED_FOLLOW_UPS = (1..MAX_IOS_MED_FOLLOW_UPS).map { "lunaison.reminder.medication.followup.$it" }

actual fun syncReminders(
    settings: AppSettings,
    prediction: Prediction?,
    medicationAnsweredToday: Boolean,
) {
    val center = UNUserNotificationCenter.currentNotificationCenter()
    val ids = listOf(ID_LOG_REMINDER, ID_MED_REMINDER, ID_PERIOD_REMINDER) + ID_MED_FOLLOW_UPS
    center.removePendingNotificationRequestsWithIdentifiers(ids)
    if (medicationAnsweredToday) {
        center.removeDeliveredNotificationsWithIdentifiers(listOf(ID_MED_REMINDER) + ID_MED_FOLLOW_UPS)
    }

    val discreet = settings.discreetNotifications
    val neutralBody = tr("Vous avez un rappel.", "You have a reminder.", pl = "Masz przypomnienie.", uk = "У вас є нагадування.", es = "Tienes un recordatorio.", de = "Du hast eine Erinnerung.")
    val reminders = settings.reminders
    if (reminders.logReminder != LogReminderMode.OFF) {
        val body = if (discreet) {
            neutralBody
        } else {
            tr("Prends un instant pour noter ta journée.", "Take a moment to log your day.", pl = "Poświęć chwilę na zapisanie dnia.", uk = "Знайди хвилинку, щоб записати свій день.", es = "Tómate un momento para anotar tu día.", de = "Nimm dir einen Moment, um deinen Tag einzutragen.")
        }
        val content = UNMutableNotificationContent().apply {
            setTitle("Lunaison")
            setBody(body)
            setSound(UNNotificationSound.defaultSound())
        }
        val components = NSDateComponents().apply {
            setHour(reminders.logReminderTime.hour.toLong())
            setMinute(reminders.logReminderTime.minute.toLong())
        }
        val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(components, repeats = true)
        center.addNotificationRequest(UNNotificationRequest.requestWithIdentifier(ID_LOG_REMINDER, content, trigger), withCompletionHandler = null)
    }

    if (reminders.medicationReminder) {
        val medBody = if (discreet) {
            neutralBody
        } else {
            reminders.medicationLabel.trim().ifBlank { tr("Traitement", "Medication", pl = "Lek", uk = "Ліки", es = "Tratamiento", de = "Medikament") }
        }
        val content = UNMutableNotificationContent().apply {
            setTitle("Lunaison")
            setBody(medBody)
            setSound(UNNotificationSound.defaultSound())
        }
        val components = NSDateComponents().apply {
            setHour(reminders.medicationReminderTime.hour.toLong())
            setMinute(reminders.medicationReminderTime.minute.toLong())
        }
        val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(components, repeats = true)
        center.addNotificationRequest(UNNotificationRequest.requestWithIdentifier(ID_MED_REMINDER, content, trigger), withCompletionHandler = null)

        // Relances posées d'avance sur plusieurs jours : l'appli n'est pas forcément ouverte chaque jour.
        val followUps = ReminderPlanner.upcomingMedicationFollowUps(
            reminders,
            LocalDateTime.now(),
            medicationAnsweredToday,
            perDay = ReminderPlanner.IOS_MAX_FOLLOW_UPS_PER_DAY,
            budget = MAX_IOS_MED_FOLLOW_UPS,
        )
        val followUpBody = if (discreet) {
            neutralBody
        } else {
            tr(
                "Rappel : pensez à confirmer votre prise du jour dans Lunaison.",
                "Reminder: confirm today's dose in Lunaison.",
                pl = "Przypomnienie: potwierdź dzisiejszą dawkę w Lunaison.",
                uk = "Нагадування: підтвердьте сьогоднішню дозу в Lunaison.",
                es = "Recordatorio: confirma la toma de hoy en Lunaison.",
                de = "Erinnerung: Bestätige deine heutige Einnahme in Lunaison.",
            )
        }
        followUps.forEachIndexed { index, at ->
            val followUpContent = UNMutableNotificationContent().apply {
                setTitle("Lunaison")
                setBody(followUpBody)
                setSound(UNNotificationSound.defaultSound())
            }
            val followUpComponents = NSDateComponents().apply {
                setYear(at.year.toLong())
                setMonth(at.monthNumber.toLong())
                setDay(at.dayOfMonth.toLong())
                setHour(at.hour.toLong())
                setMinute(at.minute.toLong())
            }
            val followUpTrigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(followUpComponents, repeats = false)
            center.addNotificationRequest(
                UNNotificationRequest.requestWithIdentifier(ID_MED_FOLLOW_UPS[index], followUpContent, followUpTrigger),
                withCompletionHandler = null,
            )
        }
    }

    if (reminders.periodReminder && prediction != null) {
        val targetDate = prediction.start.minusDays(reminders.periodReminderDaysBefore.toLong())
        val periodBody = if (discreet) {
            neutralBody
        } else {
            tr("Tes règles approchent selon ton estimation.", "Your period may start soon based on your estimate.", pl = "Zbliża się przewidywana miesiączka.", uk = "За твоїм прогнозом незабаром почнеться менструація.", es = "Tu regla se acerca según tu estimación.", de = "Deine Periode nähert sich laut Schätzung.")
        }
        val content = UNMutableNotificationContent().apply {
            setTitle("Lunaison")
            setBody(periodBody)
            setSound(UNNotificationSound.defaultSound())
        }
        val components = NSDateComponents().apply {
            setYear(targetDate.year.toLong())
            setMonth(targetDate.monthNumber.toLong())
            setDay(targetDate.dayOfMonth.toLong())
            setHour(9L)
            setMinute(0L)
        }
        val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(components, repeats = false)
        center.addNotificationRequest(UNNotificationRequest.requestWithIdentifier(ID_PERIOD_REMINDER, content, trigger), withCompletionHandler = null)
    }
}

actual fun openPersistentMedicationChannelSettings(context: PlatformContext): (() -> Unit)? = null

private const val ID_PROTECTION_REMINDER = "lunaison.reminder.protection"

actual fun scheduleProtectionReminder(context: PlatformContext, afterHours: Int?) {
    val center = UNUserNotificationCenter.currentNotificationCenter()
    center.removePendingNotificationRequestsWithIdentifiers(listOf(ID_PROTECTION_REMINDER))
    if (afterHours == null) return
    val content = UNMutableNotificationContent().apply {
        setTitle("Lunaison")
        setBody(tr("Vous avez un rappel.", "You have a reminder.", pl = "Masz przypomnienie.", uk = "У вас є нагадування.", es = "Tienes un recordatorio.", de = "Du hast eine Erinnerung."))
        setSound(UNNotificationSound.defaultSound())
    }
    val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(afterHours * 3600.0, repeats = false)
    center.addNotificationRequest(UNNotificationRequest.requestWithIdentifier(ID_PROTECTION_REMINDER, content, trigger), withCompletionHandler = null)
}

actual fun currentElapsedRealtimeMs(): Long =
    (platform.Foundation.NSProcessInfo.processInfo.systemUptime * 1000.0).toLong()

actual fun shouldLockOnStop(context: PlatformContext): Boolean = true

actual fun onActivityResumed(context: PlatformContext) = Unit

@Composable
actual fun rememberPinThrottleStore(profileId: String): PinThrottleStore = remember(profileId) {
    val defaults = platform.Foundation.NSUserDefaults.standardUserDefaults
    object : PinThrottleStore {
        override fun load(): PinThrottleState = PinThrottleState(
            failures = defaults.integerForKey("lunaison.pin$profileId.failures").toInt(),
            blockedUntil = defaults.doubleForKey("lunaison.pin$profileId.blocked_until").toLong(),
            savedAt = defaults.doubleForKey("lunaison.pin$profileId.saved_at").toLong(),
            lastDelayMs = defaults.doubleForKey("lunaison.pin$profileId.last_delay_ms").toLong(),
        )

        override fun save(state: PinThrottleState) {
            defaults.setInteger(state.failures.toLong(), forKey = "lunaison.pin$profileId.failures")
            defaults.setDouble(state.blockedUntil.toDouble(), forKey = "lunaison.pin$profileId.blocked_until")
            defaults.setDouble(state.savedAt.toDouble(), forKey = "lunaison.pin$profileId.saved_at")
            defaults.setDouble(state.lastDelayMs.toDouble(), forKey = "lunaison.pin$profileId.last_delay_ms")
        }
    }
}
