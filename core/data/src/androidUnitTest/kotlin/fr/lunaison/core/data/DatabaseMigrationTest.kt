package fr.lunaison.core.data

import androidx.sqlite.db.SupportSQLiteDatabase
import java.io.File
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.DriverManager
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Rejoue toutes les migrations (v1 -> v19) sur un vrai moteur SQLite, à partir d'une base v1 remplie.
 *
 * Deux garanties :
 * - aucune journée ni aucun réglage existant n'est perdu ou modifié ;
 * - la base migrée est identique (colonnes, types, NOT NULL, clé primaire) à une base neuve créée
 *   par Room à partir du schéma exporté `schemas/.../19.json`. Si quelqu'un ajoute une colonne à une
 *   entité sans écrire la migration correspondante, ce test échoue.
 */
class DatabaseMigrationTest {

    // Le plugin Room range le schéma exporté dans un sous-dossier qui dépend de la cible : on cherche la version 19.
    private val latestSchema: File by lazy {
        File("schemas").walkTopDown().first { it.isFile && it.name == "19.json" }
    }

    @Test
    fun `migration de v1 a v19 sans perte de donnees`() = withDatabase { conn, db ->
        createV1(db)
        db.execSQL(
            "INSERT INTO day_logs (date, flow, pain, symptoms, moods, note) " +
                "VALUES ('2026-10-01', 'MEDIUM', 'MODERATE', 'FATIGUE,BLOATING', 'CALM', 'Premier jour')",
        )
        db.execSQL(
            "INSERT INTO settings (id, onboarded, ageGroup, lastPeriodStart, usualCycleLength, usualPeriodLength, " +
                "periodReminder, periodReminderDaysBefore, logReminder, logReminderTime, partnerName, partnerPhone, " +
                "partnerChannel, dismissedAlerts) VALUES (0, 1, 'ADULT', '2026-10-01', 29, 5, 1, 2, 'EVENING', " +
                "'20:30', 'Alex', NULL, 'SIGNAL', '')",
        )

        migrateToLatest(db)
        conn.query("SELECT * FROM settings WHERE id = 0") { rs ->
            assertTrue(rs.next())
            assertNull(rs.getString("consultationPurpose"))
            assertNull(rs.getString("consultationQuestions"))
            assertNull(rs.getString("consultationNotes"))
        }


        conn.query("SELECT * FROM day_logs WHERE date = '2026-10-01'") { rs ->
            assertTrue(rs.next())
            assertEquals("MEDIUM", rs.getString("flow"))
            assertEquals("MODERATE", rs.getString("pain"))
            assertEquals("FATIGUE,BLOATING", rs.getString("symptoms"))
            assertEquals("Premier jour", rs.getString("note"))
            assertEquals(0, rs.getInt("medicationTaken"))
            assertNull(rs.getString("mucus"))
            assertNull(rs.getString("pillStatus"))
            assertEquals("", rs.getString("medications"))
            assertNull(rs.getString("weight"))
            assertEquals("", rs.getString("intimacy"))
            assertNull(rs.getString("libido"))
            assertEquals("", rs.getString("tags"))
        }
        conn.query("SELECT * FROM settings WHERE id = 0") { rs ->
            assertTrue(rs.next())
            assertEquals(1, rs.getInt("onboarded"))
            assertEquals(29, rs.getInt("usualCycleLength"))
            assertEquals("Alex", rs.getString("partnerName"))
            assertEquals("09:00", rs.getString("medicationReminderTime"))
            assertEquals("PLUM", rs.getString("themePalette"))
            assertEquals("", rs.getString("myShareName"))
            assertEquals(0, rs.getInt("irregularCyclesMode"))
            assertEquals(0, rs.getInt("reviewPromptDismissed"))
            assertEquals("", rs.getString("articleLastShown"))
            assertNull(rs.getString("decoyPinHash"))
            assertEquals(0, rs.getInt("biometricUnlock"))
            assertEquals(0, rs.getInt("discreetNotifications"))
            assertEquals("", rs.getString("country"))
            assertEquals(0, rs.getInt("protectionReminder"))
            assertEquals(6, rs.getInt("tamponHours"))
            assertEquals(6, rs.getInt("cupHours"))
            assertEquals(6, rs.getInt("padHours"))
            assertNull(rs.getString("postpartumSince"))
            assertEquals("USUAL", rs.getString("situation"))
            assertEquals("", rs.getString("logSections"))
            assertEquals(1, rs.getInt("showReadingSuggestions"))
            assertEquals("", rs.getString("suggestionLastShown"))
            assertEquals(0, rs.getInt("medicationReminderPersistent"))
            assertEquals(15, rs.getInt("medicationReminderRepeatMinutes"))
        }
    }

