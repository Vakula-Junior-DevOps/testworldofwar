package com.territory.core.balance

import com.territory.core.model.Command
import com.territory.core.sim.Match
import com.territory.core.sim.SimTime

/**
 * Найпростіший вхід для `--dump`, поки ботів ще немає (вони — Фаза 4).
 * Раз на [intervalTicks] кожен живий учасник відправляє юнітів зі свого найбільшого вузла
 * на найближчий чужий. Це заглушка харнесу, а не бот: жодної оцінки ризику, жодної стратегії.
 */
class ScriptedDriver(
    private val intervalTicks: Int = DEFAULT_INTERVAL_TICKS,
) {
    /** Команди на поточний тік матчу [match]. */
    fun commands(match: Match): List<Command> {
        if (match.tick % intervalTicks != 0) return emptyList()
        return match.playerIds.mapNotNull { player -> commandFor(match, player) }
    }

    private fun commandFor(
        match: Match,
        player: Int,
    ): Command? {
        val source =
            match.nodes
                .filter { it.owner == player && it.units > 1 }
                .maxWithOrNull(compareBy({ it.unitsMilli }, { -it.id }))
        val target =
            source?.let { from ->
                match.nodes
                    .filter { it.owner != player }
                    .minWithOrNull(compareBy({ distanceSquared(from.xMu, from.yMu, it.xMu, it.yMu) }, { it.id }))
            }
        return if (source != null && target != null) Command.Send(player, listOf(source.id), target.id) else null
    }

    private fun distanceSquared(
        x1: Int,
        y1: Int,
        x2: Int,
        y2: Int,
    ): Long {
        val dx = (x2 - x1).toLong()
        val dy = (y2 - y1).toLong()
        return dx * dx + dy * dy
    }

    private companion object {
        const val DEFAULT_INTERVAL_TICKS = SimTime.TICKS_PER_SECOND * 2
    }
}
