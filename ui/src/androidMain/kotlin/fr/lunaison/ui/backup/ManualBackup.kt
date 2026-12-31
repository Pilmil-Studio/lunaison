package fr.lunaison.ui.backup

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async

// Seul le fil principal démarre et acquitte une copie. Quitter les réglages retire uniquement l'observateur.
internal class ManualBackup(private val scope: CoroutineScope) {
    var pending by mutableStateOf<Deferred<RunResult>?>(null)
        private set

    fun start(copy: suspend () -> RunResult) {
        if (pending != null) return
        pending = scope.async {
            try {
                copy()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                RunResult.Failed(BackupProblem.WRITE_FAILED)
            }
        }
    }

    fun acknowledge(copy: Deferred<RunResult>) {
        if (pending === copy) pending = null
    }
}
