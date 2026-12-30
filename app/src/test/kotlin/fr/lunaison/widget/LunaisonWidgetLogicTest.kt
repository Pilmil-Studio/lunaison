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
    fun pinOrDiscreetOrLockedDeviceNeverExposesDataOrDirectWrite() {
        val cases = listOf(
            AppSettings(pinHash = "pbkdf2\$aa\$bb") to false,
            AppSettings(discreetNotifications = true) to false,
            AppSettings() to true,
        )
        for ((settings, locked) in cases) {
            val view = computeWidgetPresentation(settings, CycleState.Unknown, null, locked)
            assertEquals("Lunaison", view.title)
            assertNull(view.actionLabel)
            assertEquals(WidgetActionKind.OPEN_APP, view.actionKind)
            assertFalse(view.canDirectWrite)
            assertFalse(canApplyQuickPeriodWrite(settings, null, locked))
        }
    }

    @Test
    fun pauseOrPregnancyDisablesQuickPeriodWrite() {
        val paused = AppSettings(pausePredictions = true)
        val pregnant = AppSettings(pregnancyMode = true)
        for (settings in listOf(paused, pregnant)) {
            val view = computeWidgetPresentation(settings, CycleState.Unknown, null, false)
            assertEquals(WidgetActionKind.LOG_DAY, view.actionKind)
            assertFalse(view.canDirectWrite)
            assertFalse(canApplyQuickPeriodWrite(settings, null, false))
        }
    }

    @Test
    fun offersQuickPeriodOnlyWhenNoBleedingTodayAndUnlocked() {
        val settings = AppSettings(onboarded = true)
        val viewReady = computeWidgetPresentation(settings, CycleState.Unknown, null, false)
        assertEquals(WidgetActionKind.QUICK_PERIOD, viewReady.actionKind)
        assertTrue(viewReady.canDirectWrite)
        assertTrue(canApplyQuickPeriodWrite(settings, DayLog(today, flow = Flow.SPOTTING), false))

        val bleedingLog = DayLog(today, flow = Flow.LIGHT)
        val viewBleeding = computeWidgetPresentation(settings, CycleState.Unknown, bleedingLog, false)
        assertEquals(WidgetActionKind.LOG_DAY, viewBleeding.actionKind)
        assertFalse(viewBleeding.canDirectWrite)
        assertFalse(canApplyQuickPeriodWrite(settings, bleedingLog, false))
    }
}
