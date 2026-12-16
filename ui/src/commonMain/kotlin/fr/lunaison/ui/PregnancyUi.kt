package fr.lunaison.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.lunaison.core.cycle.MilestoneKind
import fr.lunaison.core.cycle.PregnancyCalculator
import fr.lunaison.core.cycle.PregnancyMilestone
import fr.lunaison.core.cycle.PregnancyStatus
import fr.lunaison.core.cycle.TermConvention
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.data.inferredSituation
import fr.lunaison.core.data.withSituation
import fr.lunaison.core.designsystem.ChoiceChips
import fr.lunaison.core.designsystem.LunaButton
import fr.lunaison.core.designsystem.LunaButtonStyle
import fr.lunaison.core.designsystem.LunaCard
import fr.lunaison.core.model.Situation
import fr.lunaison.core.model.isAfter
import fr.lunaison.core.model.isBefore
import fr.lunaison.core.model.ofEpochDay
import fr.lunaison.core.model.plusDays
import fr.lunaison.core.model.toEpochDay
import fr.lunaison.core.model.tr
import kotlinx.datetime.LocalDate

/*
 * Mode grossesse : carte d'accueil, saisie de la date, fin de grossesse.
 * Le calcul (SA, trimestres, terme, repères) vit dans core/cycle (PregnancyCalculator).
 */

/** Réglages à l'activation du mode : les prévisions de règles, la fenêtre fertile et leurs alertes sont mises en pause. */
internal fun AppSettings.startPregnancy(lmp: LocalDate): AppSettings = withSituation(Situation.PREGNANT, pregnancyLmp = lmp)

/**
 * Réglages à la fin du suivi, quel que soit le motif : rien n'est enregistré sur le choix fait.
 * Les prévisions restent en pause jusqu'au retour des règles (bouton « Réactiver les prévisions »).
 */
internal fun AppSettings.endPregnancy(): AppSettings {
    val ended = copy(pregnancyMode = false, pregnancyLmpDate = null, pausePredictions = true)
    // Sans date de fin gardée, c'est une simple pause : « post-partum » n'est posé qu'avec la date (keepPostpartumPause).
    return ended.copy(situation = ended.inferredSituation())
}

/**
 * Après la fin de la grossesse, quelle qu'en soit l'issue : les prévisions restent en pause (déjà le cas, voir [endPregnancy])
 * et la date est gardée pour adapter l'accueil jusqu'au retour des règles. Rien ne suppose une naissance ni un allaitement.
 */
internal fun AppSettings.keepPostpartumPause(endedOn: LocalDate): AppSettings =
    copy(pausePredictions = true, postpartumSince = endedOn, postpartumReturnDismissed = null, situation = Situation.POSTPARTUM)

/** Pourquoi une date de fin n'est pas acceptée. */
internal enum class EndDateIssue { FUTURE, BEFORE_LMP }

/**
 * Valide la date de fin de grossesse : pas dans le futur, pas avant la date de départ [lmp].
 * `lmp` est null quand la date de départ a déjà été effacée (correction de la date après coup) : pas de borne basse.
 */
internal fun pregnancyEndDateIssue(end: LocalDate, today: LocalDate, lmp: LocalDate?): EndDateIssue? = when {
    end.isAfter(today) -> EndDateIssue.FUTURE
    lmp != null && end.isBefore(lmp) -> EndDateIssue.BEFORE_LMP
    else -> null
}

/**
 * Premier saignement noté (hors traces) STRICTEMENT après [AppSettings.postpartumSince], à proposer comme retour des règles :
 * les saignements du jour de fin et d'avant ne comptent pas.
 * `null` si la personne n'est pas dans ce parcours ou si rien n'a été noté depuis.
 */
internal fun postpartumReturnCandidate(settings: AppSettings, logs: List<fr.lunaison.core.model.DayLog>): LocalDate? {
    val since = settings.postpartumSince ?: return null
    if (settings.pregnancyMode) return null
    // Les saignements des 4 premières semaines (lochies, saignements après un arrêt de grossesse) ne sont pas un retour
    // des règles : l'ovulation ne reprend pas avant le 21e jour après un accouchement (HAS, 2019).
    val earliest = since.plusDays(POSTPARTUM_MIN_RETURN_DAYS.toLong())
    // Après « Pas encore », seul un nouvel épisode, séparé du saignement écarté, relance la proposition.
    val afterDismissed = settings.postpartumReturnDismissed?.plusDays(POSTPARTUM_NEW_EPISODE_GAP.toLong())
    return logs.filter { log ->
        log.flow?.isBleeding == true && !log.date.isBefore(earliest) &&
            (afterDismissed == null || !log.date.isBefore(afterDismissed))
    }.minOfOrNull { it.date }
}

/** Reprise des prévisions : les premiers cycles étant souvent irréguliers, le mode cycles irréguliers est activé. */
internal fun AppSettings.resumeAfterPostpartum(): AppSettings =
    copy(pausePredictions = false, irregularCyclesMode = true, postpartumSince = null, postpartumReturnDismissed = null, situation = Situation.IRREGULAR)

/** « Pas encore » : l'offre ne revient qu'avec un saignement noté après cette date. */
internal fun AppSettings.postponePostpartumReturn(seen: LocalDate): AppSettings = copy(postpartumReturnDismissed = seen)

