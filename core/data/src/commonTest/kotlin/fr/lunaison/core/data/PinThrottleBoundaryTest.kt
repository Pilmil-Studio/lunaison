package fr.lunaison.core.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PinThrottleBoundaryTest {
    @Test fun persistedCounterStaysSaturatedAfterRebootAndAnotherFailure() {
        val restored = PinThrottle.normalize(
            PinThrottleState(Int.MAX_VALUE, blockedUntil = 3_700_000L, savedAt = 100_000L, lastDelayMs = 3_600_000L),
            now = 10L,
        )
        val afterFailure = PinThrottle.onFailure(restored, now = restored.blockedUntil)
        assertEquals(Int.MAX_VALUE, afterFailure.failures)
        assertEquals(3_600_000L, PinThrottle.remainingMs(afterFailure, restored.blockedUntil))
    }

    @Test fun escalationAndCap() {
        assertEquals(listOf(0L, 30000L, 60000L, 300000L, 900000L, 3600000L, 3600000L),
            listOf(4, 5, 6, 7, 8, 9, 100).map(PinThrottle::delayFor))
    }

    @Test fun exactExpiryAndReset() {
        val state = PinThrottle.onFailure(PinThrottleState(failures = 4), 1000L)
        assertTrue(PinThrottle.isBlocked(state, 30999L))
        assertFalse(PinThrottle.isBlocked(state, 31000L))
        assertEquals(PinThrottleState(), PinThrottle.onSuccess())
    }

    @Test fun rebootReappliesActiveDelayOnly() {
        val active = PinThrottle.onFailure(PinThrottleState(failures = 4), 100000L)
        assertEquals(30000L, PinThrottle.remainingMs(PinThrottle.normalize(active, 10L), 10L))
        val expired = active.copy(savedAt = 140000L)
        assertFalse(PinThrottle.isBlocked(PinThrottle.normalize(expired, 10L), 10L))
    }
}
