package com.territory.feature.match

import com.territory.core.sim.DeterministicRng
import com.territory.ui.design.Palette

/** Декоративна фігура фону в логічних одиницях поля (GAME_DESIGN.md §9.4). */
sealed interface DecorShape {
    /** Прозорість 0..1. */
    val alpha: Float

    /** Повернута смуга. */
    data class Bar(
        val cx: Float,
        val cy: Float,
        val length: Float,
        val thickness: Float,
        val angleDeg: Float,
        override val alpha: Float,
    ) : DecorShape

    /** Коло. */
    data class Disc(
        val cx: Float,
        val cy: Float,
        val radius: Float,
        override val alpha: Float,
    ) : DecorShape
}

/**
 * Композиція фону: 2–4 великі фігури під діагональними кутами, прозорість 6–10%.
 * Детермінована від seed мапи — у кожного рівня своя, але щоразу та сама.
 */
object BackgroundComposition {
    /** Seed композиції для рівня з id [levelId] (стабільний між запусками й пристроями). */
    fun seedOf(levelId: String): Long = levelId.hashCode().toLong() * SEED_SPREAD + SEED_SALT

    /** Згенерувати фігури для поля [width]×[height]. */
    fun generate(
        seed: Long,
        width: Int,
        height: Int,
    ): List<DecorShape> {
        val rng = DeterministicRng(seed)
        val count = MIN_SHAPES + rng.nextInt(MAX_SHAPES - MIN_SHAPES + 1)
        val shortSide = minOf(width, height).toFloat()
        return List(count) { index ->
            val cx = width * fraction(rng)
            val cy = height * fraction(rng)
            val alpha = Palette.DECOR_ALPHA_MIN + (Palette.DECOR_ALPHA_MAX - Palette.DECOR_ALPHA_MIN) * fraction(rng)
            // Перша фігура — завжди смуга: діагональ задає композицію.
            if (index == 0 || rng.nextInt(DISC_ONE_IN) != 0) {
                val sign = if (rng.nextInt(2) == 0) 1f else -1f
                DecorShape.Bar(
                    cx = cx,
                    cy = cy,
                    length = shortSide * (BAR_LENGTH_MIN + BAR_LENGTH_SPAN * fraction(rng)),
                    thickness = shortSide * (BAR_THICK_MIN + BAR_THICK_SPAN * fraction(rng)),
                    angleDeg = sign * (ANGLE_MIN + (ANGLE_MAX - ANGLE_MIN) * fraction(rng)),
                    alpha = alpha,
                )
            } else {
                DecorShape.Disc(cx, cy, shortSide * (DISC_R_MIN + DISC_R_SPAN * fraction(rng)), alpha)
            }
        }
    }

    private fun fraction(rng: DeterministicRng): Float = rng.nextInt(FRACTION_STEPS) / FRACTION_STEPS.toFloat()

    private const val MIN_SHAPES = 2
    private const val MAX_SHAPES = 4
    private const val DISC_ONE_IN = 3
    private const val FRACTION_STEPS = 10_000
    private const val ANGLE_MIN = 20f
    private const val ANGLE_MAX = 65f
    private const val BAR_LENGTH_MIN = 0.9f
    private const val BAR_LENGTH_SPAN = 0.9f
    private const val BAR_THICK_MIN = 0.06f
    private const val BAR_THICK_SPAN = 0.16f
    private const val DISC_R_MIN = 0.18f
    private const val DISC_R_SPAN = 0.22f
    private const val SEED_SPREAD = 0x9E3779B1L
    private const val SEED_SALT = 0x5DEECE66DL
}
