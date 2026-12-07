package com.territory.feature.match

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import com.territory.core.model.NodeType
import com.territory.ui.design.MatchStyle
import com.territory.ui.design.Palette
import com.territory.ui.design.TeamStyle

/**
 * Фігура вузла за типом (GAME_DESIGN.md §9.3): квадрат −10°, коло, хрест. Заливка — колір власника;
 * нейтральний — тільки контур (усередині полотно, щоб декор фону не перетинав число).
 */
class NodePainter(
    private val style: MatchStyle,
) {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val cross = Path()
    private var half = 0f

    /** Половина розміру фігури в пікселях. */
    val halfSize: Float get() = half

    /** Перебудувати геометрію під пів-розмір [halfPx] і товщини контурів. */
    fun layout(
        halfPx: Float,
        strokePx: Float,
        outlinePx: Float,
    ) {
        half = halfPx
        stroke.strokeWidth = strokePx
        outlineWidth = outlinePx
        neutralWidth = strokePx
        val arm = halfPx * style.crossArmRatio
        cross.reset()
        cross.moveTo(-arm, -halfPx)
        cross.lineTo(arm, -halfPx)
        cross.lineTo(arm, -arm)
        cross.lineTo(halfPx, -arm)
        cross.lineTo(halfPx, arm)
        cross.lineTo(arm, arm)
        cross.lineTo(arm, halfPx)
        cross.lineTo(-arm, halfPx)
        cross.lineTo(-arm, arm)
        cross.lineTo(-halfPx, arm)
        cross.lineTo(-halfPx, -arm)
        cross.lineTo(-arm, -arm)
        cross.close()
    }

    private var outlineWidth = 0f
    private var neutralWidth = 0f

    /** Базовий кут фігури типу [type]. */
    fun baseRotation(type: NodeType): Float = if (type == NodeType.NORMAL) style.normalNodeRotationDeg else 0f

    /** Фігура команди [team] у поточній системі координат (центр — 0,0), масштаб [scale]. */
    fun drawOwned(
        canvas: Canvas,
        type: NodeType,
        team: TeamStyle,
        scale: Float,
    ) {
        fill.color = team.color
        shape(canvas, type, fill, scale)
        if (team.outlined) {
            stroke.color = Palette.INK
            stroke.strokeWidth = outlineWidth
            shape(canvas, type, stroke, scale)
        }
    }

    /** Заливка кольором [color] без контуру (перехід кольору при захопленні). */
    fun drawFill(
        canvas: Canvas,
        type: NodeType,
        color: Int,
        scale: Float,
    ) {
        fill.color = color
        shape(canvas, type, fill, scale)
    }

    /** Нейтральний вузол: полотно всередині, сірий контур. */
    fun drawNeutral(
        canvas: Canvas,
        type: NodeType,
        scale: Float,
    ) {
        fill.color = Palette.CANVAS
        shape(canvas, type, fill, scale)
        stroke.color = Palette.NEUTRAL
        stroke.strokeWidth = neutralWidth
        shape(canvas, type, stroke, scale)
    }

    private fun shape(
        canvas: Canvas,
        type: NodeType,
        paint: Paint,
        scale: Float,
    ) {
        val h = half * scale
        when (type) {
            NodeType.NORMAL -> canvas.drawRect(-h, -h, h, h, paint)
            NodeType.FACTORY -> canvas.drawCircle(0f, 0f, h, paint)
            NodeType.FORTRESS -> {
                canvas.save()
                canvas.scale(scale, scale)
                canvas.drawPath(cross, paint)
                canvas.restore()
            }
        }
    }
}
