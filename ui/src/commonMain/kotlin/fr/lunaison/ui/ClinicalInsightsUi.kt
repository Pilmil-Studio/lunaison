package fr.lunaison.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import fr.lunaison.core.cycle.ClinicalReportAnalyzer
import fr.lunaison.core.designsystem.tabular
import fr.lunaison.core.model.DayLog
import kotlinx.datetime.LocalDate

/**
 * Section plate à dévoilement progressif (Carnet de terrain × Objet-Outil).
 * Affiche un résumé sobre d'une ligne quand elle est repliée et respecte la réduction des animations.
 */
@Composable
internal fun DisclosureSection(
    eyebrow: String,
    title: String,
    summary: String,
    initiallyExpanded: Boolean = false,
    /** Une fois ouverte, la section garde son contenu composé quand on la replie (voir [KeptContent]). */
    keepContent: Boolean = false,
    content: @Composable () -> Unit,
) {
    var expanded by rememberSaveable(eyebrow, title) { mutableStateOf(initiallyExpanded) }
    val saveableStateHolder = rememberSaveableStateHolder()
    val haptics = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme
    val monoLabel = MaterialTheme.typography.labelSmall.copy(
        fontFamily = FontFamily.Monospace,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.08.em,
        fontWeight = FontWeight.Medium,
    )
    val stateText = if (expanded) {
        tr6("Déplié", "Expanded", "Rozwinięte", "Розгорнуто", "Desplegado", "Aufgeklappt")
    } else {
        tr6("Replié", "Collapsed", "Zwinięte", "Згорнуто", "Plegado", "Zugeklappt")
    }
    val actionText = if (expanded) {
        tr6("Replier", "Collapse", "Zwiń", "Згорнути", "Plegar", "Zuklappen")
    } else {
        tr6("Déplier", "Expand", "Rozwiń", "Розгорнути", "Desplegar", "Aufklappen")
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable(
                    role = Role.Button,
                    onClickLabel = actionText,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        expanded = !expanded
                    },
                )
                .semantics(mergeDescendants = true) { stateDescription = stateText }
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (eyebrow.isNotBlank()) Text(eyebrow, style = monoLabel, color = colors.onSurfaceVariant)
                Text(
                    title,
                    style = if (eyebrow.isBlank()) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall,
                    color = colors.onSurface,
                    modifier = Modifier.semantics { heading() },
                )
                if (!expanded && summary.isNotBlank()) {
                    Text(
                        summary,
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            Icon(
                imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
            )
        }
        if (keepContent) {
            var opened by rememberSaveable(eyebrow, title) { mutableStateOf(initiallyExpanded) }
            if (expanded) opened = true
            if (opened) {
                KeptContent(visible = expanded, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) { content() }
                }
            }
        } else if (LocalReduceMotion.current) {
            if (expanded) {
                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                    saveableStateHolder.SaveableStateProvider("contenu") { content() }
                }
            }
        } else {
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                    saveableStateHolder.SaveableStateProvider("contenu") { content() }
                }
            }
        }
    }
}

/**
 * Comparaison prospective fin de cycle (J-7..J-1) vs début de cycle (J+4..J+10) sur >= 2 cycles complets.
 * Strictement descriptive : ne pose jamais de diagnostic de SPM ou de TDPM.
 */
