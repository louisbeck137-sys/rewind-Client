# Rewind Client

Rewind Client is a Minecraft Fabric utility client based on Meteor Client.

## Minecraft version

Minecraft Java Edition 1.18.2, Fabric Loader 0.14.7, Java 17.

## Build

Run `./gradlew build` with Java 17. The remapped JAR is written to `build/libs/`.

## Upstream and licensing

This version is based on Meteor Client commit 041f32533405220d27971e9011df7c077e7b8a06: https://github.com/MeteorDevelopment/meteor-client.

Meteor Client is Copyright (c) Meteor Development and licensed under GNU GPL-3.0. Rewind Client remains licensed under GPL-3.0. The upstream LICENSE and source-file copyright headers are retained. The modified source is published in this repository.

The build includes a pinned Meteor Baritone 1.18.2 artifact from ManInMyVan/meteor-archive. The archive commit and Git blob ID are recorded in NOTICE and verified during every build. Baritone is licensed under LGPL-3.0; see LICENSE-BARITONE.
Sodium 0.4.1 and Canvas Renderer 1.0.2397 are compile-only APIs and are not bundled.
