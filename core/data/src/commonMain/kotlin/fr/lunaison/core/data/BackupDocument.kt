package fr.lunaison.core.data

import fr.lunaison.core.model.Situation
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/*
 * Document JSON de la sauvegarde complète (contenu du fichier .pilmil avant chiffrement).
 * Il vit dans commonMain : la sérialisation se teste sur la JVM et se réutilisera sur iOS.
 *
 * {
 *   "format": "lunaison-backup",
 *   "version": 1,
 *   "schemaVersion": 11,
 *   "tables": { "day_logs": [ ... ], "settings": [ ... ] },
 *   "profiles": [ { "id": "k3x9a1bz", "name": "Léa", "colorIndex": 1, "position": 1, "tables": { ... } } ]
 * }
 *
 * `tables` reprend chaque table de la base Room du profil PRINCIPAL, colonne par colonne. Le code PIN (`pinHash`),
 * le code PIN leurre (`decoyPinHash`) et le code PIN d'effacement (`wipePinHash`) n'y figurent jamais. `profiles` (facultatif) contient les profils supplémentaires, chacun avec ses propres `tables`.
 *
 * Rétrocompatibilité : `version` reste à 1. Une ancienne sauvegarde (sans `profiles`) se restaure dans le profil
 * principal ; une sauvegarde récente relue par une ancienne version de l'appli restaure le profil principal
 * (les clés inconnues sont ignorées).
 */

/** Pourquoi une sauvegarde a été refusée. */
enum class BackupFailure {
    /** Pas du JSON, JSON tronqué, mauvais `format` ou données incohérentes. */
    INVALID,

    /** Document écrit par une version plus récente du format. */
    UNSUPPORTED_VERSION,
}

class BackupFormatException(val failure: BackupFailure, message: String) : Exception(message)

/** Un profil supplémentaire dans une sauvegarde : son registre et toutes les lignes de ses tables. */
data class BackupProfile(
    val id: String,
    val name: String,
    val colorIndex: Int,
    val position: Int,
    val logs: List<DayLogEntity>,
    val settings: SettingsEntity?,
)

/**
 * Ce qu'une sauvegarde contient : toutes les lignes de toutes les tables du profil principal et, si le document
 * les mentionne, les profils supplémentaires. [profiles] vaut null pour une ancienne sauvegarde (sans la clé).
 */
data class BackupContent(
    val logs: List<DayLogEntity>,
    val settings: SettingsEntity?,
    val profiles: List<BackupProfile>? = null,
)

data class BackupProfileOverview(val name: String, val daysCount: Int)

data class BackupOverview(
    val profiles: List<BackupProfileOverview>,
    val replacesAllProfiles: Boolean,
    val individual: Boolean = false,
)

object LunaisonBackup {
    const val FORMAT = "lunaison-backup"
    const val VERSION = 1

    /** Version du schéma Room au moment de l'écriture (information, pas une condition de lecture). */
    const val SCHEMA_VERSION = 19