/** Jours après la fin de grossesse pendant lesquels un saignement n'est pas proposé comme retour des règles. */
internal const val POSTPARTUM_MIN_RETURN_DAYS = 28

/** Écart minimal, en jours, entre le saignement écarté et le suivant pour qu'il compte comme un nouvel épisode. */
internal const val POSTPARTUM_NEW_EPISODE_GAP = 10

/** Semaines de terme : 41 en France, 40 ailleurs. */
internal val TermConvention.termWeeks: Int get() = (termDays / 7).toInt()

/** « 12 SA + 3 j » : semaines et jours d'aménorrhée. */
internal fun pregnancyWeeksLabel(status: PregnancyStatus): String = tr(
    fr = "${status.weeksSA} SA + ${status.daysSA} j",
    en = "${status.weeksSA} wk + ${status.daysSA} d",
    pl = "${status.weeksSA} t. + ${status.daysSA} d.",
    uk = "${status.weeksSA} тиж. + ${status.daysSA} дн.",
    es = "${status.weeksSA} sem. + ${status.daysSA} d",
    de = "${status.weeksSA} SSW + ${status.daysSA} T",
)

/**
 * Comme [pregnancyWeeksLabel], mais avec l'abréviation écrite en entier en français : « 12 semaines d'aménorrhée (SA) + 3 j ».
 * Pour l'accueil, où la personne ne connaît pas forcément « SA ». Le bilan garde la forme courte.
 */
internal fun pregnancyWeeksLabelFull(status: PregnancyStatus): String {
    val semaines = if (status.weeksSA <= 1) "semaine" else "semaines"
    return tr(
        fr = "${status.weeksSA} $semaines d'aménorrhée (SA) + ${status.daysSA} j",
        en = "${status.weeksSA} wk + ${status.daysSA} d",
        pl = "${status.weeksSA} t. + ${status.daysSA} d.",
        uk = "${status.weeksSA} тиж. + ${status.daysSA} дн.",
        es = "${status.weeksSA} sem. + ${status.daysSA} d",
        de = "${status.weeksSA} SSW + ${status.daysSA} T",
    )
}

/** Détail de la tuile « Grossesse » du bilan : trimestre, date prévue et convention de terme. */
internal fun pregnancyReportDetail(status: PregnancyStatus): String {
    val due = formatReportFullDate(status.estimatedDueDate)
    val term = termLabel(status.convention)
    return tr(
        fr = "Trimestre ${status.trimester} · date prévue : $due ($term)",
        en = "Trimester ${status.trimester} · due date: $due ($term)",
        pl = "Trymestr ${status.trimester} · termin: $due ($term)",
        uk = "Триместр ${status.trimester} · дата пологів: $due ($term)",
        es = "Trimestre ${status.trimester} · fecha prevista: $due ($term)",
        de = "Trimester ${status.trimester} · Termin: $due ($term)",
    )
}

private fun termLabel(convention: TermConvention): String {
    val n = convention.termWeeks
    return tr(
        fr = "terme à $n SA",
        en = "term at $n weeks",
        pl = "termin w $n. tygodniu",
        uk = "термін на $n-му тижні",
        es = "término a las $n semanas",
        de = "Termin bei $n Wochen",
    )
}

private fun trimesterLabel(trimester: Int): String = tr(
    fr = "Trimestre $trimester",
    en = "Trimester $trimester",
    pl = "Trymestr $trimester",
    uk = "Триместр $trimester",
    es = "Trimestre $trimester",
    de = "Trimester $trimester",
)

/** Rappel de la convention : en France le terme est fixé à 41 SA, ailleurs à 40 semaines. */
private fun conventionNote(convention: TermConvention): String {
    val n = convention.termWeeks
    val france = convention == TermConvention.FRANCE_41_SA
    return tr(
        fr = if (france) "Terme à $n SA, selon la convention utilisée en France." else "Terme à $n SA (règle de Naegele).",
        en = if (france) "Due date at $n weeks of amenorrhea, the convention used in France." else "Due date at $n weeks (Naegele's rule).",
        pl = "Termin porodu wyliczony na $n. tydzień ciąży.",
        uk = "Очікувану дату пологів розраховано на $n-й тиждень вагітності.",
        es = "Fecha prevista calculada a las $n semanas.",
        de = "Geburtstermin berechnet auf $n Wochen.",
    )
}

private fun dueLine(status: PregnancyStatus): String {
    val date = Format.dayMonthYear(status.estimatedDueDate)
    return when {
        status.isPastDue -> tr(
            fr = "Le terme prévu était le $date. Votre sage-femme ou votre médecin vous indiquera comment poursuivre le suivi.",
            en = "The due date was $date. Your midwife or doctor will tell you how to continue your follow-up.",
            pl = "Przewidywany termin porodu był $date. Położna lub lekarz powie, jak kontynuować opiekę.",
            uk = "Очікувана дата пологів була $date. Акушерка або лікар підкаже, як продовжити спостереження.",
            es = "La fecha prevista era el $date. Tu matrona o tu médico te indicará cómo seguir el control.",
            de = "Der errechnete Termin war der $date. Deine Hebamme oder dein Arzt sagt dir, wie es weitergeht.",
        )
        status.daysUntilDue == 0 -> tr(
            fr = "Terme prévu aujourd'hui ($date).",
            en = "Due today ($date).",
            pl = "Termin porodu: dziś ($date).",
            uk = "Очікувана дата пологів: сьогодні ($date).",
            es = "Fecha prevista: hoy ($date).",
            de = "Geburtstermin: heute ($date).",
        )
        else -> {
            val days = Format.days(status.daysUntilDue)
            tr(
                fr = "Terme prévu le $date, dans $days.",
                en = "Due on $date, in $days.",
                pl = "Termin porodu: $date, za $days.",
                uk = "Очікувана дата пологів: $date, через $days.",
                es = "Fecha prevista: $date, dentro de $days.",
                de = "Geburtstermin: $date, in $days.",
            )
        }
    }
}

