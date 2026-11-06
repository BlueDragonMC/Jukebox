package com.bluedragonmc.jukebox.api

import java.io.InputStream
import java.nio.file.Path
import kotlin.io.path.inputStream

/**
 * Parses songs from byte streams.
 *
 * Implementations are stateless and may be reused for multiple songs.
 */
interface SongLoader {

    /**
     * Reads a song from [input].
     *
     * This method does not close the stream.
     * The loader may buffer reads, so the stream position after loading is not
     * guaranteed to be immediately after the last parsed byte.
     */
    fun load(input: InputStream): Song

    /**
     * Reads a song from an in-memory byte array.
     */
    fun load(bytes: ByteArray): Song = load(bytes.inputStream())

    /**
     * Reads a song from [path].
     */
    fun load(path: Path): Song = path.inputStream().use { input ->
        load(input)
    }
}
