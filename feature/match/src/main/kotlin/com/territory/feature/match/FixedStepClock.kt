package com.territory.feature.match

/**
 * Фіксований крок симуляції при довільній частоті кадрів (ARCHITECTURE.md §4.1).
 * [advance] каже, скільки тіків прогнати за кадр; [alpha] — частка до наступного тіку для інтерполяції.
 */
class FixedStepClock(
    stepMs: Int,
    private val maxStepsPerFrame: Int,
) {
    private val stepNs = stepMs * NANOS_PER_MS
    private var accumulatorNs = 0L

    /** Частка 0..1 між останнім і наступним тіком. */
    val alpha: Float get() = accumulatorNs.toFloat() / stepNs

    /** Додати [deltaNs] реального часу, повернути кількість тіків до виконання. */
    fun advance(deltaNs: Long): Int {
        accumulatorNs += deltaNs.coerceIn(0L, stepNs * maxStepsPerFrame)
        var steps = 0
        while (accumulatorNs >= stepNs && steps < maxStepsPerFrame) {
            accumulatorNs -= stepNs
            steps++
        }
        // Не накопичувати борг після паузи/зависання: інакше буде «перемотка».
        if (accumulatorNs >= stepNs) accumulatorNs = stepNs - 1
        return steps
    }

    /** Скинути накопичений час (новий матч, повернення з паузи). */
    fun reset() {
        accumulatorNs = 0L
    }

    private companion object {
        const val NANOS_PER_MS = 1_000_000L
    }
}
