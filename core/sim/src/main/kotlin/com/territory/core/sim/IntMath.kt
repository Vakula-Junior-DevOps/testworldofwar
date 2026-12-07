package com.territory.core.sim

/** Цілочисельний квадратний корінь (округлення вниз). Без дробових чисел — детерміновано. */
internal fun isqrt(n: Long): Long {
    require(n >= 0) { "n must be non-negative" }
    if (n < 2) return n
    var x = n
    var y = (x + 1) / 2
    while (y < x) {
        x = y
        y = (x + n / x) / 2
    }
    return x
}

/** Відстань між точками в milli-units (цілочисельно, округлення вниз). */
internal fun distanceMu(
    x1: Int,
    y1: Int,
    x2: Int,
    y2: Int,
): Int {
    val dx = (x2 - x1).toLong()
    val dy = (y2 - y1).toLong()
    return isqrt(dx * dx + dy * dy).toInt()
}
