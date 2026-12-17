package fr.lunaison.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.data.PinThrottle
import fr.lunaison.core.designsystem.rememberHaptics
import fr.lunaison.core.model.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Écran de déverrouillage par code PIN à 4 chiffres au lancement de l'application,
 * lorsque la personne a activé le verrouillage dans les réglages.
 * Le code saisi est comparé au code principal, au code leurre et au code d'effacement : [onResult] reçoit celui
 * qui correspond (jamais [AppSettings.PinMatchResult.INVALID], traité ici comme un échec).
 */
@Composable
fun PinUnlockScreen(
    expectedHash: String,
    decoyHash: String?,
    wipeHash: String?,
    onResult: (AppSettings.PinMatchResult) -> Unit,
    /** Déverrouillage par empreinte ou visage : proposé d'emblée s'il est activé ; il ouvre toujours la vraie base. */
    biometric: BiometricUnlock? = null,
    profileId: String = "",
    onCancel: (() -> Unit)? = null,
) {
    val haptics = rememberHaptics()
    val throttleStore = rememberPinThrottleStore(profileId)
    val scope = rememberCoroutineScope()
    var throttleState by remember {
        mutableStateOf(PinThrottle.normalize(throttleStore.load(), currentElapsedRealtimeMs()))
    }
    var nowMs by remember { mutableStateOf(currentElapsedRealtimeMs()) }
    var entered by remember { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf(false) }
    var verifying by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val loaded = throttleStore.load()
        val normalized = PinThrottle.normalize(loaded, currentElapsedRealtimeMs())
        throttleState = normalized
        if (normalized != loaded) throttleStore.save(normalized)
    }

    val remainingMs = PinThrottle.remainingMs(throttleState, nowMs)
    val isBlocked = remainingMs > 0L

    fun unlockedByBiometric() {
        val reset = PinThrottle.onSuccess()
        throttleState = reset
        throttleStore.save(reset)
        onResult(AppSettings.PinMatchResult.PRIMARY)
    }

    fun askBiometric() {
        biometric?.authenticate(DiscretionTexts.biometricPromptTitle, DiscretionTexts.useCode) { unlockedByBiometric() }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    var isResumed by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ ->
            isResumed = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // La demande du système s'affiche d'elle-même dès que l'écran est actif ; « Utiliser le code » la referme.
    LaunchedEffect(biometric, isResumed) { if (biometric != null && isResumed) askBiometric() }

    LaunchedEffect(throttleState, isBlocked) {
        if (!isBlocked) return@LaunchedEffect
        while (PinThrottle.isBlocked(throttleState, currentElapsedRealtimeMs())) {
            delay(500L)
            nowMs = currentElapsedRealtimeMs()
        }
        nowMs = currentElapsedRealtimeMs()
    }

    fun appendDigit(digit: Char) {
        val currentNow = currentElapsedRealtimeMs()
        if (verifying || PinThrottle.isBlocked(throttleState, currentNow) || entered.length >= 4) return
        haptics.selection()
        val next = entered + digit
        error = false
        if (next.length == 4) {
            entered = next
            verifying = true
            scope.launch {
                val match = withContext(Dispatchers.Default) {
                    AppSettings.matchPin(
                        next,
                        AppSettings(pinHash = expectedHash, decoyPinHash = decoyHash, wipePinHash = wipeHash),
                    )
                }
                verifying = false
                if (match != AppSettings.PinMatchResult.INVALID) {
                    val reset = PinThrottle.onSuccess()
                    throttleState = reset
                    throttleStore.save(reset)
                    onResult(match)
                } else {
                    val failNow = currentElapsedRealtimeMs()
                    val updated = PinThrottle.onFailure(throttleState, failNow)
                    throttleState = updated
                    throttleStore.save(updated)
                    nowMs = failNow
                    entered = ""
                    error = true
                }
            }
        } else {
            entered = next
        }
    }

    val statusMessage = when {
        isBlocked -> {
            val remainingSec = ((remainingMs + 999L) / 1000L).coerceAtLeast(1L)
            tr(
                "Trop d'essais. Réessayez dans ${remainingSec} s",
                "Too many attempts. Try again in ${remainingSec}s",
                pl = "Zbyt wiele prób. Spróbuj ponownie za ${remainingSec} s",
                uk = "Забагато спроб. Спробуйте знову через ${remainingSec} с",
                es = "Demasiados intentos. Inténtalo de nuevo en ${remainingSec} s",
                de = "Zu viele Versuche. Erneut versuchen in ${remainingSec} s",
            )
        }
        error -> tr("Code incorrect, réessayez", "Incorrect code, please try again", pl = "Nieprawidłowy kod, spróbuj ponownie", uk = "Неправильний код, спробуйте ще раз", es = "Código incorrecto, inténtalo de nuevo", de = "Falscher Code, bitte erneut versuchen")
        profileId.isNotEmpty() -> tr6("Code du profil", "Profile PIN", "Kod PIN profilu", "ПІН профілю", "PIN del perfil", "Profil-PIN")
        else -> tr("Entrez votre code à 4 chiffres", "Enter your 4-digit code", pl = "Wpisz swój 4-cyfrowy kod", uk = "Введіть свій 4-значний код", es = "Introduce tu código de 4 dígitos", de = "Gib deinen 4-stelligen Code ein")
    }
    val inputEnabled = !isBlocked && !verifying

    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
            // Faible hauteur (paysage, petit téléphone) : marges et touches réduites, jamais sous 48 dp.
            val compact = maxHeight < 560.dp
            val twoColumns = compact && maxWidth > maxHeight && maxWidth >= 480.dp
            val padding = if (compact) 16.dp else 24.dp
            val keyGap = if (compact) 8.dp else 12.dp
            val keySize = when {
                !compact -> 72.dp
                twoColumns -> ((maxHeight - padding * 2 - keyGap * 3) / 4).coerceIn(48.dp, 72.dp)
                else -> 56.dp
            }
            val header: @Composable (Modifier) -> Unit = { modifier ->
                PinHeader(
                    statusMessage = statusMessage,
                    isError = isBlocked || error,
                    enteredCount = entered.length,
                    verifying = verifying,
                    compact = compact,
                    modifier = modifier,
                )
            }
            val keypad: @Composable () -> Unit = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    PinKeypad(
                        enabled = inputEnabled,
                        keySize = keySize,
                        keyGap = keyGap,
                        onDigit = { appendDigit(it) },
                        onErase = {
                            if (entered.isNotEmpty() && !verifying) {
                                haptics.selection()
                                entered = entered.dropLast(1)
                            }
                        },
                    )
                    if (onCancel != null) {
                        TextButton(onClick = onCancel) {
                            Text(tr6("Retour au profil principal", "Back to main profile", "Wróć do głównego profilu", "До основного профілю", "Volver al perfil principal", "Zum Hauptprofil"))
                        }
                    }
                    if (biometric != null) {
                        Spacer(Modifier.height(if (compact) 8.dp else 16.dp))
                        TextButton(onClick = { askBiometric() }, enabled = inputEnabled) {
                            Text(DiscretionTexts.useBiometric, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
            // Le défilement conserve la hauteur minimale de l'écran : le contenu reste centré tant qu'il tient.
            val scrollModifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
            if (twoColumns) {
                Row(
                    modifier = scrollModifier,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    header(Modifier.weight(1f))
                    keypad()
                }
            } else {
                Column(
                    modifier = scrollModifier,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    header(Modifier)
                    keypad()
                }
            }
        }
    }
}

/** Titre, consigne, points de saisie et indicateur de vérification. */
@Composable
private fun PinHeader(
    statusMessage: String,
    isError: Boolean,
    enteredCount: Int,
    verifying: Boolean,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Lunaison", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            statusMessage,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            // Zone live : « Code incorrect » est annoncé sans avoir à explorer l'écran.
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(if (compact) 12.dp else 24.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.semantics {
                contentDescription = tr("$enteredCount chiffres saisis sur 4", "$enteredCount of 4 digits entered", pl = "Wpisane cyfry: $enteredCount z 4", uk = "Введено цифр: $enteredCount з 4", es = "$enteredCount de 4 dígitos introducidos", de = "$enteredCount von 4 Ziffern eingegeben")
            },
        ) {
            repeat(4) { index ->
                val filled = index < enteredCount
                Box(
                    Modifier
                        .size(16.dp)
                        .background(
                            if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            CircleShape,
                        )
                        // Sans contour, les points vides se confondent avec le fond (contraste < 3:1).
                        .then(if (filled) Modifier else Modifier.border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)),
                )
            }
        }
        // Hauteur réservée : l'indicateur d'attente apparaît sans déplacer le pavé.
        Box(Modifier.height(if (compact) 24.dp else 32.dp), contentAlignment = Alignment.Center) {
            if (verifying) {
                val verifyingLabel = tr("Vérification du code", "Checking the code", pl = "Sprawdzanie kodu", uk = "Перевірка коду", es = "Comprobando el código", de = "Code wird geprüft")
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp).semantics { contentDescription = verifyingLabel },
                    strokeWidth = 2.dp,
                )
            }
        }
    }
}

