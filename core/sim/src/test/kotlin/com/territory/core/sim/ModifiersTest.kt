package com.territory.core.sim

import com.territory.core.model.Command
import com.territory.core.model.PlayerModifiers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModifiersTest {
    private val nodes =
        arrayOf(
            node(100, 100, 1, 0),
            node(900, 100, 2, 0),
            node(100, 900, 0, 30),
            node(900, 900, 0, 30),
        )

    @Test
    fun `gen rate modifier scales generation of that player only`() {
        val m = match(*nodes, modifiers = mapOf(2 to PlayerModifiers(genRatePermille = 1500)))
        m.run(SimTime.TICKS_PER_SECOND * 2)
        assertEquals(2_000, m.nodes[0].unitsMilli)
        assertEquals(3_000, m.nodes[1].unitsMilli)
    }

    @Test
    fun `fleet speed modifier halves travel time at 2000 permille`() {
        fun arrivalTick(mods: Map<Int, PlayerModifiers>): Int {
            val m = match(node(100, 100, 1, 20), node(100, 900, 0, 5), node(900, 1500, 2, 1), modifiers = mods)
            m.send(1, to = 1, 0)
            m.runUntilNoFleets()
            return m.tick
        }
        assertEquals(SimTime.TICKS_PER_SECOND * 8, arrivalTick(emptyMap()))
        assertEquals(SimTime.TICKS_PER_SECOND * 4, arrivalTick(mapOf(1 to PlayerModifiers(fleetSpeedPermille = 2000))))
    }

    @Test
    fun `capacity modifier raises the generation cap`() {
        val mods = mapOf(1 to PlayerModifiers(capacityPermille = 1500))
        val m = match(node(100, 100, 1, 49), node(900, 100, 2, 49), modifiers = mods)
        m.run(SimTime.TICKS_PER_SECOND * 60)
        assertEquals(75_000, m.nodes[0].unitsMilli)
        assertEquals(50_000, m.nodes[1].unitsMilli)
    }

    @Test
    fun `start bonus is added to starting nodes of that player only`() {
        val m = match(*nodes, modifiers = mapOf(1 to PlayerModifiers(startBonus = 15)))
        assertEquals(15_000, m.nodes[0].unitsMilli)
        assertEquals(0, m.nodes[1].unitsMilli)
        assertEquals(30_000, m.nodes[2].unitsMilli)
    }

    @Test
    fun `neutral modifiers change nothing`() {
        val plain = match(*nodes)
        val neutral = match(*nodes, modifiers = mapOf(1 to PlayerModifiers.NEUTRAL, 2 to PlayerModifiers()))
        listOf(plain, neutral).forEach { m ->
            m.submit(Command.Send(1, listOf(0), 2))
            m.submit(Command.Send(2, listOf(1), 3))
        }
        repeat(SimTime.TICKS_PER_SECOND * 30) { tick ->
            if (tick % 40 == 0) {
                listOf(plain, neutral).forEach { m ->
                    m.send(1, to = 3, 0, 2)
                    m.send(2, to = 2, 1, 3)
                }
            }
            assertEquals(plain.step(), neutral.step())
            assertEquals(plain.checksum(), neutral.checksum())
        }
        assertTrue(plain.tick > 0)
    }
}
