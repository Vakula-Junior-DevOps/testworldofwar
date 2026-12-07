package com.territory.ui.design

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin

/**
 * Криві згладжування (ARCHITECTURE.md §4.2). Усі анімації беруть криві звідси; яку саме —
 * задає `motion.json`. Вхід і вихід — частка часу 0..1 (вихід `easeOutBack`/`easeOutElastic` виходить за 1).
 */
@Serializable
enum class Easing {
    /** Рівномірно. */
    @SerialName("linear")
    LINEAR,

    /** Різкий старт, плавна зупинка. */
    @SerialName("easeOutCubic")
    EASE_OUT_CUBIC,

    /** Плавний старт, різка зупинка. */
    @SerialName("easeInCubic")
    EASE_IN_CUBIC,

    /** Плавно на обох кінцях. */
    @SerialName("easeInOutCubic")
    EASE_IN_OUT_CUBIC,

    /** З перельотом за ціль і поверненням. */
    @SerialName("easeOutBack")
    EASE_OUT_BACK,

    /** Пружина. */
    @SerialName("easeOutElastic")
    EASE_OUT_ELASTIC,
    ;

    /** Значення кривої для частки часу [t] (обрізається до 0..1). Канонічні формули easings.net. */
    @Suppress("MagicNumber")
    fun apply(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        return when (this) {
            LINEAR -> x
            EASE_OUT_CUBIC -> 1f - (1f - x).pow(3)
            EASE_IN_CUBIC -> x * x * x
            EASE_IN_OUT_CUBIC -> if (x < HALF) 4f * x * x * x else 1f - (-2f * x + 2f).pow(3) / 2f
            EASE_OUT_BACK -> 1f + BACK_C3 * (x - 1f).pow(3) + BACK_C1 * (x - 1f).pow(2)
            EASE_OUT_ELASTIC -> elastic(x)
        }
    }
}

// Константи поза companion: у @Serializable enum приватний companion ламає генерований serializer() (Kotlin IR).
private const val HALF = 0.5f
private const val BACK_C1 = 1.70158f
private const val BACK_C3 = BACK_C1 + 1f
private const val ELASTIC_C4 = (2.0 * PI / 3.0).toFloat()
private const val ELASTIC_DECAY = -10f
private const val ELASTIC_FREQ = 10f
private const val ELASTIC_PHASE = 0.75f

private fun elastic(x: Float): Float =
    when (x) {
        0f -> 0f
        1f -> 1f
        else -> 2f.pow(ELASTIC_DECAY * x) * sin((x * ELASTIC_FREQ - ELASTIC_PHASE) * ELASTIC_C4) + 1f
    }
