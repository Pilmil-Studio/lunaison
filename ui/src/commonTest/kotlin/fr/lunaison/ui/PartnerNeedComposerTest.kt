package fr.lunaison.ui

import fr.lunaison.core.content.PartnerNeed
import fr.lunaison.core.content.ShareMessages
import fr.lunaison.core.cycle.Phase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PartnerNeedComposerTest {

    @Test
    fun `message vide sans besoin selectionne`() {
        assertEquals("", ShareMessages.composeNeedsMessage(emptySet()))
    }

    @Test
    fun `message ne contient aucune donnee medicale imposee ni tiret cadratin`() {
        val forbidden = listOf("ovulation", "grossesse", "pregnancy", "fertilité", "fertility", "\u2014")
        val composed = ShareMessages.composeNeedsMessage(
            setOf(PartnerNeed.QUIET_REST, PartnerNeed.WARMTH),
            noUnsolicitedAdvice = true,
        )
        assertTrue(composed.isNotBlank())
        forbidden.forEach { word ->
            assertFalse(word in composed.lowercase(), "Mot interdit '$word' : $composed")
        }
        Phase.entries.forEach { phase ->
            val guide = ShareMessages.partnerGuide(phase)
            assertTrue(guide.avoidTips.size >= 2, "avoidTips incomplets pour $phase")
            assertTrue(guide.avoidTips.none { '\u2014' in it }, "Tiret cadratin dans avoidTips $phase")
        }
    }

    @Test
    fun `ecoute simple ne duplique pas la mention sans conseils`() {
        val withListen = ShareMessages.composeNeedsMessage(
            setOf(PartnerNeed.LISTEN_NO_FIX),
            noUnsolicitedAdvice = true,
        )
        val withoutExtra = ShareMessages.composeNeedsMessage(
            setOf(PartnerNeed.LISTEN_NO_FIX),
            noUnsolicitedAdvice = false,
        )
        assertEquals(withoutExtra, withListen)
    }
}
