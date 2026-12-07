package com.territory.feature.match

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import com.territory.core.model.MatchEvent
import com.territory.core.sim.Match
import com.territory.ui.design.MatchStyle
import com.territory.ui.design.MotionSpec
import com.territory.ui.design.Palette
import com.territory.ui.design.TeamStyle
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Рендер матчу на Canvas (ARCHITECTURE.md §4). Кольори — з [Palette]/[TeamStyle], тривалості й криві — з
 * [MotionSpec]. [draw] нічого не алокує: усі Paint, Path, масиви й бітмап створюються в [layout].
 */
class MatchRenderer(
    private val style: MatchStyle,
    private val motion: MotionSpec,
    private val density: Float,
) {
    private val transform = FieldTransform()
    private val nodes = NodePainter(style)
    private val crests = CrestPainter()
    private val fleets = FleetPainter(style, motion.fleet, FleetCloud(style.fleetMaxDots))
    private val shards = ShardPool(SHARD_CAPACITY)
    private val offsets = NodeOffsets(motion, density)
    private val number = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val bar = Paint().apply { style = Paint.Style.FILL }
    private val shardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val text = TextBuffer(TEXT_CAPACITY)
    private var background: Bitmap? = null
    private var teams: Array<TeamStyle?> = emptyArray()
    private var effects = NodeEffects(0)
    private var shakeStartMs = NodeEffects.NONE
    private var numberSize = 0f

    /** Перетворення поле → екран (для оверлею й майбутнього вводу). */
    val field: FieldTransform get() = transform

    /** Новий матч: команди, анімації появи. */
    fun bind(
        match: Match,
        teamStyles: Array<TeamStyle?>,
        nowMs: Long,
    ) {
        teams = teamStyles
        effects = NodeEffects(match.nodes.size)
        effects.startAppear(nowMs, motion.nodeAppear.staggerMs)
        shards.clear()
        shakeStartMs = NodeEffects.NONE
    }

    /** Під розмір екрана: масштаб поля, геометрія, фон. Тут — усі алокації рендера. */
    fun layout(
        match: Match,
        width: Int,
        height: Int,
        decor: List<DecorShape>,
    ) {
        val level = match.config.level
        transform.fit(level.width, level.height, width, height, style.nodeSizeUnits * PADDING_NODES * density)
        val half = transform.length(style.nodeSizeUnits) / 2f
        nodes.layout(half, style.strokeDp * density, style.ochreOutlineDp * density)
        crests.layout(style.crestDp * density)
        val typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        fleets.layout(density, typeface)
        number.typeface = typeface
        number.fontFeatureSettings = TABULAR_FIGURES
        numberSize = style.numberTextDp * density
        background?.recycle()
        background = BackgroundPainter.render(width, height, decor, transform)
    }

    /** Реакція на події тіку: віддача, удар, захоплення (GAME_DESIGN.md §9.5). */
    fun onEvents(
        events: List<MatchEvent>,
        match: Match,
        nowMs: Long,
    ) {
        for (i in events.indices) {
            when (val event = events[i]) {
                is MatchEvent.Launched -> onLaunched(event.fleet, match, nowMs)
                is MatchEvent.Hit -> effects.hitStartMs[event.node] = nowMs
                is MatchEvent.Captured -> onCaptured(event, match, nowMs)
            }
        }
    }

    /** Кадр. [alpha] — частка між тіками для інтерполяції загонів. */
    fun draw(
        canvas: Canvas,
        match: Match,
        alpha: Float,
        nowMs: Long,
    ) {
        canvas.drawColor(Palette.CANVAS)
        canvas.save()
        applyShake(canvas, nowMs)
        background?.let { canvas.drawBitmap(it, 0f, 0f, null) }
        drawFleets(canvas, match, alpha, nowMs)
        for (i in match.nodes.indices) drawNode(canvas, match, i, nowMs)
        val cap = motion.capture
        shards.draw(
            canvas,
            shardPaint,
            nowMs,
            cap,
            cap.shardLengthDp * density,
            cap.shardWidthDp * density,
            cap.shardDistanceDp * density,
        )
        canvas.restore()
    }

    private fun drawFleets(
        canvas: Canvas,
        match: Match,
        alpha: Float,
        nowMs: Long,
    ) {
        val list = match.fleets
        for (i in list.indices) {
            val fleet = list[i]
            val from = match.nodes[fleet.fromNode]
            val to = match.nodes[fleet.toNode]
            val team = teams[fleet.owner] ?: continue
            fleets.draw(
                canvas,
                fleet,
                team,
                transform.x(from.xMu.toFloat()),
                transform.y(from.yMu.toFloat()),
                transform.x(to.xMu.toFloat()),
                transform.y(to.yMu.toFloat()),
                alpha,
                nowMs,
            )
        }
    }

    private fun drawNode(
        canvas: Canvas,
        match: Match,
        id: Int,
        nowMs: Long,
    ) {
        val node = match.nodes[id]
        val appear = NodeEffects.progress(nowMs, effects.appearStartMs[id], motion.nodeAppear.durationMs)
        if (nowMs < effects.appearStartMs[id]) return
        val appearEase = if (appear < 0f) 1f else motion.nodeAppear.easing.apply(appear)
        val cx = transform.x(node.xMu.toFloat()) + offsets.x(effects, id, nowMs)
        val cy = transform.y(node.yMu.toFloat()) + offsets.y(effects, id, nowMs)
        val capture = NodeEffects.progress(nowMs, effects.captureStartMs[id], motion.capture.durationMs)
        val captureEase = if (capture < 0f) 1f else motion.capture.easing.apply(capture)
        val rotation =
            nodes.baseRotation(node.type) +
                motion.nodeAppear.fromRotationDeg * (1f - appearEase) -
                motion.capture.rotationDeg * (1f - captureEase)
        val team = teams.getOrNull(node.owner)
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(rotation)
        if (team == null) {
            nodes.drawNeutral(canvas, node.type, appearEase)
        } else {
            if (capture >= 0f) nodes.drawFill(canvas, node.type, effects.capturePrevColor[id], appearEase)
            nodes.drawOwned(canvas, node.type, team, appearEase * captureEase.coerceAtMost(1f))
        }
        canvas.restore()
        if (appear >= 0f) return
        drawLabel(canvas, match, id, cx, cy, team, nowMs)
    }

    @Suppress("LongParameterList")
    private fun drawLabel(
        canvas: Canvas,
        match: Match,
        id: Int,
        cx: Float,
        cy: Float,
        team: TeamStyle?,
        nowMs: Long,
    ) {
        val node = match.nodes[id]
        val hit = NodeEffects.progress(nowMs, effects.hitStartMs[id], motion.hit.durationMs)
        val bump = if (hit < 0f) 1f else 1f + (motion.hit.numberBumpScale - 1f) * sin(PI.toFloat() * hit)
        number.textSize = numberSize * bump
        number.color = if (team == null) Palette.NUMBER_ON_NEUTRAL else Palette.NUMBER_ON_FILL
        text.clear().append(node.units)
        val baseline = cy - (number.ascent() + number.descent()) / 2f
        canvas.drawText(text.chars, 0, text.length, cx, baseline, number)
        if (team == null) return
        val half = nodes.halfSize
        val capacity = match.capacityMilli(id)
        if (node.unitsMilli < capacity) {
            val barHalf = half * style.genBarWidthRatio
            val top = baseline + number.descent() + style.genBarHeightDp * density
            val fill = (node.unitsMilli % MILLI).toFloat() / MILLI
            bar.color = Palette.NUMBER_ON_FILL
            canvas.drawRect(
                cx - barHalf,
                top,
                cx - barHalf + 2 * barHalf * fill,
                top + style.genBarHeightDp * density,
                bar,
            )
        }
        crests.draw(canvas, team.crest, cx + half * CREST_CORNER, cy - half * CREST_CORNER)
    }

    private fun applyShake(
        canvas: Canvas,
        nowMs: Long,
    ) {
        val t = NodeEffects.progress(nowMs, shakeStartMs, motion.capture.shakeMs)
        if (t < 0f) return
        val amplitude = motion.capture.shakeDp * density * (1f - t)
        canvas.translate(amplitude * sin(t * SHAKE_FREQ_X), amplitude * sin(t * SHAKE_FREQ_Y))
    }

    private fun onLaunched(
        fleetId: Int,
        match: Match,
        nowMs: Long,
    ) {
        val list = match.fleets
        for (i in list.indices) {
            val fleet = list[i]
            if (fleet.id != fleetId) continue
            val from = match.nodes[fleet.fromNode]
            val to = match.nodes[fleet.toNode]
            val dx = (from.xMu - to.xMu).toFloat()
            val dy = (from.yMu - to.yMu).toFloat()
            val len = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
            effects.recoilDirX[from.id] = dx / len
            effects.recoilDirY[from.id] = dy / len
            effects.recoilStartMs[from.id] = nowMs
            return
        }
    }

    private fun onCaptured(
        event: MatchEvent.Captured,
        match: Match,
        nowMs: Long,
    ) {
        val id = event.node
        effects.capturePrevColor[id] = teams.getOrNull(event.from)?.color ?: Palette.CANVAS
        effects.captureStartMs[id] = nowMs
        shakeStartMs = nowMs
        val color = teams.getOrNull(event.to)?.color ?: return
        val node = match.nodes[id]
        val cap = motion.capture
        val count = cap.shardsMin + Math.floorMod(id * SHARD_HASH + match.tick, cap.shardsMax - cap.shardsMin + 1)
        val startAngle = Math.floorMod(id * SHARD_HASH + match.tick * SHARD_HASH, FULL_DEGREES).toFloat()
        for (s in 0 until count) {
            val angle = Math.toRadians((startAngle + s * FULL_DEGREES.toFloat() / count).toDouble()).toFloat()
            shards.spawn(transform.x(node.xMu.toFloat()), transform.y(node.yMu.toFloat()), angle, color, nowMs)
        }
    }

    private companion object {
        const val SHARD_CAPACITY = 128
        const val TEXT_CAPACITY = 12
        const val PADDING_NODES = 0.012f
        const val TABULAR_FIGURES = "tnum"
        const val MILLI = 1000
        const val CREST_CORNER = 0.85f
        const val SHAKE_FREQ_X = 37f
        const val SHAKE_FREQ_Y = 29f
        const val SHARD_HASH = 7919
        const val FULL_DEGREES = 360
    }
}
