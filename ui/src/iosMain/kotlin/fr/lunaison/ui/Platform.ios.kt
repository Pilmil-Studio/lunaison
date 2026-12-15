@file:OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)

package fr.lunaison.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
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
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.data.BackupRestoreSummary
import fr.lunaison.core.data.ImportPlan
import fr.lunaison.core.data.Partner
import fr.lunaison.core.data.PartnerChannel
import fr.lunaison.core.data.PinThrottleState
import fr.lunaison.core.data.isBackupExcluded
import fr.lunaison.core.data.setBackupExcluded
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.PartnerSnapshot
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.tr
import fr.lunaison.ui.backup.AutoBackupStatus
import fr.lunaison.ui.backup.RestoreOffer
import kotlinx.datetime.LocalDate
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
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.create
import platform.Foundation.dataWithContentsOfURL
import platform.UIKit.NSFontAttributeName
import platform.UIKit.NSForegroundColorAttributeName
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

private fun onMain(block: () -> Unit) {
    dispatch_async(dispatch_get_main_queue()) { block() }
}

private fun topViewController(): UIViewController? {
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

private fun ByteArray.toNSData(): NSData =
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
) {
    val document = buildReportDocument(report, medicationLabel, logs, sections, profileName)
    val pdfData = HealthReportPdfIos.render(document)
    val path = NSTemporaryDirectory() + "bilan-lunaison.pdf"
    NSFileManager.defaultManager.createFileAtPath(path, contents = pdfData, attributes = null)
    onMain { presentShareSheet(listOf(NSURL.fileURLWithPath(path))) }
}

// iOS : la feuille de partage propose déjà « Enregistrer dans Fichiers », pas de second bouton.
@Composable
actual fun rememberHealthReportPdfSaver(
    onDone: (success: Boolean) -> Unit,
): ((report: HealthReport, medicationLabel: String, logs: List<DayLog>, sections: Set<ReportSection>, profileName: String?) -> Unit)? = null

actual val importAvailable: Boolean = true

@Composable
actual fun ImportDialogs(showSource: Boolean, onDismiss: () -> Unit, actions: Actions, onResult: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    // Même contrat qu'Android : fichier -> aperçu -> confirmation -> fusion. Rien n'est écrit avant la confirmation.
    var pendingPlan by remember { mutableStateOf<ImportPlan?>(null) }
    var activePickerDelegate by remember { mutableStateOf<NSObject?>(null) }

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

    LaunchedEffect(showSource) {
        if (!showSource) return@LaunchedEffect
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
                val url = didPickDocumentsAtURLs.firstOrNull() as? NSURL
                if (url == null) {
                    onDismiss()
                    return
                }
                val accessed = url.startAccessingSecurityScopedResource()
                val bytes = try {
                    NSData.dataWithContentsOfURL(url)?.toByteArray()
                } finally {
                    if (accessed) url.stopAccessingSecurityScopedResource()
                }
                onDismiss()
                if (bytes == null || bytes.isEmpty()) {
                    onResult(tr("Fichier vide ou illisible.", "Empty or unreadable file.", pl = "Plik jest pusty lub nieczytelny.", uk = "Файл порожній або нечитабельний.", es = "Archivo vacío o ilegible.", de = "Datei leer oder nicht lesbar."))
                } else {
                    preview(bytes)
                }
            }

            override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
                activePickerDelegate = null
                onDismiss()
            }
        }
        activePickerDelegate = delegate
        picker.delegate = delegate
        val presenter = topViewController()
        if (presenter != null) {
            presenter.presentViewController(picker, animated = true, completion = null)
        } else {
            activePickerDelegate = null
            onDismiss()
        }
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
 * Sauvegarde chiffrée complète et restauration : Android seulement pour l'instant. Le document JSON est en commonMain
 * (LunaisonBackup), mais rien n'a été vérifié sur un iPhone : on ne propose pas le bouton.
 */
actual val encryptedBackupAvailable: Boolean = false

@Composable
actual fun RestoreBackupButton(
    label: String,
    onRestore: suspend (json: String) -> BackupRestoreSummary,
    onResult: (String) -> Unit,
    preselected: ByteArray?,
    replacesData: Boolean,
    primary: Boolean,
) = Unit

