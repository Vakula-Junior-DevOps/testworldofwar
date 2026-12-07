package com.territory.feature.match

import com.territory.ui.design.MotionSpec
import kotlin.math.PI
import kotlin.math.sin

/** Зсув вузла від віддачі при запуску й удару (GAME_DESIGN.md §9.5), у пікселях. */
class NodeOffsets(
    private val motion: MotionSpec,
    private val density: Float,
) {
    /** Зсув по X. */
    fun x(
        effects: NodeEffects,
        id: Int,
        nowMs: Long,
    ): Float = recoil(effects, id, nowMs) * effects.recoilDirX[id] + hitShift(effects, id, nowMs)

    /** Зсув по Y. */
    fun y(
        effects: NodeEffects,
        id: Int,
        nowMs: Long,
    ): Float = recoil(effects, id, nowMs) * effects.recoilDirY[id]

    // Назад від цілі й повернення: sin(π·t) дає 0 → максимум → 0.
    private fun recoil(
        effects: NodeEffects,
        id: Int,
        nowMs: Long,
    ): Float {
        val t = NodeEffects.progress(nowMs, effects.recoilStartMs[id], motion.launchRecoil.durationMs)
        if (t < 0f) return 0f
        return motion.launchRecoil.distanceDp * density * sin(PI.toFloat() * motion.launchRecoil.easing.apply(t))
    }

    // Убік і назад; сторона чергується за id, щоб сусідні вузли не сіпались синхронно.
    private fun hitShift(
        effects: NodeEffects,
        id: Int,
        nowMs: Long,
    ): Float {
        val t = NodeEffects.progress(nowMs, effects.hitStartMs[id], motion.hit.durationMs)
        if (t < 0f) return 0f
        val side = if (id % 2 == 0) 1f else -1f
        return side * motion.hit.shiftDp * density * sin(PI.toFloat() * motion.hit.easing.apply(t))
    }
}
