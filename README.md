# REWIND CLIENT

A modular Fabric client mod for **Minecraft Java 1.21.4**.

## Features

- **Menu:** press `R` to open the dark REWIND CLIENT menu.
- **Host gameplay features:** server-backed Fly, Speed, No Fall, and Reach work for the world owner in solo worlds and integrated **Open to LAN** worlds.
- **Host-only control:** the integrated server applies movement and damage changes only to the host player. Friends joining the LAN world are not modified. No anti-cheat bypass or stealth behavior is included.
- **Visuals:** Fullbright.
- **ESP:** player and mob bounding-box outlines.
- **Ore locator:** scans blocks in currently loaded chunks and lists selected nearby ores with coordinates.
- **HUD:** FPS, coordinates, and ore finder output.
- **FPS performance preset:** switches graphics to Fast, disables clouds and entity shadows, minimizes particles, reduces entity render distance, caps render distance at 6 chunks, caps simulation distance at 4 chunks, and disables biome blending. The preset saves and restores the previous values.
- **Config:** settings are stored in `config/rewind-client.json`.

The performance preset reduces rendering and simulation workload. Actual FPS gains depend on the PC, scene, drivers, and whether the game is CPU- or GPU-limited.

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
build/libs/rewind-client-1.3.0.jar
```

## Install

1. Install Fabric Loader for Minecraft 1.21.4.
2. Install Fabric API for Minecraft 1.21.4.
3. Put `rewind-client-1.3.0.jar` in the Minecraft `mods` folder.
4. Launch the Fabric 1.21.4 profile.

## Using host gameplay features with friends

1. Install the mod on the PC hosting the world.
2. Start the world in Survival.
3. Open the world to LAN.
4. Open the REWIND CLIENT menu and enable the desired features.

The mod changes only the host player's server-side attributes. Friends can join without having the client UI installed; the mod does not add custom network packets. A dedicated server is not supported by this client build.

## Hardcore

The mod does not change the world's Hardcore setting or switch the player to Creative or Spectator. Fly, Speed, No Fall, and Reach change gameplay rules for the host player, so use them only in worlds where everyone playing agrees.

## Compatibility

This release line targets Minecraft **1.21.4** and uses Fabric.

## Minecraft 1.0.0 status

There is no Minecraft 1.0.0 JAR in this release line yet. Minecraft 1.0.0 predates the integrated singleplayer server and Open to LAN, which arrived in 1.3.1. A multiplayer build for 1.0.0 therefore needs separate client and dedicated-server support, using the period-correct ModLoader and ModLoaderMP APIs. A client-only port would not make server-authoritative gameplay features work correctly for friends.
