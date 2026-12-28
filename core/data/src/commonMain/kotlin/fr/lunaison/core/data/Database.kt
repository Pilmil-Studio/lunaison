package fr.lunaison.core.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.ConstructedBy
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.Upsert
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import kotlinx.coroutines.flow.Flow

/** Une journée notée. Les dates sont stockées au format ISO (2026-11-04), les listes séparées par des virgules. */
@Entity(tableName = "day_logs")
data class DayLogEntity(
    @PrimaryKey val date: String,
    val flow: String?,
    val pain: String?,
    val symptoms: String,
    val moods: String,
    val note: String,
    val medicationTaken: Boolean = false,
    val mucus: String? = null,
    val basalTemperature: Float? = null,
    val pillStatus: String? = null,
    val medications: String = "",
    val weight: Float? = null,
    val intimacy: String = "",
    val libido: String? = null,
    /** Étiquettes du jour ([fr.lunaison.core.model.DayTag]), séparées par des virgules. */
    val tags: String = "",
)

/** Réglages : une seule ligne. */
@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 0,
    val onboarded: Boolean,
    val ageGroup: String,
    val lastPeriodStart: String?,
    val usualCycleLength: Int?,
    val usualPeriodLength: Int?,
    val periodReminder: Boolean,
    val periodReminderDaysBefore: Int,
    val logReminder: String,
    val logReminderTime: String,
    val partnerName: String?,
    val partnerPhone: String?,
    val partnerChannel: String?,
    val dismissedAlerts: String,
    /** Début du cycle dont le bilan a déjà été lu (format ISO), pour ne pas le remontrer. */
    val recapSeen: String? = null,
    val medicationReminder: Boolean = false,
    val medicationReminderTime: String = "09:00",
    val medicationLabel: String = "",
    val pausePredictions: Boolean = false,
    val showFertility: Boolean = false,
    val themePalette: String = "PLUM",
    val pinHash: String? = null,
    val followedPartnerSnapshot: String? = null,
    val myShareName: String = "",
    val trackOvulationSigns: Boolean = false,
    val irregularCyclesMode: Boolean = false,
    val reviewPromptDismissed: Boolean = false,
    val articleLastShown: String = "",
    val pregnancyMode: Boolean = false,
    val pregnancyLmpDate: String? = null,
    val decoyPinHash: String? = null,
    val wipePinHash: String? = null,
    /** Déverrouillage par empreinte ou visage, propre à ce téléphone ; jamais sauvegardé. */
    val biometricUnlock: Boolean = false,
    /** Notifications sans aucun mot sur le cycle, même téléphone déverrouillé. */
    val discreetNotifications: Boolean = false,
    /** Pays des fiches de droits : vide pour suivre le téléphone, « OTHER » pour aucun, sinon un code ISO. */
    val country: String = "",
    /** Rappel de changement de protection (désactivé par défaut) et durées par type, en heures. */
    val protectionReminder: Boolean = false,
    val tamponHours: Int = 6,
    val cupHours: Int = 6,
    val padHours: Int = 6,
    /** Date de fin de grossesse déclarée, tant que le retour des règles n'est pas noté (format ISO). */
    val postpartumSince: String? = null,
    /** Saignement écarté par « Pas encore » sur la carte de retour des règles (format ISO). */
    val postpartumReturnDismissed: String? = null,
    /** Situation choisie ([fr.lunaison.core.model.Situation]) : elle pilote la pause, le mode irrégulier et le mode grossesse. */
    val situation: String = "USUAL",
    /**
     * Choix des sections de la saisie du jour, séparés par des virgules : « mucus » pour afficher, « -weight » pour
     * masquer ([fr.lunaison.core.model.LogSection.id]). Vide : valeurs par défaut pour toutes les sections.
     */
    val logSections: String = "",
    val showReadingSuggestions: Boolean = true,
    val suggestionLastShown: String = "",
    /** Dernier code de partage montré ou envoyé à un ou une partenaire (date ISO). */
    val partnerSharedOn: String? = null,
    /** « Plus tard » sur le rappel de mise à jour du ou de la partenaire (date ISO). */
    val partnerUpdateDismissed: String? = null,
    /** Notification de pilule épinglée avec relances tant qu'aucune réponse n'est notée. */
    val medicationReminderPersistent: Boolean = false,
    /** Intervalle de relance du rappel persistant de pilule, en minutes (0 : sans relance). */
    val medicationReminderRepeatMinutes: Int = 15,
    val consultationPurpose: String? = null,
    val consultationQuestions: String? = null,
    val consultationNotes: String? = null,
)

