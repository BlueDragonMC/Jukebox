package com.bluedragonmc.jukebox.nbs

import com.bluedragonmc.jukebox.api.Note
import com.bluedragonmc.jukebox.api.Song
import com.bluedragonmc.jukebox.api.SongLoader
import com.bluedragonmc.jukebox.impl.SongImpl
import java.io.InputStream

class NBSSongLoader : SongLoader {
    override fun load(input: InputStream): Song {
        val reader = NBSReader(input.buffered())

        val firstBytes =
            reader.readUnsignedShort() // The first two bytes could be 00 (new NBS format) or the length of the song (NBS classic format)
        val songLength: Short
        val version: NBSFormat
        var vanillaInstrumentCount = 10
        if (firstBytes == 0) {
            // New OpenNBS format
            val versionByte = reader.readByte() // the new OpenNBS format version (1-6)
            version = NBSFormat.modern(versionByte)
            vanillaInstrumentCount = reader.readUnsignedByte() // the index at which custom instruments start
            if (version >= NBSFormat.MODERN_3) {
                songLength = reader.readShort() // song length in ticks
            } else {
                songLength = -1 // song length must be calculated based on the song's layers
            }
        } else {
            version = NBSFormat.CLASSIC
            songLength = firstBytes.toShort()
        }
        val layerCount = reader.readUnsignedShort()
        val songName = reader.readString().ifEmpty { "Unknown" }
        val author = reader.readString().ifEmpty { "Unknown" }
        val originalAuthor = reader.readString()
        val description = reader.readString()
        val tempo = reader.readUnsignedShort() / 100.0
        reader.readByte() // auto-saving enabled
        reader.readByte() // auto-saving duration
        reader.readByte() // time signature
        reader.readInt() // minutes spent editing
        reader.readInt() // total left clicks
        reader.readInt() // total right clicks
        reader.readInt() // total note blocks added
        reader.readInt() // total note blocks removed
        reader.readString() // .midi file name
        if (version >= NBSFormat.MODERN_4) {
            reader.readByte() // loop
            reader.readByte() // max loop count
            reader.readUnsignedShort() // loop start tick
        }

        // Read the song's notes
        var tick = -1
        val ticks = mutableListOf<MutableList<Note>?>()
        if (songLength >= 0) {
            repeat(songLength.toInt() + 1) { ticks.add(null) }
        }

        while (true) {
            val tickJumps = reader.readUnsignedShort() // the amount of "jumps" to the next tick with a note (horizontal)
            if (tickJumps == 0) break
            tick += tickJumps

            // Read the layers at this tick
            val notes = mutableListOf<Note>()
            var layer = -1

            while (true) {
                val layerJumps = reader.readUnsignedShort() // the amount of "jumps" to the next layer with a note (vertical)
                if (layerJumps == 0) break
                layer += layerJumps
                notes.add(NBSNote.read(version, reader))
            }

            while (ticks.size <= tick) ticks.add(null)
            ticks[tick] = notes
        }

        // Read layers
        repeat(layerCount) {
            reader.readString() // name
            if (version >= NBSFormat.MODERN_4) {
                reader.readByte() // locked (1 = locked, 0 = unlocked)
            }
            reader.readByte() // volume (percentage, 0-100)
            if (version >= NBSFormat.MODERN_2) {
                reader.readByte() // stereo panning (0 = 2 blocks right, 100 = center, 200 = 2 blocks left)
            }
        }

        // Read custom instruments
        val customInstrumentCount = reader.readUnsignedByte()
        repeat(customInstrumentCount) {
            reader.readString() // instrument name
            reader.readString() // relative file path
            reader.readByte() // 0-87, default = 45
            reader.readByte() // whether the instrument shows piano key presses in the UI, 0 or 1
        }

        return SongImpl(
            tempo = tempo,
            durationInTicks = ticks.size,
            songName = songName,
            author = author,
            originalAuthor = originalAuthor,
            description = description,
            vanillaInstrumentCount = vanillaInstrumentCount,
            ticks = ticks
        )
    }
}
