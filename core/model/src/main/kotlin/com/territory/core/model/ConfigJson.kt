package com.territory.core.model

import kotlinx.serialization.json.Json

/** Розбір конфігів з JSON. Невідомі поля — помилка, щоб друкарська помилка в конфігу не пройшла тихо. */
object ConfigJson {
    private val json = Json { ignoreUnknownKeys = false }

    /** Розібрати `balance.json`. */
    fun parseBalance(text: String): BalanceConfig = json.decodeFromString(BalanceConfig.serializer(), text)

    /** Розібрати файл рівня. */
    fun parseLevel(text: String): LevelConfig = json.decodeFromString(LevelConfig.serializer(), text)
}
