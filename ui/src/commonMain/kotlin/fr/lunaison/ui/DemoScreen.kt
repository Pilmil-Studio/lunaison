package fr.lunaison.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.lunaison.core.data.ProfileManager
import fr.lunaison.core.data.TemporarySession
import fr.lunaison.core.designsystem.LunaisonTheme
import fr.lunaison.core.model.now
import fr.lunaison.core.model.tr
import kotlinx.coroutines.CancellationException
import kotlinx.datetime.LocalDate

internal fun demoLauncherLabel(): String = tr(
    "Découvrir avec des données fictives",
    "Explore with sample data",
    pl = "Wypróbuj na przykładowych danych",
    uk = "Переглянути приклад",
    es = "Explorar con datos ficticios",
    de = "Mit Beispieldaten entdecken",
)

internal fun demoDataLabel(): String = tr(
    "Démonstration · données fictives", "Demo · sample data", pl = "Demonstracja · dane przykładowe",
    uk = "Демонстрація · вигадані дані", es = "Demostración · datos ficticios", de = "Demo · Beispieldaten",
)

@Composable
internal fun DemoScreen(profiles: ProfileManager, versionName: String, onDismiss: () -> Unit) {
    var scenario by remember { mutableStateOf(DemoScenario.REGULAR) }
    val today = remember { LocalDate.now() }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false),
    ) {
        key(scenario) {
            val result by produceState<Result<TemporarySession>?>(null) {
                val demo = DemoSession.create(today, scenario)
                val session = try {
                    checkNotNull(profiles.openTemporarySession { repository ->
                        repository.updateSettings { demo.settings }
                        demo.logs.forEach { repository.save(it) }
                    })
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    value = Result.failure(e)
                    return@produceState
                }
                value = Result.success(session)
                awaitDispose(session::close)
            }
            val session = result?.getOrNull()
            val repository = session?.repository
            val logs = repository?.logs?.collectAsStateWithLifecycle(initialValue = null)?.value
            val settings = repository?.settings?.collectAsStateWithLifecycle(initialValue = null)?.value
            LunaisonTheme(palette = settings?.themePalette?.name ?: "PLUM") {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
                        DemoHeader(scenario, onScenario = { scenario = it }, onDismiss = onDismiss)
                        when {
                            result?.isFailure == true -> Text(
                                tr("La démonstration n’a pas pu démarrer.", "The demo could not start.", pl = "Nie udało się uruchomić demonstracji.", uk = "Не вдалося запустити демонстрацію.", es = "No se pudo iniciar la demostración.", de = "Die Demo konnte nicht gestartet werden."),
                                modifier = Modifier.padding(16.dp),
                            )
                            repository != null && logs != null && settings != null -> {
                                val state = remember(logs, settings) { AppState.compute(logs, settings, today) }
                                val scope = rememberCoroutineScope()
                                val actions = remember(repository, scope) { TemporaryActions(repository, scope) }
                                CompositionLocalProvider(LocalDiscretion provides DiscretionSupport()) {
                                    MainScaffold(state, actions, versionName, isDemo = true)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DemoHeader(scenario: DemoScenario, onScenario: (DemoScenario) -> Unit, onDismiss: () -> Unit) {
    var choosing by remember { mutableStateOf(false) }
    Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        Text(demoDataLabel(), style = MaterialTheme.typography.titleMedium)
        FlowRow {
            TextButton(onClick = onDismiss) {
                Text(tr("Quitter la démonstration", "Exit demo", pl = "Zakończ demonstrację", uk = "Вийти з демонстрації", es = "Salir de la demostración", de = "Demo verlassen"))
            }
            Box {
                TextButton(onClick = { choosing = true }) { Text(scenario.label) }
                DropdownMenu(expanded = choosing, onDismissRequest = { choosing = false }) {
                    DemoScenario.entries.forEach { option ->
                        DropdownMenuItem(text = { Text(option.label) }, onClick = {
                            choosing = false
                            onScenario(option)
                        })
                    }
                }
            }
        }
    }
}