/*
 * Sauvegarde automatique vers un dossier : Android seulement dans cette étape. Sur iOS, la section est masquée
 * et rien n'est proposé à la restauration.
 */
actual val autoBackupAvailable: Boolean = false

@Composable
actual fun AutoBackupSettings() = Unit

actual suspend fun readAutoBackupStatus(context: PlatformContext): AutoBackupStatus = AutoBackupStatus.Unavailable

actual fun hideBackupCardUntil(context: PlatformContext, date: LocalDate) = Unit

actual fun onAllDataErased(context: PlatformContext) = Unit

actual suspend fun readRestoreOffer(context: PlatformContext): RestoreOffer? = null

actual fun acknowledgeRestoreOffer(context: PlatformContext) = Unit

@Composable
actual fun EncryptedBackupButton(
    label: String,
    fileName: String,
    onProducePayload: suspend () -> String,
    onResult: (String) -> Unit,
) = Unit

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

actual fun syncReminders(settings: AppSettings, prediction: Prediction?) {
    val center = UNUserNotificationCenter.currentNotificationCenter()
    val ids = listOf(ID_LOG_REMINDER, ID_MED_REMINDER, ID_PERIOD_REMINDER)
    center.removePendingNotificationRequestsWithIdentifiers(ids)

    val reminders = settings.reminders
    if (reminders.logReminder != LogReminderMode.OFF) {
        val content = UNMutableNotificationContent().apply {
            setTitle("Lunaison")
            setBody(tr("Prends un instant pour noter ta journée.", "Take a moment to log your day.", pl = "Poświęć chwilę na zapisanie dnia.", uk = "Знайди хвилинку, щоб записати свій день.", es = "Tómate un momento para anotar tu día.", de = "Nimm dir einen Moment, um deinen Tag einzutragen."))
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
        val label = reminders.medicationLabel.trim().ifBlank { tr("Traitement", "Medication", pl = "Lek", uk = "Ліки", es = "Tratamiento", de = "Medikament") }
        val content = UNMutableNotificationContent().apply {
            setTitle("Lunaison")
            setBody(label)
            setSound(UNNotificationSound.defaultSound())
        }
        val components = NSDateComponents().apply {
            setHour(reminders.medicationReminderTime.hour.toLong())
            setMinute(reminders.medicationReminderTime.minute.toLong())
        }
        val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(components, repeats = true)
        center.addNotificationRequest(UNNotificationRequest.requestWithIdentifier(ID_MED_REMINDER, content, trigger), withCompletionHandler = null)
    }

    if (reminders.periodReminder && prediction != null) {
        val targetDate = prediction.start.minusDays(reminders.periodReminderDaysBefore.toLong())
        val content = UNMutableNotificationContent().apply {
            setTitle("Lunaison")
            setBody(tr("Tes règles approchent selon ton estimation.", "Your period may start soon based on your estimate.", pl = "Zbliża się przewidywana miesiączka.", uk = "За твоїм прогнозом незабаром почнеться менструація.", es = "Tu regla se acerca según tu estimación.", de = "Deine Periode nähert sich laut Schätzung."))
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
actual fun rememberPinThrottleStore(): PinThrottleStore = remember {
    val defaults = platform.Foundation.NSUserDefaults.standardUserDefaults
    object : PinThrottleStore {
        override fun load(): PinThrottleState = PinThrottleState(
            failures = defaults.integerForKey("lunaison.pin.failures").toInt(),
            blockedUntil = defaults.doubleForKey("lunaison.pin.blocked_until").toLong(),
            savedAt = defaults.doubleForKey("lunaison.pin.saved_at").toLong(),
            lastDelayMs = defaults.doubleForKey("lunaison.pin.last_delay_ms").toLong(),
        )

        override fun save(state: PinThrottleState) {
            defaults.setInteger(state.failures.toLong(), forKey = "lunaison.pin.failures")
            defaults.setDouble(state.blockedUntil.toDouble(), forKey = "lunaison.pin.blocked_until")
            defaults.setDouble(state.savedAt.toDouble(), forKey = "lunaison.pin.saved_at")
            defaults.setDouble(state.lastDelayMs.toDouble(), forKey = "lunaison.pin.last_delay_ms")
        }
    }
}
