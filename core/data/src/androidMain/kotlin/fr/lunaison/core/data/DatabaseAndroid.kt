package fr.lunaison.core.data

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.CoroutineScope

/** Nom du fichier de la base du profil principal : inchangé, pour que les données des utilisateurs actuels restent lisibles. */
private const val MAIN_DB_NAME = "lunaison.db"

/** Nom du fichier de la base d'un profil supplémentaire. */
internal fun secondaryDatabaseName(id: String) = "lunaison-$id.db"

/**
 * Un seul constructeur de base pour tous les profils : le moteur (et un éventuel chiffrement futur) est
 * identique pour la base principale et les bases secondaires.
 */
private fun buildDatabase(appContext: Context, fileName: String): LunaisonDatabase =
    Room.databaseBuilder<LunaisonDatabase>(
        context = appContext,
        name = appContext.getDatabasePath(fileName).absolutePath,
    ).withMigrations().build()

/**
 * Base Android : même fichier (`lunaison.db`) et même moteur SQLite du système qu'avant le passage
 * en multiplateforme, donc les données des utilisateurs actuels restent lisibles telles quelles.
 */
fun LunaisonDatabase.Companion.create(context: Context): LunaisonDatabase =
    buildDatabase(context.applicationContext, MAIN_DB_NAME)

fun LunaisonRepository.Companion.create(context: Context): LunaisonRepository =
    LunaisonRepository(LunaisonDatabase.create(context).dao())

/** Bases des profils supplémentaires : `lunaison-<id>.db` dans le même dossier que la base principale. */
private class AndroidSecondaryStoreFactory(private val appContext: Context) : SecondaryStoreFactory {
    override fun open(id: String): SecondaryStore {
        require(Profile.isValidSecondaryId(id)) { "Identifiant de profil invalide" }
        val database = buildDatabase(appContext, secondaryDatabaseName(id))
        return object : SecondaryStore {
            override val dao: LunaisonDao get() = database.dao()
            override fun close() = database.close()
        }
    }

    override fun delete(id: String) {
        require(Profile.isValidSecondaryId(id)) { "Identifiant de profil invalide" }
        appContext.deleteDatabase(secondaryDatabaseName(id))
    }

    override fun deleteAll() {
        appContext.databaseList()
            .filter { it.startsWith("lunaison-") && it.endsWith(".db") }
            .forEach { appContext.deleteDatabase(it) }
    }
}

/** Base principale + registre + gestion des profils supplémentaires. Le profil actif au démarrage est le principal. */
fun ProfileManager.Companion.create(context: Context, scope: CoroutineScope): ProfileManager {
    val appContext = context.applicationContext
    val database = LunaisonDatabase.create(appContext)
    return ProfileManager(
        main = LunaisonRepository(database.dao()),
        registry = database.profileDao(),
        factory = AndroidSecondaryStoreFactory(appContext),
        scope = scope,
    )
}
