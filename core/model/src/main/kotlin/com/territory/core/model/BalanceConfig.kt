package com.territory.core.model

import kotlinx.serialization.Serializable

private const val PERMILLE_ONE = 1000

/**
 * Числа балансу матчу. Джерело — `assets/config/balance.json` (CLAUDE.md правило 5).
 *
 * @property fleetSpeedUnitsPerSec швидкість загону в логічних одиницях поля за секунду.
 * @property sendPermille частка юнітів вузла, що вилітає при відправці, × 1000.
 * @property nodeTypes параметри кожного типу вузла.
 */
@Serializable
data class BalanceConfig(
    val fleetSpeedUnitsPerSec: Int,
    val sendPermille: Int,
    val nodeTypes: Map<NodeType, NodeTypeStats>,
) {
    init {
        require(fleetSpeedUnitsPerSec > 0) { "fleetSpeedUnitsPerSec must be > 0" }
        require(sendPermille in 1..PERMILLE_ONE) { "sendPermille must be in 1..1000" }
        NodeType.entries.forEach { type -> require(type in nodeTypes) { "nodeTypes is missing $type" } }
    }

    /** Параметри типу вузла [type]. */
    fun stats(type: NodeType): NodeTypeStats = nodeTypes.getValue(type)
}

/**
 * Параметри одного типу вузла (GAME_DESIGN.md §2.6).
 *
 * @property genRateMilliPerSec генерація: юнітів × 1000 за секунду.
 * @property capacity ємність у юнітах, до якої вузол генерує сам.
 * @property attackerPermille множник нападників, що прибувають на вузол, × 1000 (фортеця < 1000).
 */
@Serializable
data class NodeTypeStats(
    val genRateMilliPerSec: Int,
    val capacity: Int,
    val attackerPermille: Int,
) {
    init {
        require(genRateMilliPerSec >= 0) { "genRateMilliPerSec must be >= 0" }
        require(capacity >= 0) { "capacity must be >= 0" }
        require(attackerPermille > 0) { "attackerPermille must be > 0" }
    }
}
