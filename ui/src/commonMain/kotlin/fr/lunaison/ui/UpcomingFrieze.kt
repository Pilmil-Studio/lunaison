package fr.lunaison.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.cycle.Phase
import fr.lunaison.core.cycle.UpcomingDayForecast
import fr.lunaison.core.designsystem.LunaCard
import fr.lunaison.core.designsystem.SectionTitle
import fr.lunaison.core.designsystem.tabular
import fr.lunaison.core.model.tr
import kotlinx.datetime.LocalDate

/** Ce qui change dans les 7 prochains jours. La frise ne nomme que les changements, jamais les jours qui ne changent rien. */
internal sealed interface UpcomingChange {
    /** Les règles deviennent probables à partir de [from]. */
    data class PeriodLikely(val from: LocalDate) : UpcomingChange

    /** La phase estimée passe à [phase] à partir de [from] (hors règles probables). */
    data class PhaseChange(val from: LocalDate, val phase: Phase) : UpcomingChange

    /** Même phase tous les jours de la semaine. */
    data object NoChange : UpcomingChange
}

/**
 * Premier changement dans [forecasts], par rapport à la phase d'aujourd'hui ([startPhase]) et au fait qu'aujourd'hui
 * soit déjà un jour de règles probables ([startLikelyPeriod]). Logique pure.
 */
internal fun upcomingChange(
    startPhase: Phase,
    startLikelyPeriod: Boolean,
    forecasts: List<UpcomingDayForecast>,
): UpcomingChange {
    var previousPhase = startPhase
    var previousLikely = startLikelyPeriod
    for (f in forecasts) {
        if (f.inLikelyPeriod && !previousLikely) return UpcomingChange.PeriodLikely(f.date)
        if (!f.inLikelyPeriod && f.phase != previousPhase) return UpcomingChange.PhaseChange(f.date, f.phase)
        previousPhase = f.phase
        previousLikely = f.inLikelyPeriod
    }
    return UpcomingChange.NoChange
}

/** La phrase qui accompagne la frise : « Règles probables à partir de jeudi » ou « Pas de changement de phase cette semaine ». */
internal fun upcomingChangeText(change: UpcomingChange): String = when (change) {
    is UpcomingChange.PeriodLikely -> {
        val day = Format.weekdayInSentence(change.from)
        tr(
            "Règles probables à partir de $day",
            "Period likely from $day",
            pl = "Miesiączka prawdopodobna od dnia: $day",
            uk = "Імовірні місячні з дня: $day",
            es = "Regla probable a partir del $day",
            de = "Periode wahrscheinlich ab $day",
        )
    }
    is UpcomingChange.PhaseChange -> {
        val day = Format.weekdayInSentence(change.from)
        val phase = Format.phaseShort(change.phase)
        tr(
            "À partir de $day : $phase",
            "From $day: $phase",
            pl = "Od dnia $day: $phase",
            uk = "З дня $day: $phase",
            es = "A partir del $day: $phase",
            de = "Ab $day: $phase",
        )
    }
    UpcomingChange.NoChange -> tr(
        "Pas de changement de phase cette semaine",
        "No change of phase this week",
        pl = "Brak zmiany fazy w tym tygodniu",
        uk = "Цього тижня фаза не змінюється",
        es = "Sin cambio de fase esta semana",
        de = "Kein Phasenwechsel diese Woche",
    )
}

/**
 * Noir ou blanc, celui qui contraste le plus avec [background]. Le seuil 0,179 est la luminance où les deux rapports
 * WCAG s'égalent (environ 4,58:1) : le texte reste donc au-dessus de 4,5:1 sur toute couleur opaque.
 */
private fun readableOn(background: Color): Color = if (background.luminance() > 0.179f) Color.Black else Color.White

/**
 * Frise compacte des 7 prochains jours : une pastille par jour (jour de la semaine abrégé, numéro du jour, couleur de la
 * phase estimée), un contour en pointillés pour les règles probables (forme, pas seulement couleur), puis une ligne de
 * texte qui ne nomme que le changement. Chaque pastille a sa description pour les lecteurs d'écran ; avec de grandes
 * polices la frise défile au lieu de couper le texte.
 */
@Composable
internal fun UpcomingFrieze(cycle: CycleState.Known) {
    val forecasts = remember(cycle) { cycle.upcomingDayForecasts(7) }
    val change = remember(cycle) {
        upcomingChange(cycle.phase, cycle.today in cycle.next.likelyDays(), forecasts)
    }
    val colors = MaterialTheme.colorScheme
    val fontScale = LocalDensity.current.fontScale
    // Police normale : 7 colonnes égales. Grande police : largeur fixe qui suit la police, la frise défile.
    val fitsScreen = fontScale <= 1.15f
    val itemWidth = (46 * fontScale.coerceIn(1f, 2f)).dp
    // La pastille grandit avec la police, sans dépasser la colonne : elle reste ronde sur écran étroit.
    val circleSize = (40 * fontScale.coerceIn(1f, 2f)).dp

    SectionTitle(tr("Dans les 7 prochains jours", "In the next 7 days", pl = "W ciągu najbliższych 7 dni", uk = "Протягом наступних 7 днів", es = "En los próximos 7 días", de = "In den nächsten 7 Tagen"))
    LunaCard {
        Text(upcomingChangeText(change), style = MaterialTheme.typography.titleMedium)
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .then(if (fitsScreen) Modifier else Modifier.horizontalScroll(rememberScrollState()))
                .padding(vertical = 4.dp),
        ) {
            forecasts.forEach { f ->
                val fill = phaseColor(f.phase, colors)
                val outline = colors.onSurface
                Column(
                    modifier = (if (fitsScreen) Modifier.weight(1f) else Modifier.width(itemWidth))
                        .semantics(mergeDescendants = true) {
                            contentDescription = forecastDescription(f.date, f.dayOfCycle, f.inLikelyPeriod, Format.phaseShort(f.phase))
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        Format.shortWeekday(f.date),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                    )
                    Box(
                        modifier = Modifier
                            .widthIn(max = circleSize)
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .drawBehind {
                                if (f.inLikelyPeriod) {
                                    val stroke = 2.dp.toPx()
                                    drawCircle(
                                        color = outline,
                                        radius = size.minDimension / 2 - stroke / 2,
                                        style = Stroke(width = stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 5f))),
                                    )
                                }
                            }
                            .padding(5.dp)
                            .clip(CircleShape)
                            .background(fill),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            f.date.dayOfMonth.toString(),
                            style = MaterialTheme.typography.labelLarge.tabular(),
                            color = readableOn(fill),
                        )
                    }
                }
            }
        }
        Text(
            tr("Phases estimées d'après vos cycles notés. Elles peuvent varier.", "Phases estimated from the cycles you logged. They may vary.", pl = "Fazy szacowane na podstawie zapisanych cykli. Mogą się zmieniać.", uk = "Фази оцінено за записаними циклами. Вони можуть відрізнятися.", es = "Fases estimadas a partir de los ciclos anotados. Pueden variar.", de = "Phasen geschätzt aus den eingetragenen Zyklen. Sie können abweichen."),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
        Text(
            tr("Contour en pointillés : règles probables.", "Dashed outline: period likely.", pl = "Przerywany kontur: miesiączka prawdopodobna.", uk = "Пунктирний контур: імовірні місячні.", es = "Contorno discontinuo: regla probable.", de = "Gestrichelter Rand: Periode wahrscheinlich."),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
    }
}
