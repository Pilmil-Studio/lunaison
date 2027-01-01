package fr.lunaison.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.semantics.heading
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.lunaison.core.cycle.LogReminderMode
import fr.lunaison.core.cycle.ReminderPlanner
import fr.lunaison.core.cycle.ReminderSettings
import fr.lunaison.core.cycle.TermConvention
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.data.Profile
import fr.lunaison.core.data.withSituation
import fr.lunaison.core.designsystem.ChoiceChips
import fr.lunaison.core.designsystem.LunaButton
import fr.lunaison.core.designsystem.LunaButtonStyle
import fr.lunaison.core.designsystem.dynamicColorsSupported
import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.Situation
import fr.lunaison.core.model.ThemePalette
import kotlinx.coroutines.launch
import fr.lunaison.core.model.tr
import fr.lunaison.core.model.plusHours
import fr.lunaison.core.model.minusHours
import fr.lunaison.core.model.ofEpochDay
import fr.lunaison.core.model.toEpochDay
import fr.lunaison.ui.backup.BackupComparisonButton
import kotlinx.datetime.LocalDate

private val ThemePalette.swatch: Brush
    get() = when (this) {
        ThemePalette.PLUM -> SolidColor(Color(0xFF4A2C4F))
        ThemePalette.SAGE -> SolidColor(Color(0xFF2E5443))
        ThemePalette.OCEAN -> SolidColor(Color(0xFF234A63))
        ThemePalette.TERRACOTTA -> SolidColor(Color(0xFF6E3828))
        ThemePalette.DYNAMIC -> SolidColor(Color(0xFF515961))
    }

