package fr.lunaison.core.cycle

import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.Baseline
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.DayTag
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.Mood
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.PartnerPeriod
import fr.lunaison.core.model.PartnerSnapshot
import fr.lunaison.core.model.Symptom
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import fr.lunaison.core.model.of
import fr.lunaison.core.model.isBefore
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.plusDays

private val D0: LocalDate = LocalDate.of(2026, 1, 5)

/** Règles de [length] jours commençant [offset] jours après D0. */
private fun period(offset: Int, length: Int = 5, flow: Flow = Flow.MEDIUM, pain: Pain? = null): List<DayLog> =
    (0 until length).map { DayLog(D0.plusDays((offset + it).toLong()), flow = flow, pain = pain) }

/** Règles régulières : chaque élément de [lengths] est la durée d'un cycle. */
private fun history(vararg lengths: Int): List<DayLog> {
    var offset = 0
    val logs = mutableListOf<DayLog>()
    for (length in lengths) {
        logs += period(offset)
        offset += length
    }
    logs += period(offset)
    return logs
}

private fun known(state: CycleState): CycleState.Known = assertIs<CycleState.Known>(state)

class PeriodDetectorTest {

    @Test
    fun `des jours separes par un oubli forment deux episodes distincts`() {
        val logs = period(0, 2) + period(3, 2)
        val detection = PeriodDetector.detect(logs)
        assertEquals(2, detection.periods.size)
    }

    @Test
    fun `l ecart exact de trois jours reste dans le meme episode et quatre jours en ouvre un second`() {
        val same = PeriodDetector.detect(listOf(DayLog(D0, flow = Flow.MEDIUM), DayLog(D0.plusDays(3), flow = Flow.MEDIUM)))
        assertEquals(1, same.periods.size)
        assertEquals(4, same.periods.single().length)

        val split = PeriodDetector.detect(listOf(DayLog(D0, flow = Flow.MEDIUM), DayLog(D0.plusDays(4), flow = Flow.MEDIUM)))
        assertEquals(listOf(D0, D0.plusDays(4)), split.periods.map { it.start })
    }

    @Test
    fun `les traces avant les regles ne decalent pas le premier jour`() {
        val logs = listOf(DayLog(D0, flow = Flow.SPOTTING)) + period(1, 4)
        val period = PeriodDetector.detect(logs).periods.single()
        assertEquals(D0.plusDays(1), period.start)
    }

    @Test
    fun `des traces isolees ne sont pas des regles`() {
        val logs = period(0) + DayLog(D0.plusDays(14), flow = Flow.SPOTTING)
        val detection = PeriodDetector.detect(logs)
        assertEquals(1, detection.periods.size)
        assertEquals(listOf(D0.plusDays(14)), detection.spotting)
    }
}

class CycleAnalyzerTest {

    @Test
    fun `sans rien de note l etat est inconnu`() {
        assertEquals(CycleState.Unknown, CycleAnalyzer.analyze(emptyList(), null, D0))
    }

    @Test
    fun `la date declaree au demarrage suffit pour une premiere prevision`() {
        val baseline = Baseline(AgeGroup.ADULT, lastPeriodStart = D0, usualCycleLength = 30)
        val state = known(CycleAnalyzer.analyze(emptyList(), baseline, D0.plusDays(10)))
        assertEquals(D0.plusDays(30), state.next.start)
        assertEquals(Confidence.PROVISIONAL, state.stats.confidence)
        assertEquals(CycleConfig.PROVISIONAL_SPREAD, state.stats.spread)
        assertEquals(11, state.dayOfCycle)
    }

    @Test
    fun `la prevision suit la mediane des derniers cycles`() {
        val logs = history(27, 29, 28, 35, 28)
        val lastStart = D0.plusDays(27L + 29 + 28 + 35 + 28)
        val state = known(CycleAnalyzer.analyze(logs, null, lastStart.plusDays(10)))
        assertEquals(28, state.stats.cycleLength)
        assertEquals(lastStart.plusDays(28), state.next.start)
        assertEquals(Confidence.GOOD, state.stats.confidence)
    }

    @Test
    fun `la marge reste dans les bornes`() {
        val regular = known(CycleAnalyzer.analyze(history(28, 28, 28, 28), null, D0.plusDays(120)))
        assertEquals(CycleConfig.MIN_SPREAD, regular.stats.spread)
        val chaotic = known(CycleAnalyzer.analyze(history(22, 45, 25, 60, 24), null, D0.plusDays(190)))
        assertEquals(CycleConfig.MAX_SPREAD, chaotic.stats.spread)
    }

