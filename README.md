# REWIND CLIENT

A modular Fabric client mod for **Minecraft Java Edition 26.4.1**.

## Features

- **Menu:** press `R` to open the REWIND CLIENT menu.
- **Movement:** Fly, Speed, and No Fall.
- **Visuals:** Fullbright and X-ray ore outlines.
- **ESP:** Player boxes, mob boxes, and Block ESP for chests, barrels, ender chests, and spawners.
- **Singleplayer:** Reach, Scaffold, and Spider.
- **HUD:** FPS and coordinates.
- **Config:** settings are stored in `config/rewind-client.json`.

## Singleplayer behavior

Gameplay changes work in a normal offline singleplayer world through Minecraft's integrated server. **You do not need to use Open to LAN.** The mod targets only the local singleplayer owner; dedicated servers and remote multiplayer players are not modified.

- Fly, Speed, Reach, No Fall, Spider, and Scaffold are available in ordinary singleplayer.
- Scaffold uses the regular Minecraft block-interaction path.
- Visual features and HUD rendering run on the client.
- No anti-cheat bypass, stealth mode, packet spoofing, or remote-server manipulation is included.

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
- Singleplayer gameplay options work in an ordinary offline world; opening it to LAN is not required.
- This build intentionally contains no bundled performance-mod ZIP because those mods are managed separately by the player.

## Minecraft 1.21.4

The 1.21.4 source remains on the `mc-1.21.4` branch. Release tags use the Minecraft version, for example `mc-26.4.1`, rather than the mod version.
