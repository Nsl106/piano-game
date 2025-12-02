package io.github.nsl106

object KeyboardConstants {
    const val KEYS_COUNT = 88
    const val WHITE_COUNT = 52
    const val BLACK_COUNT = 36

    enum class KeyColor { WHITE, BLACK }

    data class Key(
        val absoluteNumber: Int,
        val color: KeyColor,
        val numberOfColor: Int,
        val numberInOctave: Int
    )

    private val keyColorsInOctave = listOf(
        KeyColor.WHITE,
        KeyColor.BLACK,
        KeyColor.WHITE,
        KeyColor.BLACK,
        KeyColor.WHITE,
        KeyColor.WHITE,
        KeyColor.BLACK,
        KeyColor.WHITE,
        KeyColor.BLACK,
        KeyColor.WHITE,
        KeyColor.BLACK,
        KeyColor.WHITE
    )

    fun keyboardToMidi(key: Int): Int = key + 20
    fun midiToKeyboard(key: Int): Int = key - 20

    fun getKeyColor(key: Int): KeyColor = keyColorsInOctave[getKeyInOctave(key) - 1]

    /** Returns a number from 1 to 12 representing the key's position in the octave. */
    fun getKeyInOctave(key: Int): Int =
        if (key <= 3) 12 - (3 - key)
        else ((key - 4) % 12) + 1

    val whiteKeys = (1..88).filter { getKeyColor(it) == KeyColor.WHITE }
    val blackKeys = (1..88).filter { getKeyColor(it) == KeyColor.BLACK }

    val keys = (1..88).map { keyNumber ->
        val color = getKeyColor(keyNumber)
        Key(
            absoluteNumber = keyNumber,
            color = color,
            numberOfColor = if (color == KeyColor.WHITE) whiteKeys.indexOf(keyNumber) else blackKeys.indexOf(keyNumber),
            numberInOctave = getKeyInOctave(keyNumber)
        )
    }

    fun getKey(key: Int) = keys[key - 1]
}
