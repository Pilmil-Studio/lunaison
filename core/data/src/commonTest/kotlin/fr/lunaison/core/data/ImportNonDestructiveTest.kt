package fr.lunaison.core.data

import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.Pain
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ImportNonDestructiveTest {
    @Test fun existingPainOnlyDayIsPreservedForEverySource() {
        val date = LocalDate(2026, 1, 1)
        val next = LocalDate(2026, 1, 2)
        val existing = DayLog(date, pain = Pain.MODERATE)
        val fresh = DayLog(next, flow = Flow.LIGHT)
        for (source in ImportSource.entries) {
            val preview = ImportPreview.of(source, listOf(fresh, DayLog(date, flow = Flow.HEAVY)))
            val plan = ImportMerger.plan(preview, listOf(existing))
            assertEquals(listOf(fresh), plan.toWrite, source.name)
            assertEquals(1, plan.keptExisting, source.name)
        }
    }

    @Test fun emptyImportDoesNotWrite() {
        val preview = ImportPreview.of(ImportSource.CLUE, listOf(DayLog(LocalDate(2026, 1, 1))))
        assertTrue(ImportMerger.plan(preview, emptyList()).isEmpty)
    }
}
