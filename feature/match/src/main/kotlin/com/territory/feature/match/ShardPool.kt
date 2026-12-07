package com.territory.feature.match

import android.graphics.Canvas
import android.graphics.Paint
import com.territory.ui.design.MotionSpec

/**
 * Пул частинок-смуг для захоплення (ARCHITECTURE.md §4.2): фіксовані масиви, жодних алокацій у кадрі.
 * Коли пул повний, найстаріша смуга перезаписується.
 */
class ShardPool(
    private val capacity: Int,
) {
    private val originX = FloatArray(capacity)
    private val originY = FloatArray(capacity)
    private val dirX = FloatArray(capacity)
    private val dirY = FloatArray(capacity)
    private val angleDeg = FloatArray(capacity)
    private val startMs = LongArray(capacity) { NodeEffects.NONE }
    private val color = IntArray(capacity)
    private var next = 0

    /** Скільки смуг зараз летить (для тестів і оверлею). */
    fun activeCount(
        nowMs: Long,
        durationMs: Int,
    ): Int {
        var count = 0
        for (i in 0 until capacity) if (NodeEffects.progress(nowMs, startMs[i], durationMs) >= 0f) count++
        return count
    }

    /** Запустити смугу з точки ([x], [y]) під кутом [angleRad]. */
    fun spawn(
        x: Float,
        y: Float,
        angleRad: Float,
        colorArgb: Int,
        nowMs: Long,
    ) {
        val i = next
        next = (next + 1) % capacity
        originX[i] = x
        originY[i] = y
        dirX[i] = kotlin.math.cos(angleRad)
        dirY[i] = kotlin.math.sin(angleRad)
        angleDeg[i] = Math.toDegrees(angleRad.toDouble()).toFloat()
        startMs[i] = nowMs
        color[i] = colorArgb
    }

    /** Намалювати всі живі смуги. Довжини — у пікселях. */
    fun draw(
        canvas: Canvas,
        paint: Paint,
        nowMs: Long,
        spec: MotionSpec.Capture,
        lengthPx: Float,
        widthPx: Float,
        distancePx: Float,
    ) {
        for (i in 0 until capacity) {
            val t = NodeEffects.progress(nowMs, startMs[i], spec.shardDurationMs)
            if (t < 0f) continue
            val travel = distancePx * spec.shardEasing.apply(t)
            val length = lengthPx * (1f - t)
            paint.color = color[i]
            canvas.save()
            canvas.translate(originX[i] + dirX[i] * travel, originY[i] + dirY[i] * travel)
            canvas.rotate(angleDeg[i])
            canvas.drawRect(0f, -widthPx / 2f, length, widthPx / 2f, paint)
            canvas.restore()
        }
    }

    /** Погасити всі смуги. */
    fun clear() {
        startMs.fill(NodeEffects.NONE)
    }
}
