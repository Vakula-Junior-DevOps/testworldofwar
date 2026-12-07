package com.territory.feature.match

import org.junit.Assert.assertEquals
import org.junit.Test

class FixedStepClockTest {
    private val ms = 1_000_000L

    @Test
    fun `60 Hz frames run 20 Hz ticks with growing alpha`() {
        val clock = FixedStepClock(stepMs = 50, maxStepsPerFrame = 5)
        var ticks = 0
        repeat(60) { ticks += clock.advance(16_666_667L) }
        assertEquals(20, ticks)
    }

    @Test
    fun `alpha is the fraction to the next tick`() {
        val clock = FixedStepClock(stepMs = 50, maxStepsPerFrame = 5)
        assertEquals(0, clock.advance(25 * ms))
        assertEquals(0.5f, clock.alpha, 1e-6f)
        assertEquals(1, clock.advance(35 * ms))
        assertEquals(0.2f, clock.alpha, 1e-6f)
    }

    @Test
    fun `long pause does not cause a catch-up burst`() {
        val clock = FixedStepClock(stepMs = 50, maxStepsPerFrame = 5)
        assertEquals(5, clock.advance(10_000 * ms))
        assertEquals(true, clock.alpha < 1f)
        assertEquals(0, clock.advance(0))
    }

    @Test
    fun `reset clears accumulated time`() {
        val clock = FixedStepClock(stepMs = 50, maxStepsPerFrame = 5)
        clock.advance(40 * ms)
        clock.reset()
        assertEquals(0f, clock.alpha, 0f)
        assertEquals(0, clock.advance(40 * ms))
    }
}
