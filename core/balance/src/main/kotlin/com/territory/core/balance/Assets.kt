package com.territory.core.balance

import com.territory.core.model.BalanceConfig
import com.territory.core.model.ConfigJson
import com.territory.core.model.LevelConfig
import java.io.File

/** Читання конфігів з `assets/` у корені репозиторію. */
class Assets(
    private val root: File,
) {
    /** `assets/config/balance.json`. */
    fun balance(): BalanceConfig = ConfigJson.parseBalance(read("assets/config/balance.json"))

    /** `assets/levels/<id>.json`. */
    fun level(id: String): LevelConfig = ConfigJson.parseLevel(read("assets/levels/$id.json"))

    private fun read(path: String): String {
        val file = File(root, path)
        require(file.isFile) { "not found: ${file.path}" }
        return file.readText()
    }
}
