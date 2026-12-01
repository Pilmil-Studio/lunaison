package fr.lunaison

import android.app.Application
import fr.lunaison.core.data.LunaisonRepository
import fr.lunaison.core.data.LunaisonRepositoryProvider
import fr.lunaison.core.data.ProfileManager
import fr.lunaison.reminders.ReminderScheduler
import fr.lunaison.widget.LunaisonWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import fr.lunaison.core.data.create

/**
 * Assemblage des dépendances, sans framework d'injection.
 * [repository] est toujours celui du profil PRINCIPAL : rappels, widget et actions de notification n'en lisent pas d'autre.
 */
class LunaisonApplication : Application(), LunaisonRepositoryProvider {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** Profil principal, profils supplémentaires et profil actif de l'écran. */
    val profiles: ProfileManager by lazy { ProfileManager.create(this, scope) }

    override val repository: LunaisonRepository get() = profiles.main

    override fun onCreate() {
        super.onCreate()
        // Un seul endroit replanifie les rappels : à chaque changement des journées notées ou des réglages.
        scope.launch {
            combine(repository.logs, repository.settings) { logs, settings -> logs to settings }
                .distinctUntilChanged()
                .collect {
                    ReminderScheduler.reschedule(this@LunaisonApplication, repository)
                    LunaisonWidget.updateAll(this@LunaisonApplication, repository)
                }
        }
    }
}
