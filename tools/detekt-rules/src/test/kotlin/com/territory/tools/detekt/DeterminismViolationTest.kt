package com.territory.tools.detekt

import dev.detekt.test.TestConfig
import dev.detekt.test.lint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeterminismViolationTest {
    private fun findings(code: String) = DeterminismViolation(TestConfig()).lint(code).size

    private fun assertReported(code: String) = assertTrue("not reported: $code", findings(code) > 0)

    @Test
    fun `Float and Double types and literals are reported`() {
        assertReported("val a: Float = TODO()")
        assertReported("fun f(x: Double?) = Unit")
        assertReported("val a = 1.5")
        assertReported("val a = 2f")
        assertReported("val a = 3.toDouble()")
        assertReported("val a = 3.toFloat()")
    }

    @Test
    fun `Random is reported in any form`() {
        assertReported("import kotlin.random.Random")
        assertReported("val a = java.util.Random(1)")
        assertReported("fun f() = kotlin.random.Random.nextInt()")
        assertReported("import java.util.concurrent.ThreadLocalRandom")
    }

    @Test
    fun `HashMap and HashSet are reported`() {
        assertReported("val a = hashMapOf(1 to 2)")
        assertReported("val a = hashSetOf(1)")
        assertReported("val a = HashMap<Int, Int>()")
        assertReported("val a: HashSet<Int> = HashSet()")
        assertReported("import java.util.HashMap")
    }

    @Test
    fun `system time is reported`() {
        assertReported("fun f() = System.currentTimeMillis()")
        assertReported("fun f() = System.nanoTime()")
        assertReported("import java.time.Instant")
    }

    @Test
    fun `deterministic code passes`() {
        val code =
            """
            class Rng(private var state: Long) {
                fun next(): Long = state xor (state shl 13)
            }
            val ordered = linkedMapOf(1 to 2)
            val list = ArrayList<Int>()
            val x = 1_000 * 3 / 7
            val milli: Int = 50
            """.trimIndent()
        assertEquals(0, findings(code))
    }
}
