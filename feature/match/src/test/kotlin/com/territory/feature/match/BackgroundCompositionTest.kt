package com.territory.feature.match

import com.territory.ui.design.Palette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class BackgroundCompositionTest {
    @Test
    fun `same level gives the same composition`() {
        val seed = BackgroundComposition.seedOf("c_07")
        assertEquals(BackgroundComposition.generate(seed, 1000, 1600), BackgroundComposition.generate(seed, 1000, 1600))
    }

    @Test
    fun `different levels give different compositions`() {
        assertNotEquals(
            BackgroundComposition.generate(BackgroundComposition.seedOf("c_01"), 1000, 1600),
            BackgroundComposition.generate(BackgroundComposition.seedOf("c_02"), 1000, 1600),
        )
    }

    @Test
    fun `2 to 4 diagonal shapes at 6 to 10 percent alpha, first is a bar`() {
        (1..200).forEach { level ->
            val shapes = BackgroundComposition.generate(BackgroundComposition.seedOf("lvl_$level"), 1000, 1600)
            assertTrue(shapes.size in 2..4)
            assertTrue(shapes.first() is DecorShape.Bar)
            shapes.forEach { shape ->
                assertTrue(shape.alpha in Palette.DECOR_ALPHA_MIN..Palette.DECOR_ALPHA_MAX)
                if (shape is DecorShape.Bar) assertTrue(abs(shape.angleDeg) in 20f..65f)
            }
        }
    }
}
