package com.bluedragonmc.jukebox.nbs

import com.bluedragonmc.jukebox.api.Note

class NBSNote(
    override val instrument: Byte,
    override val key: Byte,
    override val velocity: Byte?,
    override val pan: Byte?,
    override val pitch: Short?,
) : Note {
    companion object {
        internal fun read(version: NBSFormat, reader: NBSReader): NBSNote {
            return if (version >= NBSFormat.MODERN_4) {
                NBSNote(
                    reader.readByte(),
                    reader.readByte(),
                    reader.readByte(),
                    reader.readByte(),
                    reader.readShort()
                )
            } else {
                NBSNote(
                    reader.readByte(),
                    reader.readByte(),
                    null,
                    null,
                    null
                )
            }
        }
    }
}
