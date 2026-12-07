package com.territory.core.sim

import com.territory.core.model.Command
import com.territory.core.model.MatchEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CommandTest {
    private fun twoPlayers() =
        match(node(100, 100, 1, 20), node(900, 1500, 2, 20), node(500, 800, 0, 5), node(100, 500, 1, 7))

    @Test
    fun `send takes 50 percent rounded down`() {
        val m = twoPlayers()
        m.send(1, to = 2, 3)
        m.step()
        assertEquals(3, m.fleets.single().count)
    }

    @Test
    fun `send takes at least one unit`() {
        val m = match(node(100, 100, 1, 1), node(900, 1500, 2, 1), node(500, 800, 0, 5))
        m.send(1, to = 2, 0)
        m.step()
        assertEquals(1, m.fleets.single().count)
        assertTrue(m.nodes[0].unitsMilli < 1_000)
    }

    @Test
    fun `cannot send from a node of another player`() {
        val m = twoPlayers()
        m.send(1, to = 2, 1)
        assertEquals(emptyList<MatchEvent>(), m.step())
        assertTrue(m.fleets.isEmpty())
    }

    @Test
    fun `invalid commands are ignored`() {
        val m = twoPlayers()
        m.send(1, to = 99, 0)
        m.send(1, to = 0, 0)
        m.send(1, to = 2, -1, 42)
        m.send(7, to = 2, 0)
        m.step()
        assertTrue(m.fleets.isEmpty())
        assertEquals(20_000 + 50, m.nodes[0].unitsMilli)
    }

    @Test
    fun `empty node sends nothing`() {
        val m = match(node(100, 100, 1, 0), node(900, 1500, 2, 1), node(500, 800, 0, 5))
        m.send(1, to = 2, 0)
        m.step()
        assertTrue(m.fleets.isEmpty())
    }

    @Test
    fun `multiselect sends 50 percent from each node, duplicates once`() {
        val m = twoPlayers()
        m.send(1, to = 2, 0, 3, 0)
        val events = m.step()
        assertEquals(listOf(MatchEvent.Launched(0), MatchEvent.Launched(1)), events)
        assertEquals(listOf(10, 3), m.fleets.map { it.count })
        assertEquals(listOf(0, 3), m.fleets.map { it.fromNode })
    }

    @Test
    fun `commands apply on the next step in playerId order`() {
        val m = twoPlayers()
        m.submit(Command.Send(2, listOf(1), 2))
        m.submit(Command.Send(1, listOf(0), 2))
        assertTrue(m.fleets.isEmpty())
        m.step()
        assertEquals(listOf(1, 2), m.fleets.map { it.owner })
        assertEquals(listOf(0, 1), m.fleets.map { it.id })
    }

    @Test
    fun `fleet to own node reinforces`() {
        val m = twoPlayers()
        m.send(1, to = 3, 0)
        m.runUntilNoFleets()
        assertTrue(m.nodes[3].unitsMilli >= 17_000)
    }
}