/**
 * Registre des profils supplémentaires, dans la base PRINCIPALE uniquement (id, prénom, couleur, ordre).
 * Les bases secondaires ont la même table (même schéma Room) mais ne s'en servent pas.
 * Le profil principal est implicite : il n'a pas de ligne ici.
 */
@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val colorIndex: Int,
    val position: Int,
)

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles ORDER BY position, id")
    fun profiles(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles ORDER BY position, id")
    suspend fun profilesOnce(): List<ProfileEntity>

    @Upsert
    suspend fun upsertProfile(profile: ProfileEntity)

    @Query("DELETE FROM profiles WHERE id = :id")
    suspend fun deleteProfile(id: String)

    @Query("DELETE FROM profiles")
    suspend fun deleteProfiles()
}

@Dao
interface LunaisonDao : ProfileDao {
    @Query("SELECT * FROM day_logs ORDER BY date")
    fun logs(): Flow<List<DayLogEntity>>

    @Query("SELECT * FROM day_logs ORDER BY date")
    suspend fun logsOnce(): List<DayLogEntity>

    @Upsert
    suspend fun upsertLog(log: DayLogEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLogsIfAbsent(logs: List<DayLogEntity>): List<Long>

    @Query("DELETE FROM day_logs WHERE date = :date")
    suspend fun deleteLog(date: String)

    @Query("SELECT * FROM settings WHERE id = 0")
    fun settings(): Flow<SettingsEntity?>

    @Query("SELECT * FROM settings WHERE id = 0")
    suspend fun settingsOnce(): SettingsEntity?

    @Upsert
    suspend fun upsertSettings(settings: SettingsEntity)

    @Query("DELETE FROM day_logs")
    suspend fun deleteLogs()

    @Query("DELETE FROM settings")
    suspend fun deleteSettings()

    @Transaction
    suspend fun eraseAll() {
        deleteLogs()
        deleteSettings()
    }

    /** Remplace tout le contenu de la base en une seule transaction : tout est remplacé, ou rien. */
    @Transaction
    suspend fun replaceAll(logs: List<DayLogEntity>, settings: SettingsEntity?, profiles: List<ProfileEntity>? = null) {
        deleteLogs()
        deleteSettings()
        logs.forEach { upsertLog(it) }
        if (settings != null) upsertSettings(settings)
        if (profiles != null) {
            deleteProfiles()
            profiles.forEach { upsertProfile(it) }
        }
    }
}

@Database(entities = [DayLogEntity::class, SettingsEntity::class, ProfileEntity::class], version = 19, exportSchema = true)
@ConstructedBy(LunaisonDatabaseConstructor::class)
abstract class LunaisonDatabase : RoomDatabase() {
    abstract fun dao(): LunaisonDao

