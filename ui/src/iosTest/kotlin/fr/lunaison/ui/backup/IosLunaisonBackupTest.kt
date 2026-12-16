package fr.lunaison.ui.backup

import fr.lunaison.core.data.LunaisonBackup
import fr.pilmil.core.platform.backup.CorruptedBackupException
import fr.pilmil.core.platform.backup.InvalidPassphraseException
import fr.lunaison.ui.isPilmilV1
import fr.pilmil.core.platform.backup.IosBackupVault
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class IosLunaisonBackupTest {
    private val vault = IosBackupVault(iterations = 2_000)
    private val passphrase = "phrase de test été".toCharArray()

    @Test
    fun pickerRejectsTruncatedAndUnknownHeaders() {
        val bytes = fixture()
        assertTrue(isPilmilV1(bytes))
        assertFalse(isPilmilV1(bytes.copyOf(6)))
        assertFalse(isPilmilV1(bytes.copyOf().apply { this[0] = 0 }))
        assertFalse(isPilmilV1(bytes.copyOf().apply { this[6] = 2 }))
    }

    @Test
    fun opensVersionOneBackupWithSecondaryProfile() {
        val content = LunaisonBackup.decode(vault.decrypt(fixture(), passphrase))

        assertEquals("Profil été", content.profiles.orEmpty().single().name)
    }

    @Test
    fun exportsAReadableLunaisonDocument() {
        val content = LunaisonBackup.decode(vault.decrypt(fixture(), passphrase))
        val encrypted = vault.encrypt(LunaisonBackup.encode(content), passphrase)

        assertEquals(content, LunaisonBackup.decode(vault.decrypt(encrypted, passphrase)))
    }

    @Test
    fun rejectsIncorrectPassphraseAndModifiedContainer() {
        assertFailsWith<InvalidPassphraseException> {
            vault.decrypt(fixture(), "phrase incorrecte".toCharArray())
        }
        val tampered = fixture()
        tampered[tampered.lastIndex] = (tampered.last().toInt() xor 1).toByte()
        assertFailsWith<InvalidPassphraseException> { vault.decrypt(tampered, passphrase) }
    }

    @Test
    fun rejectsUnknownContainerVersion() {
        val unknownVersion = fixture()
        unknownVersion[6] = 2
        assertFailsWith<CorruptedBackupException> { vault.decrypt(unknownVersion, passphrase) }
    }

    private fun fixture(): ByteArray {
        // Vecteur indépendant du coffre iOS, produit selon le format Android v1.
        val hex = "50494c4d494c01000102030405060708090a0b0c0d0e0f000007d0101112131415161718191a1bc0" +
            "bdf4926dc892fdc9fc5deb52d2ca52c66862a634236495f97b316aca064c480740accde8c8f545e0" +
            "7a2a271d40f370753343e5a17bc5e562cd0914bb2946b1d024aed88a630dc7f4a7859e3d2a453f23" +
            "3b35c3d5540aa5f3662a3a9e9a9c9d6759bea45bc46040403a3914611a3b648763053a4fd9898b60" +
            "c8f232f2bcc1a25ff3804e2e13c33e8a3973e3958c4a3c679b4398c1bbf0a02434ad70e2a7673e64" +
            "3ec80bdf65086547c6185b85dbc4c032"
        return hex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    }
}
