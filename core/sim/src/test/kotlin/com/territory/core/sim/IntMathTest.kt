package com.territory.core.sim

import org.junit.Assert.assertEquals
import org.junit.Test

class IntMathTest {
    @Test
    fun `isqrt rounds down`() {
        assertEquals(0L, isqrt(0))
        assertEquals(1L, isqrt(1))
        assertEquals(1L, isqrt(3))
        assertEquals(2L, isqrt(4))
        assertEquals(400_000L, isqrt(400_000L * 400_000L))
        assertEquals(1_886_796, distanceMu(0, 0, 1_000_000, 1_600_000))
    }

    @Test
    fun `time conversion`() {
        assertEquals(20, SimTime.TICKS_PER_SECOND)
        assertEquals(150L, SimTime.tickToMs(3))
    }
}