@Composable
fun SettingsScreen(
    state: AppState,
    actions: Actions,
    versionName: String,
    onArticle: (String) -> Unit,
    onReplayWelcome: () -> Unit = {},
    onUnlocked: () -> Unit = {},
    remindersInitiallyOpen: Boolean = false,
) {
    val context = rememberPlatformContext()
    val settings = state.settings
    val reminders = settings.reminders
    var confirmErase by rememberSaveable { mutableStateOf(false) }
    var confirmFertility by rememberSaveable { mutableStateOf(false) }
    var showPinSetup by rememberSaveable { mutableStateOf(false) }
    val discretion = LocalDiscretion.current
    var showDecoyPinSetup by rememberSaveable { mutableStateOf(false) }
    var showWipePinSetup by rememberSaveable { mutableStateOf(false) }
    var showWipeExplain by rememberSaveable { mutableStateOf(false) }
    var showPregnancyDate by rememberSaveable { mutableStateOf(false) }
    var showPostpartumOffer by rememberSaveable { mutableStateOf(false) }
    var showPregnancyEndDate by rememberSaveable { mutableStateOf(false) }
    // Situation choisie pendant que la fin de grossesse attend sa date (nom de Situation), null pour « Terminer le suivi ».
    var situationTarget by rememberSaveable { mutableStateOf<String?>(null) }
    var showPostpartumDate by rememberSaveable { mutableStateOf(false) }
    var pregnancyEndedOnDay by rememberSaveable { mutableStateOf<Long?>(null) }
    var showImportSourceDialog by rememberSaveable { mutableStateOf(false) }
    var showLogSectionsChoice by rememberSaveable { mutableStateOf(false) }
    var importResultMessage by rememberSaveable { mutableStateOf<String?>(null) }

    // Hors des sections : le nom suit les réglages (restauration comprise), section repliée ou non.
    var medLabel by rememberSaveable { mutableStateOf(reminders.medicationLabel) }
    var lastSentMedLabel by rememberSaveable { mutableStateOf(reminders.medicationLabel) }
    LaunchedEffect(reminders.medicationLabel) {
        if (reminders.medicationLabel != lastSentMedLabel) {
            medLabel = reminders.medicationLabel
            lastSentMedLabel = reminders.medicationLabel
        }
    }

    val notifications = rememberNotificationAccess()
    val exactAlarms = rememberExactAlarmAccess()
    fun ensureNotifications() {
        if (!notifications.allowed) notifications.request()
    }

    val exportCsv = rememberFileExporter("text/csv") { actions.exportCsv() }

    val privacyTitle = tr6("Ma confidentialité", "My privacy", "Moja prywatność", "Моя приватність", "Mi privacidad", "Meine Privatsphäre")
    var showPrivacy by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = showPrivacy) { showPrivacy = false }
    // Partagés entre les réglages et la page de confidentialité.
    val discretionControls: @Composable () -> Unit = {
        Muted(
            tr6(
                "Pour que personne d'autre que vous ne voie ce que contient Lunaison, même avec votre téléphone en main.",
                "So that no one but you sees what Lunaison holds, even with your phone in their hands.",
                "Aby nikt poza tobą nie zobaczył, co zawiera Lunaison, nawet mając twój telefon w ręku.",
                "Щоб ніхто, крім вас, не бачив, що містить Lunaison, навіть тримаючи ваш телефон.",
                "Para que nadie más que tú vea lo que contiene Lunaison, aunque tenga tu teléfono en la mano.",
                "Damit niemand außer dir sieht, was Lunaison enthält, selbst mit deinem Telefon in der Hand.",
            ),
        )
        SwitchRow(
            tr("Verrouiller l'application par code à 4 chiffres", "Lock the app with a 4-digit PIN", pl = "Zablokuj aplikację 4-cyfrowym kodem", uk = "Заблокувати застосунок 4-значним кодом", es = "Bloquear la aplicación con un código de 4 dígitos", de = "App mit 4-stelligem Code sperren"),
            checked = settings.pinHash != null,
            onChange = { on ->
                if (on) {
                    showPinSetup = true
                } else {
                    // Sans code principal, ni leurre, ni effacement, ni empreinte n'ont de sens.
                    actions.updateSettings { it.copy(pinHash = null, decoyPinHash = null, wipePinHash = null, biometricUnlock = false) }
                }
            },
        )
        val realPinHash = settings.pinHash
        if (realPinHash != null) {
            val biometric = discretion.biometric
            if (biometric != null && biometric.available) {
                SwitchRow(
                    DiscretionTexts.useBiometric,
                    checked = settings.biometricUnlock,
                    onChange = { on ->
                        if (on) {
                            // On vérifie une fois que la reconnaissance fonctionne avant de l'activer.
                            biometric.authenticate(DiscretionTexts.biometricPromptTitle, DiscretionTexts.useCode) {
                                actions.updateSettings { it.copy(biometricUnlock = true) }
                            }
                        } else {
                            actions.updateSettings { it.copy(biometricUnlock = false) }
                        }
                    },
                )
                Muted(
                    tr6(
                        "Le code reste demandé si la reconnaissance échoue. L'empreinte ouvre toujours vos vraies données : si quelqu'un peut vous forcer à poser le doigt, préférez le code.",
                        "The code is still asked if recognition fails. Fingerprint always opens your real data: if someone could force your finger, prefer the code.",
                        "Kod jest nadal wymagany, jeśli rozpoznanie się nie powiedzie. Odcisk palca zawsze otwiera twoje prawdziwe dane: jeśli ktoś mógłby zmusić cię do przyłożenia palca, wybierz kod.",
                        "Якщо розпізнавання не вдасться, код усе одно запитають. Відбиток завжди відкриває ваші справжні дані: якщо хтось може змусити вас прикласти палець, обирайте код.",
                        "Se sigue pidiendo el código si el reconocimiento falla. La huella siempre abre tus datos reales: si alguien puede obligarte a poner el dedo, mejor usa el código.",
                        "Der Code wird weiterhin abgefragt, wenn die Erkennung fehlschlägt. Der Fingerabdruck öffnet immer deine echten Daten: Wenn dich jemand zwingen könnte, den Finger aufzulegen, nutze lieber den Code.",
                    ),
                )
            }
        }
        // Avec le leurre, ces deux réglages restent invisibles : ils n'existent pas pour la personne qui les voit.
        if (settings.pinHash != null && !actions.isDecoy) {
            SwitchRow(
                tr("Code PIN leurre (ouvre un journal factice)", "Decoy PIN (opens dummy data)", pl = "Zastępczy kod PIN (otwiera fikcyjne dane)", uk = "Фальшивий PIN-код (відкриває фіктивні дані)", es = "PIN señuelo (abre datos ficticios)", de = "Tarn-PIN (öffnet Beispieldaten)"),
                checked = settings.decoyPinHash != null,
                onChange = { on ->
                    if (on) showDecoyPinSetup = true
                    else actions.updateSettings { it.copy(decoyPinHash = null) }
                },
            )
            SwitchRow(
                tr("Code PIN d'effacement rapide", "Quick-wipe PIN", pl = "Kod PIN szybkiego usuwania", uk = "PIN-код швидкого видалення", es = "PIN de borrado rápido", de = "Schnelllösch-PIN"),
                checked = settings.wipePinHash != null,
                onChange = { on ->
                    if (on) showWipeExplain = true
                    else actions.updateSettings { it.copy(wipePinHash = null) }
                },
            )
        }
        Muted(tr("Quand le code est activé, l'aperçu de l'application est également masqué dans le sélecteur d'applications récentes.", "When the PIN is enabled, the app preview is also hidden in the recent apps switcher.", pl = "Gdy kod jest włączony, podgląd aplikacji jest też ukrywany w przełączniku ostatnich aplikacji.", uk = "Коли код увімкнено, попередній перегляд застосунку також приховується в перемикачі нещодавніх застосунків.", es = "Cuando el código está activado, la vista previa de la aplicación también se oculta en el selector de aplicaciones recientes.", de = "Ist der Code aktiviert, wird auch die Vorschau der App in der Übersicht der zuletzt verwendeten Apps ausgeblendet."))
        Muted(tr("Sur l'écran verrouillé, les notifications n'affichent que « Lunaison ».", "On the lock screen, notifications only show \"Lunaison\".", pl = "Na ekranie blokady powiadomienia pokazują tylko „Lunaison”.", uk = "На заблокованому екрані сповіщення показують лише «Lunaison».", es = "En la pantalla de bloqueo, las notificaciones solo muestran «Lunaison».", de = "Auf dem Sperrbildschirm zeigen Benachrichtigungen nur „Lunaison“ an."))
        SwitchRow(
            tr6("Notifications et widget discrets", "Discreet notifications and widget", "Dyskretne powiadomienia i widżet", "Непомітні сповіщення та віджет", "Notificaciones y widget discretos", "Unauffällige Benachrichtigungen und Widget"),
            checked = settings.discreetNotifications,
            onChange = { on -> actions.updateSettings { it.copy(discreetNotifications = on) } },
        )
        Muted(
            tr6(
                "Même téléphone déverrouillé, les rappels n'affichent que « Lunaison » et « Vous avez un rappel », sans bouton d'action, et le widget n'affiche plus le jour du cycle.",
                "Even when the phone is unlocked, reminders only show \"Lunaison\" and \"You have a reminder\", with no action button, and the widget no longer shows the cycle day.",
                "Nawet na odblokowanym telefonie przypomnienia pokazują tylko „Lunaison” i „Masz przypomnienie”, bez przycisku akcji, a widżet nie pokazuje już dnia cyklu.",
                "Навіть на розблокованому телефоні нагадування показують лише «Lunaison» і «У вас є нагадування», без кнопки дії, а віджет більше не показує день циклу.",
                "Incluso con el teléfono desbloqueado, los recordatorios solo muestran «Lunaison» y «Tienes un recordatorio», sin botón de acción, y el widget ya no muestra el día del ciclo.",
                "Auch bei entsperrtem Telefon zeigen Erinnerungen nur „Lunaison“ und „Du hast eine Erinnerung“, ohne Aktionsknopf, und das Widget zeigt den Zyklustag nicht mehr an.",
            ),
        )
    }
    val dataControls: @Composable () -> Unit = {
        if (cloudBackupControllable) {
            val platformContext = rememberPlatformContext()
            var backupOn by remember { mutableStateOf(isCloudBackupEnabled(platformContext)) }
            if (cloudBackupOptIn) {
                Text(
                    tr(
                        fr = "Tout est enregistré sur ce téléphone. Lunaison n'a pas accès à Internet et n'envoie rien. Les options de sauvegarde sont dans le bloc « Sauvegarde » ci-dessous.",
                        en = "Everything is saved on this phone. Lunaison has no Internet access and sends nothing. The backup options are in the \"Backup\" block below.",
                        pl = "Wszystko jest zapisane na tym telefonie. Lunaison nie ma dostępu do internetu i niczego nie wysyła. Opcje kopii zapasowej są w bloku „Kopia zapasowa” poniżej.",
                        uk = "Усе зберігається на цьому телефоні. Lunaison не має доступу до інтернету й нічого не надсилає. Параметри резервного копіювання містяться в блоці «Резервне копіювання» нижче.",
                        es = "Todo se guarda en este teléfono. Lunaison no tiene acceso a Internet y no envía nada. Las opciones de copia están en el bloque «Copia de seguridad» de abajo.",
                        de = "Alles wird auf diesem Handy gespeichert. Lunaison hat keinen Internetzugriff und sendet nichts. Die Sicherungsoptionen findest du unten im Block „Sicherung“.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                Text(
                    tr(
                    fr = "Tout est enregistré sur cet iPhone. Lunaison n'a pas accès à Internet et n'envoie rien. Si la sauvegarde iCloud de votre iPhone est activée, vos données en font partie, sous le contrôle de votre compte Apple. Vous pouvez les en exclure ci-dessous.",
                    en = "Everything is saved on this iPhone. Lunaison has no Internet access and sends nothing. If your iPhone's iCloud backup is on, your data is part of it, under the control of your Apple account. You can exclude it below.",
                    pl = "Wszystko jest zapisane na tym iPhonie. Lunaison nie ma dostępu do internetu i niczego nie wysyła. Jeśli kopia zapasowa iCloud na Twoim iPhonie jest włączona, Twoje dane są w niej zawarte, pod kontrolą Twojego konta Apple. Możesz je z niej wyłączyć poniżej.",
                    uk = "Усе зберігається на цьому iPhone. Lunaison не має доступу до інтернету й нічого не надсилає. Якщо резервне копіювання iCloud на вашому iPhone увімкнено, ваші дані входять до нього під контролем вашого облікового запису Apple. Нижче можна виключити їх із копії.",
                    es = "Todo se guarda en este iPhone. Lunaison no tiene acceso a Internet y no envía nada. Si la copia de seguridad de iCloud de tu iPhone está activada, tus datos forman parte de ella, bajo el control de tu cuenta de Apple. Puedes excluirlos abajo.",
                    de = "Alles wird auf diesem iPhone gespeichert. Lunaison hat keinen Internetzugriff und sendet nichts. Ist die iCloud-Sicherung deines iPhones aktiviert, sind deine Daten darin enthalten, unter der Kontrolle deines Apple-Kontos. Unten kannst du sie ausschließen.",
                ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                SwitchRow(
                    tr("Inclure dans la sauvegarde iCloud", "Include in iCloud backup", pl = "Uwzględnij w kopii zapasowej iCloud", uk = "Включити в резервну копію iCloud", es = "Incluir en la copia de seguridad de iCloud", de = "In die iCloud-Sicherung aufnehmen"),
                    checked = backupOn,
                    onChange = { backupOn = it; setCloudBackupEnabled(platformContext, it) },
                )
            }
        } else {
            Text(
                tr6(
                    "Vos données restent sur ce téléphone. Lunaison n'a pas accès à Internet et n'envoie rien.",
                    "Your data stays on this phone. Lunaison has no Internet access and sends nothing.",
                    "Twoje dane zostają na tym telefonie. Lunaison nie ma dostępu do internetu i niczego nie wysyła.",
                    "Ваші дані залишаються на цьому телефоні. Lunaison не має доступу до інтернету й нічого не надсилає.",
                    "Tus datos se quedan en este teléfono. Lunaison no tiene acceso a Internet y no envía nada.",
                    "Deine Daten bleiben auf diesem Telefon. Lunaison hat keinen Internetzugriff und sendet nichts.",
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        if (encryptedBackupAvailable || (autoBackupAvailable && !actions.isDecoy)) {
            SettingsDivider()
            SettingsSubtitle(tr6("Sauvegarde", "Backup", "Kopia zapasowa", "Резервне копіювання", "Copia de seguridad", "Sicherung"))
            val fullBackupAllowed = key(actions, state.profiles, state.profileLocked) {
                produceState<Boolean?>(initialValue = null) {
                    value = !state.profileLocked && actions.fullBackupAllowed()
                }.value
            }
            if (encryptedBackupAvailable) {
                Muted(
                    tr6(
                        "Si vous perdez ou changez de téléphone, une sauvegarde permet de tout retrouver. C'est un fichier protégé par un mot de passe que vous choisissez : rangez-le ailleurs que sur ce téléphone (ordinateur, clé USB, messagerie).",
                        "If you lose or change your phone, a backup lets you get everything back. It is a file protected by a password you choose: keep it somewhere other than this phone (computer, USB stick, email).",
                        "Jeśli zgubisz lub zmienisz telefon, kopia zapasowa pozwoli odzyskać wszystko. To plik chroniony wybranym przez ciebie hasłem: przechowuj go poza tym telefonem (komputer, pendrive, poczta).",
                        "Якщо ви загубите або зміните телефон, резервна копія дозволить усе відновити. Це файл, захищений обраним вами паролем: зберігайте його не на цьому телефоні (комп'ютер, флешка, пошта).",
                        "Si pierdes o cambias de teléfono, una copia te permite recuperarlo todo. Es un archivo protegido con una contraseña que tú eliges: guárdalo fuera de este teléfono (ordenador, memoria USB, correo).",
                        "Wenn du dein Telefon verlierst oder wechselst, bringt eine Sicherung alles zurück. Es ist eine Datei, geschützt durch ein Passwort deiner Wahl: Bewahre sie außerhalb dieses Telefons auf (Computer, USB-Stick, E-Mail).",
                    ),
                )
                if (!actions.isDecoy) {
                    val name = state.activeProfile?.name.orEmpty()
                    Muted(tr6(
                        "Une copie individuelle contient uniquement le profil actif. Utilisez les boutons de profil pour la restaurer. La copie complète inclut tous les profils.",
                        "An individual copy contains only the active profile. Restore it using the profile buttons. A full backup includes all profiles.",
                        "Kopia indywidualna obejmuje tylko aktywny profil. Przywróć ją przyciskami profilu. Pełna kopia obejmuje wszystkie profile.",
                        "Окрема копія містить лише активний профіль. Відновіть її кнопками профілю. Повна копія містить усі профілі.",
                        "La copia individual solo incluye el perfil activo. Restáurala con los botones de perfil. La copia completa incluye todos los perfiles.",
                        "Die Einzelkopie enthält nur das aktive Profil. Nutze zum Wiederherstellen die Profiltasten. Die vollständige Sicherung enthält alle Profile.",
                    ))
                    EncryptedBackupButton(
                        label = tr6("Sauvegarder ce profil", "Back up this profile", "Kopia tego profilu", "Зберегти профіль", "Guardar este perfil", "Dieses Profil sichern"),
                        fileName = "lunaison-profil.pilmil",
                        onProducePayload = { actions.exportIndividual() },
                        onResult = { importResultMessage = it },
                    )
                    if (state.profiles.size < Profile.MAX_PROFILES) {
                        RestoreBackupButton(
                            label = tr6("Restaurer dans un nouveau profil", "Restore as a new profile", "Przywróć jako nowy profil", "Відновити як новий профіль", "Restaurar en un perfil nuevo", "Als neues Profil wiederherstellen"),
                            onRestore = { actions.restoreIndividual(it, true) },
                            onResult = { importResultMessage = it },
                            replacesData = false,
                        )
                    }
                    RestoreBackupButton(
                        label = tr6("Remplacer ce profil ($name)", "Replace this profile ($name)", "Zastąp profil ($name)", "Замінити профіль ($name)", "Reemplazar perfil ($name)", "Profil ersetzen ($name)"),
                        onRestore = { actions.restoreIndividual(it, false) },
                        onResult = { importResultMessage = it },
                    )
                }
                if (fullBackupAllowed == true) {
                    EncryptedBackupButton(
                        label = tr6("Sauvegarde complète", "Full backup", "Pełna kopia", "Повна копія", "Copia completa", "Vollständige Sicherung"),
                        fileName = "lunaison.pilmil",
                        onProducePayload = { actions.exportBackup() },
                        onResult = { importResultMessage = it },
                    )
                    if (!actions.isDecoy) {
                        RestoreBackupButton(
                            label = tr6("Récupérer une sauvegarde", "Restore a backup", "Przywróć kopię zapasową", "Відновити резервну копію", "Recuperar una copia", "Sicherung wiederherstellen"),
                            onRestore = { actions.restoreBackup(it) },
                            onResult = { importResultMessage = it },
                        )
                    }
                } else if (fullBackupAllowed == false) {
                    Muted(tr6(
                        "Un profil a son propre code. Utilisez les copies individuelles. Pour gérer les sauvegardes complètes, retirez les codes de profil.",
                        "A profile has its own PIN. Use individual backups. To manage full backups, remove profile PINs.",
                        "Profil ma własny PIN. Użyj kopii indywidualnych. Aby zarządzać pełnymi kopiami, usuń kody profili.",
                        "Профіль має власний ПІН. Використовуйте окремі копії. Для керування повними копіями видаліть ПІНи профілів.",
                        "Un perfil tiene PIN propio. Usa copias individuales. Para gestionar las copias completas, quita los PIN de perfil.",
                        "Ein Profil hat eine eigene PIN. Nutze Einzelsicherungen. Entferne die Profil-PINs, um vollständige Sicherungen zu verwalten.",
                    ))
                }
            }
            // La copie automatique vit dans le même bloc : pas de section séparée à chercher.
            if (autoBackupAvailable && !actions.isDecoy) {
                AutoBackupSettings(fullBackupAllowed == true)
            } else if (!autoBackupAvailable && !actions.isDecoy) {
                PlatformUnavailableNotice(
                    tr6(
                        "La sauvegarde automatique vers un dossier est disponible sur Android uniquement. Sur iOS, utilisez la sauvegarde manuelle .pilmil.",
                        "Automatic backup to a folder is available on Android only. On iOS, use manual .pilmil backup.",
                        "Automatyczna kopia do folderu jest dostępna tylko na Androidzie. Na iOS użyj ręcznej kopii .pilmil.",
                        "Автоматична копія в теку доступна лише на Android. На iOS використовуйте ручну копію .pilmil.",
                        "La copia automática en una carpeta solo está disponible en Android. En iOS usa la copia manual .pilmil.",
                        "Die automatische Sicherung in einen Ordner ist nur auf Android verfügbar. Auf iOS die manuelle .pilmil-Sicherung nutzen.",
                    ),
                )
            }
            BackupComparisonButton()
        }
        if (importAvailable) {
            SettingsDivider()
            SettingsSubtitle(tr6("Venir d'une autre appli", "Coming from another app", "Przejście z innej aplikacji", "Перехід з іншого застосунку", "Venir de otra aplicación", "Von einer anderen App wechseln"))
            Muted(
                tr6(
                    "Reprenez votre historique de règles pour que les prévisions soient justes dès le début.",
                    "Bring your period history over so predictions are accurate from the start.",
                    "Przenieś historię miesiączek, aby prognozy były trafne od początku.",
                    "Перенесіть історію менструацій, щоб прогнози були точними від початку.",
                    "Trae tu historial de reglas para que las previsiones sean precisas desde el principio.",
                    "Übernimm deinen Periodenverlauf, damit die Vorhersagen von Anfang an stimmen.",
                ),
            )
            LunaButton(
                tr6("Importer mon historique", "Import my history", "Importuj moją historię", "Імпортувати мою історію", "Importar mi historial", "Meinen Verlauf importieren"),
                onClick = { showImportSourceDialog = true },
                style = LunaButtonStyle.Outlined,
            )
        }
        importResultMessage?.let { msg ->
            Muted(msg)
        }
        SettingsDivider()
        LunaButton(
            tr6("Exporter un tableau (CSV)", "Export a spreadsheet (CSV)", "Eksportuj arkusz (CSV)", "Експортувати таблицю (CSV)", "Exportar una tabla (CSV)", "Tabelle exportieren (CSV)"),
            onClick = { exportCsv(csvFileName(state.exportProfileName)) },
            style = LunaButtonStyle.Outlined,
        )
        Muted(
            tr6(
                "Toutes vos journées dans un tableau, à ouvrir avec un tableur. Ce fichier n'est pas protégé par un mot de passe : ne le partagez qu'en connaissance de cause.",
                "All your days in a table, to open with a spreadsheet. This file has no password: only share it knowingly.",
                "Wszystkie dni w tabeli do otwarcia w arkuszu kalkulacyjnym. Ten plik nie ma hasła: udostępniaj go świadomie.",
                "Усі ваші дні в таблиці, яку можна відкрити в табличному редакторі. Цей файл не має пароля: діліться ним свідомо.",
                "Todos tus días en una tabla, para abrir con una hoja de cálculo. Este archivo no tiene contraseña: compártelo solo sabiendo lo que haces.",
                "Alle deine Tage in einer Tabelle, zum Öffnen mit einer Tabellenkalkulation. Diese Datei hat kein Passwort: Teile sie nur bewusst.",
            ),
        )
        SettingsDivider()
        LunaButton(tr("Tout effacer", "Erase everything", pl = "Usuń wszystko", uk = "Стерти все", es = "Borrar todo", de = "Alles löschen"), onClick = { confirmErase = true }, style = LunaButtonStyle.Quiet)
        Muted(
            tr6(
                "Supprime définitivement tout ce que Lunaison a enregistré sur ce téléphone.",
                "Permanently deletes everything Lunaison has saved on this phone.",
                "Trwale usuwa wszystko, co Lunaison zapisała na tym telefonie.",
                "Остаточно видаляє все, що Lunaison зберегла на цьому телефоні.",
                "Borra para siempre todo lo que Lunaison ha guardado en este teléfono.",
                "Löscht endgültig alles, was Lunaison auf diesem Telefon gespeichert hat.",
            ),
        )
    }
    val discretionTitle = tr6("Confidentialité", "Privacy", "Prywatność", "Приватність", "Privacidad", "Privatsphäre")
    val discretionSummary = if (settings.pinHash != null) {
        tr6("Code PIN actif", "PIN active", "PIN aktywny", "PIN активний", "PIN activo", "PIN aktiv")
    } else {
        ""
    }
    val dataTitle = tr("Mes données", "My data", pl = "Moje dane", uk = "Мої дані", es = "Mis datos", de = "Meine Daten")
    // Garde les sections ouvertes et le défilement au retour de la page de confidentialité.
    val mainPage = rememberSaveableStateHolder()

    if (showPrivacy) Page {
        PageTitle(privacyTitle, onBack = { showPrivacy = false })
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(tr6(
                "Votre journal reste sur cet appareil. Les copies exportées peuvent être lues en dehors de Lunaison. Le code de l’application est commun aux profils.",
                "Your journal stays on this device. Exported copies can be read outside Lunaison. All profiles share the app PIN.",
                "Dziennik pozostaje na urządzeniu. Kopie można odczytać poza Lunaison. Kod PIN jest wspólny dla wszystkich profili.",
                "Щоденник залишається на пристрої. Експортовані копії можна читати поза Lunaison. Профілі мають спільний PIN.",
                "Tu diario se queda en el dispositivo. Las copias exportadas se pueden leer fuera de Lunaison. Los perfiles comparten el PIN.",
                "Dein Tagebuch bleibt auf diesem Gerät. Exporte sind außerhalb von Lunaison lesbar. Alle Profile teilen sich die App-PIN.",
            ))
            if (settings.isAdult) settings.partnerSharedOn?.let { date ->
                Text(tr6(
                    "Dernier code partenaire affiché ou envoyé", "Last partner code shown or sent",
                    "Ostatni kod pokazany lub wysłany", "Останній показаний або надісланий код",
                    "Último código mostrado o enviado", "Zuletzt angezeigter oder gesendeter Code",
                ) + " · " + Format.dayMonthYear(date))
            }
            TextButton(onClick = { openLink(context, Links.PRIVACY) }) {
                Text(tr6("Politique de confidentialité", "Privacy policy", "Polityka prywatności", "Політика конфіденційності", "Política de privacidad", "Datenschutz"))
            }
        }
        SettingsGroup(discretionTitle, initiallyExpanded = true) { discretionControls() }
        SettingsGroup(dataTitle, initiallyExpanded = true) { dataControls() }
    } else mainPage.SaveableStateProvider("principal") {
        Page {
            PageTitle(tr("Réglages", "Settings", pl = "Ustawienia", uk = "Налаштування", es = "Ajustes", de = "Einstellungen"))

            // Proposée aussi dans le leurre : son absence trahirait la session. La démonstration ne lit que des données
            // fictives en mémoire, distinctes de celles du leurre, et n'a accès à aucun dépôt.
            var showDemo by remember { mutableStateOf(false) }
            if (showDemo) DemoPreviewDialog(state.today, onDismiss = { showDemo = false })

            SettingsGroup(tr6("Profil et suivi", "Profile and tracking", "Profil i śledzenie", "Профіль і відстеження", "Perfil y seguimiento", "Profil und Erfassung")) {
                ProfilesSection(state, actions)
                SettingsDivider()
                SettingsSubtitle(tr("Ma situation", "My situation", pl = "Moja sytuacja", uk = "Моя ситуація", es = "Mi situación", de = "Meine Situation"))
                Text(tr("Tranche d'âge", "Age group", pl = "Grupa wiekowa", uk = "Вікова група", es = "Grupo de edad", de = "Altersgruppe"), style = MaterialTheme.typography.titleSmall)
                ChoiceChips(
                    options = AgeGroup.entries,
                    label = { if (it == AgeGroup.UNDER_18) tr("Moins de 18 ans", "Under 18", pl = "Poniżej 18 lat", uk = "Молодше 18 років", es = "Menos de 18 años", de = "Unter 18") else tr("18 ans ou plus", "18 or over", pl = "18 lat lub więcej", uk = "18 років або більше", es = "18 años o más", de = "18 oder älter") },
                    isSelected = { it == settings.baseline.ageGroup },
                    onToggle = { group ->
                        actions.updateSettings {
                            // Le partage est réservé aux adultes : on l'efface si la tranche change.
                            it.copy(baseline = it.baseline.copy(ageGroup = group), partner = if (group == AgeGroup.ADULT) it.partner else null, showFertility = it.showFertility && group == AgeGroup.ADULT)
                        }
                    },
                )
                Muted(tr("Elle règle les repères de cycle normal et l'accès au partage.", "It sets the normal cycle ranges and access to sharing.", pl = "Określa typowe zakresy cyklu i dostęp do udostępniania.", uk = "Вона визначає звичні межі циклу та доступ до обміну.", es = "Define los intervalos habituales del ciclo y el acceso a compartir.", de = "Sie legt die üblichen Zyklusbereiche und den Zugang zum Teilen fest."))
                SettingsDivider()
                Text(tr6("Situation", "Situation", "Sytuacja", "Ситуація", "Situación", "Situation"), style = MaterialTheme.typography.titleSmall)
                SituationPicker(
                    selected = settings.situation,
                    onSelect = { target ->
                        when {
                            target == settings.situation -> Unit
                            // Quitter la grossesse passe par la date de fin, comme avant.
                            settings.situation == Situation.PREGNANT -> {
                                situationTarget = target.name
                                showPregnancyEndDate = true
                            }
                            // La grossesse demande sa date de départ, le post-partum la date de naissance ou de fin.
                            target == Situation.PREGNANT -> showPregnancyDate = true
                            target == Situation.POSTPARTUM -> showPostpartumDate = true
                            else -> actions.updateSettings { it.withSituation(target) }
                        }
                    },
                )
                if (settings.situation == Situation.PREGNANT) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showPregnancyDate = true }) {
                            Text(tr6("Modifier la date de départ", "Change the start date", "Zmień datę początkową", "Змінити початкову дату", "Cambiar la fecha de inicio", "Startdatum ändern"))
                        }
                        TextButton(onClick = {
                            situationTarget = null
                            showPregnancyEndDate = true
                        }) {
                            Text(tr6("Terminer le suivi", "End tracking", "Zakończ śledzenie", "Завершити відстеження", "Terminar el seguimiento", "Begleitung beenden"))
                        }
                    }
                }
                if (settings.situation == Situation.POSTPARTUM && settings.postpartumSince != null) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showPostpartumDate = true }) {
                            Text(tr6("Modifier la date", "Change the date", "Zmień datę", "Змінити дату", "Cambiar la fecha", "Datum ändern"))
                        }
                    }
                }
                SettingsDivider()
                // Réglage réservé aux adultes, désactivé par défaut ; l'activation passe par un avertissement.
                if (settings.isAdult) {
                    SwitchRow(
                        tr("Afficher la fenêtre fertile estimée", "Show estimated fertile window", pl = "Pokaż szacowane dni płodne", uk = "Показувати орієнтовне фертильне вікно", es = "Mostrar la ventana fértil estimada", de = "Geschätztes fruchtbares Fenster anzeigen"),
                        checked = settings.showFertility,
                        onChange = { on -> if (on) confirmFertility = true else actions.updateSettings { it.copy(showFertility = false) } },
                    )
                }
                SwitchRow(
                    tr("Suivre les signes d'ovulation (glaire cervicale, température)", "Track ovulation signs (cervical mucus, temperature)", pl = "Śledź oznaki owulacji (śluz szyjkowy, temperatura)", uk = "Стежити за ознаками овуляції (цервікальний слиз, температура)", es = "Seguir los signos de ovulación (moco cervical, temperatura)", de = "Eisprungzeichen verfolgen (Zervixschleim, Temperatur)"),
                    checked = settings.trackOvulationSigns,
                    onChange = { on -> actions.updateSettings { it.copy(trackOvulationSigns = on) } },
                )
                Muted(tr("Permet de noter chaque jour l'aspect de la glaire et la température basale au réveil pour repérer l'ovulation.", "Allows logging cervical mucus and morning basal temperature to track ovulation signs.", pl = "Pozwala codziennie zapisywać wygląd śluzu i podstawową temperaturę ciała po przebudzeniu, aby rozpoznać owulację.", uk = "Дає змогу щодня записувати вигляд слизу та базальну температуру після пробудження, щоб відстежувати овуляцію.", es = "Permite anotar cada día el aspecto del moco y la temperatura basal al despertar para detectar la ovulación.", de = "Ermöglicht es, jeden Tag das Aussehen des Zervixschleims und die Basaltemperatur nach dem Aufwachen einzutragen, um den Eisprung zu erkennen."))
                SettingsDivider()
                // Même fenêtre que le lien en bas de la saisie du jour.
                LunaButton(chooseSectionsLabel(), onClick = { showLogSectionsChoice = true }, style = LunaButtonStyle.Outlined)
                Muted(tr6(
                    "Choisissez les sections affichées dans la saisie du jour : symptômes, humeur, glaires, contraception, médicaments, poids...",
                    "Choose which sections the daily log shows: symptoms, mood, discharge, contraception, medications, weight...",
                    "Wybierz sekcje widoczne w zapisie dnia: objawy, nastrój, śluz, antykoncepcja, leki, waga...",
                    "Оберіть розділи, які показує запис дня: симптоми, настрій, виділення, контрацепція, ліки, вага...",
                    "Elige las secciones que muestra el registro del día: síntomas, ánimo, flujo, anticoncepción, medicamentos, peso...",
                    "Wähle die Bereiche, die der Tageseintrag zeigt: Symptome, Stimmung, Ausfluss, Verhütung, Medikamente, Gewicht...",
                ))
            }

            SettingsGroup(discretionTitle, summary = discretionSummary) {
                LunaButton(privacyTitle, onClick = { showPrivacy = true }, style = LunaButtonStyle.Outlined)
                discretionControls()
            }

            SettingsGroup(
                dataTitle,
                summary = tr6("Sauvegarde, import et export", "Backup, import and export", "Kopia, import i eksport", "Резервна копія, імпорт та експорт", "Copia, importación y exportación", "Sicherung, Import und Export"),
            ) { dataControls() }

            val anyReminder = reminders.periodReminder ||
                reminders.logReminder != LogReminderMode.OFF ||
                reminders.medicationReminder ||
                settings.protectionReminder
            val remindersBlocked = anyReminder && !notifications.allowed
            SettingsGroup(
                title = tr6("Affichage et rappels", "Display and reminders", "Wygląd i przypomnienia", "Вигляд і нагадування", "Apariencia y recordatorios", "Anzeige und Erinnerungen"),
                summary = if (remindersBlocked) tr6("Notifications bloquées", "Notifications blocked", "Powiadomienia zablokowane", "Сповіщення заблоковано", "Notificaciones bloqueadas", "Benachrichtigungen blockiert") else settings.themePalette.label,
                initiallyExpanded = remindersInitiallyOpen,
            ) {
                SettingsSubtitle(tr("Rappels", "Reminders", pl = "Przypomnienia", uk = "Нагадування", es = "Recordatorios", de = "Erinnerungen"))
                ReminderProfileNote(state)
                if (remindersBlocked) {
                    Muted(tr("Les notifications sont refusées : aucun rappel ne sera envoyé. Vous pouvez les autoriser à tout moment dans les réglages d'${platformName}.", "Notifications are blocked: no reminder will be sent. You can allow them at any time in ${platformName} settings.", pl = "Powiadomienia są zablokowane: żadne przypomnienie nie zostanie wysłane. Możesz je włączyć w dowolnej chwili w ustawieniach ${platformName}.", uk = "Сповіщення заблоковано: нагадування не надходитимуть. Ви можете дозволити їх будь-коли в налаштуваннях ${platformName}.", es = "Las notificaciones están bloqueadas: no se enviará ningún aviso. Puedes permitirlas en cualquier momento en los ajustes de ${platformName}.", de = "Benachrichtigungen sind blockiert: Es wird keine Erinnerung gesendet. Du kannst sie jederzeit in den ${platformName}-Einstellungen erlauben."))
                    LunaButton(
                        tr("Ouvrir les réglages d'${platformName}", "Open ${platformName} settings", pl = "Otwórz ustawienia ${platformName}", uk = "Відкрити налаштування ${platformName}", es = "Abrir los ajustes de ${platformName}", de = "${platformName}-Einstellungen öffnen"),
                        onClick = notifications.openSettings,
                        style = LunaButtonStyle.Outlined,
                    )
                }
                Text(tr("Règles et carnet", "Period & daily log", pl = "Miesiączka i dziennik", uk = "Менструація й щоденник", es = "Regla y registro diario", de = "Periode und Tagebuch"), style = MaterialTheme.typography.titleSmall)
                SwitchRow(
                    tr("Prévenir avant mes règles", "Notify me before my period", pl = "Powiadom mnie przed miesiączką", uk = "Попереджати перед менструацією", es = "Avisarme antes de mi regla", de = "Vor meiner Periode benachrichtigen"),
                    checked = reminders.periodReminder,
                    onChange = { on ->
                        if (on) ensureNotifications()
                        actions.updateSettings { it.copy(reminders = it.reminders.copy(periodReminder = on)) }
                    },
                )
                AnimatedVisibility(
                    visible = reminders.periodReminder,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    val days = reminders.periodReminderDaysBefore
                    Stepper(
                        label = if (days == 0) tr("Le jour même", "On the day", pl = "Tego samego dnia", uk = "Того самого дня", es = "El mismo día", de = "Am selben Tag") else tr("${Format.days(days)} avant", "${Format.days(days)} before", pl = "${Format.days(days)} wcześniej", uk = "За ${Format.days(days)} до", es = "${Format.days(days)} antes", de = "${Format.days(days)} vorher"),
                        onMinus = { actions.updateSettings { it.copy(reminders = it.reminders.copy(periodReminderDaysBefore = (days - 1).coerceAtLeast(0))) } },
                        onPlus = { actions.updateSettings { it.copy(reminders = it.reminders.copy(periodReminderDaysBefore = (days + 1).coerceAtMost(7))) } },
                        what = tr("le nombre de jours avant les règles", "the number of days before the period", pl = "liczbę dni przed miesiączką", uk = "кількість днів до місячних", es = "los días antes de la regla", de = "die Tage vor der Periode"),
                    )
                }
                Text(tr("Rappel pour noter ma journée", "Reminder to log my day", pl = "Przypomnienie o zapisaniu dnia", uk = "Нагадування записати мій день", es = "Recordatorio para anotar mi día", de = "Erinnerung, meinen Tag einzutragen"), style = MaterialTheme.typography.bodyMedium)
                ChoiceChips(
                    options = LogReminderMode.entries,
                    label = {
                        when (it) {
                            LogReminderMode.OFF -> tr("Jamais", "Never", pl = "Nigdy", uk = "Ніколи", es = "Nunca", de = "Nie")
                            LogReminderMode.AROUND_PERIOD -> tr("Autour des règles", "Around my period", pl = "Wokół miesiączki", uk = "Навколо менструації", es = "Alrededor de la regla", de = "Rund um die Periode")
                            LogReminderMode.DAILY -> tr("Tous les jours", "Every day", pl = "Codziennie", uk = "Щодня", es = "Todos los días", de = "Jeden Tag")
                        }
                    },
                    isSelected = { it == reminders.logReminder },
                    onToggle = { mode ->
                        if (mode != LogReminderMode.OFF) ensureNotifications()
                        actions.updateSettings { it.copy(reminders = it.reminders.copy(logReminder = mode)) }
                    },
                )
                AnimatedVisibility(
                    visible = reminders.logReminder != LogReminderMode.OFF,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    val time = reminders.logReminderTime
                    Stepper(
                        label = clockLabel(time),
                        onMinus = { actions.updateSettings { it.copy(reminders = it.reminders.copy(logReminderTime = time.shiftMinutes(-REMINDER_STEP_MINUTES))) } },
                        onPlus = { actions.updateSettings { it.copy(reminders = it.reminders.copy(logReminderTime = time.shiftMinutes(REMINDER_STEP_MINUTES))) } },
                        what = tr("l'heure du rappel", "the reminder time", pl = "godzinę przypomnienia", uk = "час нагадування", es = "la hora del recordatorio", de = "die Erinnerungszeit"),
                    )
                }
                SettingsDivider()
                SettingsSubtitle(tr("Contraception et traitements", "Contraception & medication", pl = "Antykoncepcja i leczenie", uk = "Контрацепція та лікування", es = "Anticoncepción y tratamientos", de = "Verhütung und Medikamente"))
                SwitchRow(
                    tr("Rappel quotidien (pilule ou traitement)", "Daily reminder (pill or medication)", pl = "Codzienne przypomnienie (tabletka lub lek)", uk = "Щоденне нагадування (таблетка або ліки)", es = "Recordatorio diario (píldora o tratamiento)", de = "Tägliche Erinnerung (Pille oder Medikament)"),
                    checked = reminders.medicationReminder,
                    onChange = { on ->
                        if (on) ensureNotifications()
                        actions.updateSettings { it.copy(reminders = it.reminders.copy(medicationReminder = on)) }
                    },
                )
                AnimatedVisibility(
                    visible = reminders.medicationReminder,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val medTime = reminders.medicationReminderTime
                        Stepper(
                            label = clockLabel(medTime),
                            onMinus = { actions.updateSettings { it.copy(reminders = it.reminders.copy(medicationReminderTime = medTime.shiftMinutes(-REMINDER_STEP_MINUTES))) } },
                            onPlus = { actions.updateSettings { it.copy(reminders = it.reminders.copy(medicationReminderTime = medTime.shiftMinutes(REMINDER_STEP_MINUTES))) } },
                            what = tr("l'heure du rappel du traitement", "the medication reminder time", pl = "godzinę przypomnienia o leku", uk = "час нагадування про ліки", es = "la hora del recordatorio del tratamiento", de = "die Erinnerungszeit für die Einnahme"),
                        )
                        OutlinedTextField(
                            value = medLabel,
                            onValueChange = { text ->
                                val trimmed = text.take(40)
                                medLabel = trimmed
                                lastSentMedLabel = trimmed
                                actions.updateSettings { it.copy(reminders = it.reminders.copy(medicationLabel = trimmed)) }
                            },
                            label = { Text(tr("Nom du traitement ou contraceptif (facultatif)", "Medication or contraceptive name (optional)", pl = "Nazwa leku lub środka antykoncepcyjnego (opcjonalnie)", uk = "Назва ліків або контрацептиву (необов'язково)", es = "Nombre del tratamiento o anticonceptivo (opcional)", de = "Name des Medikaments oder Verhütungsmittels (optional)")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (exactAlarms != null && !exactAlarms.allowed) {
                            Muted(tr(
                                "Pour que le rappel arrive à l'heure exacte, autorisez « Alarmes et rappels » pour Lunaison. Sans cela, Android peut le décaler de quelques minutes.",
                                "For the reminder to arrive at the exact time, allow \"Alarms & reminders\" for Lunaison. Otherwise, Android may delay it by a few minutes.",
                                pl = "Aby przypomnienie przychodziło dokładnie o czasie, zezwól Lunaison na „Alarmy i przypomnienia”. W przeciwnym razie Android może je opóźnić o kilka minut.",
                                uk = "Щоб нагадування надходило точно вчасно, дозвольте Lunaison «Будильники й нагадування». Інакше Android може затримати його на кілька хвилин.",
                                es = "Para que el recordatorio llegue a la hora exacta, permite «Alarmas y recordatorios» para Lunaison. Si no, Android puede retrasarlo unos minutos.",
                                de = "Damit die Erinnerung pünktlich kommt, erlaube Lunaison „Wecker und Erinnerungen“. Sonst kann Android sie um einige Minuten verschieben.",
                            ))
                            TextButton(onClick = exactAlarms.openSettings) {
                                Text(tr("Autoriser l'heure exacte", "Allow exact time", pl = "Zezwól na dokładny czas", uk = "Дозволити точний час", es = "Permitir la hora exacta", de = "Genaue Uhrzeit erlauben"))
                            }
                        }
                        PersistentMedicationSettings(reminders, actions, context, ::ensureNotifications)
                    }
                }
                TextButton(onClick = { onArticle("contraception") }) {
                    Text(tr("Comprendre l'impact de ma contraception sur mes règles", "Understand how my contraception affects my periods", pl = "Zrozumieć wpływ mojej antykoncepcji na miesiączki", uk = "Зрозуміти вплив моєї контрацепції на менструації", es = "Entender cómo afecta mi anticoncepción a mis reglas", de = "Verstehen, wie meine Verhütung meine Periode beeinflusst"))
                }
                TextButton(onClick = { onArticle("pilule-serenite") }) {
                    Text(
                        tr(
                            "Pilule : alléger la charge mentale et gérer un oubli",
                            "The pill: easing mental load and handling a missed dose",
                            pl = "Tabletka: mniejsze obciążenie i postępowanie przy pominięciu",
                            uk = "Таблетка: як зменшити навантаження і що робити при пропуску",
                            es = "Píldora: aliviar la carga mental y gestionar un olvido",
                            de = "Pille: mentale Last verringern und bei Vergessen ruhig bleiben",
                        ),
                    )
                }
                SettingsDivider()
                SettingsSubtitle(tr("Protections périodiques", "Period protection", pl = "Środki higieniczne", uk = "Засоби гігієни", es = "Protecciones menstruales", de = "Periodenschutz"))
                SwitchRow(
                    tr("Rappel de changement de protection", "Protection change reminder", pl = "Przypomnienie o zmianie środka higienicznego", uk = "Нагадування про зміну засобу гігієни", es = "Recordatorio de cambio de protección", de = "Erinnerung zum Wechseln des Schutzes"),
                    checked = settings.protectionReminder,
                    onChange = { on ->
                        if (on) ensureNotifications() else scheduleProtectionReminder(context, null)
                        actions.updateSettings { it.copy(protectionReminder = on) }
                    },
                )
                AnimatedVisibility(
                    visible = settings.protectionReminder,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Muted(tr(
                            "Un bouton « Protection mise » apparaît sur l'accueil quand vous êtes en règles. Le rappel est une notification neutre, programmée après la durée choisie ci-dessous.",
                            "A \"Protection changed\" button appears on the home screen during your period. The reminder is a neutral notification, set after the duration chosen below.",
                            pl = "Gdy masz miesiączkę, na ekranie głównym pojawia się przycisk „Środek założony”. Przypomnienie to neutralne powiadomienie ustawiane po wybranym niżej czasie.",
                            uk = "Коли у вас місячні, на головному екрані з'являється кнопка «Засіб гігієни змінено». Нагадування — нейтральне сповіщення, яке спрацьовує після вибраного нижче часу.",
                            es = "Durante la regla aparece en el inicio un botón «Protección puesta». El recordatorio es una notificación neutra, programada tras la duración elegida abajo.",
                            de = "Während deiner Periode erscheint auf dem Startbildschirm eine Schaltfläche „Schutz gewechselt“. Die Erinnerung ist eine neutrale Benachrichtigung, die nach der unten gewählten Dauer kommt.",
                        ))
                        ProtectionKind.entries.forEach { kind ->
                            val hours = settings.protectionHours(kind)
                            Text(kind.label, style = MaterialTheme.typography.bodyLarge)
                            Stepper(
                                label = hoursLabel(hours),
                                onMinus = { actions.updateSettings { it.withProtectionHours(kind, hours - 1) } },
                                onPlus = { actions.updateSettings { it.withProtectionHours(kind, hours + 1) } },
                                what = tr("la durée, ${kind.label}", "the duration, ${kind.label}", pl = "czas, ${kind.label}", uk = "тривалість, ${kind.label}", es = "la duración, ${kind.label}", de = "die Dauer, ${kind.label}"),
                            )
                        }
                        if (exactAlarms != null && !exactAlarms.allowed) {
                            TextButton(onClick = exactAlarms.openSettings) {
                                Text(tr("Autoriser l'heure exacte", "Allow exact time", pl = "Zezwól na dokładny czas", uk = "Дозволити точний час", es = "Permitir la hora exacta", de = "Genaue Uhrzeit erlauben"))
                            }
                        }
                    }
                }
                Muted(tr(
                    "Le choc toxique menstruel est rare mais grave. L'Anses conseille de ne pas porter un tampon ou une coupe plus de 6 heures, et jamais au-delà de la durée de la notice. Pour la nuit, préférez une serviette. La durée proposée pour une serviette est un simple repère de confort.",
                    "Menstrual toxic shock syndrome is rare but serious. ANSES advises wearing a tampon or cup for no more than 6 hours, and never beyond the duration in the leaflet. At night, prefer a pad. The duration suggested for a pad is only a comfort guide.",
                    pl = "Menstruacyjny wstrząs toksyczny jest rzadki, ale poważny. ANSES zaleca noszenie tamponu lub kubeczka nie dłużej niż 6 godzin i nigdy dłużej niż podano w ulotce. Na noc wybierz podpaskę. Czas podany dla podpaski to tylko wskazówka komfortu.",
                    uk = "Менструальний токсичний шок рідкісний, але серйозний. ANSES радить носити тампон або чашу не довше 6 годин і ніколи довше, ніж указано в інструкції. На ніч краще використовувати прокладку. Час для прокладки — лише орієнтир для комфорту.",
                    es = "El síndrome del shock tóxico menstrual es raro pero grave. La ANSES aconseja no llevar un tampón o una copa más de 6 horas, ni nunca más allá de lo indicado en el prospecto. Por la noche, es preferible una compresa. La duración propuesta para la compresa es solo una referencia de comodidad.",
                    de = "Das menstruelle toxische Schocksyndrom ist selten, aber ernst. Die ANSES rät, Tampon oder Tasse höchstens 6 Stunden zu tragen und nie länger als in der Packungsbeilage angegeben. Für die Nacht ist eine Binde besser. Die für die Binde vorgeschlagene Dauer ist nur ein Komfortrichtwert.",
                ))
                TextButton(onClick = { onArticle("protections") }) {
                    Text(tr("Lire la fiche : protections et choc toxique", "Read the guide: protection and toxic shock", pl = "Przeczytaj poradnik: środki higieniczne i wstrząs toksyczny", uk = "Прочитати довідку: засоби гігієни й токсичний шок", es = "Leer la guía: protecciones y shock tóxico", de = "Ratgeber lesen: Periodenschutz und toxisches Schocksyndrom"))
                }
                SettingsDivider()
                SettingsSubtitle(tr6("Apparence et langue", "Appearance and language", "Wygląd i język", "Вигляд і мова", "Apariencia e idioma", "Erscheinungsbild und Sprache"))
                Text(tr("Palette de couleurs", "Color palette", pl = "Paleta kolorów", uk = "Колірна палітра", es = "Paleta de colores", de = "Farbpalette"), style = MaterialTheme.typography.titleSmall)
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    ThemePalette.entries.filter { it != ThemePalette.DYNAMIC || dynamicColorsSupported }.forEach { palette ->
                        val selected = palette == settings.themePalette
                        FilterChip(
                            selected = selected,
                            shape = RoundedCornerShape(4.dp),
                            onClick = { actions.updateSettings { it.copy(themePalette = palette) } },
                            label = {
                                Text(
                                    palette.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(vertical = 10.dp),
                                )
                            },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .background(palette.swatch, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) {
                                        Icon(
                                            Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp),
                                        )
                                    }
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        )
                    }
                }
                Muted(
                    tr6(
                        "La langue de Lunaison suit celle de votre téléphone.",
                        "Lunaison's language follows your phone's language.",
                        "Język Lunaison jest taki sam jak język telefonu.",
                        "Мова Lunaison збігається з мовою вашого телефона.",
                        "El idioma de Lunaison sigue el de tu teléfono.",
                        "Die Sprache von Lunaison folgt der Sprache deines Telefons.",
                    ),
                )
                SettingsDivider()
                SwitchRow(
                    label = tr6(
                        "Suggestions de lecture",
                        "Reading suggestions",
                        "Propozycje lektur",
                        "Пропозиції для читання",
                        "Sugerencias de lectura",
                        "Lesevorschläge",
                    ),
                    checked = settings.showReadingSuggestions,
                    onChange = { show -> actions.updateSettings { it.copy(showReadingSuggestions = show) } },
                )
                Muted(
                    tr6(
                        "Affiche de temps en temps une fiche en lien avec votre situation sur l’accueil.",
                        "Occasionally shows a guide related to your situation on the home screen.",
                        "Od czasu do czasu pokazuje na ekranie głównym artykuł związany z Twoją sytuacją.",
                        "Час від часу показує на головному екрані статтю, пов’язану з вашою ситуацією.",
                        "Muestra de vez en cuando en el inicio una ficha relacionada con tu situación.",
                        "Zeigt gelegentlich einen Artikel passend zu deiner Situation auf der Startseite.",
                    ),
                )
            }

            SettingsGroup(tr("À propos", "About", pl = "O aplikacji", uk = "Про застосунок", es = "Acerca de", de = "Über die App"), summary = versionName) {
                LunaButton(
                    demoLauncherLabel(),
                    onClick = { showDemo = true },
                    style = LunaButtonStyle.Outlined,
                )
                Text("Lunaison $versionName", style = MaterialTheme.typography.titleSmall)
                Text(
                    tr(
                        "100 % hors-ligne • Zéro pisteur, zéro compte • Code source libre et auditable",
                        "100% offline • Zero trackers, zero account • Open and auditable source code",
                        pl = "100% offline • Bez trackerów, bez konta • Otwarty i audytowalny kod źródłowy",
                        uk = "100% офлайн • Без трекерів, без облікового запису • Відкритий вихідний код",
                        es = "100 % sin conexión • Cero rastreadores, cero cuentas • Código abierto y auditable",
                        de = "100 % offline • Keine Tracker, kein Konto • Freier und auditierbarer Quellcode",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    tr(
                        "Libre (MPL-2.0), gratuit, sans publicité. Ce n'est ni un dispositif médical ni une méthode de contraception.",
                        "Free and open source (MPL-2.0), no ads. It is neither a medical device nor a method of contraception.",
                        pl = "Wolne i otwarte (MPL-2.0), darmowe, bez reklam. Nie jest to wyrób medyczny ani metoda antykoncepcji.",
                        uk = "Вільне та відкрите (MPL-2.0), без реклами. Це не медичний виріб і не метод контрацепції.",
                        es = "Libre y abierto (MPL-2.0), gratuito, sin anuncios. No es un producto sanitario ni un método anticonceptivo.",
                        de = "Frei und quelloffen (MPL-2.0), kostenlos, werbefrei. Weder Medizinprodukt noch Verhütungsmethode.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { onArticle("previsions") }, modifier = Modifier.weight(1f)) {
                        Text(tr("Prévisions", "Predictions", pl = "Prognozy", uk = "Прогнози", es = "Previsiones", de = "Vorhersagen"), style = MaterialTheme.typography.labelMedium)
                    }
                    TextButton(onClick = { openLink(context, Links.PRIVACY) }, modifier = Modifier.weight(1f)) {
                        Text(tr("Confidentialité", "Privacy", pl = "Prywatność", uk = "Конфіденційність", es = "Privacidad", de = "Datenschutz"), style = MaterialTheme.typography.labelMedium)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { openLink(context, Links.SOURCE) }, modifier = Modifier.weight(1f)) {
                        Text(tr("Code source", "Source code", pl = "Kod źródłowy", uk = "Вихідний код", es = "Código fuente", de = "Quellcode"), style = MaterialTheme.typography.labelMedium)
                    }
                    TextButton(onClick = { openLink(context, Links.CONTACT) }, modifier = Modifier.weight(1f)) {
                        Text(tr("Nous écrire", "Contact us", pl = "Napisz do nas", uk = "Напишіть нам", es = "Escríbenos", de = "Schreib uns"), style = MaterialTheme.typography.labelMedium)
                    }
                }
                TranslationFeedbackButton(
                    place = tr("écran ou rubrique", "screen or section", pl = "ekran lub sekcja", uk = "екран або розділ", es = "pantalla o sección", de = "Bildschirm oder Rubrik"),
                    versionName = versionName,
                    modifier = Modifier.fillMaxWidth(),
                )
                // L'accueil de bienvenue appartient au profil principal.
                if (state.activeProfileId == Profile.MAIN_ID) {
                    TextButton(onClick = onReplayWelcome, modifier = Modifier.fillMaxWidth()) {
                        Text(tr("Revoir l'accueil de bienvenue", "Replay the welcome tour", pl = "Zobacz ponownie ekran powitalny", uk = "Переглянути вітання ще раз", es = "Volver a ver la bienvenida", de = "Willkommen erneut ansehen"), style = MaterialTheme.typography.labelMedium)
                    }
                }
                TextButton(
                    onClick = {
                        ShareLauncher.shareAny(
                            context,
                            tr(
                                "Lunaison, suivi du cycle libre, sans compte et sans Internet : ${Links.WEBSITE}",
                                "Lunaison, a free period tracker with no account and no Internet: ${Links.WEBSITE}",
                                pl = "Lunaison, wolny kalendarz cyklu bez konta i bez internetu: ${Links.WEBSITE}",
                                uk = "Lunaison, вільний трекер циклу без облікового запису та без інтернету: ${Links.WEBSITE}",
                                es = "Lunaison, seguimiento del ciclo libre, sin cuenta y sin Internet: ${Links.WEBSITE}",
                                de = "Lunaison, freier Zyklustracker ohne Konto und ohne Internet: ${Links.WEBSITE}",
                            ),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(tr("Recommander", "Recommend", pl = "Poleć", uk = "Порадити", es = "Recomendar", de = "Empfehlen"), style = MaterialTheme.typography.labelMedium)
                }
                if (storePageAvailable) {
                    TextButton(onClick = { openStore(context) }, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            tr(
                                "Laisser un avis sur le Play Store",
                                "Leave a review on Google Play",
                                pl = "Wystaw opinię w Google Play",
                                uk = "Залишити відгук у Google Play",
                                es = "Dejar una opinión en Google Play",
                                de = "Bewertung im Play Store abgeben",
                            ),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
                PlatformParityButton()
                PilmilLegalBlock()
            }
        }
    }

    // Un code ne peut servir qu'à un seul verrouillage : principal, leurre et effacement sont tous différents.
    val pinTakenMessage = tr(
        "Ce code est déjà utilisé pour un autre verrouillage. Choisissez-en un différent.",
        "This code is already used for another lock. Choose a different one.",
        pl = "Ten kod jest już używany do innego zabezpieczenia. Wybierz inny.",
        uk = "Цей код уже використовується для іншого блокування. Оберіть інший.",
        es = "Este código ya se usa para otro bloqueo. Elige uno distinto.",
        de = "Dieser Code wird bereits für eine andere Sperre verwendet. Wähle einen anderen.",
    )
    if (showPinSetup) {
        val decoyHash = settings.decoyPinHash
        val wipeHash = settings.wipePinHash
        PinSetupDialog(
            onSavePin = { pin ->
                showPinSetup = false
                onUnlocked()
                actions.updateSettings { it.copy(pinHash = AppSettings.hashPin(pin)) }
            },
            onDismiss = { showPinSetup = false },
            isRejected = { pin -> pinMatchesAny(pin, decoyHash, wipeHash) },
            rejectedMessage = pinTakenMessage,
        )
    }
    if (showDecoyPinSetup) {
        val mainHash = settings.pinHash
        val wipeHash = settings.wipePinHash
        PinSetupDialog(
            onSavePin = { pin ->
                showDecoyPinSetup = false
                actions.updateSettings { it.copy(decoyPinHash = AppSettings.hashPin(pin)) }
            },
            onDismiss = { showDecoyPinSetup = false },
            title = tr("Code PIN leurre", "Decoy PIN", pl = "Zastępczy kod PIN", uk = "Фальшивий PIN-код", es = "PIN señuelo", de = "Tarn-PIN"),
            description = tr(
                "Ce code ouvre Lunaison sur un journal factice, créé en mémoire et effacé au verrouillage : vos vraies données restent cachées. Choisissez un code différent de votre code de verrouillage.",
                "This code opens Lunaison on a dummy log, created in memory and erased when the app locks: your real data stays hidden. Choose a code different from your lock code.",
                pl = "Ten kod otwiera Lunaison na fikcyjnym dzienniku, tworzonym w pamięci i usuwanym przy blokadzie: Twoje prawdziwe dane pozostają ukryte. Wybierz kod inny niż kod blokady.",
                uk = "Цей код відкриває Lunaison на фіктивному щоденнику, створеному в пам'яті й стертому під час блокування: ваші справжні дані залишаються прихованими. Оберіть код, відмінний від коду блокування.",
                es = "Este código abre Lunaison en un diario ficticio, creado en memoria y borrado al bloquear: tus datos reales siguen ocultos. Elige un código distinto del código de bloqueo.",
                de = "Dieser Code öffnet Lunaison mit einem Beispieltagebuch, das im Speicher erzeugt und beim Sperren gelöscht wird: Deine echten Daten bleiben verborgen. Wähle einen Code, der sich vom Sperrcode unterscheidet.",
            ),
            isRejected = { pin -> pinMatchesAny(pin, mainHash, wipeHash) },
            rejectedMessage = pinTakenMessage,
        )
    }
    if (showWipeExplain) {
        AlertDialog(
            onDismissRequest = { showWipeExplain = false },
            title = { Text(tr("Activer l'effacement rapide ?", "Turn on quick wipe?", pl = "Włączyć szybkie usuwanie?", uk = "Увімкнути швидке видалення?", es = "¿Activar el borrado rápido?", de = "Schnelllöschung aktivieren?")) },
            text = {
                Text(
                    tr(
                        "Saisir ce code sur l'écran de verrouillage efface immédiatement et définitivement toutes les données de tous les profils de ce téléphone, sans demander de confirmation. Les fichiers de sauvegarde déjà écrits hors de l'appli (dossier de sauvegarde automatique, exports) ne sont pas effacés.",
                        "Entering this code on the lock screen immediately and permanently erases all the data of every profile on this phone, with no confirmation. Backup files already written outside the app (automatic backup folder, exports) are not erased.",
                        pl = "Wpisanie tego kodu na ekranie blokady natychmiast i bezpowrotnie usuwa wszystkie dane wszystkich profili na tym telefonie, bez potwierdzenia. Pliki kopii zapisane już poza aplikacją (folder automatycznej kopii, eksporty) nie są usuwane.",
                        uk = "Введення цього коду на екрані блокування негайно й назавжди стирає всі дані всіх профілів на цьому телефоні, без підтвердження. Файли копій, уже записані поза застосунком (тека автоматичної копії, експорти), не видаляються.",
                        es = "Introducir este código en la pantalla de bloqueo borra al instante y de forma definitiva todos los datos de todos los perfiles de este teléfono, sin pedir confirmación. Los archivos de copia ya escritos fuera de la app (carpeta de copia automática, exportaciones) no se borran.",
                        de = "Gibst du diesen Code auf dem Sperrbildschirm ein, werden sofort und endgültig alle Daten aller Profile auf diesem Telefon gelöscht, ohne Rückfrage. Bereits außerhalb der App geschriebene Sicherungsdateien (Ordner der automatischen Sicherung, Exporte) werden nicht gelöscht.",
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showWipeExplain = false
                    showWipePinSetup = true
                }) { Text(tr("Continuer", "Continue", pl = "Kontynuuj", uk = "Продовжити", es = "Continuar", de = "Weiter")) }
            },
            dismissButton = { TextButton(onClick = { showWipeExplain = false }) { Text(tr("Annuler", "Cancel", pl = "Anuluj", uk = "Скасувати", es = "Cancelar", de = "Abbrechen")) } },
        )
    }
    if (showWipePinSetup) {
        val mainHash = settings.pinHash
        val decoyHash = settings.decoyPinHash
        PinSetupDialog(
            onSavePin = { pin ->
                showWipePinSetup = false
                actions.updateSettings { it.copy(wipePinHash = AppSettings.hashPin(pin)) }
            },
            onDismiss = { showWipePinSetup = false },
            title = tr("Code d'effacement rapide", "Quick-wipe code", pl = "Kod szybkiego usuwania", uk = "Код швидкого видалення", es = "Código de borrado rápido", de = "Schnelllöschcode"),
            description = tr(
                "Choisissez un code à 4 chiffres, différent de votre code de verrouillage et du code leurre. Le saisir sur l'écran de verrouillage efface tout, sans confirmation.",
                "Choose a 4-digit code, different from your lock code and the decoy code. Entering it on the lock screen erases everything, with no confirmation.",
                pl = "Wybierz 4-cyfrowy kod, inny niż kod blokady i kod zastępczy. Wpisanie go na ekranie blokady usuwa wszystko, bez potwierdzenia.",
                uk = "Оберіть 4-значний код, відмінний від коду блокування та фальшивого коду. Введення його на екрані блокування стирає все, без підтвердження.",
                es = "Elige un código de 4 dígitos, distinto del código de bloqueo y del código señuelo. Introducirlo en la pantalla de bloqueo lo borra todo, sin confirmación.",
                de = "Wähle einen 4-stelligen Code, der sich vom Sperrcode und vom Tarncode unterscheidet. Gibst du ihn auf dem Sperrbildschirm ein, wird alles ohne Rückfrage gelöscht.",
            ),
            isRejected = { pin -> pinMatchesAny(pin, mainHash, decoyHash) },
            rejectedMessage = pinTakenMessage,
        )
    }
    if (showPregnancyDate) {
        PregnancyDateDialog(
            today = state.today,
            convention = TermConvention.forCurrentLanguage(),
            current = settings.pregnancyLmpDate.takeIf { settings.pregnancyMode },
            onConfirm = { lmp ->
                showPregnancyDate = false
                actions.updateSettings { it.startPregnancy(lmp) }
                // Un rappel de protection déjà posé ne doit pas arriver pendant la grossesse.
                scheduleProtectionReminder(context, null)
            },
            onDismiss = { showPregnancyDate = false },
        )
    }
    if (showPregnancyEndDate) {
        PregnancyEndDateDialog(
            today = state.today,
            lmp = settings.pregnancyLmpDate,
            initial = state.today,
            onConfirm = { endedOn ->
                showPregnancyEndDate = false
                pregnancyEndedOnDay = endedOn.toEpochDay()
                val target = Situation.fromName(situationTarget)
                situationTarget = null
                actions.updateSettings { current ->
                    val ended = current.endPregnancy()
                    when {
                        // « Terminer le suivi » : comme avant, la pause est gardée puis la proposition de post-partum suit.
                        target == null -> ended
                        target == Situation.POSTPARTUM -> ended.keepPostpartumPause(endedOn)
                        else -> ended.withSituation(target)
                    }
                }
                scheduleProtectionReminder(context, null)
                if (target == null) showPostpartumOffer = true
            },
            onDismiss = {
                showPregnancyEndDate = false
                situationTarget = null
            },
        )
    }
    if (showPostpartumDate) {
        // Choisie dans la liste ou corrigée après coup : la date de fin de grossesse ou de naissance.
        PregnancyEndDateDialog(
            today = state.today,
            lmp = null,
            initial = settings.postpartumSince ?: state.today,
            title = postpartumDateTitle(),
            message = postpartumDateMessage(),
            onConfirm = { endedOn ->
                showPostpartumDate = false
                actions.updateSettings { it.withSituation(Situation.POSTPARTUM, postpartumSince = endedOn) }
                scheduleProtectionReminder(context, null)
            },
            onDismiss = { showPostpartumDate = false },
        )
    }
    if (showPostpartumOffer) {
        PostpartumOfferDialog(
            afterBirth = false,
            onKeepPaused = {
                showPostpartumOffer = false
                val endedOn = pregnancyEndedOnDay?.let { LocalDate.ofEpochDay(it) } ?: state.today
                actions.updateSettings { it.keepPostpartumPause(endedOn) }
            },
            onDismiss = { showPostpartumOffer = false },
        )
    }
    ImportDialogs(
        showSource = showImportSourceDialog,
        onDismiss = { showImportSourceDialog = false },
        actions = actions,
        onResult = { importResultMessage = it },
    )

    if (showLogSectionsChoice) {
        LogSectionsDialog(
            state = state,
            onUpdateSettings = { transform -> actions.updateSettings(transform) },
            onDismiss = { showLogSectionsChoice = false },
        )
    }

    if (confirmFertility) {
        AlertDialog(
            onDismissRequest = { confirmFertility = false },
            title = { Text(tr("Afficher la fenêtre fertile ?", "Show the fertile window?", pl = "Pokazać dni płodne?", uk = "Показувати фертильне вікно?", es = "¿Mostrar la ventana fértil?", de = "Fruchtbares Fenster anzeigen?")) },
            text = { Text(tr("Cette estimation vient d'un calendrier : elle est souvent fausse, surtout si vos cycles sont irréguliers. Elle ne protège pas d'une grossesse et ne remplace pas une contraception.", "This estimate comes from a calendar: it is often wrong, especially if your cycles are irregular. It does not protect against pregnancy and does not replace contraception.", pl = "To szacunek kalendarzowy: często jest błędny, zwłaszcza przy nieregularnych cyklach. Nie chroni przed ciążą i nie zastępuje antykoncepcji.", uk = "Це календарна оцінка: вона часто буває хибною, особливо за нерегулярних циклів. Вона не захищає від вагітності й не замінює контрацепцію.", es = "Es una estimación de calendario: suele fallar, sobre todo si los ciclos son irregulares. No protege de un embarazo ni sustituye a un anticonceptivo.", de = "Das ist eine Kalenderschätzung: Sie ist oft falsch, besonders bei unregelmäßigen Zyklen. Sie schützt nicht vor einer Schwangerschaft und ersetzt keine Verhütung.")) },
            confirmButton = {
                TextButton(onClick = {
                    confirmFertility = false
                    actions.updateSettings { it.copy(showFertility = true) }
                }) { Text(tr("Activer", "Turn on", pl = "Włącz", uk = "Увімкнути", es = "Activar", de = "Aktivieren")) }
            },
            dismissButton = { TextButton(onClick = { confirmFertility = false }) { Text(tr("Annuler", "Cancel", pl = "Anuluj", uk = "Скасувати", es = "Cancelar", de = "Abbrechen")) } },
        )
    }

    if (confirmErase) {
        AlertDialog(
            onDismissRequest = { confirmErase = false },
            title = { Text(tr("Tout effacer ?", "Erase everything?", pl = "Usunąć wszystko?", uk = "Стерти все?", es = "¿Borrar todo?", de = "Alles löschen?")) },
            text = { Text(tr("Toutes vos journées et vos réglages seront supprimés de ce téléphone. Ce n'est pas réversible.", "All your days and settings will be deleted from this phone. This cannot be undone.", pl = "Wszystkie Twoje dni i ustawienia zostaną usunięte z tego telefonu. Tego nie można cofnąć.", uk = "Усі ваші дні та налаштування буде видалено з цього телефону. Це неможливо скасувати.", es = "Todos tus días y ajustes se eliminarán de este teléfono. No se puede deshacer.", de = "Alle deine Tage und Einstellungen werden von diesem Telefon gelöscht. Das lässt sich nicht rückgängig machen.") + eraseAllProfilesNote(state) + if (autoBackupAvailable) " " + tr("Les fichiers de sauvegarde déjà écrits hors de l'appli (dossier de sauvegarde automatique, exports) ne sont pas supprimés.", "Backup files already written outside the app (automatic backup folder, exports) are not deleted.", pl = "Pliki kopii zapisane już poza aplikacją (folder automatycznej kopii, eksporty) nie są usuwane.", uk = "Файли копій, уже записані поза застосунком (тека автоматичної копії, експорти), не видаляються.", es = "Los archivos de copia ya escritos fuera de la app (carpeta de copia automática, exportaciones) no se borran.", de = "Bereits außerhalb der App geschriebene Sicherungsdateien (Ordner der automatischen Sicherung, Exporte) werden nicht gelöscht.") else "") },
            confirmButton = {
                TextButton(onClick = {
                    confirmErase = false
                    actions.eraseAll()
                    // Avec le leurre, seules les données factices sont effacées : la vraie sauvegarde automatique n'est pas touchée.
                    if (!actions.isDecoy) onAllDataErased(context)
                }) { Text(tr("Effacer", "Erase", pl = "Usuń", uk = "Стерти", es = "Borrar", de = "Löschen")) }
            },
            dismissButton = { TextButton(onClick = { confirmErase = false }) { Text(tr("Annuler", "Cancel", pl = "Anuluj", uk = "Скасувати", es = "Cancelar", de = "Abbrechen")) } },
        )
    }
}

/** Réglages du rappel de traitement qui insiste jusqu'à une réponse. */
@Composable
private fun PersistentMedicationSettings(
    reminders: ReminderSettings,
    actions: Actions,
    context: PlatformContext,
    ensureNotifications: () -> Unit,
) {
    // iOS n'a ni notification épinglée ni boutons de réponse : les textes décrivent des relances programmées.
    val isIos = platformName == "iOS"
    SwitchRow(
        if (isIos) tr(
            "Relancer jusqu'à réponse",
            "Follow up until answered",
            pl = "Ponawiaj do odpowiedzi",
            uk = "Повторювати до відповіді",
            es = "Insistir hasta responder",
            de = "Nachfassen bis zur Antwort",
        ) else tr(
            "Rappel persistant (reste affiché jusqu'à réponse)",
            "Persistent reminder (stays until you respond)",
            pl = "Stałe przypomnienie (widoczne do odpowiedzi)",
            uk = "Постійне нагадування (видиме до відповіді)",
            es = "Recordatorio persistente (sigue hasta responder)",
            de = "Dauerhafte Erinnerung (bleibt bis zur Antwort)",
        ),
        checked = reminders.medicationReminderPersistent,
        onChange = { on ->
            if (on) ensureNotifications()
            actions.updateSettings { it.copy(reminders = it.reminders.copy(medicationReminderPersistent = on)) }
        },
    )
    Muted(
        if (isIos) tr(
            "Des notifications suivent le rappel tant que vous n'avez pas noté la prise dans Lunaison, ce qui annule les relances du jour. Elles sont programmées environ 9 jours à l'avance, 6 par jour au plus : ouvrez Lunaison pour les renouveler.",
            "Notifications follow the reminder until you log the dose in Lunaison, which cancels that day's follow-ups. They are scheduled about 9 days ahead, at most 6 a day: open Lunaison to renew them.",
            pl = "Po przypomnieniu przychodzą kolejne powiadomienia, dopóki nie zapiszesz dawki w Lunaison, co anuluje ponowne przypomnienia z tego dnia. Są planowane około 9 dni naprzód, najwyżej 6 dziennie: otwórz Lunaison, aby je odnowić.",
            uk = "Після нагадування надходять сповіщення, доки ви не запишете прийом у Lunaison, що скасовує повторні нагадування цього дня. Вони плануються приблизно на 9 днів наперед, не більше 6 на день: відкрийте Lunaison, щоб поновити їх.",
            es = "Tras el recordatorio llegan más notificaciones hasta que anotes la toma en Lunaison, lo que cancela los avisos de ese día. Se programan con unos 9 días de antelación, 6 al día como máximo: abre Lunaison para renovarlas.",
            de = "Auf die Erinnerung folgen Benachrichtigungen, bis du die Einnahme in Lunaison einträgst, womit die weiteren Erinnerungen des Tages entfallen. Sie werden etwa 9 Tage im Voraus geplant, höchstens 6 pro Tag: Öffne Lunaison, um sie zu erneuern.",
        ) else tr(
            "La notification reste épinglée tant que vous n'avez pas appuyé sur « C'est pris » ou « Pas prise » (ou répondu dans Lunaison).",
            "The notification stays pinned until you tap \"Taken\" or \"Not taken\" (or respond in Lunaison).",
            pl = "Powiadomienie pozostaje przypięte, dopóki nie dotkniesz „Przyjęte” lub „Nie przyjęto” (albo nie odpowiesz w Lunaison).",
            uk = "Сповіщення залишається закріпленим, доки ви не натиснете «Прийнято» чи «Не прийнято» (або не відповісте в Lunaison).",
            es = "La notificación permanece fijada hasta que pulses «Tomado» o «No tomada» (o respondas en Lunaison).",
            de = "Die Benachrichtigung bleibt angeheftet, bis du auf „Genommen“ oder „Nicht genommen“ tippst (oder in Lunaison antwortest).",
        ),
    )
    AnimatedVisibility(
        visible = reminders.medicationReminderPersistent,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                tr(
                    "Relances tant que non répondu",
                    "Follow-ups until answered",
                    pl = "Ponowne przypomnienia do odpowiedzi",
                    uk = "Повторні нагадування до відповіді",
                    es = "Avisos de seguimiento hasta responder",
                    de = "Nachfass-Erinnerungen bis zur Antwort",
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
            ChoiceChips(
                options = ReminderPlanner.MEDICATION_REPEAT_OPTIONS,
                label = { minutes ->
                    when (minutes) {
                        0 -> if (isIos) tr("Aucune", "None", pl = "Brak", uk = "Без повторів", es = "Ninguno", de = "Keine") else tr("Fixe seule", "Fixed only", pl = "Tylko stałe", uk = "Лише закріплене", es = "Solo fija", de = "Nur fest")
                        60 -> tr("Toutes les heures", "Every hour", pl = "Co godzinę", uk = "Щогодини", es = "Cada hora", de = "Stündlich")
                        else -> tr("Toutes les $minutes min", "Every $minutes min", pl = "Co $minutes min", uk = "Кожні $minutes хв", es = "Cada $minutes min", de = "Alle $minutes Min.")
                    }
                },
                isSelected = { it == reminders.medicationReminderRepeatMinutes },
                onToggle = { minutes ->
                    actions.updateSettings { it.copy(reminders = it.reminders.copy(medicationReminderRepeatMinutes = minutes)) }
                },
            )
            val hours = ReminderPlanner.MAX_FOLLOW_UP_HOURS
            val iosMax = ReminderPlanner.IOS_MAX_FOLLOW_UPS_PER_DAY
            Muted(
                if (isIos) tr(
                    "Au plus $iosMax relances, dans les $hours h qui suivent l'heure du rappel et avant minuit.",
                    "At most $iosMax follow-ups, within $hours hours of the reminder time and before midnight.",
                    pl = "Najwyżej $iosMax ponownych przypomnień, w ciągu $hours godz. od godziny przypomnienia i przed północą.",
                    uk = "Не більше $iosMax повторних нагадувань, протягом $hours год після часу нагадування й до опівночі.",
                    es = "Como máximo $iosMax avisos, en las $hours h siguientes a la hora del recordatorio y antes de medianoche.",
                    de = "Höchstens $iosMax Nachfass-Erinnerungen, innerhalb von $hours Stunden nach der Erinnerungszeit und vor Mitternacht.",
                ) else tr(
                    "Les relances s'arrêtent $hours h après l'heure du rappel, ou à minuit.",
                    "Follow-ups stop $hours hours after the reminder time, or at midnight.",
                    pl = "Ponowne przypomnienia kończą się $hours godz. po godzinie przypomnienia lub o północy.",
                    uk = "Повторні нагадування припиняються через $hours год після часу нагадування або опівночі.",
                    es = "Los avisos se detienen $hours h después de la hora del recordatorio, o a medianoche.",
                    de = "Die Nachfass-Erinnerungen enden $hours Stunden nach der Erinnerungszeit oder um Mitternacht.",
                ),
            )
            val openChannel = openPersistentMedicationChannelSettings(context)
            if (openChannel != null) {
                Muted(
                    tr(
                        "Vous pouvez choisir une sonnerie dédiée ou autoriser ce canal en mode Ne pas déranger dans les réglages d'Android.",
                        "You can choose a dedicated sound or allow this channel in Do Not Disturb in Android settings.",
                        pl = "Możesz wybrać osobny dźwięk lub zezwolić na ten kanał w trybie Nie przeszkadzać w ustawieniach Androida.",
                        uk = "Ви можете обрати окремий звук або дозволити цей канал у режимі «Не турбувати» в налаштуваннях Android.",
                        es = "Puedes elegir un sonido propio o permitir este canal en modo No molestar en los ajustes de Android.",
                        de = "Du kannst in den Android-Einstellungen einen eigenen Ton wählen oder diesen Kanal für „Bitte nicht stören“ freigeben.",
                    ),
                )
                TextButton(onClick = openChannel) {
                    Text(
                        tr(
                            "Son et priorité dans Android",
                            "Sound and priority in Android",
                            pl = "Dźwięk i priorytet w Androidzie",
                            uk = "Звук і пріоритет в Android",
                            es = "Sonido y prioridad en Android",
                            de = "Ton und Priorität in Android",
                        ),
                    )
                }
            }
        }
    }
}

/** Vrai si [pin] correspond à l'un des codes déjà enregistrés (les absents sont ignorés). */
private fun pinMatchesAny(pin: String, vararg hashes: String?): Boolean =
    hashes.any { it != null && AppSettings.verifyPin(pin, it) }

/**
 * Choix unique de la situation : une ligne par situation (cible tactile de 56 dp), le texte explicatif court
 * n'apparaît que sous le choix actif.
 */
@Composable
private fun SituationPicker(selected: Situation, onSelect: (Situation) -> Unit) {
    Column(Modifier.fillMaxWidth().selectableGroup()) {
        SettingsSituations.forEach { situation ->
            val isSelected = situation == selected
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onSelect(situation) }),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = isSelected, onClick = null)
                Text(situation.label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            }
            if (isSelected) {
                Muted(situation.explanation)
            }
        }
    }
}

