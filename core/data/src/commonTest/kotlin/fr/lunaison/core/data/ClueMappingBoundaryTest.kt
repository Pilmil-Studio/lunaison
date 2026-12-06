package fr.lunaison.core.data

import fr.lunaison.core.model.Flow
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ClueMappingBoundaryTest {
    @Test fun rejectsNonBleedingMetadata() {
        listOf("periodPain", "cycle_length", "bleedingReminder", "periodPrediction").forEach {
            assertFalse(ClueKeyMapping.isBleedingKey(it), it)
        }
        assertTrue(ClueKeyMapping.isBleedingKey("menstrual_flow"))
    }

    @Test fun intensityBoundaries() {
        assertEquals(Flow.HEAVY, ClueKeyMapping.intensityOf("periodHeavy"))
        assertNull(ClueKeyMapping.intensityOf("highlight"))
        listOf(-1.0, 0.0, 1.5, 4.0).forEach {
            assertNull(ClueKeyMapping.intensityOfNumber(it))
        }
    }

    @Test fun datesAreValidatedWithoutTimezoneShift() {
        assertEquals(LocalDate(2024, 2, 29), ClueKeyMapping.readDate("2024-02-29T23:59:00-05:00").date)
        assertTrue(ClueKeyMapping.readDate("2023-02-29").invalid)
        assertTrue(ClueKeyMapping.readDate("2101-01-01").invalid)
    }
}
