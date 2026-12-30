package fr.lunaison.screenshots

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import fr.lunaison.core.cycle.CycleState
import fr.lunaison.core.cycle.RecordedBleeding
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.designsystem.LunaisonTheme
import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.Mood
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.plusDays
import fr.lunaison.ui.AppState
import fr.lunaison.ui.CycleVariabilitySection
import fr.lunaison.ui.InsightsScreen
import fr.lunaison.ui.LocalReduceMotion
import fr.lunaison.ui.PartnerNeedSection
import fr.lunaison.ui.ProspectivePremenstrualSection
import kotlinx.datetime.LocalDate
import org.junit.Rule
import org.junit.Test
import java.util.Locale

private object ResearchSample {
    val today = LocalDate(2026, 12, 29)

    fun logs(): List<DayLog> {
        val starts = listOf(
            LocalDate(2026, 5, 1),
            LocalDate(2026, 5, 29), // 28
            LocalDate(2026, 6, 25), // 27
            LocalDate(2026, 8, 5),  // 41 (+14 shift)
            LocalDate(2026, 8, 30), // 25 (-16 shift)
            LocalDate(2026, 11, 2), // 64 (STRAW -1 gap)
            LocalDate(2026, 12, 1), // 29
        )
        return buildList {
            starts.forEachIndexed { idx, start ->
                add(DayLog(start, flow = Flow.MEDIUM))
                add(DayLog(start.plusDays(1), flow = Flow.HEAVY))
                add(DayLog(start.plusDays(2), flow = Flow.LIGHT))
                if (idx in 0..1) {
                    for (d in 4..6) add(DayLog(start.plusDays(d), moods = setOf(Mood.CALM)))
                    for (d in 23..26) add(DayLog(start.plusDays(d), moods = setOf(Mood.IRRITABLE, Mood.ANXIOUS), symptoms = setOf(Symptom.SLEEP)))
                }
            }
            add(DayLog(LocalDate(2026, 10, 18), symptoms = setOf(Symptom.HOT_FLASHES, Symptom.NIGHT_SWEATS)))
            add(DayLog(LocalDate(2026, 11, 14), symptoms = setOf(Symptom.HOT_FLASHES, Symptom.SLEEP)))
        }
    }
}

@Composable
private fun ResearchThemeFrame(dark: Boolean = false, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalReduceMotion provides true) {
        LunaisonTheme(dark = dark) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.onBackground,
            ) {
                Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
                    content()
                }
            }
        }
    }
}

abstract class BaseResearchLocaleTest(private val localeTag: String) {
    init {
        Locale.setDefault(Locale.forLanguageTag(localeTag))
    }

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(locale = localeTag, screenHeight = 2800),
        maxPercentDifference = 0.2,
    )

    @Test
    fun capture() {
        val logs = ResearchSample.logs()
        paparazzi.snapshot("recherche_${localeTag}") {
            ResearchThemeFrame(dark = false) {
                CycleVariabilitySection(logs, AgeGroup.ADULT, ResearchSample.today, onArticle = {})
                ProspectivePremenstrualSection(logs, ResearchSample.today, onArticle = {})
            }
        }
        paparazzi.snapshot("besoin_${localeTag}") {
            ResearchThemeFrame(dark = false) {
                PartnerNeedSection(partner = null, onSendText = {})
            }
        }
        if (localeTag == "fr") {
            paparazzi.snapshot("recherche_fr_sombre") {
                ResearchThemeFrame(dark = true) {
                    CycleVariabilitySection(logs, AgeGroup.ADULT, ResearchSample.today, onArticle = {})
                    ProspectivePremenstrualSection(logs, ResearchSample.today, onArticle = {})
                }
            }
            paparazzi.snapshot("besoin_fr_sombre") {
                ResearchThemeFrame(dark = true) {
                    PartnerNeedSection(partner = null, onSendText = {})
                }
            }
            val irregularState = AppState(
                today = ResearchSample.today,
                logs = logs,
                settings = AppSettings(irregularCyclesMode = true),
                cycle = CycleState.Unknown,
                alerts = emptyList(),
                recordedBleeding = RecordedBleeding.summarize(logs, ResearchSample.today),
            )
            paparazzi.snapshot("tendances_irregulier_fr") {
                CompositionLocalProvider(LocalReduceMotion provides true) {
                    LunaisonTheme(dark = false) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.background,
                            contentColor = MaterialTheme.colorScheme.onBackground,
                        ) {
                            InsightsScreen(irregularState, onBack = {}, onArticle = {})
                        }
                    }
                }
            }
        }
    }
}

class ResearchFeaturesScreensTestFr : BaseResearchLocaleTest("fr")
class ResearchFeaturesScreensTestEn : BaseResearchLocaleTest("en")
class ResearchFeaturesScreensTestDe : BaseResearchLocaleTest("de")
class ResearchFeaturesScreensTestEs : BaseResearchLocaleTest("es")
class ResearchFeaturesScreensTestPl : BaseResearchLocaleTest("pl")
class ResearchFeaturesScreensTestUk : BaseResearchLocaleTest("uk")

class ResearchFeaturesLargeFontTest {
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
        val logs = ResearchSample.logs()
        paparazzi.snapshot("recherche_de_2x") {
            ResearchThemeFrame(dark = false) {
                CycleVariabilitySection(logs, AgeGroup.ADULT, ResearchSample.today, onArticle = {})
                ProspectivePremenstrualSection(logs, ResearchSample.today, onArticle = {})
            }
        }
        paparazzi.snapshot("besoin_de_2x") {
            ResearchThemeFrame(dark = false) {
                PartnerNeedSection(partner = null, onSendText = {})
            }
        }
    }
}
