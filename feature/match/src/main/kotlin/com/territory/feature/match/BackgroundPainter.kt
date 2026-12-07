package com.territory.feature.match

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import com.territory.ui.design.Palette

/** Малює композицію фону один раз у бітмап (GAME_DESIGN.md §9.4); у кадрі бітмап лише копіюється. */
object BackgroundPainter {
    /** Бітмап розміру екрана з полотном і фігурами [shapes]. */
    fun render(
        width: Int,
        height: Int,
        shapes: List<DecorShape>,
        transform: FieldTransform,
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Palette.CANVAS)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        shapes.forEach { shape ->
            paint.color = Palette.DECOR
            paint.alpha = (shape.alpha * ALPHA_MAX).toInt()
            when (shape) {
                is DecorShape.Disc ->
                    canvas.drawCircle(
                        transform.x(shape.cx * MILLI),
                        transform.y(shape.cy * MILLI),
                        transform.length(shape.radius),
                        paint,
                    )
                is DecorShape.Bar -> {
                    val halfLength = transform.length(shape.length) / 2f
                    val halfThickness = transform.length(shape.thickness) / 2f
                    canvas.save()
                    canvas.translate(transform.x(shape.cx * MILLI), transform.y(shape.cy * MILLI))
                    canvas.rotate(shape.angleDeg)
                    canvas.drawRect(-halfLength, -halfThickness, halfLength, halfThickness, paint)
                    canvas.restore()
                }
            }
        }
        return bitmap
    }

    private const val ALPHA_MAX = 255f
    private const val MILLI = 1000f
}
