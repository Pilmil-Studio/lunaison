package fr.lunaison.ui

import fr.lunaison.core.content.ResearchSources
import fr.lunaison.core.content.Sources
import fr.lunaison.core.cycle.ClinicalReportAnalyzer
import fr.lunaison.core.cycle.CycleOverview
import fr.lunaison.core.cycle.CycleVariabilityAnalyzer
import fr.lunaison.core.cycle.CycleVariabilitySummary
import fr.lunaison.core.cycle.FunctionalPainImpact
import fr.lunaison.core.cycle.HealthReport
import fr.lunaison.core.cycle.JournalCompleteness
import fr.lunaison.core.cycle.ProspectivePremenstrualSummary
import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.CervicalMucus
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.IntimacyKind
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.PainDetailGroup
import fr.lunaison.core.model.PillStatus
import fr.lunaison.core.model.DayTag
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.tr
import kotlinx.datetime.LocalDate

// ---------------------------------------------------------------------------------------------
// Contenu et palette du bilan : partagés entre Android et iOS, testables sur la JVM.
// ---------------------------------------------------------------------------------------------

/** Un chiffre clé de l'encadré « Situation actuelle ». */
data class ReportTile(val value: String, val label: String, val detail: String? = null)

/** Une barre de la liste des douleurs : [days] jours sur la période de [journalDays]. */
data class ReportBar(val label: String, val days: Int, val valueText: String, val journalDays: Int)

/** Une alerte du bilan, titre et explication. */
data class ReportAlert(val title: String, val message: String)

/** Un bloc de contenu à l'intérieur d'une rubrique. */
sealed interface ReportBlock {
    /** Lignes libellé / valeur. */
    data class Rows(val rows: List<Pair<String, String>>) : ReportBlock

    /** Liste à puces. */
    data class Bullets(val items: List<String>) : ReportBlock

    /** Paragraphe de texte ; [muted] pour une remarque secondaire. */
    data class Paragraph(val text: String, val muted: Boolean = false) : ReportBlock

    /** Tableau des cycles, du plus récent au plus ancien, avec une ligne de résumé facultative. */
    data class CycleTable(val headers: List<String>, val rows: List<List<String>>, val summary: String?) : ReportBlock

    /** Libellés avec un nombre de jours aligné à droite et une barre proportionnelle. */
    data class Bars(val bars: List<ReportBar>) : ReportBlock

    /** Encadré d'alerte. */
    data class Alerts(val items: List<ReportAlert>) : ReportBlock
}

/** Une rubrique cochée et non vide. */
data class ReportPart(val section: ReportSection, val title: String, val blocks: List<ReportBlock>)

/** Badge de catégorie affiché dans le périmètre du bilan. */
data class ReportCategoryBadge(val section: ReportSection, val label: String, val hasData: Boolean)

/** Encadré affiché lorsque le suivi vient de commencer (aucun cycle complet ou peu de données). */
data class ReportEarlyTracking(val title: String, val message: String)

/** Couleurs ARGB d'une rubrique du bilan (accent et fond doux). */
internal data class ReportSectionPalette(val accent: Long, val soft: Long)

internal fun reportSectionPalette(section: ReportSection?): ReportSectionPalette = when (section) {
    ReportSection.ALERTS -> ReportSectionPalette(0xFFA8473FL, 0xFFF6DCD6L)
    ReportSection.OVERVIEW -> ReportSectionPalette(0xFF4A2C4FL, 0xFFF1E2EAL)
    ReportSection.CYCLES_HISTORY -> ReportSectionPalette(0xFF5B4B8AL, 0xFFEFEBF7L)
    ReportSection.PAIN_AND_ENDOMETRIOSIS -> ReportSectionPalette(0xFFB84A49L, 0xFFFCE8E6L)
    ReportSection.SYMPTOMS_AND_MOODS -> ReportSectionPalette(0xFF8E4162L, 0xFFF9E8EFL)
    ReportSection.MEDICATIONS -> ReportSectionPalette(0xFF2F6F62L, 0xFFE3F1EDL)
    ReportSection.WEIGHT -> ReportSectionPalette(0xFF3E6482L, 0xFFE6EFF5L)
    ReportSection.OVULATION_SIGNS -> ReportSectionPalette(0xFFA66A2CL, 0xFFFBF0E2L)
    ReportSection.INTIMACY -> ReportSectionPalette(0xFF7A5178L, 0xFFF4EAF3L)
    ReportSection.NOTES -> ReportSectionPalette(0xFF6E5A4FL, 0xFFF4EFEAL)
    null -> ReportSectionPalette(0xFF4A2C4FL, 0xFFF1E2EAL)
}

/** Le bilan prêt à dessiner. */
data class ReportDocument(
    val title: String,
    val subtitle: String,
    val generatedLabel: String,
    val confidentialBadge: String,
    val situationTitle: String,
    val tiles: List<ReportTile>,
    val categoriesTitle: String = "",
    val categoryBadges: List<ReportCategoryBadge> = emptyList(),
    val earlyTracking: ReportEarlyTracking? = null,
    val consultationNotesTitle: String = "",
    /** Rubriques dans l'ordre d'affichage : points d'attention d'abord, puis l'ordre de [ReportSection]. */
    val parts: List<ReportPart>,
    val referencesTitle: String,
    val references: List<String>,
)

internal expect fun formatReportFullDate(date: LocalDate): String
internal expect fun formatReportShortDate(date: LocalDate): String

private const val MAX_NOTE_LENGTH = 600

