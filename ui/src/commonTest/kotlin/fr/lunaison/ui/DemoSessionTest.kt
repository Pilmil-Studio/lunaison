package fr.lunaison.ui

import fr.lunaison.core.cycle.CycleInsights
import fr.lunaison.core.cycle.FertilityStatus
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.data.DecoyData
import fr.lunaison.core.data.DemoData
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class DemoSessionTest {
    private val today = LocalDate(2026, 12, 5)

    @Test
    fun demoProducesPredictionsAndHealthReportForAllSections() {
        val logs = DemoData.logs(today)
        val settings = DemoData.settings(today, AppSettings())
        val state = AppState.compute(logs, settings, today)

        val cycle = assertNotNull(state.predictedKnown)
        assertEquals(FertilityStatus.AVAILABLE, cycle.fertilityStatus)
        assertNotNull(cycle.fertileWindow)

        val report = CycleInsights.healthReport(logs, cycle, settings.baseline.ageGroup)
        assertNotNull(report.overview)
        assertTrue(report.recentPeriods.isNotEmpty())
        assertTrue(report.phasePatterns.isNotEmpty())
        assertTrue(logs.any { it.medications.isNotEmpty() })
        assertTrue(logs.any { it.weight != null })
        assertTrue(logs.any { it.basalTemperature != null && it.mucus != null })
    }

    @Test
    fun demoNeverShowsTheDecoyHistory() {
        val demo = DemoData.logs(today)
        assertNotEquals(DecoyData.logs(today), demo)
        listOf("hash-a", "hash-b", "hash-c").forEach { decoyHash ->
            assertNotEquals(DecoyData.logs(today, DecoyData.historyFor(decoyHash)), demo)
        }
    }
}
