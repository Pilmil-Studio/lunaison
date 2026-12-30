package fr.lunaison.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import fr.lunaison.core.cycle.CycleTrendDirection
import fr.lunaison.core.cycle.CycleVariabilityAnalyzer
import fr.lunaison.core.designsystem.tabular
import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.DayLog
import kotlinx.datetime.LocalDate

/**
 * Vue descriptive de la variabilité sur 6 ou 12 cycles (périménopause, cycles irréguliers).
 * Ne pose aucun diagnostic médical et reste sobre et non alarmiste.
 */
@Composable
fun CycleVariabilitySection(
    logs: List<DayLog>,
    ageGroup: AgeGroup,
    today: LocalDate,
    onArticle: ((String) -> Unit)?,
    showHeader: Boolean = true,
) {
    var window by rememberSaveable { mutableIntStateOf(CycleVariabilityAnalyzer.DEFAULT_WINDOW) }
    val summary = remember(logs, ageGroup, today, window) {
        CycleVariabilityAnalyzer.analyze(logs, ageGroup, today, window)
    } ?: return

    val haptics = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme
    val monoLabel = MaterialTheme.typography.labelSmall.copy(
        fontFamily = FontFamily.Monospace,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.08.em,
        fontWeight = FontWeight.Medium,
    )
    val monoValue = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace).tabular()

    val trendText = when (summary.trendDirection) {
        CycleTrendDirection.STABLE -> tr6("Durées stables", "Stable lengths", "Stabilna długość", "Стабільна тривалість", "Duraciones estables", "Stabile Längen")
        CycleTrendDirection.LENGTHENING -> tr6("Allongement progressif", "Gradually lengthening", "Stopniowe wydłużanie", "Поступове подовження", "Alargamiento gradual", "Allmähliche Verlängerung")
        CycleTrendDirection.SHORTENING -> tr6("Raccourcissement progressif", "Gradually shortening", "Stopniowe skracanie", "Поступове скорочення", "Acortamiento gradual", "Allmähliche Verkürzung")
        CycleTrendDirection.VARIABLE -> tr6("Variabilité marquée", "Noticeable variability", "Wyraźna zmienność", "Помітна варіативність", "Variabilidad notable", "Deutliche Schwankungen")
        CycleTrendDirection.INSUFFICIENT_DATA -> tr6("Recul limité", "Limited history", "Mało danych", "Мало даних", "Historial limitado", "Wenig Daten")
    }

    val chartDescription = tr6(
        "Variabilité sur ${summary.cycleCount} cycles : minimum ${Format.days(summary.minLength)}, maximum ${Format.days(summary.maxLength)}, médiane ${Format.days(summary.medianLength)}, écart ${Format.days(summary.span)}. $trendText.",
        "Variability across ${summary.cycleCount} cycles: min ${Format.days(summary.minLength)}, max ${Format.days(summary.maxLength)}, median ${Format.days(summary.medianLength)}, span ${Format.days(summary.span)}. $trendText.",
        "Zmienność w ${summary.cycleCount} cyklach: min. ${Format.days(summary.minLength)}, maks. ${Format.days(summary.maxLength)}, mediana ${Format.days(summary.medianLength)}, rozstęp ${Format.days(summary.span)}. $trendText.",
        "Варіативність за ${summary.cycleCount} циклів: мін. ${Format.days(summary.minLength)}, макс. ${Format.days(summary.maxLength)}, медіана ${Format.days(summary.medianLength)}, різниця ${Format.days(summary.span)}. $trendText.",
        "Variabilidad en ${summary.cycleCount} ciclos: mínimo ${Format.days(summary.minLength)}, máximo ${Format.days(summary.maxLength)}, mediana ${Format.days(summary.medianLength)}, amplitud ${Format.days(summary.span)}. $trendText.",
        "Schwankung über ${summary.cycleCount} Zyklen: Min. ${Format.days(summary.minLength)}, Max. ${Format.days(summary.maxLength)}, Median ${Format.days(summary.medianLength)}, Spanne ${Format.days(summary.span)}. $trendText.",
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        if (showHeader) {
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = if (showHeader) 16.dp else 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (showHeader) {
                Text(
                    tr6("VARIABILITÉ", "VARIABILITY", "ZMIENNOŚĆ", "ВАРІАТИВНІСТЬ", "VARIABILIDAD", "SCHWANKUNG"),
                    style = monoLabel,
                    color = colors.onSurfaceVariant,
                )
                Text(
                    tr6("Évolution sur 6 à 12 cycles", "6 to 12 cycle overview", "Obraz 6–12 cykli", "Огляд 6–12 циклів", "Vista de 6 a 12 ciclos", "Verlauf über 6–12 Zyklen"),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.onSurface,
                    modifier = Modifier.semantics { heading() },
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(6, 12).forEach { option ->
                    val selected = window == option
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (selected) colors.primary else colors.surface,
                        contentColor = if (selected) colors.onPrimary else colors.onSurface,
                        shadowElevation = 0.dp,
                        tonalElevation = 0.dp,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) colors.primary else colors.outlineVariant,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                window = option
                            }
                            .semantics {
                                role = Role.RadioButton
                                this.selected = selected
                            },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                tr6("$option cycles", "$option cycles", "$option cykli", "$option циклів", "$option ciclos", "$option Zyklen"),
                                style = MaterialTheme.typography.labelMedium.tabular(),
                            )
                        }
                    }
                }
            }

            if (summary.underReferenceSample) {
                Text(
                    tr6(
                        "Moins de 6 cycles complets enregistrés (${summary.cycleCount}) : ce repère reste indicatif.",
                        "Fewer than 6 complete cycles recorded (${summary.cycleCount}): this view remains indicative.",
                        "Mniej niż 6 pełnych cykli (${summary.cycleCount}): ten obraz ma charakter orientacyjny.",
                        "Менше 6 повних циклів (${summary.cycleCount}): цей огляд є орієнтовним.",
                        "Menos de 6 ciclos completos (${summary.cycleCount}): esta vista sigue siendo orientativa.",
                        "Weniger als 6 vollständige Zyklen (${summary.cycleCount}): diese Ansicht bleibt ein Richtwert.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }

            // Instrument Canvas : bande de référence, médiane pointillée, points pleins (dans la plage) vs losanges creux (hors plage)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(156.dp)
                    .clearAndSetSemantics { contentDescription = chartDescription },
            ) {
                val padX = 16.dp.toPx()
                val padY = 16.dp.toPx()
                val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
                val usableH = (size.height - padY * 2f).coerceAtLeast(1f)

                val minAxis = minOf(summary.minLength, summary.usualRange.first) - 2
                val maxAxis = maxOf(summary.maxLength, summary.usualRange.last) + 2
                val rangeAxis = maxOf(1, maxAxis - minAxis)

                fun xAt(index: Int): Float =
                    if (summary.lengths.size == 1) size.width / 2f
                    else padX + (index.toFloat() / (summary.lengths.size - 1).toFloat()) * usableW

                fun yFor(days: Int): Float =
                    padY + (1f - (days - minAxis).toFloat() / rangeAxis.toFloat()) * usableH

                val bandTop = yFor(summary.usualRange.last)
                val bandBottom = yFor(summary.usualRange.first)
                drawRect(
                    color = colors.onSurface.copy(alpha = 0.08f),
                    topLeft = Offset(padX, bandTop),
                    size = Size(usableW, (bandBottom - bandTop).coerceAtLeast(1f)),
                )

                val medianY = yFor(summary.medianLength)
                drawLine(
                    color = colors.outline,
                    start = Offset(padX, medianY),
                    end = Offset(size.width - padX, medianY),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
                )

                val linePath = Path()
                summary.lengths.forEachIndexed { idx, len ->
                    val x = xAt(idx)
                    val y = yFor(len)
                    if (idx == 0) linePath.moveTo(x, y) else linePath.lineTo(x, y)
                }
                drawPath(linePath, color = colors.primary, style = Stroke(width = 2.dp.toPx()))

                summary.lengths.forEachIndexed { idx, len ->
                    val x = xAt(idx)
                    val y = yFor(len)
                    if (len in summary.usualRange) {
                        drawCircle(color = colors.primary, radius = 4.5.dp.toPx(), center = Offset(x, y))
                    } else {
                        val r = 5.5.dp.toPx()
                        val diamond = Path().apply {
                            moveTo(x, y - r)
                            lineTo(x + r, y)
                            lineTo(x, y + r)
                            lineTo(x - r, y)
                            close()
                        }
                        drawPath(diamond, color = colors.surface)
                        drawPath(diamond, color = colors.primary, style = Stroke(width = 2.dp.toPx()))
                    }
                }
            }

            Text(
                tr6(
                    "Bande : repère ${summary.usualRange.first}–${summary.usualRange.last} j · Point plein : dans la plage · Losange creux : hors plage · Pointillés : médiane.",
                    "Band: ${summary.usualRange.first}–${summary.usualRange.last} d range · Filled dot: inside · Hollow diamond: outside · Dashed line: median.",
                    "Pas: zakres ${summary.usualRange.first}–${summary.usualRange.last} dn. · Kropka: w zakresie · Romb: poza · Przerywana: mediana.",
                    "Смуга: ${summary.usualRange.first}–${summary.usualRange.last} дн. · Крапка: у межах · Ромб: поза · Пунктир: медіана.",
                    "Franja: ${summary.usualRange.first}–${summary.usualRange.last} d · Punto lleno: dentro · Rombo hueco: fuera · Discontinua: mediana.",
                    "Band: ${summary.usualRange.first}–${summary.usualRange.last} T · Punkt: im Bereich · Raute: außerhalb · Gestrichelt: Median.",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )

            val dayUnit = tr6("j", "d", "dn.", "дн.", "d", "T")
            val largeFont = LocalDensity.current.fontScale >= 1.3f
            if (largeFont) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    VariabilityMetric(
                        label = tr6("PLAGE", "RANGE", "ZAKRES", "МЕЖІ", "RANGO", "SPANNE"),
                        value = "${summary.minLength}–${summary.maxLength} $dayUnit",
                        valueStyle = monoValue,
                        labelStyle = monoLabel,
                    )
                    VariabilityMetric(
                        label = tr6("MÉDIANE", "MEDIAN", "MEDIANA", "МЕДІАНА", "MEDIANA", "MEDIAN"),
                        value = "${summary.medianLength} $dayUnit",
                        valueStyle = monoValue,
                        labelStyle = monoLabel,
                    )
                    VariabilityMetric(
                        label = tr6("ÉCART", "SPAN", "ROZSTĘP", "РІЗНИЦЯ", "AMPLITUD", "ABSTAND"),
                        value = "${summary.span} $dayUnit",
                        valueStyle = monoValue,
                        labelStyle = monoLabel,
                    )
                    VariabilityMetric(
                        label = tr6("ÉPISODES ≥ 7 J", "EPISODES ≥ 7 D", "EPIZODY ≥ 7 DN.", "ЕПІЗОДИ ≥ 7 ДН.", "EPISODIOS ≥ 7 D", "EPISODEN ≥ 7 T"),
                        value = summary.distinctShift7Episodes.toString(),
                        valueStyle = monoValue,
                        labelStyle = monoLabel,
                    )
                    if (summary.ageGroup == AgeGroup.ADULT && summary.amenorrhea60PlusCount > 0) {
                        VariabilityMetric(
                            label = tr6("INTERVALLES ≥ 60 J", "GAPS ≥ 60 D", "PRZERWY ≥ 60 DN.", "ПЕРЕРВИ ≥ 60 ДН.", "PAUSAS ≥ 60 D", "PAUSEN ≥ 60 T"),
                            value = summary.amenorrhea60PlusCount.toString(),
                            valueStyle = monoValue,
                            labelStyle = monoLabel,
                        )
                    }
                    summary.ongoingGapDays?.takeIf { summary.ageGroup == AgeGroup.ADULT }?.let { ongoingGap ->
                        VariabilityMetric(
                            label = tr6("EN COURS (≥ 60 J)", "ONGOING (≥ 60 D)", "TRWA (≥ 60 DN.)", "ТРИВАЄ (≥ 60 ДН.)", "ACTUAL (≥ 60 D)", "AKTUELL (≥ 60 T)"),
                            value = Format.days(ongoingGap),
                            valueStyle = monoValue,
                            labelStyle = monoLabel,
                        )
                    }
                    VariabilityMetric(
                        label = tr6("VARIATION MOY.", "MEAN DIFF", "ŚR. ZMIANA", "СЕР. ЗМІНА", "DIFF MEDIA", "Ø ÄNDERUNG"),
                        value = ReportText.decimal(summary.meanAbsoluteDiff),
                        valueStyle = monoValue,
                        labelStyle = monoLabel,
                    )
                    VariabilityMetric(
                        label = tr6("TENDANCE", "TREND", "TREND", "ТРЕНД", "TENDENCIA", "TREND"),
                        value = trendText,
                        valueStyle = MaterialTheme.typography.bodySmall,
                        labelStyle = monoLabel,
                    )
                }
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    VariabilityMetric(
                        label = tr6("PLAGE", "RANGE", "ZAKRES", "МЕЖІ", "RANGO", "SPANNE"),
                        value = "${summary.minLength}–${summary.maxLength} $dayUnit",
                        valueStyle = monoValue,
                        labelStyle = monoLabel,
                        modifier = Modifier.weight(1f),
                    )
                    VariabilityMetric(
                        label = tr6("MÉDIANE", "MEDIAN", "MEDIANA", "МЕДІАНА", "MEDIANA", "MEDIAN"),
                        value = "${summary.medianLength} $dayUnit",
                        valueStyle = monoValue,
                        labelStyle = monoLabel,
                        modifier = Modifier.weight(1f),
                    )
                    VariabilityMetric(
                        label = tr6("ÉCART", "SPAN", "ROZSTĘP", "РІЗНИЦЯ", "AMPLITUD", "ABSTAND"),
                        value = "${summary.span} $dayUnit",
                        valueStyle = monoValue,
                        labelStyle = monoLabel,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    VariabilityMetric(
                        label = tr6("ÉPISODES ≥ 7 J", "EPISODES ≥ 7 D", "EPIZODY ≥ 7 DN.", "ЕПІЗОДИ ≥ 7 ДН.", "EPISODIOS ≥ 7 D", "EPISODEN ≥ 7 T"),
                        value = summary.distinctShift7Episodes.toString(),
                        valueStyle = monoValue,
                        labelStyle = monoLabel,
                        modifier = Modifier.weight(1f),
                    )
                    VariabilityMetric(
                        label = tr6("VARIATION MOY.", "MEAN DIFF", "ŚR. ZMIANA", "СЕР. ЗМІНА", "DIFF MEDIA", "Ø ÄNDERUNG"),
                        value = ReportText.decimal(summary.meanAbsoluteDiff),
                        valueStyle = monoValue,
                        labelStyle = monoLabel,
                        modifier = Modifier.weight(1f),
                    )
                    VariabilityMetric(
                        label = tr6("TENDANCE", "TREND", "TREND", "ТРЕНД", "TENDENCIA", "TREND"),
                        value = trendText,
                        valueStyle = MaterialTheme.typography.bodySmall,
                        labelStyle = monoLabel,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            if (summary.hasStrawLateMarker) {
                val gapParts = buildList {
                    if (summary.amenorrhea60PlusCount > 0) {
                        add(
                            tr6(
                                "intervalles passés ≥ 60 j : ${summary.amenorrhea60PlusCount}",
                                "past 60+ day gaps: ${summary.amenorrhea60PlusCount}",
                                "wcześniejsze przerwy ≥ 60 dni: ${summary.amenorrhea60PlusCount}",
                                "минулі перерви ≥ 60 днів: ${summary.amenorrhea60PlusCount}",
                                "pausas previas ≥ 60 días: ${summary.amenorrhea60PlusCount}",
                                "frühere Pausen ≥ 60 Tage: ${summary.amenorrhea60PlusCount}",
                            ),
                        )
                    }
                    summary.ongoingGapDays?.let { gap ->
                        add(
                            tr6(
                                "en cours : ${Format.days(gap)}",
                                "ongoing: ${Format.days(gap)}",
                                "trwa: ${Format.days(gap)}",
                                "триває: ${Format.days(gap)}",
                                "actual: ${Format.days(gap)}",
                                "aktuell: ${Format.days(gap)}",
                            ),
                        )
                    }
                }.joinToString(" · ")
                Text(
                    tr6(
                        "Sans règles notées ($gapParts ; pause de saisie ou grossesse possible).",
                        "No bleeding logged ($gapParts; tracking gap or pregnancy possible).",
                        "Bez zapisanego krwawienia ($gapParts; możliwa przerwa w zapisach lub ciąża).",
                        "Без записаної кровотечі ($gapParts; можлива перерва в записах або вагітність).",
                        "Sin sangrado registrado ($gapParts; posible pausa de registro o embarazo).",
                        "Ohne erfasste Blutung ($gapParts; Eintragspause oder Schwangerschaft möglich).",
                    ),
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = colors.onSurface,
                )
            }

            if (summary.vasomotorDaysCount > 0) {
                Text(
                    tr6(
                        "Jours avec bouffées de chaleur, sueurs nocturnes, sommeil perturbé ou brouillard mental : ${summary.vasomotorDaysCount}.",
                        "Days with hot flashes, night sweats, poor sleep or brain fog: ${summary.vasomotorDaysCount}.",
                        "Dni z uderzeniami gorąca, nocnymi potami, zaburzeniami snu lub mgłą mózgową: ${summary.vasomotorDaysCount}.",
                        "Дні з припливами, нічною пітливістю, порушеним сном або туманом у голові: ${summary.vasomotorDaysCount}.",
                        "Días con sofocos, sudores nocturnos, mal sueño o niebla mental: ${summary.vasomotorDaysCount}.",
                        "Tage mit Hitzewallungen, Nachtschweiß, schlechtem Schlaf oder Konzentrationsproblemen: ${summary.vasomotorDaysCount}.",
                    ),
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = colors.onSurface,
                )
            }

            val referenceNote = if (ageGroup == AgeGroup.UNDER_18) {
                tr6(
                    "Repère descriptif (ACOG 2015 : 21–45 j avant 18 ans). Des variations sont fréquentes à l'adolescence. Ce n'est pas un diagnostic médical.",
                    "Descriptive reference (ACOG 2015: 21–45 d under 18). Variation is common during adolescence. This is not a medical diagnosis.",
                    "Wskaźnik opisowy (ACOG 2015: 21–45 dn. przed 18 r.ż.). Wahania są częste w okresie dojrzewania. To nie jest diagnoza medyczna.",
                    "Описовий орієнтир (ACOG 2015: 21–45 дн. до 18 років). Коливання є частими в підлітковому віці. Це не медичний діагноз.",
                    "Referencia descriptiva (ACOG 2015: 21–45 d menores de 18). Las variaciones son habituales. No es un diagnóstico médico.",
                    "Beschreibender Richtwert (ACOG 2015: 21–45 T unter 18). Schwankungen sind in der Jugend häufig. Keine medizinische Diagnose.",
                )
            } else if (summary.hasStrawEarlyMarker || summary.hasStrawLateMarker) {
                tr6(
                    "Repère descriptif (FIGO 2018 · STRAW+10, Harlow et al., 2012) : variations ≥ 7 j ou intervalles ≥ 60 j observés. Ce n'est pas un diagnostic médical.",
                    "Descriptive reference (FIGO 2018 · STRAW+10, Harlow et al., 2012): shifts ≥ 7 d or gaps ≥ 60 d observed. This is not a medical diagnosis.",
                    "Wskaźnik opisowy (FIGO 2018 · STRAW+10, Harlow et al., 2012): odnotowano zmiany ≥ 7 dn. lub przerwy ≥ 60 dn. To nie jest diagnoza medyczna.",
                    "Описовий орієнтир (FIGO 2018 · STRAW+10, Harlow et al., 2012): зафіксовано зсуви ≥ 7 дн. або перерви ≥ 60 дн. Це не медичний діагноз.",
                    "Referencia descriptiva (FIGO 2018 · STRAW+10, Harlow et al., 2012): se observaron cambios ≥ 7 d o pausas ≥ 60 d. No es un diagnóstico médico.",
                    "Beschreibender Richtwert (FIGO 2018 · STRAW+10, Harlow et al., 2012): Schwankungen ≥ 7 T oder Pausen ≥ 60 T beobachtet. Keine medizinische Diagnose.",
                )
            } else {
                tr6(
                    "Repère descriptif (FIGO 2018 : 24–38 j). Les changements hormonaux, le stress ou la périménopause font varier la durée. Ce n'est pas un diagnostic médical.",
                    "Descriptive reference (FIGO 2018: 24–38 d). Hormonal shifts, stress or perimenopause can shift cycle length. This is not a medical diagnosis.",
                    "Wskaźnik opisowy (FIGO 2018: 24–38 dn.). Zmiany hormonalne, stres lub perimenopauza mogą zmieniać długość cyklu. To nie jest diagnoza medyczna.",
                    "Описовий орієнтир (FIGO 2018: 24–38 дн.). Гормональні зміни, стрес або перименопауза можуть змінювати тривалість. Це не медичний діагноз.",
                    "Referencia descriptiva (FIGO 2018: 24–38 d). Cambios hormonales, estrés o perimenopausia pueden variar la duración. No es un diagnóstico médico.",
                    "Beschreibender Richtwert (FIGO 2018: 24–38 T). Hormonelle Veränderungen, Stress oder Perimenopause beeinflussen die Länge. Keine medizinische Diagnose.",
                )
            }
            Text(referenceNote, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)

            if (onArticle != null) {
                TextButton(
                    onClick = { onArticle("consulter") },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(tr6("Consulter", "Consult", "Konsultacja", "До лікаря", "Consultar", "Arztbesuch"))
                }
            }
        }
    }
}

@Composable
private fun VariabilityMetric(
    label: String,
    value: String,
    valueStyle: androidx.compose.ui.text.TextStyle,
    labelStyle: androidx.compose.ui.text.TextStyle,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = labelStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = valueStyle, color = MaterialTheme.colorScheme.onSurface)
    }
}
