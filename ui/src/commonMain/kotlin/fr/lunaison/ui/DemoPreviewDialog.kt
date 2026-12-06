package fr.lunaison.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import fr.lunaison.core.designsystem.ChoiceChips
import fr.lunaison.core.designsystem.LunaButton
import fr.lunaison.core.designsystem.LunaCard
import fr.lunaison.core.model.tr
import kotlinx.datetime.LocalDate

internal fun demoLauncherLabel(): String = tr(
    "Découvrir avec des données fictives",
    "Explore with sample data",
    pl = "Wypróbuj na przykładowych danych",
    uk = "Переглянути приклад",
    es = "Explorar con datos ficticios",
    de = "Mit Beispieldaten entdecken",
)

private enum class DemoTab {
    HOME, CALENDAR, INSIGHTS;

    val label: String get() = when (this) {
        HOME -> tr("Accueil", "Home", pl = "Start", uk = "Головна", es = "Inicio", de = "Start")
        CALENDAR -> tr("Calendrier", "Calendar", pl = "Kalendarz", uk = "Календар", es = "Calendario", de = "Kalender")
        INSIGHTS -> tr("Analyse", "Insights", pl = "Analiza", uk = "Аналіз", es = "Análisis", de = "Analyse")
    }
}

@Composable
internal fun DemoPreviewDialog(today: LocalDate, onDismiss: () -> Unit) {
    var scenario by remember { mutableStateOf(DemoScenario.REGULAR) }
    var session by remember(today, scenario) { mutableStateOf(DemoSession.create(today, scenario)) }
    var tab by remember(scenario) { mutableStateOf(DemoTab.HOME) }
    var logDate by remember(scenario) { mutableStateOf<LocalDate?>(null) }
    val state = remember(session) { session.appState() }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentDismiss by rememberUpdatedState(onDismiss)
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) currentDismiss()
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false),
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().safeDrawingPadding()) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    Text(
                        tr("Démonstration · données fictives", "Demo · sample data", pl = "Demonstracja · dane przykładowe", uk = "Демонстрація · вигадані дані", es = "Demostración · datos ficticios", de = "Demo · Beispieldaten"),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    TextButton(onClick = onDismiss) {
                        Text(tr("Quitter la démonstration", "Exit demo", pl = "Zakończ demonstrację", uk = "Вийти з демонстрації", es = "Salir de la demostración", de = "Demo verlassen"))
                    }
                }
                Box(Modifier.weight(1f)) {
                    val date = logDate
                    if (date != null) {
                        LogScreen(
                            state = state,
                            initialDate = date,
                            periodStart = false,
                            onSave = { log ->
                                session = session.save(log)
                                logDate = null
                            },
                            onBack = { logDate = null },
                            onPersist = { session = session.save(it) },
                            onUpdateSettings = { session = session.updateLogSections(it) },
                        )
                    } else {
                        Column {
                            Box(Modifier.padding(horizontal = 16.dp)) {
                                ChoiceChips(DemoTab.entries, label = { it.label }, isSelected = { it == tab }, onToggle = { tab = it })
                            }
                            when (tab) {
                                DemoTab.HOME -> Page {
                                    ChoiceChips(DemoScenario.entries, label = { it.label }, isSelected = { it == scenario }, onToggle = { scenario = it })
                                    Muted(tr(
                                        "Les saisies sont effacées en quittant ou en changeant de scénario.",
                                        "Entries are cleared when you leave or switch scenarios.",
                                        pl = "Wpisy znikają po wyjściu lub zmianie scenariusza.",
                                        uk = "Записи видаляються після виходу або зміни сценарію.",
                                        es = "Las anotaciones se borran al salir o cambiar de escenario.",
                                        de = "Einträge werden beim Verlassen oder Wechseln des Szenarios gelöscht.",
                                    ))
                                    val diary = state.recordedBleeding
                                    if (diary != null) {
                                        RecordedBleedingCard(diary, guide = state.irregularGuide, onHistory = { tab = DemoTab.INSIGHTS })
                                    } else {
                                        state.predictedKnown?.let { cycle ->
                                            LunaCard {
                                                CycleRing(cycle, showFertility = false, irregular = false)
                                                Text(Format.nextPeriod(cycle))
                                                if (cycle.daysLate == 0) Text(Format.range(cycle))
                                            }
                                        }
                                    }
                                    LunaButton(tr("Noter ma journée", "Log my day", pl = "Zapisz mój dzień", uk = "Записати мій день", es = "Registrar mi día", de = "Meinen Tag eintragen"), onClick = { logDate = state.today })
                                }
                                DemoTab.CALENDAR -> CalendarScreen(state, onDay = { logDate = it }, onInsights = { tab = DemoTab.INSIGHTS }, onHealthReport = null)
                                DemoTab.INSIGHTS -> InsightsScreen(state, onBack = { tab = DemoTab.CALENDAR }, onArticle = null, onHealthReport = null)
                            }
                        }
                    }
                }
            }
        }
    }
}
