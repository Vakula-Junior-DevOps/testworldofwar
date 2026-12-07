package com.territory.core.sim

import com.territory.core.model.Command
import com.territory.core.model.MatchConfig
import com.territory.core.model.NodeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class DeterminismTest {
    private val config =
        MatchConfig(
            level(
                node(200, 1400, 1, 20),
                node(800, 200, 2, 20),
                node(200, 1000, 0, 10, NodeType.FACTORY),
                node(800, 600, 0, 10, NodeType.FACTORY),
                node(500, 800, 0, 30, NodeType.FORTRESS),
                node(800, 1200, 0, 15),
                node(200, 400, 0, 15),
                node(500, 1500, 3, 20),
                players = 3,
            ),
            TEST_BALANCE,
        )

    /** Сценарій команд: (тік, команда). Генерується seeded RNG, тож однаковий щоразу. */
    private fun script(seed: Long): List<Pair<Int, Command>> {
        val rng = DeterministicRng(seed)
        val nodeCount = config.level.nodes.size
        return (0 until TICKS).flatMap { tick ->
            if (rng.nextInt(10) != 0) return@flatMap emptyList()
            val player = 1 + rng.nextInt(3)
            val from = List(1 + rng.nextInt(3)) { rng.nextInt(nodeCount) }
            listOf(tick to Command.Send(player, from, rng.nextInt(nodeCount)))
        }
    }

    private data class Outcome(
        val checksum: Long,
        val eventsHash: Int,
        val tick: Int,
        val winner: Int?,
    )

    private fun play(script: List<Pair<Int, Command>>): Outcome {
        val m = Match(config)
        val byTick = script.groupBy({ it.first }, { it.second })
        var eventsHash = 1
        repeat(TICKS) { tick ->
            byTick[tick]?.forEach(m::submit)
            eventsHash = 31 * eventsHash + m.step().hashCode()
        }
        return Outcome(m.checksum(), eventsHash, m.tick, m.winner)
    }

    @Test
    fun `same config and commands give identical result 1000 times in a row`() {
        val commands = script(seed = 42)
        val reference = play(commands)
        repeat(RUNS - 1) { run ->
            assertEquals("run ${run + 2}", reference, play(commands))
        }
    }

    @Test
    fun `different commands give a different match`() {
        assertNotEquals(play(script(seed = 42)).checksum, play(script(seed = 43)).checksum)
    }

    private companion object {
        const val RUNS = 1000
        const val TICKS = 3000
    }
}
