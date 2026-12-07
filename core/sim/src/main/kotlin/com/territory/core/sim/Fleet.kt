package com.territory.core.sim

/**
 * Загін у польоті — одна сутність незалежно від кількості юнітів (ARCHITECTURE.md §3.1).
 *
 * @property distanceMu довжина шляху від [fromNode] до [toNode] у milli-units.
 * @property speedMuPerTick швидкість у milli-units за тік (з урахуванням модифікаторів власника).
 */
class Fleet internal constructor(
    val id: Int,
    val owner: Int,
    val count: Int,
    val fromNode: Int,
    val toNode: Int,
    val distanceMu: Int,
    val speedMuPerTick: Int,
) {
    /** Пройдений шлях у milli-units. */
    var traveledMu: Int = 0
        internal set

    /** Частка пройденого шляху: 0..1000. */
    val progressMilli: Int
        get() = if (distanceMu == 0) MILLI else (traveledMu.toLong() * MILLI / distanceMu).toInt()

    /** Шлях, пройдений на попередньому тіку: рендер інтерполює між ним і [traveledMu]. */
    val previousTraveledMu: Int get() = maxOf(0, traveledMu - speedMuPerTick)

    internal val hasArrived: Boolean get() = traveledMu >= distanceMu
}
