package com.territory.core.sim

import com.territory.core.model.NodeType
import org.junit.Assert.assertEquals
import org.junit.Test

class GenerationTest {
    @Test
    fun `owned normal node generates 1 unit per second`() {
        val m = match(node(100, 100, 1, 0), node(900, 1500, 2, 0))
        m.run(SimTime.TICKS_PER_SECOND)
        assertEquals(1_000, m.nodes[0].unitsMilli)
    }

    @Test
    fun `factory generates 2 and fortress 0_5 units per second`() {
        val m =
            match(
                node(100, 100, 1, 0, NodeType.FACTORY),
                node(500, 100, 1, 0, NodeType.FORTRESS),
                node(900, 1500, 2, 0),
            )
        m.run(SimTime.TICKS_PER_SECOND * 2)
        assertEquals(4_000, m.nodes[0].unitsMilli)
        assertEquals(1_000, m.nodes[1].unitsMilli)
    }

    @Test
    fun `generation stops at capacity`() {
        val m =
            match(
                node(100, 100, 1, 49),
                node(500, 100, 1, 29, NodeType.FACTORY),
                node(900, 1500, 2, 79, NodeType.FORTRESS),
            )
        m.run(SimTime.TICKS_PER_SECOND * 10)
        assertEquals(50_000, m.nodes[0].unitsMilli)
        assertEquals(30_000, m.nodes[1].unitsMilli)
        assertEquals(80_000, m.nodes[2].unitsMilli)
    }

    @Test
    fun `reinforcement can exceed capacity and generation then waits`() {
        val m = match(node(100, 100, 1, 50), node(100, 500, 1, 40), node(900, 1500, 2, 1))
        m.send(1, to = 0, 1)
        m.runUntilNoFleets()
        assertEquals(70_000, m.nodes[0].unitsMilli)

        m.run(SimTime.TICKS_PER_SECOND * 5)
        assertEquals(70_000, m.nodes[0].unitsMilli)

        // Відправили 35 → 35 < 50, генерація відновилась.
        m.send(1, to = 1, 0)
        m.run(SimTime.TICKS_PER_SECOND)
        assertEquals(36_000, m.nodes[0].unitsMilli)
    }

    @Test
    fun `neutral nodes do not generate`() {
        val m = match(node(100, 100, 1, 1), node(500, 500, 0, 7), node(900, 1500, 2, 1))
        m.run(SimTime.TICKS_PER_SECOND * 10)
        assertEquals(7_000, m.nodes[1].unitsMilli)
    }
}
