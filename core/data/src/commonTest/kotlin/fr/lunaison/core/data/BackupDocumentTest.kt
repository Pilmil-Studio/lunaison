package fr.lunaison.core.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Données fabriquées. Toutes les colonnes de chaque table sont renseignées, pour qu'un oubli se voie. */
class BackupDocumentTest {

    private val logs = listOf(
        DayLogEntity(
            date = "2026-02-03",
            flow = "HEAVY",
            pain = "MODERATE",
            symptoms = "CRAMPS,FATIGUE",
            moods = "CALM,SENSITIVE",
            note = "Essai \"guillemets\", barre \\ et\nsaut de ligne ; accents é ï œ, emoji 🌙, tab\t.",
            medicationTaken = true,
            mucus = "EGG_WHITE",
            basalTemperature = 36.6f,
            pillStatus = "TAKEN",
            medications = "SUPPLEMENT",
            weight = 61.5f,
            intimacy = "PROTECTED",
            libido = "HIGH",
        ),
        DayLogEntity(
            date = "2026-02-04",
            flow = null, pain = null, symptoms = "", moods = "", note = "",
            medicationTaken = false, mucus = null, basalTemperature = null, pillStatus = null,
            medications = "", weight = null, intimacy = "", libido = null,
        ),
    )

    private val settings = SettingsEntity(
        id = 0,
        onboarded = true,
        ageGroup = "ADULT",
        lastPeriodStart = "2026-02-03",
        usualCycleLength = 29,
        usualPeriodLength = 5,
        periodReminder = true,
        periodReminderDaysBefore = 2,
        logReminder = "DAILY",
        logReminderTime = "21:15",
        partnerName = "Alex",
        partnerPhone = "0600000000",
        partnerChannel = "SIGNAL",
        dismissedAlerts = "IRREGULAR@2026-01-10",
        recapSeen = "2026-01-05",
        medicationReminder = true,
        medicationReminderTime = "08:30",
        medicationLabel = "Pilule",
        pausePredictions = true,
        showFertility = true,
        themePalette = "SAGE",
        pinHash = "pbkdf2\$aa\$bb",
        followedPartnerSnapshot = "opaque-snapshot-value",
        myShareName = "Camille",
        trackOvulationSigns = true,
        irregularCyclesMode = true,
        reviewPromptDismissed = true,
        articleLastShown = "spm@2026-02-01,cycle@2026-01-20",
        pregnancyMode = true,
        pregnancyLmpDate = "2026-01-20",
        decoyPinHash = "pbkdf2\$cc\$dd",
        wipePinHash = "pbkdf2\$ee\$ff",
        situation = "PREGNANT",
        logSections = "mucus,-intimacy,weight",
    )

    /** Ce que la sauvegarde ne contient jamais : les trois empreintes de codes PIN. */
    private fun SettingsEntity.withoutPins() = copy(pinHash = null, decoyPinHash = null, wipePinHash = null)

    @Test
    fun `aller-retour retrouve toutes les tables sans le code PIN`() {
        val json = LunaisonBackup.encode(BackupContent(logs, settings))
        assertTrue(json.contains("\"format\":\"lunaison-backup\""))
        assertTrue(json.contains("\"version\":1"))
        assertFalse(json.contains("pinHash"))
        assertFalse(json.contains("decoyPinHash"))
        assertFalse(json.contains("wipePinHash"))
        assertFalse(json.contains("pbkdf2"))

        val back = LunaisonBackup.decode(json)
        assertEquals(logs, back.logs)
        assertEquals(settings.withoutPins(), back.settings)
    }

    @Test
    fun `aperçu de la sauvegarde complète avec profils proches et nombre de jours`() {
        val content = BackupContent(logs, settings.copy(myShareName = "Camille"), listOf(
            BackupProfile("camille2", "Camilla", 1, 1, emptyList(), null),
        ))
        val overview = LunaisonBackup.overview(LunaisonBackup.encode(content), individual = false)

        assertTrue(overview.replacesAllProfiles)
        assertEquals(
            listOf(BackupProfileOverview("Camille", logs.size), BackupProfileOverview("Camilla", 0)),
            overview.profiles,
        )
    }