/**
 * Construit le contenu du bilan : mêmes comptes et mêmes conditions d'affichage que l'écran,
 * uniquement pour les rubriques cochées dans [sections].
 */
fun buildReportDocument(
    report: HealthReport,
    medicationLabel: String,
    logs: List<DayLog>,
    sections: Set<ReportSection>,
    /** Prénom du profil, mentionné dans le titre quand plusieurs personnes sont suivies sur le téléphone. */
    profileName: String? = null,
    ageGroup: AgeGroup = AgeGroup.ADULT,
): ReportDocument {
    val overview = report.overview
    val recordedBleeding = report.recordedBleeding
    val pregnancyStatus = report.pregnancy
    val journalDays = report.journalDays
    val start = report.generatedOn.minusDays(journalDays - 1)
    val journalLogs = logs.filter { it.date in start..report.generatedOn }
    val period = ReportText.lastDays(journalDays)
    val completeness = ClinicalReportAnalyzer.completeness(logs, report.generatedOn, journalDays)
    val variability = if (ageGroup == AgeGroup.ADULT && !report.predictionsPaused && pregnancyStatus == null) {
        CycleVariabilityAnalyzer.analyze(logs, ageGroup, report.generatedOn, CycleVariabilityAnalyzer.EXTENDED_WINDOW)
    } else {
        null
    }
    val painImpact = ClinicalReportAnalyzer.functionalPainImpact(journalLogs)
    val prospective = if (!report.predictionsPaused && pregnancyStatus == null) {
        ClinicalReportAnalyzer.prospectivePremenstrual(logs, report.generatedOn)
    } else {
        null
    }

    val tiles = buildList {
        if (ReportSection.OVERVIEW !in sections) return@buildList
        if (!report.predictionsPaused && recordedBleeding == null) {
            add(
                ReportTile(
                    report.dayOfCycle.toString(),
                    tr(
                        fr = "Jour du cycle",
                        en = "Cycle day",
                        pl = "Dzień cyklu",
                        uk = "День циклу",
                        es = "Día del ciclo",
                        de = "Zyklustag",
                    ),
                ),
            )
        }
        if (recordedBleeding == null) {
            add(ReportTile(Format.dayMonth(report.lastPeriodStart), ReportText.lastPeriodStart()))
        } else {
            recordedBleeding.periods.lastOrNull()?.let { period ->
                add(ReportTile(Format.dayMonthYear(period.start), ReportText.lastPeriodStart()))
            }
        }
        if (ReportSection.OVERVIEW in sections && overview != null) {
            add(
                ReportTile(
                    Format.days(overview.usualLength),
                    usualCycleLength(),
                    overview.usualPeriodLength?.let {
                        tr(
                            fr = "règles : ${Format.days(it)}",
                            en = "period: ${Format.days(it)}",
                            pl = "miesiączka: ${Format.days(it)}",
                            uk = "менструація: ${Format.days(it)}",
                            es = "menstruación: ${Format.days(it)}",
                            de = "Blutungsdauer: ${Format.days(it)}",
                        )
                    },
                ),
            )
        }
        if (pregnancyStatus != null) {
            add(
                ReportTile(
                    pregnancyWeeksLabel(pregnancyStatus),
                    tr(
                        fr = "Grossesse",
                        en = "Pregnancy",
                        pl = "Ciąża",
                        uk = "Вагітність",
                        es = "Embarazo",
                        de = "Schwangerschaft",
                    ),
                    pregnancyReportDetail(pregnancyStatus),
                ),
            )
        }
        if (report.spottingCount > 0) {
            add(
                ReportTile(
                    Format.days(report.spottingCount),
                    "${ReportText.spotting()} (${ReportText.journalDays(journalDays)})",
                ),
            )
        }
    }

    val parts = ReportSection.entries.filter { it in sections }.mapNotNull { section ->
        when (section) {
            ReportSection.OVERVIEW -> overviewPart(overview, completeness)
            ReportSection.CYCLES_HISTORY -> recordedBleeding?.let { history ->
                val strawBlocks = strawReportBlocks(variability)
                ReportPart(
                    section,
                    RecordedBleedingText.title(),
                    listOf(
                        ReportBlock.Paragraph(RecordedBleedingText.coverage(history)),
                        ReportBlock.Bullets(RecordedBleedingText.details(history) + RecordedBleedingText.periodLines(history)),
                        ReportBlock.Paragraph(RecordedBleedingText.note(), muted = true),
                    ) + report.recordedMarkers?.let { markers ->
                        listOf(
                            ReportBlock.Paragraph(IrregularCycleText.markersTitle()),
                            ReportBlock.Bullets(IrregularCycleText.markerBlock(markers)),
                        )
                    }.orEmpty() + strawBlocks,
                )
            } ?: cyclesHistoryPart(overview, variability)
            ReportSection.PAIN_AND_ENDOMETRIOSIS -> painPart(journalLogs, period, journalDays, painImpact)
            ReportSection.SYMPTOMS_AND_MOODS -> symptomsPart(report, prospective)
            ReportSection.MEDICATIONS -> medicationsPart(medicationLabel, journalLogs, period)
            ReportSection.WEIGHT -> weightPart(journalLogs, period, journalDays)
            ReportSection.OVULATION_SIGNS -> ovulationPart(journalLogs, period)
            ReportSection.INTIMACY -> intimacyPart(journalLogs, period)
            ReportSection.NOTES -> notesPart(journalLogs, period)
            ReportSection.ALERTS -> alertsPart(report)
        }
    }.sortedBy { if (it.section == ReportSection.ALERTS) 0 else 1 }

    val shown = parts.map { it.section }.toSet()
    val categoryBadges = ReportSection.entries
        .filter { it in sections && it in shown }
        .sortedBy { if (it == ReportSection.ALERTS) 0 else 1 }
        .map { section -> ReportCategoryBadge(section, section.label, section in shown) }

    val loggedDays = journalLogs.size
    val earlyTracking = if (recordedBleeding == null && (overview == null || parts.isEmpty())) {
        ReportEarlyTracking(
            title = tr(
                fr = "Début de suivi",
                en = "Early tracking",
                pl = "Początek obserwacji",
                uk = "Початок спостереження",
                es = "Inicio del seguimiento",
                de = "Beginn der Aufzeichnung",
            ),
            message = tr(
                fr = "Suivi récent : $loggedDays jour(s) noté(s) sur les ${journalDays} derniers jours, aucun cycle complet encore clôturé. Les courbes, moyennes et tendances par phase apparaîtront au fil des prochains cycles.",
                en = "Recent tracking: $loggedDays day(s) logged over the last ${journalDays} days, no completed cycle yet. Averages, tables and phase trends will populate over the coming cycles.",
                pl = "Nowa obserwacja: zapisano dni ($loggedDays) w ciągu ostatnich ${journalDays} dni, brak jeszcze pełnego zakończonego cyklu. Średnie i trendy faz pojawią się w kolejnych cyklach.",
                uk = "Нещодавній початок: за останні ${journalDays} днів занотовано днів ($loggedDays), завершених циклів ще немає. Середні показники та тенденції з'являться в наступних циклах.",
                es = "Seguimiento reciente: $loggedDays día(s) registrado(s) en los últimos ${journalDays} días, sin ciclo completo cerrado aún. Las medias y tendencias aparecerán en los próximos ciclos.",
                de = "Kurze Beobachtungsdauer: $loggedDays Tag(e) in den letzten ${journalDays} Tagen erfasst, noch kein vollständiger Zyklus abgeschlossen. Durchschnittswerte und Phasentrends folgen in den nächsten Zyklen.",
            ),
        )
    } else {
        null
    }

    val references = buildList {
        if (ReportSection.CYCLES_HISTORY in shown && recordedBleeding != null) {
            add(Sources.FIGO_2023.label)
            if (report.recordedMarkers != null) {
                add(Sources.FIGO_2018.label)
                add(Sources.ACOG_ADOLESCENTS_2015.label)
            }
        } else if (ReportSection.OVERVIEW in shown || ReportSection.CYCLES_HISTORY in shown) {
            add(Sources.FIGO_2018.label)
            add(Sources.ACOG_ADOLESCENTS_2015.label)
        }
        if (ReportSection.CYCLES_HISTORY in shown && variability != null && (variability.hasStrawEarlyMarker || variability.hasStrawLateMarker)) {
            add(ResearchSources.STRAW10_2012.label)
        }
        if (ReportSection.PAIN_AND_ENDOMETRIOSIS in shown) add(Sources.ESHRE_ENDOMETRIOSIS_2022.label)
        if (ReportSection.SYMPTOMS_AND_MOODS in shown && prospective != null && prospective.evaluatedCycles >= ClinicalReportAnalyzer.MIN_CYCLES_FOR_PATTERN) {
            add(ResearchSources.CPASS_PMDD_2017.label)
        }
    }

    return ReportDocument(
        title = tr(
            fr = "Bilan de cycle",
            en = "Cycle report",
            pl = "Raport o cyklu",
            uk = "Звіт про цикл",
            es = "Informe del ciclo",
            de = "Zyklusbericht",
        ) + profileName?.let { " · $it" }.orEmpty(),
        subtitle = ReportText.subtitle(),
        generatedLabel = tr(
            fr = "Généré le ${formatReportFullDate(report.generatedOn)}",
            en = "Generated on ${formatReportFullDate(report.generatedOn)}",
            pl = "Wygenerowano: ${formatReportFullDate(report.generatedOn)}",
            uk = "Створено: ${formatReportFullDate(report.generatedOn)}",
            es = "Generado el ${formatReportFullDate(report.generatedOn)}",
            de = "Erstellt am ${formatReportFullDate(report.generatedOn)}",
        ),
        confidentialBadge = tr(
            fr = "LUNAISON · CONFIDENTIEL",
            en = "LUNAISON · CONFIDENTIAL",
            pl = "LUNAISON · POUFNE",
            uk = "LUNAISON · КОНФІДЕНЦІЙНО",
            es = "LUNAISON · CONFIDENCIAL",
            de = "LUNAISON · VERTRAULICH",
        ),
        situationTitle = tr(
            fr = "Situation actuelle",
            en = "Current status",
            pl = "Stan obecny",
            uk = "Поточна ситуація",
            es = "Situación actual",
            de = "Aktueller Stand",
        ),
        tiles = tiles,
        categoriesTitle = tr(
            fr = "Catégories partagées",
            en = "Shared categories",
            pl = "Udostępnione kategorie",
            uk = "Обрані категорії",
            es = "Categorías compartidas",
            de = "Geteilte Kategorien",
        ),
        categoryBadges = categoryBadges,
        earlyTracking = earlyTracking,
        consultationNotesTitle = tr(
            fr = "Notes de consultation (à compléter par le praticien)",
            en = "Consultation notes (for practitioner use)",
            pl = "Notatki z wizyty (do wypełnienia przez lekarza)",
            uk = "Нотатки лікаря під час консультації",
            es = "Notas de consulta (para el profesional)",
            de = "Gesprächsnotizen (für die Praxis)",
        ),
        parts = parts,
        referencesTitle = tr(
            fr = "Repères utilisés",
            en = "References used",
            pl = "Wykorzystane źródła i wartości referencyjne",
            uk = "Використані орієнтири",
            es = "Referencias utilizadas",
            de = "Verwendete Referenzen",
        ),
        references = references,
    )
}

