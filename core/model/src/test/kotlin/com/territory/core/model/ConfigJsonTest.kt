package com.territory.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ConfigJsonTest {
    private val root = File(System.getProperty("territory.root"))

    @Test
    fun `balance json parses and matches GAME_DESIGN 2_6`() {
        val balance = ConfigJson.parseBalance(File(root, "assets/config/balance.json").readText())
        assertEquals(NodeTypeStats(1000, 50, 1000), balance.stats(NodeType.NORMAL))
        assertEquals(NodeTypeStats(2000, 30, 1000), balance.stats(NodeType.FACTORY))
        assertEquals(NodeTypeStats(500, 80, 670), balance.stats(NodeType.FORTRESS))
        assertEquals(500, balance.sendPermille)
    }

    @Test
    fun `every level parses`() {
        val levels = File(root, "assets/levels").listFiles { f -> f.extension == "json" }.orEmpty()
        assertTrue(levels.isNotEmpty())
        levels.sortedBy { it.name }.forEach { file ->
            val level = ConfigJson.parseLevel(file.readText())
            assertEquals(file.nameWithoutExtension, level.id)
        }
    }

    @Test
    fun `level format from ARCHITECTURE 6_1 parses`() {
        val text =
            """
            {"id":"c_07","name":"Перша фортеця","width":1000,"height":1600,
             "players":[{"id":1,"kind":"HUMAN"},{"id":2,"kind":"BOT","difficulty":"NORMAL"}],
             "nodes":[{"x":200,"y":1300,"owner":1,"units":20,"type":"NORMAL"},
                      {"x":500,"y":800,"owner":0,"units":30,"type":"FORTRESS"}],
             "stars":{"timeSec":120}}
            """.trimIndent()
        val level = ConfigJson.parseLevel(text)
        assertEquals(BotDifficulty.NORMAL, level.players[1].difficulty)
        assertEquals(120, level.stars?.timeSec)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `unknown owner is rejected`() {
        ConfigJson.parseLevel(
            """{"id":"x","name":"x","width":10,"height":10,"players":[{"id":1,"kind":"HUMAN"},{"id":2,"kind":"BOT"}],
               "nodes":[{"x":1,"y":1,"owner":3,"units":1,"type":"NORMAL"}]}""",
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `level without an opponent is rejected`() {
        ConfigJson.parseLevel(
            """{"id":"x","name":"x","width":10,"height":10,"players":[{"id":1,"kind":"HUMAN"}],
               "nodes":[{"x":1,"y":1,"owner":1,"units":1,"type":"NORMAL"},
                        {"x":5,"y":5,"owner":0,"units":5,"type":"NORMAL"}]}""",
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `unknown field is rejected`() {
        ConfigJson.parseBalance("""{"fleetSpeedUnitsPerSec":1,"sendPermille":500,"nodeTypes":{},"typo":1}""")
    }

    @Test
    fun `neutral modifiers are the default`() {
        assertEquals(PlayerModifiers.NEUTRAL, MatchConfigDefaults.modifiers())
    }
}

private object MatchConfigDefaults {
    fun modifiers(): PlayerModifiers {
        val balance =
            ConfigJson.parseBalance(
                File(System.getProperty("territory.root"), "assets/config/balance.json").readText(),
            )
        val level =
            ConfigJson.parseLevel(File(System.getProperty("territory.root"), "assets/levels/test_01.json").readText())
        return MatchConfig(level, balance).modifiersOf(1)
    }
}