    @Test
    fun `un cycle invraisemblable est ignore pour la prevision`() {
        val state = known(CycleAnalyzer.analyze(history(28, 28, 140), null, D0.plusDays(200)))
        assertEquals(28, state.stats.cycleLength)
    }

    @Test
    fun `phases d un cycle de 28 jours`() {
        val logs = history(28, 28, 28)
        val start = D0.plusDays(84)
        fun phaseOn(day: Int) = known(CycleAnalyzer.analyze(logs, null, start.plusDays(day - 1L))).phase
        assertEquals(Phase.MENSTRUAL, phaseOn(2))
        assertEquals(Phase.FOLLICULAR, phaseOn(8))
        // Ovulation estimée 13 jours avant les règles suivantes, soit le 16e jour.
        assertEquals(Phase.OVULATION, phaseOn(16))
        assertEquals(Phase.LUTEAL, phaseOn(24))
    }

    @Test
    fun `retard au-dela de la plage estimee`() {
        val logs = history(28, 28, 28)
        val start = D0.plusDays(84)
        val state = known(CycleAnalyzer.analyze(logs, null, start.plusDays(33)))
        assertEquals(Phase.LATE, state.phase)
        assertEquals(5, state.daysLate)
        assertTrue(state.possiblePregnancyHint)
    }

    @Test
    fun `fenetre fertile et date d ovulation estimees`() {
        val logs = history(28, 28, 28)
        val start = D0.plusDays(84)
        val state = known(CycleAnalyzer.analyze(logs, null, start.plusDays(15)))
        assertEquals(start.plusDays(15), state.ovulationDate)
        assertTrue(state.inFertileWindow)
    }

    @Test
    fun `les regles en cours sont reconnues meme si aujourd hui n est pas encore note`() {
        val logs = history(28) + period(56, 2)
        val state = known(CycleAnalyzer.analyze(logs, null, D0.plusDays(58)))
        assertTrue(state.inPeriod)
        assertEquals(Phase.MENSTRUAL, state.phase)
    }

    @Test
    fun `la frise des 7 prochains jours passe en phase folliculaire apres les regles probables`() {
        val logs = period(0, 3) + period(28, 3) + period(56, 3)
        // Prochaines règles prévues à J84 pour 3 jours (J84..J86) ; à J82, J+5..J+7 (J87..J89) sont après les règles.
        val state = known(CycleAnalyzer.analyze(logs, null, D0.plusDays(82)))
        val forecasts = state.upcomingDayForecasts(7)
        val afterLikely = forecasts.filter { !it.inLikelyPeriod && !it.date.isBefore(state.next.start) }
        assertTrue(afterLikely.isNotEmpty())
        assertTrue(afterLikely.all { it.phase == Phase.FOLLICULAR })
    }

    @Test
    fun `la duree habituelle des regles calculee depuis l historique est bornee a 10 jours`() {
        val logs = period(0, 18) + period(28, 3)
        val state = known(CycleAnalyzer.analyze(logs, null, D0.plusDays(40)))
        assertTrue(state.stats.periodLength <= 10)
    }
}

class CycleAlertsTest {

    private fun alerts(logs: List<DayLog>, today: LocalDate, ageGroup: AgeGroup = AgeGroup.ADULT) =
        CycleAlerts.evaluate(known(CycleAnalyzer.analyze(logs, null, today)), ageGroup)

    private fun alertsWithLogs(logs: List<DayLog>, today: LocalDate) =
        CycleAlerts.evaluate(known(CycleAnalyzer.analyze(logs, null, today)), AgeGroup.ADULT, logs)

    @Test
    fun `un historique regulier ne declenche rien`() {
        assertEquals(emptyList(), alerts(history(28, 29, 27, 28), D0.plusDays(120)))
    }

    @Test
    fun `douleurs fortes sur deux regles`() {
        val logs = period(0, pain = Pain.SEVERE) + period(28, pain = Pain.SEVERE) + period(56)
        assertTrue(AlertKind.SEVERE_PAIN in alerts(logs, D0.plusDays(70)))
    }

    @Test
    fun `regles de plus de huit jours`() {
        val logs = period(0, 9) + period(28)
        assertTrue(AlertKind.LONG_PERIOD in alerts(logs, D0.plusDays(40)))
    }

    @Test
    fun `cycles courts repetes chez l adulte mais pas a l adolescence`() {
        val logs = history(22, 22, 22)
        assertTrue(AlertKind.CYCLE_LENGTH in alerts(logs, D0.plusDays(70)))
        assertFalse(AlertKind.CYCLE_LENGTH in alerts(logs, D0.plusDays(70), AgeGroup.UNDER_18))
    }