private fun MilestoneKind.label(): String = when (this) {
    MilestoneKind.DECLARATION -> tr(
        fr = "déclaration de grossesse (avant la fin de la 14e semaine)",
        en = "pregnancy declaration (before the end of week 14)",
        pl = "zgłoszenie ciąży (przed końcem 14. tygodnia)",
        uk = "декларація про вагітність (до кінця 14-го тижня)",
        es = "declaración del embarazo (antes del final de la semana 14)",
        de = "Schwangerschaftsmeldung (vor Ende der 14. Woche)",
    )
    MilestoneKind.ULTRASOUND_1 -> tr(
        fr = "1re échographie",
        en = "1st ultrasound",
        pl = "1. badanie USG",
        uk = "1-ше УЗД",
        es = "1.ª ecografía",
        de = "1. Ultraschall",
    )
    MilestoneKind.ULTRASOUND_2 -> tr(
        fr = "2e échographie",
        en = "2nd ultrasound",
        pl = "2. badanie USG",
        uk = "2-ге УЗД",
        es = "2.ª ecografía",
        de = "2. Ultraschall",
    )
    MilestoneKind.ULTRASOUND_3 -> tr(
        fr = "3e échographie",
        en = "3rd ultrasound",
        pl = "3. badanie USG",
        uk = "3-тє УЗД",
        es = "3.ª ecografía",
        de = "3. Ultraschall",
    )
    MilestoneKind.STREPTOCOCCUS_B -> tr(
        fr = "dépistage du streptocoque B",
        en = "group B streptococcus screening",
        pl = "badanie w kierunku paciorkowca grupy B",
        uk = "скринінг на стрептокок групи B",
        es = "cribado de estreptococo B",
        de = "Test auf B-Streptokokken",
    )
    MilestoneKind.MATERNITY_LEAVE -> tr(
        fr = "début du congé maternité (1er ou 2e enfant)",
        en = "start of maternity leave (1st or 2nd child)",
        pl = "początek urlopu macierzyńskiego (1. lub 2. dziecko)",
        uk = "початок декретної відпустки (1-ша або 2-га дитина)",
        es = "inicio de la baja por maternidad (1.er o 2.º hijo)",
        de = "Beginn des Mutterschutzes (1. oder 2. Kind)",
    )
}

private fun milestoneLine(milestone: PregnancyMilestone, today: LocalDate): String {
    val start = Format.dayMonth(milestone.start)
    val end = Format.dayMonth(milestone.end)
    val window = when {
        milestone.start == milestone.end -> tr(
            fr = "le $start", en = "on $start", pl = "dnia $start", uk = "$start", es = "el $start", de = "am $start",
        )
        !milestone.start.isAfter(today) -> tr(
            fr = "jusqu'au $end", en = "until $end", pl = "do $end", uk = "до $end", es = "hasta el $end", de = "bis $end",
        )
        else -> tr(
            fr = "du $start au $end", en = "$start to $end", pl = "od $start do $end", uk = "з $start до $end", es = "del $start al $end", de = "$start bis $end",
        )
    }
    val label = milestone.kind.label()
    return tr(
        fr = "Prochain repère : $label, $window.",
        en = "Next milestone: $label, $window.",
        pl = "Następny punkt opieki: $label, $window.",
        uk = "Наступний орієнтир: $label, $window.",
        es = "Próximo hito: $label, $window.",
        de = "Nächster Meilenstein: $label, $window.",
    )
}

/** Carte de l'accueil : semaines, trimestre, date prévue, prochain repère et deux actions discrètes. */
@Composable
internal fun PregnancyCard(
    status: PregnancyStatus,
    milestone: PregnancyMilestone?,
    today: LocalDate,
    onEditDate: () -> Unit,
    onEnd: () -> Unit,
) {
    val onContainer = MaterialTheme.colorScheme.onSecondaryContainer
    LunaCard(container = MaterialTheme.colorScheme.secondaryContainer) {
        Text(
            tr("Grossesse", "Pregnancy", pl = "Ciąża", uk = "Вагітність", es = "Embarazo", de = "Schwangerschaft"),
            style = MaterialTheme.typography.titleMedium,
            color = onContainer,
        )
        Text(pregnancyWeeksLabelFull(status), style = MaterialTheme.typography.headlineMedium, color = onContainer)
        Text(trimesterLabel(status.trimester), style = MaterialTheme.typography.bodyLarge, color = onContainer)
        Text(dueLine(status), style = MaterialTheme.typography.bodyMedium, color = onContainer)
        Text(conventionNote(status.convention), style = MaterialTheme.typography.bodySmall, color = onContainer)
        if (milestone != null) {
            Text(milestoneLine(milestone, today), style = MaterialTheme.typography.bodyMedium, color = onContainer)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onEditDate) {
                Text(tr("Modifier la date", "Change the date", pl = "Zmień datę", uk = "Змінити дату", es = "Cambiar la fecha", de = "Datum ändern"))
            }
            TextButton(onClick = onEnd) {
                Text(tr("Fin de grossesse", "End of pregnancy", pl = "Koniec ciąży", uk = "Завершення вагітності", es = "Fin del embarazo", de = "Ende der Schwangerschaft"))
            }
        }
    }
}

