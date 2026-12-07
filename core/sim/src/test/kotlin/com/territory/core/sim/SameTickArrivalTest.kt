package com.territory.core.sim

import com.territory.core.model.MatchEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SameTickArrivalTest {
    @Test
    fun `fleets arriving in one tick resolve by fleet id - lower id first`() {
        // Ціль (500, 800), нейтральна, 10. Обидва загони летять 400 одиниць.
        val m = match(node(500, 400, 1, 22), node(500, 800, 0, 10), node(500, 1200, 2, 10))
        m.send(1, to = 1, 0) // id 0: 11 юнітів
        m.send(2, to = 1, 2) // id 1: 5 юнітів
        val events = m.runUntilNoFleets()

        // id 0 першим: 11 > 10 → гравець 1 з 1; потім id 1: 5 > 1 → гравець 2 з 4.
        assertEquals(2, m.nodes[1].owner)
        assertEquals(4_000, m.nodes[1].unitsMilli)
        val first = events.indexOf(MatchEvent.Captured(1, 0, 1))
        val second = events.indexOf(MatchEvent.Captured(1, 1, 2))
        assertTrue(first in 0 until second)
    }

    @Test
    fun `order is by fleet id, not by player id`() {
        // Гравець 2 вилітає на тік раніше з точки на 5 одиниць (1 тік) далі — його загін має менший id,
        // а прибувають обидва в один тік.
        val m = match(node(500, 400, 1, 22), node(500, 800, 0, 10), node(500, 1205, 2, 10))
        m.send(2, to = 1, 2) // id 0: 5 юнітів, 81 тік
        m.step()
        m.send(1, to = 1, 0) // id 1: 11 юнітів, 80 тіків
        val events = m.runUntilNoFleets()

        // id 0 першим: 5 → 10 - 5 = 5 нейтральних; потім id 1: 11 > 5 → гравець 1 з 6.
        val hits = events.filterIsInstance<MatchEvent.Hit>()
        assertEquals(2, hits.size)
        assertEquals(1, m.nodes[1].owner)
        assertEquals(6_000, m.nodes[1].unitsMilli)
    }
}
