package fr.lunaison.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import fr.lunaison.MainActivity
import fr.lunaison.R
import fr.lunaison.core.cycle.CycleAnalyzer
import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.cycle.Phase
import fr.lunaison.core.data.LunaisonRepository
import fr.lunaison.core.data.LunaisonRepositoryProvider
import fr.lunaison.core.model.tr
import fr.lunaison.ui.Format
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import fr.lunaison.core.model.now

/**
 * Widget d'accueil sobre et discret : affiche le jour du cycle et une estimation courte, ou reste neutre si le
 * code PIN, les notifications discrètes, le mode grossesse ou la pause des prévisions sont activés.
 */
class LunaisonWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val provider = context.applicationContext as? LunaisonRepositoryProvider ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                renderWidgets(context, provider.repository, appWidgetManager, appWidgetIds)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.w("LunaisonWidget", "Échec mise à jour widget", e)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        suspend fun updateAll(context: Context, repository: LunaisonRepository) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, LunaisonWidget::class.java))
            if (ids.isNotEmpty()) {
                renderWidgets(context, repository, manager, ids)
            }
        }

        private suspend fun renderWidgets(
            context: Context,
            repository: LunaisonRepository,
            manager: AppWidgetManager,
            ids: IntArray,
        ) {
            val settings = repository.settingsOnce()
            val logs = repository.logsOnce()
            val today = LocalDate.now()
            val state = CycleAnalyzer.analyze(logs, settings.baseline, today, settings.irregularCyclesMode)

            val (title, subtitle) = when {
                settings.pinHash != null || settings.discreetNotifications -> "Lunaison" to tr("Toucher pour ouvrir", "Tap to open", pl = "Dotknij, aby otworzyć", uk = "Торкніться, щоб відкрити", es = "Toca para abrir", de = "Zum Öffnen tippen")
                settings.pausePredictions || settings.pregnancyMode -> tr("Lunaison : en pause", "Lunaison: paused", pl = "Lunaison: wstrzymane", uk = "Lunaison: на паузі", es = "Lunaison: en pausa", de = "Lunaison: pausiert") to tr("Noter ma journée", "Log my day", pl = "Zanotuj mój dzień", uk = "Записати мій день", es = "Anotar mi día", de = "Meinen Tag eintragen")
                state is CycleState.Known -> cycleSummary(state)
                else -> "Lunaison" to tr("Noter mes dernières règles", "Log my last period", pl = "Zanotuj ostatnią miesiączkę", uk = "Записати останні місячні", es = "Anotar mi última regla", de = "Letzte Periode eintragen")
            }

            val launchIntent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )

            for (id in ids) {
                val views = RemoteViews(context.packageName, R.layout.widget_lunaison).apply {
                    setTextViewText(R.id.widget_title, title)
                    setTextViewText(R.id.widget_subtitle, subtitle)
                    setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                }
                manager.updateAppWidget(id, views)
            }
        }

        /**
         * Titre et sous-titre d'un cycle connu. En mode « cycles irréguliers », ni retard ni date unique : la plage
         * probable tant qu'elle n'est pas dépassée, puis un simple rappel que les repères sont indicatifs.
         */
        private fun cycleSummary(state: CycleState.Known): Pair<String, String> {
            val day = tr("Jour ${state.dayOfCycle}", "Day ${state.dayOfCycle}", pl = "Dzień ${state.dayOfCycle}", uk = "День ${state.dayOfCycle}", es = "Día ${state.dayOfCycle}", de = "Tag ${state.dayOfCycle}")
            // La phase « en retard » dirait le retard dans le titre : elle est tue en mode irrégulier.
            val hidePhase = state.irregularMode && state.phase == Phase.LATE
            val head = if (hidePhase) day else "$day · ${Format.phaseShort(state.phase)}"
            val sub = when {
                state.inPeriod -> tr("Règles en cours", "Period in progress", pl = "Trwa miesiączka", uk = "Місячні тривають", es = "Regla en curso", de = "Periode läuft")
                state.irregularMode -> irregularSubtitle(state)
                state.daysLate > 0 -> tr("${Format.days(state.daysLate)} de retard", "${Format.days(state.daysLate)} late", pl = "${Format.days(state.daysLate)} spóźnienia", uk = "Затримка: ${Format.days(state.daysLate)}", es = "${Format.days(state.daysLate)} de retraso", de = "${Format.days(state.daysLate)} verspätet")
                state.daysUntilNext <= 1 -> tr("Règles très bientôt", "Period very soon", pl = "Miesiączka już wkrótce", uk = "Місячні зовсім скоро", es = "Regla muy pronto", de = "Periode sehr bald")
                else -> tr("Prochaines règles vers le ${Format.dayMonth(state.next.start)}", "Next period around ${Format.dayMonth(state.next.start)}", pl = "Następna miesiączka około ${Format.dayMonth(state.next.start)}", uk = "Наступні місячні близько ${Format.dayMonth(state.next.start)}", es = "Próxima regla hacia el ${Format.dayMonth(state.next.start)}", de = "Nächste Periode um den ${Format.dayMonth(state.next.start)}")
            }
            return head to sub
        }

        private fun irregularSubtitle(state: CycleState.Known): String {
            if (state.daysLate > 0) {
                return tr("Cycles irréguliers : repères indicatifs", "Irregular cycles: approximate guide only", pl = "Nieregularne cykle: wartości orientacyjne", uk = "Нерегулярні цикли: орієнтовні межі", es = "Ciclos irregulares: referencias orientativas", de = "Unregelmäßige Zyklen: nur Richtwerte")
            }
            val from = Format.dayMonth(state.next.earliest)
            val to = Format.dayMonth(state.next.latest)
            return tr("Règles probables : $from – $to", "Period likely: $from – $to", pl = "Miesiączka prawdopodobnie: $from – $to", uk = "Місячні, ймовірно: $from – $to", es = "Regla probable: $from – $to", de = "Periode wahrscheinlich: $from – $to")
        }
    }
}
