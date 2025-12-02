package io.github.nsl106.io.songloader

data class Song(val lengthTicks: Int, val lengthMillis: Int, val tracks: Set<Set<Note>>)
