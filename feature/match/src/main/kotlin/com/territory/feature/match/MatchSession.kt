package com.territory.feature.match

import android.graphics.Canvas
import com.territory.core.model.MatchConfig
import com.territory.core.sim.Match
import com.territory.core.sim.SimTime
import com.territory.ui.design.MatchStyle
import com.territory.ui.design.MotionSpec
import com.territory.ui.design.TeamStyles

/**
 * Матч на екрані: симуляція з фіксованим кроком 20 Гц, рендер з інтерполяцією на частоті дисплея.
 * Усе — на рендер-потоці. На Фазі 2 вхід дає [DemoDriver]; після кінця матч перезапускається.
 */
class MatchSession(
    private val config: MatchConfig,
    motion: MotionSpec,
    style: MatchStyle,
    density: Float,
    private val driver: () -> DemoDriver,
) {
    private val renderer = MatchRenderer(style, motion, density)
    private val overlay = DebugOverlay(style, density)
    private val clock = FixedStepClock(SimTime.TICK_MS, MAX_STEPS_PER_FRAME)
    private val decor =
        BackgroundComposition.generate(
            BackgroundComposition.seedOf(config.level.id),
            config.level.width,
            config.level.height,
        )
    private val teams = TeamStyles.forPlayers(config.level.players)
    private var match = Match(config)
    private var demo = driver()
    private var width = 0
    private var height = 0
    private var endedAtMs = NodeEffects.NONE

    /** Поточний матч (для оверлею й тестів). */
    val current: Match get() = match

    /** Почати показ з моменту [nowMs]. */
    fun start(nowMs: Long) {
        clock.reset()
        renderer.bind(match, teams, nowMs)
    }

    /** Розмір поверхні змінився. */
    fun resize(
        newWidth: Int,
        newHeight: Int,
    ) {
        if (newWidth == width && newHeight == height) return
        width = newWidth
        height = newHeight
        renderer.layout(match, width, height, decor)
    }

    /** Просунути симуляцію на [deltaNs] реального часу. */
    fun update(
        deltaNs: Long,
        nowMs: Long,
    ) {
        val steps = clock.advance(deltaNs)
        repeat(steps) {
            if (!match.isOver) {
                demo.drive(match)
                renderer.onEvents(match.step(), match, nowMs)
            }
        }
        restartIfOver(nowMs)
    }

    /** Намалювати кадр. */
    fun draw(
        canvas: Canvas,
        nowMs: Long,
    ) {
        renderer.draw(canvas, match, clock.alpha, nowMs)
    }

    /** Намалювати debug-оверлей. */
    fun drawOverlay(
        canvas: Canvas,
        fps: Int,
        allocPerFrame: Int,
    ) {
        overlay.draw(canvas, match, fps, allocPerFrame)
    }

    private fun restartIfOver(nowMs: Long) {
        if (!match.isOver) return
        if (endedAtMs == NodeEffects.NONE) endedAtMs = nowMs
        if (nowMs - endedAtMs < RESTART_DELAY_MS) return
        endedAtMs = NodeEffects.NONE
        match = Match(config)
        demo = driver()
        renderer.bind(match, teams, nowMs)
        clock.reset()
    }

    private companion object {
        const val MAX_STEPS_PER_FRAME = 5
        const val RESTART_DELAY_MS = 1500L
    }
}
