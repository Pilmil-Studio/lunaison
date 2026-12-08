package fr.lunaison.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.designsystem.LunaCard
import fr.lunaison.core.model.isAfter
import fr.lunaison.core.model.tr
import kotlinx.datetime.LocalDate

/*
 * Partage du calendrier avec un ou une partenaire : rappel de mise à jour et libellés communs.
 * Rien ne passe par Internet : l'appli du ou de la partenaire ne change que lorsqu'un nouveau code lui est donné.
 */

/**
 * Date des informations que voit le ou la partenaire, quand elles sont dépassées ; `null` sinon.
 *
 * Dépassées : un code a déjà été donné ([AppSettings.partnerSharedOn]), et des règles ont commencé après lui.
 * Rien en pause (contraception en continu, grossesse, post-partum : pas de dates à mettre à jour), ni après
 * « Plus tard » pour ces mêmes règles ([AppSettings.partnerUpdateDismissed]) : le rappel revient au cycle suivant.
 */
internal fun partnerUpdateDue(settings: AppSettings, cycle: CycleState): LocalDate? {
    val sharedOn = settings.partnerSharedOn ?: return null
    if (!settings.isAdult || settings.pausePredictions || settings.pregnancyMode) return null
    val known = cycle as? CycleState.Known ?: return null
    if (!known.lastStart.isAfter(sharedOn)) return null
    val dismissed = settings.partnerUpdateDismissed
    if (dismissed != null && !known.lastStart.isAfter(dismissed)) return null
    return sharedOn
}

/** Un code vient d'être montré ou envoyé : c'est désormais la date des informations du ou de la partenaire. */
internal fun AppSettings.markPartnerShared(today: LocalDate): AppSettings =
    copy(partnerSharedOn = today, partnerUpdateDismissed = null)

/** « Plus tard » : le rappel se tait jusqu'aux prochaines règles. */
internal fun AppSettings.postponePartnerUpdate(today: LocalDate): AppSettings = copy(partnerUpdateDismissed = today)

/** Le même nom partout pour l'action de l'autre téléphone : scanner un QR Code ou coller un message. */
internal fun receiveCodeLabel(): String = tr(
    "Recevoir un code",
    "Receive a code",
    pl = "Odbierz kod",
    uk = "Отримати код",
    es = "Recibir un código",
    de = "Code empfangen",
)

/** Phrase commune : la date des dates que voit le ou la partenaire. */
internal fun partnerSeesDatesOf(date: LocalDate): String {
    val day = Format.dayMonth(date)
    return tr(
        "Votre partenaire voit vos dates du $day.",
        "Your partner sees your dates from $day.",
        pl = "Partner lub partnerka widzi Twoje daty z $day.",
        uk = "Партнер чи партнерка бачить ваші дати від $day.",
        es = "Tu pareja ve tus fechas del $day.",
        de = "Dein Partner oder deine Partnerin sieht deine Daten vom $day.",
    )
}

/** Carte d'accueil : de nouvelles règles ont commencé depuis le dernier code donné au ou à la partenaire. */
@Composable
internal fun PartnerUpdateCard(sharedOn: LocalDate, onUpdate: () -> Unit, onLater: () -> Unit) {
    LunaCard {
        Text(
            tr(
                "Mettre à jour le calendrier de votre partenaire ?",
                "Update your partner's calendar?",
                pl = "Zaktualizować kalendarz partnera lub partnerki?",
                uk = "Оновити календар партнера чи партнерки?",
                es = "¿Actualizar el calendario de tu pareja?",
                de = "Den Kalender deines Partners oder deiner Partnerin aktualisieren?",
            ),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            partnerSeesDatesOf(sharedOn) + " " + tr(
                "Un nouveau code lui donne vos dates de ce cycle.",
                "A new code gives them your dates for this cycle.",
                pl = "Nowy kod przekaże daty z tego cyklu.",
                uk = "Новий код передасть дати цього циклу.",
                es = "Un nuevo código le da tus fechas de este ciclo.",
                de = "Ein neuer Code gibt ihm oder ihr deine Daten für diesen Zyklus.",
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onLater) {
                Text(tr("Plus tard", "Later", pl = "Później", uk = "Пізніше", es = "Más tarde", de = "Später"))
            }
            TextButton(onClick = onUpdate) {
                Text(tr("Partager mon calendrier", "Share my calendar", pl = "Udostępnij mój kalendarz", uk = "Поділитися календарем", es = "Compartir mi calendario", de = "Meinen Kalender teilen"))
            }
        }
    }
}
