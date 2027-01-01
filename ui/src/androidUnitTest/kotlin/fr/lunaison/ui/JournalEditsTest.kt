package fr.lunaison.ui

import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.Mood
import fr.lunaison.core.model.Symptom
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class JournalEditsTest {
    @Test
    fun simultaneousUndoAndQuickEntriesPreserveBothChanges() = runBlocking {
        val date = LocalDate(2026, 4, 12)
        val displayed = DayLog(date, flow = Flow.LIGHT)
        val change = PeriodChange(date, null, Flow.LIGHT)
        for (undoFirst in listOf(true, false)) {
            var stored = displayed
            val gate = CompletableDeferred<Unit>()
            val edits = JournalEdits({ stored }, { gate.await(); stored = it })
            val mood: (DayLog) -> DayLog = { it.copy(moods = it.moods.applyDelta(displayed.moods, setOf(Mood.CALM))) }
            val operations = listOf<(DayLog) -> DayLog?>(change::undo, mood, { it.copy(symptoms = it.symptoms + Symptom.FATIGUE) })
            val results = (if (undoFirst) operations else operations.reversed()).map { operation ->
                async(start = CoroutineStart.UNDISPATCHED) { edits.apply(date, operation) }
            }
            gate.complete(Unit)
            results.forEach { assertTrue(it.await()) }
            assertEquals(DayLog(date, moods = setOf(Mood.CALM), symptoms = setOf(Symptom.FATIGUE)), stored)
        }
    }
}