private fun usualCycleLength(): String = tr(
    fr = "Durée habituelle du cycle",
    en = "Usual cycle length",
    pl = "Typowa długość cyklu",
    uk = "Звична тривалість циклу",
    es = "Duración habitual del ciclo",
    de = "Übliche Zykluslänge",
)

private fun overviewPart(overview: CycleOverview?, completeness: JournalCompleteness? = null): ReportPart? {
    if (overview == null) return null
    val rows = buildList {
        add(
            tr(
                fr = "Cycles complets analysés",
                en = "Completed cycles analysed",
                pl = "Przeanalizowane pełne cykle",
                uk = "Проаналізовані повні цикли",
                es = "Ciclos completos analizados",
                de = "Ausgewertete vollständige Zyklen",
            ) to overview.records.size.toString(),
        )
        add(usualCycleLength() to Format.days(overview.usualLength))
        if (overview.shortest != overview.longest) {
            add(
                tr(
                    fr = "Cycle le plus court et le plus long",
                    en = "Shortest and longest cycle",
                    pl = "Najkrótszy i najdłuższy cykl",
                    uk = "Найкоротший і найдовший цикл",
                    es = "Ciclo más corto y más largo",
                    de = "Kürzester und längster Zyklus",
                ) to tr(
                    fr = "${overview.shortest} à ${Format.days(overview.longest)}",
                    en = "${overview.shortest} to ${Format.days(overview.longest)}",
                    pl = "${overview.shortest} do ${Format.days(overview.longest)}",
                    uk = "від ${overview.shortest} до ${Format.days(overview.longest)}",
                    es = "${overview.shortest} a ${Format.days(overview.longest)}",
                    de = "${overview.shortest} bis ${Format.days(overview.longest)}",
                ),
            )
        }
        overview.usualPeriodLength?.let {
            add(
                tr(
                    fr = "Durée habituelle des règles",
                    en = "Usual period length",
                    pl = "Typowy czas trwania miesiączki",
                    uk = "Звична тривалість менструації",
                    es = "Duración habitual de la menstruación",
                    de = "Übliche Blutungsdauer",
                ) to Format.days(it),
            )
        }
        if (completeness != null && completeness.loggedDays > 0) {
            add(
                tr6(
                    "Complétude du journal",
                    "Journal completeness",
                    "Kompletność dziennika",
                    "Повнота щоденника",
                    "Completitud del diario",
                    "Vollständigkeit des Tagebuchs",
                ) to "${completeness.loggedDays}/${completeness.windowDays} (${completeness.coveragePercent} %)",
            )
        }
    }
    val reference = if (overview.withinReferences) ReportText.referencesWithin() else ReportText.referencesOutside()
    val blocks = buildList {
        add(ReportBlock.Rows(rows))
        add(ReportBlock.Paragraph(reference))
        if (completeness != null && completeness.loggedDays > 0) {
            add(
                ReportBlock.Paragraph(
                    tr6(
                        "Un jour sans saisie ne signifie pas absence de symptôme.",
                        "A day without an entry does not mean no symptoms occurred.",
                        "Dzień bez wpisu nie oznacza braku objawów.",
                        "День без запису не означає відсутність симптомів.",
                        "Un día sin registro no significa ausencia de síntomas.",
                        "Ein Tag ohne Eintrag bedeutet nicht, dass keine Symptome vorlagen.",
                    ),
                    muted = true,
                ),
            )
        }
    }
    return ReportPart(
        ReportSection.OVERVIEW,
        ReportText.overviewTitle(),
        blocks,
    )
}

