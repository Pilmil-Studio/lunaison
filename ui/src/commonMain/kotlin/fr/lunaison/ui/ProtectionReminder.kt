package fr.lunaison.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.designsystem.LunaButton
import fr.lunaison.core.designsystem.LunaButtonStyle
import fr.lunaison.core.model.tr

/*
 * Rappel de changement de protection. Source des durées : Anses (relayée par Santé.fr, 2023), « Choc toxique menstruel :
 * respecter les conditions de port des protections intimes » : tampon ou coupe, 6 heures au maximum, et pour la nuit
 * une protection externe. L'Anses ne donne pas de durée pour la serviette (elle ne provoque pas de choc toxique) :
 * la durée par défaut est un repère de confort, réglable. Aucun minuteur pour la culotte menstruelle, faute de source.
 */

/** Types de protection pour lesquels un rappel peut être programmé. */
internal enum class ProtectionKind(
    private val fr: String,
    private val en: String,
    private val pl: String,
    private val uk: String,
    private val es: String,
    private val de: String,
) {
    TAMPON("Tampon", "Tampon", "Tampon", "Тампон", "Tampón", "Tampon"),
    CUP("Coupe ou disque", "Cup or disc", "Kubeczek lub krążek", "Менструальна чаша або диск", "Copa o disco", "Tasse oder Disc"),
    PAD("Serviette", "Pad", "Podpaska", "Прокладка", "Compresa", "Binde"),
    ;

    val label: String get() = tr(fr, en, pl, uk, es, de)
}

internal fun AppSettings.protectionHours(kind: ProtectionKind): Int = when (kind) {
    ProtectionKind.TAMPON -> tamponHours
    ProtectionKind.CUP -> cupHours
    ProtectionKind.PAD -> padHours
}.coerceIn(AppSettings.PROTECTION_HOURS_RANGE)

/** Change la durée d'un type, bornée à [AppSettings.PROTECTION_HOURS_RANGE]. */
internal fun AppSettings.withProtectionHours(kind: ProtectionKind, hours: Int): AppSettings {
    val h = hours.coerceIn(AppSettings.PROTECTION_HOURS_RANGE)
    return when (kind) {
        ProtectionKind.TAMPON -> copy(tamponHours = h)
        ProtectionKind.CUP -> copy(cupHours = h)
        ProtectionKind.PAD -> copy(padHours = h)
    }
}

/** « 6 h » */
internal fun hoursLabel(hours: Int): String = tr("$hours h", "$hours h", pl = "$hours godz.", uk = "$hours год", es = "$hours h", de = "$hours Std.")

/**
 * Accueil : « Protection mise » → choix du type → un seul rappel, après la durée de ce type.
 * Un second appui remplace le précédent ; « Retirée » l'annule. Seul le système garde l'alarme :
 * « Retirée » n'est proposé que pour celle posée pendant cette session de l'écran.
 */
@Composable
internal fun ProtectionTimer(settings: AppSettings) {
    val context = rememberPlatformContext()
    var choosing by rememberSaveable { mutableStateOf(false) }
    var armedHours by rememberSaveable { mutableStateOf<Int?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val armed = armedHours
        if (choosing) {
            Muted(tr("Quel type de protection ?", "Which type of protection?", pl = "Jaki rodzaj środka higienicznego?", uk = "Який засіб гігієни?", es = "¿Qué tipo de protección?", de = "Welcher Schutz?"))
            ProtectionKind.entries.forEach { kind ->
                val hours = settings.protectionHours(kind)
                LunaButton(
                    "${kind.label} · ${hoursLabel(hours)}",
                    onClick = {
                        scheduleProtectionReminder(context, hours)
                        armedHours = hours
                        choosing = false
                    },
                    style = LunaButtonStyle.Outlined,
                )
            }
            LunaButton(
                tr("Annuler", "Cancel", pl = "Anuluj", uk = "Скасувати", es = "Cancelar", de = "Abbrechen"),
                onClick = { choosing = false },
                style = LunaButtonStyle.Quiet,
            )
        } else {
            LunaButton(
                tr("Protection mise", "Protection changed", pl = "Środek założony", uk = "Засіб гігієни змінено", es = "Protección puesta", de = "Schutz gewechselt"),
                onClick = { choosing = true },
                style = LunaButtonStyle.Quiet,
            )
            if (armed != null) {
                Muted(tr("Rappel dans ${hoursLabel(armed)}.", "Reminder in ${hoursLabel(armed)}.", pl = "Przypomnienie za ${hoursLabel(armed)}.", uk = "Нагадування через ${hoursLabel(armed)}.", es = "Recordatorio en ${hoursLabel(armed)}.", de = "Erinnerung in ${hoursLabel(armed)}."))
                LunaButton(
                    tr("Retirée", "Removed", pl = "Zdjęty", uk = "Знято", es = "Retirada", de = "Entfernt"),
                    onClick = {
                        scheduleProtectionReminder(context, null)
                        armedHours = null
                    },
                    style = LunaButtonStyle.Quiet,
                )
            }
        }
    }
}
