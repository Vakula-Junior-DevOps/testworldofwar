package com.territory.core.balance

import com.territory.core.model.MatchConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DumpTest {
    private val assets = Assets(File(System.getProperty("territory.root")))

    private fun dump(): Pair<String, Long> {
        val out = StringBuilder()
        val match = Dump(out).run(MatchConfig(assets.level("test_01"), assets.balance()), ScriptedDriver(), 20 * 600)
        return out.toString() to match.tick.toLong()
    }

    @Test
    fun `test_01 dump plays a match with captures and is reproducible`() {
        val (first, _) = dump()
        val (second, _) = dump()
        assertEquals(first, second)
        assertTrue(first.contains("capture node"))
        assertTrue(first.contains("result: "))
    }

    @Test
    fun `args parsing`() {
        assertEquals(
            mapOf("level" to "test_01", "dump" to "", "max-sec" to "30"),
            parseArgs(arrayOf("--level", "test_01", "--dump", "--max-sec", "30")),
        )
    }
}
