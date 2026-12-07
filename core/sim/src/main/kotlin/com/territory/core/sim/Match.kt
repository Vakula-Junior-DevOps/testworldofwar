package com.territory.core.sim

import com.territory.core.model.Command
import com.territory.core.model.LevelConfig
import com.territory.core.model.MatchConfig
import com.territory.core.model.MatchEvent
import com.territory.core.model.NodeType

/**
 * Детермінована симуляція матчу (ARCHITECTURE.md §3). Стан змінюється тільки в [step],
 * вхід — тільки команди через [submit].
 */
class Match(
    val config: MatchConfig,
) {
    /** Id учасників за зростанням. */
    val playerIds: List<Int> =
        config.level.players
            .map { it.id }
            .sorted()

    private val rules = MatchRules(config, playerIds)
    private val nodeList: List<Node> = createNodes(config)
    private val fleetList = ArrayList<Fleet>()
    private val pending = ArrayList<Command>()
    private var nextFleetId = 0

    /** Вузли в порядку id. */
    val nodes: List<Node> get() = nodeList

    /** Загони в повітрі в порядку id. */
    val fleets: List<Fleet> get() = fleetList

    /** Номер наступного тіку; час матчу = `SimTime.tickToMs(tick)`. */
    var tick: Int = 0
        private set

    /** Матч завершено: живих учасників лишилось не більше одного. */
    var isOver: Boolean = false
        private set

    /** Переможець, коли [isOver]; `null` — матч триває або нічия. */
    var winner: Int? = null
        private set

    /** Поставити команду в чергу; вона застосується на початку наступного [step]. */
    fun submit(command: Command) {
        pending += command
    }

    /** Чи має гравець [playerId] хоч один вузол або загін (GAME_DESIGN.md §2.5). */
    fun isAlive(playerId: Int): Boolean =
        nodeList.any { it.owner == playerId } || fleetList.any { it.owner == playerId }

    /** Ємність вузла [nodeId] для його поточного власника в milli; для нейтрального — 0 (не генерує). */
    fun capacityMilli(nodeId: Int): Int {
        val node = nodeList[nodeId]
        return if (node.owner == LevelConfig.NEUTRAL_OWNER) 0 else rules.capacityMilli(node.owner, node.type)
    }

    /** Один тік (ARCHITECTURE.md §3.6). Повертає події для рендера. Після кінця матчу нічого не робить. */
    fun step(): List<MatchEvent> {
        if (isOver) return emptyList()
        val events = ArrayList<MatchEvent>()
        applyCommands(events)
        generate()
        advanceFleets(events)
        checkVictory()
        tick++
        return events
    }

    // 1. Команди: у порядку playerId, далі в порядку надходження (sortedBy стабільний).
    private fun applyCommands(events: MutableList<MatchEvent>) {
        val commands = pending.sortedBy { it.playerId }
        pending.clear()
        commands.forEach { command ->
            when (command) {
                is Command.Send -> applySend(command, events)
            }
        }
    }

    private fun applySend(
        command: Command.Send,
        events: MutableList<MatchEvent>,
    ) {
        if (command.playerId !in playerIds || command.to !in nodeList.indices) return
        command.from.distinct().forEach { from ->
            if (from in nodeList.indices && from != command.to) {
                launch(nodeList[from], command.to, command.playerId, events)
            }
        }
    }

    private fun launch(
        source: Node,
        target: Int,
        playerId: Int,
        events: MutableList<MatchEvent>,
    ) {
        val units = source.units
        if (source.owner != playerId || units < 1) return
        val count = maxOf(1, units * config.balance.sendPermille / PERMILLE_ONE)
        source.unitsMilli -= count * MILLI
        val fleet =
            Fleet(
                id = nextFleetId++,
                owner = playerId,
                count = count,
                fromNode = source.id,
                toNode = target,
                distanceMu = distanceMu(source.xMu, source.yMu, nodeList[target].xMu, nodeList[target].yMu),
                speedMuPerTick = rules.fleetSpeedMuPerTick(playerId),
            )
        fleetList += fleet
        events += MatchEvent.Launched(fleet.id)
    }

    // 2. Генерація: тільки вузли гравців і тільки до ємності. Нейтральні не генерують.
    private fun generate() {
        nodeList.forEach { node ->
            if (node.owner == LevelConfig.NEUTRAL_OWNER) return@forEach
            val capacity = rules.capacityMilli(node.owner, node.type)
            if (node.unitsMilli < capacity) {
                node.unitsMilli = minOf(capacity, node.unitsMilli + rules.genMilliPerTick(node.owner, node.type))
            }
        }
    }

    // 3. Рух. 4. Прибуття — у порядку fleet.id (список і так упорядкований за id).
    private fun advanceFleets(events: MutableList<MatchEvent>) {
        fleetList.forEach { it.traveledMu = minOf(it.distanceMu, it.traveledMu + it.speedMuPerTick) }
        val arrived = fleetList.filter { it.hasArrived }
        fleetList.removeAll { it.hasArrived }
        arrived.forEach { resolveArrival(it, events) }
    }

    // GAME_DESIGN.md §2.3. Множник фортеці застосовується до нападників у milli-units з
    // округленням униз до 1 milli: 15 нападників × 670‰ = 10 050 milli (10.05 юніта).
    private fun resolveArrival(
        fleet: Fleet,
        events: MutableList<MatchEvent>,
    ) {
        val node = nodeList[fleet.toNode]
        if (node.owner == fleet.owner) {
            node.unitsMilli += fleet.count * MILLI
            return
        }
        val attackMilli = (fleet.count.toLong() * MILLI * rules.attackerPermille(node.type) / PERMILLE_ONE).toInt()
        events += MatchEvent.Hit(node.id, attackMilli / MILLI)
        if (attackMilli > node.unitsMilli) {
            val previousOwner = node.owner
            node.owner = fleet.owner
            node.unitsMilli = attackMilli - node.unitsMilli
            events += MatchEvent.Captured(node.id, previousOwner, fleet.owner)
        } else {
            node.unitsMilli -= attackMilli
        }
    }

    // 6. Перемога (GAME_DESIGN.md §2.5): на мапі лишився один учасник. Нейтральні вузли
    // не враховуються. Учасників завжди щонайменше двоє — це гарантує LevelConfig.
    private fun checkVictory() {
        val alive = playerIds.filter { isAlive(it) }
        if (alive.size <= 1) {
            isOver = true
            winner = alive.singleOrNull()
        }
    }
}

