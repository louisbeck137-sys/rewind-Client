# REWIND CLIENT

A modular Fabric client for **Minecraft Java 1.21.4**.

## Current features

- **Menu:** press `R` to open the flat, dark REWIND CLIENT menu.
- **Movement:** client-side fly assist, speed multiplier, and No Fall toggle.
- **Visuals:** Fullbright using maximum gamma and a refreshed Night Vision effect.
- **ESP:** player and mob bounding-box outlines; nearby player names and health are listed on the HUD.
- **X-ray tools:** scans block data in currently loaded client chunks and lists nearby selected ores with coordinates.
- **PvP:** optional target-distance indicator. It does not change server-side attack reach.
- **Performance:** preset disables clouds, reduces particles, and lowers entity distance scaling. Original settings are restored when the preset is disabled.
- **Config:** feature settings are stored in `config/rewind-client.json`.

## Build

Requirements:
- Java 21
- Minecraft 1.21.4
- Fabric Loader 0.16.14+
- Fabric API

Build with:

```bash
./gradlew --no-daemon build
```

The mod JAR is written to:

```
build/libs/rewind-client-1.1.0.jar
```

## Install

1. Install Fabric Loader for Minecraft 1.21.4.
2. Install Fabric API for Minecraft 1.21.4.
3. Put `rewind-client-1.1.0.jar` in the Minecraft `mods` folder.
4. Launch the Fabric 1.21.4 profile.

## Multiplayer limits

Movement changes are client-side and may be corrected by a server. Servers control permitted flight, fall damage, movement speed, and attack reach. The target-distance display is informational; this mod does not bypass server checks or anti-cheat systems.

## Compatibility

This build targets Minecraft **1.21.4 only**. Use the release grouped under the `mc-1.21.4` tag.