@Composable
private fun PinKeypad(
    enabled: Boolean,
    keySize: Dp,
    keyGap: Dp,
    onDigit: (Char) -> Unit,
    onErase: () -> Unit,
) {
    val rows = listOf(
        listOf('1', '2', '3'),
        listOf('4', '5', '6'),
        listOf('7', '8', '9'),
    )
    Column(verticalArrangement = Arrangement.spacedBy(keyGap), horizontalAlignment = Alignment.CenterHorizontally) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                row.forEach { digit ->
                    PinKey(label = digit.toString(), size = keySize, enabled = enabled, onClick = { onDigit(digit) })
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.size(keySize))
            PinKey(label = "0", size = keySize, enabled = enabled, onClick = { onDigit('0') })
            TextButton(
                onClick = onErase,
                enabled = enabled,
                modifier = Modifier.size(keySize),
                contentPadding = PaddingValues(0.dp),
            ) {
                Icon(
                    BackspaceIcon,
                    contentDescription = tr("Effacer le dernier chiffre", "Delete the last digit", pl = "Usuń ostatnią cyfrę", uk = "Стерти останню цифру", es = "Borrar el último dígito", de = "Letzte Ziffer löschen"),
                )
            }
        }
    }
}

@Composable
private fun PinKey(label: String, size: Dp, enabled: Boolean, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        modifier = Modifier.size(size),
        // Sans marge interne, le chiffre n'est pas rogné sur les touches réduites.
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Text(label, style = MaterialTheme.typography.titleLarge)
    }
}

