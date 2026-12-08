package fr.lunaison.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import fr.lunaison.core.content.ShareKind
import fr.lunaison.core.content.ShareMessages
import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.cycle.PainTendency
import fr.lunaison.core.cycle.PregnancyCalculator
import fr.lunaison.core.cycle.TermConvention
import fr.lunaison.core.data.Partner
import fr.lunaison.core.data.PartnerChannel
import fr.lunaison.core.designsystem.ChoiceChips
import fr.lunaison.core.designsystem.LunaButton
import fr.lunaison.core.designsystem.LunaButtonStyle
import fr.lunaison.core.designsystem.LunaCard
import fr.lunaison.core.designsystem.SectionTitle
import fr.lunaison.core.model.PartnerMode
import fr.lunaison.core.model.PartnerPeriod
import fr.lunaison.core.model.PartnerSnapshot
import fr.lunaison.core.model.tr
import fr.lunaison.core.model.toEpochDay

/**
 * Partage avec un ou une partenaire. L'appli prépare un message et ouvre la messagerie choisie ;
 * c'est la personne qui appuie sur Envoyer. Réservé aux adultes.
 */
private enum class ShareTab {
    MESSAGE,
    SYNC,
}

@Composable
fun ShareScreen(state: AppState, actions: Actions, onBack: () -> Unit, onArticle: (String) -> Unit) {
    Page {
        PageTitle(tr("Partager", "Share", pl = "Udostępnij", uk = "Поділитися", es = "Compartir", de = "Teilen"), onBack = onBack)
        if (!state.settings.isAdult) {
            Text(tr("Le partage avec un ou une partenaire est réservé aux personnes de 18 ans et plus.", "Sharing with a partner is only available to people aged 18 and over.", pl = "Udostępnianie partnerowi lub partnerce jest dostępne tylko dla osób w wieku 18 lat i więcej.", uk = "Ділитися з партнером чи партнеркою можуть лише особи віком від 18 років.", es = "Compartir con tu pareja está reservado a personas de 18 años o más.", de = "Das Teilen mit einer Partnerin oder einem Partner ist Personen ab 18 Jahren vorbehalten."), style = MaterialTheme.typography.bodyLarge)
            return@Page
        }
        val partner = state.settings.partner
        var activeTab by rememberSaveable { mutableStateOf(ShareTab.MESSAGE) }
        ChoiceChips(
            options = ShareTab.entries,
            label = { tab ->
                when (tab) {
                    ShareTab.MESSAGE -> tr("Message", "Message", pl = "Wiadomość", uk = "Повідомлення", es = "Mensaje", de = "Nachricht")
                    ShareTab.SYNC -> tr("Mise à jour du suivi", "Tracking update", pl = "Aktualizacja śledzenia", uk = "Оновлення відстеження", es = "Actualización del seguimiento", de = "Aktualisierung des Trackings")
                }
            },
            isSelected = { it == activeTab },
            onToggle = { activeTab = it },
        )

        when (activeTab) {
            ShareTab.MESSAGE -> {
                var editing by rememberSaveable { mutableStateOf(partner == null) }
                if (partner == null || editing) {
                    PartnerForm(
                        initial = partner,
                        onSave = {
                            actions.updateSettings { settings -> settings.copy(partner = it) }
                            editing = false
                        },
                        onCancel = if (partner != null) ({ editing = false }) else null,
                    )
                } else {
                    Composer(state, partner, onEdit = { editing = true }, onRemove = { actions.updateSettings { it.copy(partner = null) } })
                }

                val knownCycle = state.predictedKnown
                if (knownCycle != null) {
                    val guide = remember(knownCycle.phase) { ShareMessages.partnerGuide(knownCycle.phase) }
                    var showGuide by rememberSaveable { mutableStateOf(false) }
                    LunaCard {
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { showGuide = !showGuide },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                tr("Repères pour votre partenaire", "Guide for your partner", pl = "Wskazówki dla partnera", uk = "Орієнтири для вашого партнера", es = "Guía para tu pareja", de = "Hinweise für deinen Partner"),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = if (showGuide) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                                contentDescription = null,
                            )
                        }
                        AnimatedVisibility(visible = showGuide) {
                            androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(guide.phaseTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                Text(guide.whatPartnerShouldKnow, style = MaterialTheme.typography.bodyMedium)
                                Text(tr("Comment soutenir concrètement :", "Concrete ways to help:", pl = "Jak konkretnie wesprzeć:", uk = "Як підтримати конкретно:", es = "Cómo apoyar de forma concreta:", de = "So kann man konkret unterstützen:"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                                guide.supportTips.forEach { Bullet(it) }
                            }
                        }
                    }
                }
            }
            ShareTab.SYNC -> {
                QrSyncSection(state = state, actions = actions, partner = partner, onArticle = onArticle)
            }
        }

        var showPrivacy by rememberSaveable { mutableStateOf(false) }
        LunaCard {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { showPrivacy = !showPrivacy },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    tr("Ce qui est partagé", "What is shared", pl = "Co jest udostępniane", uk = "Що передається", es = "Qué se comparte", de = "Was geteilt wird"),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = if (showPrivacy) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                )
            }
            AnimatedVisibility(visible = showPrivacy) {
                androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Bullet(tr("Seulement le message que vous voyez, quand vous l'envoyez.", "Only the message you see, when you send it.", pl = "Tylko wiadomość, którą widzisz, w chwili jej wysłania.", uk = "Лише повідомлення, яке ви бачите, у момент надсилання.", es = "Solo el mensaje que ves, cuando lo envías.", de = "Nur die Nachricht, die du siehst, wenn du sie sendest."))
                    Bullet(tr("Rien n'est envoyé automatiquement, et Lunaison ne garde aucune trace de l'envoi.", "Nothing is sent automatically, and Lunaison keeps no record of what you send.", pl = "Nic nie jest wysyłane automatycznie, a Lunaison nie zachowuje żadnego śladu wysyłki.", uk = "Нічого не надсилається автоматично, а Lunaison не зберігає жодного сліду надсилання.", es = "No se envía nada automáticamente y Lunaison no guarda ningún registro del envío.", de = "Nichts wird automatisch gesendet, und Lunaison speichert keinerlei Spur des Versands."))
                    Bullet(tr("Le message reste dans l'historique de votre messagerie, comme tout autre message.", "The message stays in your messaging history, like any other message.", pl = "Wiadomość pozostaje w historii Twojego komunikatora, jak każda inna wiadomość.", uk = "Повідомлення залишається в історії вашого месенджера, як і будь-яке інше.", es = "El mensaje queda en el historial de tu mensajería, como cualquier otro mensaje.", de = "Die Nachricht bleibt im Verlauf deines Messengers erhalten, wie jede andere Nachricht."))
                }
            }
        }
        TextButton(onClick = { onArticle("entourage") }) { Text(tr("Une fiche à faire lire à votre entourage", "A guide for the people around you", pl = "Artykuł do przeczytania dla Twoich bliskich", uk = "Стаття, яку варто дати прочитати вашим близьким", es = "Una ficha para que la lean tus allegados", de = "Ein Artikel zum Weitergeben an dein Umfeld")) }
    }
}

