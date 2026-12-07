package com.territory.feature.match

import com.territory.core.model.ConfigJson
import com.territory.core.model.MatchConfig
import com.territory.core.sim.Match
import com.territory.core.sim.checksum
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DemoDriverTest {
    private val root = File(System.getProperty("territory.root"))
    private val config =
        MatchConfig(
            ConfigJson.parseLevel(File(root, "assets/levels/demo_40.json").readText()),
            ConfigJson.parseBalance(File(root, "assets/config/balance.json").readText()),
        )

    private fun run(ticks: Int): Match {
        val match = Match(config)
        val driver = DemoDriver(seed = 2026, targetFleets = 60, maxCommandsPerTick = 6)
        repeat(ticks) {
            driver.drive(match)
            match.step()
        }
        return match
    }

    @Test
    fun `demo level has 40 nodes and keeps about 60 fleets in the air`() {
        val match = run(20 * 20)
        assertEquals(40, match.nodes.size)
        assertTrue("fleets ${match.fleets.size}", match.fleets.size >= 45)
    }

    @Test
    fun `demo is deterministic`() {
        assertEquals(run(600).checksum(), run(600).checksum())
    }
}
