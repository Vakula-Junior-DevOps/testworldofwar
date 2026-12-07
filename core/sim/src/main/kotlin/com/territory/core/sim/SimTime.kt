package com.territory.core.sim

/** Фіксований крок симуляції (ARCHITECTURE.md §3.5): 20 тіків на секунду, час = тік × [TICK_MS]. */
object SimTime {
    /** Тривалість тіку в мілісекундах. */
    const val TICK_MS: Int = 50

    /** Кількість мілісекунд у секунді. */
    const val MS_PER_SECOND: Int = 1000

    /** Тіків за секунду. */
    const val TICKS_PER_SECOND: Int = MS_PER_SECOND / TICK_MS

    /** Час тіку [tick] у мілісекундах матчу. */
    fun tickToMs(tick: Int): Long = tick.toLong() * TICK_MS
}

/** Множник milli-units: 1 юніт = 1000 milli, 1 логічна одиниця поля = 1000 Mu. */
internal const val MILLI: Int = 1000

/** Множник ×1.0 у permille. */
internal const val PERMILLE_ONE: Int = 1000
