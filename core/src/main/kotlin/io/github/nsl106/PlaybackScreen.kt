package io.github.nsl106

import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.utils.ScreenUtils
import io.github.nsl106.io.songloader.Song
import javax.sound.midi.MidiSystem
import kotlin.math.roundToLong

private const val NOTE_FALL_TIME_US = 3_200_000

class PlaybackScreen(private val song: Song, private val game: PianoGame, private val latencyMs: Int, private val currentSongPosition: () -> Long): Screen {
    private val songStartTime = (System.nanoTime() / 1000.0).roundToLong()
    private val sortedNotes = song.tracks.map { it.sortedBy { it.absoluteTimeStartUs } }

    private val kbColors = mutableMapOf<Int, Color>()

    override fun render(delta: Float) {
        ScreenUtils.clear(Color.BLACK)

        game.batch.begin()
        kbColors.clear()
//        println("${(System.nanoTime() / 1000.0).roundToLong() - songStartTime + (latencyMs * 1000)}  ${currentSongPosition() + (latencyMs * 1000)}")

//        val timeInSong = (System.nanoTime() / 1000.0).roundToLong() - songStartTime + (latencyMs * 1000)
        val timeInSong = currentSongPosition() + (latencyMs * 1000)
        val timesInSongOnDisplay = timeInSong..(timeInSong + NOTE_FALL_TIME_US)

        for ((index, track) in sortedNotes.withIndex()) {
            for (note in track) {
                // Filter out anything that isn't on the screen right now
                if (!(note.absoluteTimeEndUs > timesInSongOnDisplay.first && note.absoluteTimeStartUs < timesInSongOnDisplay.last)) continue
//                println("${note.startTick} ${note.endTick} ${game.keyboard.positionTicks}, ${note.hashCode()}")

                val topPosition = note.absoluteTimeEndUs - timeInSong
                val bottomPosition = note.absoluteTimeStartUs - timeInSong
                val topPercentage = topPosition / NOTE_FALL_TIME_US.toDouble()
                val bottomPercentage = bottomPosition / NOTE_FALL_TIME_US.toDouble()
                val keyboardKey = KeyboardConstants.midiToKeyboard(note.midiNote.toInt())

                val color: Color =
                    if (index % 2 == 0) {
                        if (KeyboardConstants.getKeyColor(keyboardKey) == KeyboardConstants.KeyColor.BLACK) {
                            Color(.6f, 0f, 0f, 1f)
                        } else {
                            Color(1f, 0f, 0f, 1f)
                        }
                    } else {
                        if (KeyboardConstants.getKeyColor(keyboardKey) == KeyboardConstants.KeyColor.BLACK) {
                            Color(0f, 0f, .6f, 1f)
                        } else {
                            Color(0f, 0f, 1f, 1f)
                        }
                    }

                NoteRenderer.drawBar(game.shape, keyboardKey, topPercentage, bottomPercentage, color)

                val isBeingPlayed = note.absoluteTimeStartUs < timesInSongOnDisplay.first && note.absoluteTimeEndUs - 20000 > timesInSongOnDisplay.first

                if (isBeingPlayed) {
                    kbColors[keyboardKey] = color
                }
            }
        }

        KeyboardTexture.renderOn(game.shape, kbColors)

        game.batch.end()
    }

    override fun show() {
        game.keyboard.positionUs = 0
        game.keyboard.play()
    }

    override fun resize(width: Int, height: Int) {}
    override fun pause() {}
    override fun resume() {}
    override fun hide() {}
    override fun dispose() {}
}