    /** Les deux tables d'un profil ; les hachages des codes PIN (principal, leurre, effacement) ne sont jamais écrits. */
    private fun encodeTables(logsIn: List<DayLogEntity>, settingsIn: SettingsEntity?): Map<String, Any?> {
        val logs = logsIn.map { log ->
            linkedMapOf<String, Any?>(
                "date" to log.date,
                "flow" to log.flow,
                "pain" to log.pain,
                "symptoms" to log.symptoms,
                "moods" to log.moods,
                "note" to log.note,
                "medicationTaken" to log.medicationTaken,
                "mucus" to log.mucus,
                "basalTemperature" to log.basalTemperature,
                "pillStatus" to log.pillStatus,
                "medications" to log.medications,
                "weight" to log.weight,
                "intimacy" to log.intimacy,
                "libido" to log.libido,
                "tags" to log.tags,
            )
        }
        val settings = listOfNotNull(settingsIn).map { s ->
            linkedMapOf<String, Any?>(
                "id" to s.id,
                "onboarded" to s.onboarded,
                "ageGroup" to s.ageGroup,
                "lastPeriodStart" to s.lastPeriodStart,
                "usualCycleLength" to s.usualCycleLength,
                "usualPeriodLength" to s.usualPeriodLength,
                "periodReminder" to s.periodReminder,
                "periodReminderDaysBefore" to s.periodReminderDaysBefore,
                "logReminder" to s.logReminder,
                "logReminderTime" to s.logReminderTime,
                "partnerName" to s.partnerName,
                "partnerPhone" to s.partnerPhone,
                "partnerChannel" to s.partnerChannel,
                "dismissedAlerts" to s.dismissedAlerts,
                "recapSeen" to s.recapSeen,
                "medicationReminder" to s.medicationReminder,
                "medicationReminderTime" to s.medicationReminderTime,
                "medicationLabel" to s.medicationLabel,
                "pausePredictions" to s.pausePredictions,
                "showFertility" to s.showFertility,
                "themePalette" to s.themePalette,
                "followedPartnerSnapshot" to s.followedPartnerSnapshot,
                "myShareName" to s.myShareName,
                "trackOvulationSigns" to s.trackOvulationSigns,
                "irregularCyclesMode" to s.irregularCyclesMode,
                "reviewPromptDismissed" to s.reviewPromptDismissed,
                "articleLastShown" to s.articleLastShown,
                "pregnancyMode" to s.pregnancyMode,
                "pregnancyLmpDate" to s.pregnancyLmpDate,
                "discreetNotifications" to s.discreetNotifications,
                "country" to s.country,
                "protectionReminder" to s.protectionReminder,
                "tamponHours" to s.tamponHours,
                "cupHours" to s.cupHours,
                "padHours" to s.padHours,
                "postpartumSince" to s.postpartumSince,
                "postpartumReturnDismissed" to s.postpartumReturnDismissed,
                "situation" to s.situation,
                "logSections" to s.logSections,
                "showReadingSuggestions" to s.showReadingSuggestions,
                "suggestionLastShown" to s.suggestionLastShown,
                "partnerSharedOn" to s.partnerSharedOn,
                "partnerUpdateDismissed" to s.partnerUpdateDismissed,
                "medicationReminderPersistent" to s.medicationReminderPersistent,
                "medicationReminderRepeatMinutes" to s.medicationReminderRepeatMinutes,
                "consultationPurpose" to s.consultationPurpose,
                "consultationQuestions" to s.consultationQuestions,
                "consultationNotes" to s.consultationNotes,
            )
        }
        return linkedMapOf<String, Any?>("day_logs" to logs, "settings" to settings)
    }

    /** Écrit le document ; les hachages des codes PIN sont retirés des réglages. */
    fun encode(content: BackupContent): String = encode(content, FORMAT)

    // Une ancienne version doit refuser ce fichier plutôt que remplacer le profil principal.
    private const val PROFILE_FORMAT = "lunaison-profile"

    internal fun encodeProfile(content: BackupContent): String {
        require(content.profiles == null)
        return encode(content, PROFILE_FORMAT)
    }

    private fun encode(content: BackupContent, format: String): String {
        val document = linkedMapOf<String, Any?>(
            "format" to format,
            "version" to VERSION,
            "schemaVersion" to SCHEMA_VERSION,
            "tables" to encodeTables(content.logs, content.settings),
        )
        content.profiles?.let { profiles ->
            document["profiles"] = profiles.map { p ->
                linkedMapOf<String, Any?>(
                    "id" to p.id,
                    "name" to p.name,
                    "colorIndex" to p.colorIndex,
                    "position" to p.position,
                    "tables" to encodeTables(p.logs, p.settings),
                )
            }
        }
        return BackupJson.write(document)
    }

    /**
     * Lit et valide le document en entier avant de rendre quoi que ce soit : l'appelant ne modifie la base
     * qu'avec un contenu déjà vérifié.
     */
    fun decode(json: String): BackupContent = decode(json, FORMAT)

    internal fun decodeProfile(json: String): BackupContent {
        val content = decode(json, PROFILE_FORMAT)
        if (content.profiles != null) throw invalid("Plusieurs profils dans une copie individuelle")
        return content
    }