@Composable
private fun PartnerForm(initial: Partner?, onSave: (Partner) -> Unit, onCancel: (() -> Unit)?) {
    val context = rememberPlatformContext()
    var name by rememberSaveable { mutableStateOf(initial?.name.orEmpty()) }
    var phone by rememberSaveable { mutableStateOf(initial?.phone.orEmpty()) }
    var channel by rememberSaveable { mutableStateOf(initial?.channel ?: PartnerChannel.SMS) }

    // Le sélecteur de contacts du système ne donne accès qu'au contact choisi : aucune autorisation n'est nécessaire.
    val pickContact = rememberContactPicker { pickedName, pickedPhone ->
        name = pickedName
        phone = pickedPhone
    }

    SectionTitle(tr("À qui écrire ?", "Who to write to?", pl = "Do kogo napisać?", uk = "Кому написати?", es = "¿A quién escribir?", de = "An wen schreiben?"))
    if (pickContact != null) {
        LunaButton(
            tr("Choisir dans mes contacts", "Choose from my contacts", pl = "Wybierz z kontaktów", uk = "Вибрати з контактів", es = "Elegir de mis contactos", de = "Aus meinen Kontakten wählen"),
            onClick = pickContact,
            style = LunaButtonStyle.Outlined,
            icon = Icons.Filled.Person,
        )
    }
    OutlinedTextField(name, { name = it.take(40) }, label = { Text(tr("Prénom", "First name", pl = "Imię", uk = "Ім'я", es = "Nombre", de = "Vorname")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
    OutlinedTextField(
        phone,
        { phone = it.take(25) },
        label = { Text(tr("Numéro de téléphone", "Phone number", pl = "Numer telefonu", uk = "Номер телефону", es = "Número de teléfono", de = "Telefonnummer")) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
    )
    SectionTitle(tr("Par quelle messagerie ?", "Which messaging app?", pl = "Którym komunikatorem?", uk = "Через який месенджер?", es = "¿Por qué aplicación de mensajería?", de = "Über welchen Messenger?"))
    ChoiceChips(
        options = PartnerChannel.entries,
        label = { it.label },
        isSelected = { it == channel },
        onToggle = { channel = it },
    )
    Muted(
        when (channel) {
            PartnerChannel.SMS -> tr("Lunaison ouvre la conversation SMS avec le message prêt.", "Lunaison opens the text conversation with the message ready.", pl = "Lunaison otwiera rozmowę SMS z gotową wiadomością.", uk = "Lunaison відкриває розмову в SMS із готовим повідомленням.", es = "Lunaison abre la conversación de SMS con el mensaje preparado.", de = "Lunaison öffnet die SMS-Unterhaltung mit vorbereiteter Nachricht.")
            PartnerChannel.WHATSAPP -> tr("Lunaison ouvre la conversation WhatsApp avec le message prêt. Le numéro doit être au format international, par exemple +33 6…", "Lunaison opens the WhatsApp conversation with the message ready. The number must be in international format, for example +44 7…", pl = "Lunaison otwiera rozmowę w WhatsApp z gotową wiadomością. Numer musi być w formacie międzynarodowym, na przykład +48 5…", uk = "Lunaison відкриває розмову в WhatsApp із готовим повідомленням. Номер має бути в міжнародному форматі, наприклад +380 6…", es = "Lunaison abre la conversación de WhatsApp con el mensaje preparado. El número debe estar en formato internacional, por ejemplo +34 6…", de = "Lunaison öffnet die WhatsApp-Unterhaltung mit vorbereiteter Nachricht. Die Nummer muss im internationalen Format sein, zum Beispiel +49 1…")
            PartnerChannel.SIGNAL -> tr("Lunaison ouvre Signal avec le message prêt ; vous choisissez la conversation.", "Lunaison opens Signal with the message ready; you choose the conversation.", pl = "Lunaison otwiera Signal z gotową wiadomością; rozmowę wybierasz Ty.", uk = "Lunaison відкриває Signal із готовим повідомленням; розмову обираєте ви.", es = "Lunaison abre Signal con el mensaje preparado; tú eliges la conversación.", de = "Lunaison öffnet Signal mit vorbereiteter Nachricht; du wählst die Unterhaltung.")
            PartnerChannel.OTHER -> tr("Lunaison ouvre le menu de partage d'Android ; vous choisissez l'appli et la conversation.", "Lunaison opens the Android share menu; you choose the app and the conversation.", pl = "Lunaison otwiera menu udostępniania Androida; aplikację i rozmowę wybierasz Ty.", uk = "Lunaison відкриває меню «Поділитися» Android; застосунок і розмову обираєте ви.", es = "Lunaison abre el menú de compartir de Android; tú eliges la aplicación y la conversación.", de = "Lunaison öffnet das Android-Teilen-Menü; du wählst die App und die Unterhaltung.")
        },
    )
    LunaButton(
        tr("Enregistrer", "Save", pl = "Zapisz", uk = "Зберегти", es = "Guardar", de = "Speichern"),
        onClick = { onSave(Partner(name.trim(), phone.trim().ifBlank { null }, channel)) },
        enabled = name.isNotBlank() && (phone.isNotBlank() || channel == PartnerChannel.SIGNAL || channel == PartnerChannel.OTHER),
    )
    if (onCancel != null) LunaButton(tr("Annuler", "Cancel", pl = "Anuluj", uk = "Скасувати", es = "Cancelar", de = "Abbrechen"), onClick = onCancel, style = LunaButtonStyle.Quiet)
}

@Composable
private fun Composer(state: AppState, partner: Partner, onEdit: () -> Unit, onRemove: () -> Unit) {
    val context = rememberPlatformContext()
    val suggestions = remember(state.predictedCycle) { ShareMessages.suggestions(state.predictedCycle) }
    var kind by rememberSaveable { mutableStateOf(suggestions.first()) }
    var text by rememberSaveable(kind) { mutableStateOf(ShareMessages.text(kind, state.predictedCycle)) }
    // Tendance seulement, jamais un jour précis : la phrase est générique et facultative (décochée par défaut).
    val painTendency = remember(state.logs, state.cycle, state.today) {
        (state.cycle as? CycleState.Known)?.let { PainTendency.compute(state.logs, it.periods, state.today) }
    }
    var includePain by rememberSaveable { mutableStateOf(false) }
    val painSentence = painTendency?.toPartnerPain()?.messageSentence()
    val outgoing = if (includePain && painSentence != null) text.trimEnd() + "\n\n" + painSentence else text

    SectionTitle(tr("Message pour ${partner.name}", "Message for ${partner.name}", pl = "Wiadomość dla ${partner.name}", uk = "Повідомлення для ${partner.name}", es = "Mensaje para ${partner.name}", de = "Nachricht an ${partner.name}"))
    ChoiceChips(
        options = suggestions,
        label = { it.label },
        isSelected = { it == kind },
        onToggle = { kind = it },
    )
    OutlinedTextField(
        value = text,
        onValueChange = { text = it.take(500) },
        label = { Text(tr("Vous pouvez modifier le texte", "You can edit the text", pl = "Możesz zmienić tekst", uk = "Ви можете змінити текст", es = "Puedes editar el texto", de = "Du kannst den Text bearbeiten")) },
        modifier = Modifier.fillMaxWidth(),
        minLines = 3,
    )
    if (painSentence != null) {
        val painLabel = tr(
            "Ajouter une phrase sur mes règles douloureuses",
            "Add a sentence about my painful periods",
            pl = "Dodaj zdanie o moich bolesnych miesiączkach",
            uk = "Додати речення про мої болісні місячні",
            es = "Añadir una frase sobre mis reglas dolorosas",
            de = "Einen Satz zu meiner schmerzhaften Periode hinzufügen",
        )
        Row(
            Modifier.fillMaxWidth().toggleable(value = includePain, role = Role.Checkbox, onValueChange = { includePain = it }),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = includePain, onCheckedChange = null)
            Text(painLabel, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = 12.dp))
        }
        Muted(painSentence)
    }
    LunaButton(
        tr(
            "Partager avec ${partner.name}",
            "Share with ${partner.name}",
            pl = "Udostępnij dla: ${partner.name}",
            uk = "Поділитися з ${partner.name}",
            es = "Compartir con ${partner.name}",
            de = "Mit ${partner.name} teilen",
        ),
        onClick = { ShareLauncher.send(context, partner, outgoing) },
        icon = Icons.AutoMirrored.Filled.Send,
    )
    Muted(
        tr(
            "Ouvre ${partner.channel.label} avec le message prêt : vous le relisez avant l'envoi.",
            "Opens ${partner.channel.label} with the message ready: you review it before sending.",
            pl = "Otwiera aplikację ${partner.channel.label} z gotową wiadomością: możesz ją sprawdzić przed wysłaniem.",
            uk = "Відкриває ${partner.channel.label} із готовим повідомленням: ви зможете перевірити його перед відправленням.",
            es = "Abre ${partner.channel.label} con el mensaje preparado: puedes revisarlo antes de enviarlo.",
            de = "Öffnet ${partner.channel.label} mit dem vorbereiteten Text: Du prüfst ihn vor dem Absenden.",
        ),
    )
    TextButton(onClick = onEdit) { Text(tr("Changer de contact ou de messagerie", "Change contact or messaging app", pl = "Zmień kontakt lub komunikator", uk = "Змінити контакт або месенджер", es = "Cambiar de contacto o de mensajería", de = "Kontakt oder Messenger wechseln")) }
    TextButton(onClick = onRemove) { Text(tr("Ne plus partager", "Stop sharing", pl = "Przestań udostępniać", uk = "Припинити ділитися", es = "Dejar de compartir", de = "Nicht mehr teilen")) }
}

@Composable
private fun QrSyncSection(
    state: AppState,
    actions: Actions,
    partner: Partner?,
    onArticle: (String) -> Unit,
) {
    val context = rememberPlatformContext()
    val known = state.cycle as? CycleState.Known
    // La pause couvre aussi la grossesse et le post-partum : sans choix explicite, l'état transmis est « en pause ».
    val settings = state.settings
    val pregnancyLmp = settings.pregnancyLmpDate?.takeIf { settings.pregnancyMode }
    val sharesPause = settings.pausePredictions || pregnancyLmp != null
    var showQr by rememberSaveable { mutableStateOf(false) }
    var showScanner by rememberSaveable { mutableStateOf(false) }
    var includeFertility by rememberSaveable { mutableStateOf(state.settings.showFertility) }
    // Désactivé par défaut et jamais enregistré : la tendance de douleur n'est partagée que sur choix explicite.
    var includePain by rememberSaveable { mutableStateOf(false) }
    // Désactivés par défaut et jamais enregistrés : l'historique reste transmis comme avant, et la grossesse
    // (information sensible) n'est jamais indiquée automatiquement.
    var rangeOnly by rememberSaveable { mutableStateOf(false) }
    var includePregnancy by rememberSaveable { mutableStateOf(false) }

    SectionTitle(
        tr(
            "Partage et mise à jour (QR Code ou SMS)",
            "Share and update (QR Code or SMS)",
            pl = "Udostępnianie i aktualizacja (QR Code lub SMS)",
            uk = "Поширення та оновлення (QR-код або SMS)",
            es = "Compartir y actualizar (código QR o SMS)",
            de = "Teilen und Aktualisieren (QR-Code oder SMS)",
        ),
    )

    if (known != null || sharesPause) {
        val allPeriods = remember(known) {
            if (known == null) return@remember emptyList<PartnerPeriod>()
            val base = known.periods.takeLast(6).map { p ->
                val len = if (known.inPeriod && p.start == known.lastStart) maxOf(p.length, known.stats.periodLength) else p.length
                PartnerPeriod(p.start, len)
            }.toMutableList()
            if (base.none { kotlin.math.abs(it.start.toEpochDay() - known.lastStart.toEpochDay()) <= 2 }) {
                base.add(PartnerPeriod(known.lastStart, known.stats.periodLength))
            }
            base.sortedBy { it.start }.takeLast(6)
        }
        val painTendency = remember(state.logs, known, state.today) { known?.let { PainTendency.compute(state.logs, it.periods, state.today) } }
        // Terme estimé seulement si la grossesse est encore suivie (au-delà de 45 SA, on retombe sur « en pause »).
        val dueDate = remember(pregnancyLmp, state.today) {
            pregnancyLmp?.let { PregnancyCalculator.calculate(it, state.today, TermConvention.forCurrentLanguage())?.estimatedDueDate }
        }
        val mode = when {
            sharesPause && includePregnancy && dueDate != null -> PartnerMode.PREGNANCY
            sharesPause -> PartnerMode.PAUSED
            rangeOnly -> PartnerMode.RANGE_ONLY
            else -> PartnerMode.CYCLE
        }
        val usualLength = known?.stats?.cycleLength ?: 28
        val canShareFertility = known != null && Format.showsFertileWindow(known, settings.isAdult, settings.irregularCyclesMode)
        val shareName = state.settings.myShareName.trim().ifEmpty { tr("Partenaire", "Partner", pl = "Partner", uk = "Партнер", es = "Pareja", de = "Partner") }
        val snapshot = when (mode) {
            PartnerMode.CYCLE -> PartnerSnapshot(
                partnerName = shareName,
                sharedAt = state.today,
                periods = allPeriods,
                usualCycleLength = usualLength,
                showFertility = includeFertility && canShareFertility,
                pain = if (includePain) painTendency?.toPartnerPain() else null,
            )
            // Aucune règle passée : seulement la plage calculée ici, la durée habituelle et, au choix, la douleur.
            PartnerMode.RANGE_ONLY -> PartnerSnapshot(
                partnerName = shareName,
                sharedAt = state.today,
                periods = emptyList(),
                usualCycleLength = usualLength,
                pain = if (includePain) painTendency?.toPartnerPain() else null,
                mode = mode,
                rangeEarliest = known?.next?.earliest,
                rangeLatest = known?.next?.latest,
            )
            PartnerMode.PAUSED -> PartnerSnapshot(shareName, state.today, emptyList(), usualLength, mode = mode)
            PartnerMode.PREGNANCY -> PartnerSnapshot(shareName, state.today, emptyList(), usualLength, mode = mode, dueDate = dueDate)
        }
        val encoded = remember(snapshot) { snapshot.encode() }
        // Texte d'accompagnement du code : jamais la date estimée en mode plage seule, rien du tout en pause ou grossesse.
        val summary = when (mode) {
            PartnerMode.CYCLE -> known?.let { Format.nextPeriod(it) }
            PartnerMode.RANGE_ONLY -> known?.let { Format.range(it) }
            else -> null
        }

        LunaCard {
            Text(
                tr("Transmettre ou mettre à jour mes estimations (sans serveur)", "Share or update my estimates (serverless)", pl = "Przekaż lub zaktualizuj moje prognozy (bez serwera)", uk = "Передати або оновити мої прогнози (без сервера)", es = "Enviar o actualizar mis estimaciones (sin servidor)", de = "Meine Schätzungen übermitteln oder aktualisieren (ohne Server)"),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                tr(
                    "Ce même QR Code (ou code SMS) sert la première fois, puis pour mettre à jour le calendrier de votre partenaire au cycle suivant. Les cycles déjà connus sont fusionnés sans doublon. Vos notes personnelles ne sont jamais incluses.",
                    "This same QR Code (or SMS code) works the first time, then to update your partner's calendar next cycle. Already-known cycles are merged without duplicates. Your personal notes are never included.",
                    pl = "Ten sam kod QR (albo kod SMS) służy zarówno przy pierwszym połączeniu, jak i do aktualizacji kalendarza partnera w kolejnym cyklu. Znane cykle są łączone bez duplikatów. Twoje osobiste notatki nigdy nie są dołączane.",
                    uk = "Цей самий QR-код (або SMS-код) підходить як для першого разу, так і для оновлення календаря партнера в наступному циклі. Відомі цикли об\'єднуються без дублікатів. Ваші особисті нотатки ніколи не передаються.",
                    es = "Este mismo código QR (o código SMS) sirve tanto la primera vez como para actualizar el calendario de tu pareja en el siguiente ciclo. Los ciclos ya conocidos se combinan sin duplicados. Tus notas personales nunca se incluyen.",
                    de = "Derselbe QR-Code (oder SMS-Code) funktioniert sowohl beim ersten Mal als auch zur Aktualisierung des Kalenders deines Partners im nächsten Zyklus. Bekannte Zyklen werden ohne Duplikate zusammengeführt. Deine persönlichen Notizen werden niemals übertragen.",
                ),
                style = MaterialTheme.typography.bodySmall,
            )
            OutlinedTextField(
                value = state.settings.myShareName,
                onValueChange = { name -> actions.updateSettings { it.copy(myShareName = name.take(30)) } },
                label = { Text(tr("Mon prénom (affiché chez mon ou ma partenaire)", "My first name (shown to my partner)", pl = "Moje imię (wyświetlane u partnera lub partnerki)", uk = "Моє ім'я (відображається у мого партнера чи партнерки)", es = "Mi nombre (se muestra a mi pareja)", de = "Mein Vorname (wird meiner Partnerin oder meinem Partner angezeigt)")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            if (sharesPause) {
                Muted(
                    tr(
                        "Vos prévisions sont en pause : votre partenaire verra « Prévisions en pause », sans date et sans raison.",
                        "Your forecasts are paused: your partner will see \"Forecasts paused\", with no date and no reason.",
                        pl = "Twoje prognozy są wstrzymane: partner lub partnerka zobaczy „Prognozy wstrzymane”, bez dat i bez powodu.",
                        uk = "Ваші прогнози призупинено: партнер чи партнерка побачить «Прогнози призупинено», без дат і без причини.",
                        es = "Tus previsiones están en pausa: tu pareja verá «Previsiones en pausa», sin fechas y sin motivo.",
                        de = "Deine Vorhersagen sind pausiert: Dein Partner oder deine Partnerin sieht „Vorhersagen pausiert“, ohne Datum und ohne Grund.",
                    ),
                )
                // Après une grossesse : un code « grossesse » envoyé plus tôt reste affiché chez le ou la partenaire
                // jusqu'au prochain code. On le dit une fois, sans rien supposer de l'issue ni pousser à partager.
                if (pregnancyLmp == null && settings.postpartumSince != null) {
                    Muted(
                        tr(
                            "Si votre partenaire voyait votre grossesse, un nouveau code la remplace par « Prévisions en pause », sans rien expliquer.",
                            "If your partner could see your pregnancy, a new code replaces it with \"Forecasts paused\", without explaining anything.",
                            pl = "Jeśli partner lub partnerka widzi Twoją ciążę, nowy kod zastąpi ją informacją „Prognozy wstrzymane”, bez żadnych wyjaśnień.",
                            uk = "Якщо партнер чи партнерка бачить вашу вагітність, новий код замінить її на «Прогнози призупинено» без жодних пояснень.",
                            es = "Si tu pareja veía tu embarazo, un nuevo código lo sustituye por «Previsiones en pausa», sin explicar nada.",
                            de = "Wenn dein Partner oder deine Partnerin deine Schwangerschaft sehen konnte, ersetzt ein neuer Code sie durch „Vorhersagen pausiert“, ohne etwas zu erklären.",
                        ),
                    )
                }
            }
            if (pregnancyLmp != null && dueDate != null) {
                val pregnancyLabel = tr("Indiquer ma grossesse", "Share my pregnancy", pl = "Poinformować o mojej ciąży", uk = "Повідомити про мою вагітність", es = "Indicar mi embarazo", de = "Meine Schwangerschaft angeben")
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(pregnancyLabel, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Switch(
                        checked = includePregnancy,
                        onCheckedChange = { includePregnancy = it },
                        modifier = Modifier.semantics { contentDescription = pregnancyLabel },
                    )
                }
                Muted(
                    tr(
                        "Information sensible, jamais transmise sans votre choix. Activée, elle indique seulement que la grossesse est en cours, avec le terme estimé vers le ${Format.dayMonthYear(dueDate)}.",
                        "Sensitive information, never sent without your choice. When on, it only says that a pregnancy is in progress and the estimated due date, around ${Format.dayMonthYear(dueDate)}.",
                        pl = "Informacja wrażliwa, nigdy niewysyłana bez Twojego wyboru. Po włączeniu pokazuje tylko, że ciąża trwa, i szacowany termin, około ${Format.dayMonthYear(dueDate)}.",
                        uk = "Чутлива інформація, яка ніколи не передається без вашого вибору. Якщо ввімкнено, вказується лише, що триває вагітність, і орієнтовний термін, близько ${Format.dayMonthYear(dueDate)}.",
                        es = "Información sensible, nunca enviada sin tu elección. Activada, solo indica que el embarazo está en curso y la fecha estimada del parto, hacia el ${Format.dayMonthYear(dueDate)}.",
                        de = "Sensible Information, die nie ohne deine Entscheidung übermittelt wird. Eingeschaltet zeigt sie nur, dass eine Schwangerschaft läuft, und den errechneten Termin um den ${Format.dayMonthYear(dueDate)}.",
                    ),
                )
            }
            if (known != null && !sharesPause) {
                val rangeLabel = tr("Seulement la prochaine plage", "Only the next range", pl = "Tylko najbliższy przedział", uk = "Лише наступний проміжок", es = "Solo el próximo rango", de = "Nur der nächste Zeitraum")
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(rangeLabel, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Switch(
                        checked = rangeOnly,
                        onCheckedChange = { rangeOnly = it },
                        modifier = Modifier.semantics { contentDescription = rangeLabel },
                    )
                }
                Muted(
                    tr(
                        "Le code ne contient alors aucune règle passée. Il garde seulement la plage estimée des prochaines règles et la durée habituelle de votre cycle. Sans fenêtre fertile ni phase détaillée.",
                        "The code then holds no past period. It only has the estimated range of your next period and your usual cycle length. No fertile window or detailed phase.",
                        pl = "Kod nie zawiera wtedy żadnych minionych miesiączek. Zawiera tylko szacowany przedział następnej miesiączki i zwykłą długość cyklu. Bez dni płodnych i szczegółowej fazy.",
                        uk = "Тоді код не містить жодних минулих місячних. У ньому лише орієнтовний проміжок наступних місячних і звичну тривалість циклу. Без фертильного вікна та докладної фази.",
                        es = "El código no contiene entonces ninguna regla pasada. Solo lleva el rango estimado de la próxima regla y la duración habitual de tu ciclo. Sin ventana fértil ni fase detallada.",
                        de = "Der Code enthält dann keine vergangene Periode. Er enthält nur den geschätzten Zeitraum der nächsten Periode und die übliche Zykluslänge. Ohne fruchtbares Fenster und ohne detaillierte Phase.",
                    ),
                )
            }
            if (mode == PartnerMode.CYCLE && canShareFertility) Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val label = tr("Inclure la fenêtre fertile estimée", "Include estimated fertile window", pl = "Dołącz szacowane dni płodne", uk = "Додати орієнтовне фертильне вікно", es = "Incluir la ventana fértil estimada", de = "Geschätztes fruchtbares Fenster einbeziehen")
                Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Switch(
                    checked = includeFertility,
                    onCheckedChange = { includeFertility = it },
                    modifier = Modifier.semantics { contentDescription = label },
                )
            }
            if (painTendency != null && (mode == PartnerMode.CYCLE || mode == PartnerMode.RANGE_ONLY)) {
                val painLabel = tr("Inclure ma tendance de douleur", "Include my pain tendency", pl = "Dołącz moją tendencję do bólu", uk = "Додати мою тенденцію до болю", es = "Incluir mi tendencia de dolor", de = "Meine Schmerztendenz einbeziehen")
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(painLabel, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Switch(
                        checked = includePain,
                        onCheckedChange = { includePain = it },
                        modifier = Modifier.semantics { contentDescription = painLabel },
                    )
                }
                // La phrase exacte que verra la personne qui reçoit le code, jamais une date.
                Muted(painTendency.toPartnerPain().ownSentence())
            }
            LunaButton(
                if (showQr) tr("Masquer mon QR Code", "Hide my QR Code", pl = "Ukryj mój kod QR", uk = "Сховати мій QR-код", es = "Ocultar mi código QR", de = "Meinen QR-Code ausblenden") else tr("Afficher mon QR Code (partage ou mise à jour)", "Show my QR Code (share or update)", pl = "Pokaż mój kod QR (udostępnianie lub aktualizacja)", uk = "Показати мій QR-код (передача або оновлення)", es = "Mostrar mi código QR (compartir o actualizar)", de = "Meinen QR-Code anzeigen (Teilen oder Aktualisieren)"),
                onClick = { showQr = !showQr },
                style = LunaButtonStyle.Outlined,
            )
            if (showQr) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    QrCodeBox(content = encoded)
                }
                Muted(
                    tr(
                        "Sur le téléphone de votre partenaire, appuyez sur « Mettre à jour (QR / SMS) » sur l'accueil. Vous pouvez aussi ouvrir Partager > Scanner un QR Code.",
                        "On your partner's phone: tap 'Update (QR / SMS)' on the home screen, or open Share > Scan a QR Code.",
                        pl = "Na telefonie partnera: naciśnij „Aktualizuj (QR / SMS)” na ekranie głównym lub otwórz Udostępnij > Zeskanuj kod QR.",
                        uk = "На телефоні партнера: натисніть «Оновити (QR / SMS)» на головному екрані або відкрийте Поділитися > Сканувати QR-код.",
                        es = "En el teléfono de tu pareja: pulsa en «Actualizar (QR / SMS)» en la pantalla de inicio, o abre Compartir > Escanear código QR.",
                        de = "Auf dem Smartphone deines Partners: Tippe auf der Startseite auf „Aktualisieren (QR / SMS)“ oder öffne Teilen > QR-Code scannen.",
                    ),
                )
                Muted(
                    tr(
                        "Votre partenaire verra la date de ce partage.",
                        "Your partner will see the date of this share.",
                        pl = "Partner lub partnerka zobaczy datę tego udostępnienia.",
                        uk = "Партнер чи партнерка побачить дату цього надсилання.",
                        es = "Tu pareja verá la fecha de este envío.",
                        de = "Dein Partner oder deine Partnerin sieht das Datum dieser Freigabe.",
                    ),
                )
                if (mode != PartnerMode.CYCLE) {
                    Muted(
                        tr(
                            "Votre partenaire doit avoir une version récente de Lunaison.",
                            "Your partner must have a recent version of Lunaison.",
                            pl = "Partner lub partnerka musi mieć aktualną wersję Lunaison.",
                            uk = "Партнер чи партнерка має мати свіжу версію Lunaison.",
                            es = "Tu pareja debe tener una versión reciente de Lunaison.",
                            de = "Dein Partner oder deine Partnerin braucht eine aktuelle Version von Lunaison.",
                        ),
                    )
                }
            }
            val shareBody = remember(summary, encoded) {
                // « (résumé) » quand il y en a un, sinon un simple point : rien sur la pause ou la grossesse dans le texte.
                val lead = summary?.let { " ($it)" } ?: "."
                tr(
                    fr = "Voici mon suivi Lunaison$lead Pour afficher ou mettre à jour mes estimations sur ton téléphone, colle ce message dans Lunaison (Accueil > Mettre à jour ou Partager > Scanner) : $encoded",
                    en = "Here is my Lunaison update$lead To view or update my estimates on your phone, paste this message in Lunaison (Home > Update or Share > Scan): $encoded",
                    pl = "Oto mój status w Lunaison$lead Aby wyświetlić lub zaktualizować moje prognozy na Twoim telefonie, wklej tę wiadomość w Lunaison (Dzisiaj > Aktualizuj lub Udostępnij > Skanuj): $encoded",
                    uk = "Ось мій стан у Lunaison$lead Щоб побачити або оновити мої прогнози на твоєму телефоні, встав це повідомлення в Lunaison (Сьогодні > Оновити або Поділитися > Сканувати): $encoded",
                    es = "Aquí está mi seguimiento de Lunaison$lead Para ver o actualizar mis estimaciones en tu teléfono, pega este mensaje en Lunaison (Hoy > Actualizar o Compartir > Escanear): $encoded",
                    de = "Hier ist mein Lunaison-Stand$lead Um meine Schätzungen auf deinem Telefon anzuzeigen oder zu aktualisieren, füge diese Nachricht in Lunaison ein (Heute > Aktualisieren oder Teilen > Scannen): $encoded",
                )
            }
            if (partner != null) {
                LunaButton(
                    tr("Envoyer le code via ${partner.channel.label}", "Send code via ${partner.channel.label}", pl = "Wyślij kod przez ${partner.channel.label}", uk = "Надіслати код через ${partner.channel.label}", es = "Enviar el código por ${partner.channel.label}", de = "Code über ${partner.channel.label} senden"),
                    onClick = { ShareLauncher.send(context, partner, shareBody) },
                    style = LunaButtonStyle.Outlined,
                    icon = Icons.AutoMirrored.Filled.Send,
                )
            }
            LunaButton(
                if (partner != null) tr("Partager autrement (SMS, messagerie…)", "Share another way (SMS, messaging…)", pl = "Udostępnij inaczej (SMS, komunikator…)", uk = "Поділитися іншим способом (SMS, месенджер…)", es = "Compartir de otra forma (SMS, mensajería…)", de = "Anders teilen (SMS, Messenger…)")
                else tr("Partager le code (SMS, messagerie…)", "Share code (SMS, messaging…)", pl = "Udostępnij kod (SMS, komunikator…)", uk = "Поділитися кодом (SMS, месенджер…)", es = "Compartir el código (SMS, mensajería…)", de = "Code teilen (SMS, Messenger…)"),
                onClick = { ShareLauncher.shareAny(context, shareBody) },
                style = if (partner != null) LunaButtonStyle.Quiet else LunaButtonStyle.Outlined,
                icon = Icons.AutoMirrored.Filled.Send,
            )
        }
    }

    val followed = state.settings.followedPartner
    // Le cycle recalculé est absent en plage seule, pause ou grossesse : la carte a alors son propre affichage.
    val followedEntry = state.followedPartnerCycles.firstOrNull()
    if (followed != null && followedEntry != null) {
        PartnerSnapshotCard(
            snapshot = followed,
            cycle = followedEntry.second,
            today = state.today,
            onRescan = { showScanner = true },
            onRemove = { actions.updateSettings { s -> s.copy(followedPartners = s.followedPartners.drop(1)) } },
            showFertilityWindow = state.settings.isAdult,
            onArticle = onArticle,
        )
    } else {
        LunaCard {
            Text(
                tr("Suivre le cycle d'un ou d'une partenaire", "Follow a partner's cycle", pl = "Śledź cykl partnera lub partnerki", uk = "Стежити за циклом партнера чи партнерки", es = "Seguir el ciclo de tu pareja", de = "Den Zyklus einer Partnerin oder eines Partners begleiten"),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                tr(
                    "Scannez le QR Code affiché sur le téléphone de votre partenaire, ou collez le SMS reçu. Vous verrez ses estimations et les conseils de soutien.",
                    "Scan the QR Code shown on your partner's phone or paste the SMS received to view their estimates and support tips.",
                    pl = "Zeskanuj kod QR na telefonie partnera lub wklej otrzymany SMS, aby wyświetlić prognozy i wskazówki wsparcia.",
                    uk = "Відскануйте QR-код на телефоні партнера або вставте отримане SMS, щоб переглядати оцінки та поради щодо підтримки.",
                    es = "Escanea el código QR del teléfono de tu pareja o pega el SMS recibido para ver sus previsiones y consejos de apoyo.",
                    de = "Scanne den QR-Code auf dem Gerät deines Partners oder füge die empfangene SMS ein, um Vorhersagen und Tipps anzuzeigen.",
                ),
                style = MaterialTheme.typography.bodySmall,
            )
            LunaButton(
                tr(
                    "Scanner un QR Code (ou SMS)",
                    "Scan a QR Code (or SMS)",
                    pl = "Zeskanuj kod QR (lub SMS)",
                    uk = "Сканувати QR-код (або SMS)",
                    es = "Escanear un código QR (o SMS)",
                    de = "QR-Code scannen (oder SMS)",
                ),
                onClick = { showScanner = true },
                style = LunaButtonStyle.Outlined,
            )
        }
    }

    if (showScanner) {
        QrScannerDialog(
            existingPartner = followed,
            onScanned = { scanned ->
                showScanner = false
                actions.updateSettings { s ->
                    val updated = s.followedPartners.toMutableList()
                    if (updated.isEmpty()) updated.add(scanned) else updated[0] = scanned
                    s.copy(followedPartners = updated)
                }
            },
            onDismiss = { showScanner = false },
        )
    }
}
