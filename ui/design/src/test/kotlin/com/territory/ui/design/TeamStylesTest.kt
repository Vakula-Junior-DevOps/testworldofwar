package com.territory.ui.design

import com.territory.core.model.PlayerKind
import com.territory.core.model.PlayerSlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TeamStylesTest {
    @Test
    fun `human is always red, bots follow palette order`() {
        val styles =
            TeamStyles.forPlayers(
                listOf(PlayerSlot(3, PlayerKind.BOT), PlayerSlot(1, PlayerKind.BOT), PlayerSlot(2, PlayerKind.HUMAN)),
            )
        assertNull(styles[0])
        assertEquals(Palette.PLAYER_RED, styles[2]!!.color)
        assertEquals(Palette.INK, styles[1]!!.color)
        assertEquals(Palette.BOT_BLUE, styles[3]!!.color)
    }

    @Test
    fun `every team has its own crest and only ochre is outlined`() {
        val all = listOf(TeamStyles.PLAYER) + TeamStyles.BOTS
        assertEquals(all.size, all.map { it.crest }.toSet().size)
        assertEquals(listOf(Palette.BOT_OCHRE), all.filter { it.outlined }.map { it.color })
    }

    @Test(expected = IllegalArgumentException::class)
    fun `more players than colors is rejected`() {
        TeamStyles.forPlayers((1..5).map { PlayerSlot(it, PlayerKind.BOT) })
    }
}
