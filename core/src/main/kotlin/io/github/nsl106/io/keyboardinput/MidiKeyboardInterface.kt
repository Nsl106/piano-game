package io.github.nsl106.io.keyboardinput

interface MidiKeyboardInterface {
    val isConnected: Boolean
    fun setKeyListener(listener: (Int, Int) -> Unit)
    fun setPedalListener(listener: (Int, Int) -> Unit)

    fun setTrack(filename: String)
    fun play()
    fun pause()
    fun stopAndReset()
    fun dispose()
    var positionUs: Long
    val positionTicks: Long
}
