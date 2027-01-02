package fr.lunaison.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import fr.lunaison.core.cycle.CycleMarkers
import fr.lunaison.core.cycle.IrregularCycleGuide
import fr.lunaison.core.cycle.RecordedBleeding
import fr.lunaison.core.designsystem.LunaCard
import fr.lunaison.core.model.tr

internal object RecordedBleedingText {
    fun title() = tr(
        "Journal des saignements", "Bleeding diary",
        pl = "Dziennik krwawień", uk = "Щоденник кровотеч", es = "Diario de sangrados", de = "Blutungstagebuch",
    )

    fun coverage(history: RecordedBleeding) = tr(
        "Du ${Format.dayMonthYear(history.from)} au ${Format.dayMonthYear(history.to)}",
        "${Format.dayMonthYear(history.from)} to ${Format.dayMonthYear(history.to)}",
        pl = "Od ${Format.dayMonthYear(history.from)} do ${Format.dayMonthYear(history.to)}",
        uk = "З ${Format.dayMonthYear(history.from)} до ${Format.dayMonthYear(history.to)}",
        es = "Del ${Format.dayMonthYear(history.from)} al ${Format.dayMonthYear(history.to)}",
        de = "Vom ${Format.dayMonthYear(history.from)} bis ${Format.dayMonthYear(history.to)}",
    )

    fun note() = tr(
        "Il peut y avoir des règles non notées entre deux dates saisies.",
        "Periods may have occurred between recorded dates without being logged.",
        pl = "Między zapisanymi datami mogły wystąpić niezapisane miesiączki.",
        uk = "Між записаними датами могли бути місячні без запису.",
        es = "Entre dos fechas anotadas puede haber reglas sin registrar.",
        de = "Zwischen zwei eingetragenen Daten können Perioden ohne Eintrag liegen.",
    )

    fun noPeriodStart() = tr(
        "Aucun début de règles noté sur cette période.",
        "No period starts logged in this time range.",
        pl = "Brak zapisanych początków miesiączek w tym okresie.",
        uk = "За цей період не записано жодного початку місячних.",
        es = "No hay inicios de regla anotados en este periodo.",
        de = "In diesem Zeitraum wurde kein Periodenbeginn eingetragen.",
    )

    fun latestStart(history: RecordedBleeding): String {
        val date = history.periods.lastOrNull()?.start?.let(Format::dayMonthYear) ?: return noPeriodStart()
        return tr(
            "Dernier début noté le $date", "Last recorded start on $date",
            pl = "Ostatni zapisany początek: $date", uk = "Останній записаний початок $date",
            es = "Último inicio anotado el $date", de = "Zuletzt eingetragener Beginn am $date",
        )
    }

    private fun interval() = tr(
        "Intervalle entre les débuts notés", "Interval between recorded starts",
        pl = "Odstęp między zapisanymi początkami", uk = "Проміжок між записаними початками",
        es = "Intervalo entre inicios anotados", de = "Abstand zwischen eingetragenen Beginnen",
    )

    fun intervalRange(history: RecordedBleeding): String? {
        val intervals = history.periods.mapNotNull { it.intervalSincePreviousStart }
        val min = intervals.minOrNull() ?: return null
        val max = intervals.max()
        val range = if (min == max) Format.days(min) else "$min–${Format.days(max)}"
        return ReportText.labelValue(interval(), range)
    }

    fun details(history: RecordedBleeding): List<String> = listOf(
        ReportText.labelValue(
            tr("Journées renseignées", "Days with entries", pl = "Dni z wpisami", uk = "Дні із записами", es = "Días con anotaciones", de = "Tage mit Einträgen"),
            Format.days(history.loggedDays),
        ),
        ReportText.labelValue(ReportText.spotting(), Format.days(history.spottingDays)),
        ReportText.labelValue(ReportText.painBothersomeOrSevere(), Format.days(history.bothersomePainDays)),
    )

    fun periodLines(history: RecordedBleeding): List<String> =
        history.periods.asReversed().map { period ->
            val days = tr(
                "Jours de saignement notés", "Logged bleeding days",
                pl = "Zapisane dni krwawienia", uk = "Записані дні кровотечі",
                es = "Días de sangrado anotados", de = "Eingetragene Blutungstage",
            )
            val heavy = tr(
                "dont flux abondant", "including heavy flow",
                pl = "w tym obfite krwawienie", uk = "з них рясна кровотеча",
                es = "de ellos, flujo abundante", de = "davon starke Blutung",
            )
            buildList {
                add(Format.dayMonthYear(period.start))
                add(ReportText.labelValue(days, Format.days(period.bleedingDays)))
                if (period.heavyDays > 0) add(ReportText.labelValue(heavy, Format.days(period.heavyDays)))
                period.intervalSincePreviousStart?.let { add(ReportText.labelValue(interval(), Format.days(it))) }
            }.joinToString(" · ")
        }.ifEmpty { listOf(noPeriodStart()) }
}

/**
 * Journal des saignements du mode irrégulier. Avec [onHistory] (accueil) : l'essentiel et l'aide du jour ([guide]).
 * Sans (bilan, historique) : le détail et, avec [markers], les repères pour une consultation.
 */
@Composable
internal fun RecordedBleedingCard(
    history: RecordedBleeding,
    guide: IrregularCycleGuide? = null,
    markers: CycleMarkers? = null,
    adult: Boolean = true,
    onHistory: (() -> Unit)? = null,
) {
    LunaCard(featured = onHistory != null) {
        Text(RecordedBleedingText.title(), style = MaterialTheme.typography.titleLarge)
        if (onHistory == null) {
            Text(RecordedBleedingText.coverage(history), style = MaterialTheme.typography.bodySmall)
            RecordedBleedingText.details(history).forEach { Bullet(it) }
            RecordedBleedingText.periodLines(history).forEach { Bullet(it) }
        } else {
            Text(RecordedBleedingText.latestStart(history))
            Text(RecordedBleedingText.coverage(history), style = MaterialTheme.typography.bodySmall)
            RecordedBleedingText.intervalRange(history)?.let { Text(it) }
            if (guide != null) {
                IrregularCycleText.homeLines(guide, adult).forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
                if (guide.observedRange?.position == fr.lunaison.core.cycle.ObservedRangePosition.BEYOND) {
                    Muted(IrregularCycleText.rangeNote())
                }
            }
            TextButton(onClick = onHistory) {
                Text(tr("Voir mon historique", "View my history", pl = "Zobacz historię", uk = "Переглянути історію", es = "Ver mi historial", de = "Verlauf ansehen"))
            }
        }
        Muted(RecordedBleedingText.note())
        if (onHistory == null && markers != null) {
            Text(IrregularCycleText.markersTitle(), style = MaterialTheme.typography.titleSmall)
            IrregularCycleText.markerBlock(markers).forEach { Bullet(it) }
        }
    }
}
