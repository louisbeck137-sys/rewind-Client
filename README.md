# REWIND CLIENT

A modular Fabric client mod for **Minecraft Java 1.21.4**.

## Features

- **Menu:** press `R` to open the dark REWIND CLIENT menu.
- **Movement:** Fly, Speed, and No Fall.
- **Visuals:** Fullbright and X-ray ore outlines.
- **ESP:** Player boxes, mob boxes, and Block ESP for chests, barrels, ender chests, and spawners.
- **Host Cheats:** Reach, Scaffold, and Spider.
- **HUD:** FPS and coordinates.
- **Config:** settings are stored in `config/rewind-client.json`.

## Host-only behavior

Gameplay automation is restricted to the owner of an integrated singleplayer/Open to LAN world. Dedicated servers and remote multiplayer servers are not supported.

- **Scaffold:** places blocks from the hotbar beneath the moving host player when a valid block face is available.
- **Spider:** allows the host player to climb when pressing against a wall.
- **Reach, Fly, Speed, and No Fall:** change only the host player's integrated-server attributes and damage handling.
- LAN players are not modified by host-side movement settings. No anti-cheat bypass or stealth behavior is included.

## Visual details

- **X-ray:** outlines selected ore blocks in the nearby loaded area. It does not reveal unexplored chunks or turn every stone block transparent.
- **Block ESP:** outlines nearby chests, trapped chests, ender chests, barrels, and spawners.
- Both block overlays scan a bounded area around the player and update periodically.

## Dependencies

Install these separately:
- Fabric Loader 0.16.14 or newer.
- Fabric API 0.119.4+1.21.4.
- Java 21.

REWIND CLIENT is distributed as a standalone JAR. Sodium, Sodium Extras, Distant Horizons, and other performance mods are not bundled.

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
build/libs/rewind-client-1.5.0.jar
```

## Install

1. Install Fabric Loader for Minecraft 1.21.4.
2. Install Fabric API 0.119.4+1.21.4.
3. Copy `rewind-client-1.5.0.jar` into your instance's `mods` folder.
4. Launch the Fabric 1.21.4 profile.

## Using host gameplay features with friends

1. Install the mod on the PC hosting the world.
2. Start the world in Survival.
3. Open the world to LAN.
4. Open the REWIND CLIENT menu and enable the desired host-only features.

The mod changes only the host player's server-side attributes. Friends can join without having the client UI installed; the mod does not add custom network packets. A dedicated server is not supported by this client build.

## Hardcore

The mod does not change the world's Hardcore setting or switch the player to Creative or Spectator. Host gameplay features change gameplay rules for the host player, so use them only in worlds where everyone playing agrees.

## Releases

Git tags use the Minecraft version, for example `mc-1.21.4`. There is one release per Minecraft version.

## Compatibility

This release line targets Minecraft **1.21.4** and uses Fabric.

## Minecraft 1.0.0 status

There is no Minecraft 1.0.0 JAR in this release line yet. Minecraft 1.0.0 predates the integrated singleplayer server and Open to LAN, which arrived in 1.3.1. A multiplayer build for 1.0.0 therefore needs separate client and dedicated-server support, using the period-correct ModLoader and ModLoaderMP APIs. A client-only port would not make server-authoritative gameplay features work correctly for friends.


## Version 2.1.1

Minecraft 1.21.4 compatibility build. The 2.1.1 port includes the expanded module settings and initial movement-module implementations. Features marked as settings-only in the client menu are not implemented yet.
