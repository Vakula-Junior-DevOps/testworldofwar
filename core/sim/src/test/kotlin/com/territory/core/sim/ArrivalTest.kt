package com.territory.core.sim

import com.territory.core.model.MatchEvent
import com.territory.core.model.NodeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArrivalTest {
    // Вузол 0 гравця 1, вузол 1 — ціль, вузол 2 — далекий вузол гравця 2 (щоб матч не завершився).
    private fun attack(
        sent: Int,
        garrison: Int,
        type: NodeType = NodeType.NORMAL,
    ): Match {
        val m = match(node(100, 100, 1, sent * 2), node(100, 500, 0, garrison, type), node(900, 1500, 2, 1))
        m.send(1, to = 1, 0)
        m.runUntilNoFleets()
        return m
    }

    @Test
    fun `fleet of 10 on garrison of 10 leaves node to its owner with 0`() {
        val m = attack(sent = 10, garrison = 10)
        assertEquals(0, m.nodes[1].owner)
        assertEquals(0, m.nodes[1].unitsMilli)
    }

    @Test
    fun `fleet of 11 on garrison of 10 captures with 1 left`() {
        val m = attack(sent = 11, garrison = 10)
        assertEquals(1, m.nodes[1].owner)
        assertEquals(1, m.nodes[1].units)
        assertEquals(1_000, m.nodes[1].unitsMilli)
    }

    @Test
    fun `smaller fleet only reduces garrison`() {
        val m = attack(sent = 4, garrison = 10)
        assertEquals(0, m.nodes[1].owner)
        assertEquals(6_000, m.nodes[1].unitsMilli)
    }

    @Test
    fun `fortress multiplies attackers by 670 permille rounded down to a milli-unit`() {
        // 15 × 0.67 = 10.05 > 10 → захоплено, лишилось 0.05 (50 milli, на екрані 0).
        val captured = attack(sent = 15, garrison = 10, type = NodeType.FORTRESS)
        assertEquals(1, captured.nodes[1].owner)
        assertEquals(50, captured.nodes[1].unitsMilli)

        // 14 × 0.67 = 9.38 < 10 → вузол тримається з 0.62.
        val held = attack(sent = 14, garrison = 10, type = NodeType.FORTRESS)
        assertEquals(0, held.nodes[1].owner)
        assertEquals(620, held.nodes[1].unitsMilli)

        // 3 × 0.67 = 2.01: множник не округлює до цілих юнітів.
        val small = attack(sent = 3, garrison = 10, type = NodeType.FORTRESS)
        assertEquals(10_000 - 2_010, small.nodes[1].unitsMilli)
    }

    @Test
    fun `fortress does not weaken reinforcements of its owner`() {
        val m = match(node(100, 100, 1, 20), node(100, 500, 1, 0, NodeType.FORTRESS), node(900, 1500, 2, 1))
        m.send(1, to = 1, 0)
        m.runUntilNoFleets()
        assertTrue(m.nodes[1].unitsMilli >= 10_000)
    }

    @Test
    fun `hostile arrival emits hit and capture events`() {
        val m = match(node(100, 100, 1, 22), node(100, 500, 0, 10), node(900, 1500, 2, 1))
        m.send(1, to = 1, 0)
        val events = m.runUntilNoFleets()
        assertEquals(MatchEvent.Launched(0), events.first())
        val hit = events.indexOf(MatchEvent.Hit(1, 11))
        val captured = events.indexOf(MatchEvent.Captured(1, 0, 1))
        assertTrue(hit >= 0 && captured == hit + 1)
    }

    @Test
    fun `fleet progress goes from 0 to 1000`() {
        val m = match(node(100, 100, 1, 20), node(100, 500, 0, 10), node(900, 1500, 2, 1))
        m.send(1, to = 1, 0)
        m.step()
        val fleet = m.fleets.single()
        assertEquals(400_000, fleet.distanceMu)
        assertEquals(5_000, fleet.traveledMu)
        assertEquals(12, fleet.progressMilli)
        assertEquals(0, fleet.previousTraveledMu)
        m.step()
        assertEquals(5_000, fleet.previousTraveledMu)
        assertEquals(0, fleet.fromNode)
        assertEquals(10, fleet.count)
    }
}
