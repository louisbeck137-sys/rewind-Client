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
- **Bundled performance mods:** Sodium, Sodium Extras, and Distant Horizons are included in the separate ready-to-install performance bundle for Minecraft 1.21.4. They remain separate mod JARs rather than being merged into REWIND CLIENT, which preserves their own updates and compatibility checks.
- **Config:** settings are stored in `config/rewind-client.json`.

The performance preset reduces rendering and simulation workload. Sodium replaces the vanilla renderer and can improve FPS and frame pacing. Sodium Extras adds configurable rendering/performance options. Distant Horizons renders distant terrain as lower-detail LODs; it is optional and can add CPU/GPU/memory load while generating or drawing LODs, so it does not guarantee higher FPS.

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

Outputs:

```
build/libs/rewind-client-1.4.0.jar
build/distributions/rewind-client-performance-1.21.4.zip
```

## Install

1. Install Fabric Loader for Minecraft 1.21.4.
2. Install Fabric API for Minecraft 1.21.4.
3. For the complete performance setup, extract `rewind-client-performance-1.21.4.zip` into your Minecraft 1.21.4 instance. It contains REWIND CLIENT, Fabric API, Sodium, Sodium Extras, and Distant Horizons in the `mods` folder.
4. Keep Fabric Loader 0.16.14+ installed and launch the Fabric 1.21.4 profile.

## Distant Horizons on/off

Distant Horizons is optional. Open the Distant Horizons settings button beside the FOV slider in Minecraft Options, then toggle rendering on its main settings page. You can turn it off there without removing the mod. Its extra LOD distance can be configured independently of vanilla render distance.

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