    fun overview(json: String, individual: Boolean? = null): BackupOverview {
        val root = parseDocument(json)
        val format = when (individual) {
            true -> PROFILE_FORMAT
            false -> FORMAT
            null -> root["format"].takeIf { it == FORMAT || it == PROFILE_FORMAT } as? String
                ?: throw invalid("Ce fichier n'est pas une sauvegarde Lunaison")
        }
        val content = decode(root, format)
        if (format == PROFILE_FORMAT && content.profiles != null) {
            throw invalid("Plusieurs profils dans une copie individuelle")
        }
        val name = content.settings?.myShareName?.let(Profile::cleanName) ?: Profile.defaultMainName()
        val primary = BackupProfileOverview(name, content.logs.size)
        val additional = content.profiles.orEmpty().sortedBy { it.position }.map {
            BackupProfileOverview(it.name, it.logs.size)
        }
        return BackupOverview(listOf(primary) + additional, replacesAllProfiles = content.profiles != null, individual = format == PROFILE_FORMAT)
    }

    private fun decode(json: String, format: String): BackupContent = decode(parseDocument(json), format)

    private fun parseDocument(json: String): Map<*, *> {
        val parsed = try {
            BackupJson.parse(json)
        } catch (e: BackupJson.ParseException) {
            throw invalid("JSON illisible ou tronqué : ${e.message}")
        }
        return parsed as? Map<*, *> ?: throw invalid("Le document n'est pas un objet JSON")
    }

    private fun decode(root: Map<*, *>, format: String): BackupContent {
        if (root["format"] != format) throw invalid("Ce fichier n'est pas une sauvegarde Lunaison")
        val version = (root["version"] as? BackupJson.Number)?.asInt() ?: throw invalid("Version absente")
        if (version != VERSION) {
            throw BackupFormatException(BackupFailure.UNSUPPORTED_VERSION, "Version de sauvegarde inconnue : $version")
        }
        val tables = root["tables"] as? Map<*, *> ?: throw invalid("Tables absentes")
        val (logs, settings) = decodeTables(tables)
        val profiles = when (val rows = root["profiles"]) {
            null -> null
            is List<*> -> decodeProfiles(rows)
            else -> throw invalid("Champ profiles invalide")
        }
        return BackupContent(logs, settings, profiles)
    }

    private fun decodeTables(tables: Map<*, *>): Pair<List<DayLogEntity>, SettingsEntity?> {
        val logRows = tables["day_logs"] as? List<*> ?: throw invalid("Table day_logs absente")
        val settingsRows = tables["settings"] as? List<*> ?: throw invalid("Table settings absente")
        if (settingsRows.size > 1) throw invalid("La table settings n'a qu'une ligne")

        val logs = logRows.map { row -> Row(row as? Map<*, *> ?: throw invalid("Ligne day_logs invalide")).toLog() }
        if (logs.map { it.date }.toSet().size != logs.size) throw invalid("Dates en double dans day_logs")
        val settings = settingsRows.firstOrNull()?.let { Row(it as? Map<*, *> ?: throw invalid("Ligne settings invalide")).toSettings() }
        return logs to settings
    }

    /** Les identifiants servent de noms de fichiers : un identifiant douteux, en double ou trop de profils refuse le document. */
    private fun decodeProfiles(rows: List<*>): List<BackupProfile> {
        if (rows.size > Profile.MAX_PROFILES - 1) throw invalid("Trop de profils dans la sauvegarde")
        val profiles = rows.map { raw ->
            val map = raw as? Map<*, *> ?: throw invalid("Profil invalide")
            val row = Row(map)
            val id = row.string("id")
            if (!Profile.isValidSecondaryId(id)) throw invalid("Identifiant de profil invalide")
            val name = Profile.cleanName(row.string("name")) ?: throw invalid("Prénom de profil vide")
            val tables = map["tables"] as? Map<*, *> ?: throw invalid("Tables du profil absentes")
            val (logs, settings) = decodeTables(tables)
            BackupProfile(id, name, row.int("colorIndex"), row.int("position"), logs, settings)
        }
        if (profiles.map { it.id }.toSet().size != profiles.size) throw invalid("Profils en double dans la sauvegarde")
        return profiles
    }

    private fun invalid(message: String) = BackupFormatException(BackupFailure.INVALID, message)

