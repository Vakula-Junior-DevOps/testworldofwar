package com.territory.core.model

import kotlinx.serialization.Serializable

/** Тип вузла (GAME_DESIGN.md §2.6). Числа для кожного типу — у `balance.json`. */
@Serializable
enum class NodeType {
    /** Звичайний вузол. */
    NORMAL,

    /** Фабрика: швидко генерує, мало вміщає. */
    FACTORY,

    /** Фортеця: повільно генерує, багато вміщає, послаблює нападників. */
    FORTRESS,
}
