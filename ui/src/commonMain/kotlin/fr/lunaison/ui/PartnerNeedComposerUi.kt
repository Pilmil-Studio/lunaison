package fr.lunaison.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import fr.lunaison.core.content.PartnerNeed
import fr.lunaison.core.content.ShareMessages
import fr.lunaison.core.data.Partner

/**
 * Compositeur sobre « Ce qui m'aide aujourd'hui » fondé sur les travaux sur le soutien dyadique.
 * Permet de demander un soutien concret sans transmettre aucune date de cycle, symptôme ni note.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PartnerNeedSection(
    partner: Partner?,
    onSendText: (String) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme
    val monoLabel = MaterialTheme.typography.labelSmall.copy(
        fontFamily = FontFamily.Monospace,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.08.em,
        fontWeight = FontWeight.Medium,
    )

    var selectedNames by rememberSaveable { mutableStateOf("") }
    var noUnsolicitedAdvice by rememberSaveable { mutableStateOf(true) }
    val selectedNeeds = selectedNames.split(',')
        .mapNotNull { name -> PartnerNeed.entries.firstOrNull { it.name == name } }
        .toSet()

    val generated = ShareMessages.composeNeedsMessage(selectedNeeds, noUnsolicitedAdvice)
    var messageText by rememberSaveable { mutableStateOf(generated) }
    LaunchedEffect(generated) {
        messageText = generated
    }

    val selectedText = tr6("Sélectionné", "Selected", "Zaznaczone", "Вибрано", "Seleccionado", "Ausgewählt")
    val notSelectedText = tr6("Non sélectionné", "Not selected", "Niezaznaczone", "Не вибрано", "No seleccionado", "Nicht ausgewählt")

    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                tr6("BESOIN DU JOUR", "TODAY'S NEED", "POTRZEBA DNIA", "ПОТРЕБА ДНЯ", "NECESIDAD DE HOY", "BEDARF HEUTE"),
                style = monoLabel,
                color = colors.onSurfaceVariant,
            )
            Text(
                tr6(
                    "Ce qui m'aide aujourd'hui",
                    "What helps me today",
                    "Co mi dziś pomoże",
                    "Що мені сьогодні допоможе",
                    "Qué me ayuda hoy",
                    "Was mir heute hilft",
                ),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onSurface,
                modifier = Modifier.semantics { heading() },
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PartnerNeed.entries.forEach { need ->
                    val isSelected = need in selectedNeeds
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (isSelected) colors.primary else colors.surface,
                        contentColor = if (isSelected) colors.onPrimary else colors.onSurface,
                        shadowElevation = 0.dp,
                        tonalElevation = 0.dp,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) colors.primary else colors.outlineVariant,
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .toggleable(
                                value = isSelected,
                                role = Role.Checkbox,
                                onValueChange = { checked ->
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val updated = if (checked) selectedNeeds + need else selectedNeeds - need
                                    selectedNames = updated.joinToString(",") { it.name }
                                },
                            )
                            .semantics {
                                stateDescription = if (isSelected) selectedText else notSelectedText
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(need.label, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            if (PartnerNeed.LISTEN_NO_FIX !in selectedNeeds) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .toggleable(
                            value = noUnsolicitedAdvice,
                            role = Role.Checkbox,
                            onValueChange = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                noUnsolicitedAdvice = it
                            },
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = noUnsolicitedAdvice, onCheckedChange = null)
                    Text(
                        tr6(
                            "Préciser : écoute sans conseils",
                            "Add: listen without advice",
                            "Dodaj: samo wysłuchanie bez rad",
                            "Додати: просто вислухати без порад",
                            "Añadir: escucha sin consejos",
                            "Ergänzen: zuhören ohne Ratschläge",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                        modifier = Modifier.padding(start = 12.dp),
                    )
                }
            }

            if (selectedNeeds.isEmpty()) {
                Text(
                    tr6(
                        "Choisissez un ou plusieurs besoins pour préparer le message.",
                        "Select one or more needs to prepare the message.",
                        "Wybierz jedną lub kilka potrzeb, aby przygotować wiadomość.",
                        "Оберіть одну або кілька потреб, щоб підготувати повідомлення.",
                        "Elige una o varias necesidades para preparar el mensaje.",
                        "Wähle ein oder mehrere Bedürfnisse, um die Nachricht vorzubereiten.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            } else {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it.take(500) },
                    label = {
                        Text(
                            tr6(
                                "Message modifiable",
                                "Editable message",
                                "Wiadomość do edycji",
                                "Редаговане повідомлення",
                                "Mensaje editable",
                                "Bearbeitbare Nachricht",
                            ),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(4.dp),
                    minLines = 2,
                )
            }

            Text(
                tr6(
                    "Aucune date de cycle, symptôme ni note n'est ajouté à ce message.",
                    "No cycle date, symptom or note is added to this message.",
                    "Do wiadomości nie są dodawane żadne daty cyklu, objawy ani notatki.",
                    "До цього повідомлення не додаються дати циклу, симптоми чи нотатки.",
                    "No se añade ninguna fecha del ciclo, síntoma ni nota a este mensaje.",
                    "Dieser Nachricht werden weder Zyklusdaten noch Symptome oder Notizen hinzugefügt.",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )

            OutlinedButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSendText(messageText.trim())
                },
                enabled = messageText.isNotBlank(),
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, if (messageText.isNotBlank()) colors.primary else colors.outlineVariant),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = colors.primary,
                ),
                elevation = null,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(
                    if (partner != null) {
                        tr6("Envoyer", "Send", "Wyślij", "Надіслати", "Enviar", "Senden")
                    } else {
                        tr6("Partager", "Share", "Udostępnij", "Поділитися", "Compartir", "Teilen")
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
