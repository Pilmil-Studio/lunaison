package fr.lunaison.ui

import fr.lunaison.core.content.ResearchSources
import fr.lunaison.core.cycle.CycleOverview
import fr.lunaison.core.cycle.CycleRecord
import fr.lunaison.core.cycle.HealthReport
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.DayTag
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.Mood
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate
import java.util.Locale
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class ClinicalReportDocumentTest {

    private val initial = Locale.getDefault()

    @BeforeTest
    fun setup() = Locale.setDefault(Locale.FRENCH)

    @AfterTest
    fun tearDown() = Locale.setDefault(initial)

    private fun cycleLogsWithStrawAndProspective(): Pair<LocalDate, List<DayLog>> {
        val starts = listOf(
            LocalDate(2026, 1, 1),
            LocalDate(2026, 1, 29), // 28
            LocalDate(2026, 2, 26), // 28
            LocalDate(2026, 4, 8),  // 41 (+13 shift)
            LocalDate(2026, 5, 5),  // 27 (-14 shift)
            LocalDate(2026, 7, 10), // 66 (STRAW -1 gap)
        )
        val logs = mutableListOf<DayLog>()
        starts.forEachIndexed { idx, start ->
            logs += DayLog(start, flow = Flow.MEDIUM, pain = if (idx == 4) Pain.SEVERE else Pain.NONE, tags = if (idx == 4) setOf(DayTag.IMPACT_WORK, DayTag.IMPACT_CANCEL) else emptySet())
            if (idx in 0..1) {
                for (d in 4..6) logs += DayLog(start.plusDays(d), moods = setOf(Mood.CALM))
                for (d in 23..26) logs += DayLog(start.plusDays(d), moods = setOf(Mood.IRRITABLE), symptoms = setOf(Symptom.SLEEP))
            }
        }
        val today = LocalDate(2026, 7, 15)
        logs += DayLog(today, pain = Pain.SEVERE, tags = setOf(DayTag.IMPACT_WORK, DayTag.IMPACT_SLEEP), symptoms = setOf(Symptom.HOT_FLASHES))
        return today to logs
    }

    @Test
    fun `ajoute completude reperes STRAW impact fonctionnel et comparaison prospective`() {
        val (today, logs) = cycleLogsWithStrawAndProspective()
        val overview = CycleOverview(
            records = listOf(
                CycleRecord(LocalDate(2026, 1, 1), 28, 4, 0, null),
                CycleRecord(LocalDate(2026, 1, 29), 28, 4, 0, null),
                CycleRecord(LocalDate(2026, 2, 26), 41, 4, 0, null),
            ),
            usualLength = 28,
            shortest = 28,
            longest = 41,
            usualPeriodLength = 4,
            withinReferences = false,
            typicalPredictionError = null,
            predictionsChecked = 0,
        )
        val report = HealthReport(
            generatedOn = today,
            lastPeriodStart = LocalDate(2026, 7, 10),
            dayOfCycle = 6,
            overview = overview,
            recentPeriods = emptyList(),
            phasePatterns = emptyList(),
            alerts = emptyList(),
            spottingCount = 0,
            medicationDaysLast30Days = 0,
            journalDays = 90,
        )
        val doc = buildReportDocument(
            report = report,
            medicationLabel = "",
            logs = logs,
            sections = setOf(
                ReportSection.OVERVIEW,
                ReportSection.CYCLES_HISTORY,
                ReportSection.PAIN_AND_ENDOMETRIOSIS,
                ReportSection.SYMPTOMS_AND_MOODS,
            ),
        )

        val overviewText = doc.parts.single { it.section == ReportSection.OVERVIEW }.blocks.toString()
        assertTrue("Complétude du journal" in overviewText)
        assertTrue("absence de symptôme" in overviewText)

        val historyText = doc.parts.single { it.section == ReportSection.CYCLES_HISTORY }.blocks.toString()
        assertTrue("STRAW+10" in historyText)
        assertTrue("pause de saisie ou une grossesse" in historyText)

        val painPart = doc.parts.single { it.section == ReportSection.PAIN_AND_ENDOMETRIOSIS }
        val bars = painPart.blocks.first() as ReportBlock.Bars
        assertTrue(bars.bars.none { it.label == DayTag.IMPACT_WORK.label || it.label == DayTag.IMPACT_SLEEP.label || it.label == DayTag.IMPACT_NONE.label })
        assertTrue("retentissement fonctionnel" in painPart.blocks.filterIsInstance<ReportBlock.Rows>().single().rows.toString().lowercase())

        val symPart = doc.parts.single { it.section == ReportSection.SYMPTOMS_AND_MOODS }
        assertTrue("prospective" in symPart.blocks.toString().lowercase())

        assertTrue(ResearchSources.STRAW10_2012.label in doc.references)
        assertTrue(ResearchSources.CPASS_PMDD_2017.label in doc.references)
    }

    @Test
    fun `les reperes STRAW plus 10 apparaissent aussi en mode cycles irreguliers adulte`() {
        val (today, logs) = cycleLogsWithStrawAndProspective()
        val recorded = fr.lunaison.core.cycle.RecordedBleeding.summarize(logs, today)
        val report = HealthReport(today, LocalDate(2026, 7, 10), 6, null, emptyList(), emptyList(), emptyList(), 0, 0, recordedBleeding = recorded, journalDays = 90)
        val doc = buildReportDocument(report, "", logs, setOf(ReportSection.CYCLES_HISTORY))
        val historyText = doc.parts.single { it.section == ReportSection.CYCLES_HISTORY }.blocks.toString()
        assertTrue("STRAW+10" in historyText)
        assertTrue(ResearchSources.STRAW10_2012.label in doc.references)
    }

    @Test
    fun `les reperes STRAW plus 10 sont exclus chez les moins de 18 ans`() {
        val (today, logs) = cycleLogsWithStrawAndProspective()
        val overview = CycleOverview(
            records = listOf(
                CycleRecord(LocalDate(2026, 1, 1), 28, 4, 0, null),
                CycleRecord(LocalDate(2026, 1, 29), 28, 4, 0, null),
                CycleRecord(LocalDate(2026, 2, 26), 41, 4, 0, null),
            ),
            usualLength = 28,
            shortest = 28,
            longest = 41,
            usualPeriodLength = 4,
            withinReferences = true,
            typicalPredictionError = null,
            predictionsChecked = 0,
        )
        val report = HealthReport(today, LocalDate(2026, 7, 10), 6, overview, emptyList(), emptyList(), emptyList(), 0, 0, journalDays = 90)
        val doc = buildReportDocument(
            report = report,
            medicationLabel = "",
            logs = logs,
            sections = setOf(ReportSection.OVERVIEW, ReportSection.CYCLES_HISTORY),
            ageGroup = fr.lunaison.core.model.AgeGroup.UNDER_18,
        )
        val historyText = doc.parts.single { it.section == ReportSection.CYCLES_HISTORY }.blocks.toString()
        assertTrue("STRAW+10" !in historyText)
        assertTrue(ResearchSources.STRAW10_2012.label !in doc.references)
    }

    @Test
    fun `les nouveaux libelles cliniques sont traduits dans les six langues`() {
        val (today, logs) = cycleLogsWithStrawAndProspective()
        val overview = CycleOverview(
            records = listOf(CycleRecord(LocalDate(2026, 1, 1), 28, 4, 0, null)),
            usualLength = 28,
            shortest = 28,
            longest = 28,
            usualPeriodLength = 4,
            withinReferences = true,
            typicalPredictionError = null,
            predictionsChecked = 0,
        )
        val report = HealthReport(today, LocalDate(2026, 7, 10), 6, overview, emptyList(), emptyList(), emptyList(), 0, 0, journalDays = 90)
        val sections = setOf(ReportSection.OVERVIEW, ReportSection.CYCLES_HISTORY, ReportSection.PAIN_AND_ENDOMETRIOSIS, ReportSection.SYMPTOMS_AND_MOODS)

        Locale.setDefault(Locale.ENGLISH)
        val enLabels = extractRowLabels(buildReportDocument(report, "", logs, sections))
        listOf("pl", "uk", "es", "de").forEach { tag ->
            Locale.setDefault(Locale.forLanguageTag(tag))
            val locLabels = extractRowLabels(buildReportDocument(report, "", logs, sections))
            assertEquals(enLabels.size, locLabels.size, tag)
            enLabels.zip(locLabels).forEach { (en, loc) ->
                assertNotEquals(en, loc, "[$tag] libellé non traduit : $en")
            }
        }
    }

    private fun extractRowLabels(doc: ReportDocument): List<String> =
        doc.parts.flatMap { part ->
            part.blocks.filterIsInstance<ReportBlock.Rows>().flatMap { block -> block.rows.map { it.first } }
        }
}
