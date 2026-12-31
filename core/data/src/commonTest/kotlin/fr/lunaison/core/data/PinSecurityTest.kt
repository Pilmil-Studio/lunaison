package fr.lunaison.core.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class PinSecurityTest {

    @Test
    fun `hashPin genere un sel aleatoire et verifyPin valide`() {
        val h1 = AppSettings.hashPin("1234")
        val h2 = AppSettings.hashPin("1234")
        assertTrue(h1.startsWith("pbkdf2$"))
        assertTrue(h2.startsWith("pbkdf2$"))
        assertNotEquals(h1, h2)
        assertTrue(AppSettings.verifyPin("1234", h1))
        assertTrue(AppSettings.verifyPin("1234", h2))
        assertFalse(AppSettings.verifyPin("4321", h1))
    }

    @Test
    fun `verifyPin reste compatible avec un ancien hash SHA-256 non sale et refuse les hashes malformes`() {
        val legacyHash = Sha256.digest("2468".encodeToByteArray())
            .joinToString("") { (it.toInt() and 0xFF).toString(16).padStart(2, '0') }
        assertTrue(AppSettings.verifyPin("2468", legacyHash))
        assertTrue(AppSettings.verifyPin("2468", legacyHash.uppercase()))
        assertFalse(AppSettings.verifyPin("1357", legacyHash))

        val malformed = listOf(
            "",
            "pbkdf2$",
            "pbkdf2\$zz\$aa",
            "pbkdf2\$\$aa",
            "pbkdf2\$aa\$",
            "pbkdf2\$aa\$bb\$cc",
            "not-a-hash",
            "g".repeat(64),
        )
        malformed.forEach { bad ->
            assertFalse(AppSettings.verifyPin("1234", bad), "hash malformé accepté : $bad")
        }
    }

    @Test
    fun `matchPin respecte la priorite WIPE puis DECOY puis PRIMARY puis INVALID`() {
        val primary = AppSettings.hashPin("1111")
        val decoy = AppSettings.hashPin("2222")
        val wipe = AppSettings.hashPin("3333")
        val settings = AppSettings(pinHash = primary, decoyPinHash = decoy, wipePinHash = wipe)

        assertEquals(AppSettings.PinMatchResult.PRIMARY, AppSettings.matchPin("1111", settings))
        assertEquals(AppSettings.PinMatchResult.DECOY, AppSettings.matchPin("2222", settings))
        assertEquals(AppSettings.PinMatchResult.WIPE, AppSettings.matchPin("3333", settings))
        assertEquals(AppSettings.PinMatchResult.INVALID, AppSettings.matchPin("9999", settings))

        // Collision : WIPE gagne sur DECOY et PRIMARY, DECOY gagne sur PRIMARY.
        val shared = AppSettings.hashPin("4444")
        assertEquals(
            AppSettings.PinMatchResult.WIPE,
            AppSettings.matchPin("4444", AppSettings(pinHash = shared, decoyPinHash = shared, wipePinHash = shared)),
        )
        assertEquals(
            AppSettings.PinMatchResult.DECOY,
            AppSettings.matchPin("4444", AppSettings(pinHash = shared, decoyPinHash = shared)),
        )
    }

    @Test
    fun `matchPin sans aucun code ou avec un seul code leurre ou effacement`() {
        assertEquals(AppSettings.PinMatchResult.INVALID, AppSettings.matchPin("1234", AppSettings()))

        val decoy = AppSettings(decoyPinHash = AppSettings.hashPin("2222"))
        assertEquals(AppSettings.PinMatchResult.INVALID, AppSettings.matchPin("1111", decoy))
        assertEquals(AppSettings.PinMatchResult.DECOY, AppSettings.matchPin("2222", decoy))

        val wipe = AppSettings(wipePinHash = AppSettings.hashPin("3333"))
        assertEquals(AppSettings.PinMatchResult.INVALID, AppSettings.matchPin("1111", wipe))
        assertEquals(AppSettings.PinMatchResult.WIPE, AppSettings.matchPin("3333", wipe))
    }

    @Test
    fun `verifyPin lit un hash PBKDF2 de longueur derivee differente et refuse un autre code`() {
        val salt = byteArrayOf(1, 2, 3, 4, 5, 6, 7, 8)
        val hex = { bytes: ByteArray -> bytes.joinToString("") { (it.toInt() and 0xFF).toString(16).padStart(2, '0') } }
        val derived = pbkdf2HmacSha256("7410", salt, iterations = 100_000, keyLengthBytes = 16)
        val stored = "pbkdf2\$" + hex(salt) + "\$" + hex(derived)

        assertTrue(AppSettings.verifyPin("7410", stored))
        assertFalse(AppSettings.verifyPin("0147", stored))
    }

    @Test
    fun `PinThrottle escalade les delais puis reinitialise au succes`() {
        var state = PinThrottleState()
        var now = 1_000L
        repeat(4) {
            state = PinThrottle.onFailure(state, now)
            assertFalse(PinThrottle.isBlocked(state, now))
            now += 100L
        }
        val expectedDelays = listOf(30_000L, 60_000L, 300_000L, 900_000L, 3_600_000L, 3_600_000L)
        for (delay in expectedDelays) {
            state = PinThrottle.onFailure(state, now)
            assertTrue(PinThrottle.isBlocked(state, now))
            assertEquals(delay, PinThrottle.remainingMs(state, now))
            now += delay
            assertFalse(PinThrottle.isBlocked(state, now))
        }
        val reset = PinThrottle.onSuccess()
        assertEquals(0, reset.failures)
        assertFalse(PinThrottle.isBlocked(reset, now))
    }
}
