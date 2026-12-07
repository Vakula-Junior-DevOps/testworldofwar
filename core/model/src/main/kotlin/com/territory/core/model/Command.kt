package com.territory.core.model

/**
 * Єдиний вхід у симуляцію (ARCHITECTURE.md §3.3). І людина, і бот віддають команди;
 * стан матчу напряму не змінює ніхто.
 */
sealed interface Command {
    /** Гравець, від імені якого віддано команду. */
    val playerId: Int

    /**
     * Відправити частку юнітів з кожного вузла [from] на вузол [to] (GAME_DESIGN.md §2.2).
     * Вузли з [from], що не належать гравцю, ігноруються.
     */
    data class Send(
        override val playerId: Int,
        val from: List<Int>,
        val to: Int,
    ) : Command
}
