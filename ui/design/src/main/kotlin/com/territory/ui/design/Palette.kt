package com.territory.ui.design

/**
 * Палітра супрематизму (GAME_DESIGN.md §9.2). Єдине місце, де в коді живуть кольори гри (ARGB).
 */
object Palette {
    /** Полотно — кремовий папір. */
    const val CANVAS: Int = 0xFFF1EBDD.toInt()

    /** Чорнило: бот 1, число на нейтральному, контури. */
    const val INK: Int = 0xFF141414.toInt()

    /** Гравець — завжди супрематичний червоний. */
    const val PLAYER_RED: Int = 0xFFC8261C.toInt()

    /** Бот 2 — ультрамарин. */
    const val BOT_BLUE: Int = 0xFF2B6CC4.toInt()

    /** Бот 3 — охра. */
    const val BOT_OCHRE: Int = 0xFFE0A21B.toInt()

    /** Нейтральні — теплий сірий, тільки контур. */
    const val NEUTRAL: Int = 0xFFB7AF9F.toInt()

    /** Число на заливці. */
    const val NUMBER_ON_FILL: Int = CANVAS

    /** Число на нейтральному вузлі. */
    const val NUMBER_ON_NEUTRAL: Int = INK

    /** Колір декору фону (прозорість — [DECOR_ALPHA_MIN]..[DECOR_ALPHA_MAX]). */
    const val DECOR: Int = INK

    /** Мінімальна прозорість декору фону. */
    const val DECOR_ALPHA_MIN: Float = 0.06f

    /** Максимальна прозорість декору фону. */
    const val DECOR_ALPHA_MAX: Float = 0.10f

    /** Колір debug-оверлею (поверх полотна). */
    const val DEBUG_TEXT: Int = INK
}
