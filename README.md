# Jukebox

![GitHub last commit](https://img.shields.io/github/last-commit/BlueDragonMC/Jukebox)
[![.github/workflows/gradle.yml](https://github.com/BlueDragonMC/Jukebox/actions/workflows/gradle.yml/badge.svg)](https://github.com/BlueDragonMC/Jukebox/actions/workflows/gradle.yml)

[![BlueDragon Logo](./favicon_64.png)](https://bluedragonmc.com)

**An NBS parser library and a Velocity plugin for playing Note Block Studio (NBS) songs on a Velocity proxy.**

## Project structure

This repository contains three Gradle modules:

- `jukebox-core`: an NBS parser and data classes for song information.
- `jukebox-velocity-api`: the public API of the Velocity plugin (`SongPlayer`, events, `Jukebox`).
- `jukebox-velocity`: the Velocity plugin implementation and release fat JAR, which depends on both libraries.

## Dependencies

This plugin requires [Protocolize](https://github.com/Exceptionflug/protocolize) for sound effects and
inventories ([SpigotMC page](https://www.spigotmc.org/resources/protocolize-protocollib-for-bungeecord-waterfall-velocity.63778/)).

## Usage as a Velocity Plugin

**Setup**:

1. Copy the plugin into your `plugins` folder
2. Launch the Velocity proxy
3. Place NBS files into the newly-created folder, located at: `plugins/bluedragon-jukebox/songs/`
4. Restart the Velocity proxy
5. Give yourself and other players the necessary permissions

**In-game usage**:

* Use `/play` to select a song. A menu will open, and clicking on a song will play it.
* Use `/pause` to pause the song, and `/resume` to resume it after pausing.

**Permissions**:

| Command   | Permission     |
|-----------|----------------|
| `/play`   | jukebox.play   |
| `/pause`  | jukebox.pause  |
| `/resume` | jukebox.resume |

## Usage as a Library

Add the following to your build file:

```kotlin
repositories {
    maven(url = "https://reposilite.bluedragonmc.com/releases")
}

dependencies {
    implementation("com.bluedragonmc:jukebox-core:${version}")
}
```

`NBSSongLoader` can read from any `InputStream`, byte array, or `Path`:

```kotlin
import com.bluedragonmc.jukebox.nbs.NBSSongLoader
import java.nio.file.Files
import java.nio.file.Path

val songLoader = NBSSongLoader()

// The Path overload opens and closes the stream for you.
val song = songLoader.load(Path("my_song.nbs"))

// You can also load from any InputStream, but you'll need to close the stream once you're done using the Song.
Files.newInputStream(Path("my_song.nbs")).use { input ->
    val songFromStream = songLoader.load("my_song.nbs", input)
}
```

## Usage as a Velocity Plugin API

The public API for the Velocity plugin is published as `jukebox-velocity-api`. Add it to your plugin as a compile-only dependency:

```kotlin
repositories {
    maven(url = "https://reposilite.bluedragonmc.com/releases")
}

dependencies {
    compileOnly("com.bluedragonmc:jukebox-velocity-api:${version}")
}
```

Your plugin should also declare a dependency on Jukebox so that Velocity exposes the plugin classes to your classloader:

```kotlin
@Plugin(
    id = "my-plugin",
    dependencies = [Dependency(id = "bluedragon-jukebox")]
)
```

Then get the API from the proxy:

```kotlin
import com.bluedragonmc.jukebox.player.jukebox

val jukebox = proxyServer.jukebox()
val songLoader = jukebox.getSongLoader()

// Your SongPlayer instance will be isolated from other plugins; see the note below for more details.
val songPlayer = jukebox.getSongPlayer(myPluginInstance, proxyServer)
```

The `jukebox()` extension looks up the installed Jukebox plugin and returns its `Jukebox` API.

Here is an example of what you can do with them:

```kotlin
val mySong = songLoader.load(Path("my_song.nbs"))
val player = proxyServer.getPlayer("YourUsername")

// Play the song
songPlayer.play(mySong, player, startTimeInTicks = 0)
// Temporarily stop the song
songPlayer.pause(player)
// Resume a paused song
songPlayer.resume(player)
// Clear the current song and stop playing it.
// This prevents the song from being resumed.
songPlayer.stop(player)
// Get some information about the current song
val info = songPlayer.getCurrentSong(player)
println("Paused: ${info.isPaused}")
println("Current song: ${info.song.songName}; arranged by ${info.song.author} and originally created by ${info.song.originalAuthor}. Description: \"${info.song.description}\"")
println("Progress: ${info.currentTick} / ${info.song.durationInTicks} ticks.")
```

### A note on class loader isolation
Velocity strictly isolates plugins by using a different class loader for each one.
This means that `SongPlayer` instances created via different plugins will be unaware of each other and could play songs to the same player at the same time.
To combat this, you will have to listen to the plugin's events (see below) and stop playing in your plugin if a song starts playing from another plugin.

## Events

These events are part of the published `jukebox-velocity-api` artifact.

| Event name      | Purpose                                                               |
|-----------------|-----------------------------------------------------------------------|
| SongEndEvent    | Called when a song ends or was manually stopped.                      |
| SongPauseEvent  | Called when a song is paused.                                         |
| SongResumeEvent | Called when a pause song is resumed.                                  |
| SongStartEvent  | Called once when a song is started, and not again when it is resumed. |

## Special Thanks

- Both the [OpenNBS format page](https://opennbs.org/nbs) and EmortalMC's [NBStom](https://github.com/EmortalMC/NBStom)
  project were great guides for writing the NBS parser for this project.