    @Test
    fun `la migration 12 vers 13 ajoute les etiquettes, le rappel de protection et le post-partum sans rien perdre`() = withDatabase { conn, db ->
        createV1(db)
        LunaisonDatabase.MIGRATIONS.filter { it.endVersion <= 12 }.forEach { step -> step.statements.forEach(db::execSQL) }
        db.execSQL("INSERT INTO day_logs (date, flow, pain, symptoms, moods, note) VALUES ('2026-10-01', 'LIGHT', NULL, 'FATIGUE', '', 'Avant')")
        db.execSQL(
            "INSERT INTO settings (id, onboarded, ageGroup, lastPeriodStart, usualCycleLength, usualPeriodLength, " +
                "periodReminder, periodReminderDaysBefore, logReminder, logReminderTime, partnerName, partnerPhone, " +
                "partnerChannel, dismissedAlerts) VALUES (0, 1, 'ADULT', NULL, NULL, NULL, 1, 2, 'EVENING', " +
                "'20:30', NULL, NULL, NULL, '')",
        )

        val step = LunaisonDatabase.MIGRATIONS.single { it.startVersion == 12 && it.endVersion == 13 }
        step.statements.forEach(db::execSQL)

        conn.query("SELECT * FROM day_logs WHERE date = '2026-10-01'") { rs ->
            assertTrue(rs.next())
            assertEquals("LIGHT", rs.getString("flow"))
            assertEquals("FATIGUE", rs.getString("symptoms"))
            assertEquals("Avant", rs.getString("note"))
            assertEquals("", rs.getString("tags"))
        }
        conn.query("SELECT * FROM settings WHERE id = 0") { rs ->
            assertTrue(rs.next())
            assertEquals("ADULT", rs.getString("ageGroup"))
            assertEquals(0, rs.getInt("protectionReminder"))
            assertEquals(6, rs.getInt("tamponHours"))
            assertEquals(6, rs.getInt("cupHours"))
            assertEquals(6, rs.getInt("padHours"))
            assertNull(rs.getString("postpartumSince"))
        }
    }

    @Test
    fun `la migration 13 vers 14 deduit la situation des reglages existants sans rien modifier d'autre`() = withDatabase { conn, db ->
        createV1(db)
        LunaisonDatabase.MIGRATIONS.filter { it.endVersion <= 13 }.forEach { step -> step.statements.forEach(db::execSQL) }
        // (id, pregnancyMode, pausePredictions, irregularCyclesMode, postpartumSince) -> situation attendue
        // Les lignes supplémentaires n'existent qu'ici : la table des réglages n'en a qu'une dans l'appli.
        val cases = listOf(
            Triple("usuel", listOf(0, 0, 0, null), "USUAL"),
            Triple("irregulier", listOf(0, 0, 1, null), "IRREGULAR"),
            Triple("pause", listOf(0, 1, 0, null), "CONTINUOUS_CONTRACEPTION"),
            Triple("pause et irregulier", listOf(0, 1, 1, null), "CONTINUOUS_CONTRACEPTION"),
            Triple("post-partum", listOf(0, 1, 0, "'2026-09-01'"), "POSTPARTUM"),
            Triple("post-partum et irregulier", listOf(0, 1, 1, "'2026-09-01'"), "POSTPARTUM"),
            Triple("grossesse", listOf(1, 1, 0, null), "PREGNANT"),
            Triple("grossesse, tout active", listOf(1, 1, 1, "'2026-09-01'"), "PREGNANT"),
            // Une date gardée sans pause ne fait pas un post-partum.
            Triple("date sans pause", listOf(0, 0, 0, "'2026-09-01'"), "USUAL"),
        )
        cases.forEachIndexed { index, (_, v, _) ->
            db.execSQL(
                "INSERT INTO settings (id, onboarded, ageGroup, lastPeriodStart, usualCycleLength, usualPeriodLength, " +
                    "periodReminder, periodReminderDaysBefore, logReminder, logReminderTime, partnerName, partnerPhone, " +
                    "partnerChannel, dismissedAlerts, pregnancyMode, pausePredictions, irregularCyclesMode, postpartumSince) " +
                    "VALUES (${index + 1}, 1, 'ADULT', NULL, 31, NULL, 1, 2, 'EVENING', '20:30', NULL, NULL, NULL, '', " +
                    "${v[0]}, ${v[1]}, ${v[2]}, ${v[3] ?: "NULL"})",
            )
        }

        val step = LunaisonDatabase.MIGRATIONS.single { it.startVersion == 13 && it.endVersion == 14 }
        step.statements.forEach(db::execSQL)

        cases.forEachIndexed { index, (label, _, expected) ->
            conn.query("SELECT situation, ageGroup, usualCycleLength, onboarded FROM settings WHERE id = ${index + 1}") { rs ->
                assertTrue(rs.next(), label)
                assertEquals(expected, rs.getString("situation"), label)
                // Les autres colonnes n'ont pas bougé.
                assertEquals("ADULT", rs.getString("ageGroup"), label)
                assertEquals(31, rs.getInt("usualCycleLength"), label)
                assertEquals(1, rs.getInt("onboarded"), label)
            }
        }
    }