/** Une des sections repliables des réglages, fermée par défaut. */
@Composable
private fun SettingsGroup(
    title: String,
    summary: String = "",
    initiallyExpanded: Boolean = false,
    content: @Composable () -> Unit,
) {
    DisclosureSection(eyebrow = "", title = title, summary = summary, initiallyExpanded = initiallyExpanded, keepContent = true) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { content() }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
}

/** Intertitre d'une section : nomme ce que la personne veut faire, pas un format de fichier. */
@Composable
internal fun SettingsSubtitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.semantics { heading() },
    )
}

@Composable
internal fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit, enabled: Boolean = true) {
    // Toute la ligne est l'interrupteur (56 dp) ; le Switch lui-même n'est pas annoncé une seconde fois.
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onChange),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

/** Pas de réglage de l'heure d'un rappel. */
private const val REMINDER_STEP_MINUTES = 15

private fun kotlinx.datetime.LocalTime.shiftMinutes(delta: Int): kotlinx.datetime.LocalTime {
    val seconds = (((toSecondOfDay() + delta * 60) % 86_400) + 86_400) % 86_400
    return kotlinx.datetime.LocalTime(seconds / 3600, (seconds % 3600) / 60)
}

/** « À 20:15 » : l'heure avec les minutes. */
private fun clockLabel(time: kotlinx.datetime.LocalTime): String {
    val hhmm = "${time.hour.toString().padStart(2, '0')}:${time.minute.toString().padStart(2, '0')}"
    return tr("À $hhmm", "At $hhmm", pl = "O $hhmm", uk = "О $hhmm", es = "A las $hhmm", de = "Um $hhmm Uhr")
}