private fun cyclesHistoryPart(
    overview: CycleOverview?,
    variability: CycleVariabilitySummary? = null,
): ReportPart? {
    if (overview == null || overview.records.isEmpty()) return null
    val rows = overview.records.reversed().map { rec ->
        listOf(
            formatReportShortDate(rec.start),
            Format.days(rec.length),
            rec.periodLength?.let { Format.days(it) } ?: "-",
            if (rec.painDays > 0) Format.days(rec.painDays) else "-",
        )
    }
    val count = overview.records.size
    val summary = if (overview.shortest == overview.longest) {
        tr(
            fr = "Sur $count cycles : ${Format.days(overview.usualLength)} à chaque fois.",
            en = "Over $count cycles: ${Format.days(overview.usualLength)} every time.",
            pl = "Liczba cykli: $count. Za każdym razem: ${Format.days(overview.usualLength)}.",
            uk = "Кількість циклів: $count. Щоразу: ${Format.days(overview.usualLength)}.",
            es = "Ciclos analizados: $count. Duración en todos: ${Format.days(overview.usualLength)}.",
            de = "Anzahl der Zyklen: $count. Jedes Mal: ${Format.days(overview.usualLength)}.",
        )
    } else {
        tr(
            fr = "Sur $count cycles : durée habituelle ${Format.days(overview.usualLength)} (médiane), de ${overview.shortest} à ${Format.days(overview.longest)}.",
            en = "Over $count cycles: usual length ${Format.days(overview.usualLength)} (median), from ${overview.shortest} to ${Format.days(overview.longest)}.",
            pl = "Liczba cykli: $count. Typowa długość: ${Format.days(overview.usualLength)} (mediana), zakres: od ${overview.shortest} do ${Format.days(overview.longest)}.",
            uk = "Кількість циклів: $count. Звична тривалість: ${Format.days(overview.usualLength)} (медіана), діапазон: від ${overview.shortest} до ${Format.days(overview.longest)}.",
            es = "Ciclos analizados: $count. Duración habitual: ${Format.days(overview.usualLength)} (mediana), de ${overview.shortest} a ${Format.days(overview.longest)}.",
            de = "Anzahl der Zyklen: $count. Übliche Länge: ${Format.days(overview.usualLength)} (Median), Spanne: ${overview.shortest} bis ${Format.days(overview.longest)}.",
        )
    }
    val headers = listOf(
        tr(fr = "Début", en = "Start", pl = "Początek", uk = "Початок", es = "Inicio", de = "Beginn"),
        ReportText.cycleLength(),
        ReportText.periodLength(),
        ReportText.painBothersomeOrSevere(),
    )
    val blocks = buildList {
        add(ReportBlock.CycleTable(headers, rows, summary))
        addAll(strawReportBlocks(variability))
    }
    return ReportPart(
        ReportSection.CYCLES_HISTORY,
        ReportText.cyclesHistoryTitle(),
        blocks,
    )
}

