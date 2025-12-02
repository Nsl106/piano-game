package io.github.nsl106.io.songloader

interface SongLoader {
    fun load(filename: String): Song
}