/** Icône « effacer » (Material « backspace »), absente de material-icons-core ; retournée en écriture de droite à gauche. */
private val BackspaceIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Backspace",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = true,
    ).path(fill = SolidColor(Color.Black)) {
        moveTo(22f, 3f)
        horizontalLineTo(7f)
        curveTo(6.31f, 3f, 5.77f, 3.35f, 5.41f, 3.88f)
        lineTo(0f, 12f)
        lineTo(5.41f, 20.11f)
        curveTo(5.77f, 20.64f, 6.31f, 21f, 7f, 21f)
        horizontalLineTo(22f)
        curveTo(23.1f, 21f, 24f, 20.1f, 24f, 19f)
        verticalLineTo(5f)
        curveTo(24f, 3.9f, 23.1f, 3f, 22f, 3f)
        close()
        moveTo(19f, 15.59f)
        lineTo(17.59f, 17f)
        lineTo(14f, 13.41f)
        lineTo(10.41f, 17f)
        lineTo(9f, 15.59f)
        lineTo(12.59f, 12f)
        lineTo(9f, 8.41f)
        lineTo(10.41f, 7f)
        lineTo(14f, 10.59f)
        lineTo(17.59f, 7f)
        lineTo(19f, 8.41f)
        lineTo(15.41f, 12f)
        close()
    }.build()
}

/**
 * Choix d'un code à 4 chiffres. [isRejected] refuse un code déjà pris par un autre verrouillage (principal, leurre,
 * effacement) : il est évalué hors du fil principal, et [rejectedMessage] s'affiche alors dans la boîte.
 * [title] et [description] remplacent les textes du code principal pour les codes leurre et d'effacement.
 */