/** Carte affichée quand la date saisie remonte à plus de 45 SA : la grossesse est probablement terminée. */
@Composable
internal fun PregnancyOverdueCard(onEnd: () -> Unit, onEditDate: () -> Unit) {
    val onContainer = MaterialTheme.colorScheme.onSecondaryContainer
    LunaCard(container = MaterialTheme.colorScheme.secondaryContainer) {
        Text(
            tr(
                "Votre grossesse est-elle terminée ?",
                "Has your pregnancy ended?",
                pl = "Czy Twoja ciąża już się zakończyła?",
                uk = "Чи завершилася ваша вагітність?",
                es = "¿Ha terminado tu embarazo?",
                de = "Ist deine Schwangerschaft zu Ende?",
            ),
            style = MaterialTheme.typography.titleMedium,
            color = onContainer,
        )
        Text(
            tr(
                "La date saisie remonte à plus de 45 semaines : le suivi par semaines est arrêté. Si votre grossesse est terminée, vous pouvez désactiver le mode grossesse. Sinon, vérifiez la date.",
                "The date entered is more than 45 weeks ago, so the weekly tracking has stopped. If your pregnancy has ended, you can turn pregnancy mode off. Otherwise, check the date.",
                pl = "Wpisana data jest sprzed ponad 45 tygodni, więc śledzenie tygodni zostało zatrzymane. Jeśli ciąża się zakończyła, możesz wyłączyć tryb ciąży. W przeciwnym razie sprawdź datę.",
                uk = "Введена дата була понад 45 тижнів тому, тому відстеження тижнів зупинено. Якщо вагітність завершилася, можна вимкнути режим вагітності. Інакше перевірте дату.",
                es = "La fecha indicada es de hace más de 45 semanas, así que el seguimiento por semanas se ha detenido. Si tu embarazo ha terminado, puedes desactivar el modo embarazo. Si no, revisa la fecha.",
                de = "Das eingegebene Datum liegt mehr als 45 Wochen zurück, die Wochenzählung ist daher beendet. Ist deine Schwangerschaft zu Ende, kannst du den Schwangerschaftsmodus ausschalten. Sonst prüfe das Datum.",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = onContainer,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onEditDate) {
                Text(tr("Modifier la date", "Change the date", pl = "Zmień datę", uk = "Змінити дату", es = "Cambiar la fecha", de = "Datum ändern"))
            }
            TextButton(onClick = onEnd) {
                Text(tr("Fin de grossesse", "End of pregnancy", pl = "Koniec ciąży", uk = "Завершення вагітності", es = "Fin del embarazo", de = "Ende der Schwangerschaft"))
            }
        }
    }
}

/** Les trois issues de « Fin de grossesse » : toutes désactivent le mode, aucune n'est enregistrée. */
internal enum class PregnancyEnding { BORN, STOPPED, DISABLE }

@Composable
internal fun PregnancyEndDialog(onChoose: (PregnancyEnding) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(tr("Fin de grossesse", "End of pregnancy", pl = "Koniec ciąży", uk = "Завершення вагітності", es = "Fin del embarazo", de = "Ende der Schwangerschaft"))
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    tr(
                        "Le suivi par semaines s'arrête. Rien n'est enregistré sur votre choix.",
                        "The weekly tracking stops. Nothing is saved about your choice.",
                        pl = "Śledzenie tygodni zostanie zatrzymane. Twój wybór nie jest nigdzie zapisywany.",
                        uk = "Відстеження тижнів зупиниться. Ваш вибір ніде не зберігається.",
                        es = "El seguimiento por semanas se detiene. No se guarda nada sobre tu elección.",
                        de = "Die Wochenzählung endet. Über deine Auswahl wird nichts gespeichert.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                LunaButton(
                    tr("Mon bébé est né", "My baby was born", pl = "Moje dziecko się urodziło", uk = "Моя дитина народилася", es = "Mi bebé ha nacido", de = "Mein Baby ist geboren"),
                    onClick = { onChoose(PregnancyEnding.BORN) },
                    style = LunaButtonStyle.Outlined,
                    modifier = Modifier.fillMaxWidth(),
                )
                LunaButton(
                    tr("La grossesse s'est arrêtée", "The pregnancy has ended", pl = "Ciąża się zakończyła", uk = "Вагітність перервалася", es = "El embarazo se ha interrumpido", de = "Die Schwangerschaft ist zu Ende gegangen"),
                    onClick = { onChoose(PregnancyEnding.STOPPED) },
                    style = LunaButtonStyle.Outlined,
                    modifier = Modifier.fillMaxWidth(),
                )
                LunaButton(
                    tr("Désactiver le mode grossesse", "Turn off pregnancy mode", pl = "Wyłącz tryb ciąży", uk = "Вимкнути режим вагітності", es = "Desactivar el modo embarazo", de = "Schwangerschaftsmodus ausschalten"),
                    onClick = { onChoose(PregnancyEnding.DISABLE) },
                    style = LunaButtonStyle.Outlined,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    tr(
                        "Les prévisions de règles restent en pause : vous pourrez les réactiver quand vos règles reviendront, avec le bouton « Réactiver les prévisions » de l'accueil.",
                        "Period predictions stay paused: you can turn them back on when your periods return, with the \"Resume predictions\" button on the home screen.",
                        pl = "Prognozy miesiączki pozostają wstrzymane: możesz je wznowić, gdy miesiączki wrócą, przyciskiem „Wznów prognozy” na ekranie głównym.",
                        uk = "Прогнози місячних залишаються призупиненими: ви зможете відновити їх, коли місячні повернуться, кнопкою «Відновити прогнози» на головному екрані.",
                        es = "Las previsiones de la regla siguen en pausa: podrás reactivarlas cuando vuelva la regla, con el botón «Reanudar previsiones» de la pantalla de inicio.",
                        de = "Die Periodenvorhersagen bleiben pausiert: Du kannst sie wieder einschalten, wenn deine Periode zurückkehrt, mit der Schaltfläche „Vorhersagen wieder aktivieren“ auf dem Startbildschirm.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Annuler", "Cancel", pl = "Anuluj", uk = "Скасувати", es = "Cancelar", de = "Abbrechen"))
            }
        },
    )
}