    private class Row(private val map: Map<*, *>) {
        fun string(key: String): String = map[key] as? String ?: throw invalid("Champ $key manquant ou invalide")
        fun stringOrNull(key: String): String? = when (val v = map[key]) {
            null -> null
            is String -> v
            else -> throw invalid("Champ $key invalide")
        }
        fun bool(key: String): Boolean = map[key] as? Boolean ?: throw invalid("Champ $key manquant ou invalide")
        /** Booléen facultatif : une ancienne sauvegarde n'a pas la clé, on prend alors la valeur par défaut. */
        fun boolOr(key: String, default: Boolean): Boolean = when (val v = map[key]) {
            null -> default
            is Boolean -> v
            else -> throw invalid("Champ $key invalide")
        }
        fun int(key: String): Int = (map[key] as? BackupJson.Number)?.asInt() ?: throw invalid("Champ $key manquant ou invalide")
        fun intOrNull(key: String): Int? = when (val v = map[key]) {
            null -> null
            is BackupJson.Number -> v.asInt() ?: throw invalid("Champ $key invalide")
            else -> throw invalid("Champ $key invalide")
        }
        fun floatOrNull(key: String): Float? = when (val v = map[key]) {
            null -> null
            is BackupJson.Number -> v.asFloat() ?: throw invalid("Champ $key invalide")
            else -> throw invalid("Champ $key invalide")
        }
        fun dateOrNull(key: String): String? = stringOrNull(key)?.also { checkDate(key, it) }
        fun checkDate(key: String, value: String) {
            runCatching { LocalDate.parse(value) }.getOrNull() ?: throw invalid("Date invalide dans $key")
        }

        fun toLog(): DayLogEntity {
            val date = string("date").also { checkDate("date", it) }
            return DayLogEntity(
                date = date,
                flow = stringOrNull("flow"),
                pain = stringOrNull("pain"),
                symptoms = string("symptoms"),
                moods = string("moods"),
                note = string("note"),
                medicationTaken = bool("medicationTaken"),
                mucus = stringOrNull("mucus"),
                basalTemperature = floatOrNull("basalTemperature"),
                pillStatus = stringOrNull("pillStatus"),
                medications = string("medications"),
                weight = floatOrNull("weight"),
                intimacy = string("intimacy"),
                libido = stringOrNull("libido"),
                // Absent des sauvegardes écrites avant la version 13 du schéma.
                tags = stringOrNull("tags") ?: "",
            )
        }

