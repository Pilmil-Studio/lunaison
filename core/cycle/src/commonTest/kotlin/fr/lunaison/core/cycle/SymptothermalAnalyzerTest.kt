package fr.lunaison.core.cycle

import fr.lunaison.core.model.CervicalMucus
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.DayTag
import fr.lunaison.core.model.MucusFeeling
import fr.lunaison.core.model.plusDays
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SymptothermalAnalyzerTest {

    @Test
    fun `combinaison de glaire retient le critere le plus fertile et preserve inhabituel`() {
        assertEquals(MucusQuality.PEAK, SymptothermalAnalyzer.combineMucus(CervicalMucus.CREAMY, MucusFeeling.SLIPPERY))
        assertEquals(MucusQuality.PEAK, SymptothermalAnalyzer.combineMucus(CervicalMucus.EGG_WHITE, MucusFeeling.DRY))
        assertEquals(MucusQuality.HIGH, SymptothermalAnalyzer.combineMucus(CervicalMucus.STICKY, MucusFeeling.MOIST))
        assertEquals(MucusQuality.NONE_OR_DRY, SymptothermalAnalyzer.combineMucus(CervicalMucus.DRY, MucusFeeling.NOTHING))
        assertEquals(MucusQuality.UNUSUAL, SymptothermalAnalyzer.combineMucus(CervicalMucus.UNUSUAL, MucusFeeling.SLIPPERY))
        assertNull(SymptothermalAnalyzer.combineMucus(null, null))
    }

    @Test
    fun `detecte double controle quand montee thermique et jour sommet confirme sont presents`() {
        val start = LocalDate(2026, 3, 1)
        val end = start.plusDays(28)
        val logs = buildList {
            // 6 jours bas (J8..J13), glaire sommet en J13 puis 3 jours non-sommet (J14..J16), 3 hauts (J14..J16)
            for (d in 7..12) {
                add(
                    DayLog(
                        date = start.plusDays(d),
                        basalTemperature = 36.3f,
                        mucus = if (d == 12) CervicalMucus.CREAMY else CervicalMucus.DRY,
                        mucusFeeling = if (d == 12) MucusFeeling.SLIPPERY else MucusFeeling.DRY,
                    ),
                )
            }
            add(DayLog(start.plusDays(13), basalTemperature = 36.5f, mucus = CervicalMucus.STICKY, mucusFeeling = MucusFeeling.DRY))
            add(DayLog(start.plusDays(14), basalTemperature = 36.6f, mucus = CervicalMucus.DRY, mucusFeeling = MucusFeeling.NOTHING))
            add(DayLog(start.plusDays(15), basalTemperature = 36.7f, mucus = CervicalMucus.DRY, mucusFeeling = MucusFeeling.DRY))
            // Jour perturbé ignoré
            add(DayLog(start.plusDays(16), basalTemperature = 37.8f, tags = setOf(DayTag.ILLNESS)))
            // Pertes inhabituelles comptées à part
            add(DayLog(start.plusDays(18), mucus = CervicalMucus.UNUSUAL))
        }

        val summary = SymptothermalAnalyzer.analyzeCycle(logs, start, end)
        assertEquals(start.plusDays(12), summary.mucusPeakDay)
        assertTrue(summary.peakConfirmed)
        assertEquals(start.plusDays(13), summary.thermalShift?.firstHighDay)
        assertTrue(summary.doubleCheckObserved)
        assertEquals(9, summary.validTemperatureDays)
        assertEquals(1, summary.excludedTemperatureDays)
        assertEquals(1, summary.unusualMucusDays)
    }

    @Test
    fun `jour sommet non confirme sans trois jours decroissants consecutifs`() {
        val start = LocalDate(2026, 4, 1)
        val logs = listOf(
            DayLog(start.plusDays(10), mucusFeeling = MucusFeeling.SLIPPERY),
            DayLog(start.plusDays(11), mucusFeeling = MucusFeeling.DRY),
            DayLog(start.plusDays(12), mucusFeeling = MucusFeeling.DRY),
        )
        val summary = SymptothermalAnalyzer.analyzeCycle(logs, start, start.plusDays(28))
        assertEquals(start.plusDays(10), summary.mucusPeakDay)
        assertFalse(summary.peakConfirmed)
        assertFalse(summary.doubleCheckObserved)
    }

    @Test
    fun `retour de glaire fertile apres premier sommet confirme invalide la confirmation`() {
        val start = LocalDate(2026, 5, 1)
        val logs = buildList {
            for (d in 7..12) {
                add(
                    DayLog(
                        date = start.plusDays(d),
                        basalTemperature = 36.3f,
                        mucus = if (d == 12) CervicalMucus.EGG_WHITE else CervicalMucus.DRY,
                        mucusFeeling = if (d == 12) MucusFeeling.SLIPPERY else MucusFeeling.DRY,
                    ),
                )
            }
            add(DayLog(start.plusDays(13), basalTemperature = 36.5f, mucus = CervicalMucus.DRY))
            add(DayLog(start.plusDays(14), basalTemperature = 36.6f, mucus = CervicalMucus.DRY))
            add(DayLog(start.plusDays(15), basalTemperature = 36.7f, mucus = CervicalMucus.DRY))
            // Nouvel épisode sommet tardif suivi d'un seul jour sec
            add(DayLog(start.plusDays(18), mucus = CervicalMucus.EGG_WHITE, mucusFeeling = MucusFeeling.SLIPPERY))
            add(DayLog(start.plusDays(19), mucus = CervicalMucus.DRY))
        }

        val summary = SymptothermalAnalyzer.analyzeCycle(logs, start, start.plusDays(28))
        assertEquals(start.plusDays(18), summary.mucusPeakDay)
        assertFalse(summary.peakConfirmed)
        assertFalse(summary.doubleCheckObserved)
    }
}
