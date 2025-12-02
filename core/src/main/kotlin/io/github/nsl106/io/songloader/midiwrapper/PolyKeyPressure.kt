package io.github.nsl106.io.songloader.midiwrapper

data class PolyKeyPressure(val key: Byte, val pressure: Byte, val channel: Int = 0): Message {
    override val command = channel + 0xA0
    override val byteOne = key
    override val byteTwo = pressure

    init {
        assert(channel in 0..15)
        assert(key in 0..127)
        assert(pressure in 0..127)

        assert(command in 0xA0..0xAF)
    }
}
