package fr.lunaison.screenshots

import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityOptionsCompat
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.data.Partner
import fr.lunaison.core.data.PartnerChannel
import fr.lunaison.core.designsystem.LunaisonTheme
import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.Baseline
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.Mood
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.tr
import fr.lunaison.ui.Actions
import fr.lunaison.ui.AppState
import fr.lunaison.ui.ArticleScreen
import fr.lunaison.ui.CalendarScreen
import fr.lunaison.ui.InsightsScreen
import fr.lunaison.ui.HealthReportScreen
import fr.lunaison.ui.HomeScreen
import fr.lunaison.ui.PeriodUndo
import fr.lunaison.ui.LocalReduceMotion
import fr.lunaison.ui.HormoneCurvesDiagram
import fr.lunaison.ui.InteractiveUterusDiagram
import fr.lunaison.ui.UterusPart
import fr.lunaison.ui.VulvaDiagram
import fr.lunaison.ui.LearnScreen
import fr.lunaison.ui.LogScreen
import fr.lunaison.ui.OnboardingScreen
import fr.lunaison.ui.OnboardingStep
import fr.lunaison.ui.SettingsScreen
import fr.lunaison.ui.ShareScreen
import fr.lunaison.ui.UpcomingFrieze
import fr.lunaison.core.cycle.CycleState
import org.junit.Rule
import org.junit.Test
import kotlinx.datetime.LocalDate
import java.util.Locale
import fr.lunaison.core.model.isAfter
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.of
import fr.lunaison.core.model.plusDays

/** Données d'exemple : quatre cycles notés, avec des symptômes qui reviennent avant les règles. */
object Sample {
    val today: LocalDate = LocalDate.of(2026, 11, 4)
    private val starts = listOf(
        LocalDate.of(2026, 7, 13),
        LocalDate.of(2026, 8, 11),
        LocalDate.of(2026, 9, 8),
        LocalDate.of(2026, 10, 8),
    )

    fun logs(until: LocalDate = today): List<DayLog> = buildList {
        starts.forEachIndexed { index, start ->
            val flows = listOf(Flow.MEDIUM, Flow.HEAVY, Flow.MEDIUM, Flow.LIGHT, Flow.SPOTTING)
            flows.forEachIndexed { day, flow ->
                add(
                    DayLog(
                        start.plusDays(day.toLong()),
                        flow = flow,
                        pain = if (day == 0) Pain.MODERATE else if (day == 1) Pain.MILD else null,
                        symptoms = if (day == 0) setOf(Symptom.FATIGUE, Symptom.BACK_PAIN) else emptySet(),
                    ),
                )
            }
            if (index > 0) {
                add(DayLog(start.minusDays(3), symptoms = setOf(Symptom.BREAST_TENDERNESS, Symptom.BLOATING), moods = setOf(Mood.IRRITABLE)))
                add(DayLog(start.minusDays(2), symptoms = setOf(Symptom.BREAST_TENDERNESS), moods = setOf(Mood.SENSITIVE)))
            }
            add(DayLog(start.plusDays(10), moods = setOf(Mood.ENERGETIC, Mood.HAPPY)))
        }
        add(DayLog(today, symptoms = setOf(Symptom.BLOATING), moods = setOf(Mood.CALM), note = tr("Grosse journée, mais ça va.", "Busy day, but I'm okay.")))
    }.filter { !it.date.isAfter(until) }

    val settings = AppSettings(
        onboarded = true,
        baseline = Baseline(AgeGroup.ADULT),
        partner = Partner("Camille", "+33 6 12 34 56 78", PartnerChannel.SIGNAL),
    )

    fun state(today: LocalDate = Sample.today, logs: List<DayLog> = logs(today)) = AppState.compute(logs, settings, today)

    val periodToday: LocalDate = LocalDate.of(2026, 10, 9)
}

internal object NoActions : Actions {
    override fun save(log: DayLog) = Unit
    override fun updateSettings(transform: (AppSettings) -> AppSettings) = Unit
    override fun eraseAll() = Unit
    override suspend fun exportCsv(): String = ""
}

/**
 * Une série de captures dans une langue : [ScreensTest] en français (docs/captures),
 * [ScreensEnTest] en anglais (docs/captures/en). Les textes de l'appli suivent la langue de la JVM.
 */
abstract class LocalizedScreens(private val locale: Locale) {

