package fr.lunaison.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.lunaison.core.content.InsightTexts
import fr.lunaison.core.cycle.CycleAlerts
import fr.lunaison.core.cycle.CycleInsights
import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.cycle.PregnancyCalculator
import fr.lunaison.core.cycle.TermConvention
import fr.lunaison.core.designsystem.ChoiceChips
import fr.lunaison.core.designsystem.LunaButton
import fr.lunaison.core.designsystem.LunaButtonStyle
import fr.lunaison.core.designsystem.LunaCard
import fr.lunaison.core.designsystem.SectionTitle
import fr.lunaison.core.model.CervicalMucus
import fr.lunaison.core.model.IntimacyKind
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.PillStatus
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.tr
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import fr.lunaison.core.model.minusDays

/** Rubriques personnalisables pouvant être incluses ou masquées lors du bilan médical. */
enum class ReportSection(
    private val fr: String,
    private val en: String,
    private val pl: String,
    private val uk: String,
    private val es: String,
    private val de: String,
) {
    OVERVIEW("Synthèse & FIGO", "Overview & FIGO", "Podsumowanie", "Підсумок", "Resumen y FIGO", "Übersicht"),
    CYCLES_HISTORY("Historique des cycles", "Cycles history", "Historia cykli", "Історія циклів", "Historial de ciclos", "Zyklushistorie"),
    PAIN_AND_ENDOMETRIOSIS("Douleurs & endométriose", "Pain & endometriosis", "Ból i endometrioza", "Біль та ендометріоз", "Dolor y endometriosis", "Schmerzen & Endometriose"),
    SYMPTOMS_AND_MOODS("Symptômes par phase", "Symptoms by phase", "Objawy według faz", "Симптоми за фазами", "Síntomas por fase", "Symptome je Phase"),
    MEDICATIONS("Traitements & pilule", "Medications & pill", "Leki i antykoncepcja", "Ліки та контрацепція", "Tratamiento y píldora", "Medikamente & Pille"),
    WEIGHT("Poids", "Weight", "Waga", "Вага", "Peso", "Gewicht"),
    OVULATION_SIGNS("Glaire & température", "Mucus & temp", "Śluz i temperatura", "Слиз і температура", "Moco y temperatura", "Schleim & Basaltemp."),
    INTIMACY("Vie intime", "Intimacy", "Życie intymne", "Інтимне життя", "Vida íntima", "Intimität"),
    NOTES("Notes personnelles", "Personal notes", "Notatki osobiste", "Особисті нотатки", "Notas personales", "Persönliche Notizen"),
    ALERTS("Points d'attention", "Points of attention", "Ważne uwagi", "Важливі моменти", "Puntos de atención", "Wichtige Hinweise"),
    ;

    val label: String get() = tr(fr, en, pl, uk, es, de)
}

/**
 * Bilan de santé complet et personnalisable à montrer ou partager avec un médecin, un gynécologue ou une sage-femme.
 * Permet de sélectionner les rubriques à inclure avant la consultation pour respecter l'intimité de la patiente.
 */
