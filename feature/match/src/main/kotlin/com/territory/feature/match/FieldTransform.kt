package com.territory.feature.match

/**
 * Перетворення логічних одиниць поля в пікселі екрана: поле вписується в екран зі збереженням пропорцій
 * і центрується.
 */
class FieldTransform {
    /** Пікселів на логічну одиницю. */
    var scale: Float = 1f
        private set
    private var offsetX = 0f
    private var offsetY = 0f

    /** Вписати поле [fieldWidth]×[fieldHeight] у екран [screenWidth]×[screenHeight] з полем [paddingPx]. */
    fun fit(
        fieldWidth: Int,
        fieldHeight: Int,
        screenWidth: Int,
        screenHeight: Int,
        paddingPx: Float,
    ) {
        val availableW = screenWidth - 2 * paddingPx
        val availableH = screenHeight - 2 * paddingPx
        scale = minOf(availableW / fieldWidth, availableH / fieldHeight)
        offsetX = (screenWidth - fieldWidth * scale) / 2f
        offsetY = (screenHeight - fieldHeight * scale) / 2f
    }

    /** X екрана для milli-units поля. */
    fun x(mu: Float): Float = offsetX + mu / MILLI * scale

    /** Y екрана для milli-units поля. */
    fun y(mu: Float): Float = offsetY + mu / MILLI * scale

    /** Довжина в пікселях для логічних одиниць. */
    fun length(units: Float): Float = units * scale

    private companion object {
        const val MILLI = 1000f
    }
}
