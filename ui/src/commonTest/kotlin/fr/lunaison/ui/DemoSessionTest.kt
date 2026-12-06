package fr.lunaison.ui

import fr.lunaison.core.cycle.FertilityStatus
import fr.lunaison.core.data.DecoyData
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.LogSection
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
    fun demoEditsBelongOnlyToTheCurrentSession() {
        val regular = DemoSession.create(today, DemoScenario.REGULAR)
        val edit = DayLog(today, flow = Flow.HEAVY)
        val edited = regular.save(edit)

        assertEquals(edit, edited.appState().logFor(today))
        assertTrue(edited.save(DayLog(today)).appState().logFor(today).isEmpty)
        val demoLogs = DecoyData.logs(today, DemoSession.REGULAR_HISTORY)
        assertEquals(demoLogs, regular.appState().logs)
        assertEquals(demoLogs, DemoSession.create(today, DemoScenario.REGULAR).appState().logs)
    }

    @Test
    fun demoNeverShowsTheDecoyHistory() {
        val demo = DemoSession.create(today, DemoScenario.REGULAR).appState().logs
        assertNotEquals(DecoyData.logs(today), demo)
        listOf("hash-a", "hash-b", "hash-c").forEach { decoyHash ->
            assertNotEquals(DecoyData.logs(today, DecoyData.historyFor(decoyHash)), demo)
        }
    }

    @Test
    fun changingDemoFieldsCannotInstallLockSettingsOrPersonalProfiles() {
        val choices = mapOf(LogSection.SYMPTOMS to false)
        val state = DemoSession.create(today, DemoScenario.SYMPTOMS)
            .updateLogSections {
                it.copy(logSectionChoices = choices, pinHash = "fictif", decoyPinHash = "fictif", biometricUnlock = true)
            }
            .appState()

        assertNull(state.settings.pinHash)
        assertNull(state.settings.decoyPinHash)
        assertEquals(false, state.settings.biometricUnlock)
        assertEquals(choices, state.settings.logSectionChoices)
        assertTrue(state.profiles.isEmpty())
        assertTrue(state.followedPartnerCycles.isEmpty())
        assertTrue(state.logs.any { it.symptoms.isNotEmpty() })
    }

    @Test
    fun irregularScenarioProducesAnIndeterminateFertileWindow() {
        val state = DemoSession.create(today, DemoScenario.IRREGULAR).appState()
        val cycle = assertNotNull(state.predictedKnown)

        assertTrue(state.settings.irregularCyclesMode)
        assertEquals(FertilityStatus.IRREGULAR_CYCLES, cycle.fertilityStatus)
        assertNull(cycle.fertileWindow)
        assertEquals(listOf(25, 39, 27, 38), assertNotNull(state.recordedBleeding).periods.mapNotNull { it.intervalSincePreviousStart })
    }
}