    @Test
    fun `la migration 13 vers 14 sur une base sans ligne de reglages ne casse rien`() = withDatabase { conn, db ->
        createV1(db)
        LunaisonDatabase.MIGRATIONS.filter { it.endVersion <= 13 }.forEach { step -> step.statements.forEach(db::execSQL) }
        LunaisonDatabase.MIGRATIONS.single { it.startVersion == 13 }.statements.forEach(db::execSQL)
        conn.query("SELECT COUNT(*) FROM settings") { rs -> rs.next(); assertEquals(0, rs.getInt(1)) }
    }

    @Test
    fun `la migration 14 vers 15 ajoute les choix de saisie vides sans rien modifier d'autre`() = withDatabase { conn, db ->
        createV1(db)
        LunaisonDatabase.MIGRATIONS.filter { it.endVersion <= 14 }.forEach { step -> step.statements.forEach(db::execSQL) }
        db.execSQL("INSERT INTO day_logs (date, flow, pain, symptoms, moods, note) VALUES ('2026-10-01', 'LIGHT', NULL, 'FATIGUE', '', 'Avant')")
        db.execSQL(
            "INSERT INTO settings (id, onboarded, ageGroup, lastPeriodStart, usualCycleLength, usualPeriodLength, " +
                "periodReminder, periodReminderDaysBefore, logReminder, logReminderTime, partnerName, partnerPhone, " +
                "partnerChannel, dismissedAlerts, trackOvulationSigns) VALUES (0, 1, 'ADULT', NULL, 31, NULL, 1, 2, 'EVENING', " +
                "'20:30', NULL, NULL, NULL, '', 1)",
        )

        val step = LunaisonDatabase.MIGRATIONS.single { it.startVersion == 14 && it.endVersion == 15 }
        step.statements.forEach(db::execSQL)

        conn.query("SELECT * FROM day_logs WHERE date = '2026-10-01'") { rs ->
            assertTrue(rs.next())
            assertEquals("FATIGUE", rs.getString("symptoms"))
            assertEquals("Avant", rs.getString("note"))
        }
        conn.query("SELECT * FROM settings WHERE id = 0") { rs ->
            assertTrue(rs.next())
            // Vide : toutes les sections suivent leurs valeurs par défaut, aucun choix n'est inventé.
            assertEquals("", rs.getString("logSections"))
            // Les autres colonnes n'ont pas bougé.
            assertEquals("ADULT", rs.getString("ageGroup"))
            assertEquals(31, rs.getInt("usualCycleLength"))
            assertEquals(1, rs.getInt("trackOvulationSigns"))
            assertEquals("USUAL", rs.getString("situation"))
        }
    }

    @Test
    fun `la migration 14 vers 15 sur une base sans ligne de reglages ne casse rien`() = withDatabase { conn, db ->
        createV1(db)
        LunaisonDatabase.MIGRATIONS.filter { it.endVersion <= 14 }.forEach { step -> step.statements.forEach(db::execSQL) }
        LunaisonDatabase.MIGRATIONS.single { it.startVersion == 14 }.statements.forEach(db::execSQL)
        conn.query("SELECT COUNT(*) FROM settings") { rs -> rs.next(); assertEquals(0, rs.getInt(1)) }
    }

