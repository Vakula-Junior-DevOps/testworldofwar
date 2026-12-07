package com.territory.core.model

import kotlinx.serialization.Serializable

/**
 * Єдиний канал, яким прокачка гравця потрапляє в симуляцію (ARCHITECTURE.md §3.4).
 * Значення за замовчуванням — нейтральні: з ними симуляція поводиться так, ніби прокачки немає.
 *
 * @property genRatePermille множник швидкості генерації × 1000 (1000 = ×1.0).
 * @property fleetSpeedPermille множник швидкості загонів × 1000.
 * @property capacityPermille множник ємності вузлів × 1000.
 * @property startBonus додаткові юніти на кожному стартовому вузлі гравця.
 */
@Serializable
data class PlayerModifiers(
    val genRatePermille: Int = NEUTRAL_PERMILLE,
    val fleetSpeedPermille: Int = NEUTRAL_PERMILLE,
    val capacityPermille: Int = NEUTRAL_PERMILLE,
    val startBonus: Int = 0,
) {
    init {
        require(genRatePermille >= 0) { "genRatePermille must be >= 0" }
        require(fleetSpeedPermille > 0) { "fleetSpeedPermille must be > 0" }
        require(capacityPermille >= 0) { "capacityPermille must be >= 0" }
        require(startBonus >= 0) { "startBonus must be >= 0" }
    }

    /** Константи модифікаторів. */
    companion object {
        /** Множник ×1.0 у permille. */
        const val NEUTRAL_PERMILLE: Int = 1000

        /** Нейтральні модифікатори: прокачки немає. */
        val NEUTRAL: PlayerModifiers = PlayerModifiers()
    }
}
