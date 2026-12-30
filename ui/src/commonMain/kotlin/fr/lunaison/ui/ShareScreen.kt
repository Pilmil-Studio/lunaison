package fr.lunaison.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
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
    /** Un message écrit, envoyé par la messagerie : la personne qui le reçoit n'a pas besoin de Lunaison. */
    MESSAGE,

    /** Le calendrier, transmis par QR Code ou par un message contenant un code, vers l'appli du ou de la partenaire. */
    CALENDAR,

    /** L'autre sens : recevoir le code d'un ou d'une partenaire pour suivre son cycle. */
    RECEIVE,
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
        // Arrivée depuis le rappel de l'accueil : le calendrier est à mettre à jour, on l'ouvre directement.
        var activeTab by rememberSaveable {
            mutableStateOf(if (partnerUpdateDue(state.settings, state.cycle) != null) ShareTab.CALENDAR else ShareTab.MESSAGE)
        }
        ChoiceChips(
            options = ShareTab.entries,
            label = { tab ->
                when (tab) {
                    ShareTab.MESSAGE -> tr("Message", "Message", pl = "Wiadomość", uk = "Повідомлення", es = "Mensaje", de = "Nachricht")
                    ShareTab.CALENDAR -> tr("Mon calendrier", "My calendar", pl = "Mój kalendarz", uk = "Мій календар", es = "Mi calendario", de = "Mein Kalender")
                    ShareTab.RECEIVE -> tr("Recevoir", "Receive", pl = "Odbierz", uk = "Отримати", es = "Recibir", de = "Empfangen")
                }
            },
            isSelected = { it == activeTab },
            onToggle = { activeTab = it },
            // Sans coche, les trois onglets tiennent sur une ligne ; l'onglet choisi reste mis en évidence.
            showCheckmark = false,
        )

        when (activeTab) {
            ShareTab.MESSAGE -> {
                val context = rememberPlatformContext()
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

                DisclosureSection(
                    eyebrow = tr6("BESOIN DU JOUR", "TODAY'S NEED", "POTRZEBA DNIA", "ПОТРЕБА ДНЯ", "NECESIDAD DE HOY", "BEDARF HEUTE"),
                    title = tr6(
                        "Ce qui m'aide aujourd'hui",
                        "What helps me today",
                        "Co mi dziś pomoże",
                        "Що мені сьогодні допоможе",
                        "Qué me ayuda hoy",
                        "Was mir heute hilft",
                    ),
                    summary = tr6(
                        "Préparer un message de besoin concret sans données de cycle.",
                        "Prepare a concrete need message with no cycle data.",
                        "Przygotuj wiadomość o potrzebie bez danych o cyklu.",
                        "Підготувати повідомлення про потребу без даних циклу.",
                        "Preparar un mensaje de necesidad sin datos del ciclo.",
                        "Eine Bedarfsnachricht ohne Zyklusdaten vorbereiten.",
                    ),
                    initiallyExpanded = false,
                ) {
                    PartnerNeedSection(
                        partner = partner,
                        showHeader = false,
                        onSendText = { msg ->
                            if (partner != null) ShareLauncher.send(context, partner, msg)
                            else ShareLauncher.shareAny(context, msg)
                        },
                    )
                }

                val knownCycle = state.predictedKnown
                if (knownCycle != null) {
                    val guide = remember(knownCycle.phase) { ShareMessages.partnerGuide(knownCycle.phase) }
                    var showGuide by rememberSaveable { mutableStateOf(false) }
                    LunaCard {
                        Row(
                            modifier = Modifier.expandableHeader(expanded = showGuide) { showGuide = !showGuide },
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
                                if (guide.avoidTips.isNotEmpty()) {
                                    Text(
                                        tr6("À éviter :", "What to avoid:", "Czego unikać:", "Чого уникати:", "Qué evitar:", "Was vermeiden:"),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    guide.avoidTips.forEach { Bullet(it) }
                                }
                            }
                        }
                    }
                }
            }
            ShareTab.CALENDAR -> CalendarShareSection(state = state, actions = actions, partner = partner)
            ShareTab.RECEIVE -> ReceiveCodeSection(state = state, actions = actions, onArticle = onArticle)
        }

        if (activeTab != ShareTab.RECEIVE) {
            var showPrivacy by rememberSaveable { mutableStateOf(false) }
            LunaCard {
                Row(
                    modifier = Modifier.expandableHeader(expanded = showPrivacy) { showPrivacy = !showPrivacy },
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
                        if (activeTab == ShareTab.MESSAGE) {
                            Bullet(tr("Seulement le message que vous voyez, quand vous l'envoyez.", "Only the message you see, when you send it.", pl = "Tylko wiadomość, którą widzisz, w chwili jej wysłania.", uk = "Лише повідомлення, яке ви бачите, у момент надсилання.", es = "Solo el mensaje que ves, cuando lo envías.", de = "Nur die Nachricht, die du siehst, wenn du sie sendest."))
                            Bullet(tr("Rien n'est envoyé automatiquement, et Lunaison ne garde aucune trace de l'envoi.", "Nothing is sent automatically, and Lunaison keeps no record of what you send.", pl = "Nic nie jest wysyłane automatycznie, a Lunaison nie zachowuje żadnego śladu wysyłki.", uk = "Нічого не надсилається автоматично, а Lunaison не зберігає жодного сліду надсилання.", es = "No se envía nada automáticamente y Lunaison no guarda ningún registro del envío.", de = "Nichts wird automatisch gesendet, und Lunaison speichert keinerlei Spur des Versands."))
                            Bullet(tr("Le message reste dans l'historique de votre messagerie, comme tout autre message.", "The message stays in your messaging history, like any other message.", pl = "Wiadomość pozostaje w historii Twojego komunikatora, jak każda inna wiadomość.", uk = "Повідомлення залишається в історії вашого месенджера, як і будь-яке інше.", es = "El mensaje queda en el historial de tu mensajería, como cualquier otro mensaje.", de = "Die Nachricht bleibt im Verlauf deines Messengers erhalten, wie jede andere Nachricht."))
                        } else {
                            Bullet(tr("Seulement ce que vous choisissez ci-dessus, quand vous montrez ou envoyez le code.", "Only what you choose above, when you show or send the code.", pl = "Tylko to, co wybierzesz powyżej, gdy pokażesz lub wyślesz kod.", uk = "Лише те, що ви вибрали вище, коли показуєте або надсилаєте код.", es = "Solo lo que eliges arriba, cuando muestras o envías el código.", de = "Nur das, was du oben auswählst, wenn du den Code zeigst oder sendest."))
                            Bullet(tr("Rien ne passe par Internet : le code va de votre téléphone à celui de votre partenaire. Vos notes ne sont jamais incluses.", "Nothing goes through the Internet: the code goes from your phone to your partner's. Your notes are never included.", pl = "Nic nie przechodzi przez internet: kod trafia z Twojego telefonu do telefonu partnera lub partnerki. Twoje notatki nigdy nie są dołączane.", uk = "Ніщо не проходить через інтернет: код переходить з вашого телефона на телефон партнера чи партнерки. Ваші нотатки ніколи не передаються.", es = "Nada pasa por Internet: el código va de tu teléfono al de tu pareja. Tus notas nunca se incluyen.", de = "Nichts läuft über das Internet: Der Code geht von deinem Telefon zu dem deines Partners oder deiner Partnerin. Deine Notizen werden nie übertragen."))
                            Bullet(tr6("Votre vie intime, vos symptômes détaillés et vos notes personnelles ne sont jamais inclus dans le code.", "Your intimacy log, detailed symptoms and personal notes are never included in the code.", "Twoje życie intymne, szczegółowe objawy i notatki osobiste nigdy nie są dołączane do kodu.", "Ваше інтимне життя, детальні симптоми та особисті нотатки ніколи не включаються в код.", "Tu vida íntima, tus síntomas detallados y tus notas personales nunca se incluyen en el código.", "Deine Intimität, detaillierte Symptome und persönliche Notizen sind nie im Code enthalten."))
                            Bullet(tr("Votre partenaire voit la date du code.", "Your partner sees the date of the code.", pl = "Partner lub partnerka widzi datę kodu.", uk = "Партнер чи партнерка бачить дату коду.", es = "Tu pareja ve la fecha del código.", de = "Dein Partner oder deine Partnerin sieht das Datum des Codes."))
                            Bullet(tr("Un code donné ne peut pas être repris : il cesse simplement d'être à jour.", "A code you gave cannot be taken back: it simply stops being up to date.", pl = "Przekazanego kodu nie można cofnąć: po prostu przestaje być aktualny.", uk = "Переданий код не можна забрати назад: він просто перестає бути актуальним.", es = "Un código entregado no se puede retirar: simplemente deja de estar al día.", de = "Ein weitergegebener Code lässt sich nicht zurücknehmen: Er ist einfach nicht mehr aktuell."))
                        }
                    }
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
    LaunchedEffect(suggestions) {
        if (kind !in suggestions) kind = suggestions.first()
    }
    var text by rememberSaveable(kind, state.predictedCycle) { mutableStateOf(ShareMessages.text(kind, state.predictedCycle)) }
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
        onToggle = {
            kind = it
            includePain = false
        },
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
            Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(value = includePain, role = Role.Checkbox, onValueChange = { includePain = it }),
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

/** Ce que transmet le code quand le cycle est suivi : tout le calendrier, ou seulement la prochaine plage. */
private enum class CalendarScope { FULL, NEXT_ONLY }

/**
 * « Partager mon calendrier » : un seul choix principal, les options repliées, puis montrer ou envoyer le code.
 * Chaque code montré ou envoyé devient la date des informations du ou de la partenaire ([markPartnerShared]).
 */
@Composable
private fun CalendarShareSection(
    state: AppState,
    actions: Actions,
    partner: Partner?,
) {
    val context = rememberPlatformContext()
    val known = state.cycle as? CycleState.Known
    // La pause couvre aussi la grossesse et le post-partum : sans choix explicite, l'état transmis est « en pause ».
    val settings = state.settings
    val pregnancyLmp = settings.pregnancyLmpDate?.takeIf { settings.pregnancyMode }
    val sharesPause = settings.pausePredictions || pregnancyLmp != null
    var showOptions by rememberSaveable { mutableStateOf(false) }
    var includeFertility by rememberSaveable { mutableStateOf(false) }
    // Désactivé par défaut et jamais enregistré : la tendance de douleur n'est partagée que sur choix explicite.
    var includePain by rememberSaveable { mutableStateOf(false) }
    // Par défaut, partager la plage prévue sans historique ni signes de fertilité.
    var scope by rememberSaveable { mutableStateOf(CalendarScope.NEXT_ONLY) }
    var includePregnancy by rememberSaveable { mutableStateOf(false) }
    val markShared = { actions.updateSettings { it.markPartnerShared(state.today) } }

    SectionTitle(tr("Partager mon calendrier", "Share my calendar", pl = "Udostępnij mój kalendarz", uk = "Поділитися календарем", es = "Compartir mi calendario", de = "Meinen Kalender teilen"))

    val due = partnerUpdateDue(settings, state.cycle)
    val sharedOn = settings.partnerSharedOn
    if (due != null) {
        LunaCard(container = MaterialTheme.colorScheme.secondaryContainer) {
            Text(
                partnerSeesDatesOf(due) + " " + tr(
                    "Montrez ou envoyez un nouveau code pour les mettre à jour.",
                    "Show or send a new code to update them.",
                    pl = "Pokaż lub wyślij nowy kod, aby je zaktualizować.",
                    uk = "Покажіть або надішліть новий код, щоб їх оновити.",
                    es = "Muestra o envía un nuevo código para actualizarlas.",
                    de = "Zeig oder sende einen neuen Code, um sie zu aktualisieren.",
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    } else if (sharedOn != null) {
        val day = Format.dayMonth(sharedOn)
        Muted(tr("Dernier code donné le $day.", "Last code given on $day.", pl = "Ostatni kod przekazany $day.", uk = "Останній код передано $day.", es = "Último código entregado el $day.", de = "Letzter Code weitergegeben am $day."))
    }

    if (known == null && !sharesPause) {
        Muted(
            tr(
                "Notez vos premières règles : vous pourrez ensuite partager votre calendrier.",
                "Log your first period: you can then share your calendar.",
                pl = "Zanotuj pierwszą miesiączkę: potem będzie można udostępnić kalendarz.",
                uk = "Запишіть перші місячні: після цього можна буде поділитися календарем.",
                es = "Anota tu primera regla: después podrás compartir tu calendario.",
                de = "Trag deine erste Periode ein: Danach kannst du deinen Kalender teilen.",
            ),
        )
        return
    }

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
        scope == CalendarScope.NEXT_ONLY -> PartnerMode.RANGE_ONLY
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
            tr(
                "Votre partenaire voit vos dates dans son appli Lunaison. Pour les mettre à jour, redonnez-lui un code à chaque cycle.",
                "Your partner sees your dates in their Lunaison app. To update them, give them a new code each cycle.",
                pl = "Partner lub partnerka widzi Twoje daty w swojej aplikacji Lunaison. Aby je zaktualizować, przekaż nowy kod w każdym cyklu.",
                uk = "Партнер чи партнерка бачить ваші дати у своєму застосунку Lunaison. Щоб їх оновити, передавайте новий код у кожному циклі.",
                es = "Tu pareja ve tus fechas en su app Lunaison. Para actualizarlas, dale un nuevo código en cada ciclo.",
                de = "Dein Partner oder deine Partnerin sieht deine Daten in der eigenen Lunaison-App. Um sie zu aktualisieren, gib in jedem Zyklus einen neuen Code weiter.",
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
        var shareName by rememberSaveable { mutableStateOf(state.settings.myShareName) }
        var lastSentShareName by remember { mutableStateOf(state.settings.myShareName) }
        LaunchedEffect(state.settings.myShareName) {
            if (state.settings.myShareName != lastSentShareName) {
                shareName = state.settings.myShareName
                lastSentShareName = state.settings.myShareName
            }
        }
        OutlinedTextField(
            value = shareName,
            onValueChange = { name ->
                val trimmed = name.take(30)
                shareName = trimmed
                lastSentShareName = trimmed
                actions.updateSettings { it.copy(myShareName = trimmed) }
            },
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
            SwitchRow(pregnancyLabel, includePregnancy, onChange = { includePregnancy = it })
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
            Text(
                tr("Que voit votre partenaire ?", "What does your partner see?", pl = "Co widzi partner lub partnerka?", uk = "Що бачить партнер чи партнерка?", es = "¿Qué ve tu pareja?", de = "Was sieht dein Partner oder deine Partnerin?"),
                style = MaterialTheme.typography.labelLarge,
            )
            ChoiceChips(
                options = CalendarScope.entries,
                label = { option ->
                    when (option) {
                        CalendarScope.FULL -> tr("Tout mon calendrier", "My whole calendar", pl = "Cały mój kalendarz", uk = "Весь мій календар", es = "Todo mi calendario", de = "Meinen ganzen Kalender")
                        CalendarScope.NEXT_ONLY -> tr("Seulement la date des prochaines règles", "Only the date of my next period", pl = "Tylko datę następnej miesiączki", uk = "Лише дату наступних місячних", es = "Solo la fecha de la próxima regla", de = "Nur das Datum der nächsten Periode")
                    }
                },
                isSelected = { it == scope },
                onToggle = { scope = it },
            )
            Muted(
                when (scope) {
                    CalendarScope.FULL -> tr(
                        "Vos dates de règles des derniers cycles : son appli calcule les prochaines et vous propose des conseils de soutien.",
                        "Your period dates from recent cycles: their app works out the next ones and suggests ways to support you.",
                        pl = "Daty Twoich miesiączek z ostatnich cykli: aplikacja wyliczy kolejne i podpowie, jak Cię wspierać.",
                        uk = "Дати ваших місячних за останні цикли: застосунок обчислить наступні й підкаже, як вас підтримати.",
                        es = "Las fechas de tus reglas de los últimos ciclos: su app calcula las próximas y sugiere cómo apoyarte.",
                        de = "Deine Periodendaten der letzten Zyklen: Die App berechnet die nächsten und schlägt vor, wie man dich unterstützen kann.",
                    )
                    CalendarScope.NEXT_ONLY -> tr(
                        "Aucune règle passée : seulement la période où vos prochaines règles sont attendues, sans phase ni fenêtre fertile.",
                        "No past period: only the time when your next period is expected, with no phase or fertile window.",
                        pl = "Bez minionych miesiączek: tylko okres, w którym spodziewana jest następna miesiączka, bez fazy i dni płodnych.",
                        uk = "Без минулих місячних: лише проміжок, коли очікуються наступні місячні, без фази та фертильного вікна.",
                        es = "Ninguna regla pasada: solo el periodo en que se espera tu próxima regla, sin fase ni ventana fértil.",
                        de = "Keine vergangene Periode: nur der Zeitraum, in dem deine nächste Periode erwartet wird, ohne Phase und ohne fruchtbares Fenster.",
                    )
                },
            )
        }
        val fertilityOption = mode == PartnerMode.CYCLE && canShareFertility
        val painOption = painTendency != null && (mode == PartnerMode.CYCLE || mode == PartnerMode.RANGE_ONLY)
        if (fertilityOption || painOption) {
            Row(
                modifier = Modifier.expandableHeader(expanded = showOptions) { showOptions = !showOptions },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(tr("Options", "Options", pl = "Opcje", uk = "Параметри", es = "Opciones", de = "Optionen"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                Icon(imageVector = if (showOptions) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, contentDescription = null)
            }
            AnimatedVisibility(visible = showOptions) {
                androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (fertilityOption) {
                        SwitchRow(
                            tr("Ajouter la fenêtre fertile estimée", "Add the estimated fertile window", pl = "Dodaj szacowane dni płodne", uk = "Додати орієнтовне фертильне вікно", es = "Añadir la ventana fértil estimada", de = "Geschätztes fruchtbares Fenster hinzufügen"),
                            includeFertility,
                            onChange = { includeFertility = it },
                        )
                    }
                    if (painOption && painTendency != null) {
                        SwitchRow(
                            tr("Ajouter ma tendance de douleur", "Add my pain tendency", pl = "Dodaj moją tendencję do bólu", uk = "Додати мою тенденцію до болю", es = "Añadir mi tendencia de dolor", de = "Meine Schmerztendenz hinzufügen"),
                            includePain,
                            onChange = { includePain = it },
                        )
                        // La phrase exacte que verra la personne qui reçoit le code, jamais une date.
                        Muted(painTendency.toPartnerPain().ownSentence())
                    }
                }
            }
        }

        val preview = remember(encoded, state.today) { PartnerSnapshot.decode(encoded, today = state.today) }
        if (preview == null) {
            Muted(tr6(
                "Ce code ne peut pas être relu. Vérifiez le prénom, les dates et les options.",
                "This code cannot be read. Check the name, dates and options.",
                "Nie można odczytać kodu. Sprawdź imię, daty i opcje.",
                "Не вдалося прочитати код. Перевірте ім’я, дати й параметри.",
                "No se puede leer el código. Revisa el nombre, las fechas y las opciones.",
                "Code nicht lesbar. Prüfe Name, Daten und Optionen.",
            ))
            return@LunaCard
        }
        // Une modification du contenu ferme immédiatement le QR affiché.
        var showQr by key(encoded) { rememberSaveable { mutableStateOf(false) } }
        CalendarPreview(preview)
        LunaButton(
            if (showQr) {
                tr("Masquer le QR Code", "Hide the QR Code", pl = "Ukryj kod QR", uk = "Сховати QR-код", es = "Ocultar el código QR", de = "QR-Code ausblenden")
            } else {
                tr("Montrer le QR Code", "Show the QR Code", pl = "Pokaż kod QR", uk = "Показати QR-код", es = "Mostrar el código QR", de = "QR-Code zeigen")
            },
            onClick = {
                showQr = !showQr
                if (showQr) markShared()
            },
            style = LunaButtonStyle.Primary,
        )
        if (showQr) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                QrCodeBox(content = encoded)
            }
            val receive = receiveCodeLabel()
            Muted(
                tr(
                    "Sur le téléphone de votre partenaire : Partager > $receive.",
                    "On your partner's phone: Share > $receive.",
                    pl = "Na telefonie partnera lub partnerki: Udostępnij > $receive.",
                    uk = "На телефоні партнера чи партнерки: Поділитися > $receive.",
                    es = "En el teléfono de tu pareja: Compartir > $receive.",
                    de = "Auf dem Telefon deines Partners oder deiner Partnerin: Teilen > $receive.",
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
            val receive = receiveCodeLabel()
            tr(
                fr = "Voici mon calendrier Lunaison$lead Pour le voir ou le mettre à jour sur ton téléphone, copie ce message puis ouvre Lunaison : Partager > $receive. $encoded",
                en = "Here is my Lunaison calendar$lead To view or update it on your phone, copy this message, then open Lunaison: Share > $receive. $encoded",
                pl = "Oto mój kalendarz Lunaison$lead Aby go zobaczyć lub zaktualizować na swoim telefonie, skopiuj tę wiadomość i otwórz Lunaison: Udostępnij > $receive. $encoded",
                uk = "Ось мій календар Lunaison$lead Щоб побачити або оновити його на своєму телефоні, скопіюй це повідомлення й відкрий Lunaison: Поділитися > $receive. $encoded",
                es = "Aquí está mi calendario de Lunaison$lead Para verlo o actualizarlo en tu teléfono, copia este mensaje y abre Lunaison: Compartir > $receive. $encoded",
                de = "Hier ist mein Lunaison-Kalender$lead Um ihn auf deinem Telefon zu sehen oder zu aktualisieren, kopiere diese Nachricht und öffne Lunaison: Teilen > $receive. $encoded",
            )
        }
        if (partner != null) {
            LunaButton(
                tr("Envoyer par ${partner.channel.label}", "Send via ${partner.channel.label}", pl = "Wyślij przez ${partner.channel.label}", uk = "Надіслати через ${partner.channel.label}", es = "Enviar por ${partner.channel.label}", de = "Über ${partner.channel.label} senden"),
                onClick = {
                    ShareLauncher.send(context, partner, shareBody)
                    markShared()
                },
                style = LunaButtonStyle.Outlined,
                icon = Icons.AutoMirrored.Filled.Send,
            )
        }
        LunaButton(
            if (partner != null) {
                tr("Envoyer autrement", "Send another way", pl = "Wyślij inaczej", uk = "Надіслати іншим способом", es = "Enviar de otra forma", de = "Anders senden")
            } else {
                tr("Envoyer par message", "Send by message", pl = "Wyślij wiadomością", uk = "Надіслати повідомленням", es = "Enviar por mensaje", de = "Per Nachricht senden")
            },
            onClick = {
                ShareLauncher.shareAny(context, shareBody)
                markShared()
            },
            style = if (partner != null) LunaButtonStyle.Quiet else LunaButtonStyle.Outlined,
            icon = Icons.AutoMirrored.Filled.Send,
        )
    }
}

/** « Recevoir un code » : suivre le cycle d'un ou d'une partenaire, ou le mettre à jour. */
@Composable
private fun ReceiveCodeSection(
    state: AppState,
    actions: Actions,
    onArticle: (String) -> Unit,
) {
    var showScanner by rememberSaveable { mutableStateOf(false) }
    val followedEntry = state.followedPartnerCycles.firstOrNull()
    val rawIdx = if (followedEntry != null) state.rawPartnerIndex(0) else null
    val followed = rawIdx?.let { state.settings.followedPartners.getOrNull(it) } ?: followedEntry?.first
    if (followed != null && followedEntry != null && rawIdx != null) {
        PartnerSnapshotCard(
            snapshot = followed,
            cycle = followedEntry.second,
            today = state.today,
            onRescan = { showScanner = true },
            onRemove = { actions.updateSettings { s -> s.copy(followedPartners = s.followedPartners.filterIndexed { i, _ -> i != rawIdx }) } },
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
                    "Votre partenaire vous montre un QR Code, ou vous envoie un message avec un code. Scannez le QR Code ou collez le message : vous verrez ses dates et des conseils pour l'accompagner.",
                    "Your partner shows you a QR Code, or sends you a message with a code. Scan the QR Code or paste the message: you will see their dates and tips to support them.",
                    pl = "Partner lub partnerka pokazuje Ci kod QR albo wysyła wiadomość z kodem. Zeskanuj kod QR lub wklej wiadomość: zobaczysz daty i wskazówki, jak wspierać.",
                    uk = "Партнер чи партнерка показує вам QR-код або надсилає повідомлення з кодом. Відскануйте QR-код або вставте повідомлення: ви побачите дати й поради, як підтримати.",
                    es = "Tu pareja te muestra un código QR o te envía un mensaje con un código. Escanea el código QR o pega el mensaje: verás sus fechas y consejos para acompañarla.",
                    de = "Dein Partner oder deine Partnerin zeigt dir einen QR-Code oder schickt dir eine Nachricht mit einem Code. Scanne den QR-Code oder füge die Nachricht ein: Du siehst die Daten und Tipps zur Unterstützung.",
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
            LunaButton(
                receiveCodeLabel(),
                onClick = { showScanner = true },
                style = LunaButtonStyle.Primary,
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

@Composable
private fun CalendarPreview(snapshot: PartnerSnapshot) {
    SectionTitle(tr6("Données transmises", "Shared data", "Udostępniane dane", "Передані дані", "Datos compartidos", "Geteilte Daten"))
    Text(snapshot.partnerName + " · " + Format.dayMonthYear(snapshot.sharedAt))
    Text(tr6("Durée habituelle", "Usual cycle length", "Typowa długość cyklu", "Звична тривалість циклу", "Duración habitual del ciclo", "Übliche Zykluslänge") +
        " · " + Format.days(snapshot.usualCycleLength))
    when (snapshot.mode) {
        PartnerMode.CYCLE -> {
            snapshot.periods.forEach { period ->
                Text(Format.dayMonthYear(period.start) + " · " + Format.days(period.length))
            }
            if (snapshot.showFertility) {
                Text(tr6("Fertilité estimée activée", "Fertility estimates enabled", "Szacunki płodności włączone", "Оцінка фертильності увімкнена", "Estimación de fertilidad activada", "Fruchtbarkeitsschätzung aktiviert"))
            }
        }
        PartnerMode.RANGE_ONLY -> Text(listOfNotNull(snapshot.rangeEarliest, snapshot.rangeLatest).joinToString(" – ") { Format.dayMonthYear(it) })
        PartnerMode.PAUSED -> Text(tr6("Prévisions en pause", "Predictions paused", "Prognozy wstrzymane", "Прогнози призупинено", "Previsiones en pausa", "Prognosen pausiert"))
        PartnerMode.PREGNANCY -> snapshot.dueDate?.let { date ->
            Text(tr6("Grossesse", "Pregnancy", "Ciąża", "Вагітність", "Embarazo", "Schwangerschaft") + " · " + Format.dayMonthYear(date))
        }
    }
    snapshot.pain?.let { Text(it.ownSentence()) }
    Muted(tr6(
        "Une copie déjà transmise peut être conservée par la personne qui la reçoit.",
        "The recipient may keep a copy after you share it.",
        "Odbiorca może zachować kopię po udostępnieniu.",
        "Отримувач може зберегти копію після надсилання.",
        "La persona que la reciba puede conservar una copia.",
        "Die empfangende Person kann die Kopie behalten.",
    ))
}

@Composable
private fun Modifier.expandableHeader(expanded: Boolean, onToggle: () -> Unit): Modifier {
    val stateText = if (expanded) {
        tr("Déplié", "Expanded", pl = "Rozwinięte", uk = "Розгорнуто", es = "Desplegado", de = "Aufgeklappt")
    } else {
        tr("Replié", "Collapsed", pl = "Zwinięte", uk = "Згорнуто", es = "Plegado", de = "Zugeklappt")
    }
    val actionText = if (expanded) {
        tr("Replier", "Collapse", pl = "Zwiń", uk = "Згорнути", es = "Plegar", de = "Zuklappen")
    } else {
        tr("Déplier", "Expand", pl = "Rozwiń", uk = "Розгорнути", es = "Desplegar", de = "Aufklappen")
    }
    return this
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .clickable(onClickLabel = actionText, role = Role.Button, onClick = onToggle)
        .semantics(mergeDescendants = true) { stateDescription = stateText }
}
