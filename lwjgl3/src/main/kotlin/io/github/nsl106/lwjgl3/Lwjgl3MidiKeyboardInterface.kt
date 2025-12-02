package io.github.nsl106.lwjgl3

import io.github.nsl106.io.keyboardinput.MidiKeyboardInterface
import io.github.nsl106.io.songloader.midiwrapper.Message
import io.github.nsl106.io.songloader.midiwrapper.NoteOff
import io.github.nsl106.io.songloader.midiwrapper.NoteOn
import javax.sound.midi.*

class Lwjgl3MidiKeyboardInterface: MidiKeyboardInterface {
    private val devices = MidiSystem.getMidiDeviceInfo()
    override val isConnected: Boolean
    private val sequencer: Sequencer
    private val input: MidiDevice?
    private val output: MidiDevice?

    private val customReceiver = object: Receiver {
        override fun close() {}

        override fun send(midiMessage: MidiMessage, timeStamp: Long) {
            when (midiMessage) {
                is ShortMessage -> {
                    when (val message = Message.fromShortMessage(midiMessage)) {
                        is NoteOff -> keyListener.invoke(message.key - 20, 0)
                        is NoteOn -> keyListener.invoke(message.key - 20, message.velocity.toInt())
                        else -> {}
                    }
                }
            }
        }
    }

    init {
        val target = devices.filter { it.name.contains("CH345") || it.name.contains("USB") }
        if (target.isEmpty()) {
            sequencer = MidiSystem.getSequencer(true)
            sequencer.open()
            isConnected = false
            input = null
            output = null
        } else {
            sequencer = MidiSystem.getSequencer(false)
            sequencer.open()
            isConnected = true
            input = MidiSystem.getMidiDevice(target.last())
            output = MidiSystem.getMidiDevice(target.first())
            sequencer.transmitter.receiver = output.receiver
            input.open()
            output.open()
            input.transmitter.receiver = customReceiver
        }
    }

    private var keyListener: (Int, Int) -> Unit = { _, _ -> }
    private var pedalListener: (Int, Int) -> Unit = { _, _ -> }

    override fun setKeyListener(listener: (Int, Int) -> Unit) {
        keyListener = listener
    }

    override fun setPedalListener(listener: (Int, Int) -> Unit) {
        pedalListener = listener
    }

    override fun setTrack(filename: String) {
        val stream = object {}.javaClass.getResourceAsStream("/songs/$filename.mid") ?: error("Song $filename was not found!")
        sequencer.setSequence(stream)
    }

    override fun play() {
        sequencer.start()
    }

    override fun pause() {
        sequencer.stop()
    }

    override fun stopAndReset() {
        sequencer.stop()
        sequencer.microsecondPosition = 0
    }

    override fun dispose() {
        input?.close()
        output?.close()
        sequencer.close()
    }

    override var positionUs: Long
        get() = sequencer.microsecondPosition
        set(value) {
            sequencer.microsecondPosition = value
        }
    override var positionTicks: Long
        get() = sequencer.tickPosition
        set(value) {
            sequencer.tickPosition = value
        }
}