    @Test
    fun `le cycle qui enjambe une grossesse est exclu et ne se compare pas aux cycles d avant`() {
        // Deux cycles courts, un intervalle de 300 jours (grossesse), puis le premier cycle d'après, court lui aussi.
        val logs = history(22, 22, 300, 22)
        val state = known(CycleAnalyzer.analyze(logs, null, D0.plusDays(22 + 22 + 300 + 22 + 10)))
        assertEquals(listOf(22, 22, 300, 22), state.cycles.map { it.length })
        assertFalse(state.cycles[2].isPlausible)
        // Seul le cycle d'après compte : rien à comparer, donc pas d'alerte « cycles courts ».
        assertFalse(AlertKind.CYCLE_LENGTH in CycleAlerts.evaluate(state, AgeGroup.ADULT))
        // Deux cycles courts consécutifs après la grossesse la déclenchent toujours.
        val after = known(CycleAnalyzer.analyze(history(22, 22, 300, 22, 22), null, D0.plusDays(22 + 22 + 300 + 22 + 22 + 10)))
        assertTrue(AlertKind.CYCLE_LENGTH in CycleAlerts.evaluate(after, AgeGroup.ADULT))
    }

    @Test
    fun `cycles tres variables chez l adulte seulement`() {
        val logs = history(24, 36, 26, 37)
        assertTrue(AlertKind.IRREGULAR in alerts(logs, D0.plusDays(130)))
        assertFalse(AlertKind.IRREGULAR in alerts(logs, D0.plusDays(130), AgeGroup.UNDER_18))
    }

    @Test
    fun `plus de quatre-vingt-dix jours sans regles`() {
        assertTrue(AlertKind.NO_PERIOD in alerts(period(0), D0.plusDays(95)))
    }

    /** Cinq règles tous les 28 jours, avec une humeur dans les 10 jours avant les trois premières règles suivantes. */
    private fun distressLogs(cyclesWithMood: Set<Int>, outsideMood: Boolean = false): List<DayLog> {
        val moods = mutableListOf<DayLog>()
        (0 until 4).forEach { cycle ->
            if (cycle in cyclesWithMood) {
                (0 until 4).forEach { moods += DayLog(D0.plusDays((cycle * 28 + 20 + it).toLong()), moods = setOf(Mood.SAD)) }
                moods += DayLog(D0.plusDays((cycle * 28 + 25).toLong()), moods = setOf(Mood.ANXIOUS, Mood.CALM))
            }
            if (outsideMood) {
                (0 until 6).forEach { moods += DayLog(D0.plusDays((cycle * 28 + 8 + it).toLong()), moods = setOf(Mood.IRRITABLE)) }
            }
        }
        return history(28, 28, 28, 28) + moods
    }

    @Test
    fun `mal-etre avant les regles sur trois des quatre derniers cycles`() {
        val today = D0.plusDays(120)
        assertTrue(AlertKind.CYCLIC_DISTRESS in alertsWithLogs(distressLogs(setOf(0, 1, 3)), today))
        assertTrue(AlertKind.CYCLIC_DISTRESS in alertsWithLogs(distressLogs(setOf(0, 1, 2, 3)), today))
    }

    @Test
    fun `pas d alerte de mal-etre avec seulement deux cycles ou une humeur presente tout le mois`() {
        val today = D0.plusDays(120)
        assertFalse(AlertKind.CYCLIC_DISTRESS in alertsWithLogs(distressLogs(setOf(0, 2)), today))
        assertFalse(AlertKind.CYCLIC_DISTRESS in alertsWithLogs(distressLogs(setOf(0, 1, 2, 3), outsideMood = true), today))
        assertFalse(AlertKind.CYCLIC_DISTRESS in alertsWithLogs(history(28, 28, 28, 28), today))
    }

    @Test
    fun `les humeurs positives ou neutres ne declenchent pas l alerte de mal-etre`() {
        val calm = (0 until 4).flatMap { cycle ->
            (0 until 5).map { DayLog(D0.plusDays((cycle * 28 + 20 + it).toLong()), moods = setOf(Mood.CALM, Mood.STRESSED)) }
        }
        assertFalse(AlertKind.CYCLIC_DISTRESS in alertsWithLogs(history(28, 28, 28, 28) + calm, D0.plusDays(120)))
    }

