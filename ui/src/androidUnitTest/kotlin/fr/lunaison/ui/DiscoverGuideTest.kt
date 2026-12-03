package fr.lunaison.ui

import fr.lunaison.core.cycle.Phase
import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.Situation
import fr.lunaison.core.model.minusDays
import fr.lunaison.core.model.of
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class DiscoverGuideTest {

    private val today = LocalDate.of(2026, 11, 15)

    @Test
    fun contextualPickPrioritizesActiveSignal() {
        val pick = pickDiscoverGuide(
            today = today,
            recentStrongPain = true,
            irregularCyclesMode = true,
            todayPain = Pain.MODERATE,
            knownPhase = Phase.LUTEAL,
            articleLastShown = emptyMap(),
        )
        assertEquals("endometriose", pick.id)
        assertTrue(pick.isContextual)
    }

    @Test
    fun sameDayShownStaysStable() {
        val pick = pickDiscoverGuide(
            today = today,
            recentStrongPain = false,
            irregularCyclesMode = false,
            todayPain = Pain.NONE,
            knownPhase = Phase.LUTEAL,
            articleLastShown = mapOf("spm" to today),
        )
        assertEquals("spm", pick.id)
        assertTrue(pick.isContextual)
    }

    @Test
    fun recentlyShownContextualFicheIsSkippedDuringCooldown() {
        val pick = pickDiscoverGuide(
            today = today,
            recentStrongPain = false,
            irregularCyclesMode = false,
            todayPain = Pain.NONE,
            knownPhase = Phase.LUTEAL,
            articleLastShown = mapOf("spm" to today.minusDays(2)),
        )
        assertNotEquals("spm", pick.id)
        assertFalse(pick.isContextual)
    }

    @Test
    fun contextualFicheReturnsOnceCooldownExpires() {
        val lastShown = today.minusDays(7)
        val pick = pickDiscoverGuide(
            today = today,
            recentStrongPain = false,
            irregularCyclesMode = true,
            todayPain = Pain.NONE,
            knownPhase = null,
            articleLastShown = mapOf("perimenopause" to lastShown),
        )
        assertEquals("perimenopause", pick.id)
        assertTrue(pick.isContextual)
    }

    @Test
    fun allRecentlyShownFallsBackToOldest() {
        val history = mapOf(
            "cycle" to today.minusDays(1),
            "protections" to today.minusDays(2),
            "douleurs" to today.minusDays(3),
            "spm" to today.minusDays(4),
            "symptothermie" to today.minusDays(4),
            "transitions" to today.minusDays(5),
            "alimentation" to today.minusDays(6),
            "entourage" to today.minusDays(5),
        )
        val pick = pickDiscoverGuide(
            today = today,
            recentStrongPain = false,
            irregularCyclesMode = false,
            todayPain = Pain.NONE,
            knownPhase = null,
            articleLastShown = history,
        )
        assertEquals("alimentation", pick.id)
    }

    private fun pickFor(situation: Situation, ageGroup: AgeGroup = AgeGroup.ADULT, recentStrongPain: Boolean = false, shown: Map<String, LocalDate> = emptyMap()) =
        pickDiscoverGuide(
            today = today,
            recentStrongPain = recentStrongPain,
            irregularCyclesMode = false,
            todayPain = Pain.NONE,
            knownPhase = Phase.LUTEAL,
            articleLastShown = shown,
            situation = situation,
            ageGroup = ageGroup,
        )

    @Test
    fun theGuideFollowsTheSituation() {
        assertEquals("perimenopause", pickFor(Situation.IRREGULAR).id)
        assertEquals("contraception", pickFor(Situation.CONTINUOUS_CONTRACEPTION).id)
        assertEquals("transitions", pickFor(Situation.POSTPARTUM).id)
        assertTrue(pickFor(Situation.IRREGULAR).isContextual)
    }

    @Test
    fun underEighteenGetsTheFirstYearsGuide() {
        assertEquals("transitions", pickFor(Situation.USUAL, AgeGroup.UNDER_18).id)
        assertEquals("transitions", pickFor(Situation.UNSPECIFIED, AgeGroup.UNDER_18).id)
        // Pour une ado aux cycles irréguliers : les premières années, pas la périménopause.
        assertEquals("transitions", pickFor(Situation.IRREGULAR, AgeGroup.UNDER_18).id)
    }

    @Test
    fun usualAdultsAndPregnancyKeepTheUsualPick() {
        // Cycle habituel et grossesse : aucune fiche de situation, le signal du moment (phase lutéale) reste prioritaire.
        assertEquals("spm", pickFor(Situation.USUAL).id)
        assertEquals("spm", pickFor(Situation.UNSPECIFIED).id)
        assertEquals("spm", pickFor(Situation.PREGNANT).id)
        assertEquals(null, situationGuideId(Situation.PREGNANT, AgeGroup.ADULT))
    }

    @Test
    fun strongRepeatedPainStillComesFirstAndTheCooldownApplies() {
        assertEquals("endometriose", pickFor(Situation.CONTINUOUS_CONTRACEPTION, recentStrongPain = true).id)
        val shown = mapOf("contraception" to today.minusDays(2))
        assertNotEquals("contraception", pickFor(Situation.CONTINUOUS_CONTRACEPTION, shown = shown).id)
    }
}
