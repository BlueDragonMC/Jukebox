package com.bluedragonmc.jukebox.nbs

import java.io.ByteArrayInputStream
import java.io.EOFException
import java.nio.charset.StandardCharsets.UTF_8
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class NBSReaderTest {

    @Test
    fun `reads little-endian unsigned shorts`() {
        val reader = NBSReader(ByteArrayInputStream(bytes(0x34, 0x12)))

        assertEquals(0x1234, reader.readUnsignedShort())
    }

    @Test
    fun `reads little-endian signed shorts`() {
        val reader = NBSReader(ByteArrayInputStream(bytes(0xFE, 0xFF)))

        val expected: Short = -2
        assertEquals(expected, reader.readShort())
    }

    @Test
    fun `reads little-endian ints`() {
        val reader = NBSReader(ByteArrayInputStream(bytes(0x78, 0x56, 0x34, 0x12)))

        assertEquals(0x12345678, reader.readInt())
    }

    @Test
    fun `reads utf8 strings`() {
        val string = "Café"
        val encoded = string.toByteArray(UTF_8)
        val reader = NBSReader(
            ByteArrayInputStream(bytes(encoded.size, 0, 0, 0) + encoded)
        )

        assertEquals(string, reader.readString())
    }

    @Test
    fun `throws on unexpected end of input`() {
        assertFailsWith<EOFException> {
            NBSReader(ByteArrayInputStream(ByteArray(0))).readByte()
        }

        assertFailsWith<EOFException> {
            NBSReader(ByteArrayInputStream(bytes(3, 0, 0, 0, 0x41))).readString()
        }
    }

    private fun bytes(vararg values: Int): ByteArray {
        return ByteArray(values.size) { index -> values[index].toByte() }
    }
}