    @Test
    fun `l alerte de mal-etre ne nomme aucune maladie dans son titre et invite a consulter`() {
        val title = AlertKind.CYCLIC_DISTRESS.title
        assertFalse(title.contains("TDPM") || title.contains("PMDD"))
        assertEquals("consulter", AlertKind.CYCLIC_DISTRESS.articleId)
    }

    @Test
    fun `traces repetees entre les regles`() {
        val logs = history(28, 28) + DayLog(D0.plusDays(14), flow = Flow.SPOTTING) + DayLog(D0.plusDays(42), flow = Flow.SPOTTING)
        assertTrue(AlertKind.SPOTTING in alerts(logs, D0.plusDays(60)))
    }

    @Test
    fun `alerte sopk si cycles irreguliers et acne recurrente chez l adulte`() {
        val logs = history(24, 36, 26, 37) +
            DayLog(D0.plusDays(10), symptoms = setOf(Symptom.ACNE)) +
            DayLog(D0.plusDays(40), symptoms = setOf(Symptom.ACNE)) +
            DayLog(D0.plusDays(70), symptoms = setOf(Symptom.ACNE))
        val state = known(CycleAnalyzer.analyze(logs, null, D0.plusDays(130)))
        assertTrue(AlertKind.PCOS_SIGNS in CycleAlerts.evaluate(state, AgeGroup.ADULT, logs))
        assertFalse(AlertKind.PCOS_SIGNS in CycleAlerts.evaluate(state, AgeGroup.UNDER_18, logs))
    }

    @Test
    fun `pas d alerte sopk si l acne est notee sur trois jours dans un seul cycle`() {
        val logs = history(24, 36, 26, 37) +
            DayLog(D0.plusDays(10), symptoms = setOf(Symptom.ACNE)) +
            DayLog(D0.plusDays(11), symptoms = setOf(Symptom.ACNE)) +
            DayLog(D0.plusDays(12), symptoms = setOf(Symptom.ACNE))
        val state = known(CycleAnalyzer.analyze(logs, null, D0.plusDays(130)))
        assertTrue(AlertKind.IRREGULAR in CycleAlerts.evaluate(state, AgeGroup.ADULT, logs))
        assertFalse(AlertKind.PCOS_SIGNS in CycleAlerts.evaluate(state, AgeGroup.ADULT, logs))
    }

    @Test
    fun `alerte de saignement en grossesse si un saignement est note dans les 14 derniers jours`() {
        val today = D0.plusDays(100)
        val lmp = D0.plusDays(60)
        val recent = listOf(DayLog(today.plusDays(-13), flow = Flow.SPOTTING))
        assertEquals(listOf(AlertKind.PREGNANCY_BLEEDING), CycleAlerts.evaluatePregnancy(lmp, recent, today))
        val today2 = listOf(DayLog(today, flow = Flow.LIGHT))
        assertEquals(listOf(AlertKind.PREGNANCY_BLEEDING), CycleAlerts.evaluatePregnancy(lmp, today2, today))
    }

    @Test
    fun `pas d alerte de saignement en grossesse pour un saignement ancien avant la DDR ou futur`() {
        val today = D0.plusDays(100)
        val lmp = D0.plusDays(60)
        val old = listOf(DayLog(today.plusDays(-14), flow = Flow.MEDIUM))
        assertEquals(emptyList(), CycleAlerts.evaluatePregnancy(lmp, old, today))
        val beforeLmp = listOf(DayLog(lmp.plusDays(-1), flow = Flow.MEDIUM))
        assertEquals(emptyList(), CycleAlerts.evaluatePregnancy(lmp, beforeLmp, today))
        val future = listOf(DayLog(today.plusDays(1), flow = Flow.MEDIUM))
        assertEquals(emptyList(), CycleAlerts.evaluatePregnancy(lmp, future, today))
        assertEquals(emptyList(), CycleAlerts.evaluatePregnancy(lmp, listOf(DayLog(today, note = "rien")), today))
    }
}

class PhasePatternsTest {

    @Test
    fun `un symptome present deux cycles de suite est retenu`() {
        val logs = history(28, 28, 28).toMutableList()
        // Seins sensibles en fin de cycle, deux cycles sur trois.
        logs += DayLog(D0.plusDays(25), symptoms = setOf(Symptom.BREAST_TENDERNESS), moods = setOf(Mood.IRRITABLE))
        logs += DayLog(D0.plusDays(53), symptoms = setOf(Symptom.BREAST_TENDERNESS))
        val state = known(CycleAnalyzer.analyze(logs, null, D0.plusDays(90)))
        val pattern = PhasePatterns.compute(logs, state, Phase.LUTEAL)
        assertEquals(listOf(Symptom.BREAST_TENDERNESS to 2), pattern.symptoms)
        // Une humeur notée une seule fois ne fait pas une tendance.
        assertTrue(pattern.moods.isEmpty())
    }
}