@Composable
fun HealthReportScreen(
    state: AppState,
    onBack: () -> Unit,
    onSaveDraft: (fr.lunaison.core.data.ConsultationDraft) -> Unit = {},
) {
    val cycle = state.cycle as? CycleState.Known
    val ageGroup = state.settings.baseline.ageGroup
    // Mode grossesse : le bilan mentionne le terme et ne retient que les signaux de grossesse.
    val pregnancy = remember(state.settings.pregnancyMode, state.settings.pregnancyLmpDate, state.today) {
        state.settings.pregnancyLmpDate
            ?.takeIf { state.settings.pregnancyMode }
            ?.let { PregnancyCalculator.calculate(it, state.today, TermConvention.forCurrentLanguage()) }
    }
    val paused = state.settings.pausePredictions
    // Conservés à la rotation, propres à chaque profil.
    var journalDays by key(state.activeProfileId) { rememberSaveable { mutableStateOf(90) } }
    val report = remember(journalDays, state.logs, cycle, ageGroup, pregnancy, paused, state.recordedBleeding, state.today, state.alerts) {
        cycle?.let { CycleInsights.healthReport(state.logs, it, ageGroup, journalDays) }?.let { base ->
            when {
                pregnancy != null -> base.copy(
                    alerts = CycleAlerts.evaluatePregnancy(pregnancy.lmpDate, state.logs, state.today),
                    pregnancy = pregnancy,
                    predictionsPaused = true,
                )
                // Pause hors grossesse (attente du retour des règles) : ni jour du cycle ni alerte de cycle.
                paused -> base.copy(alerts = emptyList(), predictionsPaused = true)
                state.recordedBleeding != null -> base.copy(
                    overview = null,
                    phasePatterns = emptyList(),
                    recordedBleeding = state.recordedBleeding,
                    recordedMarkers = state.recordedBleeding.markers(ageGroup),
                    alerts = state.alerts,
                )
                else -> base
            }
        }
    }
    val context = rememberPlatformContext()
    val scope = rememberCoroutineScope()
    var exportError by remember { mutableStateOf<String?>(null) }
    var exporting by remember { mutableStateOf(false) }
    // « Télécharger » : enregistre le PDF dans un dossier choisi, en plus du partage (absent quand le partage le propose déjà).
    val savePdf = rememberHealthReportPdfSaver { success ->
        if (success) {
            showToast(context, tr(fr = "PDF enregistré.", en = "PDF saved.", pl = "Zapisano PDF.", uk = "PDF збережено.", es = "PDF guardado.", de = "PDF gespeichert."))
        } else {
            exportError = tr(
                fr = "Impossible d'enregistrer le PDF.",
                en = "Could not save the PDF.",
                pl = "Nie udało się zapisać pliku PDF.",
                uk = "Не вдалося зберегти PDF.",
                es = "No se pudo guardar el PDF.",
                de = "Das PDF konnte nicht gespeichert werden.",
            )
        }
    }

    val journalLogs = remember(state.logs, state.today, journalDays) {
        state.logs.filter { it.date in state.today.minusDays(journalDays - 1)..state.today }
    }

    var selectedSectionNames by key(state.activeProfileId) {
        rememberSaveable {
            val defaults = ConsultationPurpose.fromName(state.settings.consultation.purpose).sections()
            mutableStateOf(defaults.joinToString(",") { it.name })
        }
    }
    val selectedSections = remember(selectedSectionNames) {
        selectedSectionNames.split(',')
            .mapNotNull { name -> ReportSection.entries.firstOrNull { it.name == name } }
            .toSet()
    }

    Column(Modifier.fillMaxSize()) {
    Box(Modifier.weight(1f)) {
    Page {
        PageTitle(
            tr(fr = "Bilan de santé", en = "Health report", pl = "Raport medyczny", uk = "Медичний звіт", es = "Informe médico", de = "Arztbericht"),
            onBack = onBack,
            subtitle = ReportText.subtitle(),
        )

        ConsultationPreparation(state.activeProfileId, state.settings.consultation, onSaveDraft) {
            selectedSectionNames = it.joinToString(",") { section -> section.name }
        }
        if (cycle == null || report == null) {
            LunaCard {
                Text(
                    tr(
                        fr = "Notez vos prochaines règles pour générer votre bilan de santé complet.",
                        en = "Log your periods to generate your complete health report.",
                        pl = "Zapisz kolejne miesiączki, aby wygenerować pełny raport medyczny.",
                        uk = "Позначте наступні менструації, щоб створити повний медичний звіт.",
                        es = "Registra tus próximas menstruaciones para generar tu informe médico completo.",
                        de = "Trage deine nächsten Perioden ein, um deinen vollständigen Arztbericht zu erstellen.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            return@Page
        }

        val recordedBleeding = report.recordedBleeding

        DisclosureSection(
            eyebrow = tr6("PERSONNALISER", "CUSTOMIZE", "DOSTOSUJ", "НАЛАШТУВАТИ", "PERSONALIZAR", "ANPASSEN"),
            title = tr6(
                "Période et rubriques incluses",
                "Period and included sections",
                "Okres i wybrane sekcje",
                "Період і вибрані розділи",
                "Período y secciones incluidas",
                "Zeitraum und enthaltene Abschnitte",
            ),
            summary = "${Format.days(journalDays)} · ${selectedSections.size}/${ReportSection.entries.size}",
            initiallyExpanded = false,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    tr6("Période du journal", "Journal period", "Okres dziennika", "Період щоденника", "Período del diario", "Tagebuchzeitraum"),
                    style = MaterialTheme.typography.titleSmall,
                )
                ChoiceChips(
                    options = listOf(30, 60, 90),
                    label = { Format.days(it) },
                    isSelected = { it == journalDays },
                    onToggle = { journalDays = it },
                )
                Text(
                    tr6(
                        "Les cycles, les tendances par phase et les alertes utilisent toujours leur historique.",
                        "Cycles, phase patterns and alerts still use their own history.",
                        "Cykle, wzorce faz i alerty nadal korzystają z własnej historii.",
                        "Цикли, тенденції за фазами й попередження зберігають власну історію.",
                        "Los ciclos, las tendencias por fase y las alertas conservan su propio historial.",
                        "Zyklen, Phasenmuster und Hinweise nutzen weiterhin ihren eigenen Verlauf.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    tr(
                        fr = "Cochez les rubriques à afficher et exporter selon ce que vous souhaitez partager avec votre soignant :",
                        en = "Choose the categories to display and export according to what you wish to share with your clinician:",
                        pl = "Zaznacz rubryki do wyświetlenia i wyeksportowania, zależnie od tego, czym chcesz podzielić się z personelem medycznym:",
                        uk = "Позначте розділи для показу та експорту залежно від того, чим ви хочете поділитися з медичним працівником:",
                        es = "Marca las secciones que quieres mostrar y exportar según lo que desees compartir con tu profesional sanitario:",
                        de = "Wähle die Rubriken aus, die angezeigt und exportiert werden sollen, je nachdem, was du mit deiner behandelnden Person teilen möchtest:",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                ChoiceChips(
                    options = ReportSection.entries,
                    label = { it.label },
                    isSelected = { it in selectedSections },
                    onToggle = { section ->
                        val updated = if (section in selectedSections) selectedSections - section else selectedSections + section
                        selectedSectionNames = updated.joinToString(",") { it.name }
                    },
                )
            }
        }

        if (ReportSection.OVERVIEW in selectedSections) LunaCard(container = MaterialTheme.colorScheme.primaryContainer) {
            Text(
                tr(
                    fr = "Situation au ${Format.dayMonth(report.generatedOn)}",
                    en = "Status as of ${Format.dayMonth(report.generatedOn)}",
                    pl = "Stan na dzień ${Format.dayMonth(report.generatedOn)}",
                    uk = "Стан на ${Format.dayMonth(report.generatedOn)}",
                    es = "Situación al ${Format.dayMonth(report.generatedOn)}",
                    de = "Stand: ${Format.dayMonth(report.generatedOn)}",
                ),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            if (recordedBleeding != null) {
                Bullet(RecordedBleedingText.latestStart(recordedBleeding))
            } else if (report.predictionsPaused) {
                Bullet(
                    tr(
                        fr = "Début des dernières règles : ${Format.dayMonth(report.lastPeriodStart)}",
                        en = "Last period start: ${Format.dayMonth(report.lastPeriodStart)}",
                        pl = "Początek ostatniej miesiączki: ${Format.dayMonth(report.lastPeriodStart)}",
                        uk = "Початок останньої менструації: ${Format.dayMonth(report.lastPeriodStart)}",
                        es = "Inicio de la última regla: ${Format.dayMonth(report.lastPeriodStart)}",
                        de = "Beginn der letzten Periode: ${Format.dayMonth(report.lastPeriodStart)}",
                    ),
                )
            } else Bullet(
                tr(
                    fr = "Début des dernières règles : ${Format.dayMonth(report.lastPeriodStart)} (jour ${report.dayOfCycle} du cycle)",
                    en = "Last period start: ${Format.dayMonth(report.lastPeriodStart)} (cycle day ${report.dayOfCycle})",
                    pl = "Początek ostatniej miesiączki: ${Format.dayMonth(report.lastPeriodStart)} (dzień cyklu: ${report.dayOfCycle})",
                    uk = "Початок останньої менструації: ${Format.dayMonth(report.lastPeriodStart)} (день циклу: ${report.dayOfCycle})",
                    es = "Inicio de la última regla: ${Format.dayMonth(report.lastPeriodStart)} (día ${report.dayOfCycle} del ciclo)",
                    de = "Beginn der letzten Periode: ${Format.dayMonth(report.lastPeriodStart)} (Zyklustag ${report.dayOfCycle})",
                ),
            )
            report.pregnancy?.let { status ->
                Bullet(pregnancyWeeksLabelFull(status))
                Bullet(pregnancyReportDetail(status))
            }
            if (report.spottingCount > 0) {
                Bullet(
                    ReportText.labelValue(
                        "${ReportText.spotting()} (${ReportText.lastDays(journalDays)})",
                        Format.days(report.spottingCount),
                    ),
                )
            }
        }

        val overview = report.overview
        val completeness = remember(state.logs, report.generatedOn, journalDays) {
            fr.lunaison.core.cycle.ClinicalReportAnalyzer.completeness(state.logs, report.generatedOn, journalDays)
        }
        val variability = remember(state.logs, ageGroup, report.generatedOn, report.predictionsPaused, report.pregnancy) {
            if (ageGroup == fr.lunaison.core.model.AgeGroup.ADULT && !report.predictionsPaused && report.pregnancy == null) {
                fr.lunaison.core.cycle.CycleVariabilityAnalyzer.analyze(
                    state.logs,
                    ageGroup,
                    report.generatedOn,
                    fr.lunaison.core.cycle.CycleVariabilityAnalyzer.EXTENDED_WINDOW,
                )
            } else {
                null
            }
        }
        val painImpact = remember(journalLogs) {
            fr.lunaison.core.cycle.ClinicalReportAnalyzer.functionalPainImpact(journalLogs)
        }
        val prospective = remember(state.logs, report.generatedOn, report.predictionsPaused, report.pregnancy) {
            if (!report.predictionsPaused && report.pregnancy == null) {
                fr.lunaison.core.cycle.ClinicalReportAnalyzer.prospectivePremenstrual(state.logs, report.generatedOn)
            } else {
                null
            }
        }
        if (ReportSection.OVERVIEW in selectedSections && overview != null) {
            SectionTitle(ReportText.overviewTitle())
            LunaCard {
                InsightTexts.overviewLines(overview).forEach { Bullet(it) }
                if (completeness.loggedDays > 0) {
                    Bullet(
                        ReportText.labelValue(
                            tr6(
                                "Complétude du journal",
                                "Journal completeness",
                                "Kompletność dziennika",
                                "Повнота щоденника",
                                "Completitud del diario",
                                "Vollständigkeit des Tagebuchs",
                            ),
                            "${completeness.loggedDays}/${completeness.windowDays} (${completeness.coveragePercent} %)",
                        ),
                    )
                    Text(
                        tr6(
                            "Un jour sans saisie ne signifie pas absence de symptôme.",
                            "A day without an entry does not mean no symptoms occurred.",
                            "Dzień bez wpisu nie oznacza braku objawów.",
                            "День без запису не означає відсутність симптомів.",
                            "Un día sin registro no significa ausencia de síntomas.",
                            "Ein Tag ohne Eintrag bedeutet nicht, dass keine Symptome vorlagen.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Bullet(
                    if (overview.withinReferences) ReportText.referencesWithin() else ReportText.referencesOutside(),
                )
            }
        }

        if (ReportSection.CYCLES_HISTORY in selectedSections && recordedBleeding != null) {
            RecordedBleedingCard(recordedBleeding, markers = report.recordedMarkers)
            if (variability != null && (variability.hasStrawEarlyMarker || variability.hasStrawLateMarker)) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    strawReportBlocks(variability).forEach { block ->
                        when (block) {
                            is ReportBlock.Rows -> block.rows.forEach { (k, v) -> Bullet(ReportText.labelValue(k, v)) }
                            is ReportBlock.Paragraph -> Text(
                                block.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            else -> Unit
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        } else if (ReportSection.CYCLES_HISTORY in selectedSections && overview != null) {
            SectionTitle(ReportText.cyclesHistoryTitle())
            LunaCard {
                overview.records.reversed().forEach { rec ->
                    val periodPart = rec.periodLength?.let {
                        tr(
                            fr = ", règles de ${Format.days(it)}",
                            en = ", period ${Format.days(it)}",
                            pl = "; czas trwania miesiączki: ${Format.days(it)}",
                            uk = "; тривалість менструації: ${Format.days(it)}",
                            es = "; duración de la regla: ${Format.days(it)}",
                            de = "; Blutungsdauer: ${Format.days(it)}",
                        )
                    }.orEmpty()
                    val painPart = if (rec.painDays > 0) {
                        tr(
                            fr = ", douleur gênante/forte : ${Format.days(rec.painDays)}",
                            en = ", bothersome/severe pain: ${Format.days(rec.painDays)}",
                            pl = "; ból dokuczliwy lub silny: ${Format.days(rec.painDays)}",
                            uk = "; помірний або сильний біль: ${Format.days(rec.painDays)}",
                            es = "; dolor molesto o fuerte: ${Format.days(rec.painDays)}",
                            de = "; mäßige oder starke Schmerzen: ${Format.days(rec.painDays)}",
                        )
                    } else {
                        ""
                    }
                    Bullet(
                        tr(
                            fr = "Début le ${Format.dayMonth(rec.start)} : cycle de ${Format.days(rec.length)}$periodPart$painPart",
                            en = "Started ${Format.dayMonth(rec.start)}: ${Format.days(rec.length)} cycle$periodPart$painPart",
                            pl = "Początek ${Format.dayMonth(rec.start)}: długość cyklu ${Format.days(rec.length)}$periodPart$painPart",
                            uk = "Початок ${Format.dayMonth(rec.start)}: тривалість циклу ${Format.days(rec.length)}$periodPart$painPart",
                            es = "Inicio el ${Format.dayMonth(rec.start)}: ciclo de ${Format.days(rec.length)}$periodPart$painPart",
                            de = "Beginn ${Format.dayMonth(rec.start)}: Zykluslänge ${Format.days(rec.length)}$periodPart$painPart",
                        ),
                    )
                }
                strawReportBlocks(variability).forEach { block ->
                    when (block) {
                        is ReportBlock.Rows -> block.rows.forEach { (k, v) -> Bullet(ReportText.labelValue(k, v)) }
                        is ReportBlock.Paragraph -> Text(
                            block.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        else -> Unit
                    }
                }
            }
        }

        if (ReportSection.PAIN_AND_ENDOMETRIOSIS in selectedSections) {
            val severePainDays = journalLogs.count { it.pain == Pain.SEVERE }
            val moderatePainDays = journalLogs.count { it.pain == Pain.MODERATE }
            val pelvicPainDays = journalLogs.count { Symptom.PELVIC_PAIN in it.symptoms }
            val dyspareuniaDays = journalLogs.count { Symptom.DYSPAREUNIA in it.symptoms }
            val digestivePainDays = journalLogs.count { Symptom.DIGESTIVE_PAIN in it.symptoms }
            val urinaryPainDays = journalLogs.count { Symptom.URINARY_PAIN in it.symptoms }
            val radiatingPainDays = journalLogs.count { Symptom.RADIATING_PAIN in it.symptoms }
            val crampsDays = journalLogs.count { Symptom.CRAMPS in it.symptoms }
            val details = painDetailCounts(journalLogs).filter { it.first.painGroup != fr.lunaison.core.model.PainDetailGroup.IMPACT }
            val hasPainData = details.isNotEmpty() || painImpact.hasImpact || severePainDays > 0 || moderatePainDays > 0 || pelvicPainDays > 0 ||
                dyspareuniaDays > 0 || digestivePainDays > 0 || urinaryPainDays > 0 ||
                radiatingPainDays > 0 || crampsDays > 0

            if (hasPainData) {
                SectionTitle(
                    tr(
                        fr = "Repères douleurs & endométriose ($journalDays derniers jours)",
                        en = "Pain & endometriosis indicators (last $journalDays days)",
                        pl = "Wskaźniki bólu i endometriozy (ostatnie $journalDays dni)",
                        uk = "Ознаки болю та ендометріозу (останні $journalDays днів)",
                        es = "Indicadores de dolor y endometriosis (últimos $journalDays días)",
                        de = "Schmerzen und Endometriose-Anhaltspunkte (letzte $journalDays Tage)",
                    ),
                )
                LunaCard {
                    details.forEach { (tag, count) -> Bullet(ReportText.labelValue(tag.label, Format.days(count))) }
                    if (severePainDays > 0 || moderatePainDays > 0) {
                        val totalPainDays = severePainDays + moderatePainDays
                        Bullet(
                            tr(
                                fr = "Douleur gênante ou forte : ${Format.days(totalPainDays)} (dont ${Format.days(severePainDays)} sévère(s))",
                                en = "Bothersome or severe pain: ${Format.days(totalPainDays)} (including ${Format.days(severePainDays)} severe)",
                                pl = "Ból dokuczliwy lub silny: ${Format.days(totalPainDays)} (w tym silny: ${Format.days(severePainDays)})",
                                uk = "Помірний або сильний біль: ${Format.days(totalPainDays)} (з них сильний: ${Format.days(severePainDays)})",
                                es = "Dolor molesto o fuerte: ${Format.days(totalPainDays)} (de los cuales, fuerte: ${Format.days(severePainDays)})",
                                de = "Mäßige oder starke Schmerzen: ${Format.days(totalPainDays)} (davon stark: ${Format.days(severePainDays)})",
                            ),
                        )
                    }
                    if (crampsDays > 0) {
                        Bullet(ReportText.labelValue(ReportText.painCramps(), ReportText.loggedDays(crampsDays)))
                    }
                    if (pelvicPainDays > 0) {
                        Bullet(ReportText.labelValue(ReportText.painPelvic(), ReportText.loggedDays(pelvicPainDays)))
                    }
                    if (dyspareuniaDays > 0) {
                        Bullet(ReportText.labelValue(ReportText.painDyspareunia(), ReportText.loggedDays(dyspareuniaDays)))
                    }
                    if (digestivePainDays > 0) {
                        Bullet(ReportText.labelValue(ReportText.painDigestive(), ReportText.loggedDays(digestivePainDays)))
                    }
                    if (urinaryPainDays > 0) {
                        Bullet(ReportText.labelValue(ReportText.painUrinary(), ReportText.loggedDays(urinaryPainDays)))
                    }
                    if (radiatingPainDays > 0) {
                        Bullet(ReportText.labelValue(ReportText.painRadiating(), ReportText.loggedDays(radiatingPainDays)))
                    }
                    if (painImpact.impactTagCounts.isNotEmpty()) {
                        Text(
                            tr6(
                                "Retentissement sur le quotidien",
                                "Impact on daily life",
                                "Wpływ na codzienność",
                                "Вплив на повсякденність",
                                "Impacto en la vida diaria",
                                "Auswirkung auf den Alltag",
                            ),
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Bullet(
                            ReportText.labelValue(
                                tr6(
                                    "Jours avec retentissement fonctionnel",
                                    "Days with functional impact",
                                    "Dni z wpływem na codzienność",
                                    "Дні із впливом на повсякденність",
                                    "Días con impacto funcional",
                                    "Tage mit Alltagsbeeinträchtigung",
                                ),
                                Format.days(painImpact.impactedDays),
                            ),
                        )
                        painImpact.impactTagCounts.forEach { (tag, count) ->
                            Bullet(ReportText.labelValue(tag.label, Format.days(count)))
                        }
                    }
                    Text(
                        ReportText.painGuidelines(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        val qualifiedProspective = prospective?.takeIf { it.evaluatedCycles >= fr.lunaison.core.cycle.ClinicalReportAnalyzer.MIN_CYCLES_FOR_PATTERN }
        if (ReportSection.SYMPTOMS_AND_MOODS in selectedSections && (report.phasePatterns.isNotEmpty() || qualifiedProspective != null)) {
            SectionTitle(ReportText.symptomsTitle())
            LunaCard {
                report.phasePatterns.forEach { p ->
                    val items = p.symptoms.map { "${ReportText.inline(it.first.label)} (${it.second}/${p.cycles})" } +
                        p.moods.map { "${ReportText.inline(it.first.label)} (${it.second}/${p.cycles})" }
                    Bullet(ReportText.labelValue(Format.phaseName(p.phase), items.joinToString(", ")))
                }
                if (qualifiedProspective != null) {
                    val prePct = if (qualifiedProspective.totalPremenstrualLoggedDays == 0) 0
                    else (qualifiedProspective.totalPremenstrualAffectedDays * 100) / qualifiedProspective.totalPremenstrualLoggedDays
                    val follPct = if (qualifiedProspective.totalFollicularLoggedDays == 0) 0
                    else (qualifiedProspective.totalFollicularAffectedDays * 100) / qualifiedProspective.totalFollicularLoggedDays
                    Bullet(
                        ReportText.labelValue(
                            tr6(
                                "Fin de cycle (J-7 à J-1)",
                                "Late cycle (D-7 to D-1)",
                                "Koniec cyklu (D-7 do D-1)",
                                "Кінець циклу (Д-7 до Д-1)",
                                "Fin de ciclo (D-7 a D-1)",
                                "Zyklusende (T-7 bis T-1)",
                            ),
                            "${qualifiedProspective.totalPremenstrualAffectedDays}/${qualifiedProspective.totalPremenstrualLoggedDays} ($prePct %)",
                        ),
                    )
                    Bullet(
                        ReportText.labelValue(
                            tr6(
                                "Début de cycle (J+4 à J+10)",
                                "Early cycle (D+4 to D+10)",
                                "Początek cyklu (D+4 do D+10)",
                                "Початок циклу (Д+4 до Д+10)",
                                "Inicio de ciclo (D+4 a D+10)",
                                "Zyklusbeginn (T+4 bis T+10)",
                            ),
                            "${qualifiedProspective.totalFollicularAffectedDays}/${qualifiedProspective.totalFollicularLoggedDays} ($follPct %)",
                        ),
                    )
                    Text(
                        tr6(
                            "Observation prospective sur ${qualifiedProspective.evaluatedCycles} cycles complets (${qualifiedProspective.cyclesWithLutealContrast} avec contraste marqué). Non diagnostique.",
                            "Prospective observation across ${qualifiedProspective.evaluatedCycles} complete cycles (${qualifiedProspective.cyclesWithLutealContrast} with clear contrast). Not diagnostic.",
                            "Obserwacja prospektywna z ${qualifiedProspective.evaluatedCycles} pełnych cykli (${qualifiedProspective.cyclesWithLutealContrast} z wyraźną różnicą). Bez diagnozy.",
                            "Проспективне спостереження за ${qualifiedProspective.evaluatedCycles} повних циклів (${qualifiedProspective.cyclesWithLutealContrast} із виразним контрастом). Не діагноз.",
                            "Observación prospectiva en ${qualifiedProspective.evaluatedCycles} ciclos completos (${qualifiedProspective.cyclesWithLutealContrast} con contraste claro). No diagnóstica.",
                            "Prospektive Beobachtung über ${qualifiedProspective.evaluatedCycles} vollständige Zyklen (${qualifiedProspective.cyclesWithLutealContrast} mit deutlichem Unterschied). Nicht diagnostisch.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (ReportSection.MEDICATIONS in selectedSections) {
            val pillTakenCount = journalLogs.count { it.pillStatus == PillStatus.TAKEN || it.medicationTaken }
            val pillMissedCount = journalLogs.count { it.pillStatus == PillStatus.MISSED }
            val medsCount = journalLogs.flatMap { it.medications }.groupingBy { it }.eachCount()
            if (pillTakenCount > 0 || pillMissedCount > 0 || medsCount.isNotEmpty()) {
                SectionTitle(
                    tr(
                        fr = "Contraception & traitements notés ($journalDays j)",
                        en = "Contraception & medications ($journalDays d)",
                        pl = "Antykoncepcja i leki, zapisy ($journalDays dni)",
                        uk = "Контрацепція та ліки, записи ($journalDays днів)",
                        es = "Anticoncepción y tratamientos registrados ($journalDays días)",
                        de = "Verhütung und erfasste Medikamente ($journalDays Tage)",
                    ),
                )
                LunaCard {
                    val medLabel = state.settings.reminders.medicationLabel.trim().ifBlank { ReportText.defaultMedicationLabel() }
                    if (pillTakenCount > 0) Bullet(ReportText.labelValue(medLabel, ReportText.pillTaken(pillTakenCount)))
                    if (pillMissedCount > 0) Bullet(ReportText.labelValue(medLabel, ReportText.pillMissed(pillMissedCount)))
                    medsCount.forEach { (kind, count) ->
                        Bullet(ReportText.labelValue(kind.label, ReportText.loggedDays(count)))
                    }
                }
            }
        }

        if (ReportSection.WEIGHT in selectedSections) {
            val weights = journalLogs.filter { it.weight != null }.sortedByDescending { it.date }
            if (weights.isNotEmpty()) {
                SectionTitle(
                    tr(
                        fr = "Suivi du poids",
                        en = "Weight tracking",
                        pl = "Kontrola wagi",
                        uk = "Контроль ваги",
                        es = "Seguimiento del peso",
                        de = "Gewichtsverlauf",
                    ),
                )
                LunaCard {
                    val latest = weights.first()
                    val latestKg = "${ReportText.decimal(latest.weight!!.toDouble())} ${ReportText.kg()}"
                    Bullet(
                        tr(
                            fr = "Dernier poids noté le ${Format.dayMonth(latest.date)} : $latestKg",
                            en = "Last weight on ${Format.dayMonth(latest.date)}: $latestKg",
                            pl = "Ostatnia zapisana waga (${Format.dayMonth(latest.date)}): $latestKg",
                            uk = "Остання записана вага (${Format.dayMonth(latest.date)}): $latestKg",
                            es = "Último peso registrado el ${Format.dayMonth(latest.date)}: $latestKg",
                            de = "Zuletzt erfasstes Gewicht am ${Format.dayMonth(latest.date)}: $latestKg",
                        ),
                    )
                    if (weights.size > 1) {
                        val min = weights.minOf { it.weight!! }
                        val max = weights.maxOf { it.weight!! }
                        Bullet(ReportText.labelValue(ReportText.weightRange(journalDays), ReportText.weightRangeValue(min.toDouble(), max.toDouble(), weights.size)))
                    }
                }
            }
        }

        if (ReportSection.OVULATION_SIGNS in selectedSections) {
            val mucusDays = journalLogs.filter { it.mucus != null || it.mucusFeeling != null }
            val tempDays = journalLogs.filter { it.basalTemperature != null }
            if (mucusDays.isNotEmpty() || tempDays.isNotEmpty()) {
                SectionTitle(
                    tr(
                        fr = "Signes d'ovulation (glaire et température)",
                        en = "Ovulation signs (mucus & temp)",
                        pl = "Objawy owulacji (śluz szyjkowy i temperatura)",
                        uk = "Ознаки овуляції (цервікальний слиз і температура)",
                        es = "Signos de ovulación (moco cervical y temperatura)",
                        de = "Ovulationszeichen (Zervixschleim und Temperatur)",
                    ),
                )
                LunaCard {
                    if (mucusDays.isNotEmpty()) {
                        Bullet(ReportText.labelValue(ReportText.mucusObservations(), Format.days(mucusDays.size)))
                        val unusualDays = mucusDays.count { it.mucus == CervicalMucus.UNUSUAL }
                        if (unusualDays > 0) Bullet(ReportText.labelValue(ReportText.unusualDischarge(), Format.days(unusualDays)))
                    }
                    if (tempDays.isNotEmpty()) {
                        val avg = tempDays.map { it.basalTemperature!! }.average()
                        Bullet(ReportText.labelValue(ReportText.basalTemperature(), ReportText.basalTemperatureValue(tempDays.size, avg)))
                    }
                }
            }
        }

        if (ReportSection.INTIMACY in selectedSections) {
            val protectedCount = journalLogs.count { IntimacyKind.PROTECTED in it.intimacy }
            val unprotectedCount = journalLogs.count { IntimacyKind.UNPROTECTED in it.intimacy }
            val nonPenetrativeCount = journalLogs.count { IntimacyKind.NON_PENETRATIVE in it.intimacy }
            val totalIntimacy = protectedCount + unprotectedCount + nonPenetrativeCount
            if (totalIntimacy > 0) {
                SectionTitle(
                    tr(
                        fr = "Vie intime notée ($journalDays derniers jours)",
                        en = "Logged intimacy (last $journalDays days)",
                        pl = "Życie intymne, zapisy (ostatnie $journalDays dni)",
                        uk = "Інтимне життя, записи (останні $journalDays днів)",
                        es = "Vida íntima registrada (últimos $journalDays días)",
                        de = "Erfasste Intimität (letzte $journalDays Tage)",
                    ),
                )
                LunaCard {
                    if (protectedCount > 0) Bullet(ReportText.labelValue(ReportText.intimacyProtected(), protectedCount.toString()))
                    if (unprotectedCount > 0) Bullet(ReportText.labelValue(ReportText.intimacyUnprotected(), unprotectedCount.toString()))
                    if (nonPenetrativeCount > 0) Bullet(ReportText.labelValue(ReportText.intimacyNonPenetrative(), nonPenetrativeCount.toString()))
                }
            }
        }

        if (ReportSection.NOTES in selectedSections) {
            val recentNotes = journalLogs.filter { it.note.isNotBlank() }.sortedByDescending { it.date }.take(5)
            val tagCounts = dayTagCounts(journalLogs)
            if (recentNotes.isNotEmpty() || tagCounts.isNotEmpty()) {
                SectionTitle(
                    tr(
                        fr = "Notes personnelles récentes",
                        en = "Recent personal notes",
                        pl = "Ostatnie notatki osobiste",
                        uk = "Останні особисті нотатки",
                        es = "Notas personales recientes",
                        de = "Aktuelle persönliche Notizen",
                    ),
                )
                LunaCard {
                    recentNotes.forEach { log ->
                        Bullet("${Format.dayMonth(log.date)} : ${log.note}")
                    }
                    tagCounts.forEach { (tag, count) ->
                        Bullet(ReportText.labelValue(tag.label, Format.days(count)))
                    }
                }
            }
        }

        if (ReportSection.ALERTS in selectedSections && report.alerts.isNotEmpty()) {
            SectionTitle(ReportText.alertsTitle())
            LunaCard(container = MaterialTheme.colorScheme.secondaryContainer) {
                report.alerts.forEach { alert ->
                    Bullet("${alert.title} : ${alert.message}")
                }
            }
        }

        Muted(
            tr(
                fr = "Ce résumé est généré sur votre téléphone pour faciliter l'échange avec un professionnel de santé. Il ne constitue pas un diagnostic médical.",
                en = "This summary is generated on your phone to help discuss with a healthcare professional. It is not a medical diagnosis.",
                pl = "To podsumowanie jest tworzone na Twoim telefonie, aby ułatwić rozmowę z pracownikiem ochrony zdrowia. Nie stanowi diagnozy medycznej.",
                uk = "Цей підсумок створюється на вашому телефоні, щоб полегшити розмову з медичним працівником. Він не є медичним діагнозом.",
                es = "Este resumen se genera en tu teléfono para facilitar la conversación con un profesional sanitario. No constituye un diagnóstico médico.",
                de = "Diese Zusammenfassung wird auf deinem Smartphone erstellt und erleichtert das Gespräch mit medizinischem Fachpersonal. Sie ist keine medizinische Diagnose.",
            ),
        )
    }
    }
    if (pdfReportAvailable && report != null) {
        // Barre fixe : l'export reste atteignable sans faire défiler tout le bilan.
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
            Column(
                Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    tr(
                        "Une fois enregistré ou partagé, le PDF ne sera plus protégé par Lunaison.",
                        "Once saved or shared, the PDF is outside Lunaison’s protection.",
                        pl = "Po zapisaniu lub udostępnieniu pliku PDF Lunaison nie będzie go już chronić.",
                        uk = "Після збереження або надсилання PDF більше не захищений Lunaison.",
                        es = "Una vez guardado o compartido, el PDF queda fuera de la protección de Lunaison.",
                        de = "Nach dem Speichern oder Teilen ist die PDF nicht mehr durch Lunaison geschützt.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
                exportError?.let { message ->
                    // Erreur affichée en ligne et annoncée par le lecteur d'écran, plutôt qu'un Toast furtif.
                    Text(
                        message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive },
                    )
                }
                LunaButton(
                    if (exporting) {
                        tr(
                            fr = "Création du PDF...",
                            en = "Creating the PDF...",
                            pl = "Tworzenie pliku PDF...",
                            uk = "Створення PDF...",
                            es = "Creando el PDF...",
                            de = "PDF wird erstellt...",
                        )
                    } else {
                        tr(fr = "Exporter en PDF", en = "Export as PDF", pl = "Eksportuj do PDF", uk = "Експортувати в PDF", es = "Exportar a PDF", de = "Als PDF exportieren")
                    },
                    onClick = {
                        if (!exporting) {
                            exporting = true
                            exportError = null
                            val sections = selectedSections
                            val medicationLabel = state.settings.reminders.medicationLabel
                            scope.launch {
                                try {
                                    shareHealthReportPdf(context, report, medicationLabel, state.logs, sections, state.exportProfileName, ageGroup)
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (_: Exception) {
                                    exportError = tr(
                                        fr = "Impossible de créer le PDF.",
                                        en = "Could not create the PDF.",
                                        pl = "Nie udało się utworzyć pliku PDF.",
                                        uk = "Не вдалося створити PDF.",
                                        es = "No se pudo crear el PDF.",
                                        de = "Das PDF konnte nicht erstellt werden.",
                                    )
                                } finally {
                                    exporting = false
                                }
                            }
                        }
                    },
                    icon = Icons.Filled.Share,
                    enabled = !exporting,
                )
                if (savePdf != null) {
                    LunaButton(
                        tr(fr = "Télécharger le PDF", en = "Download the PDF", pl = "Pobierz PDF", uk = "Завантажити PDF", es = "Descargar el PDF", de = "PDF herunterladen"),
                        onClick = {
                            exportError = null
                            savePdf(report, state.settings.reminders.medicationLabel, state.logs, selectedSections, state.exportProfileName, ageGroup)
                        },
                        style = LunaButtonStyle.Outlined,
                        enabled = !exporting,
                    )
                }
            }
        }
    }
    }
}