    init {
        Locale.setDefault(locale)
    }

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5.copy(locale = locale.language), maxPercentDifference = 0.1)

    // Les écrans qui ouvrent le sélecteur de contacts ou de fichiers ont besoin d'un registre, même factice.
    private val registryOwner = object : ActivityResultRegistryOwner {
        override val activityResultRegistry = object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>, input: I, options: ActivityOptionsCompat?) = Unit
        }
    }

    private fun shot(name: String, dark: Boolean = false, content: @Composable () -> Unit) {
        paparazzi.snapshot(name) {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides registryOwner, LocalReduceMotion provides true) {
                LunaisonTheme(dark = dark) {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content() }
                }
            }
        }
    }

    @Test
    fun captures() {
        val state = Sample.state()
        shot("bienvenue") { OnboardingScreen(today = Sample.today, onFinish = {}, onDemo = {}) }
        shot("bienvenue_sombre", dark = true) { OnboardingScreen(today = Sample.today, onFinish = {}, onDemo = {}) }
        shot("situation") { OnboardingScreen(today = Sample.today, onFinish = {}, startStep = OnboardingStep.SITUATION) }
        shot("situation_sombre", dark = true) { OnboardingScreen(today = Sample.today, onFinish = {}, startStep = OnboardingStep.SITUATION) }
        shot("accueil") { HomeScreen(state, NoActions, { _, _ -> }, {}, {}, {}) }
        shot("accueil_sombre", dark = true) { HomeScreen(state, NoActions, { _, _ -> }, {}, {}, {}) }
        shot("accueil_regles") { HomeScreen(Sample.state(Sample.periodToday), NoActions, { _, _ -> }, {}, {}, {}) }
        val irregularLogs = listOf(147L, 112L, 12L).flatMap { offset ->
            val start = Sample.today.minusDays(offset)
            listOf(DayLog(start, flow = Flow.HEAVY), DayLog(start.plusDays(1), flow = Flow.LIGHT))
        }
        val irregular = AppState.compute(irregularLogs, Sample.settings.copy(irregularCyclesMode = true), Sample.today)
        shot("accueil_irregulier") { HomeScreen(irregular, NoActions, { _, _ -> }, {}, {}, {}) }
        val pinned = AppState.compute(Sample.logs(), Sample.settings.copy(quickSymptoms = listOf(Symptom.FATIGUE, Symptom.BLOATING)), Sample.today)
        shot("accueil_favoris") { HomeScreen(pinned, NoActions, { _, _ -> }, {}, {}, {}) }
        shot("accueil_favoris_sombre", dark = true) { HomeScreen(pinned, NoActions, { _, _ -> }, {}, {}, {}) }
        shot("journee") { LogScreen(state, Sample.today, periodStart = false, onSave = {}, onBack = {}) }
        shot("journee_sombre", dark = true) { LogScreen(state, Sample.today, periodStart = false, onSave = {}, onBack = {}) }
        shot("calendrier") { CalendarScreen(state, onDay = {}) }
        shot("tendances") { InsightsScreen(state, onBack = {}, onArticle = {}) }
        shot("tendances_sombre", dark = true) { InsightsScreen(state, onBack = {}, onArticle = {}) }
        shot("consultation") { HealthReportScreen(state, onBack = {}) }
        shot("calendrier_sombre", dark = true) { CalendarScreen(state, onDay = {}) }
        shot("calendrier_regles") { CalendarScreen(Sample.state(Sample.periodToday), onDay = {}) }
        shot("comprendre") { LearnScreen(onArticle = {}) }
        shot("fiche_cycle") { ArticleScreen("cycle", onBack = {}) }
        shot("fiche_cycle_sombre", dark = true) { ArticleScreen("cycle", onBack = {}) }
        shot("fiche_douleurs") { ArticleScreen("douleurs", onBack = {}) }
        shot("partage") { ShareScreen(state, NoActions, onBack = {}, onArticle = {}) }
        // Un code donné il y a plus d'un cycle : l'écran s'ouvre sur « Partager mon calendrier », avec le rappel de mise à jour.
        val calendarShare = AppState.compute(Sample.logs(), Sample.settings.copy(partnerSharedOn = Sample.today.minusDays(40)), Sample.today)
        shot("partage_calendrier") { ShareScreen(calendarShare, NoActions, onBack = {}, onArticle = {}) }
        shot("reglages") { SettingsScreen(state, NoActions, versionName = "0.1.0", onArticle = {}) }
        shot("reglages_sombre", dark = true) { SettingsScreen(state, NoActions, versionName = "0.1.0", onArticle = {}) }
    }
}

class ScreensTest : LocalizedScreens(Locale.FRENCH)

class ScreensEnTest : LocalizedScreens(Locale.ENGLISH)

