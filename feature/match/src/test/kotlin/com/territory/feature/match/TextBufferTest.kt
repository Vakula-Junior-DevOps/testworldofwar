package com.territory.feature.match

import org.junit.Assert.assertEquals
import org.junit.Test

class TextBufferTest {
    @Test
    fun `writes numbers and labels without strings`() {
        val buffer = TextBuffer(32)
        assertEquals("0", buffer.clear().append(0).toString())
        assertEquals(
            "FPS 60 tick 12345",
            buffer
                .clear()
                .append("FPS ")
                .append(60)
                .append(" tick ")
                .append(12345)
                .toString(),
        )
        assertEquals("-7", buffer.clear().append(-7).toString())
        assertEquals("2147483647", buffer.clear().append(Int.MAX_VALUE).toString())
    }

    @Test
    fun `never overflows capacity`() {
        val buffer = TextBuffer(3)
        buffer.clear().append("abcdef")
        assertEquals(3, buffer.length)
    }
}
