package com.territory.core.model

/**
 * Усе, що визначає матч. Той самий [MatchConfig] + та сама послідовність команд
 * дають ідентичний матч (ARCHITECTURE.md §3.5).
 *
 * @property level мапа і учасники.
 * @property balance числа балансу.
 * @property playerModifiers модифікатори за id гравця; відсутній гравець — [PlayerModifiers.NEUTRAL].
 */
data class MatchConfig(
    val level: LevelConfig,
    val balance: BalanceConfig,
    val playerModifiers: Map<Int, PlayerModifiers> = emptyMap(),
) {
    /** Модифікатори гравця [playerId]. */
    fun modifiersOf(playerId: Int): PlayerModifiers = playerModifiers[playerId] ?: PlayerModifiers.NEUTRAL
}
