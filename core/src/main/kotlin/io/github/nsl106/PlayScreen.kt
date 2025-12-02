package io.github.nsl106

import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.utils.ScreenUtils
import io.github.nsl106.io.KeyboardTracker

class PlayScreen(private val tracker: KeyboardTracker, private val game: PianoGame): Screen {
    private fun getTimeOnScreen(progress: Int): Double {
        val timeOnScreenAt1Volume = 2000.0
        val timeOnScreenAt127Volume = 2000.0
        return timeOnScreenAt1Volume + (timeOnScreenAt127Volume - timeOnScreenAt1Volume) * (progress / 127.0)
    }

    override fun render(delta: Float) {
        ScreenUtils.clear(Color.BLACK)

        game.batch.begin()

        tracker.clearHistoryAfter(System.currentTimeMillis() - 3000)

        for ((keyboardKey, stateHistory) in tracker.keyHistory) {
            for (keyState in stateHistory) {
                val currentTime = System.currentTimeMillis()
                val topPosition = currentTime - keyState.startTimeMillis
                val bottomPosition = if (keyState.endTimeMillis != -1L) currentTime - keyState.endTimeMillis else 0
                val topPercentage = topPosition / getTimeOnScreen(keyState.volume)
                val bottomPercentage = bottomPosition / getTimeOnScreen(keyState.volume)

                if (!(topPercentage > 0 && bottomPercentage < 1)) continue

                val color: Color =
                    if (KeyboardConstants.getKeyColor(keyboardKey) == KeyboardConstants.KeyColor.BLACK) {
                        Color(.6f, 0f, 0f, 1f)
                    } else {
                        Color(1f, 0f, 0f, 1f)
                    }

                NoteRenderer.drawBar(game.shape, keyboardKey, topPercentage, bottomPercentage, color)
            }
        }

//        val actualPlays = keyboardTracker.keys.filter { it.isPressed }.associateBy { keyboardTracker.keys.indexOf(it) }.mapValues { Color.CYAN }
        KeyboardTexture.renderOn(game.shape, emptyMap())
        game.batch.end()
    }

    override fun show() {}
    override fun resize(width: Int, height: Int) {}
    override fun pause() {}
    override fun resume() {}
    override fun hide() {}
    override fun dispose() {}
}
