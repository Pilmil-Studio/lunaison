package fr.lunaison.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SituationTest {

    @Test
    fun chaque_situation_pilote_les_drapeaux_existants() {
        assertEquals(SituationFlags(pregnancyMode = false, pausePredictions = false, irregularCyclesMode = false), Situation.USUAL.toFlags())
        assertEquals(SituationFlags(pregnancyMode = false, pausePredictions = false, irregularCyclesMode = true), Situation.IRREGULAR.toFlags())
        assertEquals(SituationFlags(pregnancyMode = false, pausePredictions = true, irregularCyclesMode = false), Situation.CONTINUOUS_CONTRACEPTION.toFlags())
        assertEquals(SituationFlags(pregnancyMode = true, pausePredictions = true, irregularCyclesMode = false), Situation.PREGNANT.toFlags())
        assertEquals(SituationFlags(pregnancyMode = false, pausePredictions = true, irregularCyclesMode = false), Situation.POSTPARTUM.toFlags())
    }

    @Test
    fun je_prefere_ne_pas_dire_se_comporte_comme_cycle_habituel() {
        assertEquals(Situation.USUAL.toFlags(), Situation.UNSPECIFIED.toFlags())
        assertFalse(Situation.UNSPECIFIED.pausesPredictions)
    }

    @Test
    fun seules_les_quatre_situations_sans_regles_attendues_mettent_les_previsions_en_pause() {
        val paused = Situation.entries.filter { it.pausesPredictions }
        assertEquals(listOf(Situation.CONTINUOUS_CONTRACEPTION, Situation.PREGNANT, Situation.POSTPARTUM, Situation.JOURNAL_ONLY), paused)
    }

    @Test
    fun la_deduction_depuis_les_drapeaux_suit_grossesse_puis_pause_puis_irregulier_puis_habituel() {
        assertEquals(Situation.USUAL, Situation.infer(false, false, false, false))
        assertEquals(Situation.IRREGULAR, Situation.infer(false, false, true, false))
        assertEquals(Situation.CONTINUOUS_CONTRACEPTION, Situation.infer(false, true, false, false))
        // La pause l'emporte sur le mode irrégulier.
        assertEquals(Situation.CONTINUOUS_CONTRACEPTION, Situation.infer(false, true, true, false))
        assertEquals(Situation.PREGNANT, Situation.infer(true, true, false, false))
        // La grossesse l'emporte sur tout le reste.
        assertEquals(Situation.PREGNANT, Situation.infer(true, true, true, true))
    }

    @Test
    fun une_pause_avec_une_date_de_fin_de_grossesse_est_un_post_partum() {
        assertEquals(Situation.POSTPARTUM, Situation.infer(false, true, false, true))
        assertEquals(Situation.POSTPARTUM, Situation.infer(false, true, true, true))
        // Sans pause, une date gardée par erreur ne change rien.
        assertEquals(Situation.USUAL, Situation.infer(false, false, false, true))
    }

    @Test
    fun deduire_puis_deriver_redonne_les_memes_drapeaux() {
        listOf(Situation.USUAL, Situation.IRREGULAR, Situation.CONTINUOUS_CONTRACEPTION, Situation.PREGNANT, Situation.POSTPARTUM).forEach { situation ->
            val flags = situation.toFlags()
            val back = Situation.infer(flags.pregnancyMode, flags.pausePredictions, flags.irregularCyclesMode, hasPostpartumDate = situation == Situation.POSTPARTUM)
            assertEquals(situation, back, situation.name)
        }
    }

    @Test
    fun lecture_d_un_identifiant_enregistre() {
        Situation.entries.forEach { assertEquals(it, Situation.fromName(it.name)) }
        assertNull(Situation.fromName(null))
        assertNull(Situation.fromName("INCONNUE"))
        assertTrue(Situation.entries.size == 7)
    }
}
