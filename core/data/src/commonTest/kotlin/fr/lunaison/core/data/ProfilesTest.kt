package fr.lunaison.core.data

import fr.lunaison.core.model.AgeGroup
import fr.lunaison.core.model.DayLog
import fr.lunaison.core.model.Flow
import fr.lunaison.core.model.ThemePalette
import fr.lunaison.core.model.of
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProfilesTest {

    private class Env(scope: CoroutineScope, ids: List<String> = emptyList()) {
        val mainDao = InMemoryLunaisonDao()
        val registry get() = mainDao
        val factory = FakeStoreFactory()
        private val queue = ids.toMutableList()
        val manager = ProfileManager(
            main = LunaisonRepository(mainDao),
            factory = factory,
            scope = scope,
            closeDelayMs = 0,
            idGenerator = { queue.removeFirstOrNull() ?: Profile.MAIN_ID /* refusé : force un nouveau tirage */ },
        )
    }

    private val day = LocalDate.of(2026, 4, 1)

    @Test
    fun `le profil principal est implicite et s'appelle comme le prenom partage`() = runBlocking {
        val env = Env(this)
        val first = env.manager.profilesOnce()
        assertEquals(listOf(Profile.MAIN_ID), first.map { it.id })
        assertEquals(Profile.defaultMainName(), first.single().name)
        assertTrue(first.single().isMain)

        env.manager.main.updateSettings { it.copy(myShareName = "Camille") }
        assertEquals("Camille", env.manager.profilesOnce().single().name)
        assertEquals(Profile.MAIN_ID, env.manager.active.value.id)
    }

    @Test
    fun `ajout d'un profil avec ses reperes de depart sans toucher au principal`() = runBlocking {
        val env = Env(this, listOf("lea00001"))
        val id = env.manager.addProfile("  Léa  ", AgeGroup.UNDER_18, day)
        assertEquals("lea00001", id)

        val profiles = env.manager.profilesOnce()
        assertEquals(listOf(Profile.MAIN_ID, "lea00001"), profiles.map { it.id })
        assertEquals("Léa", profiles[1].name)

        val settings = LunaisonRepository(env.factory.files.getValue("lea00001")).settingsOnce()
        assertTrue(settings.onboarded)
        assertEquals(AgeGroup.UNDER_18, settings.baseline.ageGroup)
        assertEquals(day, settings.baseline.lastPeriodStart)
        assertFalse(settings.isAdult)
        assertNull(settings.partner)
        // Le profil principal n'a rien reçu, et la base ajoutée a été refermée.
        assertNull(env.mainDao.settingsOnce())
        assertEquals(listOf("lea00001"), env.factory.closed)
    }

    @Test
    fun `un prenom vide est refuse et la limite de 6 profils est respectee`() = runBlocking {
        val env = Env(this, (1..10).map { "p$it" })
        assertNull(env.manager.addProfile("   ", AgeGroup.ADULT))
        repeat(Profile.MAX_PROFILES - 1) { assertNotNull(env.manager.addProfile("P$it", AgeGroup.ADULT)) }
        assertEquals(Profile.MAX_PROFILES, env.manager.profilesOnce().size)
        assertNull(env.manager.addProfile("Un de trop", AgeGroup.ADULT))
        assertEquals(Profile.MAX_PROFILES, env.manager.profilesOnce().size)
        // Couleurs et positions distinctes.
        val profiles = env.manager.profilesOnce()
        assertEquals(profiles.size, profiles.map { it.colorIndex }.toSet().size)
        assertEquals(profiles.size - 1, profiles.drop(1).map { it.position }.toSet().size)
    }

    @Test
    fun `un identifiant deja pris est retire au sort`() = runBlocking {
        val env = Env(this, listOf("aaaa1111", "aaaa1111", "bbbb2222"))
        assertEquals("aaaa1111", env.manager.addProfile("A", AgeGroup.ADULT))
        assertEquals("bbbb2222", env.manager.addProfile("B", AgeGroup.ADULT))
    }

    @Test
    fun `les donnees de chaque profil restent separees`() = runBlocking {
        val env = Env(this, listOf("lea00001"))
        env.manager.main.save(DayLog(day, flow = Flow.MEDIUM, note = "principal"))
        val id = env.manager.addProfile("Léa", AgeGroup.UNDER_18)!!

        env.manager.switchTo(id)
        val active = env.manager.active.value
        assertEquals(id, active.id)
        assertTrue(active.repository.logsOnce().isEmpty())
        active.repository.save(DayLog(day, flow = Flow.HEAVY, note = "Léa"))

        env.manager.switchTo(Profile.MAIN_ID)
        assertEquals(listOf("principal"), env.manager.active.value.repository.logsOnce().map { it.note })
        env.manager.settle()
        assertEquals(listOf("lea00001"), env.factory.closed.drop(1)) // la base de Léa est fermée une fois inactive

        // Rouverte, elle a gardé ses données.
        env.manager.switchTo(id)
        assertEquals(listOf("Léa"), env.manager.active.value.repository.logsOnce().map { it.note })
        assertEquals(listOf("principal"), env.manager.main.logsOnce().map { it.note })
    }

    @Test
    fun `revenir vite sur un profil reutilise sa base ouverte`() = runBlocking {
        val env = Env(this, listOf("lea00001"))
        val id = env.manager.addProfile("Léa", AgeGroup.ADULT)!!
        env.manager.switchTo(id)
        val opensAfterFirst = env.factory.opened.size
        env.manager.switchTo(Profile.MAIN_ID)
        env.manager.switchTo(id)
        env.manager.settle()
        assertEquals(opensAfterFirst, env.factory.opened.size)
        assertEquals(1, env.manager.openCount())
        assertEquals(id, env.manager.active.value.id)
    }

    @Test
    fun `un profil inconnu est ignore`() = runBlocking {
        val env = Env(this)
        env.manager.switchTo("fantome1")
        assertEquals(Profile.MAIN_ID, env.manager.active.value.id)
        assertTrue(env.factory.opened.isEmpty())
    }

    @Test
    fun `renommer le principal change myShareName et renommer un autre change le registre`() = runBlocking {
        val env = Env(this, listOf("lea00001"))
        val id = env.manager.addProfile("Lea", AgeGroup.ADULT)!!
        env.manager.renameProfile(id, "Léa")
        env.manager.renameProfile(Profile.MAIN_ID, "Maman")
        env.manager.renameProfile(id, "   ") // ignoré
        val names = env.manager.profilesOnce().associate { it.id to it.name }
        assertEquals("Maman", names[Profile.MAIN_ID])
        assertEquals("Léa", names[id])
        assertEquals("Maman", env.manager.main.settingsOnce().myShareName)
    }

    @Test
    fun `supprimer un profil efface sa base et son entree jamais le principal`() = runBlocking {
        val env = Env(this, listOf("lea00001", "zoe00002"))
        val lea = env.manager.addProfile("Léa", AgeGroup.ADULT)!!
        val zoe = env.manager.addProfile("Zoé", AgeGroup.ADULT)!!
        env.manager.main.save(DayLog(day, flow = Flow.LIGHT))

        env.manager.deleteProfile(Profile.MAIN_ID)
        assertEquals(3, env.manager.profilesOnce().size)
        assertEquals(1, env.manager.main.logsOnce().size)

        // Supprimer le profil affiché ramène au principal.
        env.manager.switchTo(lea)
        env.manager.deleteProfile(lea)
        env.manager.settle()
        assertEquals(Profile.MAIN_ID, env.manager.active.value.id)
        assertFalse(lea in env.factory.files)
        assertEquals(listOf(Profile.MAIN_ID, zoe), env.manager.profilesOnce().map { it.id })
        assertTrue(zoe in env.factory.files)
    }

    @Test
    fun `tout effacer supprime les bases secondaires et le registre`() = runBlocking {
        val env = Env(this, listOf("lea00001"))
        env.manager.main.save(DayLog(day, flow = Flow.LIGHT))
        env.manager.main.updateSettings { it.copy(onboarded = true) }
        val lea = env.manager.addProfile("Léa", AgeGroup.ADULT)!!
        env.manager.switchTo(lea)
        env.factory.files["orphelin1"] = InMemoryLunaisonDao() // fichier que le registre ne connaît pas

        env.manager.eraseEverything()
        env.manager.settle()

        assertTrue(env.factory.files.isEmpty())
        assertTrue(env.registry.profilesOnce().isEmpty())
        assertTrue(env.manager.main.logsOnce().isEmpty())
        assertNull(env.mainDao.settingsOnce())
        assertEquals(Profile.MAIN_ID, env.manager.active.value.id)
        assertEquals(listOf(Profile.MAIN_ID), env.manager.profilesOnce().map { it.id })
    }

    @Test
    fun secondaryPinSurvivesEditsAndGuardsFullBackups() = runBlocking {
        val manager = Env(this, listOf("lea00001")).manager
        val id = manager.addProfile("Léa", AgeGroup.ADULT)!!
        manager.switchTo(id)
        val active = manager.active.value
        val hash = AppSettings.hashPin("3851")
        manager.setProfilePin(active, hash)
        manager.updateSettings(active) { it.copy(myShareName = "Léa") }
        assertEquals(hash, active.repository.settingsOnce().pinHash)
        assertNull(manager.main.settingsOnce().pinHash)
        assertTrue(manager.hasProfilePin())
        assertFalse(manager.exportIndividual(active).contains(hash))
        val automatic = manager.exportBackupJson(automatic = true)
        assertFalse(automatic.contains(hash))
        manager.switchTo(Profile.MAIN_ID)
        manager.setProfilePin(active, null)
        assertFailsWith<IllegalStateException> { manager.exportBackupJson() }
        assertFailsWith<IllegalStateException> { manager.restoreBackupJson(automatic) }
        manager.switchTo(id)
        manager.setProfilePin(manager.active.value, null)
        assertFalse(manager.hasProfilePin())
        assertTrue(manager.exportBackupJson().isNotBlank())
    }

    @Test
    fun `les reglages globaux restent dans la base principale`() = runBlocking {
        val env = Env(this, listOf("lea00001"))
        val pin = AppSettings.hashPin("2580")
        env.manager.main.updateSettings {
            it.copy(onboarded = true, pinHash = pin, themePalette = ThemePalette.SAGE, baseline = it.baseline.copy(ageGroup = AgeGroup.ADULT))
        }
        val id = env.manager.addProfile("Léa", AgeGroup.ADULT)!!
        env.manager.switchTo(id)
        val active = env.manager.active.value

        // L'écran voit le PIN et le thème du principal, et les réglages de cycle de Léa.
        val seen = env.manager.settingsOf(active).first()
        assertEquals(pin, seen.pinHash)
        assertEquals(ThemePalette.SAGE, seen.themePalette)
        assertEquals(AgeGroup.ADULT, seen.baseline.ageGroup)

        // Changer le thème, un rappel et la tranche d'âge depuis le profil de Léa.
        env.manager.updateSettings(active) {
            it.copy(
                themePalette = ThemePalette.OCEAN,
                reminders = it.reminders.copy(periodReminder = !it.reminders.periodReminder),
                baseline = it.baseline.copy(ageGroup = AgeGroup.UNDER_18),
            )
        }
        val main = env.manager.main.settingsOnce()
        assertEquals(ThemePalette.OCEAN, main.themePalette)
        assertEquals(pin, main.pinHash)
        assertTrue(main.reminders.periodReminder != AppSettings().reminders.periodReminder)
        assertNull(env.mainDao.settingsOnce()?.partnerName)
        val own = active.repository.settingsOnce()
        assertEquals(AgeGroup.UNDER_18, own.baseline.ageGroup)
        assertNull(own.pinHash)
        assertEquals(AppSettings().themePalette, own.themePalette)
        assertEquals(AppSettings().reminders, own.reminders)
        // Et la tranche d'âge du profil principal n'a pas bougé.
        assertEquals(AgeGroup.ADULT, main.baseline.ageGroup)

        // Retirer le code depuis le profil de Léa l'efface pour toute l'appli.
        env.manager.updateSettings(active) { it.copy(pinHash = null) }
        assertNull(env.manager.main.settingsOnce().pinHash)
        assertNull(active.repository.settingsOnce().pinHash)
    }

    @Test
    fun `les codes leurre et effacement sont globaux mais le mode grossesse reste propre au profil`() = runBlocking {
        val env = Env(this, listOf("lea00001"))
        val decoy = AppSettings.hashPin("1111")
        val wipe = AppSettings.hashPin("2222")
        env.manager.main.updateSettings { it.copy(onboarded = true, pinHash = AppSettings.hashPin("3333"), decoyPinHash = decoy, wipePinHash = wipe) }
        val id = env.manager.addProfile("Léa", AgeGroup.ADULT)!!
        env.manager.switchTo(id)
        val active = env.manager.active.value

        val seen = env.manager.settingsOf(active).first()
        assertEquals(decoy, seen.decoyPinHash)
        assertEquals(wipe, seen.wipePinHash)

        // Le mode grossesse activé depuis le profil de Léa ne concerne que Léa.
        env.manager.updateSettings(active) { it.copy(pregnancyMode = true, pregnancyLmpDate = day) }
        assertTrue(active.repository.settingsOnce().pregnancyMode)
        assertFalse(env.manager.main.settingsOnce().pregnancyMode)
        assertNull(env.manager.main.settingsOnce().pregnancyLmpDate)
        // Les codes ne sont jamais recopiés dans la base du profil.
        assertNull(active.repository.settingsOnce().decoyPinHash)
        assertNull(active.repository.settingsOnce().wipePinHash)

        // Couper les codes depuis le profil de Léa les coupe pour toute l'appli.
        env.manager.updateSettings(active) { it.copy(pinHash = null, decoyPinHash = null, wipePinHash = null) }
        val main = env.manager.main.settingsOnce()
        assertNull(main.pinHash)
        assertNull(main.decoyPinHash)
        assertNull(main.wipePinHash)
    }

    @Test
    fun `la restauration conserve les codes leurre et effacement du telephone`() = runBlocking {
        val source = Env(this)
        source.manager.main.updateSettings { it.copy(onboarded = true, pregnancyMode = true, pregnancyLmpDate = day) }
        val json = source.manager.exportBackupJson()
        assertFalse(json.contains("decoyPinHash"))
        assertFalse(json.contains("wipePinHash"))

        val target = Env(this)
        target.manager.main.updateSettings {
            it.copy(pinHash = AppSettings.hashPin("3333"), decoyPinHash = AppSettings.hashPin("1111"), wipePinHash = AppSettings.hashPin("2222"))
        }
        target.manager.restoreBackupJson(json)

        val restored = target.manager.main.settingsOnce()
        assertTrue(AppSettings.verifyPin("1111", restored.decoyPinHash!!))
        assertTrue(AppSettings.verifyPin("2222", restored.wipePinHash!!))
        assertTrue(restored.pregnancyMode)
        assertEquals(day, restored.pregnancyLmpDate)
    }

    @Test
    fun consultationIsPrivateToTheProfileAndRestoredOnlyFromBackup() = runBlocking {
        val env = Env(this, listOf("lea00001", "zoe00002", "copy0003"))
        filled(env)
        val active = env.manager.active.value
        val draft = ConsultationDraft("PAIN", "Question privée", "Retour privé")
        env.manager.updateSettings(active) { it.copy(consultation = draft) }
        assertEquals(ConsultationDraft(), env.manager.main.settingsOnce().consultation)
        val csv = active.repository.exportCsv()
        assertFalse(csv.contains(draft.questions))
        assertFalse(csv.contains(draft.notes))
        val json = env.manager.exportIndividual(active)
        env.manager.restoreIndividual(json, active, true)
        env.manager.switchTo("copy0003")
        assertEquals(draft, env.manager.active.value.repository.settingsOnce().consultation)
        env.manager.settle()
    }

    @Test
    fun individualBackupIsIsolatedAndCannotReplaceAllProfiles() = runBlocking {
        val env = Env(this, listOf("lea00001", "zoe00002", "copy0003"))
        filled(env)
        val active = env.manager.active.value
        env.manager.renameProfile(active.id, "Inès")
        val json = env.manager.exportIndividual(active)
        assertFalse(json.contains("principal"))
        assertFalse(json.contains("Zoé"))
        assertFalse(json.contains("pinHash"))
        assertFailsWith<BackupFormatException> { env.manager.restoreBackupJson(json) }
        assertFailsWith<BackupFormatException> { env.manager.restoreIndividual(env.manager.exportBackupJson(), active, true) }
        env.manager.restoreIndividual(json, active, true)
        assertEquals(4, env.manager.profilesOnce().size)
        assertEquals("Inès", env.manager.profilesOnce().single { it.id == "copy0003" }.name)
        assertEquals("principal", env.manager.main.logsOnce().single().note)
        env.manager.switchTo("copy0003")
        assertEquals("Léa", env.manager.active.value.repository.logsOnce().single().note)
        assertFailsWith<IllegalStateException> { env.manager.exportIndividual(active) }
        assertFailsWith<IllegalStateException> { env.manager.restoreIndividual(json, active, false) }
        env.manager.settle()
    }

    @Test
    fun `individualBackupAsNewNeCopieNiCodeNiReglagesGlobauxEtRespecteLaLimite`() = runBlocking {
        val source = Env(this, listOf("lea00001"))
        source.manager.main.updateSettings {
            it.copy(
                onboarded = true,
                pinHash = AppSettings.hashPin("1234"),
                decoyPinHash = AppSettings.hashPin("5678"),
                themePalette = ThemePalette.SAGE,
            )
        }
        val lea = source.manager.addProfile("Léa", AgeGroup.UNDER_18, day)!!
        source.manager.switchTo(lea)
        source.manager.setProfilePin(source.manager.active.value, AppSettings.hashPin("4321"))
        source.manager.active.value.repository.save(DayLog(day, note = "Léa", flow = Flow.HEAVY))
        val json = source.manager.exportIndividual(source.manager.active.value)

        val target = Env(this, listOf("lea00001", "nouveau1"))
        target.manager.main.updateSettings {
            it.copy(
                onboarded = true,
                pinHash = AppSettings.hashPin("9999"),
                themePalette = ThemePalette.OCEAN,
                reminders = it.reminders.copy(periodReminder = false),
            )
        }
        val sameId = target.manager.addProfile("Léa", AgeGroup.ADULT)!!
        target.manager.switchTo(sameId)
        target.manager.active.value.repository.save(DayLog(day, note = "Ancienne Léa"))

        target.manager.restoreIndividual(json, target.manager.active.value, asNew = true)

        val restored = target.manager.profilesOnce().last()
        assertEquals("nouveau1", restored.id)
        assertEquals("Léa", restored.name)
        // L'ancien profil homonyme garde ses données.
        assertEquals(listOf("Ancienne Léa"), LunaisonRepository(target.factory.files.getValue("lea00001")).logsOnce().map { it.note })
        val own = LunaisonRepository(target.factory.files.getValue("nouveau1")).settingsOnce()
        assertNull(own.pinHash)
        assertNull(own.decoyPinHash)
        assertNull(own.wipePinHash)
        assertEquals(ThemePalette.PLUM, own.themePalette)
        assertTrue(own.reminders.periodReminder)
        assertEquals(AgeGroup.UNDER_18, own.baseline.ageGroup)
        assertTrue(target.manager.main.logsOnce().isEmpty())

        // Au complet, une restauration en nouveau profil est refusée sans rien modifier.
        val full = Env(this, (1..10).map { "profil0$it" })
        repeat(Profile.MAX_PROFILES - 1) { assertNotNull(full.manager.addProfile("P$it", AgeGroup.ADULT)) }
        val profilesBefore = full.manager.profilesOnce()
        val filesBefore = full.factory.files.keys.toSet()
        assertFailsWith<IllegalStateException> {
            full.manager.restoreIndividual(json, full.manager.active.value, asNew = true)
        }
        assertEquals(profilesBefore, full.manager.profilesOnce())
        assertEquals(filesBefore, full.factory.files.keys)
    }

    @Test
    fun individualReplacementPreservesGlobalLockAndOtherProfiles() = runBlocking {
        val env = Env(this, listOf("lea00001", "zoe00002"))
        filled(env)
        val json = env.manager.exportIndividual(env.manager.active.value)
        env.manager.switchTo(Profile.MAIN_ID)
        val active = env.manager.active.value
        val before = env.manager.main.settingsOnce()
        assertFailsWith<BackupFormatException> { env.manager.restoreIndividual(json.dropLast(5), active, false) }
        assertEquals("principal", env.manager.main.logsOnce().single().note)
        env.manager.restoreIndividual(json, active, false)
        assertEquals(before.pinHash, env.manager.main.settingsOnce().pinHash)
        assertEquals("Maman", env.manager.main.settingsOnce().myShareName)
        assertEquals("Léa", env.manager.main.logsOnce().single().note)
        assertEquals(3, env.manager.profilesOnce().size)
        env.manager.settle()
    }

    // --- Sauvegarde et restauration de tous les profils ---

    private suspend fun filled(env: Env): Pair<String, String> {
        env.manager.main.save(DayLog(day, flow = Flow.MEDIUM, note = "principal"))
        env.manager.main.updateSettings { it.copy(onboarded = true, myShareName = "Maman", pinHash = AppSettings.hashPin("1234")) }
        val lea = env.manager.addProfile("Léa", AgeGroup.UNDER_18, day)!!
        val zoe = env.manager.addProfile("Zoé", AgeGroup.ADULT)!!
        env.manager.switchTo(lea)
        env.manager.active.value.repository.save(DayLog(day, flow = Flow.HEAVY, note = "Léa"))
        return lea to zoe
    }

    @Test
    fun `la sauvegarde contient tous les profils et se restaure sur un autre telephone`() = runBlocking {
        val source = Env(this, listOf("lea00001", "zoe00002"))
        val (lea, zoe) = filled(source)
        val json = source.manager.exportBackupJson()
        assertFalse(json.contains("pinHash"))

        val target = Env(this, listOf("autre001"))
        target.manager.main.save(DayLog(LocalDate.of(2025, 1, 1), flow = Flow.LIGHT)) // doit disparaître
        target.manager.main.updateSettings { it.copy(pinHash = AppSettings.hashPin("9999")) }
        target.manager.addProfile("Ancien", AgeGroup.ADULT)                            // doit disparaître

        val summary = target.manager.restoreBackupJson(json)

        assertEquals(2, summary.profilesCount)
        assertEquals(2, summary.daysCount) // 1 journée principale + 1 journée de Léa
        assertEquals(listOf(Profile.MAIN_ID, lea, zoe), target.manager.profilesOnce().map { it.id })
        assertEquals(listOf("Maman", "Léa", "Zoé"), target.manager.profilesOnce().map { it.name })
        assertEquals(listOf("principal"), target.manager.main.logsOnce().map { it.note })
        assertEquals(listOf("Léa"), LunaisonRepository(target.factory.files.getValue(lea)).logsOnce().map { it.note })
        val leaSettings = LunaisonRepository(target.factory.files.getValue(lea)).settingsOnce()
        assertEquals(AgeGroup.UNDER_18, leaSettings.baseline.ageGroup)
        assertEquals(day, leaSettings.baseline.lastPeriodStart)
        assertNull(leaSettings.pinHash)
        assertFalse("autre001" in target.factory.files)
        // Le code PIN du téléphone restauré est conservé.
        assertTrue(AppSettings.verifyPin("9999", target.manager.main.settingsOnce().pinHash!!))
        assertEquals(Profile.MAIN_ID, target.manager.active.value.id)
    }

    @Test
    fun `une ancienne sauvegarde sans profils se restaure dans le profil principal et laisse les autres profils`() = runBlocking {
        val legacy = Env(this)
        legacy.manager.main.save(DayLog(day, flow = Flow.MEDIUM, note = "ancienne"))
        legacy.manager.main.updateSettings { it.copy(onboarded = true, myShareName = "Alex") }
        val json = legacy.manager.main.exportBackupJson()
        assertFalse(json.contains("\"profiles\""))

        val target = Env(this, listOf("lea00001"))
        target.manager.main.save(DayLog(LocalDate.of(2025, 1, 1), flow = Flow.LIGHT))
        val lea = target.manager.addProfile("Léa", AgeGroup.ADULT)!!
        target.manager.switchTo(lea)
        target.manager.active.value.repository.save(DayLog(day, note = "Léa", flow = Flow.HEAVY))

        val summary = target.manager.restoreBackupJson(json)

        assertEquals(0, summary.profilesCount)
        assertEquals(listOf("ancienne"), target.manager.main.logsOnce().map { it.note })
        assertEquals("Alex", target.manager.main.settingsOnce().myShareName)
        // Les profils supplémentaires n'ont pas été touchés.
        assertEquals(listOf(Profile.MAIN_ID, lea), target.manager.profilesOnce().map { it.id })
        assertEquals(listOf("Léa"), LunaisonRepository(target.factory.files.getValue(lea)).logsOnce().map { it.note })
    }

    @Test
    fun `une sauvegarde refusee ne modifie aucun profil`() = runBlocking {
        val env = Env(this, listOf("lea00001", "zoe00002"))
        filled(env)
        val good = env.manager.exportBackupJson()
        val before = env.manager.profilesOnce()
        assertFailsWith<BackupFormatException> { env.manager.restoreBackupJson(good.dropLast(10)) }
        assertFailsWith<BackupFormatException> { env.manager.restoreBackupJson(good.replace("\"id\":\"lea00001\"", "\"id\":\"../x\"")) }
        assertEquals(before, env.manager.profilesOnce())
        assertEquals(listOf("principal"), env.manager.main.logsOnce().map { it.note })
        assertEquals(2, env.factory.files.size)
    }

    @Test
    fun `une restauration interrompue conserve les donnees meme si un identifiant existe deja`() = runBlocking {
        val source = Env(this, listOf("lea00001", "zoe00002"))
        filled(source)
        val json = source.manager.exportBackupJson()

        val target = Env(this, listOf("lea00001", "staged01", "staged02"))
        target.manager.main.save(DayLog(day, note = "Principal du téléphone"))
        val oldId = target.manager.addProfile("Profil du téléphone", AgeGroup.ADULT)!!
        target.manager.switchTo(oldId)
        val oldProfile = target.manager.active.value
        oldProfile.repository.save(DayLog(day, note = "Saisie du téléphone"))
        val before = target.manager.exportBackupJson()

        for (error in listOf(IllegalStateException("Écriture indisponible"), CancellationException("Restauration annulée"))) {
            target.factory.beforeOpen = { id -> if (id == "zoe00002") throw error }
            val failure = runCatching { target.manager.restoreBackupJson(json) }.exceptionOrNull()
            assertEquals(error, failure)
            assertEquals(before, target.manager.exportBackupJson())
            assertEquals(oldProfile, target.manager.active.value)
            assertEquals(setOf(oldId), target.factory.files.keys)
        }
    }

    @Test
    fun `une restauration remplace les fichiers apres validation meme si un identifiant existe deja`() = runBlocking {
        val source = Env(this, listOf("lea00001", "zoe00002"))
        filled(source)
        val target = Env(this, listOf("lea00001", "zoe00002", "restored"))
        val oldId = target.manager.addProfile("Profil du téléphone", AgeGroup.ADULT)!!
        target.manager.switchTo(oldId)

        target.manager.restoreBackupJson(source.manager.exportBackupJson())

        assertEquals(Profile.MAIN_ID, target.manager.active.value.id)
        assertEquals(listOf(Profile.MAIN_ID, "restored", "zoe00002"), target.manager.profilesOnce().map { it.id })
        assertEquals(setOf("restored", "zoe00002"), target.factory.files.keys)
        target.manager.switchTo("restored")
        assertEquals(listOf("Léa"), target.manager.active.value.repository.logsOnce().map { it.note })
    }

    @Test
    fun `l'export d'un profil actif ne ferme pas sa base`() = runBlocking {
        val env = Env(this, listOf("lea00001", "zoe00002"))
        val (lea, _) = filled(env)
        val closedBefore = env.factory.closed.size
        env.manager.exportBackupJson()
        // Seule la base inactive (Zoé) est ouverte puis refermée pour l'export ; celle de Léa, active, reste ouverte.
        assertEquals(closedBefore + 1, env.factory.closed.size)
        assertEquals(lea, env.manager.active.value.id)
        assertEquals(listOf("Léa"), env.manager.active.value.repository.logsOnce().map { it.note })
    }
}