internal fun strawReportBlocks(variability: CycleVariabilitySummary?): List<ReportBlock> {
    if (variability == null || (!variability.hasStrawEarlyMarker && !variability.hasStrawLateMarker)) return emptyList()
    val strawRows = buildList {
        if (variability.distinctShift7Episodes > 0) {
            add(
                tr6(
                    "Épisodes d'écart ≥ 7 jours",
                    "Shift episodes ≥ 7 days",
                    "Epizody zmian ≥ 7 dni",
                    "Епізоди зсувів ≥ 7 днів",
                    "Episodios de cambio ≥ 7 días",
                    "Episoden mit Sprung ≥ 7 Tage",
                ) to variability.distinctShift7Episodes.toString(),
            )
        }
        if (variability.amenorrhea60PlusCount > 0) {
            add(
                tr6(
                    "Intervalles passés ≥ 60 j sans règles notées",
                    "Past 60+ day gaps without logged bleeding",
                    "Wcześniejsze przerwy ≥ 60 dni bez krwawienia",
                    "Минулі перерви ≥ 60 днів без кровотечі",
                    "Pausas previas ≥ 60 días sin sangrado",
                    "Frühere Pausen ≥ 60 Tage ohne Blutung",
                ) to variability.amenorrhea60PlusCount.toString(),
            )
        }
        variability.ongoingGapDays?.let { gap ->
            add(
                tr6(
                    "Intervalle en cours sans règles notées",
                    "Ongoing gap without logged bleeding",
                    "Obecna przerwa bez zapisanego krwawienia",
                    "Поточна перерва без записаної кровотечі",
                    "Pausa actual sin sangrado registrado",
                    "Aktuelle Pause ohne erfasste Blutung",
                ) to Format.days(gap),
            )
        }
        if (variability.vasomotorDaysCount > 0) {
            add(
                tr6(
                    "Jours avec symptômes vasomoteurs ou sommeil",
                    "Days with vasomotor or sleep symptoms",
                    "Dni z objawami naczynioruchowymi lub snu",
                    "Дні з вазомоторними або сновими симптомами",
                    "Días con síntomas vasomotores o de sueño",
                    "Tage mit vasomotorischen oder Schlafsymptomen",
                ) to Format.days(variability.vasomotorDaysCount),
            )
        }
    }
    if (strawRows.isEmpty()) return emptyList()
    return listOf(
        ReportBlock.Rows(strawRows),
        ReportBlock.Paragraph(
            tr6(
                "Repères descriptifs de variabilité (STRAW+10, Harlow et al., 2012). Un intervalle ≥ 60 j sans règles notées peut aussi refléter une pause de saisie ou une grossesse. Ce n'est pas un diagnostic médical.",
                "Descriptive variability markers (STRAW+10, Harlow et al., 2012). A 60+ day gap without logged bleeding may also reflect a tracking break or pregnancy. Not a medical diagnosis.",
                "Opisowe wskaźniki zmienności (STRAW+10, Harlow et al., 2012). Przerwa ≥ 60 dni bez krwawienia może też wynikać z przerwy w zapisach lub ciąży. Nie jest to diagnoza medyczna.",
                "Описові орієнтири варіативності (STRAW+10, Harlow et al., 2012). Перерва ≥ 60 днів без кровотечі може також означати паузу в записах або вагітність. Це не медичний діагноз.",
                "Marcadores descriptivos de variabilidad (STRAW+10, Harlow et al., 2012). Una pausa ≥ 60 días sin sangrado también puede reflejar falta de registro o embarazo. No es un diagnóstico médico.",
                "Beschreibende Schwankungsmerkmale (STRAW+10, Harlow et al., 2012). Eine Pause ≥ 60 Tage ohne Blutung kann auch auf eine Eintragspause oder Schwangerschaft hinweisen. Keine medizinische Diagnose.",
            ),
            muted = true,
        ),
    )
}

