package com.bluedragonmc.jukebox.api

interface Song {

    /**
     * The tempo of the song, measured in ticks per second.
     */
    val tempo: Double

    val durationInTicks: Int

    val durationInSeconds: Double
        get() = durationInTicks / tempo

    val songName: String

    val author: String

    val originalAuthor: String

    val description: String

    val vanillaInstrumentCount: Int

    fun getNotesAt(tick: Int): Collection<Note>
}
