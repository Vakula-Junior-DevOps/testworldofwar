package com.territory.feature.match

import android.graphics.Canvas
import android.graphics.Paint
import com.territory.core.sim.Match
import com.territory.ui.design.MatchStyle
import com.territory.ui.design.Palette

/** Debug-оверлей (ROADMAP Фаза 2, п. 8): FPS, тік, загони, вузли, алокації за кадр. Без алокацій. */
class DebugOverlay(
    style: MatchStyle,
    density: Float,
) {
    private val paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Palette.DEBUG_TEXT
            textSize = style.debugTextDp * density
            fontFeatureSettings = "tnum"
        }
    private val text = TextBuffer(CAPACITY)
    private val margin = style.debugTextDp * density

    /** Намалювати статистику. [allocPerFrame] < 0 — не вимірювалось. */
    fun draw(
        canvas: Canvas,
        match: Match,
        fps: Int,
        allocPerFrame: Int,
    ) {
        text
            .clear()
            .append("FPS ")
            .append(fps)
            .append("  tick ")
            .append(match.tick)
            .append("  fleets ")
            .append(match.fleets.size)
            .append("  nodes ")
            .append(match.nodes.size)
        if (allocPerFrame >= 0) text.append("  alloc/frame ").append(allocPerFrame)
        canvas.drawText(text.chars, 0, text.length, margin, margin * 2, paint)
    }

    private companion object {
        const val CAPACITY = 96
    }
}
