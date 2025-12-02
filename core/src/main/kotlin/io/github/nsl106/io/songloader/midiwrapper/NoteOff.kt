package io.github.nsl106.io.songloader.midiwrapper

data class NoteOff(val key: Byte, val velocity: Byte, val channel: Int = 0): Message {
    override val command = channel + 0x80
    override val byteOne = key
    override val byteTwo = velocity

    init {
        assert(channel in 0..15)
        assert(key in 0..127)
        assert(velocity in 0..127)

        assert(command in 0x80..0x8F)
    }
}
