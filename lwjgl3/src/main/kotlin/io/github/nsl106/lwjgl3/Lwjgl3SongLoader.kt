package io.github.nsl106.lwjgl3

import io.github.nsl106.io.songloader.Note
import io.github.nsl106.io.songloader.Song
import io.github.nsl106.io.songloader.SongLoader
import io.github.nsl106.io.songloader.midiwrapper.Message
import io.github.nsl106.io.songloader.midiwrapper.NoteOff
import io.github.nsl106.io.songloader.midiwrapper.NoteOn
import java.math.BigInteger
import javax.sound.midi.*
import kotlin.math.roundToLong

class Lwjgl3SongLoader: SongLoader {
    override fun load(filename: String): Song {
        val stream = object {}.javaClass.getResourceAsStream("/songs/$filename.mid") ?: error("Song $filename was not found!")

        val sequence = MidiSystem.getSequence(stream)

        assert(sequence.divisionType == Sequence.PPQ)

        val ticksPerQuarter = sequence.resolution

        println("Resolution: $ticksPerQuarter")

        val tickToUSMap = mutableMapOf(0L to (500_000.0 / ticksPerQuarter))

        data class MidiNoteData(val key: Byte, val velocity: Byte, val tick: Int, val absoluteTimeUs: Long)

        val midiTracks = sequence.tracks.map { midiTrack ->
            // First collect midi note data
            val notes = mutableSetOf<MidiNoteData>()

            // For each event in the list, create a MidiNoteData instance
            // Also track the current tempo and such to calculate the absolute time in seconds each beat happens (instead of midi ticks)
            for (midiEvent in midiTrack.toList()) {
                val microsecondsPerTick = tickToUSMap.filter { it.key <= midiEvent.tick }.maxBy { it.key }.value
                when (val midiMessage = midiEvent.message) {
                    is ShortMessage -> {
                        when (val message = Message.fromShortMessage(midiMessage)) {
                            is NoteOff -> notes.add(MidiNoteData(message.key, 0, midiEvent.tick.toInt(), (microsecondsPerTick * midiEvent.tick).roundToLong()))
                            is NoteOn -> notes.add(MidiNoteData(message.key, message.velocity, midiEvent.tick.toInt(), (microsecondsPerTick * midiEvent.tick).roundToLong()))
                            else -> {}
                        }
                    }

                    is MetaMessage -> {
                        when (midiMessage.type) {
                            0x00 -> {} // The number of a sequence
                            0x01 -> {} // Some text
                            0x02 -> {} // A copyright notice
                            0x03 -> {} // A track name 	At delta time 0
                            0x04 -> {} // The name of an instrument in the current track
                            0x05 -> {} // Lyrics, usually a syllable per quarter note
                            0x06 -> {} // The text of a marker
                            0x07 -> {} // The text of a cue, usually to prompt for some action from the user
                            0x20 -> {} // A channel number (following meta messages will apply to this channel
                            0x2F -> {} // At the end of each track
                            0x51 -> {
                                val microsecondsPerQuarter = BigInteger(midiMessage.data).toDouble()
                                tickToUSMap[midiEvent.tick] = microsecondsPerQuarter / ticksPerQuarter // The number of microseconds per quarter
                                println("us per quarter: $microsecondsPerQuarter, BPM: ${60_000_000 / microsecondsPerQuarter}, ticks per us: ${microsecondsPerQuarter.div(ticksPerQuarter)}, event tick: ${midiEvent.tick}")
                            }

                            0x54 -> {} // SMPTE time to denote playback offset from the beginning
                            0x58 -> {} // Time signature, metronome clicks, and size of a beat in 32nd notes
                            0x59 -> {} // A key signature
                            0x7F -> {} // Something specific to the MIDI device manufacturer
                        }
                    }
                }
            }

            // Group each event by key and sort them into the order they happen
            // This will let us turn each group of "on" ond "off" events into a single event with the duration of the note
            val keyStates = notes.groupBy { it.key }.mapValues { (key, value) -> value.sortedBy { it.tick } }

            // Flat map because we don't need to group by key anymore, just need a list of notes in the track
            keyStates
                .flatMap { (key, notes) ->
                    notes
                        // Group each note with the next
                        .zipWithNext()
                        // Remove every second one so we have groups of [1,2] [3,4] etc. from the original list
                        // This means each note is grouped with its respective off event
                        .filterIndexed { i, _ -> i % 2 == 0 }
                        .map { (start, end) ->
                            assert(start.key == end.key && end.velocity == 0.toByte())
                            Note(start.key, start.velocity, start.absoluteTimeUs, end.absoluteTimeUs, start.tick, end.tick)
                        }
                }.toSet()
        }.toSet()

        return Song(sequence.tickLength.toInt(), (sequence.microsecondLength / 1000).toInt(), midiTracks)
    }

    private fun Track.toList() = buildList { for (i in 0..<size()) this@buildList.add(this@toList.get(i)) }
}
