package com.territory.core.sim

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeterministicRngTest {
    @Test
    fun `same seed gives same sequence`() {
        val a = DeterministicRng(7)
        val b = DeterministicRng(7)
        repeat(1000) { assertEquals(a.nextLong(), b.nextLong()) }
    }

    @Test
    fun `known first values are stable across platforms`() {
        val rng = DeterministicRng(1)
        assertEquals(1082269761L, rng.nextLong())
        assertEquals(1152992998833853505L, rng.nextLong())
    }

    @Test
    fun `different seeds differ and zero seed works`() {
        assertNotEquals(DeterministicRng(1).nextLong(), DeterministicRng(2).nextLong())
        assertNotEquals(0L, DeterministicRng(0).nextLong())
    }

    @Test
    fun `nextInt stays within bound`() {
        val rng = DeterministicRng(99)
        repeat(10_000) { assertTrue(rng.nextInt(6) in 0 until 6) }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `nextInt rejects non-positive bound`() {
        DeterministicRng(1).nextInt(0)
    }
}
