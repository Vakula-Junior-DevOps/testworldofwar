package com.territory.feature.match

import com.territory.core.sim.DeterministicRng
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Розкладки крапок хмари загону (ARCHITECTURE.md §4.2): позиції детерміновані від `fleet.id`,
 * щоб хмара не «тремтіла». Рахуються один раз; у кадрі — тільки читання масиву.
 * Координати — частки радіуса хмари в системі загону (вісь X — напрям польоту).
 */
class FleetCloud(
    private val maxDots: Int,
) {
    private val offsets = FloatArray(VARIANTS * maxDots * 2)

    init {
        val rng = DeterministicRng(SEED)
        for (variant in 0 until VARIANTS) {
            for (dot in 0 until maxDots) {
                // Рівномірно по диску, трохи витягнуто вздовж курсу.
                val r = sqrt(rng.nextInt(STEPS) / STEPS.toFloat())
                val angle = rng.nextInt(STEPS) / STEPS.toFloat() * FULL_TURN_RAD
                val base = (variant * maxDots + dot) * 2
                offsets[base] = r * cos(angle) * ALONG_COURSE_STRETCH
                offsets[base + 1] = r * sin(angle)
            }
        }
    }

    /** Кількість крапок для загону з [count] юнітів. */
    fun dotCount(count: Int): Int = minOf(count, maxDots)

    /** Зміщення крапки [dot] загону [fleetId] уздовж курсу (частка радіуса). */
    fun along(
        fleetId: Int,
        dot: Int,
    ): Float = offsets[index(fleetId, dot)]

    /** Зміщення крапки [dot] загону [fleetId] поперек курсу (частка радіуса). */
    fun across(
        fleetId: Int,
        dot: Int,
    ): Float = offsets[index(fleetId, dot) + 1]

    private fun index(
        fleetId: Int,
        dot: Int,
    ): Int = (Math.floorMod(fleetId, VARIANTS) * maxDots + dot) * 2

    private companion object {
        const val VARIANTS = 16
        const val SEED = 0x51A7L
        const val STEPS = 1 shl 16
        const val FULL_TURN_RAD = (2.0 * Math.PI).toFloat()
        const val ALONG_COURSE_STRETCH = 1.3f
    }
}