private fun painPart(
    logs: List<DayLog>,
    period: String,
    journalDays: Int,
    painImpact: FunctionalPainImpact = ClinicalReportAnalyzer.functionalPainImpact(logs),
): ReportPart? {
    val severe = logs.count { it.pain == Pain.SEVERE }
    val moderate = logs.count { it.pain == Pain.MODERATE }
    val pelvic = logs.count { Symptom.PELVIC_PAIN in it.symptoms }
    val dyspareunia = logs.count { Symptom.DYSPAREUNIA in it.symptoms }
    val digestive = logs.count { Symptom.DIGESTIVE_PAIN in it.symptoms }
    val urinary = logs.count { Symptom.URINARY_PAIN in it.symptoms }
    val radiating = logs.count { Symptom.RADIATING_PAIN in it.symptoms }
    val cramps = logs.count { Symptom.CRAMPS in it.symptoms }
    val details = painDetailCounts(logs).filter { it.first.painGroup != PainDetailGroup.IMPACT }
    val hasPainData = details.isNotEmpty() || painImpact.hasImpact || severe > 0 || moderate > 0 || pelvic > 0 || dyspareunia > 0 ||
        digestive > 0 || urinary > 0 || radiating > 0 || cramps > 0
    if (!hasPainData) return null

    fun bar(label: String, days: Int) = ReportBar(label, days, Format.days(days), journalDays)
    val bars = buildList {
        details.forEach { (tag, count) -> add(bar(tag.label, count)) }
        if (severe > 0 || moderate > 0) {
            add(bar(ReportText.painBothersomeOrSevere(), severe + moderate))
            if (severe > 0) {
                add(
                    bar(
                        tr(
                            fr = "dont douleur forte",
                            en = "of which severe pain",
                            pl = "w tym ból silny",
                            uk = "з них сильний біль",
                            es = "de los cuales, dolor fuerte",
                            de = "davon starke Schmerzen",
                        ),
                        severe,
                    ),
                )
            }
        }
        if (cramps > 0) add(bar(ReportText.painCramps(), cramps))
        if (pelvic > 0) add(bar(ReportText.painPelvic(), pelvic))
        if (dyspareunia > 0) add(bar(ReportText.painDyspareunia(), dyspareunia))
        if (digestive > 0) add(bar(ReportText.painDigestive(), digestive))
        if (urinary > 0) add(bar(ReportText.painUrinary(), urinary))
        if (radiating > 0) add(bar(ReportText.painRadiating(), radiating))
    }
    val daysNote = tr(
        fr = "Nombre de jours notés sur ${journalDays}.",
        en = "Number of days logged out of ${journalDays}.",
        pl = "Liczba dni z zapisem na ${journalDays}.",
        uk = "Кількість днів із записами з ${journalDays}.",
        es = "Número de días con registro sobre ${journalDays}.",
        de = "Anzahl der erfassten Tage von ${journalDays}.",
    )
    val impactRows = if (painImpact.impactTagCounts.isNotEmpty()) {
        buildList {
            add(
                tr6(
                    "Jours avec retentissement fonctionnel",
                    "Days with functional impact",
                    "Dni z wpływem na codzienność",
                    "Дні із впливом на повсякденність",
                    "Días con impacto funcional",
                    "Tage mit Alltagsbeeinträchtigung",
                ) to Format.days(painImpact.impactedDays),
            )
            painImpact.impactTagCounts.forEach { (tag, count) ->
                add(tag.label to Format.days(count))
            }
        }
    } else {
        emptyList()
    }
    return ReportPart(
        ReportSection.PAIN_AND_ENDOMETRIOSIS,
        tr(
            fr = "Douleurs et repères endométriose ($period)",
            en = "Pain and endometriosis indicators ($period)",
            pl = "Ból i wskaźniki endometriozy ($period)",
            uk = "Біль та ознаки ендометріозу ($period)",
            es = "Dolor e indicadores de endometriosis ($period)",
            de = "Schmerzen und Endometriose-Anhaltspunkte ($period)",
        ),
        buildList {
            add(ReportBlock.Bars(bars))
            if (impactRows.isNotEmpty()) {
                add(ReportBlock.Rows(impactRows))
            }
            add(ReportBlock.Paragraph("$daysNote ${ReportText.painGuidelines()}", muted = true))
        },
    )
}

