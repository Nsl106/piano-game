package io.github.nsl106

import com.badlogic.gdx.Game
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Cursor
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import io.github.nsl106.io.KeyboardTracker
import io.github.nsl106.io.keyboardinput.MidiKeyboardInterface
import io.github.nsl106.io.songloader.SongLoader
import space.earlygrey.shapedrawer.ShapeDrawer
import java.util.*
import kotlin.system.exitProcess


class PianoGame(private val args: Array<String>, private val songLoader: SongLoader, val keyboard: MidiKeyboardInterface): Game() {
    lateinit var batch: SpriteBatch
    lateinit var font: BitmapFont
    lateinit var shape: ShapeDrawer

    lateinit var texture: Texture

    private var mode: GameState.Mode = GameState.Mode.FREE_PLAY
    private var trackname: String? = null
    private var latencyMs: Int = 150

    private fun parseInput() {
        // Parse arguments
        val queue: Queue<String> = LinkedList(args.toList())

        while (!queue.isEmpty()) {
            val argument = queue.poll()

            when (argument) {
                "-t" -> {
                    trackname = queue.poll()
                    mode = GameState.Mode.MIDI_PLAYBACK
                }

                "-l" -> {
                    val resourcesFile = object {}.javaClass.getResource("/resources.txt")!!.readText()

                    val fileString = resourcesFile.lines().filter { it.startsWith("songs/") }.joinToString("\n") { it.removeSurrounding("songs/", ".mid") }
                    println(fileString)
                    Gdx.app.exit()
                    exitProcess(0)
                }

                "--latency" -> {
                    latencyMs = queue.poll().toInt()
                }
            }
        }
    }

    override fun create() {
        parseInput()

        batch = SpriteBatch()

        val pixmap = Pixmap(1, 1, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color.WHITE)
        pixmap.drawPixel(0, 0)
        texture = Texture(pixmap)
        pixmap.dispose()
        val region = TextureRegion(texture, 0, 0, 1, 1)
        shape = ShapeDrawer(batch, region)

        font = BitmapFont() // Uses a default font
        font.setUseIntegerPositions(false)

        Gdx.graphics.setFullscreenMode(Gdx.graphics.displayMode)
        Gdx.graphics.setSystemCursor(Cursor.SystemCursor.None)

        when (mode) {
            GameState.Mode.FREE_PLAY -> {
                setScreen(PlayScreen(KeyboardTracker(keyboard), this))
            }

            GameState.Mode.MIDI_PLAYBACK -> {
                val song = songLoader.load(trackname!!)
                keyboard.setTrack(trackname!!)
                val screen = PlaybackScreen(song, this, latencyMs = latencyMs) { keyboard.positionUs }
                screen.render(0f)
                setScreen(screen)
//                keyboard.play()
            }
        }
    }

    override fun resize(width: Int, height: Int) {}

    override fun dispose() {
        batch.dispose()
        font.dispose()
        texture.dispose()
    }

    override fun render() {
        super.render()
    }
}
