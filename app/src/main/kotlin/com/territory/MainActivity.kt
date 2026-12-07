package com.territory

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.territory.core.model.MatchConfig
import com.territory.feature.match.DemoDriver
import com.territory.feature.match.MatchAssets
import com.territory.feature.match.MatchSession
import com.territory.feature.match.MatchSurfaceView
import com.territory.ui.design.MatchStyle

/**
 * Точка входу. На Фазі 2 одразу показує демо-матч на 40 вузлів з ~60 загонами
 * (перевірка рендера й продуктивності); меню з'являться в наступних фазах.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        // Полотно під виріз камери, щоб не лишалось чорної смуги.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        val assets = MatchAssets(this.assets)
        val config = MatchConfig(assets.level(DEMO_LEVEL), assets.balance())
        val session =
            MatchSession(config, assets.motion(), MatchStyle(), resources.displayMetrics.density) {
                DemoDriver(DEMO_SEED, DEMO_FLEETS, DEMO_COMMANDS_PER_TICK)
            }
        setContentView(MatchSurfaceView(this, session))
    }

    private companion object {
        const val DEMO_LEVEL = "demo_40"
        const val DEMO_SEED = 2026L
        const val DEMO_FLEETS = 60
        const val DEMO_COMMANDS_PER_TICK = 6
    }
}