    @Test
    fun `aperçu individuel valide le format et une ancienne sauvegarde conserve les autres profils`() {
        val content = BackupContent(logs, settings.copy(myShareName = "Camilla"))
        val individual = LunaisonBackup.encodeProfile(content)
        val legacy = LunaisonBackup.encode(content)

        assertEquals(listOf(BackupProfileOverview("Camilla", logs.size)), LunaisonBackup.overview(individual, true).profiles)
        assertTrue(LunaisonBackup.overview(individual).individual)
        assertFalse(LunaisonBackup.overview(legacy).individual)
        assertFalse(LunaisonBackup.overview(legacy, false).replacesAllProfiles)
        assertTrue(LunaisonBackup.overview(LunaisonBackup.encode(content.copy(profiles = emptyList())), false).replacesAllProfiles)
        assertFailsWith<BackupFormatException> { LunaisonBackup.overview(individual, false) }
        assertFailsWith<BackupFormatException> { LunaisonBackup.overview(legacy, true) }
    }

    @Test
    fun `sauvegarde sans reglages`() {
        val back = LunaisonBackup.decode(LunaisonBackup.encode(BackupContent(emptyList(), null)))
        assertTrue(back.logs.isEmpty())
        assertNull(back.settings)
    }

    @Test
    fun `une version inconnue est refusee`() {
        val json = LunaisonBackup.encode(BackupContent(logs, settings)).replace("\"version\":1", "\"version\":2")
        val e = assertFailsWith<BackupFormatException> { LunaisonBackup.decode(json) }
        assertEquals(BackupFailure.UNSUPPORTED_VERSION, e.failure)
    }

    @Test
    fun `une sauvegarde v7 sans articleLastShown reste importable`() {
        val v8Json = LunaisonBackup.encode(BackupContent(logs, settings))
        val v7Json = v8Json
            .replace("\"schemaVersion\":${LunaisonBackup.SCHEMA_VERSION}", "\"schemaVersion\":7")
            .replace(",\"articleLastShown\":\"spm@2026-02-01,cycle@2026-01-20\"", "")
        val back = LunaisonBackup.decode(v7Json)
        assertEquals("", back.settings?.articleLastShown)
    }

    @Test
    fun `le mode grossesse est sauvegarde et une ancienne sauvegarde le lit desactive`() {
        val json = LunaisonBackup.encode(BackupContent(logs, settings))
        val back = LunaisonBackup.decode(json).settings
        assertEquals(true, back?.pregnancyMode)
        assertEquals("2026-01-20", back?.pregnancyLmpDate)

        val old = json
            .replace(",\"pregnancyMode\":true", "")
            .replace(",\"pregnancyLmpDate\":\"2026-01-20\"", "")
        val oldBack = LunaisonBackup.decode(old).settings
        assertEquals(false, oldBack?.pregnancyMode)
        assertNull(oldBack?.pregnancyLmpDate)
    }

    @Test
    fun `la situation est sauvegardee et relue telle quelle`() {
        val json = LunaisonBackup.encode(BackupContent(logs, settings.copy(situation = "UNSPECIFIED")))
        assertTrue(json.contains("\"situation\":\"UNSPECIFIED\""))
        assertEquals("UNSPECIFIED", LunaisonBackup.decode(json).settings?.situation)
    }

    @Test
    fun `une sauvegarde sans situation la deduit des drapeaux`() {
        fun decodeWithout(entity: SettingsEntity): String? {
            val json = LunaisonBackup.encode(BackupContent(logs, entity)).replace(",\"situation\":\"${entity.situation}\"", "")
            assertFalse(json.contains("situation"))
            return LunaisonBackup.decode(json).settings?.situation
        }
        val base = settings.copy(pregnancyMode = false, pausePredictions = false, irregularCyclesMode = false, pregnancyLmpDate = null)
        assertEquals("USUAL", decodeWithout(base))
        assertEquals("IRREGULAR", decodeWithout(base.copy(irregularCyclesMode = true)))
        assertEquals("CONTINUOUS_CONTRACEPTION", decodeWithout(base.copy(pausePredictions = true)))
        assertEquals("POSTPARTUM", decodeWithout(base.copy(pausePredictions = true, postpartumSince = "2026-03-01")))
        assertEquals("PREGNANT", decodeWithout(base.copy(pausePredictions = true, pregnancyMode = true, pregnancyLmpDate = "2026-01-20")))
    }

    @Test
    fun `une situation inconnue est remplacee par celle des drapeaux`() {
        val json = LunaisonBackup.encode(BackupContent(logs, settings)).replace("\"situation\":\"PREGNANT\"", "\"situation\":\"AUTRE\"")
        assertEquals("PREGNANT", LunaisonBackup.decode(json).settings?.situation)
    }

