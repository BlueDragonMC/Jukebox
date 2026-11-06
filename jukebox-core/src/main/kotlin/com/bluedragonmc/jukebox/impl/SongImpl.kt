package com.bluedragonmc.jukebox.impl

import com.bluedragonmc.jukebox.api.Note
import com.bluedragonmc.jukebox.api.Song

class SongImpl(
    override val tempo: Double,
    override val durationInTicks: Int,
    override val songName: String,
    override val author: String,
    override val originalAuthor: String,
    override val description: String,
    override val vanillaInstrumentCount: Int,
    private val ticks: List<Collection<Note>?>,
) : Song {
    override fun getNotesAt(tick: Int): Collection<Note> {
        return ticks[tick] ?: emptySet()
    }
}