class ReminderPlannerTest {

    private val logs = history(28, 28, 28)
    private val start: LocalDate = D0.plusDays(84)

    @Test
    fun `rappel deux jours avant la date estimee`() {
        val state = CycleAnalyzer.analyze(logs, null, start.plusDays(10))
        val at = ReminderPlanner.nextPeriodReminder(state, ReminderSettings(), LocalDateTime.of(start.plusDays(10), LocalTime.of(12, 0)))
        assertEquals(LocalDateTime.of(start.plusDays(26), ReminderPlanner.PERIOD_REMINDER_TIME), at)
    }

    @Test
    fun `aucune annonce des regles quand les previsions sont en pause`() {
        // Contraception en continu, grossesse ou post-partum : aucune règle attendue, même avec un historique régulier.
        val now = LocalDateTime.of(start.plusDays(10), LocalTime.of(12, 0))
        val state = CycleAnalyzer.analyze(logs, null, now.date)
        assertNull(ReminderPlanner.nextPeriodReminder(state, ReminderSettings(), now, predictionsPaused = true))
        assertNull(ReminderPlanner.periodToAnnounce(state, predictionsPaused = true))
        assertFalse(ReminderPlanner.shouldAnnouncePeriod(state, predictionsPaused = true))
    }

    @Test
    fun `annonce des regles hors pause et jamais pendant les regles`() {
        val before = CycleAnalyzer.analyze(logs, null, start.plusDays(10))
        assertEquals(known(before).next, ReminderPlanner.periodToAnnounce(before, predictionsPaused = false))
        assertTrue(ReminderPlanner.shouldAnnouncePeriod(before, predictionsPaused = false))
        val during = CycleAnalyzer.analyze(logs, null, start.plusDays(1))
        assertFalse(ReminderPlanner.shouldAnnouncePeriod(during, predictionsPaused = false))
        assertFalse(ReminderPlanner.shouldAnnouncePeriod(CycleState.Unknown, predictionsPaused = false))
    }

    @Test
    fun `pas de rappel de saisie si la journee est remplie`() {
        val state = CycleAnalyzer.analyze(logs, null, start.plusDays(1))
        assertTrue(ReminderPlanner.shouldRemindToLog(state, ReminderSettings(), start.plusDays(1), alreadyLogged = false))
        assertFalse(ReminderPlanner.shouldRemindToLog(state, ReminderSettings(), start.plusDays(1), alreadyLogged = true))
    }

    @Test
    fun `rappel de saisie autour des regles seulement par defaut`() {
        val state = CycleAnalyzer.analyze(logs, null, start.plusDays(12))
        assertFalse(ReminderPlanner.shouldRemindToLog(state, ReminderSettings(), start.plusDays(12), alreadyLogged = false))
    }

    @Test
    fun `rappel quotidien de contraception ou traitement`() {
        val settings = ReminderSettings(medicationReminder = true, medicationReminderTime = LocalTime.of(9, 0))
        val at = ReminderPlanner.nextMedicationReminder(settings, LocalDateTime.of(start, LocalTime.of(8, 0)))
        assertEquals(LocalDateTime.of(start, LocalTime.of(9, 0)), at)
        assertTrue(ReminderPlanner.shouldRemindMedication(settings, alreadyTaken = false))
        assertFalse(ReminderPlanner.shouldRemindMedication(settings, alreadyTaken = true))
    }