private fun symptomsPart(
    report: HealthReport,
    prospective: ProspectivePremenstrualSummary? = null,
): ReportPart? {
    val qualifiedProspective = prospective?.takeIf { it.evaluatedCycles >= ClinicalReportAnalyzer.MIN_CYCLES_FOR_PATTERN }
    if (report.phasePatterns.isEmpty() && qualifiedProspective == null) return null
    val rows = report.phasePatterns.map { p ->
        val items = p.symptoms.map { "${ReportText.inline(it.first.label)} (${it.second}/${p.cycles})" } +
            p.moods.map { "${ReportText.inline(it.first.label)} (${it.second}/${p.cycles})" }
        Format.phaseName(p.phase) to items.joinToString(", ")
    }
    val blocks = buildList {
        if (rows.isNotEmpty()) {
            add(ReportBlock.Rows(rows))
            add(
                ReportBlock.Paragraph(
                    tr(
                        fr = "Entre parenthèses : nombre de cycles où l'élément a été noté, sur le nombre de cycles renseignés pour la phase.",
                        en = "In brackets: number of cycles where the item was logged, out of the cycles logged for that phase.",
                        pl = "W nawiasach: liczba cykli, w których dany element zapisano, w stosunku do liczby cykli z zapisami dla danej fazy.",
                        uk = "У дужках: кількість циклів, у яких пункт було відмічено, з кількості циклів із записами для фази.",
                        es = "Entre paréntesis: número de ciclos en los que se registró el elemento, sobre el número de ciclos con datos de esa fase.",
                        de = "In Klammern: Anzahl der Zyklen, in denen der Punkt erfasst wurde, bezogen auf die Zyklen mit Einträgen für die Phase.",
                    ),
                    muted = true,
                ),
            )
        }
        if (qualifiedProspective != null) {
            val prePct = if (qualifiedProspective.totalPremenstrualLoggedDays == 0) 0
            else (qualifiedProspective.totalPremenstrualAffectedDays * 100) / qualifiedProspective.totalPremenstrualLoggedDays
            val follPct = if (qualifiedProspective.totalFollicularLoggedDays == 0) 0
            else (qualifiedProspective.totalFollicularAffectedDays * 100) / qualifiedProspective.totalFollicularLoggedDays
            val prospectiveRows = listOf(
                tr6(
                    "Comparaison prospective (cycles évalués)",
                    "Prospective comparison (evaluated cycles)",
                    "Porównanie prospektywne (ocenione cykle)",
                    "Проспективне порівняння (оцінені цикли)",
                    "Comparación prospectiva (ciclos evaluados)",
                    "Prospektiver Vergleich (ausgewertete Zyklen)",
                ) to qualifiedProspective.evaluatedCycles.toString(),
                tr6(
                    "Fin de cycle (J-7 à J-1)",
                    "Late cycle (D-7 to D-1)",
                    "Koniec cyklu (D-7 do D-1)",
                    "Кінець циклу (Д-7 до Д-1)",
                    "Fin de ciclo (D-7 a D-1)",
                    "Zyklusende (T-7 bis T-1)",
                ) to "${qualifiedProspective.totalPremenstrualAffectedDays}/${qualifiedProspective.totalPremenstrualLoggedDays} ($prePct %)",
                tr6(
                    "Début de cycle (J+4 à J+10)",
                    "Early cycle (D+4 to D+10)",
                    "Początek cyklu (D+4 do D+10)",
                    "Початок циклу (Д+4 до Д+10)",
                    "Inicio de ciclo (D+4 a D+10)",
                    "Zyklusbeginn (T+4 bis T+10)",
                ) to "${qualifiedProspective.totalFollicularAffectedDays}/${qualifiedProspective.totalFollicularLoggedDays} ($follPct %)",
                tr6(
                    "Cycles avec contraste marqué",
                    "Cycles with clear contrast",
                    "Cykle z wyraźną różnicą",
                    "Цикли з виразним контрастом",
                    "Ciclos con contraste claro",
                    "Zyklen mit deutlichem Unterschied",
                ) to "${qualifiedProspective.cyclesWithLutealContrast}/${qualifiedProspective.evaluatedCycles}",
            )
            add(ReportBlock.Rows(prospectiveRows))
            add(
                ReportBlock.Paragraph(
                    tr6(
                        "Observation prospective sur au moins 2 cycles complets avec signe affectif (non diagnostique).",
                        "Prospective observation across at least 2 complete cycles with affective sign (not diagnostic).",
                        "Obserwacja prospektywna z co najmniej 2 pełnych cykli z objawem nastroju (bez diagnozy).",
                        "Проспективне спостереження щонайменше за 2 повні цикли з емоційною ознакою (не діагноз).",
                        "Observación prospectiva en al menos 2 ciclos completos con signo afectivo (no diagnóstica).",
                        "Prospektive Beobachtung über mindestens 2 vollständige Zyklen mit Stimmungsmerkmal (nicht diagnostisch).",
                    ),
                    muted = true,
                ),
            )
        }
    }
    return ReportPart(
        ReportSection.SYMPTOMS_AND_MOODS,
        ReportText.symptomsTitle(),
        blocks,
    )
}

private fun medicationsPart(medicationLabel: String, logs: List<DayLog>, period: String): ReportPart? {
    val taken = logs.count { it.pillStatus == PillStatus.TAKEN || it.medicationTaken }
    val missed = logs.count { it.pillStatus == PillStatus.MISSED }
    val meds = logs.flatMap { it.medications }.groupingBy { it }.eachCount()
    if (taken == 0 && missed == 0 && meds.isEmpty()) return null
    val label = medicationLabel.trim().ifBlank { ReportText.defaultMedicationLabel() }
    val rows = buildList {
        if (taken > 0) add(label to ReportText.pillTaken(taken))
        if (missed > 0) add(label to ReportText.pillMissed(missed))
        meds.forEach { (kind, count) -> add(kind.label to ReportText.loggedDays(count)) }
    }
    return ReportPart(
        ReportSection.MEDICATIONS,
        tr(
            fr = "Contraception et traitements notés ($period)",
            en = "Contraception and medications ($period)",
            pl = "Antykoncepcja i leki, zapisy ($period)",
            uk = "Контрацепція та ліки, записи ($period)",
            es = "Anticoncepción y tratamientos registrados ($period)",
            de = "Verhütung und erfasste Medikamente ($period)",
        ),
        listOf(ReportBlock.Rows(rows)),
    )
}

private fun weightPart(logs: List<DayLog>, period: String, journalDays: Int): ReportPart? {
    val weights = logs.mapNotNull { log -> log.weight?.let { log.date to it.toDouble() } }.sortedByDescending { it.first }
    if (weights.isEmpty()) return null
    val (latestDate, latest) = weights.first()
    val rows = buildList {
        add(ReportText.lastWeight() to "${ReportText.decimal(latest)} ${ReportText.kg()} (${Format.dayMonth(latestDate)})")
        if (weights.size > 1) {
            val min = weights.minOf { it.second }
            val max = weights.maxOf { it.second }
            add(ReportText.weightRange(journalDays) to ReportText.weightRangeValue(min, max, weights.size))
        }
    }
    return ReportPart(
        ReportSection.WEIGHT,
        tr(
            fr = "Suivi du poids ($period)",
            en = "Weight tracking ($period)",
            pl = "Kontrola wagi ($period)",
            uk = "Контроль ваги ($period)",
            es = "Seguimiento del peso ($period)",
            de = "Gewichtsverlauf ($period)",
        ),
        listOf(ReportBlock.Rows(rows)),
    )
}

