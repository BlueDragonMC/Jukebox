package com.bluedragonmc.jukebox.player

import com.bluedragonmc.jukebox.api.SongLoader
import com.velocitypowered.api.proxy.ProxyServer

/**
 * Public API exposed by the Jukebox Velocity plugin.
 */
interface Jukebox {

    /**
     * Returns the plugin's default NBS song loader.
     */
    fun getSongLoader(): SongLoader

    /**
     * Creates a [SongPlayer] isolated to [plugin].
     */
    fun getSongPlayer(plugin: Any, proxyServer: ProxyServer): SongPlayer
}

/**
 * Returns the API of the installed Jukebox plugin.
 *
 * The Jukebox plugin must be installed on the proxy, and your plugin should declare
 * a dependency on `bluedragon-jukebox` so that Velocity exposes its classes to you.
 */
fun ProxyServer.jukebox(): Jukebox {
    val container = pluginManager.getPlugin("bluedragon-jukebox").orElse(null)
        ?: error("The Jukebox plugin (bluedragon-jukebox) is not installed")
    val instance = container.instance.orElse(null)
        ?: error("The bluedragon-jukebox plugin has no instance")
    return instance as? Jukebox
        ?: error("The bluedragon-jukebox plugin does not expose the Jukebox API")
}