/**
 * Proposition après la fin du suivi : garder les prévisions en pause jusqu'au retour des règles.
 * [afterBirth] (« Mon bébé est né ») ajoute le repère sur l'allaitement ; sinon la question reste brève, sans allaitement.
 */
@Composable
internal fun PostpartumOfferDialog(afterBirth: Boolean, onKeepPaused: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = if (afterBirth) {
            { Text(tr("Votre grossesse est terminée ?", "Is your pregnancy over?", pl = "Twoja ciąża się zakończyła?", uk = "Ваша вагітність завершилася?", es = "¿Tu embarazo ha terminado?", de = "Ist deine Schwangerschaft zu Ende?")) }
        } else {
            null
        },
        text = {
            if (afterBirth) {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        tr(
                            "Lunaison peut garder les prévisions en pause jusqu'au retour de vos règles.",
                            "Lunaison can keep predictions paused until your periods return.",
                            pl = "Lunaison może wstrzymać prognozy do czasu powrotu miesiączek.",
                            uk = "Lunaison може тримати прогнози призупиненими до повернення місячних.",
                            es = "Lunaison puede mantener las previsiones en pausa hasta que vuelva la regla.",
                            de = "Lunaison kann die Vorhersagen pausieren, bis deine Periode zurückkehrt.",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        tr(
                            "En cas d'allaitement, le retour des règles est souvent plus tardif ; l'allaitement ne protège d'une grossesse que dans des conditions précises (allaitement exclusif jour et nuit, sans retour des règles, avant 6 mois) — HAS, Contraception en post-partum, 2019.",
                            "If you breastfeed, periods often return later; breastfeeding only protects against pregnancy under specific conditions (exclusive breastfeeding day and night, no return of periods, before 6 months) — HAS, Contraception en post-partum, 2019.",
                            pl = "Przy karmieniu piersią miesiączki często wracają później; karmienie piersią chroni przed ciążą tylko w określonych warunkach (wyłączne karmienie dniem i nocą, brak powrotu miesiączek, przed upływem 6 miesięcy) — HAS, Contraception en post-partum, 2019.",
                            uk = "За годування груддю місячні часто повертаються пізніше; грудне вигодовування захищає від вагітності лише за певних умов (виключно грудне вигодовування вдень і вночі, без повернення місячних, до 6 місяців) — HAS, Contraception en post-partum, 2019.",
                            es = "Si das el pecho, la regla suele volver más tarde; la lactancia solo protege de un embarazo en condiciones precisas (lactancia exclusiva de día y de noche, sin vuelta de la regla, antes de los 6 meses) — HAS, Contraception en post-partum, 2019.",
                            de = "Beim Stillen kehrt die Periode oft später zurück; Stillen schützt nur unter bestimmten Bedingungen vor einer Schwangerschaft (ausschließliches Stillen Tag und Nacht, ohne Rückkehr der Periode, vor 6 Monaten) — HAS, Contraception en post-partum, 2019.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Text(
                    tr(
                        "Garder les prévisions en pause jusqu'à vos prochaines règles ?",
                        "Keep predictions paused until your next period?",
                        pl = "Zachować wstrzymane prognozy do czasu następnej miesiączki?",
                        uk = "Залишити прогнози призупиненими до наступних місячних?",
                        es = "¿Mantener las previsiones en pausa hasta tu próxima regla?",
                        de = "Vorhersagen pausiert lassen, bis deine nächste Periode kommt?",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onKeepPaused) {
                if (afterBirth) {
                    Text(tr("Oui, garder en pause", "Yes, keep paused", pl = "Tak, zostaw wstrzymane", uk = "Так, залишити призупиненими", es = "Sí, mantener en pausa", de = "Ja, pausiert lassen"))
                } else {
                    Text(tr("Oui", "Yes", pl = "Tak", uk = "Так", es = "Sí", de = "Ja"))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                if (afterBirth) {
                    Text(tr("Pas maintenant", "Not now", pl = "Nie teraz", uk = "Не зараз", es = "Ahora no", de = "Jetzt nicht"))
                } else {
                    Text(tr("Non", "No", pl = "Nie", uk = "Ні", es = "No", de = "Nein"))
                }
            }
        },
    )
}

/** Carte d'accueil : un saignement a été noté après la fin de la grossesse ; proposer, sans forcer, de reprendre les prévisions. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PostpartumReturnCard(onResume: () -> Unit, onLater: () -> Unit) {
    LunaCard {
        Text(
            tr("Vos règles reviennent ?", "Are your periods back?", pl = "Miesiączki wróciły?", uk = "Місячні повернулися?", es = "¿Ha vuelto la regla?", de = "Ist deine Periode zurück?"),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            tr(
                "Vous avez noté un saignement. S'il s'agit du retour de vos règles, Lunaison peut reprendre les prévisions, avec le mode cycles irréguliers : les premiers cycles le sont souvent.",
                "You logged some bleeding. If it is your periods coming back, Lunaison can resume predictions with irregular-cycles mode on: the first cycles often are irregular.",
                pl = "Zanotowano krwawienie. Jeśli to powrót miesiączek, Lunaison może wznowić prognozy w trybie nieregularnych cykli: pierwsze cykle często takie są.",
                uk = "Ви записали кровотечу. Якщо це повернення місячних, Lunaison може відновити прогнози з режимом нерегулярних циклів: перші цикли часто такі.",
                es = "Has anotado un sangrado. Si es la vuelta de la regla, Lunaison puede reanudar las previsiones con el modo de ciclos irregulares: los primeros ciclos suelen serlo.",
                de = "Du hast eine Blutung eingetragen. Wenn deine Periode zurück ist, kann Lunaison die Vorhersagen mit dem Modus für unregelmäßige Zyklen wieder aufnehmen: Die ersten Zyklen sind es oft.",
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onLater) {
                Text(tr("Pas encore", "Not yet", pl = "Jeszcze nie", uk = "Ще ні", es = "Todavía no", de = "Noch nicht"))
            }
            TextButton(onClick = onResume) {
                Text(tr("Reprendre les prévisions", "Resume predictions", pl = "Wznów prognozy", uk = "Відновити прогнози", es = "Reanudar previsiones", de = "Vorhersagen fortsetzen"))
            }
        }
    }
}

/** Message bref et doux après « La grossesse s'est arrêtée » : ni chiffre, ni jugement, ni question. */
@Composable
internal fun PregnancyAfterCareDialog(onLearnMore: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = {
            Text(
                tr(
                    "Nous sommes désolés. Une sage-femme ou un médecin peut vous accompagner, y compris pour ce que vous ressentez.",
                    "We are sorry. A midwife or a doctor can support you, including with what you are feeling.",
                    pl = "Bardzo nam przykro. Położna lub lekarz może Cię wesprzeć, także w tym, co czujesz.",
                    uk = "Нам дуже шкода. Акушерка або лікар можуть вас підтримати, зокрема в тому, що ви відчуваєте.",
                    es = "Lo sentimos mucho. Una matrona o un médico puede acompañarte, también en lo que sientes.",
                    de = "Es tut uns leid. Eine Hebamme oder ein Arzt kann dich begleiten, auch bei dem, was du fühlst.",
                ),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.verticalScroll(rememberScrollState()),
            )
        },
        confirmButton = {
            TextButton(onClick = onLearnMore) {
                Text(tr("En savoir plus", "Learn more", pl = "Dowiedz się więcej", uk = "Докладніше", es = "Saber más", de = "Mehr erfahren"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Fermer", "Close", pl = "Zamknij", uk = "Закрити", es = "Cerrar", de = "Schließen"))
            }
        },
    )
}

/**
 * Date de fin de la grossesse, préremplie à [initial] (aujourd'hui à la fin du suivi). Le bouton n'est actif que si la date
 * passe [pregnancyEndDateIssue]. Sert aussi à corriger la date après coup, avec [lmp] à null.
 */
@Composable
internal fun PregnancyEndDateDialog(
    today: LocalDate,
    lmp: LocalDate?,
    initial: LocalDate,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
    /** Titre et phrase d'aide : ceux de la fin de grossesse par défaut, adaptés quand la date est celle d'un post-partum choisi. */
    title: String = tr("Date de fin", "End date", pl = "Data zakończenia", uk = "Дата завершення", es = "Fecha de finalización", de = "Enddatum"),
    message: String = tr(
        "Modifiez-la si c'était un jour antérieur.",
        "Change it if it was an earlier day.",
        pl = "Zmień ją, jeśli to był wcześniejszy dzień.",
        uk = "Змініть її, якщо це було раніше.",
        es = "Cámbiala si fue un día anterior.",
        de = "Ändere es, wenn es ein früherer Tag war.",
    ),
) {
    var pickedDay by rememberSaveable { mutableStateOf(initial.toEpochDay()) }
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val picked = LocalDate.ofEpochDay(pickedDay)
    val issue = pregnancyEndDateIssue(picked, today, lmp)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    message,
                    style = MaterialTheme.typography.bodyMedium,
                )
                val shown = Format.dayMonthYear(picked)
                LunaButton(
                    tr("$shown (changer)", "$shown (change)", pl = "$shown (zmień)", uk = "$shown (змінити)", es = "$shown (cambiar)", de = "$shown (ändern)"),
                    onClick = { showPicker = true },
                    style = LunaButtonStyle.Outlined,
                    icon = Icons.Filled.DateRange,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (issue != null) {
                    val start = lmp?.let { Format.dayMonthYear(it) }.orEmpty()
                    Text(
                        when (issue) {
                            EndDateIssue.FUTURE -> tr(
                                "Cette date est dans le futur. Choisissez aujourd'hui ou un jour passé.",
                                "This date is in the future. Choose today or a past day.",
                                pl = "Ta data jest w przyszłości. Wybierz dzisiaj lub dzień z przeszłości.",
                                uk = "Ця дата в майбутньому. Оберіть сьогодні або минулий день.",
                                es = "Esta fecha es futura. Elige hoy o un día pasado.",
                                de = "Dieses Datum liegt in der Zukunft. Wähle heute oder einen vergangenen Tag.",
                            )
                            EndDateIssue.BEFORE_LMP -> tr(
                                "Cette date précède la date de départ de la grossesse ($start). Choisissez-en une autre.",
                                "This date is before the pregnancy start date ($start). Please choose another one.",
                                pl = "Ta data jest wcześniejsza niż data początkowa ciąży ($start). Wybierz inną.",
                                uk = "Ця дата раніша за початкову дату вагітності ($start). Оберіть іншу.",
                                es = "Esta fecha es anterior a la fecha de inicio del embarazo ($start). Elige otra.",
                                de = "Dieses Datum liegt vor dem Startdatum der Schwangerschaft ($start). Bitte wähle ein anderes.",
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (issue == null) onConfirm(picked) }, enabled = issue == null) {
                Text(tr("Confirmer", "Confirm", pl = "Potwierdź", uk = "Підтвердити", es = "Confirmar", de = "Bestätigen"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Annuler", "Cancel", pl = "Anuluj", uk = "Скасувати", es = "Cancelar", de = "Abbrechen"))
            }
        },
    )

    if (showPicker) {
        EndDatePickerDialog(
            today = today,
            lmp = lmp,
            initial = picked,
            onPicked = { date ->
                pickedDay = date.toEpochDay()
                showPicker = false
            },
            onDismiss = { showPicker = false },
        )
    }
}

/** Sélecteur de date Material : seules les dates acceptées par [pregnancyEndDateIssue] sont proposées. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EndDatePickerDialog(
    today: LocalDate,
    lmp: LocalDate?,
    initial: LocalDate,
    onPicked: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial.toUtcMillis(),
        selectableDates = remember(today, lmp) {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    pregnancyEndDateIssue(localDateFromUtcMillis(utcTimeMillis), today, lmp) == null
            }
        },
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { state.selectedDateMillis?.let { onPicked(localDateFromUtcMillis(it)) } ?: onDismiss() }) {
                Text(tr("Valider", "OK", pl = "OK", uk = "OK", es = "Aceptar", de = "OK"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Annuler", "Cancel", pl = "Anuluj", uk = "Скасувати", es = "Cancelar", de = "Abbrechen"))
            }
        },
    ) {
        DatePicker(state = state)
    }
}

/**
 * Saisie de la date de départ : dernières règles, ou date prévue d'accouchement (par exemple donnée par
 * l'échographie). [onConfirm] reçoit toujours la date des dernières règles, déduite de la date prévue au besoin.
 * Le bouton n'est actif qu'avec une date plausible (DDR entre aujourd'hui moins 315 jours et aujourd'hui).
 */
@Composable
internal fun PregnancyDateDialog(
    today: LocalDate,
    convention: TermConvention,
    /** DDR actuelle quand on modifie la date, null à l'activation. */
    current: LocalDate?,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    var byDueDate by rememberSaveable { mutableStateOf(false) }
    var pickedDay by rememberSaveable { mutableStateOf(current?.toEpochDay()) }
    var showPicker by rememberSaveable { mutableStateOf(false) }

    val picked = pickedDay?.let { LocalDate.ofEpochDay(it) }
    val lmp = picked?.let { if (byDueDate) PregnancyCalculator.lmpFromDueDate(it, convention) else it }
    val plausible = lmp != null && PregnancyCalculator.isPlausibleLmp(lmp, today)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Mode grossesse", "Pregnancy mode", pl = "Tryb ciąży", uk = "Режим вагітності", es = "Modo embarazo", de = "Schwangerschaftsmodus")) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    tr(
                        "Indiquez une date de départ pour compter les semaines. L'échographie du premier trimestre fixe la date de référence : si elle diffère de celle calculée à partir de vos dernières règles, saisissez la date donnée par l'échographie.",
                        "Enter a starting date to count the weeks. The first-trimester ultrasound sets the reference date: if it differs from the one calculated from your last period, enter the date given by the ultrasound.",
                        pl = "Podaj datę początkową, aby liczyć tygodnie. Badanie USG w pierwszym trymestrze ustala datę referencyjną: jeśli różni się od wyliczonej z ostatniej miesiączki, wpisz datę podaną w USG.",
                        uk = "Вкажіть початкову дату, щоб рахувати тижні. УЗД першого триместру визначає опорну дату: якщо вона відрізняється від розрахованої за останньою менструацією, введіть дату з УЗД.",
                        es = "Indica una fecha de partida para contar las semanas. La ecografía del primer trimestre fija la fecha de referencia: si difiere de la calculada con tu última regla, introduce la fecha que indica la ecografía.",
                        de = "Gib ein Startdatum an, um die Wochen zu zählen. Der Ultraschall im ersten Trimester legt das Referenzdatum fest: Weicht es vom errechneten Datum ab, trag das Datum aus dem Ultraschall ein.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                ChoiceChips(
                    options = listOf(false, true),
                    label = { dueMode ->
                        if (dueMode) {
                            tr(
                                "Date prévue d'accouchement (par exemple donnée par l'échographie)",
                                "Due date (for example given by the ultrasound)",
                                pl = "Przewidywany termin porodu (np. podany w USG)",
                                uk = "Очікувана дата пологів (наприклад, з УЗД)",
                                es = "Fecha prevista de parto (por ejemplo, la de la ecografía)",
                                de = "Voraussichtlicher Geburtstermin (z. B. aus dem Ultraschall)",
                            )
                        } else {
                            tr("Date des dernières règles", "Date of last period", pl = "Data ostatniej miesiączki", uk = "Дата останньої менструації", es = "Fecha de la última regla", de = "Datum der letzten Periode")
                        }
                    },
                    isSelected = { it == byDueDate },
                    onToggle = { dueMode ->
                        if (dueMode != byDueDate) {
                            // La date déjà choisie suit le changement de sens : DDR + terme = date prévue.
                            pickedDay = pickedDay?.let { if (dueMode) it + convention.termDays else it - convention.termDays }
                            byDueDate = dueMode
                        }
                    },
                )
                LunaButton(
                    if (picked == null) {
                        tr("Choisir la date", "Choose a date", pl = "Wybierz datę", uk = "Обрати дату", es = "Elegir la fecha", de = "Datum wählen")
                    } else {
                        val shown = Format.dayMonthYear(picked)
                        tr(
                            "$shown (changer)",
                            "$shown (change)",
                            pl = "$shown (zmień)",
                            uk = "$shown (змінити)",
                            es = "$shown (cambiar)",
                            de = "$shown (ändern)",
                        )
                    },
                    onClick = { showPicker = true },
                    style = LunaButtonStyle.Outlined,
                    icon = Icons.Filled.DateRange,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (picked != null && !plausible) {
                    Text(
                        tr(
                            "Cette date n'est pas plausible. Choisissez-en une autre.",
                            "This date is not plausible. Please choose another one.",
                            pl = "Ta data jest mało prawdopodobna. Wybierz inną.",
                            uk = "Ця дата малоймовірна. Оберіть іншу.",
                            es = "Esta fecha no es plausible. Elige otra.",
                            de = "Dieses Datum ist nicht plausibel. Bitte wähle ein anderes.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                if (plausible && lmp != null) {
                    val due = Format.dayMonthYear(lmp.plusDays(convention.termDays))
                    Text(
                        tr(
                            "Terme prévu le $due (${convention.termWeeks} semaines d'aménorrhée, SA).",
                            "Due date: $due (${convention.termWeeks} weeks).",
                            pl = "Termin porodu: $due (${convention.termWeeks} tyg.).",
                            uk = "Очікувана дата пологів: $due (${convention.termWeeks} тиж.).",
                            es = "Fecha prevista: $due (${convention.termWeeks} semanas).",
                            de = "Geburtstermin: $due (${convention.termWeeks} Wochen).",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (lmp != null && plausible) onConfirm(lmp) }, enabled = plausible) {
                Text(tr("Enregistrer", "Save", pl = "Zapisz", uk = "Зберегти", es = "Guardar", de = "Speichern"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Annuler", "Cancel", pl = "Anuluj", uk = "Скасувати", es = "Cancelar", de = "Abbrechen"))
            }
        },
    )

    if (showPicker) {
        PregnancyPickerDialog(
            today = today,
            byDueDate = byDueDate,
            convention = convention,
            initial = picked,
            onPicked = { date ->
                pickedDay = date.toEpochDay()
                showPicker = false
            },
            onDismiss = { showPicker = false },
        )
    }
}

/** Sélecteur de date Material : seules les dates donnant une DDR plausible sont proposées. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PregnancyPickerDialog(
    today: LocalDate,
    byDueDate: Boolean,
    convention: TermConvention,
    initial: LocalDate?,
    onPicked: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial?.toUtcMillis(),
        selectableDates = remember(today, byDueDate, convention) {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val date = localDateFromUtcMillis(utcTimeMillis)
                    val lmp = if (byDueDate) PregnancyCalculator.lmpFromDueDate(date, convention) else date
                    return PregnancyCalculator.isPlausibleLmp(lmp, today)
                }
            }
        },
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { state.selectedDateMillis?.let { onPicked(localDateFromUtcMillis(it)) } ?: onDismiss() }) {
                Text(tr("Valider", "OK", pl = "OK", uk = "OK", es = "Aceptar", de = "OK"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Annuler", "Cancel", pl = "Anuluj", uk = "Скасувати", es = "Cancelar", de = "Abbrechen"))
            }
        },
    ) {
        DatePicker(state = state)
    }
}
