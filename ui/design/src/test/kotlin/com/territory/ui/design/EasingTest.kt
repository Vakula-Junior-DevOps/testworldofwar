package com.territory.ui.design

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EasingTest {
    @Test
    fun `every curve starts at 0 and ends at 1`() {
        Easing.entries.forEach { easing ->
            assertEquals("$easing at 0", 0f, easing.apply(0f), 1e-4f)
            assertEquals("$easing at 1", 1f, easing.apply(1f), 1e-4f)
        }
    }

    @Test
    fun `input is clamped`() {
        Easing.entries.forEach { easing ->
            assertEquals(easing.apply(0f), easing.apply(-1f), 1e-6f)
            assertEquals(easing.apply(1f), easing.apply(2f), 1e-6f)
        }
    }

    @Test
    fun `back and elastic overshoot, cubic does not`() {
        val samples = (1..99).map { it / 100f }
        assertTrue(samples.any { Easing.EASE_OUT_BACK.apply(it) > 1f })
        assertTrue(samples.any { Easing.EASE_OUT_ELASTIC.apply(it) > 1f })
        assertTrue(samples.all { Easing.EASE_OUT_CUBIC.apply(it) in 0f..1f })
        assertTrue(samples.all { Easing.EASE_IN_OUT_CUBIC.apply(it) in 0f..1f })
    }

    @Test
    fun `out curves are ahead of linear, in curves behind`() {
        assertTrue(Easing.EASE_OUT_CUBIC.apply(0.3f) > 0.3f)
        assertTrue(Easing.EASE_IN_CUBIC.apply(0.3f) < 0.3f)
        assertEquals(0.5f, Easing.EASE_IN_OUT_CUBIC.apply(0.5f), 1e-6f)
        assertEquals(0.25f, Easing.LINEAR.apply(0.25f), 0f)
    }
}
