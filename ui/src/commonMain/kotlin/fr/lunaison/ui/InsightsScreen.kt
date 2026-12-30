package fr.lunaison.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import fr.lunaison.core.content.InsightTexts
import fr.lunaison.core.cycle.ClinicalReportAnalyzer
import fr.lunaison.core.cycle.CycleInsights
import fr.lunaison.core.cycle.CycleOverview
import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.cycle.CycleVariabilityAnalyzer
import fr.lunaison.core.cycle.Phase
import fr.lunaison.core.cycle.PhasePatterns
import fr.lunaison.core.cycle.PredictionExplanation
import fr.lunaison.core.designsystem.LunaButton
import fr.lunaison.core.designsystem.LunaButtonStyle
import fr.lunaison.core.designsystem.LunaCard
import fr.lunaison.core.designsystem.SectionTitle
import fr.lunaison.core.model.plusDays
import fr.lunaison.core.model.tr

/** « Mes cycles » : ce que les données notées disent, calculé sur le téléphone. */
@Composable
fun InsightsScreen(
    state: AppState,
    onBack: () -> Unit,
    onArticle: ((String) -> Unit)?,
    onHealthReport: (() -> Unit)? = {},
) {
    val cycle = state.cycle as? CycleState.Known
    val ageGroup = state.settings.baseline.ageGroup
    val overview = remember(state.logs, cycle, ageGroup) { cycle?.let { CycleInsights.overview(state.logs, it, ageGroup) } }
    val onsets = remember(state.logs, cycle) { cycle?.let { CycleInsights.onsets(state.logs, it) }.orEmpty() }
    val duringPeriod = remember(state.logs, cycle) { cycle?.let { PhasePatterns.compute(state.logs, it, Phase.MENSTRUAL) } }
    val phasePatterns = remember(state.logs, cycle) { cycle?.let { CycleInsights.allPhasePatterns(state.logs, it) }.orEmpty() }
    val context = rememberPlatformContext()

    val recordedBleeding = state.recordedBleeding
    val showDeepAnalysis = !state.settings.pausePredictions && !state.settings.pregnancyMode
    val variabilitySummary = remember(state.logs, ageGroup, state.today, showDeepAnalysis) {
        if (showDeepAnalysis) CycleVariabilityAnalyzer.analyze(state.logs, ageGroup, state.today, CycleVariabilityAnalyzer.DEFAULT_WINDOW)
        else null
    }
    val prospectiveSummary = remember(state.logs, state.today, showDeepAnalysis) {
        if (showDeepAnalysis) ClinicalReportAnalyzer.prospectivePremenstrual(state.logs, state.today)
        else null
    }

    Page {
        PageTitle(tr("Mes cycles", "My cycles", pl = "Moje cykle", uk = "Мої цикли", es = "Mis ciclos", de = "Meine Zyklen"), onBack = onBack)

        if (recordedBleeding != null) {
            RecordedBleedingCard(recordedBleeding, markers = recordedBleeding.markers(state.settings.baseline.ageGroup))
        } else if (cycle == null || overview == null) {
            LunaCard { Text(InsightTexts.NOTHING_YET, style = MaterialTheme.typography.bodyMedium) }
            Muted(InsightTexts.HOW_IT_WORKS)
            if (variabilitySummary != null) {
                DisclosureSection(
                    eyebrow = tr6("VARIABILITÉ", "VARIABILITY", "ZMIENNOŚĆ", "ВАРІАТИВНІСТЬ", "VARIABILIDAD", "SCHWANKUNG"),
                    title = tr6("Évolution sur 6 à 12 cycles", "6 to 12 cycle overview", "Obraz 6–12 cykli", "Огляд 6–12 циклів", "Vista de 6 a 12 ciclos", "Verlauf über 6–12 Zyklen"),
                    summary = "${variabilitySummary.minLength}–${variabilitySummary.maxLength} · ${tr6("médiane", "median", "mediana", "медіана", "mediana", "Median")} ${Format.days(variabilitySummary.medianLength)}",
                    initiallyExpanded = state.settings.irregularCyclesMode || variabilitySummary.hasStrawEarlyMarker || variabilitySummary.hasStrawLateMarker,
                ) {
                    CycleVariabilitySection(state.logs, ageGroup, state.today, onArticle, showHeader = false)
                }
            }
            return@Page
        }

        if (recordedBleeding == null && overview != null) {
            SectionTitle(tr("Durée de vos cycles", "Length of your cycles", pl = "Długość Twoich cykli", uk = "Тривалість ваших циклів", es = "Duración de tus ciclos", de = "Länge deiner Zyklen"))
            LunaCard {
                InsightTexts.overviewLines(overview).forEach { Bullet(it) }
                CycleBars(overview)
                if (!overview.withinReferences && onArticle != null) {
                    TextButton(onClick = { onArticle("consulter") }) { Text(tr("Quand consulter", "When to see a doctor", pl = "Kiedy udać się do lekarza", uk = "Коли звертатися до лікаря", es = "Cuándo consultar", de = "Wann zum Arzt?")) }
                }
            }
        }

        if (cycle != null && onHealthReport != null) LunaButton(
            tr6("Bilan médical", "Health report", "Raport medyczny", "Медичний звіт", "Informe médico", "Arztbericht"),
            onClick = onHealthReport,
            style = LunaButtonStyle.Outlined,
        )
        if (recordedBleeding != null || cycle == null || overview == null) {
            if (variabilitySummary != null) {
                DisclosureSection(
                    eyebrow = tr6("VARIABILITÉ", "VARIABILITY", "ZMIENNOŚĆ", "ВАРІАТИВНІСТЬ", "VARIABILIDAD", "SCHWANKUNG"),
                    title = tr6("Évolution sur 6 à 12 cycles", "6 to 12 cycle overview", "Obraz 6–12 cykli", "Огляд 6–12 циклів", "Vista de 6 a 12 ciclos", "Verlauf über 6–12 Zyklen"),
                    summary = "${variabilitySummary.minLength}–${variabilitySummary.maxLength} · ${tr6("médiane", "median", "mediana", "медіана", "mediana", "Median")} ${Format.days(variabilitySummary.medianLength)}",
                    initiallyExpanded = state.settings.irregularCyclesMode || variabilitySummary.hasStrawEarlyMarker || variabilitySummary.hasStrawLateMarker,
                ) {
                    CycleVariabilitySection(state.logs, ageGroup, state.today, onArticle, showHeader = false)
                }
            }
            return@Page
        }

        SectionTitle(tr("Vos prévisions", "Your forecasts", pl = "Twoje prognozy", uk = "Ваші прогнози", es = "Tus previsiones", de = "Deine Vorhersagen"))
        LunaCard {
            Text(InsightTexts.predictionLine(overview), style = MaterialTheme.typography.bodyMedium)
            PredictionExplanation.lines(cycle).forEach { Bullet(it) }
            if (onArticle != null) TextButton(onClick = { onArticle("previsions") }) { Text(tr("Ce que les prévisions peuvent dire", "What predictions can tell you", pl = "Co mówią przewidywania", uk = "Що можуть підказати прогнози", es = "Qué dicen las previsiones", de = "Was Prognosen leisten können")) }
        }

        if (onsets.isNotEmpty()) {
            SectionTitle(tr("Avant vos règles", "Before your period", pl = "Przed miesiączką", uk = "Перед менструацією", es = "Antes de la regla", de = "Vor der Periode"))
            LunaCard { onsets.forEach { Bullet(InsightTexts.onsetLine(it)) } }
        }

        if (duringPeriod != null && !duringPeriod.isEmpty) {
            SectionTitle(tr("Pendant vos règles", "During your period", pl = "Podczas miesiączki", uk = "Під час менструації", es = "Durante la regla", de = "Während der Periode"))
            LunaCard {
                Text(tr("Lors de vos dernières règles, vous avez souvent noté :", "During your recent periods, you often logged:", pl = "Podczas ostatnich miesiączek często zapisywano:", uk = "Під час ваших останніх менструацій ви часто записували:", es = "En tus últimas reglas has anotado con frecuencia:", de = "Bei deinen letzten Perioden hast du häufig eingetragen:"), style = MaterialTheme.typography.bodyMedium)
                duringPeriod.symptoms.forEach { (s, n) -> Bullet(tr("${s.label} (${Format.cyclesFr(n)} sur ${duringPeriod.cycles})", "${s.label} (${n} of ${duringPeriod.cycles} cycles)", pl = "${s.label} (cykle: ${n} z ${duringPeriod.cycles})", uk = "${s.label} (цикли: ${n} з ${duringPeriod.cycles})", es = "${s.label} (${n} de ${duringPeriod.cycles} ciclos)", de = "${s.label} (${n} von ${duringPeriod.cycles} Zyklen)")) }
                duringPeriod.moods.forEach { (m, n) -> Bullet(tr("${m.label} (${Format.cyclesFr(n)} sur ${duringPeriod.cycles})", "${m.label} (${n} of ${duringPeriod.cycles} cycles)", pl = "${m.label} (cykle: ${n} z ${duringPeriod.cycles})", uk = "${m.label} (цикли: ${n} з ${duringPeriod.cycles})", es = "${m.label} (${n} de ${duringPeriod.cycles} ciclos)", de = "${m.label} (${n} von ${duringPeriod.cycles} Zyklen)")) }
            }
        }

        val painful = overview.records.filter { it.periodLength != null }
        if (painful.any { it.painDays > 0 }) {
            SectionTitle(tr("Douleurs pendant les règles", "Pain during your period", pl = "Ból podczas miesiączki", uk = "Біль під час менструації", es = "Dolor durante la regla", de = "Schmerzen während der Periode"))
            LunaCard {
                Text(tr("Jours de douleur gênante ou forte, des règles les plus anciennes aux plus récentes :", "Days of bothersome or severe pain, from the oldest period to the most recent:", pl = "Dni z bólem dokuczliwym lub silnym, od najstarszej do najnowszej miesiączki:", uk = "Дні з помірним або сильним болем, від найдавніших менструацій до найновіших:", es = "Días de dolor molesto o fuerte, de la regla más antigua a la más reciente:", de = "Tage mit mäßigen oder starken Schmerzen, von der ältesten bis zur neuesten Periode:"), style = MaterialTheme.typography.bodyMedium)
                Text(painful.joinToString("  ·  ") { tr("${Format.dayMonth(it.start)} : ${it.painDays}", "${Format.dayMonth(it.start)}: ${it.painDays}", pl = "${Format.dayMonth(it.start)}: ${it.painDays}", uk = "${Format.dayMonth(it.start)}: ${it.painDays}", es = "${Format.dayMonth(it.start)}: ${it.painDays}", de = "${Format.dayMonth(it.start)}: ${it.painDays}") }, style = MaterialTheme.typography.bodyMedium)
                if (onArticle != null) TextButton(onClick = { onArticle("douleurs") }) { Text(tr("Soulager les douleurs", "Relieving pain", pl = "Łagodzenie bólu miesiączkowego", uk = "Полегшення менструального болю", es = "Aliviar el dolor menstrual", de = "Regelschmerzen lindern")) }
            }
        }

        if (state.logs.isNotEmpty()) PersonalTrends(state)

        // Analyses approfondies repliées par défaut pour préserver le calme visuel à l'ouverture.
        if (variabilitySummary != null) {
            DisclosureSection(
                eyebrow = tr6("VARIABILITÉ", "VARIABILITY", "ZMIENNOŚĆ", "ВАРІАТИВНІСТЬ", "VARIABILIDAD", "SCHWANKUNG"),
                title = tr6("Évolution sur 6 à 12 cycles", "6 to 12 cycle overview", "Obraz 6–12 cykli", "Огляд 6–12 циклів", "Vista de 6 a 12 ciclos", "Verlauf über 6–12 Zyklen"),
                summary = "${variabilitySummary.minLength}–${variabilitySummary.maxLength} · ${tr6("médiane", "median", "mediana", "медіана", "mediana", "Median")} ${Format.days(variabilitySummary.medianLength)}",
                initiallyExpanded = state.settings.irregularCyclesMode || variabilitySummary.hasStrawEarlyMarker || variabilitySummary.hasStrawLateMarker,
            ) {
                CycleVariabilitySection(state.logs, ageGroup, state.today, onArticle, showHeader = false)
            }
        }

        if (prospectiveSummary != null && prospectiveSummary.evaluatedCycles >= ClinicalReportAnalyzer.MIN_CYCLES_FOR_PATTERN &&
            (prospectiveSummary.meetsTwoCyclePattern || prospectiveSummary.recurringMoods.isNotEmpty() || prospectiveSummary.recurringSymptoms.isNotEmpty())
        ) {
            val summaryLine = tr6(
                "${prospectiveSummary.evaluatedCycles} cycles comparés · fin ${prospectiveSummary.totalPremenstrualAffectedDays}/${prospectiveSummary.totalPremenstrualLoggedDays} vs début ${prospectiveSummary.totalFollicularAffectedDays}/${prospectiveSummary.totalFollicularLoggedDays}",
                "${prospectiveSummary.evaluatedCycles} cycles compared · late ${prospectiveSummary.totalPremenstrualAffectedDays}/${prospectiveSummary.totalPremenstrualLoggedDays} vs early ${prospectiveSummary.totalFollicularAffectedDays}/${prospectiveSummary.totalFollicularLoggedDays}",
                "Porównane cykle: ${prospectiveSummary.evaluatedCycles} · koniec ${prospectiveSummary.totalPremenstrualAffectedDays}/${prospectiveSummary.totalPremenstrualLoggedDays} vs początek ${prospectiveSummary.totalFollicularAffectedDays}/${prospectiveSummary.totalFollicularLoggedDays}",
                "Порівняні цикли: ${prospectiveSummary.evaluatedCycles} · кінець ${prospectiveSummary.totalPremenstrualAffectedDays}/${prospectiveSummary.totalPremenstrualLoggedDays} vs початок ${prospectiveSummary.totalFollicularAffectedDays}/${prospectiveSummary.totalFollicularLoggedDays}",
                "${prospectiveSummary.evaluatedCycles} ciclos comparados · fin ${prospectiveSummary.totalPremenstrualAffectedDays}/${prospectiveSummary.totalPremenstrualLoggedDays} vs inicio ${prospectiveSummary.totalFollicularAffectedDays}/${prospectiveSummary.totalFollicularLoggedDays}",
                "${prospectiveSummary.evaluatedCycles} Zyklen verglichen · Ende ${prospectiveSummary.totalPremenstrualAffectedDays}/${prospectiveSummary.totalPremenstrualLoggedDays} vs Beginn ${prospectiveSummary.totalFollicularAffectedDays}/${prospectiveSummary.totalFollicularLoggedDays}",
            )
            DisclosureSection(
                eyebrow = tr6("SUIVI PROSPECTIF", "PROSPECTIVE LOG", "ZAPIS PROSPEKTYWNY", "ПРОСПЕКТИВНИЙ ОБЛІК", "SEGUIMIENTO PROSPECTIVO", "PROSPEKTIVES PROTOKOLL"),
                title = tr6("Comparaison fin et début de cycle", "Late vs early cycle comparison", "Porównanie końca i początku cyklu", "Порівняння кінця й початку циклу", "Comparación fin e inicio del ciclo", "Vergleich Zyklusende und Beginn"),
                summary = summaryLine,
                initiallyExpanded = false,
            ) {
                ProspectivePremenstrualSection(state.logs, state.today, onArticle, showHeader = false)
            }
        }

        val hasSymptoData = state.settings.trackOvulationSigns ||
            state.logs.any { it.basalTemperature != null || it.mucusFeeling != null || it.mucus != null }
        if (hasSymptoData) {
            SymptothermalSummarySection(
                logs = state.logs,
                cycleStart = cycle.lastStart,
                cycleEndExclusive = state.today.plusDays(1),
                onArticle = onArticle,
            )
        }

        if (phasePatterns.isNotEmpty()) {
            DisclosureSection(
                eyebrow = tr6("DÉTAIL PAR PHASE", "PHASE DETAIL", "SZCZEGÓŁY FAZ", "ДЕТАЛІ ЗА ФАЗАМИ", "DETALLE POR FASE", "PHASENDETAILS"),
                title = tr("Votre cycle, phase par phase", "Your cycle, phase by phase", pl = "Twój cykl, faza po fazie", uk = "Ваш цикл, фаза за фазою", es = "Tu ciclo, fase por fase", de = "Dein Zyklus, Phase für Phase"),
                summary = tr6(
                    "${phasePatterns.size} phase(s) renseignée(s)",
                    "${phasePatterns.size} phase(s) logged",
                    "Zapisane fazy: ${phasePatterns.size}",
                    "Записані фази: ${phasePatterns.size}",
                    "${phasePatterns.size} fase(s) registrada(s)",
                    "Erfasste Phasen: ${phasePatterns.size}",
                ),
                initiallyExpanded = false,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    phasePatterns.forEach { pattern ->
                        LunaCard {
                            Text(Format.phaseTitle(pattern.phase), style = MaterialTheme.typography.titleMedium)
                            Text(
                                tr("Revenu lors de vos derniers cycles pendant cette phase :", "Observed across your recent cycles during this phase:", pl = "Pojawiało się w ostatnich cyklach w tej fazie:", uk = "Траплялося в останніх циклах під час цієї фази:", es = "Se ha repetido en tus últimos ciclos durante esta fase:", de = "In deinen letzten Zyklen in dieser Phase aufgetreten:"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            pattern.symptoms.forEach { (s, n) ->
                                Bullet(tr("${s.label} (${Format.cyclesFr(n)} sur ${pattern.cycles})", "${s.label} ($n of ${pattern.cycles} cycles)", pl = "${s.label} (cykle: $n z ${pattern.cycles})", uk = "${s.label} (цикли: $n з ${pattern.cycles})", es = "${s.label} ($n de ${pattern.cycles} ciclos)", de = "${s.label} ($n von ${pattern.cycles} Zyklen)"))
                            }
                            pattern.moods.forEach { (m, n) ->
                                Bullet(tr("Humeur : ${m.label.lowercase()} (${Format.cyclesFr(n)} sur ${pattern.cycles})", "Mood: ${m.label.lowercase()} ($n of ${pattern.cycles} cycles)", pl = "Nastrój: ${m.label.lowercase()} (cykle: $n z ${pattern.cycles})", uk = "Настрій: ${m.label.lowercase()} (цикли: $n з ${pattern.cycles})", es = "Estado de ánimo: ${m.label.lowercase()} ($n de ${pattern.cycles} ciclos)", de = "Stimmung: ${m.label.lowercase()} ($n von ${pattern.cycles} Zyklen)"))
                            }
                        }
                    }
                }
            }
        }

        Muted(InsightTexts.HOW_IT_WORKS)
        if (onArticle != null) TextButton(onClick = { openLink(context, Links.SOURCES) }) { Text(tr("Comment c'est calculé", "How it is calculated", pl = "Jak to jest obliczane", uk = "Як це обчислюється", es = "Cómo se calcula", de = "So wird es berechnet")) }
    }
}

// Repère de trois à cinq semaines, indépendant des seuils par âge de CycleConfig.
internal class CycleBarScale(longest: Int) {
    private val maximum = maxOf(longest, 35).toFloat()
    fun fraction(days: Int): Float = days / maximum
    val bandStart = fraction(21)
    val bandEnd = fraction(35)
}

/** Une barre par cycle, proportionnelle à sa durée. Chaque barre est lue par le lecteur d'écran. */
@Composable
private fun CycleBars(overview: CycleOverview) {
    val scale = CycleBarScale(overview.longest)
    val band = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
    Text(
        tr(
            "Bande de 3 à 5 semaines (21–35 j)",
            "Shaded band from 3 to 5 weeks (21–35 days)",
            pl = "Pas od 3 do 5 tygodni (21–35 dni)",
            uk = "Смуга від 3 до 5 тижнів (21–35 днів)",
            es = "Franja de 3 a 5 semanas (21–35 días)",
            de = "Bereich von 3 bis 5 Wochen (21–35 Tage)",
        ),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    val largeFont = LocalDensity.current.fontScale >= 1.3f
    overview.records.forEach { record ->
        val description = tr("Cycle du ${Format.dayMonth(record.start)} : ${Format.days(record.length)}", "Cycle from ${Format.dayMonth(record.start)}: ${Format.days(record.length)}", pl = "Cykl od ${Format.dayMonth(record.start)}: ${Format.days(record.length)}", uk = "Цикл від ${Format.dayMonth(record.start)}: ${Format.days(record.length)}", es = "Ciclo del ${Format.dayMonth(record.start)}: ${Format.days(record.length)}", de = "Zyklus ab ${Format.dayMonth(record.start)}: ${Format.days(record.length)}")
        val lengthLabel = tr("${record.length} j", "${record.length} d", pl = "${record.length} dn.", uk = "${record.length} дн.", es = "${record.length} d", de = "${record.length} T")
        val bar: @Composable (Modifier) -> Unit = { barModifier ->
            Box(
                barModifier.height(20.dp).drawBehind {
                    drawRect(
                        color = band,
                        topLeft = Offset(size.width * scale.bandStart, 0f),
                        size = Size(size.width * (scale.bandEnd - scale.bandStart), size.height),
                    )
                },
                contentAlignment = Alignment.CenterStart,
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(scale.fraction(record.length))
                        .height(10.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp)),
                )
            }
        }
        if (largeFont) {
            Column(
                Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description },
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(Format.dayMonth(record.start), style = MaterialTheme.typography.bodySmall)
                    Text(lengthLabel, style = MaterialTheme.typography.bodySmall)
                }
                bar(Modifier.fillMaxWidth())
            }
        } else {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clearAndSetSemantics { contentDescription = description },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(Format.dayMonth(record.start), style = MaterialTheme.typography.bodySmall, modifier = Modifier.widthIn(min = 84.dp))
                bar(Modifier.weight(1f))
                Text(lengthLabel, style = MaterialTheme.typography.bodySmall, modifier = Modifier.widthIn(min = 40.dp))
            }
        }
    }
}
