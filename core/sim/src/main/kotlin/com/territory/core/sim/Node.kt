package com.territory.core.sim

import com.territory.core.model.NodeType

/**
 * Вузол у матчі. Змінюється тільки симуляцією.
 *
 * @property id індекс вузла (порядок у рівні).
 * @property xMu позиція X у milli-units поля.
 * @property yMu позиція Y у milli-units поля.
 */
class Node internal constructor(
    val id: Int,
    val xMu: Int,
    val yMu: Int,
    val type: NodeType,
    owner: Int,
    unitsMilli: Int,
) {
    /** Власник: 0 — нейтральний, 1..N — гравці. */
    var owner: Int = owner
        internal set

    /** Юніти × 1000 (дробова генерація без дробових чисел). */
    var unitsMilli: Int = unitsMilli
        internal set

    /** Цілі юніти, які бачить гравець. */
    val units: Int get() = unitsMilli / MILLI
}