private fun createNodes(config: MatchConfig): List<Node> =
    config.level.nodes.mapIndexed { index, spec ->
        val bonus = if (spec.owner == LevelConfig.NEUTRAL_OWNER) 0 else config.modifiersOf(spec.owner).startBonus
        Node(
            id = index,
            xMu = spec.x * MILLI,
            yMu = spec.y * MILLI,
            type = spec.type,
            owner = spec.owner,
            unitsMilli = (spec.units + bonus) * MILLI,
        )
    }

/** Похідні числа матчу з балансу й модифікаторів, пораховані один раз. Масиви — за id гравця й типом. */
internal class MatchRules(
    config: MatchConfig,
    playerIds: List<Int>,
) {
    private val size = playerIds.max() + 1
    private val types = NodeType.entries
    private val genPerTick = Array(size) { IntArray(types.size) }
    private val capacity = Array(size) { IntArray(types.size) }
    private val fleetSpeed = IntArray(size)
    private val attacker = IntArray(types.size) { config.balance.stats(types[it]).attackerPermille }

    init {
        val balance = config.balance
        playerIds.forEach { player ->
            val mods = config.modifiersOf(player)
            types.forEach { type ->
                val stats = balance.stats(type)
                genPerTick[player][type.ordinal] =
                    (stats.genRateMilliPerSec.toLong() * mods.genRatePermille * SimTime.TICK_MS / PER_MILLION).toInt()
                capacity[player][type.ordinal] =
                    (stats.capacity.toLong() * MILLI * mods.capacityPermille / PERMILLE_ONE).toInt()
            }
            val speedMuPerSec = balance.fleetSpeedUnitsPerSec.toLong() * MILLI * mods.fleetSpeedPermille / PERMILLE_ONE
            fleetSpeed[player] = (speedMuPerSec * SimTime.TICK_MS / SimTime.MS_PER_SECOND).toInt().coerceAtLeast(1)
        }
    }

    fun genMilliPerTick(
        player: Int,
        type: NodeType,
    ): Int = genPerTick[player][type.ordinal]

    fun capacityMilli(
        player: Int,
        type: NodeType,
    ): Int = capacity[player][type.ordinal]

    fun fleetSpeedMuPerTick(player: Int): Int = fleetSpeed[player]

    fun attackerPermille(type: NodeType): Int = attacker[type.ordinal]

    private companion object {
        const val PER_MILLION: Long = 1_000_000L
    }
}
