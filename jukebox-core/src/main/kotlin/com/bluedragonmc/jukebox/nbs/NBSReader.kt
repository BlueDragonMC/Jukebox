package com.bluedragonmc.jukebox.nbs

import java.io.EOFException
import java.io.InputStream
import java.nio.charset.StandardCharsets

/**
 * Sequential little-endian reader for the NBS file format.
 */
internal class NBSReader(private val input: InputStream) {

    fun readByte(): Byte {
        val value = input.read()
        if (value == -1) throw EOFException("Unexpected end of NBS stream")
        return value.toByte()
    }

    fun readUnsignedByte(): Int = readByte().toInt() and 0xFF

    fun readShort(): Short {
        val low = readUnsignedByte()
        val high = readUnsignedByte()
        return ((high shl 8) or low).toShort()
    }

    fun readUnsignedShort(): Int = readShort().toInt() and 0xFFFF

    fun readInt(): Int {
        val b0 = readUnsignedByte()
        val b1 = readUnsignedByte()
        val b2 = readUnsignedByte()
        val b3 = readUnsignedByte()
        return b0 or (b1 shl 8) or (b2 shl 16) or (b3 shl 24)
    }

    fun readString(): String {
        val length = readInt()
        if (length == 0) return ""
        require(length > 0) { "Invalid string length in NBS file: $length" }
        return String(readFully(length), StandardCharsets.UTF_8)
    }

    private fun readFully(length: Int): ByteArray {
        val bytes = ByteArray(length)
        var offset = 0
        while (offset < length) {
            val read = input.read(bytes, offset, length - offset)
            if (read == -1) {
                throw EOFException("Unexpected end of NBS stream: expected $length bytes, got $offset")
            }
            offset += read
        }
        return bytes
    }
}
