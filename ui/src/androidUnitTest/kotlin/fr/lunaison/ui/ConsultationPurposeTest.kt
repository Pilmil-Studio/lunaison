package fr.lunaison.ui

import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.assertFalse

class ConsultationPurposeTest {
    @Test
    fun keepsSensitiveSectionsOptIn() {
        val privateSections = setOf(ReportSection.NOTES, ReportSection.INTIMACY, ReportSection.OVULATION_SIGNS, ReportSection.WEIGHT)
        ConsultationPurpose.entries.forEach { purpose ->
            assertTrue(purpose.sections().intersect(privateSections).isEmpty())
        }
        assertFalse(ReportSection.MEDICATIONS in ConsultationPurpose.GENERAL.sections())
        assertTrue(ReportSection.PAIN_AND_ENDOMETRIOSIS in ConsultationPurpose.PAIN.sections())
    }
}
