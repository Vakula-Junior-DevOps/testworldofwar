package com.territory.core.sim

import com.territory.core.model.BalanceConfig
import com.territory.core.model.Command
import com.territory.core.model.LevelConfig
import com.territory.core.model.MatchConfig
import com.territory.core.model.NodeSpec
import com.territory.core.model.NodeType
import com.territory.core.model.NodeTypeStats
import com.territory.core.model.PlayerKind
import com.territory.core.model.PlayerModifiers
import com.territory.core.model.PlayerSlot

/** Баланс для тестів — ті самі числа, що в GAME_DESIGN.md §2.6. */
val TEST_BALANCE =
    BalanceConfig(
        fleetSpeedUnitsPerSec = 100,
        sendPermille = 500,
        nodeTypes =
            mapOf(
                NodeType.NORMAL to NodeTypeStats(genRateMilliPerSec = 1000, capacity = 50, attackerPermille = 1000),
                NodeType.FACTORY to NodeTypeStats(genRateMilliPerSec = 2000, capacity = 30, attackerPermille = 1000),
                NodeType.FORTRESS to NodeTypeStats(genRateMilliPerSec = 500, capacity = 80, attackerPermille = 670),
            ),
    )

fun node(
    x: Int,
    y: Int,
    owner: Int,
    units: Int,
    type: NodeType = NodeType.NORMAL,
) = NodeSpec(x, y, owner, units, type)

fun level(
    vararg nodes: NodeSpec,
    players: Int = 2,
) = LevelConfig(
    id = "test",
    name = "test",
    width = 1000,
    height = 1600,
    players = (1..players).map { PlayerSlot(it, PlayerKind.BOT) },
    nodes = nodes.toList(),
)

fun match(
    vararg nodes: NodeSpec,
    players: Int = 2,
    modifiers: Map<Int, PlayerModifiers> = emptyMap(),
) = Match(MatchConfig(level(*nodes, players = players), TEST_BALANCE, modifiers))

fun Match.send(
    player: Int,
    to: Int,
    vararg from: Int,
) = submit(Command.Send(player, from.toList(), to))

/** Крутити тіки, доки загонів у повітрі не лишиться (або до [maxTicks]). Повертає всі події. */
fun Match.runUntilNoFleets(maxTicks: Int = 10_000): List<com.territory.core.model.MatchEvent> {
    val events = ArrayList<com.territory.core.model.MatchEvent>()
    events += step()
    var guard = 0
    while (fleets.isNotEmpty() && guard++ < maxTicks) events += step()
    return events
}

fun Match.run(ticks: Int) = repeat(ticks) { step() }
