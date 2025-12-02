package io.github.nsl106.io.songloader.midiwrapper

import javax.sound.midi.ShortMessage

sealed interface Message {
    val command: Int
    val byteOne: Byte
    val byteTwo: Byte

    companion object {
        fun fromShortMessage(message: ShortMessage): Message {
            val command = message.command
            val byteOne = message.data1.toByte()
            val byteTwo = message.data2.toByte()
            return when (command) {
                in 0x80..0x8F -> NoteOff(byteOne, byteTwo, command - 0x80)
                in 0x90..0x9F -> NoteOn(byteOne, byteTwo, command - 0x90)
                in 0xA0..0xAF -> PolyKeyPressure(byteOne, byteTwo, command - 0xA0)
                in 0xB0..0xBF -> ControlChange(byteOne, byteTwo, command - 0xB0)
                in 0xC0..0xCF -> ProgramChange(byteOne, command - 0xC0)
                in 0xD0..0xDF -> MonoKeyPressure(byteOne, command - 0xD0)
                in 0xE0..0xEF -> PitchBend(byteOne, byteTwo, command - 0xE0)
                else -> error("Invalid Command")
            }
        }
    }
}