    @Test
    fun `la migration 16 vers 17 ajoute le suivi du partage sans rien modifier d'autre`() = withDatabase { conn, db ->
        createV1(db)
        LunaisonDatabase.MIGRATIONS.filter { it.endVersion <= 16 }.forEach { step -> step.statements.forEach(db::execSQL) }
        db.execSQL(
            "INSERT INTO settings (id, onboarded, ageGroup, lastPeriodStart, usualCycleLength, usualPeriodLength, " +
                "periodReminder, periodReminderDaysBefore, logReminder, logReminderTime, partnerName, partnerPhone, " +
                "partnerChannel, dismissedAlerts, myShareName) VALUES (0, 1, 'ADULT', NULL, 30, NULL, 1, 2, 'EVENING', " +
                "'20:30', 'Alex', NULL, 'SIGNAL', '', 'Sam')",
        )

        LunaisonDatabase.MIGRATIONS.single { it.startVersion == 16 && it.endVersion == 17 }.statements.forEach(db::execSQL)

        conn.query("SELECT * FROM settings WHERE id = 0") { rs ->
            assertTrue(rs.next())
            // Aucun partage connu : le rappel de mise à jour ne s'affiche pas après la migration.
            assertNull(rs.getString("partnerSharedOn"))
            assertNull(rs.getString("partnerUpdateDismissed"))
            assertEquals("Alex", rs.getString("partnerName"))
            assertEquals("Sam", rs.getString("myShareName"))
            assertEquals(30, rs.getInt("usualCycleLength"))
        }
    }

    @Test
    fun `la migration 9 vers 10 ajoute le registre des profils sans toucher aux donnees`() = withDatabase { conn, db ->
        createV1(db)
        LunaisonDatabase.MIGRATIONS.filter { it.endVersion <= 9 }.forEach { step -> step.statements.forEach(db::execSQL) }
        db.execSQL("INSERT INTO day_logs (date, flow, pain, symptoms, moods, note) VALUES ('2026-10-01', 'MEDIUM', NULL, '', '', 'Avant')")
        assertTrue(!tables(conn).containsKey("profiles"))

        val step = LunaisonDatabase.MIGRATIONS.single { it.startVersion == 9 && it.endVersion == 10 }
        step.statements.forEach(db::execSQL)

        assertEquals(
            listOf("colorIndex INTEGER notnull=1 pk=0", "id TEXT notnull=1 pk=1", "name TEXT notnull=1 pk=0", "position INTEGER notnull=1 pk=0"),
            tables(conn).getValue("profiles"),
        )
        conn.query("SELECT COUNT(*) FROM profiles") { rs -> rs.next(); assertEquals(0, rs.getInt(1)) }
        conn.query("SELECT note FROM day_logs WHERE date = '2026-10-01'") { rs ->
            assertTrue(rs.next())
            assertEquals("Avant", rs.getString(1))
        }
        // Rejouer l'étape ne casse rien (CREATE TABLE IF NOT EXISTS).
        step.statements.forEach(db::execSQL)
    }

    @Test
    fun `la migration 10 vers 11 ajoute le mode grossesse et les codes PIN sans toucher aux reglages`() = withDatabase { conn, db ->
        createV1(db)
        LunaisonDatabase.MIGRATIONS.filter { it.endVersion <= 10 }.forEach { step -> step.statements.forEach(db::execSQL) }
        db.execSQL(
            "INSERT INTO settings (id, onboarded, ageGroup, lastPeriodStart, usualCycleLength, usualPeriodLength, " +
                "periodReminder, periodReminderDaysBefore, logReminder, logReminderTime, partnerName, partnerPhone, " +
                "partnerChannel, dismissedAlerts) VALUES (0, 1, 'ADULT', NULL, NULL, NULL, 1, 2, 'EVENING', " +
                "'20:30', NULL, NULL, NULL, '')",
        )

        val step = LunaisonDatabase.MIGRATIONS.single { it.startVersion == 10 && it.endVersion == 11 }
        step.statements.forEach(db::execSQL)

        conn.query("SELECT * FROM settings WHERE id = 0") { rs ->
            assertTrue(rs.next())
            assertEquals("ADULT", rs.getString("ageGroup"))
            assertEquals(0, rs.getInt("pregnancyMode"))
            assertNull(rs.getString("pregnancyLmpDate"))
            assertNull(rs.getString("decoyPinHash"))
            assertNull(rs.getString("wipePinHash"))
        }
    }

