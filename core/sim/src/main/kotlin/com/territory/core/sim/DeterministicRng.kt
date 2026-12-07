package com.territory.core.sim

/**
 * Seeded xorshift64 — єдине джерело випадковості для симуляції й ботів (CLAUDE.md правило 2).
 * Та сама [seed] дає ту саму послідовність на будь-якому пристрої.
 */
class DeterministicRng(
    seed: Long,
) {
    private var state: Long = if (seed == 0L) ZERO_SEED_REPLACEMENT else seed

    /** Наступне 64-бітне значення. */
    fun nextLong(): Long {
        var x = state
        x = x xor (x shl SHIFT_A)
        x = x xor (x ushr SHIFT_B)
        x = x xor (x shl SHIFT_C)
        state = x
        return x
    }

    /** Ціле в діапазоні `0 until bound`. */
    fun nextInt(bound: Int): Int {
        require(bound > 0) { "bound must be positive" }
        return ((nextLong() ushr 1) % bound).toInt()
    }

    private companion object {
        // xorshift64 не може стартувати з нуля.
        const val ZERO_SEED_REPLACEMENT: Long = 0x2545F4914F6CDD1DL
        const val SHIFT_A = 13
        const val SHIFT_B = 7
        const val SHIFT_C = 17
    }
}
