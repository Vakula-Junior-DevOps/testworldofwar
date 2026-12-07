package com.territory.core.sim

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VictoryTest {
    @Test
    fun `last player with nodes wins`() {
        val m = match(node(100, 100, 1, 40), node(100, 500, 2, 1))
        m.send(1, to = 1, 0)
        m.runUntilNoFleets()
        assertTrue(m.isOver)
        assertEquals(1, m.winner)
        assertFalse(m.isAlive(2))
    }

    @Test
    fun `fleet in the air keeps a player alive`() {
        // Гравець 2 відправляє загін на сильний нейтрал, поки гравець 1 забирає його єдиний вузол.
        val m = match(node(100, 100, 1, 40), node(100, 300, 2, 2), node(900, 1500, 0, 50))
        m.send(2, to = 2, 1)
        m.send(1, to = 1, 0)
        m.run(SimTime.TICKS_PER_SECOND * 3)
        assertEquals(1, m.nodes[1].owner)
        assertTrue(m.isAlive(2))
        assertFalse(m.isOver)

        m.runUntilNoFleets()
        assertTrue(m.isOver)
        assertEquals(1, m.winner)
    }

    @Test
    fun `step after the end does nothing`() {
        val m = match(node(100, 100, 1, 40), node(100, 500, 2, 1))
        m.send(1, to = 1, 0)
        m.runUntilNoFleets()
        val tick = m.tick
        assertTrue(m.step().isEmpty())
        assertEquals(tick, m.tick)
    }

    @Test
    fun `three players - match goes on until one is left`() {
        val m = match(node(100, 100, 1, 40), node(100, 500, 2, 1), node(900, 1500, 3, 1), players = 3)
        m.send(1, to = 1, 0)
        m.runUntilNoFleets()
        assertFalse(m.isOver)
        assertNull(m.winner)
    }

    @Test
    fun `single player level is not ended by elimination rule`() {
        val m = match(node(100, 100, 1, 10), node(500, 500, 0, 5), players = 1)
        m.run(100)
        assertFalse(m.isOver)
    }
}