    @Test
    fun `le rappel persistant ajoute en v18 est conserve en v19`() = withDatabase { conn, db ->
        createV1(db)
        LunaisonDatabase.MIGRATIONS.filter { it.endVersion <= 17 }.forEach { step -> step.statements.forEach(db::execSQL) }
        db.execSQL(
            "INSERT INTO settings (id, onboarded, ageGroup, lastPeriodStart, usualCycleLength, usualPeriodLength, " +
                "periodReminder, periodReminderDaysBefore, logReminder, logReminderTime, partnerName, partnerPhone, " +
                "partnerChannel, dismissedAlerts, medicationReminder, medicationReminderTime, medicationLabel) " +
                "VALUES (0, 1, 'ADULT', NULL, 28, NULL, 1, 2, 'EVENING', '20:30', NULL, NULL, NULL, '', 1, '08:30', 'Pilule')",
        )

        LunaisonDatabase.MIGRATIONS.single { it.startVersion == 17 && it.endVersion == 18 }.statements.forEach(db::execSQL)

        conn.query("SELECT * FROM settings WHERE id = 0") { rs ->
            assertTrue(rs.next())
            assertEquals(0, rs.getInt("medicationReminderPersistent"))
            assertEquals(15, rs.getInt("medicationReminderRepeatMinutes"))
            assertEquals(1, rs.getInt("medicationReminder"))
            assertEquals("08:30", rs.getString("medicationReminderTime"))
            assertEquals("Pilule", rs.getString("medicationLabel"))
        }

        db.execSQL("UPDATE settings SET medicationReminderPersistent = 1, medicationReminderRepeatMinutes = 30 WHERE id = 0")
        LunaisonDatabase.MIGRATIONS.single { it.startVersion == 18 && it.endVersion == 19 }.statements.forEach(db::execSQL)
        conn.query("SELECT * FROM settings WHERE id = 0") { rs ->
            assertTrue(rs.next())
            assertEquals(1, rs.getInt("medicationReminderPersistent"))
            assertEquals(30, rs.getInt("medicationReminderRepeatMinutes"))
            assertNull(rs.getString("consultationPurpose"))
            assertNull(rs.getString("consultationQuestions"))
            assertNull(rs.getString("consultationNotes"))
        }
    }

    @Test
    fun `la migration 5 vers 6 ajoute le masquage de la demande d avis sans rien modifier d autre`() = withDatabase { conn, db ->
        createV1(db)
        LunaisonDatabase.MIGRATIONS.filter { it.endVersion <= 5 }.forEach { step -> step.statements.forEach(db::execSQL) }
        db.execSQL(
            "INSERT INTO settings (id, onboarded, ageGroup, lastPeriodStart, usualCycleLength, usualPeriodLength, " +
                "periodReminder, periodReminderDaysBefore, logReminder, logReminderTime, partnerName, partnerPhone, " +
                "partnerChannel, dismissedAlerts) VALUES (0, 1, 'ADULT', NULL, 0, NULL, 1, 2, 'EVENING', " +
                "'20:30', NULL, NULL, NULL, '')",
        )
        db.execSQL("UPDATE settings SET showFertility = 1, themePalette = 'SAGE', pinHash = 'pbkdf2\$aa\$bb', trackOvulationSigns = 1 WHERE id = 0")

        LunaisonDatabase.MIGRATIONS.single { it.startVersion == 5 && it.endVersion == 6 }.statements.forEach(db::execSQL)

        conn.query("SELECT * FROM settings WHERE id = 0") { rs ->
            assertTrue(rs.next())
            assertEquals(0, rs.getInt("reviewPromptDismissed"))
            assertEquals(1, rs.getInt("showFertility"))
            assertEquals("SAGE", rs.getString("themePalette"))
            assertEquals("pbkdf2\$aa\$bb", rs.getString("pinHash"))
            assertEquals(1, rs.getInt("trackOvulationSigns"))
        }
    }

