package io.github.nsl106

import com.badlogic.gdx.graphics.Color
import space.earlygrey.shapedrawer.ShapeDrawer
import kotlin.math.roundToInt

object KeyboardTexture {
    // Real values in inches: .87" .45"
    // Using 85 / 45 ratio
    const val WHITE_WIDTH = 32
    const val BLACK_WIDTH = 18

    const val KEY_SPACING = 2 // Should match the even/oddness of blackWidth
    private const val KB_WIDTH = (WHITE_WIDTH * KeyboardConstants.WHITE_COUNT) + (KEY_SPACING * (KeyboardConstants.WHITE_COUNT - 1))
    const val KB_HEIGHT = 200

    const val PADDING = (1920 - KB_WIDTH) / 2

    fun renderOn(shape: ShapeDrawer, keyColorMap: Map<Int, Color>) {
        for ((keyNumber, key) in KeyboardConstants.whiteKeys.withIndex()) {
            val startX = (WHITE_WIDTH + KEY_SPACING) * keyNumber + PADDING
            val startY = 0
            val width = WHITE_WIDTH - KEY_SPACING
            val height = KB_HEIGHT

            shape.filledRectangle(startX.toFloat(), startY.toFloat(), width.toFloat(), height.toFloat(), keyColorMap[key] ?: Color.WHITE)
        }

        shape.setColor(Color.BLACK)
        for ((index, key) in KeyboardConstants.blackKeys.withIndex()) {
            val prevWhiteKeyNumber = KeyboardConstants.whiteKeys.indexOf(key + 1)
            val blackKeyHeight = (KB_HEIGHT * .4).roundToInt()
            val startX = ((WHITE_WIDTH + KEY_SPACING) * prevWhiteKeyNumber) - (BLACK_WIDTH / 2) - KEY_SPACING + PADDING
            val startY = KB_HEIGHT - blackKeyHeight
            val width = BLACK_WIDTH
            val height = blackKeyHeight
            shape.filledRectangle(startX.toFloat(), startY.toFloat(), width.toFloat(), height.toFloat(), keyColorMap[key] ?: Color.BLACK)
        }
    }
}

