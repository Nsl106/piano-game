package io.github.nsl106

import com.badlogic.gdx.graphics.Color
import space.earlygrey.shapedrawer.ShapeDrawer

object NoteRenderer {
    val alignmentInOctave = listOf(
        BarAlignment.LEFT,
        BarAlignment.CENTER,
        BarAlignment.CENTER,
        BarAlignment.CENTER,
        BarAlignment.RIGHT,
        BarAlignment.LEFT,
        BarAlignment.CENTER,
        BarAlignment.CENTER,
        BarAlignment.CENTER,
        BarAlignment.CENTER,
        BarAlignment.CENTER,
        BarAlignment.RIGHT,
    )

    private fun KeyboardConstants.Key.getBarAlignment() = alignmentInOctave[numberInOctave - 1]

    // All white bars are the size of the smallest top white part, which is any white key between two black keys
    private const val WHITE_BAR_WIDTH = KeyboardTexture.WHITE_WIDTH - KeyboardTexture.BLACK_WIDTH
    private const val BLACK_BAR_WIDTH = KeyboardTexture.BLACK_WIDTH - KeyboardTexture.KEY_SPACING * 2

    private fun Int.clamp(min: Int, max: Int) = maxOf(min, minOf(this, max))

    fun drawBar(shape: ShapeDrawer, keyboardKey: Int, topPercentage: Double, bottomPercentage: Double, color: Color): Boolean {
        val key = KeyboardConstants.getKey(keyboardKey)

        val gameSpace = 1080 - KeyboardTexture.KB_HEIGHT

        val startY = ((gameSpace * bottomPercentage).toInt() + KeyboardTexture.KB_HEIGHT).clamp(KeyboardTexture.KB_HEIGHT, 1080)
        val endY = ((gameSpace * topPercentage).toInt() + KeyboardTexture.KB_HEIGHT).clamp(KeyboardTexture.KB_HEIGHT, 1080)
        val height = endY - startY

        val isBeingPlayed = ((gameSpace * bottomPercentage).toInt() + KeyboardTexture.KB_HEIGHT) < KeyboardTexture.KB_HEIGHT

        val BAR_GAP = 4

        if (key.color == KeyboardConstants.KeyColor.WHITE) {
            val whiteKeyNumber = key.numberOfColor

            val startX = when (key.getBarAlignment()) {
                BarAlignment.LEFT -> {
                    ((KeyboardTexture.WHITE_WIDTH + KeyboardTexture.KEY_SPACING) * whiteKeyNumber) + KeyboardTexture.PADDING
                }

                BarAlignment.CENTER -> {
                    // For this one we have to start offset by half a black key
                    ((KeyboardTexture.WHITE_WIDTH + KeyboardTexture.KEY_SPACING) * whiteKeyNumber) + KeyboardTexture.PADDING + ((KeyboardTexture.BLACK_WIDTH - KeyboardTexture.KEY_SPACING) / 2)
                }

                BarAlignment.RIGHT -> {
                    ((KeyboardTexture.WHITE_WIDTH + KeyboardTexture.KEY_SPACING) * whiteKeyNumber) + KeyboardTexture.PADDING + (KeyboardTexture.WHITE_WIDTH - KeyboardTexture.KEY_SPACING) - WHITE_BAR_WIDTH
                }
            }

            shape.filledRectangle(startX.toFloat(), startY.toFloat() + BAR_GAP, WHITE_BAR_WIDTH.toFloat(), height.toFloat() - BAR_GAP, color)
        } else {
            val prevWhiteKeyNumber = KeyboardConstants.whiteKeys.indexOf(key.absoluteNumber + 1)
            val startX = (((KeyboardTexture.WHITE_WIDTH + KeyboardTexture.KEY_SPACING) * prevWhiteKeyNumber) + KeyboardTexture.PADDING) - (BLACK_BAR_WIDTH / 2) - KeyboardTexture.KEY_SPACING

            shape.filledRectangle(startX.toFloat(), startY.toFloat() + BAR_GAP, BLACK_BAR_WIDTH.toFloat(), height.toFloat() - BAR_GAP, color)
        }

        return isBeingPlayed
    }


    enum class BarAlignment {
        LEFT, CENTER, RIGHT
    }
}
