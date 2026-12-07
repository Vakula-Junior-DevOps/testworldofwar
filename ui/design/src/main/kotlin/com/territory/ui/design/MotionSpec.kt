package com.territory.ui.design

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private val MotionJson = Json { ignoreUnknownKeys = false }

/**
 * Тривалості, криві й амплітуди анімацій матчу (GAME_DESIGN.md §9.5). Джерело — `assets/config/motion.json`;
 * у коді рендера їх немає (DoD Фази 2).
 */
@Serializable
data class MotionSpec(
    val nodeAppear: NodeAppear,
    val launchRecoil: LaunchRecoil,
    val hit: Hit,
    val capture: Capture,
    val fleet: FleetMotion,
) {
    /** Поява вузлів на старті: влітають з повороту по черзі. */
    @Serializable
    data class NodeAppear(
        val durationMs: Int,
        val staggerMs: Int,
        val fromRotationDeg: Float,
        val easing: Easing,
    )

    /** Вузол сіпається назад від цілі при запуску загону. */
    @Serializable
    data class LaunchRecoil(
        val durationMs: Int,
        val distanceDp: Float,
        val easing: Easing,
    )

    /** Удар об вузол: зсув убік і підскок числа. */
    @Serializable
    data class Hit(
        val durationMs: Int,
        val shiftDp: Float,
        val numberBumpScale: Float,
        val easing: Easing,
    )

    /** Захоплення: оберт фігури, смуги кольору загарбника, трус екрана. */
    @Serializable
    data class Capture(
        val durationMs: Int,
        val rotationDeg: Float,
        val easing: Easing,
        val shardsMin: Int,
        val shardsMax: Int,
        val shardLengthDp: Float,
        val shardWidthDp: Float,
        val shardDistanceDp: Float,
        val shardDurationMs: Int,
        val shardEasing: Easing,
        val shakeDp: Float,
        val shakeMs: Int,
    )

    /** Політ загону: легке хвилювання хмари. */
    @Serializable
    data class FleetMotion(
        val wobbleAmplitudeDp: Float,
        val wobblePeriodMs: Int,
    )

    /** Розбір `motion.json`. */
    companion object {
        /** Розібрати текст `motion.json`. Невідомі поля — помилка. */
        fun parse(text: String): MotionSpec = MotionJson.decodeFromString(serializer(), text)
    }
}
