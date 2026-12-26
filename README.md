# REWIND CLIENT

A modular Fabric client mod for **Minecraft Java Edition 26.4.1**.

## Features

- **Menu:** press `R` to open the REWIND CLIENT menu.
- **Movement:** Fly, Speed, and No Fall.
- **Visuals:** Fullbright and X-ray ore outlines.
- **ESP:** Player boxes, mob boxes, and Block ESP for chests, barrels, ender chests, and spawners.
- **Host Cheats:** Reach, Scaffold, and Spider.
- **HUD:** FPS and coordinates.
- **Config:** settings are stored in `config/rewind-client.json`.

## Host-only behavior

Gameplay changes are restricted to the owner of an integrated singleplayer/Open to LAN world. Dedicated servers and remote multiplayer servers are not supported.

- Fly, Speed, Reach, No Fall, and Spider are applied by the integrated server to its owner.
- Scaffold uses the local player's normal block interaction and is enabled only while connected to an integrated singleplayer server.
- Remote multiplayer players and dedicated servers are not modified.

## Visual details

- **X-ray:** outlines selected ore blocks in the nearby loaded area. It does not reveal unexplored chunks or make terrain transparent.
- **Block ESP:** outlines nearby chests, trapped chests, ender chests, barrels, and spawners.
- ESP scanning is spread across multiple ticks to avoid a large single-tick scan spike.

## Dependencies

Install these separately:
- Fabric Loader 0.20.1 or newer.
- Fabric API 0.170.1+26.4.1.
- Java 25.

REWIND CLIENT does not bundle Sodium, Sodium Extras, Distant Horizons, Fabric API, or any other performance mods.

## Build

Requirements:
- Java 25
- Minecraft 26.4.1
- Fabric Loader 0.20.1+
- Fabric API 0.170.1+26.4.1

Build:

```bash
./gradlew --no-daemon clean build
```

Output:

```
build/libs/rewind-client-2.0.0.jar
```

## Install

1. Install Fabric Loader for Minecraft 26.4.1.
2. Install Fabric API 0.170.1+26.4.1.
3. Copy `rewind-client-2.0.0.jar` into the instance's `mods` folder.
4. Launch the Fabric 26.4.1 profile.

## Notes

- Press `R` to open or close the client menu.
- Settings are saved in `config/rewind-client.json`.
- Host gameplay options are restricted to an integrated singleplayer host.
- This build intentionally contains no bundled performance-mod ZIP because those mods are managed separately by the player.

## Minecraft 1.21.4

The 1.21.4 source remains on the `mc-1.21.4` branch. Release tags use the Minecraft version, for example `mc-26.4.1`, rather than the mod version.
