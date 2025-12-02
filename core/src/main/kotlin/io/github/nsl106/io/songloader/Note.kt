package io.github.nsl106.io.songloader

data class Note(val midiNote: Byte, val volume: Byte, val absoluteTimeStartUs: Long, val absoluteTimeEndUs: Long, val startTick: Int, val endTick: Int)