@Composable
fun PinSetupDialog(
    onSavePin: (String) -> Unit,
    onDismiss: () -> Unit,
    title: String? = null,
    description: String? = null,
    isRejected: (String) -> Boolean = { false },
    rejectedMessage: String = "",
) {
    var pin by rememberSaveable { mutableStateOf("") }
    // Le code est masqué et sans récupération : une faute de frappe verrouillerait les données, d'où la double saisie.
    var confirm by rememberSaveable { mutableStateOf("") }
    val mismatch = confirm.length == 4 && pin.length == 4 && confirm != pin
    val canSave = pin.length == 4 && pin == confirm
    var rejected by rememberSaveable { mutableStateOf(false) }
    var checking by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title ?: tr("Choisir un code à 4 chiffres", "Choose a 4-digit PIN", pl = "Wybierz 4-cyfrowy kod", uk = "Оберіть 4-значний код", es = "Elige un código de 4 dígitos", de = "4-stelligen Code wählen")) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    description ?: tr("Ce code sera demandé à l'ouverture de Lunaison et masquera l'aperçu dans les applications récentes. Attention : comme tout reste sur votre téléphone, il n'existe pas de récupération à distance.", "This code will be requested when opening Lunaison and will hide the preview in recent apps. Note: since everything stays on your phone, there is no remote recovery.", pl = "Ten kod będzie wymagany przy otwieraniu Lunaison i ukryje podgląd w ostatnio używanych aplikacjach. Uwaga: ponieważ wszystko pozostaje na Twoim telefonie, nie ma zdalnego odzyskiwania.", uk = "Цей код вимагатиметься під час відкриття Lunaison і приховуватиме попередній перегляд у нещодавніх застосунках. Увага: оскільки все залишається на вашому телефоні, віддаленого відновлення не існує.", es = "Este código se pedirá al abrir Lunaison y ocultará la vista previa en las aplicaciones recientes. Atención: como todo se queda en tu teléfono, no existe recuperación a distancia.", de = "Dieser Code wird beim Öffnen von Lunaison abgefragt und blendet die Vorschau in den zuletzt verwendeten Apps aus. Achtung: Da alles auf deinem Telefon bleibt, gibt es keine Wiederherstellung aus der Ferne."),
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = { value ->
                        pin = value.filter { it.isDigit() }.take(4)
                        rejected = false
                    },
                    label = { Text(tr("Code (4 chiffres)", "PIN (4 digits)", pl = "Kod (4 cyfry)", uk = "Код (4 цифри)", es = "Código (4 dígitos)", de = "Code (4 Ziffern)")) },
                    singleLine = true,
                    isError = rejected,
                    supportingText = if (rejected) {
                        { Text(rejectedMessage) }
                    } else {
                        null
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = confirm,
                    onValueChange = { value -> confirm = value.filter { it.isDigit() }.take(4) },
                    label = { Text(tr("Confirmer le code", "Confirm the PIN", pl = "Potwierdź kod", uk = "Підтвердіть код", es = "Confirma el código", de = "Code bestätigen")) },
                    singleLine = true,
                    isError = mismatch,
                    supportingText = if (mismatch) {
                        {
                            Text(
                                tr("Les deux codes sont différents.", "The two codes don't match.", pl = "Kody nie są takie same.", uk = "Коди не збігаються.", es = "Los dos códigos no coinciden.", de = "Die beiden Codes stimmen nicht überein."),
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                            )
                        }
                    } else {
                        null
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (canSave && !checking) {
                        val candidate = pin
                        checking = true
                        scope.launch {
                            // Comparer à d'autres codes coûte une dérivation PBKDF2 chacun : hors du fil principal.
                            val refused = withContext(Dispatchers.Default) { isRejected(candidate) }
                            checking = false
                            if (refused) {
                                rejected = true
                                confirm = ""
                            } else {
                                onSavePin(candidate)
                            }
                        }
                    }
                },
                enabled = canSave && !checking,
            ) {
                Text(tr("Activer", "Enable", pl = "Włącz", uk = "Увімкнути", es = "Activar", de = "Aktivieren"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Annuler", "Cancel", pl = "Anuluj", uk = "Скасувати", es = "Cancelar", de = "Abbrechen"))
            }
        },
    )
}