    @Test
    fun `les choix de saisie sont sauvegardes et relus tels quels`() {
        val json = LunaisonBackup.encode(BackupContent(logs, settings))
        assertTrue(json.contains("\"logSections\":\"mucus,-intimacy,weight\""))
        assertEquals("mucus,-intimacy,weight", LunaisonBackup.decode(json).settings?.logSections)
    }

    @Test
    fun `une sauvegarde d avant la version 15 sans choix de saisie reste importable avec les valeurs par defaut`() {
        val json = LunaisonBackup.encode(BackupContent(logs, settings))
            .replace("\"schemaVersion\":${LunaisonBackup.SCHEMA_VERSION}", "\"schemaVersion\":14")
            .replace(",\"logSections\":\"mucus,-intimacy,weight\"", "")
        assertFalse(json.contains("logSections"))
        val back = LunaisonBackup.decode(json)
        assertEquals("", back.settings?.logSections)
        // Le reste des réglages est lu comme avant.
        assertEquals(settings.copy(logSections = "").withoutPins(), back.settings)
    }

    @Test
    fun `les suggestions masquees et leur historique survivent a une restauration`() {
        val history = "spm@2026-03-05"
        val entity = settings.copy(showReadingSuggestions = false, suggestionLastShown = history)
        val json = LunaisonBackup.encode(BackupContent(logs, entity))
        assertEquals(entity.withoutPins(), LunaisonBackup.decode(json).settings)

        val olderJson = json
            .replace(",\"showReadingSuggestions\":false", "")
            .replace(",\"suggestionLastShown\":\"$history\"", "")
        assertEquals(settings.withoutPins(), LunaisonBackup.decode(olderJson).settings)
    }

    @Test
    fun `la version du schema ecrite est la 19`() {
        assertEquals(19, LunaisonBackup.SCHEMA_VERSION)
        assertTrue(LunaisonBackup.encode(BackupContent(logs, settings)).contains("\"schemaVersion\":19"))
    }

    @Test
    fun `le rappel persistant est sauvegarde et une ancienne sauvegarde le lit desactive`() {
        val persistent = settings.copy(medicationReminderPersistent = true, medicationReminderRepeatMinutes = 30)
        val json = LunaisonBackup.encode(BackupContent(logs, persistent))
        val back = LunaisonBackup.decode(json).settings
        assertEquals(true, back?.medicationReminderPersistent)
        assertEquals(30, back?.medicationReminderRepeatMinutes)

        val older = json
            .replace(",\"medicationReminderPersistent\":true", "")
            .replace(",\"medicationReminderRepeatMinutes\":30", "")
        val olderBack = LunaisonBackup.decode(older).settings
        assertEquals(false, olderBack?.medicationReminderPersistent)
        assertEquals(15, olderBack?.medicationReminderRepeatMinutes)
    }

    @Test
    fun `un JSON tronque est refuse a chaque longueur`() {
        val json = LunaisonBackup.encode(BackupContent(logs, settings))
        for (len in listOf(0, 1, 10, json.length / 3, json.length / 2, json.length - 20, json.length - 1)) {
            val e = assertFailsWith<BackupFormatException>("longueur $len") { LunaisonBackup.decode(json.substring(0, len)) }
            assertEquals(BackupFailure.INVALID, e.failure)
        }
    }

    @Test
    fun `un autre format ou des donnees incoherentes sont refuses`() {
        val good = LunaisonBackup.encode(BackupContent(logs, settings))
        val bad = listOf(
            "[]",
            "{}",
            good.replace("lunaison-backup", "autre-chose"),
            good.replace("\"date\":\"2026-02-03\"", "\"date\":\"pas-une-date\""),
            good.replace("\"logReminderTime\":\"21:15\"", "\"logReminderTime\":\"minuit\""),
            good.replace("\"onboarded\":true", "\"onboarded\":\"oui\""),
            "{\"format\":\"lunaison-backup\",\"version\":1,\"tables\":{\"day_logs\":{},\"settings\":[]}}",
            "{\"format\":\"lunaison-backup\",\"version\":1,\"tables\":{\"day_logs\":[],\"settings\":{}}}",
            "{\"format\":\"lunaison-backup\",\"version\":1,\"tables\":{\"day_logs\":[42],\"settings\":[]}}",
            "{\"format\":\"lunaison-backup\",\"version\":1,\"tables\":{\"day_logs\":[{\"date\":\"2026-02-03\",\"flow\":null,\"pain\":null,\"symptoms\":\"\",\"moods\":\"\",\"note\":\"\",\"medicationTaken\":false,\"mucus\":null,\"basalTemperature\":\"chaud\",\"pillStatus\":null,\"medications\":\"\",\"weight\":null,\"intimacy\":\"\",\"libido\":null}],\"settings\":[]}}",
            "[".repeat(40) + "]".repeat(40),
            good + "garbage",
        )
        bad.forEach { json ->
            val e = assertFailsWith<BackupFormatException>(json.take(60)) { LunaisonBackup.decode(json) }
            assertEquals(BackupFailure.INVALID, e.failure)
        }
    }

