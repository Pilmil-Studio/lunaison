package fr.lunaison.ui

import fr.lunaison.core.cycle.CycleConfig
import kotlin.test.Test
import kotlin.test.assertTrue

class SymptothermalBoundsTest {

    @Test
    fun `les bornes restent ordonnees avec ecart minimal sur cycle normal fievre et valeurs limites`() {
        val cases = listOf(
            listOf(36.3f, 36.7f),
            listOf(38.2f),
            listOf(37.95f),
            listOf(34.5f),
            listOf(Float.NaN),
            emptyList(),
        )
        for (values in cases) {
            val (minT, maxT) = symptothermalTempBounds(values)
            assertTrue(minT.isFinite() && maxT.isFinite(), "Bornes non finies pour $values : $minT..$maxT")
            assertTrue(minT >= CycleConfig.TEMP_MIN, "minT sous TEMP_MIN pour $values : $minT")
            assertTrue(maxT <= CycleConfig.TEMP_MAX, "maxT au-dessus de TEMP_MAX pour $values : $maxT")
            assertTrue(maxT - minT >= 0.59f, "Écart insuffisant pour $values : $minT..$maxT")
        }
    }
}
