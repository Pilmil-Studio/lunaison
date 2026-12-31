package fr.lunaison.core.data

import fr.lunaison.core.model.CervicalMucus
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.DayTag
import fr.lunaison.core.model.MucusFeeling
import fr.lunaison.core.model.Wellbeing
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MucusFeelingPersistenceTest {

    @Test
    fun `aller retour entite room conserve sensation tags et bien etre`() {
        val original = DayLog(
            date = LocalDate(2026, 5, 12),
            mucus = CervicalMucus.EGG_WHITE,
            mucusFeeling = MucusFeeling.SLIPPERY,
            tags = setOf(DayTag.STRESS),
            wellbeing = mapOf(Wellbeing.ENERGY to 4),
        )
        val entity = original.toEntity()
        assertTrue("MUCUS_FEELING_SLIPPERY" in entity.tags)

        val restored = entity.toModelOrNull()
        assertEquals(original, restored)
    }

    @Test
    fun `sauvegarde pilmil json preserve la sensation sans changer le schema`() {
        val original = DayLog(
            date = LocalDate(2026, 5, 13),
            mucus = CervicalMucus.CREAMY,
            mucusFeeling = MucusFeeling.MOIST,
        )
        val json = LunaisonBackup.encode(BackupContent(listOf(original.toEntity()), null))
        val decoded = LunaisonBackup.decode(json)
        assertEquals(listOf(original), decoded.logs.mapNotNull { it.toModelOrNull() })
    }

    @Test
    fun `csv lunaison relit la sensation sans la compter comme valeur inconnue`() {
        val csv = LunaisonRepository.CSV_HEADER + "\n" +
            "2026-05-14;;;;;false;EGG_WHITE;36.5;;;;;;note test;STRESS, MUCUS_FEELING_SLIPPERY, RATING_SLEEP=3\n"
        val preview = previewLunaisonCsv(csv)
        assertEquals(0, preview.unknownValues)
        assertEquals(0, preview.skippedCount)
        val day = preview.dayLogs.single()
        assertEquals(CervicalMucus.EGG_WHITE, day.mucus)
        assertEquals(MucusFeeling.SLIPPERY, day.mucusFeeling)
        assertEquals(setOf(DayTag.STRESS), day.tags)
        assertEquals(mapOf(Wellbeing.SLEEP to 3), day.wellbeing)
    }

    @Test
    fun `ancienne ligne sans sensation reste valide`() {
        val entity = DayLogEntity(
            date = "2026-05-15",
            flow = "LIGHT",
            pain = null,
            symptoms = "",
            moods = "",
            note = "",
            tags = "STRESS",
        )
        val model = entity.toModelOrNull()
        assertEquals(null, model?.mucusFeeling)
        assertEquals(setOf(DayTag.STRESS), model?.tags)
        assertFalse(model == null)
    }
}