/** Schémas de la fiche « cycle », sur un écran très haut pour les voir en entier (non publié dans la doc). */
class DiagrammesTest {
    init {
        Locale.setDefault(Locale.FRENCH)
    }

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(locale = "fr", screenHeight = 2600),
        maxPercentDifference = 0.1,
    )

    private fun shot(name: String, dark: Boolean = false, content: @Composable () -> Unit) {
        paparazzi.snapshot(name) {
            LunaisonTheme(dark = dark) {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)) { content() }
            }
        }
    }

    @Test
    fun captures() {
        shot("vulve") { VulvaDiagram() }
        shot("vulve_sombre", dark = true) { VulvaDiagram() }
        shot("hormones") { HormoneCurvesDiagram() }
        shot("hormones_sombre", dark = true) { HormoneCurvesDiagram() }
        shot("uterus_j14") { InteractiveUterusDiagram() }
        shot("uterus_j14_sombre", dark = true) { InteractiveUterusDiagram() }
        shot("uterus_j2_col", dark = false) { InteractiveUterusDiagram(UterusPart.CERVIX, 2) }
        shot("uterus_j21_ovaires_sombre", dark = true) { InteractiveUterusDiagram(UterusPart.OVARIES, 21) }
        val state = Sample.state()
        val cycle = state.cycle as CycleState.Known
        val todayLog = state.logFor(state.today)
        shot("frise") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                UpcomingFrieze(cycle = cycle, todayLog = todayLog, onLogDay = {})
            }
        }
        shot("frise_sombre", dark = true) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                UpcomingFrieze(cycle = cycle, todayLog = todayLog, onLogDay = {})
            }
        }
        shot("frise_detail") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                UpcomingFrieze(
                    cycle = cycle,
                    todayLog = todayLog,
                    onLogDay = {},
                    initialSelectedDate = cycle.next.start,
                )
            }
        }
    }
}

/** Capture grande police (fontScale 2.0, allemand) de la frise avec détail déplié. */
class FriseGrandePoliceDeTest {
    init {
        Locale.setDefault(Locale.GERMAN)
    }

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(locale = "de", fontScale = 2f, screenHeight = 2600),
        maxPercentDifference = 0.1,
    )

    @Test
    fun captures() {
        val state = Sample.state()
        val cycle = state.cycle as CycleState.Known
        val todayLog = state.logFor(state.today)
        paparazzi.snapshot("frise_de_2x") {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                LunaisonTheme(dark = false) {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            UpcomingFrieze(
                                cycle = cycle,
                                todayLog = todayLog,
                                onLogDay = {},
                                initialSelectedDate = cycle.next.start,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Réglages fabriqués avec le rappel persistant actif. */
private fun medState(): AppState {
    val medSettings = Sample.settings.copy(
        reminders = Sample.settings.reminders.copy(
            medicationReminder = true,
            medicationLabel = "Pilule",
            medicationReminderPersistent = true,
            medicationReminderRepeatMinutes = 15,
        ),
    )
    return AppState.compute(Sample.logs(), medSettings, Sample.today)
}

/** Captures du rappel pilule persistant (accueil clair/sombre). */
class RappelPiluleTest {
    init {
        Locale.setDefault(Locale.FRENCH)
    }

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(locale = "fr"),
        maxPercentDifference = 0.1,
    )

    private val registryOwner = object : ActivityResultRegistryOwner {
        override val activityResultRegistry = object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>, input: I, options: ActivityOptionsCompat?) = Unit
        }
    }

    @Test
    fun captures() {
        val state = medState()
        paparazzi.snapshot("rappel_pilule_accueil") {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides registryOwner, LocalReduceMotion provides true) {
                LunaisonTheme(dark = false) {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                        HomeScreen(state, NoActions, { _, _ -> }, {}, {}, {}, medicationReminderHighlighted = true)
                    }
                }
            }
        }
        paparazzi.snapshot("rappel_pilule_accueil_sombre") {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides registryOwner, LocalReduceMotion provides true) {
                LunaisonTheme(dark = true) {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                        HomeScreen(state, NoActions, { _, _ -> }, {}, {}, {}, medicationReminderHighlighted = true)
                    }
                }
            }
        }
    }
}

