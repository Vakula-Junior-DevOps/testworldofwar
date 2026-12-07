package com.territory.core.model

import kotlinx.serialization.Serializable

/**
 * Рівень у форматі `assets/levels/<id>.json` (ARCHITECTURE.md §6.1).
 * Координати — логічні одиниці поля; поле вертикальне.
 */
@Serializable
data class LevelConfig(
    val id: String,
    val name: String,
    val width: Int,
    val height: Int,
    val players: List<PlayerSlot>,
    val nodes: List<NodeSpec>,
    val stars: StarsSpec? = null,
) {
    init {
        require(width > 0 && height > 0) { "level $id: field size must be positive" }
        // У кожному матчі є щонайменше один суперник (GAME_DESIGN.md §2.5).
        require(players.size >= MIN_PLAYERS) { "level $id: needs at least $MIN_PLAYERS players" }
        require(players.map { it.id }.distinct().size == players.size) { "level $id: duplicate player ids" }
        players.forEach { require(it.id >= 1) { "level $id: player ids start at 1" } }
        val playerIds = players.map { it.id }.toSet()
        nodes.forEachIndexed { index, node ->
            require(node.owner == NEUTRAL_OWNER || node.owner in playerIds) {
                "level $id: node $index has unknown owner ${node.owner}"
            }
            require(node.x in 0..width && node.y in 0..height) { "level $id: node $index is outside the field" }
        }
    }

    /** Константи рівня. */
    companion object {
        /** Власник нейтрального вузла. */
        const val NEUTRAL_OWNER: Int = 0

        /** Мінімум учасників: гравець і щонайменше один суперник. */
        const val MIN_PLAYERS: Int = 2
    }
}

/** Учасник рівня. [difficulty] задається тільки для ботів. */
@Serializable
data class PlayerSlot(
    val id: Int,
    val kind: PlayerKind,
    val difficulty: BotDifficulty? = null,
)

/** Хто керує учасником. */
@Serializable
enum class PlayerKind {
    /** Людина. */
    HUMAN,

    /** Бот. */
    BOT,
}

/** Рівні складності бота (GAME_DESIGN.md §3.2). */
@Serializable
enum class BotDifficulty {
    /** Легкий. */
    EASY,

    /** Нормальний. */
    NORMAL,

    /** Важкий. */
    HARD,

    /** Кошмар. */
    NIGHTMARE,
}

/** Стартовий стан вузла. [owner] = 0 — нейтральний. */
@Serializable
data class NodeSpec(
    val x: Int,
    val y: Int,
    val owner: Int,
    val units: Int,
    val type: NodeType,
) {
    init {
        require(units >= 0) { "units must be >= 0" }
    }
}

/** Умови зірок рівня. */
@Serializable
data class StarsSpec(
    val timeSec: Int,
)
