# REWIND CLIENT

A modular Fabric client for **Minecraft Java 1.21.4**.

## Features

- **Menu:** press `R` to open the dark, square-edged REWIND CLIENT menu.
- **Movement:** Fly, Speed, and No Fall toggles with configurable speed values. These modify client-side movement and can be corrected by server movement checks.
- **Visuals:** Fullbright.
- **ESP:** player and mob bounding-box outlines.
- **X-ray tools:** scans block data in the currently loaded client world and lists nearby selected ores with coordinates.
- **HUD:** independent FPS and coordinate display, plus the ore finder output.
- **Performance:** preset disables clouds, reduces particles, and lowers entity render distance. Original settings are restored when the preset is disabled.
- **Config:** feature settings are stored in `config/rewind-client.json`.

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
build/libs/rewind-client-1.1.0.jar
```

## Install

1. Install Fabric Loader for Minecraft 1.21.4.
2. Install Fabric API for Minecraft 1.21.4.
3. Put `rewind-client-1.1.0.jar` in the Minecraft `mods` folder.
4. Launch the Fabric 1.21.4 profile.

## Multiplayer

The client cannot change server-authoritative movement rules. Fly, Speed, and No Fall may work only in local testing or on servers that explicitly allow the corresponding movement. Actual permissions and movement validation are controlled by the server.

## Compatibility

This release line targets Minecraft **1.21.4**. Builds for that Minecraft version are grouped under the `mc-1.21.4` release.