    @Test
    fun `echappements unicode et valeurs limites sont preserves`() {
        val tricky = DayLogEntity(
            date = "2026-03-01",
            flow = null,
            pain = null,
            symptoms = "",
            moods = "",
            note = "Ctrl:\b\u000C\r\t\"\\ et unicode \u00E9\u20AC",
            medicationTaken = false,
            mucus = null,
            basalTemperature = 37.25f,
            pillStatus = null,
            medications = "",
            weight = 54.0f,
            intimacy = "",
            libido = null,
        )
        val json = LunaisonBackup.encode(BackupContent(listOf(tricky), null))
        val back = LunaisonBackup.decode(json)
        assertEquals(listOf(tricky), back.logs)
    }

    private val secondProfile = BackupProfile(
        id = "lea8k2x1",
        name = "Léa",
        colorIndex = 1,
        position = 1,
        logs = listOf(logs[0].copy(date = "2026-02-10", note = "Chez Léa")),
        settings = settings.copy(ageGroup = "UNDER_18", myShareName = "Léa", partnerName = null, partnerPhone = null, partnerChannel = null),
    )

    @Test
    fun `aller-retour avec profils supplementaires`() {
        val other = BackupProfile("zoe00001", "Zoé", 2, 2, emptyList(), null)
        val json = LunaisonBackup.encode(BackupContent(logs, settings, listOf(secondProfile, other)))
        assertTrue(json.contains("\"version\":1"))
        assertFalse(json.contains("pinHash"))

        val back = LunaisonBackup.decode(json)
        assertEquals(logs, back.logs)
        assertEquals(settings.withoutPins(), back.settings)
        assertEquals(listOf(secondProfile.copy(settings = secondProfile.settings?.withoutPins()), other), back.profiles)
    }

    @Test
    fun `une ancienne sauvegarde sans profils se lit comme profil principal seul`() {
        val legacy = LunaisonBackup.encode(BackupContent(logs, settings))
        assertFalse(legacy.contains("profiles"))
        val back = LunaisonBackup.decode(legacy)
        assertNull(back.profiles)
        assertEquals(logs, back.logs)
    }

    @Test
    fun `une sauvegarde avec profils reste lisible par un lecteur qui les ignore`() {
        // Un lecteur de l'ancien format ne lit que `tables` : la clé `profiles` est en plus, au premier niveau.
        val json = LunaisonBackup.encode(BackupContent(logs, settings, listOf(secondProfile)))
        val withoutProfiles = json.substring(0, json.indexOf(",\"profiles\":")) + "}"
        val back = LunaisonBackup.decode(withoutProfiles)
        assertEquals(logs, back.logs)
        assertNull(back.profiles)
    }

    @Test
    fun `des profils douteux sont refuses`() {
        fun encodeWith(vararg profiles: BackupProfile) = LunaisonBackup.encode(BackupContent(logs, settings, profiles.toList()))
        val bad = listOf(
            encodeWith(secondProfile.copy(id = "main")),
            encodeWith(secondProfile.copy(id = "../../etc")),
            encodeWith(secondProfile.copy(id = "Lea")),
            encodeWith(secondProfile.copy(id = "")),
            encodeWith(secondProfile.copy(id = "a".repeat(17))),
            encodeWith(secondProfile.copy(name = "   ")),
            encodeWith(secondProfile, secondProfile),
            encodeWith(*Array(Profile.MAX_PROFILES) { secondProfile.copy(id = "p$it") }),
            LunaisonBackup.encode(BackupContent(logs, settings)).dropLast(1) + ",\"profiles\":\"oops\"}",
        )
        bad.forEach { json ->
            val e = assertFailsWith<BackupFormatException>(json.take(80)) { LunaisonBackup.decode(json) }
            assertEquals(BackupFailure.INVALID, e.failure)
        }
        // Le maximum autorisé (5 profils supplémentaires) passe.
        val ok = encodeWith(*Array(Profile.MAX_PROFILES - 1) { secondProfile.copy(id = "p$it") })
        assertEquals(Profile.MAX_PROFILES - 1, LunaisonBackup.decode(ok).profiles?.size)
    }
}
