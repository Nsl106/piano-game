package io.github.nsl106.io.songloader.midiwrapper

data class PitchBend(val rangeLSB: Byte, val rangeMSB: Byte, val channel: Int = 0): Message {
    override val command = channel + 0xE0
    override val byteOne = rangeLSB
    override val byteTwo = rangeMSB

    init {
        assert(channel in 0..15)
        assert(rangeLSB in 0..127)
        assert(rangeMSB in 0..127)

        assert(command in 0xE0..0xEF)
    }
}
