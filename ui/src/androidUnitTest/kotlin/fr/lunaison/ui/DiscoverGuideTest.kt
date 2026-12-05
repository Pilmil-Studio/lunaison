package fr.lunaison.ui

import fr.lunaison.core.cycle.Phase
import fr.lunaison.core.data.AppSettings
import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.Baseline
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.Situation
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.of
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DiscoverGuideTest {
    private val today = LocalDate.of(2026, 11, 15)
    private val adult = AppSettings(baseline = Baseline(AgeGroup.ADULT))

    @Test
    fun repeatedPainTakesPriority() {
        val settings = adult.copy(situation = Situation.IRREGULAR)
        assertEquals("endometriose", pick(settings, recentStrongPain = true, todayPain = Pain.MODERATE))
    }

    @Test
    fun sameDaySuggestionStaysStableAndIsNeverReplaced() {
        val settings = adult.copy(suggestionLastShown = mapOf("spm" to today, "cycle" to today.minusDays(2)))
        assertEquals("spm", pick(settings, recentStrongPain = true))
        assertNull(pick(settings, phase = Phase.MENSTRUAL))
    }

    @Test
    fun aThirdSuggestionWaitsUntilTheFirstLeavesTheRollingWeek() {
        val first = today.minusDays(6)
        val second = today.minusDays(2)
        val settings = adult.copy(suggestionLastShown = mapOf("cycle" to first, "protections" to second))
        assertNull(pick(settings))
        assertEquals("spm", pick(settings.copy(suggestionLastShown = mapOf("cycle" to today.minusDays(7), "protections" to second))))
    }

    @Test
    fun theSameTitleCanOnlyReturnAfterFourWeeks() {
        val settings = adult.copy(suggestionLastShown = mapOf("spm" to today.minusDays(27)))
        assertNull(pick(settings))
        assertEquals("spm", pick(settings.copy(suggestionLastShown = mapOf("spm" to today.minusDays(28)))))
    }

    @Test
    fun voluntaryReadingDoesNotUseTheWeeklyAllowance() {
        val settings = adult.copy(articleLastShown = mapOf("cycle" to today, "protections" to today.minusDays(1)))
        assertEquals("spm", pick(settings))
        assertNull(pick(settings, phase = Phase.MENSTRUAL))
    }

    @Test
    fun theCardIsAbsentWhenDisabledOrNoGuideMatches() {
        val settings = adult.copy(showReadingSuggestions = false, suggestionLastShown = mapOf("spm" to today))
        assertNull(pick(settings))
        assertNull(pick(phase = null))
    }

    @Test
    fun theGuideFollowsTheSituation() {
        assertEquals("consulter", pick(adult.copy(situation = Situation.IRREGULAR), phase = null))
        assertEquals("consulter", pick(adult.copy(irregularCyclesMode = true), phase = null))
        assertEquals("contraception", pick(adult.copy(situation = Situation.CONTINUOUS_CONTRACEPTION), phase = null))
        assertEquals("transitions", pick(adult.copy(situation = Situation.POSTPARTUM), phase = null))
        assertNull(pick(adult.copy(situation = Situation.PREGNANT), phase = null))
    }

    @Test
    fun underEighteenGetsTheFirstYearsGuide() {
        val teenager = adult.copy(baseline = Baseline(AgeGroup.UNDER_18))
        assertEquals("transitions", pick(teenager, phase = null))
        assertEquals("transitions", pick(teenager.copy(situation = Situation.IRREGULAR), phase = null))
    }

    private fun pick(
        settings: AppSettings = adult,
        phase: Phase? = Phase.LUTEAL,
        recentStrongPain: Boolean = false,
        todayPain: Pain? = null,
    ): String? = pickDiscoverGuide(today, settings, recentStrongPain, todayPain, phase)
}
