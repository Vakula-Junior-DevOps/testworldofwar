package com.territory.ui.design

import com.territory.core.model.PlayerKind
import com.territory.core.model.PlayerSlot

/** Герб — друга ознака команди поряд із кольором (GAME_DESIGN.md §6.1, §9.2). */
enum class Crest {
    /** Диск. */
    DISC,

    /** Горизонтальна смуга. */
    BAR,

    /** Трикутник. */
    TRIANGLE,

    /** Косий хрест. */
    SALTIRE,
}

/**
 * Вигляд команди: колір, герб і чи потрібен тонкий чорний контур (охра на кремовому, §9.2).
 * Скіни цього не змінюють ніколи (CLAUDE.md правило 6).
 */
data class TeamStyle(
    val color: Int,
    val crest: Crest,
    val outlined: Boolean,
)

/** Розподіл кольорів і гербів між учасниками рівня. */
object TeamStyles {
    /** Людина — завжди червона з диском. */
    val PLAYER: TeamStyle = TeamStyle(Palette.PLAYER_RED, Crest.DISC, outlined = false)

    /** Боти в порядку появи: чорний, ультрамарин, охра. */
    val BOTS: List<TeamStyle> =
        listOf(
            TeamStyle(Palette.INK, Crest.BAR, outlined = false),
            TeamStyle(Palette.BOT_BLUE, Crest.TRIANGLE, outlined = false),
            TeamStyle(Palette.BOT_OCHRE, Crest.SALTIRE, outlined = true),
        )

    /**
     * Стиль кожного учасника, індекс = id гравця (0 — нейтральні, `null`).
     * Людина отримує червоний; якщо людини немає (бот-проти-бота), червоний бере перший бот.
     */
    fun forPlayers(players: List<PlayerSlot>): Array<TeamStyle?> {
        require(players.size <= BOTS.size + 1) { "at most ${BOTS.size + 1} players have a palette color" }
        val ordered = players.sortedBy { it.id }
        val human = ordered.firstOrNull { it.kind == PlayerKind.HUMAN } ?: ordered.first()
        val result = arrayOfNulls<TeamStyle>(ordered.maxOf { it.id } + 1)
        result[human.id] = PLAYER
        ordered.filter { it !== human }.forEachIndexed { index, slot -> result[slot.id] = BOTS[index] }
        return result
    }
}
