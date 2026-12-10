package fr.lunaison.ui

import fr.lunaison.core.cycle.CycleInsights
import fr.lunaison.core.cycle.FertilityStatus
import fr.lunaison.core.data.DecoyData
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DemoSessionTest {
    private val today = LocalDate(2026, 12, 5)

    @Test
    fun demoNeverShowsTheDecoyHistory() {
        val demo = DemoSession.create(today, DemoScenario.REGULAR).logs
        assertNotEquals(DecoyData.logs(today), demo)
        listOf("hash-a", "hash-b", "hash-c").forEach { decoyHash ->
            assertNotEquals(DecoyData.logs(today, DecoyData.historyFor(decoyHash)), demo)
        }
    }

    @Test
    fun allScenariosCanProduceADemoReport() {
        for (scenario in DemoScenario.entries) {
            val demo = DemoSession.create(today, scenario)
            val state = AppState.compute(demo.logs, demo.settings, today)
            val cycle = assertNotNull(state.predictedKnown)
            val report = CycleInsights.healthReport(state.logs, cycle, state.settings.baseline.ageGroup)
            val document = buildReportDocument(report, "", state.logs, setOf(ReportSection.CYCLES_HISTORY), isDemo = true)

            assertEquals(demoDataLabel(), document.subtitle)
            assertTrue(document.parts.isNotEmpty())
            assertNull(state.settings.pinHash)
            assertTrue(state.profiles.isEmpty())
            assertTrue(state.followedPartnerCycles.isEmpty())
        }
        assertTrue(DemoSession.create(today, DemoScenario.SYMPTOMS).logs.any { it.symptoms.isNotEmpty() })
    }

    @Test
    fun irregularScenarioProducesAnIndeterminateFertileWindow() {
        val demo = DemoSession.create(today, DemoScenario.IRREGULAR)
        val state = AppState.compute(demo.logs, demo.settings, today)
        val cycle = assertNotNull(state.predictedKnown)

        assertTrue(state.settings.irregularCyclesMode)
        assertEquals(FertilityStatus.IRREGULAR_CYCLES, cycle.fertilityStatus)
        assertNull(cycle.fertileWindow)
        assertEquals(listOf(25, 39, 27, 38), assertNotNull(state.recordedBleeding).periods.mapNotNull { it.intervalSincePreviousStart })
    }
}
