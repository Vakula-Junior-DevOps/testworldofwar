package com.territory.feature.match

import com.territory.core.model.Command
import com.territory.core.sim.DeterministicRng
import com.territory.core.sim.Match

/**
 * Демо-вхід для Фази 2, поки немає керування (Фаза 3) і ботів (Фаза 4): тримає в повітрі
 * приблизно [targetFleets] загонів випадковими, але детермінованими командами.
 * Не бот: жодної стратегії — лише навантаження й рух для перевірки рендера.
 */
class DemoDriver(
    seed: Long,
    private val targetFleets: Int,
    private val maxCommandsPerTick: Int,
) {
    private val rng = DeterministicRng(seed)

    /** Віддати команди на поточний тік. */
    fun drive(match: Match) {
        val nodes = match.nodes
        var issued = 0
        var attempts = 0
        while (match.fleets.size + issued < targetFleets && issued < maxCommandsPerTick && attempts < MAX_ATTEMPTS) {
            attempts++
            val from = nodes[rng.nextInt(nodes.size)]
            val to = rng.nextInt(nodes.size)
            if (from.owner != 0 && from.units >= MIN_UNITS_TO_SEND && to != from.id) {
                match.submit(Command.Send(from.owner, listOf(from.id), to))
                issued++
            }
        }
    }

    private companion object {
        const val MAX_ATTEMPTS = 64
        const val MIN_UNITS_TO_SEND = 2
    }
}
