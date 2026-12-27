# REWIND CLIENT

A modular Fabric client/server mod for **Minecraft Java Edition 26.4.1**.

## Features

- **Menu:** press R to open the REWIND CLIENT menu.
- **Movement:** Fly, Speed, and No Fall.
- **Visuals:** Fullbright and X-ray ore outlines.
- **ESP:** Player boxes, mob boxes, and Block ESP for chests, barrels, ender chests, and spawners.
- **LAN / Server:** Reach, Spider, and Scaffold.
- **HUD:** FPS and coordinates.
- **Config:** settings are stored in config/rewind-client.json.

## Singleplayer

All gameplay features work in a normal offline singleplayer world. Open to LAN is not required for the local owner.

## LAN and private servers

Remote gameplay features require the REWIND CLIENT jar and matching Fabric API installed on the server as well as on each player's client. The server owner must explicitly grant access. No anti-cheat bypass, stealth mode, packet spoofing, or remote-server manipulation is included.

1. Install the same REWIND CLIENT jar and Fabric API on the host/server.
2. Start the world/server and make sure the player who should receive access is online.
3. As an operator (permission level 2), run /rewind remote enable.
4. Run /rewind allow <player> for each player who has permission to use the features.
5. The authorized player installs REWIND CLIENT on their own client, joins, opens the menu with R, and selects the features.

To revoke one player, run /rewind deny <player>. To disable all remote gameplay, run /rewind remote disable.

The allowlist is stored by player UUID in the server's config/rewind-client.json. Only the server owner/operator can change it. Remote settings are sent by the authorized player's client and applied only to that player's server-side player entity. Values are validated and clamped by the server.

- Fly, Speed, Reach, No Fall, and Spider are applied server-side only after authorization.
- Scaffold uses the normal Minecraft block interaction path. The server still validates whether the block can be placed.
- Visual features and HUD rendering run locally on each player's client.
- Servers without the REWIND server mod do not receive gameplay settings from the client.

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

    ./gradlew --no-daemon clean build

The output jar is build/libs/rewind-client-2.1.0.jar.

## Install

1. Install Fabric Loader 0.20.1 or newer.
2. Install Fabric API 0.170.1+26.4.1.
3. Copy rewind-client-2.1.0.jar into the instance's mods folder.
4. Launch the Fabric 26.4.1 profile.

For a LAN/private server, repeat steps 1-3 on the host/server and on each authorized player's client.

## Minecraft 1.21.4

The 1.21.4 source remains on the mc-1.21.4 branch. Release tags use the Minecraft version, for example mc-26.4.1, rather than the mod version.
