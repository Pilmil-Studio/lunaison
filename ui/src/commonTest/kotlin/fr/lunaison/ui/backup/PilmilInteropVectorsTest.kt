package fr.lunaison.ui.backup

import fr.lunaison.core.data.BackupFailure
import fr.lunaison.core.data.BackupFormatException
import fr.lunaison.core.data.LunaisonBackup
import fr.pilmil.core.platform.backup.CorruptedBackupException
import fr.pilmil.core.platform.backup.InvalidPassphraseException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Vecteurs figés d'interopérabilité `.pilmil` v1 exécutés en `commonTest` (Android et simulateur iOS).
 * Aucune donnée réelle : contenus synthétiques générés avec 2 000 itérations PBKDF2-HMAC-SHA256,
 * GZIP et AES-256-GCM (AAD = "PILMIL" + 0x01).
 */
class PilmilInteropVectorsTest {
    private val vault = platformBackupVault(iterations = 2_000)
    private val passphrase = "phrase-interop-été".toCharArray()

    @Test
    fun `dechiffre vecteur multi profil avec accents et jeton glaire`() {
        val bytes = hexToBytes(MULTI_PROFILE_HEX)
        assertTrue(isPilmilV1Container(bytes))
        val json = vault.decrypt(bytes, passphrase)
        assertFalse("pinHash" in json)
        val content = LunaisonBackup.decode(json)
        assertEquals("Essai été 2026", content.logs.single().note)
        assertTrue("MUCUS_FEELING_MOIST" in content.logs.single().tags)
        val secondary = content.profiles.orEmpty().single()
        assertEquals("lea8k2x1", secondary.id)
        assertEquals("Léa été", secondary.name)
        assertEquals(1, secondary.logs.size)
    }

    @Test
    fun `dechiffre ancien vecteur sans cle profiles`() {
        val bytes = hexToBytes(LEGACY_HEX)
        assertTrue(isPilmilV1Container(bytes))
        val content = LunaisonBackup.decode(vault.decrypt(bytes, passphrase))
        assertNull(content.profiles)
        assertEquals("Ancienne sauvegarde", content.logs.single().note)
    }

    @Test
    fun `vecteur profil individuel dechiffre et refuse en restauration globale`() {
        val bytes = hexToBytes(INDIVIDUAL_PROFILE_HEX)
        assertTrue(isPilmilV1Container(bytes))
        val json = vault.decrypt(bytes, passphrase)
        assertTrue("\"format\":\"lunaison-profile\"" in json)
        val err = assertFailsWith<BackupFormatException> { LunaisonBackup.decode(json) }
        assertEquals(BackupFailure.INVALID, err.failure)
    }

    @Test
    fun `aller retour complet preserve le document sans hash PIN`() {
        val original = LunaisonBackup.decode(vault.decrypt(hexToBytes(MULTI_PROFILE_HEX), passphrase))
        val encoded = LunaisonBackup.encode(original)
        val encrypted = vault.encrypt(encoded, passphrase)
        assertTrue(isPilmilV1Container(encrypted))
        assertEquals(PILMIL_VERSION_BYTE, encrypted[6])
        val restored = LunaisonBackup.decode(vault.decrypt(encrypted, passphrase))
        assertEquals(original, restored)
    }

    @Test
    fun `refuse mauvaise phrase octet altere entete AAD altere version inconnue et troncature`() {
        val valid = hexToBytes(MULTI_PROFILE_HEX)
        assertFailsWith<InvalidPassphraseException> {
            vault.decrypt(valid, "mauvaise-phrase".toCharArray())
        }

        val tamperedPayload = valid.copyOf()
        tamperedPayload[tamperedPayload.lastIndex] = (tamperedPayload.last().toInt() xor 0x01).toByte()
        assertFailsWith<InvalidPassphraseException> {
            vault.decrypt(tamperedPayload, passphrase)
        }

        val tamperedHeader = valid.copyOf()
        tamperedHeader[0] = 'X'.code.toByte()
        assertFailsWith<CorruptedBackupException> {
            vault.decrypt(tamperedHeader, passphrase)
        }

        val unknownVersion = valid.copyOf()
        unknownVersion[6] = 2
        assertFalse(isPilmilV1Container(unknownVersion))
        assertFailsWith<CorruptedBackupException> {
            vault.decrypt(unknownVersion, passphrase)
        }

        val truncated = valid.copyOf(20)
        assertFalse(isPilmilV1Container(truncated))
        assertFailsWith<CorruptedBackupException> {
            vault.decrypt(truncated, passphrase)
        }
    }

