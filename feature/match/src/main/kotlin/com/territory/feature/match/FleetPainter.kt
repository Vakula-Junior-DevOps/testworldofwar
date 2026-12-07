package com.territory.feature.match

import android.graphics.Canvas
import android.graphics.Paint
import com.territory.core.sim.Fleet
import com.territory.ui.design.MatchStyle
import com.territory.ui.design.MotionSpec
import com.territory.ui.design.Palette
import com.territory.ui.design.TeamStyle
import kotlin.math.atan2
import kotlin.math.sin

/**
 * Загін — хмара до 30 прямокутників 5×3, повернутих за курсом, з числом над нею (GAME_DESIGN.md §9.3).
 * Позиція інтерполюється між тіками.
 */
class FleetPainter(
    private val style: MatchStyle,
    private val motion: MotionSpec.FleetMotion,
    private val cloud: FleetCloud,
) {
    private val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val number = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val text = TextBuffer(TEXT_CAPACITY)
    private var density = 1f

    /** Підготувати розміри для щільності екрана [densityPx]. */
    fun layout(
        densityPx: Float,
        typeface: android.graphics.Typeface,
    ) {
        density = densityPx
        number.typeface = typeface
        number.fontFeatureSettings = TABULAR_FIGURES
        number.textSize = style.fleetNumberTextDp * densityPx
    }

    /** Намалювати загін [fleet] від ([fromX], [fromY]) до ([toX], [toY]) з інтерполяцією [alpha]. */
    @Suppress("LongParameterList")
    fun draw(
        canvas: Canvas,
        fleet: Fleet,
        team: TeamStyle,
        fromX: Float,
        fromY: Float,
        toX: Float,
        toY: Float,
        alpha: Float,
        nowMs: Long,
    ) {
        val traveled = fleet.previousTraveledMu + (fleet.traveledMu - fleet.previousTraveledMu) * alpha
        val progress = if (fleet.distanceMu == 0) 1f else traveled / fleet.distanceMu
        val x = fromX + (toX - fromX) * progress
        val y = fromY + (toY - fromY) * progress
        val heading = Math.toDegrees(atan2((toY - fromY).toDouble(), (toX - fromX).toDouble())).toFloat()
        val radius = style.fleetCloudRadiusDp * density
        val halfW = style.fleetDotWidthDp * density / 2f
        val halfH = style.fleetDotHeightDp * density / 2f
        val wobble = motion.wobbleAmplitudeDp * density
        val phase = (nowMs % motion.wobblePeriodMs).toFloat() / motion.wobblePeriodMs * FULL_TURN
        dot.color = team.color
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(heading)
        for (i in 0 until cloud.dotCount(fleet.count)) {
            val dx = cloud.along(fleet.id, i) * radius
            val dy = cloud.across(fleet.id, i) * radius + wobble * sin(phase + i * DOT_PHASE_STEP)
            canvas.drawRect(dx - halfW, dy - halfH, dx + halfW, dy + halfH, dot)
        }
        canvas.restore()
        number.color = if (team.outlined) Palette.INK else team.color
        text.clear().append(fleet.count)
        canvas.drawText(text.chars, 0, text.length, x, y - style.fleetNumberOffsetDp * density, number)
    }

    private companion object {
        const val TEXT_CAPACITY = 12
        const val FULL_TURN = (2.0 * Math.PI).toFloat()
        const val DOT_PHASE_STEP = 0.7f
        const val TABULAR_FIGURES = "tnum"
    }
}
