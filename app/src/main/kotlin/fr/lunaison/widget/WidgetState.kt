package fr.lunaison.widget

import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.tr
import fr.lunaison.ui.Format

internal enum class WidgetActionKind {
    OPEN_APP,
    LOG_DAY,
    QUICK_PERIOD,
    UNDO_QUICK_PERIOD,
}

internal data class WidgetPresentation(
    val title: String,
    val subtitle: String,
    val actionLabel: String?,
    val actionKind: WidgetActionKind,
    val canDirectWrite: Boolean,
)

/**
 * Calcule le rendu du widget d'écran d'accueil (`home_screen` uniquement) en garantissant
 * qu'aucune donnée intime ni écriture directe ne soit exposée lorsque le verrouillage PIN
 * ou le mode discret est actif. Le verrouillage système (keyguard) est vérifié au moment
 * de l'écriture et de l'annulation, afin que le widget ne reste pas figé neutre après déverrouillage.
 */
internal fun computeWidgetPresentation(
    settings: AppSettings,
    state: CycleState,
    todayLog: DayLog?,
    canUndoQuickPeriod: Boolean = false,
): WidgetPresentation {
    if (settings.pinHash != null || settings.discreetNotifications) {
        return WidgetPresentation(
            title = "Lunaison",
            subtitle = tr("Ouvrir", "Open", pl = "Otwórz", uk = "Відкрити", es = "Abrir", de = "Öffnen"),
            actionLabel = null,
            actionKind = WidgetActionKind.OPEN_APP,
            canDirectWrite = false,
        )
    }

    if (settings.pausePredictions || settings.pregnancyMode) {
        return WidgetPresentation(
            title = tr("Lunaison : en pause", "Lunaison: paused", pl = "Lunaison: wstrzymane", uk = "Lunaison: на паузі", es = "Lunaison: en pausa", de = "Lunaison: pausiert"),
            subtitle = tr("Noter ma journée", "Log my day", pl = "Zanotuj mój dzień", uk = "Записати мій день", es = "Anotar mi día", de = "Meinen Tag eintragen"),
            actionLabel = tr("Noter", "Log", pl = "Zapisz", uk = "Запис", es = "Anotar", de = "Notieren"),
            actionKind = WidgetActionKind.LOG_DAY,
            canDirectWrite = false,
        )
    }

    val currentFlow = todayLog?.flow
    val (title, subtitle) = when (state) {
        is CycleState.Known -> cycleSummary(state)
        else -> "Lunaison" to tr("Noter mes règles", "Log my period", pl = "Zanotuj miesiączkę", uk = "Записати місячні", es = "Anotar mi regla", de = "Periode eintragen")
    }
    return when {
        currentFlow == null -> WidgetPresentation(
            title = title,
            subtitle = subtitle,
            actionLabel = tr("Règles", "Period", pl = "Okres", uk = "Місячні", es = "Regla", de = "Periode"),
            actionKind = WidgetActionKind.QUICK_PERIOD,
            canDirectWrite = true,
        )
        canUndoQuickPeriod && currentFlow == Flow.MEDIUM -> WidgetPresentation(
            title = title,
            subtitle = subtitle,
            actionLabel = tr("Annuler", "Undo", pl = "Cofnij", uk = "Скасувати", es = "Deshacer", de = "Rückgängig"),
            actionKind = WidgetActionKind.UNDO_QUICK_PERIOD,
            canDirectWrite = false,
        )
        else -> WidgetPresentation(
            title = title,
            subtitle = subtitle,
            actionLabel = tr("Noter", "Log", pl = "Zapisz", uk = "Запис", es = "Anotar", de = "Notieren"),
            actionKind = WidgetActionKind.LOG_DAY,
            canDirectWrite = false,
        )
    }
}

internal fun canApplyQuickPeriodWrite(
    settings: AppSettings,
    todayLog: DayLog?,
    isDeviceLocked: Boolean,
): Boolean {
    if (settings.pinHash != null || settings.discreetNotifications || isDeviceLocked) return false
    if (settings.pausePredictions || settings.pregnancyMode) return false
    return todayLog?.flow == null
}

internal fun canApplyUndoQuickPeriod(
    settings: AppSettings,
    todayLog: DayLog?,
    isDeviceLocked: Boolean,
    undoMatchesToday: Boolean,
): Boolean {
    if (settings.pinHash != null || settings.discreetNotifications || isDeviceLocked) return false
    if (settings.pausePredictions || settings.pregnancyMode) return false
    return undoMatchesToday && todayLog?.flow == Flow.MEDIUM
}

private fun cycleSummary(state: CycleState.Known): Pair<String, String> {
    val day = tr("Jour ${state.dayOfCycle}", "Day ${state.dayOfCycle}", pl = "Dzień ${state.dayOfCycle}", uk = "День ${state.dayOfCycle}", es = "Día ${state.dayOfCycle}", de = "Tag ${state.dayOfCycle}")
    val head = if (state.irregularMode) day else "$day · ${Format.phaseShort(state.phase)}"
    val sub = when {
        state.inPeriod -> tr("Règles en cours", "Period in progress", pl = "Trwa miesiączka", uk = "Місячні тривають", es = "Regla en curso", de = "Periode läuft")
        state.irregularMode -> tr("Journal des saignements", "Bleeding log", pl = "Dziennik krwawień", uk = "Щоденник кровотеч", es = "Registro de sangrados", de = "Blutungstagebuch")
        state.daysLate > 0 -> tr("${Format.days(state.daysLate)} de retard", "${Format.days(state.daysLate)} late", pl = "${Format.days(state.daysLate)} spóźnienia", uk = "Затримка: ${Format.days(state.daysLate)}", es = "${Format.days(state.daysLate)} de retraso", de = "${Format.days(state.daysLate)} verspätet")
        state.daysUntilNext <= 1 -> tr("Règles très bientôt", "Period very soon", pl = "Miesiączka już wkrótce", uk = "Місячні зовсім скоро", es = "Regla muy pronto", de = "Periode sehr bald")
        else -> tr("Prochaines règles vers le ${Format.dayMonth(state.next.start)}", "Next period around ${Format.dayMonth(state.next.start)}", pl = "Następna miesiączka około ${Format.dayMonth(state.next.start)}", uk = "Наступні місячні близько ${Format.dayMonth(state.next.start)}", es = "Próxima regla hacia el ${Format.dayMonth(state.next.start)}", de = "Nächste Periode um den ${Format.dayMonth(state.next.start)}")
    }
    return head to sub
}