    @Test
    fun `la migration 6 vers 7 ajoute les colonnes de suivi du jour avec leurs valeurs par defaut`() = withDatabase { conn, db ->
        createV1(db)
        LunaisonDatabase.MIGRATIONS.filter { it.endVersion <= 6 }.forEach { step -> step.statements.forEach(db::execSQL) }
        db.execSQL("INSERT INTO day_logs (date, flow, pain, symptoms, moods, note) VALUES ('2026-10-01', 'MEDIUM', NULL, '', '', 'Avant')")

        LunaisonDatabase.MIGRATIONS.single { it.startVersion == 6 && it.endVersion == 7 }.statements.forEach(db::execSQL)

        conn.query("SELECT * FROM day_logs WHERE date = '2026-10-01'") { rs ->
            assertTrue(rs.next())
            assertEquals("MEDIUM", rs.getString("flow"))
            assertEquals("Avant", rs.getString("note"))
            assertNull(rs.getString("pillStatus"))
            assertEquals("", rs.getString("medications"))
            assertNull(rs.getObject("weight"))
            assertEquals("", rs.getString("intimacy"))
            assertNull(rs.getString("libido"))
        }
    }

    @Test
    fun `la migration 7 vers 8 ajoute la date des fiches vides sans toucher aux reglages`() = withDatabase { conn, db ->
        createV1(db)
        LunaisonDatabase.MIGRATIONS.filter { it.endVersion <= 7 }.forEach { step -> step.statements.forEach(db::execSQL) }
        db.execSQL(
            "INSERT INTO settings (id, onboarded, ageGroup, lastPeriodStart, usualCycleLength, usualPeriodLength, " +
                "periodReminder, periodReminderDaysBefore, logReminder, logReminderTime, partnerName, partnerPhone, " +
                "partnerChannel, dismissedAlerts) VALUES (0, 1, 'ADULT', NULL, 31, NULL, 1, 2, 'EVENING', " +
                "'20:30', NULL, NULL, NULL, '')",
        )

        LunaisonDatabase.MIGRATIONS.single { it.startVersion == 7 && it.endVersion == 8 }.statements.forEach(db::execSQL)

        conn.query("SELECT * FROM settings WHERE id = 0") { rs ->
            assertTrue(rs.next())
            assertEquals("", rs.getString("articleLastShown"))
            assertEquals(31, rs.getInt("usualCycleLength"))
            assertEquals(0, rs.getInt("reviewPromptDismissed"))
        }
    }

    @Test
    fun `la migration 8 vers 9 desactive la fenetre fertile sans rien modifier d autre`() = withDatabase { conn, db ->
        createV1(db)
        LunaisonDatabase.MIGRATIONS.filter { it.endVersion <= 8 }.forEach { step -> step.statements.forEach(db::execSQL) }
        db.execSQL(
            "INSERT INTO settings (id, onboarded, ageGroup, lastPeriodStart, usualCycleLength, usualPeriodLength, " +
                "periodReminder, periodReminderDaysBefore, logReminder, logReminderTime, partnerName, partnerPhone, " +
                "partnerChannel, dismissedAlerts) VALUES (0, 1, 'ADULT', NULL, 30, NULL, 1, 2, 'EVENING', " +
                "'20:30', 'Alex', NULL, NULL, '')",
        )
        db.execSQL("UPDATE settings SET showFertility = 1, themePalette = 'OCEAN', myShareName = 'Sam', articleLastShown = 'cycle@2026-01-20' WHERE id = 0")

        val step = LunaisonDatabase.MIGRATIONS.single { it.startVersion == 8 && it.endVersion == 9 }
        step.statements.forEach(db::execSQL)

        conn.query("SELECT * FROM settings WHERE id = 0") { rs ->
            assertTrue(rs.next())
            assertEquals(0, rs.getInt("showFertility"))
            assertEquals("OCEAN", rs.getString("themePalette"))
            assertEquals("Sam", rs.getString("myShareName"))
            assertEquals("Alex", rs.getString("partnerName"))
            assertEquals("cycle@2026-01-20", rs.getString("articleLastShown"))
        }
        // Rejouer l'étape remet encore à zéro une valeur réactivée à la main.
        db.execSQL("UPDATE settings SET showFertility = 1 WHERE id = 0")
        step.statements.forEach(db::execSQL)
        conn.query("SELECT showFertility FROM settings WHERE id = 0") { rs ->
            assertTrue(rs.next())
            assertEquals(0, rs.getInt(1))
        }
    }