    private fun hexToBytes(hex: String): ByteArray =
        ByteArray(hex.length / 2) { hex.substring(2 * it, 2 * it + 2).toInt(16).toByte() }

    companion object {
        private const val MULTI_PROFILE_HEX =
            "50494c4d494c01101112131415161718191a1b1c1d1e1f000007d0303132333435363738393a3b59" +
                "34c440b4aa2a4b75de185b4031244f1f61f762a300d73b9a8db61c8d2f68da2c03563028d264cb93" +
                "da20d42ca788bc0599d76ab65cfeb943ed068c152e0feb4e13a29a8292a8e6d9afb38373eadfc37c" +
                "c9c984ce01f75783e7bd51f082424e54e6db84d1b5544938daa1f654d9e4373521265349dc481736" +
                "8727eca8c3f508e8e6475eec2bcc89d47066133f36ef08b0088ad06f1e658aae965480b9dead5ee0" +
                "3d208c5da8cdca1c6d2201c26eac7aebbd1ee7e3d5f286d4544d98cb13a98fa3dd2b992cfcbecf7b" +
                "8163a246c321a573e7199833f3188c3827d006ad6e7522516fe6b3f05a97f6adad25c9310ffbf473" +
                "91421f6afe867713a4ba9654b9ef43de69b7c02f638e8076846ec3ba797b913d42e8e2cbf987dd6c" +
                "018785f751ac0bb0c4d95a767b309ad5ec670fb9ea61d40c2d89118d841962d31f5e5e86f431d5ac" +
                "c9bb9ac7d27686bdcbf7f1c12fdfa76ddc650544d1d681f1655bffc26e61ee2f22b0afd25ac7f7c3" +
                "58b7a12aabd2feeba3313190ec09a453cb3aaa3a0971b254b853d24b0bee87521c92d90eb1d45c67" +
                "5bbe"

        private const val LEGACY_HEX =
            "50494c4d494c01404142434445464748494a4b4c4d4e4f000007d0606162636465666768696a6b62" +
                "f5c52cf244ae1ea8ecb6a9ef20d4f939b03b1aae4ba194bbed0e105962747f30f9ec866d2722177d" +
                "bb10b9cc89cff6901802c4ec7d0ef6c33e3c73c402936bc9ddd64faf737f3b86b4d0e42181bdcaff" +
                "28845e053cbd194506cc4fba32ee38eb4b5082630c9145ce19dcf1e25f2b62a9947f3031833f6274" +
                "73dd8fa98eed7b158a108f3f072c8f2bb22d37c8ec4716285ad35c690c652b237c463f9f661cae3a" +
                "ed36854d86c9b4bfcb3243dd3af751cb9bbe655fc2eafb0a4eb41455ac5ca8e2802e2dfc04e71d87" +
                "054894c3bde9870e2ea5556e65bb5e55d5948f856863e8cd1b41ea715f96d859e9ac22c4e61bcca9" +
                "979cc81b8568afd92dca1c8010"

        private const val INDIVIDUAL_PROFILE_HEX =
            "50494c4d494c01707172737475767778797a7b7c7d7e7f000007d0909192939495969798999a9b89" +
                "5a52620073903a24e9c744bbefcfff9d9a200910a482bdbcb5106d41080dd46dd01d692ca0f5d6ab" +
                "874436ecab8d84ac9a3eb49411879969a663a4ccc730ef842b01f196be74cfa8cdb904789f9e1937" +
                "f88bbe9a001567b5d278554dcf09cee0fc3b1ec09530d84bb56de656f32c73f0a056ca5ba96b3b7f" +
                "cc27c7a13e56eb0ce19372e57cea9b8c5a286277fa7ae2aacbfd1dfe2ea8be84549b8b5be7d658e7" +
                "7ad96bd951f60f9cfe0b68b5008de07f53a2bdc9133c392cb0d20354ad7c3f7a9d418f3aa8001e5e" +
                "3e30d48321662d0f57ac64cad5edd79790e34c79b57a240bbfdd0e03d4bb332a8616e1d87788ebf0" +
                "b444ae5efbf068cb822bab48464cc442e162c05f6e9d5b2ec8fc767e"
    }
}
