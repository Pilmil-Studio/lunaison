package fr.lunaison.core.data

import fr.lunaison.core.cycle.ReminderSettings
import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.Baseline
import fr.lunaison.core.model.CervicalMucus
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.LogSection
import fr.lunaison.core.model.MedicationKind
import fr.lunaison.core.model.PillStatus
import fr.lunaison.core.model.Situation
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.minusDays
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LogSectionsTest {

    private val today = LocalDate(2026, 11, 20)
    private val adult = AppSettings(baseline = Baseline(AgeGroup.ADULT))
    private val under18 = AppSettings(baseline = Baseline(AgeGroup.UNDER_18))

    private fun log(daysAgo: Int, build: DayLog.() -> DayLog = { this }) = DayLog(today.minusDays(daysAgo)).build()

    private val always = setOf(LogSection.SYMPTOMS, LogSection.MOOD, LogSection.MEDICATIONS, LogSection.CONTEXT, LogSection.NOTE)

    // Valeurs par défaut

    @Test
    fun `par defaut un adulte sans suivi voit l'essentiel, sans glaires, contraception, temperature ni poids`() {
        assertEquals(always + LogSection.INTIMACY, defaultLogSections(adult, emptyList(), today))
    }

    @Test
    fun `le suivi des signes d'ovulation affiche glaires et temperature`() {
        val s = adult.copy(trackOvulationSigns = true)
        assertEquals(always + LogSection.INTIMACY + LogSection.MUCUS + LogSection.TEMPERATURE, defaultLogSections(s, emptyList(), today))
    }

    @Test
    fun `des glaires inhabituelles dans les 60 derniers jours gardent Glaires visible sans le suivi`() {
        fun visible(daysAgo: Int, mucus: CervicalMucus) =
            LogSection.MUCUS in defaultLogSections(adult, listOf(log(daysAgo) { copy(mucus = mucus) }), today)
        assertTrue(visible(0, CervicalMucus.UNUSUAL))
        assertTrue(visible(59, CervicalMucus.UNUSUAL))
        assertFalse(visible(60, CervicalMucus.UNUSUAL))
        // Seules les glaires inhabituelles comptent, pas les autres aspects.
        assertFalse(visible(3, CervicalMucus.DRY))
        assertFalse(visible(3, CervicalMucus.EGG_WHITE))
    }

    @Test
    fun `les glaires inhabituelles ne font pas apparaitre la temperature`() {
        val logs = listOf(log(2) { copy(mucus = CervicalMucus.UNUSUAL) })
        val defaults = defaultLogSections(adult, logs, today)
        assertTrue(LogSection.MUCUS in defaults)
        assertFalse(LogSection.TEMPERATURE in defaults)
    }

    @Test
    fun `la contraception est visible selon la situation, le rappel ou une contraception notee`() {
        assertFalse(LogSection.PILL in defaultLogSections(adult, emptyList(), today))
        for (situation in Situation.entries) {
            val visible = LogSection.PILL in defaultLogSections(adult.withSituation(situation), emptyList(), today)
            assertEquals(situation == Situation.CONTINUOUS_CONTRACEPTION, visible, situation.name)
        }
        val reminder = adult.copy(reminders = ReminderSettings(medicationReminder = true))
        assertTrue(LogSection.PILL in defaultLogSections(reminder, emptyList(), today))
        // Une contraception notée il y a longtemps compte aussi.
        val noted = listOf(log(400) { copy(pillStatus = PillStatus.TAKEN) })
        assertTrue(LogSection.PILL in defaultLogSections(adult, noted, today))
        // Un médicament noté n'est pas une contraception.
        val medication = listOf(log(2) { copy(medications = setOf(MedicationKind.entries.first())) })
        assertFalse(LogSection.PILL in defaultLogSections(adult, medication, today))
    }

    @Test
    fun `le rappel de pilule du profil principal ne montre pas la contraception dans un autre profil`() {
        val reminder = adult.copy(reminders = ReminderSettings(medicationReminder = true))
        assertTrue(LogSection.PILL in defaultLogSections(reminder, emptyList(), today, remindersApply = true))
        assertFalse(LogSection.PILL in defaultLogSections(reminder, emptyList(), today, remindersApply = false))
        assertFalse(LogSection.PILL in chosenLogSections(reminder, emptyList(), today, remindersApply = false))
        assertFalse(LogSection.PILL in visibleLogSections(reminder, emptyList(), today, remindersApply = false))
    }

    @Test
    fun `vie intime et desir est masquee par defaut avant 18 ans seulement`() {
        assertFalse(LogSection.INTIMACY in defaultLogSections(under18, emptyList(), today))
        assertTrue(LogSection.INTIMACY in defaultLogSections(adult, emptyList(), today))
    }

    @Test
    fun `le poids est masque par defaut et les autres sections restent visibles pour tout le monde`() {
        for (settings in listOf(adult, under18, adult.copy(trackOvulationSigns = true))) {
            val defaults = defaultLogSections(settings, emptyList(), today)
            assertFalse(LogSection.WEIGHT in defaults)
            assertTrue(defaults.containsAll(always))
        }
    }

    // Choix de la personne

    @Test
    fun `un choix remplace la valeur par defaut section par section`() {
        val s = adult.withLogSection(LogSection.WEIGHT, true).withLogSection(LogSection.MOOD, false)
        val chosen = chosenLogSections(s, emptyList(), today)
        assertTrue(LogSection.WEIGHT in chosen)
        assertFalse(LogSection.MOOD in chosen)
        // Les sections sans choix suivent toujours les valeurs par défaut.
        assertTrue(LogSection.SYMPTOMS in chosen)
        assertFalse(LogSection.MUCUS in chosen)
    }

    @Test
    fun `une section sans choix suit les valeurs par defaut quand les reglages changent`() {
        val s = adult.withLogSection(LogSection.WEIGHT, true)
        assertFalse(LogSection.TEMPERATURE in chosenLogSections(s, emptyList(), today))
        assertTrue(LogSection.TEMPERATURE in chosenLogSections(s.copy(trackOvulationSigns = true), emptyList(), today))
        // Un choix explicite l'emporte sur le suivi des signes d'ovulation.
        assertFalse(LogSection.TEMPERATURE in chosenLogSections(s.copy(trackOvulationSigns = true).withLogSection(LogSection.TEMPERATURE, false), emptyList(), today))
    }

    @Test
    fun `revenir aux valeurs par defaut efface tous les choix`() {
        val s = adult.withLogSection(LogSection.WEIGHT, true).withLogSection(LogSection.NOTE, false).withDefaultLogSections()
        assertEquals(emptyMap(), s.logSectionChoices)
        assertEquals(defaultLogSections(adult, emptyList(), today), chosenLogSections(s, emptyList(), today))
    }

    @Test
    fun `une section forcee par une donnee du jour est montree meme masquee`() {
        val s = adult.withLogSection(LogSection.NOTE, false).withLogSection(LogSection.WEIGHT, false)
        val hidden = visibleLogSections(s, emptyList(), today)
        assertFalse(LogSection.NOTE in hidden)
        assertFalse(LogSection.WEIGHT in hidden)
        val shown = visibleLogSections(s, emptyList(), today, forced = setOf(LogSection.NOTE, LogSection.WEIGHT))
        assertTrue(LogSection.NOTE in shown)
        assertTrue(LogSection.WEIGHT in shown)
    }

    @Test
    fun `il n'y a jamais de doublon dans les sections montrees`() {
        val shown = visibleLogSections(adult, emptyList(), today, forced = LogSection.entries.toSet())
        assertEquals(LogSection.entries.size, shown.size)
        assertEquals(LogSection.entries.toSet(), shown.toSet())
    }

    // Ordre d'usage

    @Test
    fun `sans rien de note l'ordre actuel est conserve`() {
        assertEquals(LogSection.entries, logSectionsByUsage(emptyList(), today))
        assertEquals(
            listOf(LogSection.SYMPTOMS, LogSection.MOOD, LogSection.INTIMACY, LogSection.MEDICATIONS, LogSection.CONTEXT, LogSection.NOTE),
            visibleLogSections(adult, emptyList(), today),
        )
    }

    @Test
    fun `les sections les plus notees sur 60 jours passent devant`() {
        val logs = listOf(
            log(1) { copy(note = "a") },
            log(2) { copy(note = "b", moods = setOf(fr.lunaison.core.model.Mood.CALM)) },
            log(3) { copy(note = "c") },
            log(4) { copy(moods = setOf(fr.lunaison.core.model.Mood.CALM)) },
            log(5) { copy(symptoms = setOf(Symptom.FATIGUE)) },
        )
        val order = logSectionsByUsage(logs, today)
        // Note 3, humeur 2, symptômes 1, puis le reste dans l'ordre actuel.
        assertEquals(listOf(LogSection.NOTE, LogSection.MOOD, LogSection.SYMPTOMS), order.take(3))
        assertEquals(LogSection.entries.filterNot { it in setOf(LogSection.NOTE, LogSection.MOOD, LogSection.SYMPTOMS) }, order.drop(3))
    }

    @Test
    fun `a egalite l'ordre actuel departage`() {
        val logs = listOf(log(1) { copy(note = "a", weight = 60f, moods = setOf(fr.lunaison.core.model.Mood.CALM)) })
        // Une journée chacune : humeur, poids et note gardent leur ordre relatif d'origine.
        assertEquals(listOf(LogSection.MOOD, LogSection.WEIGHT, LogSection.NOTE), logSectionsByUsage(logs, today).take(3))
    }

    @Test
    fun `une journee compte une fois par section et les journees hors fenetre ne comptent pas`() {
        val logs = listOf(
            log(0) { copy(symptoms = setOf(Symptom.FATIGUE, Symptom.HEADACHE, Symptom.BLOATING)) },
            log(59) { copy(note = "dans la fenetre") },
            log(60) { copy(note = "trop ancienne") },
            log(61) { copy(note = "trop ancienne") },
            log(70) { copy(note = "trop ancienne") },
        )
        // Notes : 1 jour dans la fenêtre. Symptômes : 1 jour (pas 3). Égalité : l'ordre actuel place les symptômes avant.
        assertEquals(listOf(LogSection.SYMPTOMS, LogSection.NOTE), logSectionsByUsage(logs, today).take(2))
        val onlyOld = listOf(log(60) { copy(note = "x") }, log(90) { copy(note = "y") })
        assertEquals(LogSection.entries, logSectionsByUsage(onlyOld, today))
    }

    @Test
    fun `les journees futures ne comptent pas`() {
        val future = DayLog(today.minusDays(-3), note = "demain")
        assertEquals(LogSection.entries, logSectionsByUsage(listOf(future), today))
    }

    @Test
    fun `l'ordre d'usage s'applique aux sections visibles et laisse regles et douleur hors du calcul`() {
        val logs = (1..5).map { log(it) { copy(note = "n", flow = fr.lunaison.core.model.Flow.MEDIUM) } }
        val shown = visibleLogSections(adult, logs, today)
        assertEquals(LogSection.NOTE, shown.first())
        assertEquals(LogSection.entries.filter { it in shown }.toSet(), shown.toSet())
    }
}