    @Test
    fun `encodage et decodage du partage partenaire par QR Code ou SMS`() {
        val snapshot = PartnerSnapshot(
            partnerName = "Camille",
            sharedAt = start,
            periods = listOf(
                PartnerPeriod(D0, 5),
                PartnerPeriod(D0.plusDays(28), 5),
                PartnerPeriod(D0.plusDays(56), 5),
                PartnerPeriod(start, 5),
            ),
            usualCycleLength = 28,
            showFertility = true,
        )
        val encoded = snapshot.encode()
        assertTrue(encoded.startsWith("LUNA1:"))
        val decodedDirect = assertNotNull(PartnerSnapshot.decode(encoded))
        assertEquals(snapshot, decodedDirect)

        val sms = "Voici mon suivi Lunaison : $encoded à coller dans l'application."
        val decodedFromSms = assertNotNull(PartnerSnapshot.decode(sms))
        assertEquals(snapshot, decodedFromSms)

        val partnerState = known(CycleAnalyzer.analyze(decodedFromSms.toDayLogs(), decodedFromSms.toBaseline(), start.plusDays(10)))
        assertEquals(11, partnerState.dayOfCycle)
        assertEquals(start.plusDays(28), partnerState.next.start)

        // Mise à jour par QR Code au cycle suivant : même si le QR contient les derniers cycles déjà connus + le nouveau,
        // mergeWith dédoublonne proprement sans créer de doublon.
        val nextStart = start.plusDays(29)
        val updateQr = PartnerSnapshot(
            partnerName = "Camille",
            sharedAt = nextStart,
            periods = snapshot.periods + PartnerPeriod(nextStart, 5),
            usualCycleLength = 28,
            showFertility = true,
        ).encode()
        val merged = snapshot.mergeWith(assertNotNull(PartnerSnapshot.decode(updateQr)))
        assertEquals(5, merged.periods.size)
        assertEquals(nextStart, merged.periods.last().start)
    }

    @Test
    fun `la fenetre de calendrier est estimee sur un historique regulier`() {
        val lastStart = D0.plusDays(28L * 4)
        val state = known(CycleAnalyzer.analyze(history(28, 28, 28, 28), null, lastStart.plusDays(15)))
        // Règles prévues à J+28 à ± 2 jours : ovulation probable de J+13 à J+17, fenêtre de J+8 à J+18.
        assertEquals(lastStart.plusDays(13)..lastStart.plusDays(17), state.ovulationRange)
        assertEquals(lastStart.plusDays(8)..lastStart.plusDays(18), state.fertileWindow)
        assertTrue(state.inFertileWindow)
        assertEquals(FertilityStatus.IRREGULAR_CYCLES, state.fertilityStatus(irregularCycles = true))
    }

    @Test
    fun `la plage d ovulation suit la marge des prochaines regles`() {
        val lastStart = D0.plusDays(28L * 4)
        val state = known(CycleAnalyzer.analyze(history(28, 28, 28, 28), null, lastStart.plusDays(5)))
        val luteal = state.lutealDays.toLong()
        assertEquals(state.next.earliest.minusDays(luteal)..state.next.latest.minusDays(luteal), state.ovulationRange)
        // Le jour central reste celui des phases et de l'anneau.
        assertTrue(state.ovulationDate in state.ovulationRange)
        val window = assertNotNull(state.fertileWindow)
        assertEquals(state.ovulationRange.start.minusDays(5), window.start)
        assertEquals(state.ovulationRange.endInclusive.plusDays(1), window.endInclusive)
    }

    @Test
    fun `la fenetre reste indeterminee avec un historique variable`() {
        val state = known(CycleAnalyzer.analyze(history(28, 40, 28), null, D0.plusDays(28 + 40 + 28 + 12)))
        assertEquals(FertilityStatus.IRREGULAR_CYCLES, state.fertilityStatus)
        assertNull(state.fertileWindow)
        assertFalse(state.inFertileWindow)
    }
}

/** Relevés de température du cycle commençant à [cycleStart] : six bas qui finissent le jour [ovulationOffset], puis trois hauts. */
private fun temperatures(cycleStart: LocalDate, ovulationOffset: Int): List<DayLog> {
    val lows = listOf(36.4f, 36.5f, 36.4f, 36.5f, 36.4f, 36.5f)
    val highs = listOf(36.7f, 36.8f, 36.8f)
    return (lows + highs).mapIndexed { i, value ->
        DayLog(cycleStart.plusDays((ovulationOffset - 5 + i).toLong()), basalTemperature = value)
    }
}

class TemperatureAnalysisTest {

    private val start = D0.plusDays(84)

    @Test
    fun `une montee dans le cycle en cours ancre les prochaines regles sur l ovulation`() {
        val logs = history(28, 28, 28) + temperatures(start, 14)
        val state = known(CycleAnalyzer.analyze(logs, null, start.plusDays(17)))
        assertEquals(start.plusDays(14), state.observedOvulation)
        assertEquals(start.plusDays(14), state.ovulationDate)
        // Aucune phase lutéale mesurée dans les cycles passés : 13 jours par défaut.
        assertEquals(CycleConfig.LUTEAL_DAYS, state.lutealDays)
        assertEquals(start.plusDays(14 + CycleConfig.LUTEAL_DAYS), state.next.start)
        assertEquals(CycleConfig.MIN_SPREAD, state.stats.spread)
        assertTrue(state.stats.temperatureAnchored)
        assertEquals(FertilityStatus.THERMAL_SHIFT_DETECTED, state.fertilityStatus)
        assertNull(state.fertileWindow)
        assertFalse(state.inFertileWindow)
        assertEquals(Phase.LUTEAL, state.phase)
    }

