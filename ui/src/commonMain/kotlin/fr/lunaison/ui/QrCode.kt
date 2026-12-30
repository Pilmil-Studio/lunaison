package fr.lunaison.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import fr.lunaison.core.content.ShareMessages
import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.designsystem.LunaCard
import fr.lunaison.core.model.isAfter
import fr.lunaison.core.model.PartnerMode
import fr.lunaison.core.model.PartnerPain
import fr.lunaison.core.model.PartnerSnapshot
import fr.lunaison.core.model.daysTo
import kotlinx.datetime.LocalDate
import fr.lunaison.core.model.tr

/** Affiche un QR Code net et contrasté directement dans l'application, lisible même en thème sombre. */
@Composable
fun QrCodeBox(
    content: String,
    modifier: Modifier = Modifier,
) {
    val matrix = remember(content) { encodeQr(content) }
    if (matrix == null) return

    val qrDescription = tr("QR Code de partage Lunaison", "Lunaison sharing QR Code", pl = "Kod QR do udostępniania Lunaison", uk = "QR-код для обміну Lunaison", es = "Código QR para compartir de Lunaison", de = "Lunaison-QR-Code zum Teilen")
    Surface(
        color = Color(0xFFFBF5F2),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .size(220.dp)
            .semantics { contentDescription = qrDescription },
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
        ) {
            val cols = matrix.width
            val rows = matrix.height
            val cellWidth = size.width / cols
            val cellHeight = size.height / rows
            val ink = Color(0xFF241426)
            for (y in 0 until rows) {
                for (x in 0 until cols) {
                    if (matrix[x, y]) {
                        drawRect(
                            color = ink,
                            topLeft = Offset(x * cellWidth, y * cellHeight),
                            size = Size(cellWidth + 0.5f, cellHeight + 0.5f),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Fenêtre de scan QR Code intégrée à l'application (avec CameraX + ZXing local)
 * et champ de saisie pour coller un code reçu par SMS.
 */
@Composable
fun QrScannerDialog(
    onScanned: (PartnerSnapshot) -> Unit,
    onDismiss: () -> Unit,
    existingPartner: PartnerSnapshot? = null,
) {
    var pastedCode by rememberSaveable { mutableStateOf("") }
    var pasteError by rememberSaveable { mutableStateOf(false) }
    var scannedDelivered by remember { mutableStateOf(false) }

    val deliver: (PartnerSnapshot) -> Unit = { decoded ->
        if (!scannedDelivered) {
            scannedDelivered = true
            onScanned(existingPartner?.mergeWith(decoded) ?: decoded)
        }
    }

    val scanner = rememberScanner(deliver)
    val hasCameraPermission = scanner.hasCamera

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (existingPartner != null) {
                    tr("Mettre à jour le cycle de ${existingPartner.partnerName}", "Update ${existingPartner.partnerName}'s cycle", pl = "Zaktualizuj cykl: ${existingPartner.partnerName}", uk = "Оновити цикл: ${existingPartner.partnerName}", es = "Actualizar el ciclo de ${existingPartner.partnerName}", de = "Zyklus von ${existingPartner.partnerName} aktualisieren")
                } else {
                    receiveCodeLabel()
                },
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (hasCameraPermission) {
                    Text(
                        if (existingPartner != null) {
                            tr(
                                "Scannez le QR Code de mise à jour affiché sur le téléphone de ${existingPartner.partnerName} :",
                                "Scan the update QR Code shown on ${existingPartner.partnerName}'s phone:",
                                pl = "Zeskanuj kod QR aktualizacji na telefonie partnera (${existingPartner.partnerName}):",
                                uk = "Відскануйте QR-код оновлення на телефоні партнера (${existingPartner.partnerName}):",
                                es = "Escanea el código QR de actualización que aparece en el teléfono de ${existingPartner.partnerName}:",
                                de = "Scanne den Aktualisierungs-QR-Code auf dem Smartphone von ${existingPartner.partnerName}:",
                            )
                        } else {
                            tr(
                                "Visez le QR Code affiché dans Lunaison sur le téléphone de votre partenaire :",
                                "Point at the QR Code shown in Lunaison on your partner's phone:",
                                pl = "Skieruj aparat na kod QR w aplikacji Lunaison na telefonie partnera:",
                                uk = "Наведіть камеру на QR-код у застосунку Lunaison на телефоні партнера:",
                                es = "Apunta al código QR mostrado en Lunaison en el teléfono de tu pareja:",
                                de = "Ziele auf den QR-Code in Lunaison auf dem Smartphone deines Partners:",
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                    )
                    scanner.preview()
                } else {
                    Text(
                        tr(
                            "Sans accès à la caméra, vous pouvez coller ci-dessous le message ou le code LUNA1:... envoyé par SMS :",
                            "Without camera access, you can paste below the message or LUNA1:... code sent by SMS:",
                            pl = "Bez dostępu do aparatu możesz wkleić poniżej wiadomość lub kod LUNA1:... z SMS-a:",
                            uk = "Без доступу до камери ви можете вставити нижче повідомлення або код LUNA1:..., отриманий в SMS:",
                            es = "Sin acceso a la cámara, puedes pegar a continuación el mensaje o código LUNA1:... enviado por SMS:",
                            de = "Ohne Kamerazugriff kannst du unten die per SMS gesendete Nachricht oder den LUNA1:...-Code einfügen:",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                OutlinedTextField(
                    value = pastedCode,
                    onValueChange = {
                        pastedCode = it
                        pasteError = false
                        PartnerSnapshot.decode(it)?.let(deliver)
                    },
                    label = { Text(tr("Ou coller le SMS / code LUNA1:...", "Or paste SMS / LUNA1:... code", pl = "Lub wklej SMS / kod LUNA1:...", uk = "Або вставте SMS / код LUNA1:...", es = "O pega el SMS / código LUNA1:...", de = "Oder SMS / LUNA1:...-Code einfügen")) },
                    isError = pasteError,
                    supportingText = if (pasteError) {
                        { Text(tr("Aucun code Lunaison valide trouvé dans ce texte.", "No valid Lunaison code found in this text.", pl = "Nie znaleziono prawidłowego kodu Lunaison w tym tekście.", uk = "У цьому тексті не знайдено дійсного коду Lunaison.", es = "No se ha encontrado ningún código Lunaison válido en este texto.", de = "In diesem Text wurde kein gültiger Lunaison-Code gefunden.")) }
                    } else {
                        null
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            if (pastedCode.isNotBlank()) {
                TextButton(
                    onClick = {
                        val decoded = PartnerSnapshot.decode(pastedCode)
                        if (decoded != null) deliver(decoded) else pasteError = true
                    },
                ) {
                    Text(if (existingPartner != null) tr("Mettre à jour", "Update", pl = "Aktualizuj", uk = "Оновити", es = "Actualizar", de = "Aktualisieren") else tr("Importer", "Import", pl = "Importuj", uk = "Імпортувати", es = "Importar", de = "Importieren"))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Fermer", "Close", pl = "Zamknij", uk = "Закрити", es = "Cerrar", de = "Schließen"))
            }
        },
    )
}

/** « Mis à jour il y a N jours (le {date}) », d'après la date de partage inscrite dans le code. */
private fun freshnessText(sharedAt: LocalDate, today: LocalDate): String {
    val n = sharedAt.daysTo(today).coerceAtLeast(0)
    val date = Format.dayMonth(sharedAt)
    if (n == 0) {
        return tr(
            fr = "Mis à jour aujourd'hui (le $date)",
            en = "Updated today ($date)",
            pl = "Zaktualizowano dzisiaj ($date)",
            uk = "Оновлено сьогодні ($date)",
            es = "Actualizado hoy (el $date)",
            de = "Heute aktualisiert (am $date)",
        )
    }
    val days = Format.days(n)
    val germanDays = if (n == 1) "1 Tag" else "$n Tagen"
    return tr(
        fr = "Mis à jour il y a $days (le $date)",
        en = "Updated $days ago ($date)",
        pl = "Zaktualizowano $days temu ($date)",
        uk = "Оновлено $days тому ($date)",
        es = "Actualizado hace $days (el $date)",
        de = "Aktualisiert vor $germanDays (am $date)",
    )
}

/** Tendance de douleur partagée : la phrase, puis les repères pour la période concernée (jamais une date précise). */
@Composable
private fun PartnerPainBlock(pain: PartnerPain, name: String, inPeriod: Boolean, dayMonth: String, ink: Color) {
    Text(
        tr("Règles douloureuses", "Painful periods", pl = "Bolesne miesiączki", uk = "Болісні місячні", es = "Reglas dolorosas", de = "Schmerzhafte Periode"),
        style = MaterialTheme.typography.labelLarge,
        color = ink,
    )
    Text(
        pain.partnerSentence(name),
        style = MaterialTheme.typography.bodyMedium,
        color = ink,
    )
    Text(
        if (inPeriod) {
            tr("Pendant ces règles :", "During this period:", pl = "Podczas tej miesiączki:", uk = "Під час цих місячних:", es = "Durante esta regla:", de = "Während dieser Periode:")
        } else {
            tr("Pour les prochaines règles, estimées vers le $dayMonth :", "For the next period, estimated around $dayMonth:", pl = "Na następną miesiączkę, szacowaną około $dayMonth:", uk = "На наступні місячні, орієнтовно близько $dayMonth:", es = "Para la próxima regla, estimada hacia el $dayMonth:", de = "Für die nächste Periode, geschätzt um den $dayMonth:")
        },
        style = MaterialTheme.typography.labelLarge,
        color = ink,
    )
    pain.supportTips().forEach { tip -> Bullet(tip) }
}

/**
 * Carte affichant ce qu'un ou une partenaire suivi(e) par QR Code ou SMS a partagé : ses estimations (recalculées ici,
 * [cycle] non nul), ou seulement la plage des prochaines règles, une pause, ou une grossesse (alors [cycle] est nul).
 * La date du partage est toujours visible ; quand elle est plus ancienne que la durée habituelle du cycle,
 * les dates sont atténuées (jamais en rouge) et un nouveau code est suggéré.
 */
@Composable
fun PartnerSnapshotCard(
    snapshot: PartnerSnapshot,
    cycle: CycleState.Known?,
    today: LocalDate,
    onRescan: (() -> Unit)? = null,
    onRemove: (() -> Unit)? = null,
    /** Vrai seulement si la personne qui regarde est majeure : la fenêtre fertile du ou de la partenaire n'est jamais montrée aux moins de 18 ans. */
    showFertilityWindow: Boolean = false,
    /** Ouvre une fiche (par exemple « entourage ») ; sans lui, aucun lien n'est affiché. */
    onArticle: ((String) -> Unit)? = null,
) {
    var confirmRemove by rememberSaveable { mutableStateOf(false) }
    val guide = remember(cycle?.phase) { cycle?.let { ShareMessages.partnerGuide(it.phase) } }
    val ink = MaterialTheme.colorScheme.onSecondaryContainer
    val showsDates = snapshot.mode == PartnerMode.CYCLE || snapshot.mode == PartnerMode.RANGE_ONLY
    // Plage seule : une fois la plage dépassée, il n'y a plus rien à montrer sans nouveau code.
    val rangePassed = snapshot.mode == PartnerMode.RANGE_ONLY && snapshot.rangeLatest?.let { today.isAfter(it) } == true
    val stale = rangePassed || (showsDates && snapshot.sharedAt.daysTo(today) > snapshot.usualCycleLength)
    val dateInk = if (stale) ink.copy(alpha = 0.6f) else ink
    LunaCard(container = MaterialTheme.colorScheme.secondaryContainer) {
        Text(
            if (cycle != null) {
                tr("Cycle de ${snapshot.partnerName} · Jour ${cycle.dayOfCycle} (${Format.phaseShort(cycle.phase)})", "${snapshot.partnerName}'s cycle · Day ${cycle.dayOfCycle} (${Format.phaseShort(cycle.phase)})", pl = "Cykl: ${snapshot.partnerName} · Dzień ${cycle.dayOfCycle} (${Format.phaseShort(cycle.phase)})", uk = "Цикл: ${snapshot.partnerName} · День ${cycle.dayOfCycle} (${Format.phaseShort(cycle.phase)})", es = "Ciclo de ${snapshot.partnerName} · Día ${cycle.dayOfCycle} (${Format.phaseShort(cycle.phase)})", de = "Zyklus von ${snapshot.partnerName} · Tag ${cycle.dayOfCycle} (${Format.phaseShort(cycle.phase)})")
            } else {
                tr("Partage de ${snapshot.partnerName}", "Shared by ${snapshot.partnerName}", pl = "Udostępnia: ${snapshot.partnerName}", uk = "Передає: ${snapshot.partnerName}", es = "Compartido por ${snapshot.partnerName}", de = "Geteilt von ${snapshot.partnerName}")
            },
            style = MaterialTheme.typography.titleMedium,
            color = ink,
        )
        Text(
            freshnessText(snapshot.sharedAt, today),
            style = MaterialTheme.typography.bodySmall,
            color = ink,
        )
        if (rangePassed) {
            Text(
                tr(
                    "Cette plage est passée : demandez un nouveau code.",
                    "This range has passed: ask for a new code.",
                    pl = "Ten przedział już minął: poproś o nowy kod.",
                    uk = "Цей проміжок уже минув: попросіть новий код.",
                    es = "Este intervalo ya ha pasado: pide un nuevo código.",
                    de = "Dieser Zeitraum ist vorbei: Bitte um einen neuen Code.",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = ink,
            )
        } else if (stale) {
            Text(
                tr(
                    "Ces estimations datent d'avant les dernières règles probables : demandez un nouveau QR code.",
                    "These estimates date from before the most likely latest period: ask for a new QR code.",
                    pl = "Te prognozy pochodzą sprzed ostatniej prawdopodobnej miesiączki: poproś o nowy kod QR.",
                    uk = "Ці оцінки були зроблені до останніх імовірних місячних: попросіть новий QR-код.",
                    es = "Estas estimaciones son anteriores a la última regla probable: pide un nuevo código QR.",
                    de = "Diese Schätzungen stammen von vor der wahrscheinlich letzten Periode: Bitte um einen neuen QR-Code.",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = ink,
            )
        }
        when {
            // Une grossesse partagée dont le terme est dépassé depuis longtemps se lit comme une pause, sans autre mot.
            snapshot.mode == PartnerMode.PAUSED ||
                (snapshot.mode == PartnerMode.PREGNANCY && !snapshot.showsPregnancy(today)) -> Text(
                tr("Prévisions en pause", "Forecasts paused", pl = "Prognozy wstrzymane", uk = "Прогнози призупинено", es = "Previsiones en pausa", de = "Vorhersagen pausiert"),
                style = MaterialTheme.typography.bodyMedium,
                color = ink,
            )
            snapshot.mode == PartnerMode.PREGNANCY -> {
                val due = snapshot.dueDate?.let { Format.dayMonthYear(it) }.orEmpty()
                Text(
                    tr(
                        "Grossesse en cours, terme estimé vers le $due.",
                        "Pregnancy in progress, estimated due date around $due.",
                        pl = "Ciąża w toku, szacowany termin około $due.",
                        uk = "Триває вагітність, орієнтовний термін близько $due.",
                        es = "Embarazo en curso, fecha estimada del parto hacia el $due.",
                        de = "Schwangerschaft läuft, errechneter Termin um den $due.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ink,
                )
                if (onArticle != null) {
                    TextButton(onClick = { onArticle("entourage") }) {
                        Text(tr("Lire la fiche : accompagner un ou une proche", "Read the guide: supporting a partner", pl = "Przeczytaj poradnik: wspieranie partnerki", uk = "Прочитати довідку: як підтримати партнерку", es = "Leer la guía: acompañar a tu pareja", de = "Ratgeber lesen: Partnerin unterstützen"))
                    }
                }
            }
            snapshot.mode == PartnerMode.RANGE_ONLY -> {
                val earliest = snapshot.rangeEarliest
                val latest = snapshot.rangeLatest
                if (earliest != null && latest != null) {
                    val from = Format.dayMonth(earliest)
                    val to = Format.dayMonth(latest)
                    Text(
                        tr(
                            "Prochaines règles estimées : du $from au $to.",
                            "Next period estimated: $from to $to.",
                            pl = "Szacowana następna miesiączka: od $from do $to.",
                            uk = "Орієнтовні наступні місячні: з $from до $to.",
                            es = "Próxima regla estimada: del $from al $to.",
                            de = "Voraussichtliche nächste Periode: $from bis $to.",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = dateInk,
                    )
                    snapshot.pain?.let { PartnerPainBlock(it, snapshot.partnerName, inPeriod = false, dayMonth = from, ink = ink) }
                }
                if (onArticle != null) {
                    TextButton(onClick = { onArticle("entourage") }) {
                        Text(tr("Lire la fiche : accompagner un ou une proche", "Read the guide: supporting a partner", pl = "Przeczytaj poradnik: wspieranie partnerki", uk = "Прочитати довідку: як підтримати партнерку", es = "Leer la guía: acompañar a tu pareja", de = "Ratgeber lesen: Partnerin unterstützen"))
                    }
                }
            }
            cycle != null -> {
                Text(
                    Format.nextPeriod(cycle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = dateInk,
                )
                if (!cycle.inPeriod && cycle.daysLate == 0) {
                    Text(
                        Format.range(cycle),
                        style = MaterialTheme.typography.bodySmall,
                        color = dateInk,
                    )
                    if (snapshot.showFertility && showFertilityWindow) {
                        // Recalculée à partir des seules dates de règles. Le mode irrégulier est appliqué à l'envoi : en mode irrégulier,
                        // l'émettrice ne partage pas la fenêtre ([snapshot.showFertility] est faux). Les cycles variables restent filtrés ici.
                        val text = if (Format.showsFertileWindow(cycle, showFertility = true, irregular = false)) {
                            Format.fertileWindow(cycle)
                        } else {
                            Format.fertilityNote(cycle, irregular = false)
                        }
                        if (text != null) {
                            Text(
                                text,
                                style = MaterialTheme.typography.bodySmall,
                                color = dateInk,
                            )
                        }
                    }
                }
                snapshot.pain?.let { PartnerPainBlock(it, snapshot.partnerName, cycle.inPeriod, Format.dayMonth(cycle.next.start), ink) }
                Text(
                    tr("Comment soutenir aujourd'hui :", "How to support today:", pl = "Jak wspierać dzisiaj:", uk = "Як підтримати сьогодні:", es = "Cómo apoyar hoy:", de = "So kann man heute unterstützen:"),
                    style = MaterialTheme.typography.labelLarge,
                    color = ink,
                )
                guide?.supportTips?.take(2)?.forEach { tip ->
                    Bullet(tip)
                }
                guide?.avoidTips?.firstOrNull()?.let { avoid ->
                    Text(
                        tr6("À éviter :", "What to avoid:", "Czego unikać:", "Чого уникати:", "Qué evitar:", "Was vermeiden:"),
                        style = MaterialTheme.typography.labelLarge,
                        color = ink,
                    )
                    Bullet(avoid)
                }
                if (onArticle != null) {
                    TextButton(onClick = { onArticle("entourage") }) {
                        Text(tr("Lire la fiche : accompagner un ou une proche", "Read the guide: supporting a partner", pl = "Przeczytaj poradnik: wspieranie partnerki", uk = "Прочитати довідку: як підтримати партнерку", es = "Leer la guía: acompañar a tu pareja", de = "Ratgeber lesen: Partnerin unterstützen"))
                    }
                }
            }
        }
        Text(
            tr("Rescannez ou demandez un nouveau code pour garder ces informations à jour.", "Rescan or ask for a new code to keep this information up to date.", pl = "Zeskanuj ponownie lub poproś o nowy kod, aby te informacje były aktualne.", uk = "Скануйте знову або попросіть новий код, щоб ці відомості залишалися актуальними.", es = "Vuelve a escanear o pide un nuevo código para mantener esta información al día.", de = "Scanne erneut oder bitte um einen neuen Code, damit diese Angaben aktuell bleiben."),
            style = MaterialTheme.typography.bodySmall,
            color = ink,
        )
        if (onRescan != null || onRemove != null) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                if (onRemove != null) {
                    TextButton(onClick = { confirmRemove = true }) {
                        Text(
                            tr(
                                "Arrêter ce suivi",
                                "Stop following",
                                pl = "Zatrzymaj śledzenie",
                                uk = "Припинити стеження",
                                es = "Dejar de seguir",
                                de = "Begleitung beenden",
                            ),
                        )
                    }
                }
                if (onRescan != null) {
                    TextButton(onClick = onRescan) {
                        Text(receiveCodeLabel())
                    }
                }
            }
        }
    }

    if (confirmRemove) {
        AlertDialog(
            onDismissRequest = { confirmRemove = false },
            title = {
                Text(
                    tr(
                        "Arrêter de suivre le cycle de ${snapshot.partnerName} ?",
                        "Stop following ${snapshot.partnerName}'s cycle?",
                        pl = "Przestać śledzić cykl: ${snapshot.partnerName}?",
                        uk = "Припинити стежити за циклом ${snapshot.partnerName}?",
                        es = "¿Dejar de seguir el ciclo de ${snapshot.partnerName}?",
                        de = "Zyklus von ${snapshot.partnerName} nicht mehr begleiten?",
                    ),
                )
            },
            text = {
                Text(
                    tr(
                        "Les prévisions et repères de ${snapshot.partnerName} seront retirés de votre écran. Vous pourrez reprendre ce suivi à tout moment en scannant à nouveau son QR Code ou par SMS.",
                        "${snapshot.partnerName}'s forecasts and notes will be removed from your screen. You can resume this tracking at any time by scanning their QR Code again or by SMS.",
                        pl = "Prognozy i wskazówki dla: ${snapshot.partnerName} zostaną usunięte z Twojego ekranu. Możesz wznowić to śledzenie w dowolnym momencie, skanując ponownie kod QR lub SMS.",
                        uk = "Прогнози та орієнтири для ${snapshot.partnerName} буде видалено з вашого екрана. Ви зможете відновити відстеження в будь-який час, повторно відсканувавши QR-код або SMS.",
                        es = "Las previsiones y referencias de ${snapshot.partnerName} se eliminarán de tu pantalla. Podrás reanudar el seguimiento en cualquier momento volviendo a escanear su código QR o por SMS.",
                        de = "Die Vorhersagen und Notizen für ${snapshot.partnerName} werden von deinem Bildschirm entfernt. Du kannst die Begleitung jederzeit wieder aufnehmen, indem du den QR-Code erneut scannst oder per SMS.",
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmRemove = false
                        onRemove?.invoke()
                    },
                ) {
                    Text(
                        tr(
                            "Arrêter ce suivi",
                            "Stop following",
                            pl = "Zatrzymaj śledzenie",
                            uk = "Припинити стеження",
                            es = "Dejar de seguir",
                            de = "Begleitung beenden",
                        ),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemove = false }) {
                    Text(
                        tr("Annuler", "Cancel", pl = "Anuluj", uk = "Скасувати", es = "Cancelar", de = "Abbrechen"),
                    )
                }
            },
        )
    }
}
