package fr.lunaison

import android.app.Application
import android.util.Log
import fr.lunaison.core.data.DatabaseRecovery
import fr.lunaison.core.data.LunaisonRepository
import fr.lunaison.core.data.LunaisonRepositoryProvider
import fr.lunaison.core.data.ProfileManager
import fr.lunaison.core.data.deleteImportLeftovers
import fr.lunaison.reminders.ReminderScheduler
import fr.lunaison.ui.backup.AutoBackupScheduler
import fr.lunaison.widget.LunaisonWidget
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import fr.lunaison.core.data.ProfileManagerProvider
import fr.lunaison.core.data.create

/**
 * Assemblage des dépendances, sans framework d'injection.
 * [repository] est toujours celui du profil PRINCIPAL : rappels, widget et actions de notification n'en lisent pas d'autre.
 */
class LunaisonApplication : Application(), LunaisonRepositoryProvider, ProfileManagerProvider {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** Profil principal, profils supplémentaires et profil actif de l'écran. */
    override val profiles: ProfileManager by lazy { ProfileManager.create(this, scope) }

    override val repository: LunaisonRepository get() = profiles.main

    override fun onCreate() {
        super.onCreate()
        // Avant tout écran, donc avant tout import : la copie d'un import interrompu ne doit pas rester.
        deleteImportLeftovers(cacheDir)
        // Nettoyage des bases secondaires orphelines après une restauration multiprofil interrompue.
        scope.launch {
            try {
                if (!DatabaseRecovery.keyLostNoticePending(this@LunaisonApplication)) {
                    profiles.cleanupOrphanedStores()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("LunaisonApplication", "Nettoyage bases orphelines impossible", e)
            }
        }
        // La sauvegarde automatique, si la personne l'a activée : la tâche quotidienne doit exister (hors du fil principal, le Keystore est lu).
        scope.launch {
            try {
                AutoBackupScheduler.ensureScheduled(this@LunaisonApplication)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("LunaisonApplication", "Planification sauvegarde auto impossible", e)
            }
        }
        // Un seul endroit replanifie les rappels : à chaque changement des journées notées ou des réglages.
        scope.launch {
            try {
                combine(repository.logs, repository.settings) { logs, settings -> logs to settings }
                    .distinctUntilChanged()
                    .collect { (_, settings) ->
                        runCatching { ReminderScheduler.reschedule(this@LunaisonApplication, repository) }
                            .onFailure { Log.w("LunaisonApplication", "Replanification rappels échouée", it) }
                        runCatching { AppShortcuts.update(this@LunaisonApplication, settings) }
                            .onFailure { Log.w("LunaisonApplication", "Mise à jour raccourcis échouée", it) }
                        runCatching { LunaisonWidget.updateAll(this@LunaisonApplication, repository) }
                            .onFailure { Log.w("LunaisonApplication", "Mise à jour widget échouée", it) }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("LunaisonApplication", "Observation des données interrompue", e)
            }
        }
    }
}
