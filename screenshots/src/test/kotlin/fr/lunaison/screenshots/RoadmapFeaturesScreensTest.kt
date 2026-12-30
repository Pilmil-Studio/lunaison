package fr.lunaison.screenshots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import fr.lunaison.core.designsystem.LunaisonTheme
import fr.lunaison.core.model.CervicalMucus
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.MucusFeeling
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.plusDays
import fr.lunaison.ui.AppState
import fr.lunaison.ui.InsightsScreen
import fr.lunaison.ui.LocalReduceMotion
import fr.lunaison.ui.LogScreen
import fr.lunaison.ui.PlatformParityContent
import fr.lunaison.ui.backup.BackupComparisonContent
import kotlinx.datetime.LocalDate
import org.junit.Rule
import org.junit.Test
import java.util.Locale

private object RoadmapSample {
    val today = LocalDate(2026, 12, 29)

    fun stateWithSymptoAndVariability(): AppState {
        val starts = listOf(
            LocalDate(2026, 5, 1),
            LocalDate(2026, 5, 29),
            LocalDate(2026, 6, 25),
            LocalDate(2026, 8, 2),
            LocalDate(2026, 8, 26),
            LocalDate(2026, 10, 5),
            LocalDate(2026, 11, 2),
            LocalDate(2026, 12, 1),
        )
        val logs = buildList {
            starts.forEach { start ->
                add(DayLog(start, flow = Flow.MEDIUM))
                add(DayLog(start.plusDays(1), flow = Flow.HEAVY, symptoms = setOf(Symptom.CRAMPS)))
                add(DayLog(start.plusDays(2), flow = Flow.LIGHT))
            }
            add(DayLog(LocalDate(2026, 10, 18), symptoms = setOf(Symptom.HOT_FLASHES, Symptom.SLEEP)))
            val cycleStart = LocalDate(2026, 12, 1)
            for (d in 6..11) {
                add(
                    DayLog(
                        cycleStart.plusDays(d),
                        basalTemperature = 36.3f,
                        mucus = if (d == 11) CervicalMucus.EGG_WHITE else CervicalMucus.CREAMY,
                        mucusFeeling = if (d == 11) MucusFeeling.SLIPPERY else MucusFeeling.MOIST,
                    ),
                )
            }
            add(DayLog(cycleStart.plusDays(12), basalTemperature = 36.55f, mucus = CervicalMucus.STICKY, mucusFeeling = MucusFeeling.DRY))
            add(DayLog(cycleStart.plusDays(13), basalTemperature = 36.6f, mucus = CervicalMucus.DRY, mucusFeeling = MucusFeeling.NOTHING))
            add(DayLog(cycleStart.plusDays(14), basalTemperature = 36.7f, mucus = CervicalMucus.DRY, mucusFeeling = MucusFeeling.DRY))
            add(DayLog(today, mucus = CervicalMucus.EGG_WHITE, mucusFeeling = MucusFeeling.SLIPPERY))
        }
        return AppState.compute(
            logs = logs,
            settings = Sample.settings.copy(trackOvulationSigns = true),
            today = today,
        )
    }
}

abstract class BaseRoadmapLocaleTest(private val localeTag: String) {
    init {
        Locale.setDefault(Locale.forLanguageTag(localeTag))
    }

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(locale = localeTag, screenHeight = 2800),
        maxPercentDifference = 0.2,
    )

    protected fun snap(name: String, dark: Boolean = false, content: @Composable () -> Unit) {
        paparazzi.snapshot(name) {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                LunaisonTheme(dark = dark) {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)) {
                        content()
                    }
                }
            }
        }
    }

    @Test
    fun capture() {
        val state = RoadmapSample.stateWithSymptoAndVariability()
        snap("insights_${localeTag}") { InsightsScreen(state, onBack = {}, onArticle = {}) }
        snap("comparatif_${localeTag}") { BackupComparisonContent(isIos = localeTag == "en") }
        snap("parite_${localeTag}") { PlatformParityContent(isIos = localeTag == "uk") }
        if (localeTag == "fr") {
            snap("insights_fr_sombre", dark = true) { InsightsScreen(state, onBack = {}, onArticle = {}) }
            snap("glaire_fr") { LogScreen(state, RoadmapSample.today, periodStart = false, onSave = {}, onBack = {}) }
            snap("glaire_fr_sombre", dark = true) { LogScreen(state, RoadmapSample.today, periodStart = false, onSave = {}, onBack = {}) }
            snap("comparatif_fr_sombre", dark = true) { BackupComparisonContent(isIos = false) }
            snap("parite_fr_sombre", dark = true) { PlatformParityContent(isIos = false) }
        }
    }
}

class RoadmapFeaturesScreensTestFr : BaseRoadmapLocaleTest("fr")
class RoadmapFeaturesScreensTestEn : BaseRoadmapLocaleTest("en")
class RoadmapFeaturesScreensTestDe : BaseRoadmapLocaleTest("de")
class RoadmapFeaturesScreensTestEs : BaseRoadmapLocaleTest("es")
class RoadmapFeaturesScreensTestPl : BaseRoadmapLocaleTest("pl")
class RoadmapFeaturesScreensTestUk : BaseRoadmapLocaleTest("uk")

class RoadmapFeaturesLargeFontTest {
    init {
        Locale.setDefault(Locale.GERMAN)
    }

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(locale = "de", fontScale = 2f, screenHeight = 3600),
        maxPercentDifference = 0.2,
    )

    @Test
    fun captureLargeFont() {
        val state = RoadmapSample.stateWithSymptoAndVariability()
        paparazzi.snapshot("insights_de_2x") {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                LunaisonTheme(dark = false) {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)) {
                        InsightsScreen(state, onBack = {}, onArticle = {})
                    }
                }
            }
        }
        paparazzi.snapshot("comparatif_de_2x") {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                LunaisonTheme(dark = false) {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)) {
                        BackupComparisonContent(isIos = true)
                    }
                }
            }
        }
        paparazzi.snapshot("parite_de_2x") {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                LunaisonTheme(dark = false) {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)) {
                        PlatformParityContent(isIos = true)
                    }
                }
            }
        }
    }
}
