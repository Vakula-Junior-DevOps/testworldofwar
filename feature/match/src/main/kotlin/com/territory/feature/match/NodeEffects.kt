package com.territory.feature.match

/**
 * Стан анімацій вузлів (GAME_DESIGN.md §9.5) у плоских масивах: подія записує час старту,
 * кадр лише читає. [NONE] — анімації немає.
 */
class NodeEffects(
    nodeCount: Int,
) {
    /** Старт появи вузла. */
    val appearStartMs = LongArray(nodeCount)

    /** Старт віддачі при запуску загону. */
    val recoilStartMs = LongArray(nodeCount) { NONE }

    /** Напрям віддачі (одиничний вектор, екранні осі). */
    val recoilDirX = FloatArray(nodeCount)

    /** Напрям віддачі (одиничний вектор, екранні осі). */
    val recoilDirY = FloatArray(nodeCount)

    /** Старт удару. */
    val hitStartMs = LongArray(nodeCount) { NONE }

    /** Старт захоплення. */
    val captureStartMs = LongArray(nodeCount) { NONE }

    /** Колір вузла до захоплення. */
    val capturePrevColor = IntArray(nodeCount)

    /** Вузли з'являються по черзі, починаючи з [startMs]. */
    fun startAppear(
        startMs: Long,
        staggerMs: Int,
    ) {
        for (i in appearStartMs.indices) appearStartMs[i] = startMs + i.toLong() * staggerMs
        recoilStartMs.fill(NONE)
        hitStartMs.fill(NONE)
        captureStartMs.fill(NONE)
    }

    /** Константи. */
    companion object {
        /** Анімації немає. */
        const val NONE: Long = Long.MIN_VALUE

        /** Частка 0..1 анімації, що стартувала о [startMs] і триває [durationMs]; поза нею — -1. */
        fun progress(
            nowMs: Long,
            startMs: Long,
            durationMs: Int,
        ): Float {
            if (startMs == NONE || nowMs < startMs) return -1f
            val elapsed = nowMs - startMs
            return if (elapsed >= durationMs) -1f else elapsed.toFloat() / durationMs
        }
    }
}
