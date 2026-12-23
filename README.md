# REWIND CLIENT

A modular Fabric mod for **Minecraft Java 1.21.4**.

## Features

- **Menu:** press `R` to open the dark, square-edged REWIND CLIENT menu.
- **Singleplayer gameplay cheats:** server-backed Fly, Speed, No Fall, and Reach work in a solo Survival world, including Hardcore. They do not switch the player to Creative or turn off the world's Hardcore flag.
- **Solo lock:** gameplay changes run only when the integrated server has exactly one player and that player is the local host. They are restored if another player joins or the world closes.
- **Visuals:** Fullbright.
- **ESP:** player and mob bounding-box outlines.
- **X-ray tools:** scans block data in currently loaded chunks and lists selected nearby ores with coordinates.
- **HUD:** independent FPS and coordinate display, plus ore finder output.
- **Performance:** preset disables clouds, reduces particles, and lowers entity render distance. Original settings are restored when the preset is disabled.
- **Config:** settings are stored in `config/rewind-client.json`.

## Build

Requirements:
- Java 21
- Minecraft 1.21.4
- Fabric Loader 0.16.14+
- Fabric API for Minecraft 1.21.4

Build:

```bash
./gradlew --no-daemon clean build
```

Output:

```
build/libs/rewind-client-1.2.0.jar
```

## Install

1. Install Fabric Loader for Minecraft 1.21.4.
2. Install Fabric API for Minecraft 1.21.4.
3. Put `rewind-client-1.2.0.jar` in the Minecraft `mods` folder.
4. Launch the Fabric 1.21.4 profile.

## Hardcore safety

The mod never changes the world's Hardcore setting or changes the player's Survival game mode. Server-backed cheats are enabled only in a local integrated world with exactly one player. The mod restores modified attributes and abilities when a feature is disabled or the player leaves the world.

These cheats are intended for a local singleplayer save. On dedicated servers and LAN sessions with more than one player, gameplay changes are locked.

## Compatibility

This release line targets Minecraft **1.21.4**. Builds for that Minecraft version are grouped under the `mc-1.21.4` release.
