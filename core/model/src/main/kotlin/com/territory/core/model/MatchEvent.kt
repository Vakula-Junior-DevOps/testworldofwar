package com.territory.core.model

/** Подія тіку для рендера (ARCHITECTURE.md §3.7). Симуляція не знає, як її показати. */
sealed interface MatchEvent {
    /** Вузол [node] перейшов від гравця [from] до гравця [to] (0 — нейтральний). */
    data class Captured(
        val node: Int,
        val from: Int,
        val to: Int,
    ) : MatchEvent

    /** Ворожий загін ударив по вузлу [node] з силою [damage] юнітів (після множника фортеці). */
    data class Hit(
        val node: Int,
        val damage: Int,
    ) : MatchEvent

    /** Загін [fleet] вилетів. */
    data class Launched(
        val fleet: Int,
    ) : MatchEvent
}
