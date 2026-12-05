package fr.lunaison.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.data.DecoyData
import fr.lunaison.core.model.tr
import kotlinx.datetime.LocalDate

/** Only the pure synthetic generator is shared with the decoy. No repository or real settings. */
@Composable
internal fun DemoPreviewDialog(today: LocalDate, onDismiss: () -> Unit) {
    val sample = remember(today) { DecoyData.logs(today) }
    val state = remember(today, sample) {
        AppState.compute(sample, DecoyData.settings(today, AppSettings()), today)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Démonstration", "Demo", "Demonstracja", "Демонстрація", "Demostración", "Demo")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(tr("Données fictives, en lecture seule. Vos données ne sont pas modifiées.", "Fictional, read-only data. Your data is unchanged.", "Fikcyjne dane tylko do odczytu. Twoje dane pozostają bez zmian.", "Вигадані дані лише для читання. Ваші дані не змінюються.", "Datos ficticios de solo lectura. Tus datos no cambian.", "Fiktive Daten, nur lesbar. Deine Daten bleiben unverändert."))
                state.predictedKnown?.let { cycle ->
                    Text(tr("Dernières règles", "Last period", "Ostatnia miesiączka", "Остання менструація", "Última regla", "Letzte Periode") + ": " + cycle.lastStart)
                }
                sample.asReversed().forEach { log ->
                    Text("${log.date} — ${log.flow?.label.orEmpty()}")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Quitter la démonstration", "Exit demo", "Zakończ demonstrację", "Вийти з демонстрації", "Salir de la demostración", "Demo verlassen"))
            }
        },
    )
}
