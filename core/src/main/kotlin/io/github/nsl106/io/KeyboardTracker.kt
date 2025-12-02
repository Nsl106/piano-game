package io.github.nsl106.io

import io.github.nsl106.io.keyboardinput.MidiKeyboardInterface

class KeyboardTracker(input: MidiKeyboardInterface) {
    data class KeyState(var startTimeMillis: Long = -1L, var endTimeMillis: Long = -1L, var volume: Int = 0) {
        val isPressed get() = startTimeMillis > endTimeMillis
    }

    val keyHistory = (1..88).associateWith { mutableListOf<KeyState>() }

    init {
        input.setKeyListener(::setKey)
    }

    fun clearHistoryAfter(timeMillis: Long) {
        keyHistory.values.forEach { history -> history.removeIf { state -> state.endTimeMillis != -1L && state.endTimeMillis < timeMillis } }
    }

    private fun setKey(key: Int, volume: Int) {
        if (volume == 0) {
            val state = keyHistory[key]!!.last()
            state.endTimeMillis = System.currentTimeMillis()
        } else {
            keyHistory[key]!!.add(KeyState(startTimeMillis = System.currentTimeMillis(), volume = volume))
        }
    }
}