private fun ovulationPart(logs: List<DayLog>, period: String): ReportPart? {
    val mucusDays = logs.count { it.mucus != null || it.mucusFeeling != null }
    val unusualDays = logs.count { it.mucus == CervicalMucus.UNUSUAL }
    val temps = logs.mapNotNull { it.basalTemperature?.toDouble() }
    if (mucusDays == 0 && temps.isEmpty()) return null
    val rows = buildList {
        if (mucusDays > 0) add(ReportText.mucusObservations() to Format.days(mucusDays))
        if (unusualDays > 0) add(ReportText.unusualDischarge() to Format.days(unusualDays))
        if (temps.isNotEmpty()) add(ReportText.basalTemperature() to ReportText.basalTemperatureValue(temps.size, temps.average()))
    }
    return ReportPart(
        ReportSection.OVULATION_SIGNS,
        tr(
            fr = "Signes d'ovulation, glaire et température ($period)",
            en = "Ovulation signs, mucus and temperature ($period)",
            pl = "Objawy owulacji, śluz szyjkowy i temperatura ($period)",
            uk = "Ознаки овуляції, цервікальний слиз і температура ($period)",
            es = "Signos de ovulación, moco cervical y temperatura ($period)",
            de = "Ovulationszeichen, Zervixschleim und Temperatur ($period)",
        ),
        listOf(ReportBlock.Rows(rows)),
    )
}

private fun intimacyPart(logs: List<DayLog>, period: String): ReportPart? {
    val protectedCount = logs.count { IntimacyKind.PROTECTED in it.intimacy }
    val unprotectedCount = logs.count { IntimacyKind.UNPROTECTED in it.intimacy }
    val nonPenetrativeCount = logs.count { IntimacyKind.NON_PENETRATIVE in it.intimacy }
    if (protectedCount + unprotectedCount + nonPenetrativeCount == 0) return null
    val rows = buildList {
        if (protectedCount > 0) add(ReportText.intimacyProtected() to Format.days(protectedCount))
        if (unprotectedCount > 0) add(ReportText.intimacyUnprotected() to Format.days(unprotectedCount))
        if (nonPenetrativeCount > 0) add(ReportText.intimacyNonPenetrative() to Format.days(nonPenetrativeCount))
    }
    return ReportPart(
        ReportSection.INTIMACY,
        tr(
            fr = "Vie intime notée ($period)",
            en = "Logged intimacy ($period)",
            pl = "Życie intymne, zapisy ($period)",
            uk = "Інтимне життя, записи ($period)",
            es = "Vida íntima registrada ($period)",
            de = "Erfasste Intimität ($period)",
        ),
        listOf(ReportBlock.Rows(rows)),
    )
}

private fun notesPart(logs: List<DayLog>, period: String): ReportPart? {
    val notes = logs.filter { it.note.isNotBlank() }.sortedByDescending { it.date }.take(5)
    val tags = dayTagCounts(logs)
    if (notes.isEmpty() && tags.isEmpty()) return null
    val noteRows = notes.map { log ->
        val text = log.note.trim()
        Format.dayMonth(log.date) to if (text.length > MAX_NOTE_LENGTH) text.take(MAX_NOTE_LENGTH).trimEnd() + "..." else text
    }
    // Un simple comptage par étiquette, sans interprétation.
    val tagRows = tags.map { (tag, count) -> tag.label to Format.days(count) }
    return ReportPart(
        ReportSection.NOTES,
        tr(
            fr = "Notes personnelles récentes ($period)",
            en = "Recent personal notes ($period)",
            pl = "Ostatnie notatki osobiste ($period)",
            uk = "Останні особисті нотатки ($period)",
            es = "Notas personales recientes ($period)",
            de = "Aktuelle persönliche Notizen ($period)",
        ),
        listOfNotNull(
            noteRows.takeIf { it.isNotEmpty() }?.let { ReportBlock.Rows(it) },
            tagRows.takeIf { it.isNotEmpty() }?.let { ReportBlock.Rows(it) },
        ),
    )
}

/** Nombre de jours portant chaque étiquette du contexte, dans l'ordre de [DayTag], sans les étiquettes absentes. */
internal fun dayTagCounts(logs: List<DayLog>): List<Pair<DayTag, Int>> =
    DayTag.entries.filter { it.painGroup == null }.map { tag -> tag to logs.count { tag in it.tags } }.filter { it.second > 0 }

private fun alertsPart(report: HealthReport): ReportPart? {
    if (report.alerts.isEmpty()) return null
    return ReportPart(
        ReportSection.ALERTS,
        ReportText.alertsTitle(),
        listOf(ReportBlock.Alerts(report.alerts.map { ReportAlert(it.title, it.message) })),
    )
}


internal fun painDetailCounts(logs: List<DayLog>): List<Pair<DayTag, Int>> =
    DayTag.entries.filter { it.painGroup != null }.mapNotNull { tag ->
        val count = logs.count { tag in it.tags }
        if (count > 0) tag to count else null
    }
