package com.bluedragonmc.jukebox.player

import com.bluedragonmc.jukebox.api.Song
import com.velocitypowered.api.proxy.Player

interface SongPlayingStatus {
    var isPaused: Boolean
    val song: Song
    val player: Player
    val currentTick: Int
}