    companion object {
        /**
         * Toutes les migrations, de la version 1 à la version 19, sous forme de requêtes SQL.
         * Chaque étape se contente d'ajouter des colonnes : aucune donnée existante n'est touchée.
         */
        internal val MIGRATIONS: List<SqlMigration> = listOf(
            // Version 2 : mémorise le bilan de cycle déjà lu.
            SqlMigration(
                1, 2,
                "ALTER TABLE settings ADD COLUMN recapSeen TEXT",
            ),
            // Version 3 : suivi de contraception/traitement, pause des prévisions, fenêtre fertile, thème et verrou PIN.
            SqlMigration(
                2, 3,
                "ALTER TABLE day_logs ADD COLUMN medicationTaken INTEGER NOT NULL DEFAULT 0",
                "ALTER TABLE settings ADD COLUMN medicationReminder INTEGER NOT NULL DEFAULT 0",
                "ALTER TABLE settings ADD COLUMN medicationReminderTime TEXT NOT NULL DEFAULT '09:00'",
                "ALTER TABLE settings ADD COLUMN medicationLabel TEXT NOT NULL DEFAULT ''",
                "ALTER TABLE settings ADD COLUMN pausePredictions INTEGER NOT NULL DEFAULT 0",
                "ALTER TABLE settings ADD COLUMN showFertility INTEGER NOT NULL DEFAULT 0",
                "ALTER TABLE settings ADD COLUMN themePalette TEXT NOT NULL DEFAULT 'PLUM'",
                "ALTER TABLE settings ADD COLUMN pinHash TEXT",
            ),
            // Version 4 : partage décentralisé par QR Code / SMS avec un ou une partenaire.
            SqlMigration(
                3, 4,
                "ALTER TABLE settings ADD COLUMN followedPartnerSnapshot TEXT",
                "ALTER TABLE settings ADD COLUMN myShareName TEXT NOT NULL DEFAULT ''",
            ),
            // Version 5 : suivi symptothermique facultatif (glaire cervicale, température) et mode cycles irréguliers / périménopause.
            SqlMigration(
                4, 5,
                "ALTER TABLE day_logs ADD COLUMN mucus TEXT",
                "ALTER TABLE day_logs ADD COLUMN basalTemperature REAL",
                "ALTER TABLE settings ADD COLUMN trackOvulationSigns INTEGER NOT NULL DEFAULT 0",
                "ALTER TABLE settings ADD COLUMN irregularCyclesMode INTEGER NOT NULL DEFAULT 0",
            ),
            // Version 6 : mémorise si la demande d'avis discrète a été masquée ou consultée.
            SqlMigration(
                5, 6,
                "ALTER TABLE settings ADD COLUMN reviewPromptDismissed INTEGER NOT NULL DEFAULT 0",
            ),
            // Version 7 : suivi de pilule (statut précis), prise de médicaments, poids, activité sexuelle et libido.
            SqlMigration(
                6, 7,
                "ALTER TABLE day_logs ADD COLUMN pillStatus TEXT",
                "ALTER TABLE day_logs ADD COLUMN medications TEXT NOT NULL DEFAULT ''",
                "ALTER TABLE day_logs ADD COLUMN weight REAL",
                "ALTER TABLE day_logs ADD COLUMN intimacy TEXT NOT NULL DEFAULT ''",
                "ALTER TABLE day_logs ADD COLUMN libido TEXT",
            ),
            // Version 8 : mémorise la date de dernier affichage/lecture de chaque fiche éducative.
            SqlMigration(
                7, 8,
                "ALTER TABLE settings ADD COLUMN articleLastShown TEXT NOT NULL DEFAULT ''",
            ),
            // Version 9 : la fenêtre fertile estimée devient un réglage désactivé par défaut, avec avertissement à l'activation.
            SqlMigration(
                8, 9,
                "UPDATE settings SET showFertility = 0",
            ),
            // Version 10 : registre des profils supplémentaires (un profil = une base `lunaison-<id>.db`).
            // Aucune donnée existante n'est touchée : le profil principal garde `lunaison.db` tel quel.
            SqlMigration(
                9, 10,
                "CREATE TABLE IF NOT EXISTS `profiles` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, " +
                    "`colorIndex` INTEGER NOT NULL, `position` INTEGER NOT NULL, PRIMARY KEY(`id`))",
            ),
            // Version 11 : mode grossesse (par profil), code PIN leurre et code PIN d'effacement (globaux).
            SqlMigration(
                10, 11,
                "ALTER TABLE settings ADD COLUMN pregnancyMode INTEGER NOT NULL DEFAULT 0",
                "ALTER TABLE settings ADD COLUMN pregnancyLmpDate TEXT",
                "ALTER TABLE settings ADD COLUMN decoyPinHash TEXT",
                "ALTER TABLE settings ADD COLUMN wipePinHash TEXT",
            ),
            // Version 12 : déverrouillage biométrique, notifications neutres et pays des fiches de droits.
            SqlMigration(
                11, 12,
                "ALTER TABLE settings ADD COLUMN biometricUnlock INTEGER NOT NULL DEFAULT 0",
                "ALTER TABLE settings ADD COLUMN discreetNotifications INTEGER NOT NULL DEFAULT 0",
                "ALTER TABLE settings ADD COLUMN country TEXT NOT NULL DEFAULT ''",
            ),
            // Version 13 : étiquettes du jour, rappel de changement de protection et post-partum.
            SqlMigration(
                12, 13,
                "ALTER TABLE day_logs ADD COLUMN tags TEXT NOT NULL DEFAULT ''",
                "ALTER TABLE settings ADD COLUMN protectionReminder INTEGER NOT NULL DEFAULT 0",
                "ALTER TABLE settings ADD COLUMN tamponHours INTEGER NOT NULL DEFAULT 6",
                "ALTER TABLE settings ADD COLUMN cupHours INTEGER NOT NULL DEFAULT 6",
                "ALTER TABLE settings ADD COLUMN padHours INTEGER NOT NULL DEFAULT 6",
                "ALTER TABLE settings ADD COLUMN postpartumSince TEXT",
                "ALTER TABLE settings ADD COLUMN postpartumReturnDismissed TEXT",
            ),
            // Version 14 : situation en choix unique. Elle est déduite des réglages existants : grossesse, puis pause
            // (post-partum si une date de fin de grossesse est gardée), puis cycles irréguliers, puis cycle habituel.
            SqlMigration(
                13, 14,
                "ALTER TABLE settings ADD COLUMN situation TEXT NOT NULL DEFAULT 'USUAL'",
                "UPDATE settings SET situation = CASE " +
                    "WHEN pregnancyMode = 1 THEN 'PREGNANT' " +
                    "WHEN pausePredictions = 1 AND postpartumSince IS NOT NULL THEN 'POSTPARTUM' " +
                    "WHEN pausePredictions = 1 THEN 'CONTINUOUS_CONTRACEPTION' " +
                    "WHEN irregularCyclesMode = 1 THEN 'IRREGULAR' " +
                    "ELSE 'USUAL' END",
            ),
            // Version 15 : choix des sections de la saisie du jour (vide : valeurs par défaut, rien n'est masqué ni forcé).
            SqlMigration(
                14, 15,
                "ALTER TABLE settings ADD COLUMN logSections TEXT NOT NULL DEFAULT ''",
            ),
            SqlMigration(
                15, 16,
                "ALTER TABLE settings ADD COLUMN showReadingSuggestions INTEGER NOT NULL DEFAULT 1",
                "ALTER TABLE settings ADD COLUMN suggestionLastShown TEXT NOT NULL DEFAULT ''",
            ),
            // Version 17 : date du dernier code donné au ou à la partenaire, et « Plus tard » de son rappel (vides : jamais).
            SqlMigration(
                16, 17,
                "ALTER TABLE settings ADD COLUMN partnerSharedOn TEXT",
                "ALTER TABLE settings ADD COLUMN partnerUpdateDismissed TEXT",
            ),
            // Version 18 : rappel de pilule/traitement persistant et intervalle de relance en minutes.
            SqlMigration(
                17, 18,
                "ALTER TABLE settings ADD COLUMN medicationReminderPersistent INTEGER NOT NULL DEFAULT 0",
                "ALTER TABLE settings ADD COLUMN medicationReminderRepeatMinutes INTEGER NOT NULL DEFAULT 15",
            ),
            SqlMigration(
                18, 19,
                "ALTER TABLE settings ADD COLUMN consultationPurpose TEXT",
                "ALTER TABLE settings ADD COLUMN consultationQuestions TEXT",
                "ALTER TABLE settings ADD COLUMN consultationNotes TEXT",
            ),
        )
    }
}

/** Une migration faite uniquement de requêtes SQL, rejouable aussi sur la JVM par les tests. */
internal class SqlMigration(startVersion: Int, endVersion: Int, vararg val statements: String) :
    Migration(startVersion, endVersion) {
    override fun migrate(connection: SQLiteConnection) {
        statements.forEach { connection.execSQL(it) }
    }
}

/** Room génère l'implémentation de chaque plateforme. */
@Suppress("KotlinNoActualForExpect", "NO_ACTUAL_FOR_EXPECT")
expect object LunaisonDatabaseConstructor : RoomDatabaseConstructor<LunaisonDatabase> {
    override fun initialize(): LunaisonDatabase
}

/** Réglages communs aux plateformes : migrations, puis moteur propre à chacune. */
internal fun RoomDatabase.Builder<LunaisonDatabase>.withMigrations(): RoomDatabase.Builder<LunaisonDatabase> =
    addMigrations(*LunaisonDatabase.MIGRATIONS.toTypedArray())