    @Test
    fun `la phase luteale personnelle deplace la date des prochaines regles`() {
        val logs = history(28, 28, 28) + temperatures(D0, 15) + temperatures(D0.plusDays(28), 17) + temperatures(start, 14)
        val state = known(CycleAnalyzer.analyze(logs, null, start.plusDays(17)))
        assertEquals(12, state.lutealDays)
        assertEquals(2, state.lutealCyclesObserved)
        assertEquals(start.plusDays(14 + 12), state.next.start)
    }

    @Test
    fun `l ancrage thermique resserre uniquement la plage des prochaines regles`() {
        val history = history(26, 34, 24)
        val today = start.plusDays(20)
        val plain = known(CycleAnalyzer.analyze(history, null, today))
        val anchored = known(CycleAnalyzer.analyze(history + temperatures(start, 17), null, today))

        assertTrue(anchored.stats.temperatureAnchored)
        assertTrue(anchored.next.uncertaintyDays < plain.next.uncertaintyDays)
        assertEquals(anchored.next, anchored.upcoming(2).first())
        assertEquals(plain.upcoming(2)[1].uncertaintyDays, anchored.upcoming(2)[1].uncertaintyDays)
        assertEquals(anchored.next.start.plusDays(plain.stats.cycleLength.toLong()), anchored.upcoming(2)[1].start)
    }

    @Test
    fun `le rejeu journalier ignore les saisies futures les traces et les temperatures perturbees`() {
        val past = history(28, 28, 28)
        val current = temperatures(start, 14)
        val spotted = start.plusDays(10)
        val logs = past + current.map { if (it.date == spotted) it.copy(flow = Flow.SPOTTING) else it } + period(84 + 28)

        val beforeThirdHigh = known(CycleAnalyzer.analyze(logs, null, start.plusDays(16)))
        val atThirdHigh = known(CycleAnalyzer.analyze(logs, null, start.plusDays(17)))
        val disturbed = logs.map {
            if (it.date == start.plusDays(17)) it.copy(tags = setOf(DayTag.ILLNESS)) else it
        }
        val withDisturbance = known(CycleAnalyzer.analyze(disturbed, null, start.plusDays(17)))

        assertEquals(start, atThirdHigh.lastStart)
        assertEquals(listOf(spotted), atThirdHigh.spotting)
        assertFalse(beforeThirdHigh.stats.temperatureAnchored)
        assertTrue(atThirdHigh.stats.temperatureAnchored)
        assertFalse(withDisturbance.stats.temperatureAnchored)
    }

    @Test
    fun `une montee thermique avec seulement deux cycles complets annonce le decalage thermique`() {
        val logs = history(28, 28) + temperatures(start, 14)
        val state = known(CycleAnalyzer.analyze(logs, null, start.plusDays(17)))
        assertEquals(2, state.stats.completedCycles)
        assertEquals(start.plusDays(14), state.observedOvulation)
        assertEquals(FertilityStatus.THERMAL_SHIFT_DETECTED, state.fertilityStatus)
        assertNull(state.fertileWindow)
        assertFalse(state.inFertileWindow)
    }

    @Test
    fun `des cycles recents variables masquent le statut thermique et la fenetre fertile`() {
        val logs = history(26, 34, 24) + temperatures(start, 14)
        val state = known(CycleAnalyzer.analyze(logs, null, start.plusDays(20)))
        assertTrue(state.stats.temperatureAnchored)
        assertEquals(start.plusDays(14), state.observedOvulation)
        assertEquals(FertilityStatus.IRREGULAR_CYCLES, state.fertilityStatus)
        assertNull(state.fertileWindow)
        assertFalse(state.inFertileWindow)
    }

    @Test
    fun `deux cycles complets sans temperature - la fenetre fertile demande plus de cycles`() {
        val state = known(CycleAnalyzer.analyze(history(28, 28), null, D0.plusDays(56 + 10)))
        assertEquals(2, state.stats.completedCycles)
        assertEquals(FertilityStatus.NEEDS_MORE_CYCLES, state.fertilityStatus)
        assertNull(state.fertileWindow)
        assertFalse(state.inFertileWindow)
    }

