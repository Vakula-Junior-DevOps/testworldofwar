package com.territory.feature.match

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import com.territory.ui.design.Crest
import com.territory.ui.design.Palette

/**
 * Герб у кутку вузла (GAME_DESIGN.md §6.1, §9.2): кремова плашка з чорною емблемою,
 * однаково контрастна на будь-якому кольорі команди й читабельна в сірих тонах.
 */
class CrestPainter {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val triangle = Path()
    private var size = 0f

    /** Перебудувати геометрію під розмір плашки [sizePx]. */
    fun layout(sizePx: Float) {
        size = sizePx
        val h = sizePx * EMBLEM_HALF
        triangle.reset()
        triangle.moveTo(0f, -h)
        triangle.lineTo(h, h * TRIANGLE_BASE)
        triangle.lineTo(-h, h * TRIANGLE_BASE)
        triangle.close()
        stroke.strokeWidth = sizePx * BORDER
    }

    /** Намалювати герб [crest] з центром у ([cx], [cy]). */
    fun draw(
        canvas: Canvas,
        crest: Crest,
        cx: Float,
        cy: Float,
    ) {
        val half = size / 2f
        fill.color = Palette.CANVAS
        canvas.drawRect(cx - half, cy - half, cx + half, cy + half, fill)
        stroke.color = Palette.INK
        canvas.drawRect(cx - half, cy - half, cx + half, cy + half, stroke)
        fill.color = Palette.INK
        val e = size * EMBLEM_HALF
        when (crest) {
            Crest.DISC -> canvas.drawCircle(cx, cy, e, fill)
            Crest.BAR -> canvas.drawRect(cx - e, cy - e * BAR_THICK, cx + e, cy + e * BAR_THICK, fill)
            Crest.TRIANGLE -> {
                canvas.save()
                canvas.translate(cx, cy)
                canvas.drawPath(triangle, fill)
                canvas.restore()
            }
            Crest.SALTIRE -> {
                val w = stroke.strokeWidth
                stroke.strokeWidth = size * SALTIRE_WIDTH
                canvas.drawLine(cx - e, cy - e, cx + e, cy + e, stroke)
                canvas.drawLine(cx - e, cy + e, cx + e, cy - e, stroke)
                stroke.strokeWidth = w
            }
        }
    }

    private companion object {
        const val EMBLEM_HALF = 0.32f
        const val TRIANGLE_BASE = 0.8f
        const val BAR_THICK = 0.4f
        const val BORDER = 0.1f
        const val SALTIRE_WIDTH = 0.18f
    }
}
