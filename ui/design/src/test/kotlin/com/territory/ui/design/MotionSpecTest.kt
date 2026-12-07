package com.territory.ui.design

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class MotionSpecTest {
    private val spec =
        MotionSpec.parse(
            File(System.getProperty("territory.root"), "assets/config/motion.json").readText(),
        )

    @Test
    fun `motion json matches GAME_DESIGN 9_5`() {
        assertEquals(350, spec.nodeAppear.durationMs)
        assertEquals(40, spec.nodeAppear.staggerMs)
        assertEquals(Easing.EASE_OUT_BACK, spec.nodeAppear.easing)
        assertEquals(120, spec.launchRecoil.durationMs)
        assertEquals(150, spec.hit.durationMs)
        assertEquals(150, spec.capture.shakeMs)
        assertEquals(90f, spec.capture.rotationDeg, 0f)
        assertTrue(spec.capture.shardsMin in 2..spec.capture.shardsMax && spec.capture.shardsMax <= 4)
    }
}
