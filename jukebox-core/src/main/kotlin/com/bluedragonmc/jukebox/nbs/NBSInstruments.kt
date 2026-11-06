package com.bluedragonmc.jukebox.nbs

/**
 * Maps NBS instrument indices to Minecraft sound event IDs.
 */
object NBSInstruments {

    private val vanillaSoundKeys = listOf(
        "minecraft:block.note_block.harp",
        "minecraft:block.note_block.bass",
        "minecraft:block.note_block.basedrum",
        "minecraft:block.note_block.snare",
        "minecraft:block.note_block.hat",
        "minecraft:block.note_block.guitar",
        "minecraft:block.note_block.flute",
        "minecraft:block.note_block.bell",
        "minecraft:block.note_block.chime",
        "minecraft:block.note_block.xylophone",
        "minecraft:block.note_block.iron_xylophone",
        "minecraft:block.note_block.cow_bell",
        "minecraft:block.note_block.didgeridoo",
        "minecraft:block.note_block.bit",
        "minecraft:block.note_block.banjo",
        "minecraft:block.note_block.pling",
        "minecraft:block.note_block.trumpet",
        "minecraft:block.note_block.trumpet_exposed",
        "minecraft:block.note_block.trumpet_weathered",
        "minecraft:block.note_block.trumpet_oxidized",
    )

    /**
     * Returns the Minecraft sound event ID for a built-in NBS instrument, or `null`
     * if [instrument] refers to a custom instrument.
     */
    fun soundKey(instrument: Int, vanillaInstrumentCount: Int): String? {
        if (instrument !in 0 until vanillaInstrumentCount) return null
        return vanillaSoundKeys.getOrNull(instrument)
    }
}