    @Test
    fun `la base migree correspond exactement au schema Room v19`() {
        val expected = withDatabase { conn, db ->
            createTablesSql(latestSchema).values.forEach(db::execSQL)
            tables(conn)
        }
        val migrated = withDatabase { conn, db ->
            createV1(db)
            migrateToLatest(db)
            tables(conn)
        }
        assertEquals(expected, migrated)
    }

    private fun migrateToLatest(db: SupportSQLiteDatabase) {
        val steps = LunaisonDatabase.MIGRATIONS
        // La chaîne couvre toutes les versions, sans trou ni doublon, jusqu'à la version courante.
        assertEquals((1..18).toList(), steps.map { it.startVersion })
        assertEquals((2..19).toList(), steps.map { it.endVersion })
        steps.forEach { step -> step.statements.forEach(db::execSQL) }
    }

    /** Schéma de la toute première version publiée. */
    private fun createV1(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `day_logs` (`date` TEXT NOT NULL, `flow` TEXT, `pain` TEXT, " +
                "`symptoms` TEXT NOT NULL, `moods` TEXT NOT NULL, `note` TEXT NOT NULL, PRIMARY KEY(`date`))",
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `settings` (`id` INTEGER NOT NULL, `onboarded` INTEGER NOT NULL, " +
                "`ageGroup` TEXT NOT NULL, `lastPeriodStart` TEXT, `usualCycleLength` INTEGER, " +
                "`usualPeriodLength` INTEGER, `periodReminder` INTEGER NOT NULL, " +
                "`periodReminderDaysBefore` INTEGER NOT NULL, `logReminder` TEXT NOT NULL, " +
                "`logReminderTime` TEXT NOT NULL, `partnerName` TEXT, `partnerPhone` TEXT, " +
                "`partnerChannel` TEXT, `dismissedAlerts` TEXT NOT NULL, PRIMARY KEY(`id`))",
        )
    }
}

// Outils partagés, sans Robolectric : SQLite JDBC derrière l'interface SupportSQLiteDatabase de Room.

internal fun <T> withDatabase(block: (Connection, SupportSQLiteDatabase) -> T): T =
    DriverManager.getConnection("jdbc:sqlite::memory:").use { conn -> block(conn, conn.asSupportDb()) }

private fun Connection.asSupportDb(): SupportSQLiteDatabase =
    Proxy.newProxyInstance(
        SupportSQLiteDatabase::class.java.classLoader,
        arrayOf(SupportSQLiteDatabase::class.java),
    ) { _, method, args ->
        when (method.name) {
            "execSQL" -> createStatement().use { it.execute(args[0] as String) }.let { null }
            else -> throw UnsupportedOperationException("Non simulé dans le test : ${method.name}")
        }
    } as SupportSQLiteDatabase

internal fun <T> Connection.query(sql: String, block: (java.sql.ResultSet) -> T): T =
    createStatement().use { stmt -> stmt.executeQuery(sql).use(block) }

/** Pour chaque table : (nom, type, NOT NULL, rang dans la clé primaire) de chaque colonne, triés par nom. */
internal fun tables(conn: Connection): Map<String, List<String>> {
    val names = conn.query("SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%' ORDER BY name") { rs ->
        buildList { while (rs.next()) add(rs.getString(1)) }
    }
    return names.associateWith { table ->
        conn.query("PRAGMA table_info(`$table`)") { rs ->
            buildList { while (rs.next()) add("${rs.getString("name")} ${rs.getString("type")} notnull=${rs.getInt("notnull")} pk=${rs.getInt("pk")}") }
        }.sorted()
    }
}

/** Les requêtes CREATE TABLE d'un schéma exporté par Room, par nom de table. */
internal fun createTablesSql(schema: File): Map<String, String> {
    assertTrue(schema.exists(), "Schéma Room absent : ${schema.path}. Lancer une compilation pour l'exporter.")
    val regex = Regex("\"tableName\":\\s*\"([^\"]+)\",\\s*\"createSql\":\\s*\"((?:[^\"\\\\]++|\\\\.)*+)\"")
    return regex.findAll(schema.readText()).associate { match ->
        val table = match.groupValues[1]
        table to match.groupValues[2].replace("\\\"", "\"").replace("\${TABLE_NAME}", table)
    }
}