        fun toSettings(): SettingsEntity {
            val reminderTime = string("logReminderTime").also { checkTime("logReminderTime", it) }
            val medicationTime = string("medicationReminderTime").also { checkTime("medicationReminderTime", it) }
            return SettingsEntity(
                id = 0,
                onboarded = bool("onboarded"),
                ageGroup = string("ageGroup"),
                lastPeriodStart = dateOrNull("lastPeriodStart"),
                usualCycleLength = intOrNull("usualCycleLength"),
                usualPeriodLength = intOrNull("usualPeriodLength"),
                periodReminder = bool("periodReminder"),
                periodReminderDaysBefore = int("periodReminderDaysBefore"),
                logReminder = string("logReminder"),
                logReminderTime = reminderTime,
                partnerName = stringOrNull("partnerName"),
                partnerPhone = stringOrNull("partnerPhone"),
                partnerChannel = stringOrNull("partnerChannel"),
                dismissedAlerts = string("dismissedAlerts"),
                recapSeen = dateOrNull("recapSeen"),
                medicationReminder = bool("medicationReminder"),
                medicationReminderTime = medicationTime,
                medicationLabel = string("medicationLabel"),
                pausePredictions = bool("pausePredictions"),
                showFertility = bool("showFertility"),
                themePalette = string("themePalette"),
                pinHash = null,
                decoyPinHash = null,
                wipePinHash = null,
                followedPartnerSnapshot = stringOrNull("followedPartnerSnapshot"),
                myShareName = string("myShareName"),
                trackOvulationSigns = bool("trackOvulationSigns"),
                irregularCyclesMode = bool("irregularCyclesMode"),
                reviewPromptDismissed = bool("reviewPromptDismissed"),
                articleLastShown = stringOrNull("articleLastShown") ?: "",
                pregnancyMode = boolOr("pregnancyMode", false),
                pregnancyLmpDate = dateOrNull("pregnancyLmpDate"),
                biometricUnlock = false,
                // Absent des sauvegardes écrites avant la version 10 du schéma.
                discreetNotifications = map["discreetNotifications"] as? Boolean ?: false,
                country = stringOrNull("country") ?: "",
                protectionReminder = boolOr("protectionReminder", false),
                tamponHours = intOrNull("tamponHours") ?: 6,
                cupHours = intOrNull("cupHours") ?: 6,
                padHours = intOrNull("padHours") ?: 6,
                postpartumSince = dateOrNull("postpartumSince"),
                postpartumReturnDismissed = dateOrNull("postpartumReturnDismissed"),
                // Absente des sauvegardes écrites avant la version 14 (ou valeur inconnue) : déduite des drapeaux.
                situation = stringOrNull("situation")?.takeIf { Situation.fromName(it) != null }
                    ?: Situation.infer(
                        pregnancyMode = boolOr("pregnancyMode", false),
                        pausePredictions = bool("pausePredictions"),
                        irregularCyclesMode = bool("irregularCyclesMode"),
                        hasPostpartumDate = dateOrNull("postpartumSince") != null,
                    ).name,
                // Absent des sauvegardes écrites avant la version 15 : valeurs par défaut. Les jetons inconnus sont ignorés à la lecture.
                logSections = stringOrNull("logSections") ?: "",
                showReadingSuggestions = boolOr("showReadingSuggestions", default = true),
                suggestionLastShown = stringOrNull("suggestionLastShown") ?: "",
                // Absents des sauvegardes écrites avant la version 17 : aucun partage connu.
                partnerSharedOn = dateOrNull("partnerSharedOn")?.toString(),
                partnerUpdateDismissed = dateOrNull("partnerUpdateDismissed")?.toString(),
                // Absents des sauvegardes écrites avant la version 18 : rappel persistant désactivé, relance 15 min.
                medicationReminderPersistent = boolOr("medicationReminderPersistent", false),
                medicationReminderRepeatMinutes = (intOrNull("medicationReminderRepeatMinutes") ?: 15).coerceIn(0, 120),
                consultationPurpose = stringOrNull("consultationPurpose"),
                consultationQuestions = stringOrNull("consultationQuestions"),
                consultationNotes = stringOrNull("consultationNotes"),
            )
        }

        private fun checkTime(key: String, value: String) {
            runCatching { LocalTime.parse(value) }.getOrNull() ?: throw invalid("Heure invalide dans $key")
        }
    }
}

/**
 * Lecteur et écrivain JSON minimal (pas de dépendance de sérialisation dans le projet).
 * Les objets deviennent des `Map`, les tableaux des `List`, les nombres des [Number] gardant leur texte.
 */
private object BackupJson {
    class ParseException(message: String) : Exception(message)

    /** Nombre JSON : le texte d'origine est conservé pour ne rien arrondir avant de savoir si on veut un `Int` ou un `Float`. */
    class Number(private val text: String) {
        fun asInt(): Int? = text.toIntOrNull()
        fun asFloat(): Float? = text.toFloatOrNull()?.takeIf { !it.isNaN() && !it.isInfinite() }
    }

    private const val MAX_DEPTH = 32

    fun write(value: Any?): String = buildString { writeValue(value) }

    private fun StringBuilder.writeValue(value: Any?) {
        when (value) {
            null -> append("null")
            is Boolean -> append(value.toString())
            is Int -> append(value.toString())
            is Float -> append(if (value.isNaN() || value.isInfinite()) "null" else value.toString())
            is String -> writeString(value)
            is Map<*, *> -> {
                append('{')
                var first = true
                for ((k, v) in value) {
                    if (!first) append(',')
                    first = false
                    writeString(k as String)
                    append(':')
                    writeValue(v)
                }
                append('}')
            }
            is List<*> -> {
                append('[')
                value.forEachIndexed { i, v ->
                    if (i > 0) append(',')
                    writeValue(v)
                }
                append(']')
            }
            else -> error("Type non pris en charge : ${value::class}")
        }
    }

