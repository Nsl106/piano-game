package io.github.nsl106.io.songloader.midiwrapper

data class MonoKeyPressure(val pressureValue: Byte, val channel: Int = 0): Message {
    override val command = channel + 0xD0
    override val byteOne = pressureValue
    override val byteTwo: Byte = 0

    init {
        assert(channel in 0..15)
        assert(pressureValue in 0..127)

        assert(command in 0xD0..0xDF)
    }
}