@Composable
fun ProspectivePremenstrualSection(
    logs: List<DayLog>,
    today: LocalDate,
    onArticle: ((String) -> Unit)?,
    showHeader: Boolean = true,
) {
    val summary = remember(logs, today) {
        ClinicalReportAnalyzer.prospectivePremenstrual(logs, today)
    }
    if (summary.evaluatedCycles < ClinicalReportAnalyzer.MIN_CYCLES_FOR_PATTERN) return
    if (!summary.meetsTwoCyclePattern && summary.recurringMoods.isEmpty() && summary.recurringSymptoms.isEmpty()) return

    val colors = MaterialTheme.colorScheme
    val monoLabel = MaterialTheme.typography.labelSmall.copy(
        fontFamily = FontFamily.Monospace,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.08.em,
        fontWeight = FontWeight.Medium,
    )
    val monoValue = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace).tabular()

    val prePercent = if (summary.totalPremenstrualLoggedDays == 0) 0
    else (summary.totalPremenstrualAffectedDays * 100) / summary.totalPremenstrualLoggedDays
    val follPercent = if (summary.totalFollicularLoggedDays == 0) 0
    else (summary.totalFollicularAffectedDays * 100) / summary.totalFollicularLoggedDays

    val preLabel = tr6("FIN DE CYCLE (J-7 À J-1)", "LATE CYCLE (D-7 TO D-1)", "KONIEC CYKLU (D-7 DO D-1)", "КІНЕЦЬ ЦИКЛУ (Д-7 ДО Д-1)", "FIN DEL CICLO (D-7 A D-1)", "ZYKLUSENDE (T-7 BIS T-1)")
    val follLabel = tr6("DÉBUT (J+4 À J+10)", "EARLY (D+4 TO D+10)", "POCZĄTEK (D+4 DO D+10)", "ПОЧАТОК (Д+4 ДО Д+10)", "INICIO (D+4 A D+10)", "BEGINN (T+4 BIS T+10)")

    val chartDescription = tr6(
        "Comparaison sur ${summary.evaluatedCycles} cycles : fin de cycle ${summary.totalPremenstrualAffectedDays} jours marqués sur ${summary.totalPremenstrualLoggedDays} saisis ($prePercent %) ; début de cycle ${summary.totalFollicularAffectedDays} sur ${summary.totalFollicularLoggedDays} ($follPercent %).",
        "Comparison across ${summary.evaluatedCycles} cycles: late cycle ${summary.totalPremenstrualAffectedDays} affected days out of ${summary.totalPremenstrualLoggedDays} logged ($prePercent%); early cycle ${summary.totalFollicularAffectedDays} out of ${summary.totalFollicularLoggedDays} ($follPercent%).",
        "Porównanie z ${summary.evaluatedCycles} cykli: koniec cyklu ${summary.totalPremenstrualAffectedDays} z ${summary.totalPremenstrualLoggedDays} zapisanych dni ($prePercent%); początek ${summary.totalFollicularAffectedDays} z ${summary.totalFollicularLoggedDays} ($follPercent%).",
        "Порівняння за ${summary.evaluatedCycles} циклів: кінець циклу ${summary.totalPremenstrualAffectedDays} із ${summary.totalPremenstrualLoggedDays} записаних днів ($prePercent%); початок ${summary.totalFollicularAffectedDays} із ${summary.totalFollicularLoggedDays} ($follPercent%).",
        "Comparación en ${summary.evaluatedCycles} ciclos: fin de ciclo ${summary.totalPremenstrualAffectedDays} de ${summary.totalPremenstrualLoggedDays} días registrados ($prePercent %); inicio ${summary.totalFollicularAffectedDays} de ${summary.totalFollicularLoggedDays} ($follPercent %).",
        "Vergleich über ${summary.evaluatedCycles} Zyklen: Zyklusende ${summary.totalPremenstrualAffectedDays} von ${summary.totalPremenstrualLoggedDays} erfassten Tagen ($prePercent %); Beginn ${summary.totalFollicularAffectedDays} von ${summary.totalFollicularLoggedDays} ($follPercent %).",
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
                    tr6("SUIVI PROSPECTIF", "PROSPECTIVE LOG", "ZAPIS PROSPEKTYWNY", "ПРОСПЕКТИВНИЙ ОБЛІК", "SEGUIMIENTO PROSPECTIVO", "PROSPEKTIVES PROTOKOLL"),
                    style = monoLabel,
                    color = colors.onSurfaceVariant,
                )
                Text(
                    tr6(
                        "Comparaison fin et début de cycle",
                        "Late vs early cycle comparison",
                        "Porównanie końca i początku cyklu",
                        "Порівняння кінця й початку циклу",
                        "Comparación fin e inicio del ciclo",
                        "Vergleich Zyklusende und Beginn",
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.onSurface,
                    modifier = Modifier.semantics { heading() },
                )
            }

            val largeFont = LocalDensity.current.fontScale >= 1.3f
            // Instrument Canvas plat : barre pleine (fin de cycle) vs barre contourée (début de cycle) pour ne jamais dépendre de la couleur seule.
            Column(
                modifier = Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = chartDescription },
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (largeFont) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(preLabel, style = monoLabel, color = colors.onSurfaceVariant)
                        Text("${summary.totalPremenstrualAffectedDays}/${summary.totalPremenstrualLoggedDays} ($prePercent %)", style = monoValue, color = colors.onSurface)
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(preLabel, style = monoLabel, color = colors.onSurfaceVariant, modifier = Modifier.weight(1f))
                        Text("${summary.totalPremenstrualAffectedDays}/${summary.totalPremenstrualLoggedDays} ($prePercent %)", style = monoValue, color = colors.onSurface)
                    }
                }
                Canvas(modifier = Modifier.fillMaxWidth().height(16.dp)) {
                    val fraction = (prePercent / 100f).coerceIn(0f, 1f)
                    drawRect(color = colors.onSurface.copy(alpha = 0.08f), size = size)
                    if (fraction > 0f) {
                        drawRect(color = colors.primary, size = Size(size.width * fraction, size.height))
                    }
                }
                if (largeFont) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(follLabel, style = monoLabel, color = colors.onSurfaceVariant)
                        Text("${summary.totalFollicularAffectedDays}/${summary.totalFollicularLoggedDays} ($follPercent %)", style = monoValue, color = colors.onSurface)
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(follLabel, style = monoLabel, color = colors.onSurfaceVariant, modifier = Modifier.weight(1f))
                        Text("${summary.totalFollicularAffectedDays}/${summary.totalFollicularLoggedDays} ($follPercent %)", style = monoValue, color = colors.onSurface)
                    }
                }
                Canvas(modifier = Modifier.fillMaxWidth().height(16.dp)) {
                    val fraction = (follPercent / 100f).coerceIn(0f, 1f)
                    drawRect(color = colors.onSurface.copy(alpha = 0.08f), size = size)
                    if (fraction > 0f) {
                        val w = size.width * fraction
                        drawRect(color = colors.surface, size = Size(w, size.height))
                        drawRect(
                            color = colors.primary,
                            topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                            size = Size((w - 2.dp.toPx()).coerceAtLeast(1f), size.height - 2.dp.toPx()),
                            style = Stroke(width = 1.5.dp.toPx()),
                        )
                    }
                }
            }

            if (summary.recurringMoods.isNotEmpty() || summary.recurringSymptoms.isNotEmpty()) {
                val items = summary.recurringMoods.map { "${it.first.label} (${it.second}/${summary.evaluatedCycles})" } +
                    summary.recurringSymptoms.map { "${it.first.label} (${it.second}/${summary.evaluatedCycles})" }
                Text(
                    items.joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium.tabular(),
                    color = colors.onSurface,
                )
            }

            val noteText = if (summary.meetsTwoCyclePattern) {
                tr6(
                    "Contraste répété dans ${summary.cyclesWithLutealContrast} sur ${summary.evaluatedCycles} cycles évalués. Utile pour en parler en consultation (pas un diagnostic).",
                    "Repeated contrast in ${summary.cyclesWithLutealContrast} of ${summary.evaluatedCycles} evaluated cycles. Useful to discuss at an appointment (not a diagnosis).",
                    "Powtarzalna różnica w ${summary.cyclesWithLutealContrast} z ${summary.evaluatedCycles} ocenionych cykli. Przydatne na wizycie (nie jest to diagnoza).",
                    "Повторюваний контраст у ${summary.cyclesWithLutealContrast} з ${summary.evaluatedCycles} оцінених циклів. Корисно для консультації (це не діагноз).",
                    "Contraste repetido en ${summary.cyclesWithLutealContrast} de ${summary.evaluatedCycles} ciclos evaluados. Útil para consulta (no es un diagnóstico).",
                    "Wiederholter Unterschied in ${summary.cyclesWithLutealContrast} von ${summary.evaluatedCycles} ausgewerteten Zyklen. Hilfreich fürs Arztgespräch (keine Diagnose).",
                )
            } else {
                tr6(
                    "Observation sur ${summary.evaluatedCycles} cycles complets. Seuls les jours effectivement saisis sont comptés. Ce n'est pas un diagnostic médical.",
                    "Observation across ${summary.evaluatedCycles} complete cycles. Only logged days are counted. This is not a medical diagnosis.",
                    "Obserwacja z ${summary.evaluatedCycles} pełnych cykli. Liczą się tylko zapisane dni. To nie jest diagnoza medyczna.",
                    "Спостереження за ${summary.evaluatedCycles} повних циклів. Враховуються лише записані дні. Це не медичний діагноз.",
                    "Observación sobre ${summary.evaluatedCycles} ciclos completos. Solo cuentan los días registrados. No es un diagnóstico médico.",
                    "Beobachtung über ${summary.evaluatedCycles} vollständige Zyklen. Nur erfasste Tage zählen. Keine medizinische Diagnose.",
                )
            }
            Text(noteText, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)

            if (onArticle != null) {
                TextButton(
                    onClick = { onArticle("spm") },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(tr6("Lire plus", "Read more", "Czytaj więcej", "Читати далі", "Leer más", "Mehr lesen"))
                }
            }
        }
    }
}
