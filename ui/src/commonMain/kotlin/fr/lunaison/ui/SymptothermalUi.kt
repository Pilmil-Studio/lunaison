package fr.lunaison.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import fr.lunaison.core.cycle.CycleConfig
import fr.lunaison.core.cycle.SymptothermalAnalyzer
import fr.lunaison.core.designsystem.tabular
import fr.lunaison.core.model.CervicalMucus
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.MucusFeeling
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate

private val MonoSectionLabel
    @Composable get() = MaterialTheme.typography.labelSmall.copy(
        fontFamily = FontFamily.Monospace,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.08.em,
        fontWeight = FontWeight.Medium,
    )

/**
 * Saisie symptothermique facultative en 2 critères (aspect + sensation vulvaire),
 * sans jugement ni promesse contraceptive.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CervicalMucusSection(
    draft: DayLog,
    showFeelingByDefault: Boolean,
    onDraft: (DayLog) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    var showFeeling by rememberSaveable(draft.date.toString()) {
        mutableStateOf(showFeelingByDefault || draft.mucusFeeling != null)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            tr6("ASPECT", "APPEARANCE", "WYGLĄD", "ВИГЛЯД", "ASPECTO", "AUSSEHEN"),
            style = MonoSectionLabel,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CervicalMucus.entries.forEach { option ->
                val isSelected = draft.mucus == option
                SymptoOptionButton(
                    text = option.label,
                    selected = isSelected,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDraft(draft.copy(mucus = if (isSelected) null else option))
                    },
                )
            }
        }

        if (showFeeling || draft.mucusFeeling != null) {
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                tr6("SENSATION", "SENSATION", "ODCZUCIE", "ВІДЧУТТЯ", "SENSACIÓN", "GEFÜHL"),
                style = MonoSectionLabel,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MucusFeeling.entries.forEach { option ->
                    val isSelected = draft.mucusFeeling == option
                    SymptoOptionButton(
                        text = option.label,
                        selected = isSelected,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDraft(draft.copy(mucusFeeling = if (isSelected) null else option))
                        },
                    )
                }
            }
            Text(
                tr6(
                    "Sensation et aspect sont facultatifs et complémentaires. Observation personnelle uniquement, jamais une contraception.",
                    "Sensation and appearance are optional and complementary. Personal observation only, never contraception.",
                    "Odczucie i wygląd są opcjonalne i uzupełniające. Wyłącznie obserwacja własna, nigdy antykoncepcja.",
                    "Відчуття й вигляд є необов'язковими й взаємодоповнюючими. Лише власне спостереження, не контрацепція.",
                    "La sensación y el aspecto son opcionales y complementarios. Solo observación personal, nunca anticoncepción.",
                    "Gefühl und Aussehen sind optional und ergänzend. Nur Selbstbeobachtung, keine Verhütung.",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            OutlinedButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    showFeeling = true
                },
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(tr6("Ajouter sensation", "Add feeling", "Dodaj odczucie", "Додати відчуття", "Añadir sensación", "Gefühl hinzufügen"))
            }
        }
    }
}

@Composable
private fun SymptoOptionButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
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
            .heightIn(min = 48.dp)
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            ),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
        )
    }
}

/** Bornes verticales stables de la courbe de température (évite toute inversion ou division par zéro). */
internal fun symptothermalTempBounds(temperatures: List<Float>): Pair<Float, Float> {
    val finite = temperatures.filter { it.isFinite() }
    if (finite.isEmpty()) return CycleConfig.TEMP_MIN to (CycleConfig.TEMP_MIN + 0.6f)
    val rawMin = finite.min()
    val rawMax = finite.max()
    val minT = (rawMin - 0.15f).coerceIn(CycleConfig.TEMP_MIN, CycleConfig.TEMP_MAX - 0.6f)
    val maxT = (rawMax + 0.15f).coerceIn(minT + 0.6f, CycleConfig.TEMP_MAX)
    return minT to maxT
}

/**
 * Synthèse symptothermique du cycle en cours (courbe de température + ligne de couverture +
 * jour sommet de glaire). Affichée uniquement si le suivi est activé ou contient des observations.
 */