/** Section de réglages du rappel : elle est loin dans la page, d'où l'écran haut. */
class RappelPiluleReglagesTest {
    init {
        Locale.setDefault(Locale.FRENCH)
    }

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(locale = "fr", screenHeight = 5600),
        maxPercentDifference = 0.1,
    )

    private val registryOwner = object : ActivityResultRegistryOwner {
        override val activityResultRegistry = object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>, input: I, options: ActivityOptionsCompat?) = Unit
        }
    }

    @Test
    fun captures() {
        val state = medState()
        paparazzi.snapshot("rappel_pilule_reglages") {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides registryOwner, LocalReduceMotion provides true) {
                LunaisonTheme(dark = false) {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                        SettingsScreen(state, NoActions, versionName = "1.12.0", onArticle = {}, remindersInitiallyOpen = true)
                    }
                }
            }
        }
    }
}

/** Capture allemande à fontScale = 2f du rappel pilule persistant sur l'accueil. */
class RappelPiluleDe2xTest {
    init {
        Locale.setDefault(Locale.GERMAN)
    }

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(locale = "de", fontScale = 2f, screenHeight = 2600),
        maxPercentDifference = 0.1,
    )

    private val registryOwner = object : ActivityResultRegistryOwner {
        override val activityResultRegistry = object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>, input: I, options: ActivityOptionsCompat?) = Unit
        }
    }

    @Test
    fun captures() {
        val medSettings = Sample.settings.copy(
            reminders = Sample.settings.reminders.copy(
                medicationReminder = true,
                medicationLabel = "Pille",
                medicationReminderPersistent = true,
                medicationReminderRepeatMinutes = 30,
            ),
        )
        val state = AppState.compute(Sample.logs(), medSettings, Sample.today)
        paparazzi.snapshot("rappel_pilule_de_2x") {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides registryOwner, LocalReduceMotion provides true) {
                LunaisonTheme(dark = false) {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                        HomeScreen(state, NoActions, { _, _ -> }, {}, {}, {}, medicationReminderHighlighted = true)
                    }
                }
            }
        }
    }
}

abstract class ParcoursCompact(locale: Locale, scale: Float) {
    init {
        Locale.setDefault(locale)
    }

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(
            density = com.android.resources.Density.XHIGH,
            screenWidth = 720,
            screenHeight = 1280,
            locale = locale.language,
            fontScale = scale,
        ),
    )

    @Test
    fun parcours() {
        val state = Sample.state(logs = Sample.logs().filterNot { it.date == Sample.today })
        for (dark in listOf(false, true)) {
            val theme = if (dark) "sombre" else "clair"
            paparazzi.snapshot("annulation_$theme") {
                LunaisonTheme(dark = dark) {
                    androidx.compose.material3.Surface(color = MaterialTheme.colorScheme.background) {
                        Column(Modifier.padding(20.dp)) {
                            PeriodUndo(Flow.HEAVY, onUndo = { true }, onDone = {})
                        }
                    }
                }
            }
            for (home in listOf(true, false)) {
                val screen = if (home) "accueil" else "noter"
                paparazzi.snapshot("${screen}_$theme") {
                    CompositionLocalProvider(LocalReduceMotion provides true) {
                        LunaisonTheme(dark = dark) {
                            // Réserver les barres système et, sur l'accueil, les onglets du Scaffold.
                            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
                                .padding(top = 24.dp, bottom = if (home) 104.dp else 24.dp)) {
                                if (home) {
                                    HomeScreen(state, NoActions, { _, _ -> }, {}, {}, {})
                                } else {
                                    LogScreen(state, Sample.today, periodStart = false, onSave = {}, onBack = {})
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

class ParcoursCompactFrTest : ParcoursCompact(Locale.FRENCH, 1f)
class ParcoursCompactDe2xTest : ParcoursCompact(Locale.GERMAN, 2f)

/** Lisibilité de l'accueil et du calendrier sur un téléphone en grande police. */
class GrandePoliceCalendrierTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(
            density = com.android.resources.Density.XHIGH,
            screenWidth = 720,
            screenHeight = 2600,
            locale = "fr",
            fontScale = 2f,
        ),
    )

    @Test
    fun captures() {
        Locale.setDefault(Locale.FRENCH)
        val state = Sample.state()
        for (dark in listOf(false, true)) {
            val theme = if (dark) "sombre" else "clair"
            for (home in listOf(true, false)) {
                val screen = if (home) "accueil" else "calendrier"
                paparazzi.snapshot("${screen}_$theme") {
                    CompositionLocalProvider(LocalReduceMotion provides true) {
                        LunaisonTheme(dark = dark) {
                            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                                if (home) HomeScreen(state, NoActions, { _, _ -> }, {}, {}, {})
                                else CalendarScreen(state, onDay = {})
                            }
                        }
                    }
                }
            }
        }
    }
}
