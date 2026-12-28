package fr.lunaison.ui

import androidx.compose.runtime.saveable.SaverScope
import fr.lunaison.core.model.CervicalMucus
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.DayTag
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.IntimacyKind
import fr.lunaison.core.model.Libido
import kotlinx.datetime.LocalDate
import fr.lunaison.core.model.MedicationKind
import fr.lunaison.core.model.Mood
import fr.lunaison.core.model.Pain
import fr.lunaison.core.model.PillStatus
import fr.lunaison.core.model.Symptom
import fr.lunaison.core.model.Wellbeing
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DayLogSaverTest {
    private val saver = dayLogSaver { true }

    private fun roundTrip(log: DayLog): DayLog? {
        val saved = with(saver) { SaverScope { true }.save(log) }
        return saver.restore(saved!!)
    }

    @Test
    fun keepsEveryField() {
        val log = DayLog(
            date = LocalDate.parse("2026-01-02"),
            flow = Flow.MEDIUM,
            pain = Pain.entries.last(),
            symptoms = Symptom.entries.take(2).toSet(),
            moods = Mood.entries.take(2).toSet(),
            note = "note, avec virgule",
            medicationTaken = true,
            pillStatus = PillStatus.entries.first(),
            medications = MedicationKind.entries.take(2).toSet(),
            weight = 58.4f,
            intimacy = IntimacyKind.entries.take(2).toSet(),
            libido = Libido.entries.first(),
            mucus = CervicalMucus.entries.first(),
            basalTemperature = 36.6f,
            tags = DayTag.entries.take(2).toSet(),
            wellbeing = Wellbeing.entries.associateWith { it.ordinal + 1 },
        )
        assertEquals(log, roundTrip(log))
    }

    @Test
    fun dropsDraftWithoutChanges() {
        val unchanged = dayLogSaver { false }
        assertNull(with(unchanged) { SaverScope { true }.save(DayLog(LocalDate.parse("2026-01-02"))) })
    }

    @Test
    fun keepsEmptyDay() {
        val log = DayLog(LocalDate.parse("2026-01-02"))
        assertEquals(log, roundTrip(log))
    }
}
