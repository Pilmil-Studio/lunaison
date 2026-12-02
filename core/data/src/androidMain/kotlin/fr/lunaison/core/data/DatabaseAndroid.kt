package fr.lunaison.core.data

import android.content.Context
import android.util.Log
import androidx.room.Room
import java.io.File
import kotlinx.coroutines.CoroutineScope
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

/** Nom du fichier de la base du profil principal : inchangé, pour que les données des utilisateurs actuels restent lisibles. */
internal const val DATABASE_NAME = "lunaison.db"
private const val LOG_TAG = "Lunaison"

/** Nom du fichier de la base d'un profil supplémentaire. */
internal fun secondaryDatabaseName(id: String) = "lunaison-$id.db"

/**
 * Un seul constructeur de base pour tous les profils : même moteur et même chiffrement (SQLCipher, une seule clé
 * protégée par le Keystore) pour la base principale et les bases secondaires. Une base en clair laissée par une
 * version précédente (base principale avant la 1.9, base de profil créée par la 1.8) est convertie à l'ouverture.
 */
private fun buildDatabase(appContext: Context, fileName: String): LunaisonDatabase {
    val file = appContext.getDatabasePath(fileName)
    file.parentFile?.mkdirs()
    val builder = Room.databaseBuilder<LunaisonDatabase>(
        context = appContext,
        name = file.absolutePath,
    ).withMigrations()
    when (val prepared = prepareEncryption(appContext, file)) {
        is PreparedDatabase.Encrypted -> {
            val passphrase = sqlCipherRawKey(prepared.key)
            prepared.key.fill(0)
            builder.openHelperFactory(SupportOpenHelperFactory(passphrase))
        }
        PreparedDatabase.Plaintext -> Unit
    }
    return builder.build()
}

private fun prepareEncryption(context: Context, file: File): PreparedDatabase {
    val files = DatabaseFiles(file)
    if (!SqlCipherEngine.loadNativeLibrary()) {
        Log.w(LOG_TAG, "Moteur de chiffrement indisponible : base laissée en clair")
        val state = files.observe()
        if ((state.main == DatabaseFileKind.ABSENT || state.main == DatabaseFileKind.EMPTY) && state.previousExists) {
            files.restorePrevious()
        }
        check(files.observe().main != DatabaseFileKind.ENCRYPTED) { "Base chiffrée mais moteur de chiffrement indisponible" }
        return PreparedDatabase.Plaintext
    }
    val encryptor = DatabaseEncryptor(
        files = files,
        keys = androidDatabaseKeyManager(context),
        engine = SqlCipherEngine(),
        log = { message -> Log.i(LOG_TAG, message) },
    )
    return encryptor.prepare()
}

/**
 * Base Android : même fichier (`lunaison.db`) qu'avant, chiffré au repos par SQLCipher.
 * Une base en clair laissée par une version précédente est convertie au premier lancement
 * (voir [DatabaseEncryptor] et documentation/chiffrement.md). Si la conversion échoue, la base
 * d'origine reste utilisée telle quelle et la conversion est retentée au lancement suivant.
 */
fun LunaisonDatabase.Companion.create(context: Context): LunaisonDatabase =
    buildDatabase(context.applicationContext, DATABASE_NAME)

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
        deleteDatabaseFiles(secondaryDatabaseName(id))
    }

    override fun deleteAll() {
        appContext.databaseList()
            .filter { it.startsWith("lunaison-") && it.endsWith(".db") }
            .forEach { deleteDatabaseFiles(it) }
    }

    /** La base, ses journaux, et les fichiers temporaires que la conversion chiffrée peut laisser à côté. */
    private fun deleteDatabaseFiles(name: String) {
        appContext.deleteDatabase(name)
        val files = DatabaseFiles(appContext.getDatabasePath(name))
        listOf(files.pending, files.previous, files.keyLostMarker).forEach { it.delete() }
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

/** Le leurre n'a pas de profils supplémentaires : ouvrir un profil secondaire y est refusé. */
private object DecoyStoreFactory : SecondaryStoreFactory {
    override fun open(id: String): SecondaryStore = throw UnsupportedOperationException("Pas de profil supplémentaire dans le leurre")
    override fun delete(id: String) = Unit
    override fun deleteAll() = Unit
}

/**
 * Seconde base, ouverte par le code leurre : même schéma, chiffrée comme la vraie, fichier séparé, sans profils
 * supplémentaires. Le nom reste anodin et ne commence pas par `lunaison-` (la suppression des profils n'y touche pas).
 */
fun ProfileManager.Companion.createDecoy(context: Context, scope: CoroutineScope): ProfileManager {
    val database = buildDatabase(context.applicationContext, "cache-2.db")
    return ProfileManager(
        main = LunaisonRepository(database.dao()),
        registry = database.profileDao(),
        factory = DecoyStoreFactory,
        scope = scope,
    )
}
