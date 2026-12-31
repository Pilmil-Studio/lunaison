package fr.lunaison.ui.backup

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield

class ManualBackupTest {
    @Test
    fun quitterLesReglagesPuisRevenirNeCoupeNiNeDoubleLaCopie() = runBlocking {
        val backup = ManualBackup(this)
        val gate = CompletableDeferred<Unit>()
        backup.start { gate.await(); RunResult.Saved }
        val observer = launch { checkNotNull(backup.pending).await() }
        yield()
        observer.cancelAndJoin()
        backup.start { error("Copie en double") }
        val copy = checkNotNull(backup.pending)
        assertTrue(copy.isActive)
        gate.complete(Unit)
        assertEquals(RunResult.Saved, copy.await())
        backup.acknowledge(copy)
        assertNull(backup.pending)
    }
}
