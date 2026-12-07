package com.territory.feature.match

import android.content.res.AssetManager
import com.territory.core.model.BalanceConfig
import com.territory.core.model.ConfigJson
import com.territory.core.model.LevelConfig
import com.territory.ui.design.MotionSpec

/** Читання конфігів з assets застосунку (`assets/config/<name>.json`, `assets/levels/<id>.json`). */
class MatchAssets(
    private val assets: AssetManager,
) {
    /** Баланс. */
    fun balance(): BalanceConfig = ConfigJson.parseBalance(read("config/balance.json"))

    /** Анімації. */
    fun motion(): MotionSpec = MotionSpec.parse(read("config/motion.json"))

    /** Рівень [id]. */
    fun level(id: String): LevelConfig = ConfigJson.parseLevel(read("levels/$id.json"))

    private fun read(path: String): String = assets.open(path).bufferedReader().use { it.readText() }
}
