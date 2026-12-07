package com.territory.feature.match

import android.content.Context
import android.graphics.Canvas
import android.os.Build
import android.os.Debug
import android.os.SystemClock
import android.util.Log
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView

/**
 * Екран матчу (ARCHITECTURE.md §4.1): SurfaceView з власним рендер-потоком.
 * На API 26+ — апаратне полотно; кадри синхронізуються з дисплеєм через unlockCanvasAndPost.
 * Тап перемикає debug-оверлей.
 */
class MatchSurfaceView(
    context: Context,
    private val session: MatchSession,
) : SurfaceView(context),
    SurfaceHolder.Callback {
    @Volatile
    private var surfaceWidth = 0

    @Volatile
    private var surfaceHeight = 0

    @Volatile
    private var debugEnabled = true
    private var thread: RenderThread? = null

    init {
        holder.addCallback(this)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_UP) {
            debugEnabled = !debugEnabled
            performClick()
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        thread = RenderThread().also { it.start() }
    }

    override fun surfaceChanged(
        holder: SurfaceHolder,
        format: Int,
        width: Int,
        height: Int,
    ) {
        surfaceWidth = width
        surfaceHeight = height
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        val current = thread ?: return
        current.running = false
        current.join()
        thread = null
    }

    private inner class RenderThread : Thread("MatchRenderThread") {
        @Volatile
        var running = true
        private val stats = FrameStats()

        override fun run() {
            var lastNs = SystemClock.elapsedRealtimeNanos()
            session.start(lastNs / NANOS_PER_MS)
            while (running) {
                val nowNs = SystemClock.elapsedRealtimeNanos()
                val nowMs = nowNs / NANOS_PER_MS
                if (surfaceWidth > 0) session.resize(surfaceWidth, surfaceHeight)
                session.update(nowNs - lastNs, nowMs)
                lastNs = nowNs
                frame(nowMs)
                stats.frame(nowMs)
            }
        }

        private fun frame(nowMs: Long) {
            if (surfaceWidth == 0 || !holder.surface.isValid) {
                sleep(IDLE_SLEEP_MS)
                return
            }
            val canvas = lockCanvas() ?: return
            try {
                val debug = debugEnabled
                val before = if (debug) allocatedObjects() else 0L
                val overhead = if (debug) allocatedObjects() - before else 0L
                session.draw(canvas, nowMs)
                if (debug) {
                    stats.alloc(allocatedObjects() - before - overhead * 2)
                    session.drawOverlay(canvas, stats.fps, stats.allocPerFrame)
                }
            } finally {
                holder.unlockCanvasAndPost(canvas)
            }
        }

        private fun lockCanvas(): Canvas? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) holder.lockHardwareCanvas() else holder.lockCanvas()
    }

    /** FPS і алокації за кадр у вікні 1 с; раз на секунду пише в logcat. */
    private class FrameStats {
        var fps = 0
            private set
        var allocPerFrame = -1
            private set
        private var windowStartMs = 0L
        private var frames = 0
        private var allocSum = 0L
        private var allocMax = 0L
        private var allocFrames = 0

        fun alloc(count: Long) {
            allocSum += count.coerceAtLeast(0)
            allocMax = maxOf(allocMax, count)
            allocFrames++
        }

        fun frame(nowMs: Long) {
            frames++
            if (windowStartMs == 0L) windowStartMs = nowMs
            if (nowMs - windowStartMs < WINDOW_MS) return
            fps = (frames * WINDOW_MS / (nowMs - windowStartMs)).toInt()
            allocPerFrame = if (allocFrames > 0) (allocSum / allocFrames).toInt() else -1
            Log.i(TAG, "fps=$fps allocPerDrawAvg=$allocPerFrame allocPerDrawMax=$allocMax frames=$frames")
            windowStartMs = nowMs
            frames = 0
            allocSum = 0
            allocMax = 0
            allocFrames = 0
        }
    }

    private companion object {
        const val TAG = "TerritoryRender"
        const val NANOS_PER_MS = 1_000_000L
        const val IDLE_SLEEP_MS = 16L
        const val WINDOW_MS = 1000L

        // Лічильник ART з API 23: скільки об'єктів створено в процесі. Сам виклик створює рядок —
        // цю похибку вимірюємо порожнім викликом і віднімаємо.
        fun allocatedObjects(): Long = Debug.getRuntimeStat("art.gc.objects-allocated")?.toLongOrNull() ?: 0L
    }
}