@Composable
internal fun SymptothermalSummarySection(
    logs: List<DayLog>,
    cycleStart: LocalDate,
    cycleEndExclusive: LocalDate,
    onArticle: ((String) -> Unit)?,
) {
    val summary = remember(logs, cycleStart, cycleEndExclusive) {
        SymptothermalAnalyzer.analyzeCycle(logs, cycleStart, cycleEndExclusive)
    }
    if (summary.validTemperatureDays == 0 && summary.mucusObservedDays == 0 && summary.excludedTemperatureDays == 0) {
        return
    }

    val statusText = when {
        summary.doubleCheckObserved -> tr6(
            "Montée thermique et jour sommet confirmé observés dans vos saisies.",
            "Thermal shift and confirmed mucus peak observed in your entries.",
            "W Twoich wpisach odnotowano skok temperatury i potwierdzony szczyt śluzu.",
            "У записах виявлено підйом температури й підтверджений пік слизу.",
            "En tus registros se observan subida térmica y pico de moco confirmado.",
            "In deinen Einträgen wurden Temperaturanstieg und bestätigter Schleimhöhepunkt beobachtet.",
        )
        summary.thermalShift != null -> tr6(
            "Montée de température repérée. Observation de la glaire non confirmée sur ce cycle.",
            "Thermal shift detected. Mucus peak is not confirmed in this cycle.",
            "Wykryto skok temperatury. Szczyt śluzu nie został potwierdzony w tym cyklu.",
            "Виявлено підйом температури. Пік слизу не підтверджено в цьому циклі.",
            "Subida térmica detectada. El pico de moco no está confirmado en este ciclo.",
            "Temperaturanstieg erkannt. Schleimhöhepunkt in diesem Zyklus nicht bestätigt.",
        )
        summary.mucusPeakDay != null && summary.peakConfirmed -> tr6(
            "Jour où la glaire est la plus filante confirmé (3 jours décroissants après). Pas de montée de température repérée.",
            "Peak mucus day confirmed (3 lower days after). No temperature rise detected yet.",
            "Potwierdzono szczyt śluzu (3 niższe dni po nim). Brak wykrytego skoku temperatury.",
            "Підтверджено пік слизу (3 нижчі дні після). Підйому температури поки немає.",
            "Pico de moco confirmado (3 días descendentes después). Sin subida térmica aún.",
            "Schleimhöhepunkt bestätigt (3 abnehmende Tage danach). Noch kein Temperaturanstieg.",
        )
        else -> tr6(
            "Suivi en cours. Continuez à noter à votre rythme, sans obligation.",
            "Tracking in progress. Log at your own pace, with no obligation.",
            "Obserwacja trwa. Zapisuj we własnym tempie, bez obowiązku.",
            "Спостереження триває. Записуйте у власному темпі, без зобов'язань.",
            "Seguimiento en curso. Anota a tu ritmo, sin obligación.",
            "Beobachtung läuft. Trage in deinem eigenen Tempo ein, ohne Zwang.",
        )
    }

    val canvasDescription = buildString {
        append(tr6("Courbe symptothermique : ", "Symptothermal chart: ", "Wykres objawowo-termiczny: ", "Симптотермальний графік: ", "Gráfico sintotérmico: ", "Symptothermale Kurve: "))
        append(tr6("${summary.validTemperatureDays} relevés de température valides, ", "${summary.validTemperatureDays} valid temperature readings, ", "ważne pomiary temperatury: ${summary.validTemperatureDays}, ", "дійсні виміри температури: ${summary.validTemperatureDays}, ", "${summary.validTemperatureDays} temperaturas válidas, ", "${summary.validTemperatureDays} gültige Temperaturwerte, "))
        append(tr6("${summary.mucusObservedDays} jours de glaire observés. ", "${summary.mucusObservedDays} mucus observation days. ", "dni obserwacji śluzu: ${summary.mucusObservedDays}. ", "днів спостереження слизу: ${summary.mucusObservedDays}. ", "${summary.mucusObservedDays} días de observación de moco. ", "${summary.mucusObservedDays} Schleimbeobachtungstage. "))
        summary.thermalShift?.let {
            append(tr6("Couverture à ${ReportText.decimal(it.coverline.toDouble())} °C. ", "Coverline at ${ReportText.decimal(it.coverline.toDouble())} °C. ", "Linia podstawowa ${ReportText.decimal(it.coverline.toDouble())} °C. ", "Базова лінія ${ReportText.decimal(it.coverline.toDouble())} °C. ", "Línea base ${ReportText.decimal(it.coverline.toDouble())} °C. ", "Hilfslinie bei ${ReportText.decimal(it.coverline.toDouble())} °C. "))
        }
        summary.mucusPeakDay?.let {
            append(tr6("Jour sommet le ${Format.dayMonth(it)}.", "Peak day on ${Format.dayMonth(it)}.", "Dzień szczytu ${Format.dayMonth(it)}.", "Піковий день ${Format.dayMonth(it)}.", "Día pico el ${Format.dayMonth(it)}.", "Höhepunkt am ${Format.dayMonth(it)}."))
        }
    }

    val colors = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                tr6("SUIVI TEMPÉRATURE ET GLAIRE", "TEMPERATURE AND MUCUS", "TEMPERATURA I ŚLUZ", "ТЕМПЕРАТУРА І СЛИЗ", "TEMPERATURA Y MOCO", "TEMPERATUR UND SCHLEIM"),
                style = MonoSectionLabel,
                color = colors.onSurfaceVariant,
            )
            Text(
                tr6("Repères d'ovulation (symptothermie)", "Ovulation signs (symptothermal)", "Oznaki owulacji (metoda objawowo-termiczna)", "Ознаки овуляції (симптотермальний)", "Signos de ovulación (sintotérmico)", "Eisprungzeichen (symptothermal)"),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
            Text(statusText, style = MaterialTheme.typography.bodyMedium)

            val tempPoints = summary.points.filter { it.temperature != null }
            if (tempPoints.isNotEmpty()) {
                val (minT, maxT) = symptothermalTempBounds(tempPoints.mapNotNull { it.temperature })
                val totalSpanDays = run {
                    var count = 0
                    var cursor = cycleStart
                    while (cursor < cycleEndExclusive) {
                        count++
                        cursor = cursor.plusDays(1)
                    }
                    maxOf(1, count)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        "${ReportText.decimal(minT.toDouble())} °C",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace).tabular(),
                        color = colors.onSurfaceVariant,
                    )
                    Text(
                        "${ReportText.decimal(maxT.toDouble())} °C",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace).tabular(),
                        color = colors.onSurfaceVariant,
                    )
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .clearAndSetSemantics { contentDescription = canvasDescription },
                ) {
                    val padX = 12.dp.toPx()
                    val padY = 14.dp.toPx()
                    val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
                    val usableH = (size.height - padY * 2f).coerceAtLeast(1f)

                    fun xFor(date: LocalDate): Float {
                        var offset = 0
                        var c = cycleStart
                        while (c < date && offset < totalSpanDays) {
                            offset++
                            c = c.plusDays(1)
                        }
                        return padX + (offset.toFloat() / totalSpanDays.toFloat()) * usableW
                    }

                    fun yFor(temp: Float): Float {
                        val norm = ((temp - minT) / (maxT - minT)).coerceIn(0f, 1f)
                        return padY + (1f - norm) * usableH
                    }

                    // Cadre plat sans ombre
                    drawLine(
                        color = colors.outlineVariant,
                        start = Offset(padX, size.height - padY),
                        end = Offset(size.width - padX, size.height - padY),
                        strokeWidth = 1.dp.toPx(),
                    )

                    // Ligne de couverture en pointillés
                    summary.thermalShift?.let { shift ->
                        val cy = yFor(shift.coverline)
                        drawLine(
                            color = colors.primary,
                            start = Offset(padX, cy),
                            end = Offset(size.width - padX, cy),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                        )
                    }

                    // Ligne continue des températures valides
                    val validPoints = tempPoints.filter { !it.temperatureExcluded }
                    if (validPoints.size >= 2) {
                        val path = Path()
                        validPoints.forEachIndexed { idx, pt ->
                            val x = xFor(pt.date)
                            val y = yFor(pt.temperature!!)
                            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(path, color = colors.primary, style = Stroke(width = 2.dp.toPx()))
                    }

                    // Repères distincts sans dépendre de la couleur seule
                    tempPoints.forEach { pt ->
                        val x = xFor(pt.date)
                        val y = yFor(pt.temperature!!)
                        if (pt.temperatureExcluded) {
                            // Croix pour mesure écartée
                            val r = 4.dp.toPx()
                            drawLine(colors.onSurfaceVariant, Offset(x - r, y - r), Offset(x + r, y + r), strokeWidth = 1.5.dp.toPx())
                            drawLine(colors.onSurfaceVariant, Offset(x - r, y + r), Offset(x + r, y - r), strokeWidth = 1.5.dp.toPx())
                        } else if (pt.isPeakDay) {
                            // Losange pour jour sommet
                            val r = 6.dp.toPx()
                            val diamond = Path().apply {
                                moveTo(x, y - r)
                                lineTo(x + r, y)
                                lineTo(x, y + r)
                                lineTo(x - r, y)
                                close()
                            }
                            drawPath(diamond, color = colors.primary)
                        } else {
                            drawCircle(color = colors.primary, radius = 3.5.dp.toPx(), center = Offset(x, y))
                        }
                    }
                }
            }

            val largeFont = LocalDensity.current.fontScale >= 1.3f
            if (largeFont) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricCell(
                        label = tr6("TEMP. VALIDES", "VALID TEMPS", "WAŻNE TEMP.", "ДІЙСНІ ТЕМП.", "TEMP. VÁLIDAS", "GÜLTIGE TEMP."),
                        value = summary.validTemperatureDays.toString(),
                    )
                    MetricCell(
                        label = tr6("GLAIRE", "MUCUS DAYS", "DNI ŚLUZU", "ДНІ СЛИЗУ", "DÍAS MOCO", "SCHLEIMTAGE"),
                        value = summary.mucusObservedDays.toString(),
                    )
                    MetricCell(
                        label = tr6("ÉCARTÉES", "EXCLUDED", "POMINIĘTE", "ВИКЛЮЧЕНІ", "EXCLUIDAS", "AUSGESCHL."),
                        value = summary.excludedTemperatureDays.toString(),
                    )
                }
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    MetricCell(
                        label = tr6("TEMP. VALIDES", "VALID TEMPS", "WAŻNE TEMP.", "ДІЙСНІ ТЕМП.", "TEMP. VÁLIDAS", "GÜLTIGE TEMP."),
                        value = summary.validTemperatureDays.toString(),
                        modifier = Modifier.weight(1f),
                    )
                    MetricCell(
                        label = tr6("GLAIRE", "MUCUS DAYS", "DNI ŚLUZU", "ДНІ СЛИЗУ", "DÍAS MOCO", "SCHLEIMTAGE"),
                        value = summary.mucusObservedDays.toString(),
                        modifier = Modifier.weight(1f),
                    )
                    MetricCell(
                        label = tr6("ÉCARTÉES", "EXCLUDED", "POMINIĘTE", "ВИКЛЮЧЕНІ", "EXCLUIDAS", "AUSGESCHL."),
                        value = summary.excludedTemperatureDays.toString(),
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            summary.thermalShift?.let { shift ->
                Text(
                    tr6(
                        "Couverture : ${ReportText.decimal(shift.coverline.toDouble())} °C · 1er jour haut : ${Format.dayMonth(shift.firstHighDay)}",
                        "Coverline: ${ReportText.decimal(shift.coverline.toDouble())} °C · First high day: ${Format.dayMonth(shift.firstHighDay)}",
                        "Linia podstawowa: ${ReportText.decimal(shift.coverline.toDouble())} °C · Pierwszy wysoki dzień: ${Format.dayMonth(shift.firstHighDay)}",
                        "Базова лінія: ${ReportText.decimal(shift.coverline.toDouble())} °C · Перший високий день: ${Format.dayMonth(shift.firstHighDay)}",
                        "Línea base: ${ReportText.decimal(shift.coverline.toDouble())} °C · Primer día alto: ${Format.dayMonth(shift.firstHighDay)}",
                        "Hilfslinie: ${ReportText.decimal(shift.coverline.toDouble())} °C · Erster hoher Tag: ${Format.dayMonth(shift.firstHighDay)}",
                    ),
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace).tabular(),
                )
            }
            if (summary.unusualMucusDays > 0) {
                Text(
                    tr6(
                        "Pertes inhabituelles notées : ${Format.days(summary.unusualMucusDays)} (repère santé, jamais signe fertile).",
                        "Unusual discharge logged: ${Format.days(summary.unusualMucusDays)} (health signal, never a fertile sign).",
                        "Nietypowa wydzielina: ${Format.days(summary.unusualMucusDays)} (sygnał zdrowotny, nie znak płodności).",
                        "Незвичні виділення: ${Format.days(summary.unusualMucusDays)} (сигнал здоров'я, не ознака фертильності).",
                        "Flujo inusual anotado: ${Format.days(summary.unusualMucusDays)} (señal de salud, nunca signo fértil).",
                        "Ungewöhnlicher Ausfluss: ${Format.days(summary.unusualMucusDays)} (Gesundheitshinweis, kein Fruchtbarkeitszeichen).",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Text(
                tr6(
                    "Repère descriptif sans règle d'exception : ne remplace pas une méthode contraceptive ni un avis médical.",
                    "Descriptive indicator without exception rules: does not replace contraception or medical advice.",
                    "Wskaźnik opisowy bez reguł wyjątków: nie zastępuje antykoncepcji ani porady lekarskiej.",
                    "Описовий орієнтир без правил винятків: не замінює контрацепцію чи пораду лікаря.",
                    "Referencia descriptiva sin reglas de excepción: no sustituye anticoncepción ni consejo médico.",
                    "Beschreibender Hinweis ohne Ausnahmeregeln: ersetzt keine Verhütung und keinen ärztlichen Rat.",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            if (onArticle != null) {
                TextButton(
                    onClick = { onArticle("glaire-temperature") },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(tr6("Lire", "Read", "Czytaj", "Читати", "Leer", "Lesen"))
                }
            }
        }
    }
}

@Composable
private fun MetricCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            label,
            style = MonoSectionLabel,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            value,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace).tabular(),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
