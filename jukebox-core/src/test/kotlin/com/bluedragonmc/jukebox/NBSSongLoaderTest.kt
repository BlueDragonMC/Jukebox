package com.bluedragonmc.jukebox

import com.bluedragonmc.jukebox.nbs.NBSSongLoader
import com.bluedragonmc.jukebox.nbs.NBSNote
import java.io.ByteArrayInputStream
import java.io.EOFException
import java.io.FilterInputStream
import java.io.InputStream
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NBSSongLoaderTest {

    private val loader = NBSSongLoader()

    @Test
    fun `loads classic fixture`() {
        val song = loadFixture("classic.nbs")

        assertEquals("Classic test", song.songName)
        assertEquals("Unknown", song.author)
        assertEquals("", song.originalAuthor)
        assertEquals("", song.description)
        assertEquals(10.0, song.tempo, 0.0001)
        assertEquals(37, song.durationInTicks)
        assertEquals(10, song.vanillaInstrumentCount)

        val note = song.getNotesAt(0).single() as NBSNote
        assertEquals(6, note.instrument.toInt())
        assertEquals(38, note.key.toInt())
        assertNull(note.velocity)
        assertNull(note.pan)
        assertNull(note.pitch)

        assertEquals(2, song.getNotesAt(12).size)
    }

    @Test
    fun `loads modern v4 fixture`() {
        val song = loadFixture("v4-demo.nbs")

        assertEquals("demo", song.songName)
        assertEquals("fizzy", song.author)
        assertEquals("", song.originalAuthor)
        assertEquals("This song is use for testing purposes", song.description)
        assertEquals(10.0, song.tempo, 0.0001)
        assertEquals(288, song.durationInTicks)
        assertEquals(16, song.vanillaInstrumentCount)

        val note = song.getNotesAt(4).single() as NBSNote
        assertEquals(0, note.instrument.toInt())
        assertEquals(41, note.key.toInt())
        assertEquals(100, note.velocity?.toInt())
        assertEquals(100, note.pan?.toInt())
        assertEquals(0, note.pitch?.toInt())

        assertEquals(2, song.getNotesAt(17).size)
        assertEquals(2, song.getNotesAt(287).size)
    }

    @Test
    fun `loads pre-v3 fixtures without stored song length`() {
        for (fixture in listOf("v1-demo.nbs", "v2-demo.nbs")) {
            val song = loadFixture(fixture)

            assertEquals("demo", song.songName, fixture)
            assertEquals(288, song.durationInTicks, fixture)
            assertEquals(2, song.getNotesAt(287).size, fixture)

            val note = song.getNotesAt(4).single() as NBSNote
            assertNull(note.velocity, fixture)
            assertNull(note.pan, fixture)
            assertNull(note.pitch, fixture)
        }
    }

    @Test
    fun `loads modern v3 fixture with stored song length`() {
        val song = loadFixture("v3-demo.nbs")

        assertEquals("demo", song.songName)
        assertEquals(288, song.durationInTicks)
        assertEquals(2, song.getNotesAt(287).size)

        val note = song.getNotesAt(4).single() as NBSNote
        assertNull(note.velocity)
        assertNull(note.pan)
        assertNull(note.pitch)
    }

    @Test
    fun `decodes utf8 metadata`() {
        val song = loadFixture("v4-utf8-metadata.nbs")

        assertEquals("Café ♪", song.songName)
        assertEquals("Sømeone", song.author)
        assertEquals("Origineel — 日本語", song.originalAuthor)
        assertEquals("naïve\nsecond line", song.description)
    }

    @Test
    fun `loads modern v5 fixture with note panning and pitch`() {
        val song = loadFixture("v5-microtones.nbs")

        assertEquals(11.5, song.tempo, 0.0001)
        assertEquals(33, song.durationInTicks)

        val first = song.getNotesAt(8).single() as NBSNote
        assertEquals(1, first.instrument.toInt())
        assertEquals(51, first.key.toInt())
        assertEquals(100, first.velocity?.toInt())
        assertEquals(100, first.pan?.toInt())
        assertEquals(20, first.pitch?.toInt())

        val detuned = song.getNotesAt(14).single() as NBSNote
        assertEquals(11, detuned.instrument.toInt())
        assertEquals(39, detuned.key.toInt())
        assertEquals(-40, detuned.pitch?.toInt())
    }

    @Test
    fun `loads modern v5 fixture with layer panning`() {
        val song = loadFixture("v5-layer-panning.nbs")

        assertEquals("Stereo", song.songName)
        assertEquals("IoeCmcomc", song.author)
        assertEquals("No one", song.originalAuthor)
        assertEquals("nxfgjkdhgisdfhiufyiushfdhkjfh\nfsfsfsfg sdfs", song.description)
        assertEquals(10.0, song.tempo, 0.0001)
        assertEquals(127, song.durationInTicks)

        assertEquals(
            setOf(0, 7, 13),
            song.getNotesAt(0).map { it.instrument.toInt() }.toSet()
        )
    }

    @Test
    fun `loads modern v5 fixture with custom instruments`() {
        val song = loadFixture("v5-custom-instrument.nbs")

        assertEquals(75, song.durationInTicks)

        val lastNote = song.getNotesAt(74).single() as NBSNote
        assertEquals(16, lastNote.instrument.toInt())
        assertEquals(57, lastNote.key.toInt())
    }

    @Test
    fun `loads modern v6 fixture with new trumpet instruments`() {
        val song = loadFixture("v6-na-na.nbs")

        assertEquals("Unknown", song.songName)
        assertEquals("Unknown", song.author)
        assertEquals("", song.originalAuthor)
        assertEquals("", song.description)
        assertEquals(6.0, song.tempo, 0.0001)
        assertEquals(256, song.durationInTicks)
        assertEquals(20, song.vanillaInstrumentCount)

        val trumpet = song.getNotesAt(1).single() as NBSNote
        assertEquals(16, trumpet.instrument.toInt())
        assertEquals(48, trumpet.key.toInt())

        val finalNotes = song.getNotesAt(255)
        assertEquals(4, finalNotes.size)
        assertTrue(finalNotes.any { (it as NBSNote).instrument.toInt() == 18 })
    }

    @Test
    fun `reads from a stream that returns one byte at a time`() {
        val song = loader.load(
            OneByteAtATimeInputStream(ByteArrayInputStream(fixture("v5-simple.nbs")))
        )

        assertEquals("foo", song.songName)
        assertEquals(9, song.durationInTicks)
        assertEquals(1, song.getNotesAt(8).size)
    }

    @Test
    fun `does not close a caller-provided stream`() {
        val input = CloseTrackingInputStream(ByteArrayInputStream(fixture("v5-simple.nbs")))

        loader.load(input)

        assertFalse(input.closed, "SongLoader.load(InputStream) must not close the caller's stream")
    }

    @Test
    fun `loads from a path`() {
        val path = Files.createTempFile("jukebox-test", ".nbs")
        try {
            Files.write(path, fixture("v5-simple.nbs"))

            val song = loader.load(path)

            assertEquals("foo", song.songName)
            assertEquals(9, song.durationInTicks)
        } finally {
            Files.deleteIfExists(path)
        }
    }

    @Test
    fun `throws on truncated input`() {
        val bytes = fixture("v5-simple.nbs")

        assertFailsWith<EOFException> {
            loader.load(bytes.copyOf(bytes.size - 4))
        }
    }

    @Test
    fun `notes outside the song return empty collections`() {
        val song = loadFixture("v5-simple.nbs")

        assertTrue(song.getNotesAt(1).isEmpty())
        assertTrue(song.getNotesAt(3).isEmpty())
    }

    private fun fixture(name: String): ByteArray {
        return javaClass.getResourceAsStream("/nbs/$name")?.use { it.readBytes() }
            ?: error("Missing test fixture: $name")
    }

    private fun loadFixture(name: String) = loader.load(fixture(name))

    private class OneByteAtATimeInputStream(input: InputStream) : FilterInputStream(input) {
        override fun read(b: ByteArray, off: Int, len: Int): Int {
            if (len == 0) return 0
            val value = super.read()
            if (value == -1) return -1
            b[off] = value.toByte()
            return 1
        }
    }

    private class CloseTrackingInputStream(input: InputStream) : FilterInputStream(input) {
        var closed = false
            private set

        override fun close() {
            closed = true
            super.close()
        }
    }
}
