package fr.lunaison.core.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PinThrottleBoundaryTest {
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
