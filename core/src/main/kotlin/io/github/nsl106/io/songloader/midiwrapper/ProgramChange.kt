package io.github.nsl106.io.songloader.midiwrapper

data class ProgramChange(val program: Byte, val channel: Int = 0): Message {
    override val command = channel + 0xC0
    override val byteOne = program
    override val byteTwo: Byte = 0

    init {
        assert(channel in 0..15)
        assert(program in 0..127)

        assert(command in 0xC0..0xCF)
    }
}
