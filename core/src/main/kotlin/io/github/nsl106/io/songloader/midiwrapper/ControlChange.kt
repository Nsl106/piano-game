package io.github.nsl106.io.songloader.midiwrapper

data class ControlChange(val control: Byte, val controlValue: Byte, val channel: Int = 0): Message {
    override val command = channel + 0xB0
    override val byteOne = control
    override val byteTwo = controlValue

    init {
        assert(channel in 0..15)
        assert(control in 0..127)
        assert(controlValue in 0..127)

        assert(command in 0xB0..0xBF)
    }
}
