package com.territory.core.sim

/**
 * Загін у польоті — одна сутність незалежно від кількості юнітів (ARCHITECTURE.md §3.1).
 *
 * @property distanceMu довжина шляху від [fromNode] до [toNode] у milli-units.
 */
class Fleet internal constructor(
    val id: Int,
    val owner: Int,
    val count: Int,
    val fromNode: Int,
    val toNode: Int,
    val distanceMu: Int,
    internal val speedMuPerTick: Int,
) {
    /** Пройдений шлях у milli-units. */
    var traveledMu: Int = 0
        internal set

    /** Частка пройденого шляху: 0..1000. */
    val progressMilli: Int
        get() = if (distanceMu == 0) MILLI else (traveledMu.toLong() * MILLI / distanceMu).toInt()

    internal val hasArrived: Boolean get() = traveledMu >= distanceMu
}