    @Test
    fun `en retard la fenetre fertile est masquee pour cette raison`() {
        val state = known(CycleAnalyzer.analyze(history(28, 28, 28), null, start.plusDays(33)))
        assertEquals(FertilityStatus.LATE, state.fertilityStatus)
        assertNull(state.fertileWindow)
        assertFalse(state.inFertileWindow)
    }

    @Test
    fun `sans aucune temperature le resultat est celui d avant`() {
        val state = known(CycleAnalyzer.analyze(history(28, 28, 28), null, start.plusDays(15)))
        assertEquals(start.plusDays(28), state.next.start)
        assertEquals(start.plusDays(15), state.ovulationDate)
        assertEquals(CycleConfig.LUTEAL_DAYS, state.lutealDays)
        assertEquals(0, state.lutealCyclesObserved)
        assertEquals(null, state.observedOvulation)
        assertFalse(state.stats.temperatureAnchored)
        assertEquals(FertilityStatus.AVAILABLE, state.fertilityStatus)
        assertTrue(state.inFertileWindow)
    }

    @Test
    fun `des temperatures sans montee ne changent pas la prevision`() {
        val flat = (9..17).map { DayLog(start.plusDays(it.toLong()), basalTemperature = 36.5f) }
        val state = known(CycleAnalyzer.analyze(history(28, 28, 28) + flat, null, start.plusDays(17)))
        assertEquals(start.plusDays(28), state.next.start)
        assertFalse(state.stats.temperatureAnchored)
    }
}

class AdaptivePredictionIntegrationTest {

    @Test
    fun `un cycle atypique isole ne decale presque pas la prevision`() {
        val logs = history(28, 29, 27, 45, 28, 28)
        val lastStart = D0.plusDays(28 + 29 + 27 + 45 + 28 + 28)
        val state = known(CycleAnalyzer.analyze(logs, null, lastStart.plusDays(10)))
        assertEquals(6, state.stats.completedCycles)
        assertEquals(Confidence.GOOD, state.stats.confidence)
        assertTrue(state.stats.cycleLength in 28..29, "longueur ${state.stats.cycleLength}")
        assertTrue(state.stats.spread <= 5, "marge ${state.stats.spread}")
    }

    @Test
    fun `l ancrage par la temperature donne ovulation plus luteale avec la marge minimale`() {
        val logs = history(26, 31, 28) + temperatures(D0.plusDays(85), 14)
        val start = D0.plusDays(85)
        val state = known(CycleAnalyzer.analyze(logs, null, start.plusDays(17)))
        assertTrue(state.stats.temperatureAnchored)
        assertEquals(start.plusDays(14).plusDays(state.lutealDays.toLong()), state.next.start)
        assertEquals(CycleConfig.MIN_SPREAD, state.next.uncertaintyDays)
        assertEquals(CycleConfig.MIN_SPREAD, state.stats.spread)
    }

    @Test
    fun `alertes ignorent les cycles et traces anterieurs a une coupure non plausible`() {
        // 3 cycles de 28j avec humeur negative, acne et spotting, suivis d'une coupure de 120j, puis 1 cycle de 28j propre
        val oldStarts = listOf(D0, D0.plusDays(28), D0.plusDays(56))
        val oldLogs = oldStarts.flatMap { start ->
            (0..3).map { d -> DayLog(start.plusDays(d.toLong()), flow = Flow.MEDIUM) } +
                listOf(
                    DayLog(start.plusDays(12), flow = Flow.SPOTTING),
                    DayLog(start.plusDays(15), symptoms = setOf(Symptom.ACNE)),
                    DayLog(start.plusDays(22), moods = setOf(Mood.ANXIOUS)),
                    DayLog(start.plusDays(23), moods = setOf(Mood.IRRITABLE)),
                )
        }
        val afterGapStart = D0.plusDays(56 + 120)
        val recentLogs = listOf(afterGapStart, afterGapStart.plusDays(28)).flatMap { start ->
            (0..3).map { d -> DayLog(start.plusDays(d.toLong()), flow = Flow.MEDIUM) }
        }
        val logs = oldLogs + recentLogs
        val today = afterGapStart.plusDays(35)
        val state = known(CycleAnalyzer.analyze(logs, null, today))
        val alerts = CycleAlerts.evaluate(state, AgeGroup.ADULT, logs)

        assertFalse(CycleAlerts.hasCyclicDistress(state, logs))
        assertFalse(CycleAlerts.hasRecurringAcne(state, logs))
        assertFalse(AlertKind.SPOTTING in alerts)
    }
}
