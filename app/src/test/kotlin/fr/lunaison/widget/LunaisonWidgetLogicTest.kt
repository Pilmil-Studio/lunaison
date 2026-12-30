package fr.lunaison.widget

import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LunaisonWidgetLogicTest {
    private val today = LocalDate(2026, 12, 29)

    @Test
    fun pinOrDiscreetNeverExposesDataAndLockedDeviceBlocksWrites() {
        val hiddenSettings = listOf(
            AppSettings(pinHash = "pbkdf2\$aa\$bb"),
            AppSettings(discreetNotifications = true),
        )
        for (settings in hiddenSettings) {
            val view = computeWidgetPresentation(settings, CycleState.Unknown, null)
            assertEquals("Lunaison", view.title)
            assertNull(view.actionLabel)
            assertEquals(WidgetActionKind.OPEN_APP, view.actionKind)
            assertFalse(view.canDirectWrite)
            assertFalse(canApplyQuickPeriodWrite(settings, null, false))
            assertFalse(canApplyQuickPeriodWrite(settings, null, true))
            assertFalse(canApplyUndoQuickPeriod(settings, DayLog(today, flow = Flow.MEDIUM), false, true))
        }

        val unlockedSettings = AppSettings(onboarded = true)
        val viewEvenIfKeyguardWasLocked = computeWidgetPresentation(unlockedSettings, CycleState.Unknown, null)
        assertEquals(WidgetActionKind.QUICK_PERIOD, viewEvenIfKeyguardWasLocked.actionKind)
        assertFalse(canApplyQuickPeriodWrite(unlockedSettings, null, true))
        assertFalse(canApplyUndoQuickPeriod(unlockedSettings, DayLog(today, flow = Flow.MEDIUM), true, true))
    }

    @Test
    fun pauseOrPregnancyDisablesQuickPeriodWriteAndUndo() {
        val paused = AppSettings(pausePredictions = true)
        val pregnant = AppSettings(pregnancyMode = true)
        for (settings in listOf(paused, pregnant)) {
            val view = computeWidgetPresentation(settings, CycleState.Unknown, null)
            assertEquals(WidgetActionKind.LOG_DAY, view.actionKind)
            assertFalse(view.canDirectWrite)
            assertFalse(canApplyQuickPeriodWrite(settings, null, false))
            assertFalse(canApplyUndoQuickPeriod(settings, DayLog(today, flow = Flow.MEDIUM), false, true))
        }
    }

    @Test
    fun offersQuickPeriodOnlyWhenFlowIsNullAndSupportsUndo() {
        val settings = AppSettings(onboarded = true)
        val viewReady = computeWidgetPresentation(settings, CycleState.Unknown, null)
        assertEquals(WidgetActionKind.QUICK_PERIOD, viewReady.actionKind)
        assertTrue(viewReady.canDirectWrite)
        assertTrue(canApplyQuickPeriodWrite(settings, null, false))

        val spottingLog = DayLog(today, flow = Flow.SPOTTING)
        val viewSpotting = computeWidgetPresentation(settings, CycleState.Unknown, spottingLog, canUndoQuickPeriod = true)
        assertEquals(WidgetActionKind.LOG_DAY, viewSpotting.actionKind)
        assertFalse(viewSpotting.canDirectWrite)
        assertFalse(canApplyQuickPeriodWrite(settings, spottingLog, false))

        val quickWritten = DayLog(today, flow = Flow.MEDIUM)
        val viewUndo = computeWidgetPresentation(settings, CycleState.Unknown, quickWritten, canUndoQuickPeriod = true)
        assertEquals(WidgetActionKind.UNDO_QUICK_PERIOD, viewUndo.actionKind)
        assertFalse(viewUndo.canDirectWrite)
        assertTrue(canApplyUndoQuickPeriod(settings, quickWritten, false, undoMatchesToday = true))
        assertFalse(canApplyUndoQuickPeriod(settings, quickWritten, false, undoMatchesToday = false))

        val bleedingLog = DayLog(today, flow = Flow.LIGHT)
        val viewBleeding = computeWidgetPresentation(settings, CycleState.Unknown, bleedingLog)
        assertEquals(WidgetActionKind.LOG_DAY, viewBleeding.actionKind)
        assertFalse(viewBleeding.canDirectWrite)
        assertFalse(canApplyQuickPeriodWrite(settings, bleedingLog, false))
        assertFalse(canApplyUndoQuickPeriod(settings, bleedingLog, false, undoMatchesToday = true))
    }
}
