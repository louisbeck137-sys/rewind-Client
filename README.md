# Rewind Client

Rewind Client is a Minecraft Fabric utility client based on Meteor Client.

## Upstream and licensing

This is a modified version of Meteor Client (https://github.com/MeteorDevelopment/meteor-client), upstream commit d55aa7ab3a5f44d4d2d150abc4af78d5ae8ffda7.

Meteor Client is Copyright (c) Meteor Development and licensed under GNU GPL-3.0. Rewind Client remains licensed under GPL-3.0. The upstream LICENSE and source-file copyright headers are retained. The source of this modified version is this repository: https://github.com/louisbeck137-sys/rewind-Client

Changes include Rewind product metadata, Gradle artifact naming, GUI theme branding, and the Minecraft title-screen credit display. See NOTICE and LICENSE. This software is distributed without warranty.

## Build

Requirements: Java 25.

Run ./gradlew build. The JAR is written to build/libs/ as rewind-client-<minecraft-version>-<build>.jar.
