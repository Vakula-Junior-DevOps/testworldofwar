package com.territory.feature.match

/** Текст без алокацій у кадрі: числа й підписи пишуться в заздалегідь виділений масив символів. */
class TextBuffer(
    capacity: Int,
) {
    /** Символи; дійсні — `0 until length`. */
    val chars: CharArray = CharArray(capacity)

    /** Кількість дійсних символів. */
    var length: Int = 0
        private set

    /** Очистити. */
    fun clear(): TextBuffer {
        length = 0
        return this
    }

    /** Дописати рядок-константу. */
    fun append(text: String): TextBuffer {
        for (i in text.indices) if (length < chars.size) chars[length++] = text[i]
        return this
    }

    /** Дописати ціле число без створення рядка. */
    fun append(value: Int): TextBuffer {
        if (value < 0) {
            append("-")
            return append(-value.toLong())
        }
        return append(value.toLong())
    }

    private fun append(value: Long): TextBuffer {
        if (value == 0L) {
            if (length < chars.size) chars[length++] = '0'
            return this
        }
        val start = length
        var v = value
        while (v > 0 && length < chars.size) {
            chars[length++] = '0' + (v % DECIMAL).toInt()
            v /= DECIMAL
        }
        chars.reverse(start, length)
        return this
    }

    override fun toString(): String = String(chars, 0, length)

    private companion object {
        const val DECIMAL = 10L
    }
}
