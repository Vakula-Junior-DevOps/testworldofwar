package com.territory.core.balance

import com.territory.core.model.MatchConfig
import com.territory.core.model.MatchEvent
import com.territory.core.sim.Match
import com.territory.core.sim.SimTime
import com.territory.core.sim.checksum

/** Текстовий хід матчу: події, періодичний стан вузлів і підсумок. */
class Dump(
    private val out: Appendable,
    private val statusEveryTicks: Int = SimTime.TICKS_PER_SECOND * STATUS_EVERY_SEC,
) {
    /** Зіграти матч [config] зі [driver] не довше [maxTicks] тіків. */
    fun run(
        config: MatchConfig,
        driver: ScriptedDriver,
        maxTicks: Int,
    ): Match {
        val match = Match(config)
        out.appendLine(
            "level ${config.level.id} \"${config.level.name}\": ${match.nodes.size} nodes, players ${match.playerIds}",
        )
        status(match)
        while (!match.isOver && match.tick < maxTicks) {
            driver.commands(match).forEach(match::submit)
            val time = time(match.tick)
            match.step().forEach { out.appendLine("$time ${describe(it, match)}") }
            if (match.tick % statusEveryTicks == 0) status(match)
        }
        status(match)
        val result =
            when {
                match.isOver -> "winner ${match.winner ?: "none (draw)"}"
                else -> "not finished"
            }
        out.appendLine("result: $result after ${time(match.tick)}, checksum ${match.checksum()}")
        return match
    }

    private fun describe(
        event: MatchEvent,
        match: Match,
    ): String =
        when (event) {
            is MatchEvent.Launched -> {
                val fleet = match.fleets.first { it.id == event.fleet }
                "launch  fleet#${fleet.id} p${fleet.owner} x${fleet.count}: node ${fleet.fromNode} -> ${fleet.toNode}"
            }
            is MatchEvent.Hit -> "hit     node ${event.node} -${event.damage}"
            is MatchEvent.Captured -> "capture node ${event.node}: p${event.from} -> p${event.to}"
        }

    private fun status(match: Match) {
        val nodes = match.nodes.joinToString(" ") { "${it.id}:p${it.owner}/${it.units}" }
        out.appendLine("${time(match.tick)} state   $nodes | fleets ${match.fleets.size}")
    }

    private fun time(tick: Int): String {
        val ms = SimTime.tickToMs(tick)
        val sec = ms / SimTime.MS_PER_SECOND
        val centis = ms % SimTime.MS_PER_SECOND / CENTIS_DIVISOR
        return "[%4d.%02ds]".format(sec, centis)
    }

    private companion object {
        const val STATUS_EVERY_SEC = 10
        const val CENTIS_DIVISOR = 10
    }
}