    private fun StringBuilder.writeString(s: String) {
        append('"')
        for (c in s) {
            when {
                c == '"' -> append("\\\"")
                c == '\\' -> append("\\\\")
                c == '\n' -> append("\\n")
                c == '\r' -> append("\\r")
                c == '\t' -> append("\\t")
                c < ' ' -> append("\\u").append(c.code.toString(16).padStart(4, '0'))
                else -> append(c)
            }
        }
        append('"')
    }

    fun parse(text: String): Any? {
        val parser = Parser(text)
        val value = parser.readValue(0)
        parser.skipWhitespace()
        if (!parser.atEnd()) throw ParseException("texte après la fin du document")
        return value
    }

    private class Parser(private val s: String) {
        private var i = 0

        fun atEnd() = i >= s.length

        fun skipWhitespace() {
            while (i < s.length && (s[i] == ' ' || s[i] == '\n' || s[i] == '\r' || s[i] == '\t')) i++
        }

        private fun peek(): Char {
            if (i >= s.length) throw ParseException("fin de document inattendue")
            return s[i]
        }

        private fun expect(c: Char) {
            if (peek() != c) throw ParseException("« $c » attendu à la position $i")
            i++
        }

        fun readValue(depth: Int): Any? {
            if (depth > MAX_DEPTH) throw ParseException("imbrication trop profonde")
            skipWhitespace()
            return when (val c = peek()) {
                '{' -> readObject(depth)
                '[' -> readArray(depth)
                '"' -> readString()
                't' -> literal("true", true)
                'f' -> literal("false", false)
                'n' -> literal("null", null)
                else -> if (c == '-' || c in '0'..'9') readNumber() else throw ParseException("caractère inattendu à la position $i")
            }
        }

        private fun literal(word: String, value: Any?): Any? {
            if (!s.startsWith(word, i)) throw ParseException("valeur inconnue à la position $i")
            i += word.length
            return value
        }

        private fun readObject(depth: Int): Map<String, Any?> {
            expect('{')
            val map = linkedMapOf<String, Any?>()
            skipWhitespace()
            if (peek() == '}') { i++; return map }
            while (true) {
                skipWhitespace()
                val key = readString()
                skipWhitespace()
                expect(':')
                map[key] = readValue(depth + 1)
                skipWhitespace()
                when (peek()) {
                    ',' -> i++
                    '}' -> { i++; return map }
                    else -> throw ParseException("« , » ou « } » attendu à la position $i")
                }
            }
        }

        private fun readArray(depth: Int): List<Any?> {
            expect('[')
            val list = mutableListOf<Any?>()
            skipWhitespace()
            if (peek() == ']') { i++; return list }
            while (true) {
                list += readValue(depth + 1)
                skipWhitespace()
                when (peek()) {
                    ',' -> i++
                    ']' -> { i++; return list }
                    else -> throw ParseException("« , » ou « ] » attendu à la position $i")
                }
            }
        }

        private fun readString(): String {
            expect('"')
            val out = StringBuilder()
            while (true) {
                val c = peek()
                i++
                when (c) {
                    '"' -> return out.toString()
                    '\\' -> {
                        when (val e = peek()) {
                            '"', '\\', '/' -> out.append(e)
                            'n' -> out.append('\n')
                            'r' -> out.append('\r')
                            't' -> out.append('\t')
                            'b' -> out.append('\b')
                            'f' -> out.append('\u000C')
                            'u' -> {
                                if (i + 5 > s.length) throw ParseException("séquence \\u tronquée")
                                val code = s.substring(i + 1, i + 5).toIntOrNull(16) ?: throw ParseException("séquence \\u invalide")
                                out.append(code.toChar())
                                i += 4
                            }
                            else -> throw ParseException("séquence d'échappement inconnue à la position $i")
                        }
                        i++
                    }
                    else -> {
                        if (c < ' ') throw ParseException("caractère de contrôle dans une chaîne")
                        out.append(c)
                    }
                }
            }
        }

        private fun readNumber(): Number {
            val start = i
            if (s[i] == '-') i++
            while (i < s.length && (s[i] in '0'..'9' || s[i] == '.' || s[i] == 'e' || s[i] == 'E' || s[i] == '+' || s[i] == '-')) i++
            val text = s.substring(start, i)
            if (text.toDoubleOrNull() == null) throw ParseException("nombre invalide à la position $start")
            return Number(text)
        }
    }
}
