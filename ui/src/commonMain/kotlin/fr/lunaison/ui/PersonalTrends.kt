package fr.lunaison.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import fr.lunaison.core.cycle.PersonalInsightsEngine
import fr.lunaison.core.designsystem.ChoiceChips
import fr.lunaison.core.designsystem.LunaCard
import fr.lunaison.core.designsystem.SectionTitle
import fr.lunaison.core.model.LogSection
import fr.lunaison.core.model.tr

@Composable
internal fun PersonalTrends(state: AppState) {
    var months by rememberSaveable { mutableStateOf(3) }
    val data = remember(state.logs, state.today, months) {
        PersonalInsightsEngine.analyze(state.logs, state.today, months)
    }
    SectionTitle(tr("Mes tendances", "My trends", "Moje trendy", "Мої тенденції", "Mis tendencias", "Meine Trends"))
    LunaCard {
        ChoiceChips(
            options = listOf(3, 6, 12, 0),
            label = { n ->
                if (n == 0) tr("Tout", "All", "Całość", "Усе", "Todo", "Alles")
                else tr("$n mois", "$n months", "$n mies.", "$n міс.", "$n meses", "$n Monate")
            },
            isSelected = { months == it },
            onToggle = { months = it },
        )
        Text(tr("Jours renseignés", "Days logged", "Dni z wpisami", "Дні із записами", "Días registrados", "Erfasste Tage") +
            "  ${data.loggedDays} / ${data.calendarDays}")
        if (data.painEntries > 0) {
            Text(
                tr(
                    "Douleur gênante ou forte parmi les jours avec douleur évaluée",
                    "Disruptive or severe pain on days with a pain rating",
                    "Uciążliwy lub silny ból wśród dni z oceną bólu",
                    "Відчутний або сильний біль серед днів з оцінкою болю",
                    "Dolor molesto o intenso entre los días con dolor evaluado",
                    "Belastende oder starke Schmerzen an Tagen mit Schmerzangabe",
                ) + "  ${data.disruptivePainDays} / ${data.painEntries}",
            )
        }
        data.ratings.forEach { (metric, values) ->
            val title = LogSection.valueOf(metric.name).title
            val median = values.sorted()[(values.size - 1) / 2]
            Text("$title · " + tr("Médiane basse", "Lower median", "Mediana dolna", "Нижня медіана", "Mediana inferior", "Unterer Median") +
                " $median / 5 · " + Format.days(values.size))
        }
        if (data.symptoms.isNotEmpty() || data.moods.isNotEmpty()) {
            Text(tr("Jours signalés", "Days reported", "Liczba dni", "Кількість днів", "Días indicados", "Gemeldete Tage"))
            data.symptoms.entries.sortedByDescending { it.value }.forEach { Text("${it.key.label} · ${it.value}") }
            data.moods.entries.sortedByDescending { it.value }.forEach { Text("${it.key.label} · ${it.value}") }
        }
        Text(tr(
            "Un jour sans saisie ne signifie pas une absence de symptômes.",
            "A missing entry does not mean there were no symptoms.",
            "Brak wpisu nie oznacza braku objawów.",
            "Відсутність запису не означає відсутності симптомів.",
            "Un día sin registro no implica ausencia de síntomas.",
            "Ein Tag ohne Eintrag bedeutet nicht, dass keine Symptome vorlagen.",
        ))
    }
}
